/*
 * Copyright (c) 2021-2031, 河北计全科技有限公司 (https://www.jeequan.com & jeequan@126.com).
 * <p>
 * Licensed under the GNU LESSER GENERAL PUBLIC LICENSE 3.0;
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.gnu.org/licenses/lgpl.html
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.jeequan.jeepay.pay.ctrl.qr;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.extra.spring.SpringUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.MchApp;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.device.IPrinterService;
import com.jeequan.jeepay.core.interfaces.device.ISpeakerService;
import com.jeequan.jeepay.core.interfaces.paychannel.IChannelUserService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.QRCodeParams;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.device.PayOrderInfo4Device;
import com.jeequan.jeepay.core.model.oauth2.WxpayOauth2Params;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelUserInfoMsg;
import com.jeequan.jeepay.core.model.rqrs.payorder.UnifiedOrderRQ;
import com.jeequan.jeepay.core.model.rqrs.payorder.payway.*;
import com.jeequan.jeepay.core.utils.*;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.pay.ctrl.payorder.AbstractPayOrderController;
import com.jeequan.jeepay.pay.service.PayMchNotifyService;
import com.jeequan.jeepay.service.impl.*;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
* 聚合码支付二维码收银台controller
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/6/8 17:27
*/
@RestController
@RequestMapping("/api/cashier")
public class QrCashierController extends AbstractPayOrderController {

    @Autowired private PayOrderService payOrderService;
    @Autowired private IConfigContextQueryService configContextQueryService;
    @Autowired private SysConfigService sysConfigService;
    @Autowired private PayMchNotifyService payMchNotifyService;
    @Autowired private MchQrcodeCardService mchQrcodeCardService;
    @Autowired private MchStoreDeviceService mchStoreDeviceService;
    @Autowired private MchConfigService mchConfigService;
    @Autowired private MchQrcDeviceRelaService mchQrcDeviceRelaService;
    @Autowired private MchPayPassageService mchPayPassageService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private MchStoreService mchStoreService;
    @Autowired private SysUserService sysUserService;

    /**
     * 返回 oauth2【获取uerId跳转地址】
     * **/
    @PostMapping("/redirectUrl")
    public ApiRes redirectUrl(){

        // token转换对象
        QRCodeParams qrCodeParams = tokenConvert();

        //码牌
        if(qrCodeParams.getType() == QRCodeParams.TYPE_QRC){

            MchQrcodeCard mchQrCode = mchQrcodeCardService.getById(qrCodeParams.getId());

            if(mchQrCode == null){
                throw new BizException("二维码不存在");
            }

            // 空码 跳转到注册页面
            if(mchQrCode.getBindState() != CS.YES){
                String mchRegisterUrl = String.format("%s/register?jeepayToken=%s", sysConfigService.getDBApplicationConfig().getMchSiteUrl(), getToken());
                String redirectUrl;
                if (StringUtils.isNotEmpty(mchQrCode.getAgentNo())) {
                    // 如果已划拨到代理商，携带代理商下默认用户的邀请码
                    SysUser sysUser = sysUserService.getBaseMapper().selectOne(SysUser.gw()
                            .eq(SysUser::getSysType, CS.SYS_ROLE_TYPE.AGENT)
                            .eq(SysUser::getBelongInfoId, mchQrCode.getAgentNo())
                            .orderByAsc(SysUser::getCreatedAt)
                            .last("limit 1")
                    );
                    redirectUrl = String.format("%s&c=%s", mchRegisterUrl, sysUser.getInviteCode());
                } else {
                    redirectUrl = mchRegisterUrl;
                }
                JSONObject result = JsonKit.newJson("redirectFlag", true);
                result.put("redirectUrl", redirectUrl);
                return ApiRes.ok(result);
            }

            // 支付宝内 && wap支付， 无需获取
            if(QRCodeParams.PAGE_TYPE_ALIPAY_H5.equals(qrCodeParams.getPageType()) && (CS.PAY_WAY_CODE.ALI_WAP.equals(mchQrCode.getAlipayWayCode()) || CS.PAY_WAY_CODE.ALI_PREJSAPI.equals(mchQrCode.getAlipayWayCode()))){
                return ApiRes.ok(JsonKit.newJson("redirectFlag", false));
            }

            // 首信易支付， 无需获取
            if(QRCodeParams.PAGE_TYPE_SXYPAY_H5.equals(qrCodeParams.getPageType())){
                return ApiRes.ok(JsonKit.newJson("redirectFlag", false));
            }
        }


        //获取商户配置信息
        MchAppConfigContext mchAppConfigContext = getQrParamsMchAppConfigContext(qrCodeParams, true);

        //回调地址
        String redirectUrlEncode = sysConfigService.getDBApplicationConfig().genOauth2RedirectUrlEncode(getToken());

        //获取接口并返回数据
        MutablePair<String, IChannelUserService> mutablePair = getServiceByWayCode(qrCodeParams.getPageType(), "ChannelUserService", mchAppConfigContext, IChannelUserService.class);
        String ifCode = mutablePair.getLeft();
        IChannelUserService channelUserService = mutablePair.getRight();

        JSONObject result = JsonKit.newJson("redirectFlag", true);

        ChannelUserInfoMsg channelUserInfoMsg = channelUserService.buildUserRedirectUrl(redirectUrlEncode, mchAppConfigContext);

        result.put("redirectUrl", channelUserInfoMsg.getRedirectUrl());
        result.put("channelAppId", channelUserInfoMsg.getChannelAppId());

        // 用户ID 缓存key， 要求前端做缓存，  不存在说明： 不要求前端做缓存。
        if(StringUtils.isNotEmpty(channelUserInfoMsg.getChannelAppId())){
            // 规则： channelUserId_页面类型_渠道appId  （不再设置jeepay系统的appId， 同一个服务商不同商户也支持查询缓存userId ）
            result.put("channelUserIdCacheKey", String.format("jeepayChannelUserId_%s_%s", qrCodeParams.getPageType(), channelUserInfoMsg.getChannelAppId()));
        }

        return ApiRes.ok(result);
    }

    /**
     * 获取userId
     * **/
    @PostMapping("/channelUserId")
    public ApiRes channelUserId() throws Exception {

        // token转换对象
        QRCodeParams qrCodeParams = tokenConvert();

        //获取商户配置信息
        MchAppConfigContext mchAppConfigContext = getQrParamsMchAppConfigContext(qrCodeParams, true);

        JSONObject reqParam = getReqParamJSON();

        // 获取响应结果类型（纯粹为了做小程序兼容（20221011）， 避免后端上线后，线上小程序报错） onlyChannelUserId   channelUserJSON
        String jeepayResType = StringUtils.defaultIfEmpty(reqParam.getString("jeepayResType"), "onlyChannelUserId");

        if (StringUtils.isNotBlank(getAppUpIdentifier())) {
            reqParam.put("appUpIdentifier", getAppUpIdentifier()); // 通过UA获取银联app标志
        }

        reqParam.put("clientIp", getClientIp());

        //获取商户配置信息
        MutablePair<String, IChannelUserService> mutablePair = getServiceByWayCode(qrCodeParams.getPageType(), "ChannelUserService", mchAppConfigContext, IChannelUserService.class);
        String ifCode = mutablePair.getLeft();
        IChannelUserService channelUserService = mutablePair.getRight();

        String channelUserId = channelUserService.getChannelUserId(qrCodeParams.getPageType(), reqParam, mchAppConfigContext, ifCode);

        logger.info("{}获取到channelUserId={}", qrCodeParams, channelUserId);

        // 仅获取userId
        if("onlyChannelUserId".equals(jeepayResType)){
            return ApiRes.ok(channelUserId);

        }else{ // 集合数据， 包含了 channelUserId, channelUserIdCacheKey

            JSONObject result = new JSONObject();
            result.put("channelUserId", channelUserId);

            ChannelUserInfoMsg channelUserInfoMsg = channelUserService.buildUserRedirectUrl("", mchAppConfigContext);

            // 用户ID 缓存key， 要求前端做缓存，  不存在说明： 不要求前端做缓存。
            if(StringUtils.isNotEmpty(channelUserInfoMsg.getChannelAppId())){
                // 规则： channelUserId_页面类型_渠道appId  （不再设置jeepay系统的appId， 同一个服务商不同商户也支持查询缓存userId ）
                result.put("channelUserIdCacheKey", String.format("jeepayChannelUserId_%s_%s", qrCodeParams.getPageType(), channelUserInfoMsg.getChannelAppId()));
            }

            return ApiRes.ok(result);
        }
    }


    /**
     * 获取订单支付信息
     * **/
    @PostMapping("/payOrderInfo")
    public ApiRes payOrderInfo() throws Exception {

        // token转换对象
        QRCodeParams qrCodeParams = tokenConvert();

        //获取商户配置信息
        MchAppConfigContext mchAppConfigContext = getQrParamsMchAppConfigContext(qrCodeParams, false);

        PayOrder resOrder = new PayOrder();

        // 订单类型 需要查询订单
        if(qrCodeParams.getType() == QRCodeParams.TYPE_PAY_ORDER){

            PayOrder payOrder = getPayOrder(false);
            resOrder.setMchName(StringUtils.isNotBlank(payOrder.getStoreName()) ? payOrder.getStoreName() : payOrder.getMchName());
            resOrder.setAmount(payOrder.getAmount());
            resOrder.setState(payOrder.getState());
            resOrder.setReturnUrl(payMchNotifyService.createReturnUrl(payOrder, configContextQueryService.queryMchInfoAndAppInfo(payOrder.getMchNo(), payOrder.getAppId()).getMchApp().getAppSecret()));
            resOrder.addExt("fixedFlag", true); //固定金额，不可变更。
            resOrder.addExt("autoPay", true); // 自动调起支付

            // 应用开启用户扫聚合码支付自选渠道时，则不自动拉起支付
            if (mchAppConfigContext.getMchApp().getChooseIfCodeFlag() == CS.YES) {
                resOrder.addExt("autoPay", false); // 自动调起支付
            }

        }else if(qrCodeParams.getType() == QRCodeParams.TYPE_QRC){ // 商户自行创建的二维码

            MchQrcodeCard mchQrCode = mchQrcodeCardService.getById(qrCodeParams.getId());
            if(mchQrCode == null || mchQrCode.getQrcState() != CS.YES){
                throw new BizException("当前静态码不存在或不可用");
            }

            MchStore mchStore = mchStoreService.getById(mchQrCode.getStoreId());
            if(mchStore != null && StringUtils.isNotBlank(mchStore.getStoreName())) {
                resOrder.setMchName(mchStore.getStoreName());
            }else {
                resOrder.setMchName(mchAppConfigContext.getMchInfo().getMchShortName());
            }

            if(mchQrCode.getFixedFlag() == CS.YES){
                resOrder.setAmount(mchQrCode.getFixedPayAmount()); // 固定金额
                resOrder.addExt("fixedFlag", true); //固定金额，不可变更。
            }

        }

        return ApiRes.ok(ApiResBodyAdviceKit.procAndConvertJSON(resOrder));
    }

    /** 获取可选支付通道列表 **/
    @GetMapping("/payPassages")
    public ApiRes getPayPassages() {

        // token转换对象
        QRCodeParams qrCodeParams = tokenConvert();

        JSONObject reqParams = getReqParamJSON();

        //获取商户配置信息
        MchAppConfigContext mchAppConfigContext = getQrParamsMchAppConfigContext(qrCodeParams, false);
        if(mchAppConfigContext == null){
            throw new BizException("商户或商户应用不存在");
        }

        // 判断应用不支持 用户扫聚合码支付自选渠道时，直接返回
        if (mchAppConfigContext.getMchApp().getChooseIfCodeFlag() != CS.YES) {
            return ApiRes.ok(new ArrayList<>());
        }

        if(mchAppConfigContext.getMchInfo() == null || mchAppConfigContext.getMchInfo().getState() != CS.YES){
            throw new BizException("商户信息不存在或商户状态不可用");
        }
        com.jeequan.jeepay.core.entity.MchInfo mchInfo = mchAppConfigContext.getMchInfo();

        // 商户应用ID
        String appId = mchAppConfigContext.getMchApp().getAppId();
        // 支付方式
        String wayCode = configContextQueryService.queryWayCodeByPageType(qrCodeParams.getPageType());

        //码牌
        if(qrCodeParams.getType() == QRCodeParams.TYPE_QRC) {
            MchQrcodeCard mchQrCode = mchQrcodeCardService.getById(qrCodeParams.getId());
            // 支付宝内 && wap支付， 无需获取
            if (QRCodeParams.PAGE_TYPE_ALIPAY_H5.equals(qrCodeParams.getPageType()) && CS.PAY_WAY_CODE.ALI_WAP.equals(mchQrCode.getAlipayWayCode())) {
                wayCode = CS.PAY_WAY_CODE.ALI_WAP;
            }
            // 支付宝内 && 预授权支付， 无需获取
            if (QRCodeParams.PAGE_TYPE_ALIPAY_H5.equals(qrCodeParams.getPageType()) && CS.PAY_WAY_CODE.ALI_PREJSAPI.equals(mchQrCode.getAlipayWayCode())) {
                wayCode = CS.PAY_WAY_CODE.ALI_PREJSAPI;
            }
        }

        // 一、根据应用、支付方式，查询可用渠道列表
        List<PayInterfaceDefine> defineList = mchPayPassageService.availablePayInterface(appId, wayCode);

        // 二、商户使用自己的小程序 或者 普通商户，oauth2配置在应用层，那么应用下的通道列表全部可用
        Byte isUseSubmchAccount = reqParams.getByte("isUseSubmchAccount");
        if(isUseSubmchAccount == null){
            isUseSubmchAccount = CS.NO; // 默认使用 服务商账号
        }
        if ((QRCodeParams.PAGE_TYPE_WECHAT_LITE.equals(qrCodeParams.getPageType()) && isUseSubmchAccount == CS.YES) || !mchAppConfigContext.isIsvsubMch()) {
            List<JSONObject> list = new LinkedList<>();
            for (PayInterfaceDefine payInterfaceDefine : defineList) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("ifCode", payInterfaceDefine.getIfCode());
                jsonObject.put("ifName", payInterfaceDefine.getIfName());
                jsonObject.put("bgColor", payInterfaceDefine.getBgColor());
                jsonObject.put("icon", payInterfaceDefine.getIcon());
                jsonObject.put("infoType", CS.SYS_ROLE_TYPE.MCH_APP_OAUTH2);
                jsonObject.put("oauth2Id", mchAppConfigContext.getAppId());

                if ("1".equals(payInterfaceDefine.extv().getString("configState"))) {
                    jsonObject.put("configState", 1);
                }

                list.add(jsonObject);
            }
            return ApiRes.ok(list);
        }

        // 三、以下为   特约商户 且 商户使用上级代理或服务商的oauth2配置
        // 先查询当前默认渠道的oauth2配置，再查询代理商/服务商与默认oauth2配置相同的渠道，再筛选第一步的渠道
        String ifCode = "";
        for (PayInterfaceDefine payInterfaceDefine : defineList) {
            if (String.valueOf(CS.YES).equals(payInterfaceDefine.extv().getString("configState"))) {
                ifCode = payInterfaceDefine.getIfCode();
            }
        }
        if (StringUtils.isBlank(ifCode)) {
            throw new BizException("无可用渠道，请检查应用配置");
        }

        // 查询出该接口使用的oauth2 ID。使用服务商默认则为服务商号
        String selsectedOauth2Id = configContextQueryService.queryAgentOrIsvSelectOauth2InfoId(mchInfo.getAgentNo(), mchInfo.getIsvNo(), ifCode);
        // 使用服务商默认
        if(StringUtils.isEmpty(selsectedOauth2Id)){
            selsectedOauth2Id = mchInfo.getIsvNo();
        }

        LambdaQueryWrapper<PayInterfaceConfig> queryWrapper = PayInterfaceConfig.gw()
                .eq(PayInterfaceConfig::getState, CS.YES)
                .in(PayInterfaceConfig::getInfoType, Arrays.asList(CS.SYS_ROLE_TYPE.ISV, CS.SYS_ROLE_TYPE.AGENT))
                .in(PayInterfaceConfig::getInfoId, Arrays.asList(mchInfo.getAgentNo(), mchInfo.getIsvNo()));

        // 使用服务室默认oauth2，实际存储为空
        if (mchInfo.getIsvNo().equals(selsectedOauth2Id)) {
            queryWrapper.and(r -> r.isNull(PayInterfaceConfig::getOauth2InfoId)
                .or()
                .eq(PayInterfaceConfig::getOauth2InfoId, ""));
        }else {
            queryWrapper.eq(PayInterfaceConfig::getOauth2InfoId, selsectedOauth2Id);
        }

        // 根据ifCode去重的
        Map<String, PayInterfaceConfig> sameOauth2PayConfigMap = payInterfaceConfigService.list(queryWrapper).stream()
                .collect(Collectors.toMap(PayInterfaceConfig::getIfCode, o -> o, (l, r) -> l));

        // 相同oauth2的ifCode集合
        Set<String> sameOauth2IfCodeSet = sameOauth2PayConfigMap.keySet();

        List<JSONObject> list = new LinkedList<>();
        for (PayInterfaceDefine payInterfaceDefine : defineList) {
            if (sameOauth2IfCodeSet.contains(payInterfaceDefine.getIfCode())) {
                JSONObject jsonObject = new JSONObject();
                jsonObject.put("ifCode", payInterfaceDefine.getIfCode());
                jsonObject.put("ifName", payInterfaceDefine.getIfName());
                jsonObject.put("bgColor", payInterfaceDefine.getBgColor());
                jsonObject.put("icon", payInterfaceDefine.getIcon());
                jsonObject.put("infoType", CS.SYS_ROLE_TYPE.ISV_OAUTH2);
                jsonObject.put("oauth2Id", selsectedOauth2Id);
                jsonObject.put("remark", sameOauth2PayConfigMap.get(payInterfaceDefine.getIfCode()).getRemark());

                if ("1".equals(payInterfaceDefine.extv().getString("configState"))) {
                    jsonObject.put("configState", 1);
                }

                list.add(jsonObject);
            }
        }
        return ApiRes.ok(list);
    }


    /** 调起下单接口, 返回支付数据包  **/
    @PostMapping("/pay")
    public ApiRes pay() throws Exception {

        // token转换对象
        QRCodeParams qrCodeParams = tokenConvert();

        //获取商户配置信息
        MchAppConfigContext mchAppConfigContext = getQrParamsMchAppConfigContext(qrCodeParams, true);
        if(mchAppConfigContext == null){
            throw new BizException("商户或商户应用不存在");
        }
        if(mchAppConfigContext.getMchInfo() == null || mchAppConfigContext.getMchInfo().getState() != CS.YES){
            throw new BizException("商户信息不存在或商户状态不可用");
        }

        // oauth2配置
        PayInterfaceConfig payInterfaceConfig = null;
        // 自选支付渠道
        String payIfCode = null;
        // 应用自选渠道开启时
        if (mchAppConfigContext.getMchApp().getChooseIfCodeFlag() == CS.YES) {
            payIfCode = getValStringRequired("payIfCode"); // 自选支付渠道
            String oauth2Id = getValStringRequired("oauth2Id"); // 使用的oauth2Id

            // oauth2配置的ifCode，目前为 wxpay 或 alipay
            String oauth2IfCode = getOauth2IfCodeByPageType(qrCodeParams.getPageType());

            // 查询oauth2配置
            payInterfaceConfig = payInterfaceConfigService.getOne(PayInterfaceConfig.gw()
                    .eq(PayInterfaceConfig::getIfCode, oauth2IfCode)
                    .eq(PayInterfaceConfig::getInfoId, oauth2Id)
                    .in(PayInterfaceConfig::getInfoType, Arrays.asList(CS.SYS_ROLE_TYPE.ISV_OAUTH2, CS.SYS_ROLE_TYPE.MCH_APP_OAUTH2))
            );
        }


        // 封装下单参数
        UnifiedOrderRQ rq = packagePayRQ(qrCodeParams, payInterfaceConfig);

        // 开启选择渠道时，传入自选渠道ifCode
        rq.setIfCode(payIfCode);

        PayOrder payOrder = null;

        // 订单类型 需要查询订单
        if(qrCodeParams.getType() == QRCodeParams.TYPE_PAY_ORDER){
            payOrder = getPayOrder(true);

        }else if(qrCodeParams.getType() == QRCodeParams.TYPE_QRC){ // 码牌

            rq.setMchNo(mchAppConfigContext.getMchNo());
            rq.setAppId(mchAppConfigContext.getAppId());
            rq.setMchOrderNo(SeqKit.genMhoOrderId());
            rq.setAmount(getRequiredAmountL("amount"));
            rq.setCurrency("cny");
            MchQrcodeCard mchQrcodeCard = mchQrcodeCardService.getById(qrCodeParams.getId());
            rq.setSubject(StringUtils.isNotBlank(mchQrcodeCard.getQrcAlias()) ? mchQrcodeCard.getQrcAlias() : "静态码支付");
            rq.setBody(StringUtils.isNotBlank(mchQrcodeCard.getQrcAlias()) ? mchQrcodeCard.getQrcAlias() : "静态码支付");
            rq.setQrcId(mchQrcodeCard.getQrcId()); // 订单的qrcId
            rq.setStoreId(mchQrcodeCard.getStoreId());
            if(StringUtils.isNotBlank(getValString("buyerRemark"))) {
                rq.setBuyerRemark(getValString("buyerRemark"));
            }

            // 会员信息
            if(StringUtils.isNotBlank(getValString("mbrId"))) {
                rq.setMbrId(getValString("mbrId"));
            }
            if(StringUtils.isNotBlank(getValString("mbrTel"))) {
                rq.setMbrTel(getValString("mbrTel"));
            }

            // 码牌回调地址
            MchConfig payNotifyConfig = mchConfigService.getByMchNoAndConfigKey(mchAppConfigContext.getMchNo(), "mchPayNotifyUrl");
            if (payNotifyConfig != null && StringUtils.isNotBlank(payNotifyConfig.getConfigVal())) {
                rq.setNotifyUrl(payNotifyConfig.getConfigVal());
            }

        }
        rq.setSignType(MchApp.SIGN_TYPE_MD5); // 设置默认签名方式为MD5

        ApiRes apiRes = this.unifiedOrder(rq.getWayCode(), rq, payOrder);
        logger.info("收银台下单返回支付数据包apiRes：{}", JSON.toJSONString(apiRes));

        return ApiRes.ok(apiRes);

    }

    /**
     * 订单取消支付  语音播报
     * **/
    @PostMapping("/payCancelBoardCast")
    public ApiRes payCancelBoardCast() {
        // token转换对象
        QRCodeParams qrCodeParams = tokenConvert();

        String payOrderId = getValString("payOrderId");

        payCancel(payOrderId);

        return ApiRes.ok();
    }


    /**
     * 微信小程序、微信公众号、支付宝服务窗、支付宝小程序 --- js调起支付后返回的内容
     */
    @PostMapping("/payEventBoardCast")
    public ApiRes payEventBoardCast() {

        // token转换对象
        QRCodeParams qrCodeParams = tokenConvert();

        String payOrderId = getValString("payOrderId");
        String resData = getValString("resData");

        if (StringUtils.isBlank(payOrderId)) {
            logger.error("调起微信、支付宝JSAPI收款上报数据，缺失参数：payOrderId");
            return ApiRes.ok();
        }

        // 异步处理前端支付事件消息
        SpringUtil.getBean(QrCashierController.class).asyncPayEventBoardCast(payOrderId, resData);

        return ApiRes.ok();
    }

    /** 会员配置查询 **/
    @GetMapping("/memberConfig")
    public ApiRes getMemberConfig() {
        // token转换对象
        QRCodeParams qrCodeParams = tokenConvert();

        // 获取到当前应用类型
        String currentPageType = qrCodeParams.getPageType();

        JSONObject result = new JSONObject();
        result.put("memberIsOpen", false);

        // 是否有会员模块
        SysConfig memberConfig = sysConfigService.getById(SysConfigService.MEMBER_ENT_CONFIG);

        // 支付宝WAP、自建二维码、动态聚合码不支持功能
        MchQrcodeCard mchQrCode = mchQrcodeCardService.getById(qrCodeParams.getId());

        if (memberConfig != null && mchQrCode != null && mchQrCode.getQrcBelongType() == MchQrcodeCard.QRC_BELONG_TYPE_ISV_PRE
                && !CS.PAY_WAY_CODE.ALI_WAP.equals(mchQrCode.getAlipayWayCode()) && !CS.PAY_WAY_CODE.ALI_PREJSAPI.equals(mchQrCode.getAlipayWayCode())) {

            // 是否开启会员模块
            MchConfig memberModelConfig = mchConfigService.getByMchNoAndConfigKey(mchQrCode.getMchNo(), "memberModelState");
            if (memberModelConfig != null && MchConfig.YES.equals(memberModelConfig.getConfigVal())) {

                // 商户是否开启会员支付功能
                MchConfig memberPayConfig = mchConfigService.getByMchNoAndConfigKey(mchQrCode.getMchNo(), "memberPayState");
                if (memberPayConfig != null && MchConfig.YES.equals(memberPayConfig.getConfigVal())) {
                    result.put("memberIsOpen", true);
                    result.put("memberSiteUrl", memberConfig.getConfigVal());
                }
            }
        }

        return ApiRes.ok(result);
    }


    /** 订单查询（ 一般用作： 微信中间页的轮询查单 ） **/
    @GetMapping("/orderState")
    public ApiRes orderState() {

        PayOrder payOrder = getPayOrder(false);

        if(payOrder == null){
            throw new BizException("订单不存在");
        }

        JSONObject result = new JSONObject();
        result.put("state", payOrder.getState());
        if(payOrder.getState() == PayOrder.STATE_SUCCESS){
            result.put("returnUrl", payOrder.getReturnUrl());
        }

        return ApiRes.ok(result);
    }


    private UnifiedOrderRQ packagePayRQ(QRCodeParams qrCodeParams, PayInterfaceConfig payInterfaceConfig){

        String channelUserId = getValString("channelUserId");

        // 是否商户自己的小程序调起的
        Byte isUseSubmchAccount = getValByteDefault("isUseSubmchAccount", CS.NO);

        // 获取到当前应用类型
        String currentPageType = qrCodeParams.getPageType();

        // 支付宝内 && 自行创建二维码
        if(QRCodeParams.PAGE_TYPE_ALIPAY_H5.equals(currentPageType) && qrCodeParams.getType() == QRCodeParams.TYPE_QRC){
            MchQrcodeCard mchQrCode = mchQrcodeCardService.getById(qrCodeParams.getId());
            if(CS.PAY_WAY_CODE.ALI_WAP.equals(mchQrCode.getAlipayWayCode())){ //wap支付， 无需获取
                return new AliWapOrderRQ();
            }
            if(CS.PAY_WAY_CODE.ALI_PREJSAPI.equals(mchQrCode.getAlipayWayCode())){ //预授权支付， 无需获取
                return new AliPreJsapiOrderRQ();
            }
        }

        if(currentPageType.equals(QRCodeParams.PAGE_TYPE_ALIPAY_H5) ){
            AliJsapiOrderRQ rq = new AliJsapiOrderRQ();
            rq.setBuyerUserId(channelUserId);
            return rq;

        }else if( currentPageType.equals(QRCodeParams.PAGE_TYPE_ALIPAY_LITE)) {
            AliLiteOrderRQ rq = new AliLiteOrderRQ();
            rq.setBuyerUserId(channelUserId);
            return rq;

        }else if(currentPageType.equals(QRCodeParams.PAGE_TYPE_WECHAT_H5) ){
            WxJsapiOrderRQ rq = new WxJsapiOrderRQ();
            rq.setOpenid(channelUserId);
            return rq;

        }else if(currentPageType.equals(QRCodeParams.PAGE_TYPE_WECHAT_LITE) ){
            WxLiteOrderRQ rq = new WxLiteOrderRQ();
            rq.setOpenid(channelUserId);
            rq.setIsSubOpenId(isUseSubmchAccount); // 是否 商户自己的小程序调起

            if (payInterfaceConfig != null) {
                WxpayOauth2Params wxpayOauth2Params = JSONObject.parseObject(payInterfaceConfig.getIfParams(), WxpayOauth2Params.class);
                rq.setSubAppId(wxpayOauth2Params.getLiteAppId());
            }

            if(isUseSubmchAccount == CS.YES){ // 使用商户自己的小程序
                MchAppConfigContext mchAppConfigContext = getQrParamsMchAppConfigContext(qrCodeParams, true);
                WxpayOauth2Params oauth2Params = (WxpayOauth2Params) configContextQueryService.queryNormalOauth2Params(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId(), CS.IF_CODE.WXPAY);
                if(oauth2Params != null && StringUtils.isNotEmpty(oauth2Params.getLiteAppId())){
                    rq.setSubAppId(oauth2Params.getLiteAppId());
                }
            }

            return rq;

        }else if(currentPageType.equals(QRCodeParams.PAGE_TYPE_YSFPAY_H5) ){

            YsfJsapiOrderRQ rq = new YsfJsapiOrderRQ();
            rq.setUserId(channelUserId);
            return rq;

        }else if(currentPageType.equals(QRCodeParams.PAGE_TYPE_SXYPAY_H5) ){
            SxyJsapiOrderRQ rq = new SxyJsapiOrderRQ();
            rq.setChannelUserId(channelUserId);
            logger.info("[首信易支付下单]channelUserId：{}", channelUserId);
            return rq;
        }

        return null;
    }


    private String getToken(){

        String jeepayToken = request.getHeader("jeepayToken");
        if(StringUtils.isEmpty(jeepayToken)) {
            throw new BizException("获取二维码参数失败");
        }
        return jeepayToken;
    }

    private String getCurrentPageType(){
        String pageType = request.getHeader("pageType");
        if(StringUtils.isEmpty(pageType)) {
            throw new BizException("不支持的客户端");
        }
        return pageType;
    }


    private PayOrder getPayOrder(boolean checkState){

        JSONObject qrParams = JSON.parseObject(JeepayKit.aesDecode(getToken())); //解析token
        String payOrderId = qrParams.getString("id");

        PayOrder payOrder = payOrderService.getById(payOrderId);
        if(checkState == false) {
            return payOrder;
        }
        if(payOrder == null) {
            throw new BizException("支付订单不存在");
        }
        if(payOrder.getState() == PayOrder.STATE_SUCCESS) {
            throw new BizException("订单已支付");
        }
        if(payOrder.getState() != PayOrder.STATE_INIT) {
            throw new BizException("订单已失效，请重新下单");
        }
        return payOrder;
    }

    private MchAppConfigContext getQrParamsMchAppConfigContext(QRCodeParams qrCodeParams, boolean checkState){

        if(qrCodeParams.getType() == QRCodeParams.TYPE_PAY_ORDER){ // 订单

            PayOrder payOrder = getPayOrder(checkState);
            return configContextQueryService.queryMchInfoAndAppInfo(payOrder.getMchNo(), payOrder.getAppId());

        }else if(qrCodeParams.getType() == QRCodeParams.TYPE_QRC){ // 商户自建二维码

            MchQrcodeCard mchQrCode = mchQrcodeCardService.getById(qrCodeParams.getId());
            return configContextQueryService.queryMchInfoAndAppInfo(mchQrCode.getMchNo(), mchQrCode.getAppId());
        }
        throw new BizException("二维码参数有误");
    }

    private QRCodeParams tokenConvert(){
        QRCodeParams qrCodeParams = JSON.parseObject(JeepayKit.aesDecode(getToken()), QRCodeParams.class); //解析token
        qrCodeParams.setPageType(getCurrentPageType()); //封装页面类型
        return qrCodeParams;
    }

    private <T> MutablePair<String, T> getServiceByWayCode(String currentPageType, String serviceSuffix, MchAppConfigContext mchAppConfigContext, Class<T> cls){

        if( QRCodeParams.PAGE_TYPE_ALIPAY_LITE.equals(currentPageType)){

            // 根据支付方式， 查询出 该商户 可用的支付接口
            MchPayPassage mchPayPassage = mchPayPassageService.findMchPayPassage(mchAppConfigContext.getMchNo(), mchAppConfigContext.getMchApp(), CS.PAY_WAY_CODE.ALI_LITE);
            if(mchPayPassage == null){
                throw new BizException("商户应用不支持该支付方式");
            }

            return MutablePair.of(mchPayPassage.getIfCode(), SpringBeansUtil.getBean(CS.IF_CODE.ALIPAY + serviceSuffix, cls));

        }else if( QRCodeParams.PAGE_TYPE_ALIPAY_H5.equals(currentPageType)){

            // 根据支付方式， 查询出 该商户 可用的支付接口
            MchPayPassage mchPayPassage = mchPayPassageService.findMchPayPassage(mchAppConfigContext.getMchNo(), mchAppConfigContext.getMchApp(), CS.PAY_WAY_CODE.ALI_JSAPI);
            if(mchPayPassage == null){
                throw new BizException("商户应用不支持该支付方式");
            }

            return MutablePair.of(mchPayPassage.getIfCode(), SpringBeansUtil.getBean(CS.IF_CODE.ALIPAY + serviceSuffix, cls));

        }else if( QRCodeParams.PAGE_TYPE_WECHAT_LITE.equals(currentPageType)){

            // 根据支付方式， 查询出 该商户 可用的支付接口
            MchPayPassage mchPayPassage = mchPayPassageService.findMchPayPassage(mchAppConfigContext.getMchNo(), mchAppConfigContext.getMchApp(), CS.PAY_WAY_CODE.WX_LITE);
            if(mchPayPassage == null){
                throw new BizException("商户应用不支持该支付方式");
            }

            return MutablePair.of(mchPayPassage.getIfCode(), SpringBeansUtil.getBean(CS.IF_CODE.WXPAY + serviceSuffix, cls));

        }else if( QRCodeParams.PAGE_TYPE_WECHAT_H5.equals(currentPageType)){

            // 根据支付方式， 查询出 该商户 可用的支付接口
            MchPayPassage mchPayPassage = mchPayPassageService.findMchPayPassage(mchAppConfigContext.getMchNo(), mchAppConfigContext.getMchApp(), CS.PAY_WAY_CODE.WX_JSAPI);
            if(mchPayPassage == null){
                throw new BizException("商户应用不支持该支付方式");
            }

            return MutablePair.of(mchPayPassage.getIfCode(), SpringBeansUtil.getBean(CS.IF_CODE.WXPAY + serviceSuffix, cls));
        }

        // 云闪付JSAPI，根据支付通道配置获取ifcode
        else if( QRCodeParams.PAGE_TYPE_YSFPAY_H5.equals(currentPageType)){

            // 根据支付方式， 查询出 该商户 可用的支付接口
            MchPayPassage mchPayPassage = mchPayPassageService.findMchPayPassage(mchAppConfigContext.getMchNo(), mchAppConfigContext.getMchApp(), CS.PAY_WAY_CODE.YSF_JSAPI);
            if(mchPayPassage == null){
                throw new BizException("商户应用不支持该支付方式");
            }

            return MutablePair.of(mchPayPassage.getIfCode(), SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(mchPayPassage.getIfCode()) + serviceSuffix, cls));
        }
        return null;
    }

    private String getOauth2IfCodeByPageType(String currentPageType) {
        if( QRCodeParams.PAGE_TYPE_ALIPAY_LITE.equals(currentPageType) ||QRCodeParams.PAGE_TYPE_ALIPAY_H5.equals(currentPageType) ){
            return CS.IF_CODE.ALIPAY;

        }else if( QRCodeParams.PAGE_TYPE_WECHAT_LITE.equals(currentPageType) ||QRCodeParams.PAGE_TYPE_WECHAT_H5.equals(currentPageType) ){
            return CS.IF_CODE.WXPAY;
        }

        else if( QRCodeParams.PAGE_TYPE_YSFPAY_H5.equals(currentPageType)){
            return CS.IF_CODE.YSFPAY;
        }

        return null;
    }

    @Async
    public void asyncPayEventBoardCast(String payOrderId, String resData) {
        PayOrder payOrder = payOrderService.getById(payOrderId);
        if (payOrder == null) {
            logger.error("调起微信、支付宝JSAPI收款上报数据，订单不存在：payOrderId={}", payOrderId);
            return ;
        }

        if (StringUtils.isNotBlank(resData)) {
            JSONObject resJSON = JSONObject.parseObject(resData);

            logger.info("订单payOrderId={}，支付方式：payway={}，调起JSAPI收款后返回：resData={}", payOrderId, payOrder.getWayCode(), resData);

            // 取消支付，异步语音播报
            // 支付宝返回6001    微信H5返回 get_brand_wcpay_request:cancel    微信小程序返回 requestPayment:fail cancel
            if ((resJSON.getInteger("resultCode") != null && resJSON.getInteger("resultCode") == 6001)
                    || "get_brand_wcpay_request:cancel".equalsIgnoreCase(resJSON.getString("err_msg"))
                    || "requestPayment:fail cancel".equalsIgnoreCase(resJSON.getString("errMsg"))
            ) {
                payCancel(payOrderId);
            }
        }

    }

    /**
     * 处理取消支付事件
     * @param payOrderId
     */
    public void payCancel(String payOrderId) {

        String logPrefix = "【订单取消支付防逃单】";
        logger.info("开始处理{}", logPrefix);

        if (StringUtils.isBlank(payOrderId)) {
            logger.error("{}，缺失参数：payOrderId", logPrefix);
            return ;
        }

        PayOrder payOrder = payOrderService.getById(payOrderId);
        if (payOrder == null) {
            logger.error("{}，订单不存在：payOrderId={}", logPrefix, payOrderId);
            return ;
        }
        if (payOrder.getQrcId() == null) {
            logger.error("{}，非扫码牌支付：payOrderId={}", logPrefix, payOrderId);
            return ;
        }

        MchConfig mchConfig = mchConfigService.getByMchNoAndConfigKey(payOrder.getMchNo(), "qrcEscaping");
        if (mchConfig == null || !mchConfig.getConfigVal().equals(MchConfig.YES)) {
            logger.error("{}，商户未启用该功能：payOrderId={}", logPrefix, payOrderId);
            return ;
        }

        // 消息内容
        PayOrderInfo4Device payOrderInfo = new PayOrderInfo4Device();
        payOrderInfo.setAmount(payOrder.getAmount());
        payOrderInfo.setPayOrderId(String.valueOf(DateKit.currentTimeMillis()));
        payOrderInfo.setWayCodeType(PayOrderInfo4Device.BOARD_TYPE_CANCEL); // 取消收款播报

        try {
            // 查询云打印设备
            List<JSONObject> printList = mchStoreDeviceService.selectAvailableDeviceList(payOrder.getMchNo(), payOrder.getStoreId(),
                    Arrays.asList( DeviceProvideConfig.DEVICE_TYPE_PRINTER));

            // 查询云喇叭设备
            List<JSONObject> speakList = mchStoreDeviceService.selectAvailableDeviceList(payOrder.getMchNo(), payOrder.getStoreId(),
                    Arrays.asList(DeviceProvideConfig.DEVICE_TYPE_SPEAKER));
            if (CollUtil.isNotEmpty(speakList)) {
                // 绑定类型为 【门店】 或 【已绑定下单码牌】
                speakList = speakList.stream()
                        .filter(item -> {
                            if (item.getByte("bindType") == MchStoreDevice.DEVICE_BIND_TYPE_STORE) {
                                return true;
                            }else if (item.getByte("bindType") == MchStoreDevice.DEVICE_BIND_TYPE_QRC) {
                                MchQrcDeviceRela rela = mchQrcDeviceRelaService.getOne(MchQrcDeviceRela.gw()
                                        .eq(MchQrcDeviceRela::getDeviceId, item.getString("deviceId"))
                                        .eq(MchQrcDeviceRela::getQrcId, payOrder.getQrcId())
                                );
                                if (rela != null) {
                                    return true;
                                }
                            }

                            return false;
                        })
                        .collect(Collectors.toList());
            }


            // 循环调用云喇叭设备播报
            for (JSONObject deviceParams : speakList) {
                logger.info("{}要播报的云喇叭设备ID：{}", logPrefix, deviceParams.getString("deviceId"));

                // 设备类型
                String provider = deviceParams.getString("provider");
                ISpeakerService speakerService = SpringBeansUtil.getBean(provider + "SpeakerService", ISpeakerService.class);
                if (null == speakerService) {
                    continue;
                }

                try {
                    speakerService.sendCustomMsg(deviceParams, payOrderInfo);
                    logger.info("{}云喇叭播报成功，设备厂商provider={}, payOderId={}", logPrefix, provider, payOrder.getPayOrderId());
                }catch (Exception e) {
                    logger.error("{}云喇叭播报失败，设备厂商provider={}, payOderId={}", logPrefix, provider, payOrder.getPayOrderId(), e);
                }
            }

            // 循环调用云打印设备播报
            for (JSONObject deviceParams : printList) {
                logger.info("{}要播报的云打印设备ID：{}", logPrefix, deviceParams.getString("deviceId"));

                // 设备类型
                String provider = deviceParams.getString("provider");
                IPrinterService printerService = SpringBeansUtil.getBean(provider + "PrinterService", IPrinterService.class);
                if (null == printerService) {
                    continue;
                }

                try {
                    printerService.sendCustomMsg(deviceParams, payOrderInfo);
                    logger.info("{}云打印防逃单播报成功，设备厂商provider={}, payOderId={}", logPrefix, provider, payOrder.getPayOrderId());
                }catch (Exception e) {
                    logger.error("{}云打印防逃单播报失败，设备厂商provider={}, payOderId={}", logPrefix, provider, payOrder.getPayOrderId(), e);
                }
            }

        } catch (Exception e) {
            logger.error("error", e);
        }
    }

    /** 通过UA获取银联app标志 **/
    private static final String APPUPIDENTIFIER_REGEX = "UnionPay\\/\\d{1,2}\\.\\d{1,2} [A-Za-z0-9]+";
    private String getAppUpIdentifier(){

        Matcher matcher = Pattern.compile(APPUPIDENTIFIER_REGEX).matcher(request.getHeader("User-Agent"));
        if(matcher.find()){
            return matcher.group();
        }

        return null;
    }







}
