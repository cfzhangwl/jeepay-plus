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
package com.jeequan.jeepay.mch.ctrl.applyment;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.thread.ThreadUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.components.mq.model.ResetIsvMchAppInfoConfigMQ;
import com.jeequan.jeepay.components.mq.vender.IMQSender;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.paychannel.*;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.IsvChannelConfig;
import com.jeequan.jeepay.core.model.applyment.ApplymentBasicInfo;
import com.jeequan.jeepay.core.model.applyment.AutoConfigMchAppPayInfoResult;
import com.jeequan.jeepay.core.model.params.IsvParams;
import com.jeequan.jeepay.core.model.params.hmpay.HmpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.yeepay.YeepayIsvParams;
import com.jeequan.jeepay.core.model.params.yspay.YspayIsvParams;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SeqKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.*;
import com.jeequan.jeepay.thirdparty.service.ConfigContextQueryService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/***
* 进件管理
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/12/27 15:26
*/
@RestController
@RequestMapping("/api/mchApplyments")
public class MchApplymentController extends CommonCtrl {

    @Autowired private MchInfoService mchInfoService;
    @Autowired private MchApplymentService mchApplymentService;
    @Autowired private PayInterfaceDefineService payInterfaceDefineService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private RateConfigService rateConfigService;
    @Autowired private IsvInfoService isvInfoService;
    @Autowired private AgentInfoService agentInfoService;
    @Autowired private MchStoreService mchStoreService;
    @Autowired private MchAppService mchAppService;
    @Autowired private IMQSender mqSender;
    @Autowired private ConfigContextQueryService configContextQueryService;

    /** 查询列表（左连接支付接口， 用于app端的显示） **/
    @PreAuthorize("hasAuthority('ENT_MCH_APPLYMENT_LIST')")
    @GetMapping("/listByLeftJoinIfCode")
    public ApiRes listByLeftJoinIfCode() {

        MchInfo mchInfo = mchInfoService.getById(getCurrentMchNo());
        if(mchInfo == null || mchInfo.getState() != CS.YES || mchInfo.getType() != CS.MCH_TYPE_ISVSUB){
            return ApiRes.ok(new ArrayList<>());
        }

        IsvInfo isvInfo = isvInfoService.getById(mchInfo.getIsvNo());
        if(isvInfo == null || isvInfo.getState() != CS.YES){
            return ApiRes.ok(new ArrayList<>());
        }

        Map<String, PayInterfaceDefine> allMap = new HashMap<>();
        payInterfaceDefineService
                .list(PayInterfaceDefine.gw()
                    .select(PayInterfaceDefine::getIfCode, PayInterfaceDefine::getBgColor, PayInterfaceDefine::getIcon, PayInterfaceDefine::getIfName, PayInterfaceDefine::getRemark)
                    .eq(PayInterfaceDefine::getState, CS.YES)
                    .eq(PayInterfaceDefine::getIsSupportApplyment, CS.YES))
                .stream().forEach(r -> {

                        PayInterfaceConfig config = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.ISV, mchInfo.getIsvNo(), r.getIfCode());
                        if(config == null || config.getState() == CS.NO){ // 服务商状态不可用
                            return;
                        }

                        r.addExt("applyState", MchApplyment.STATE_SAVE); // 未发起
                        allMap.put(r.getIfCode(), r);
                });

        // 查询所有的进件集合
        mchApplymentService.list(MchApplyment.gw().eq(MchApplyment::getMchNo, getCurrentMchNo())).stream().forEach(item -> {

            PayInterfaceDefine record = allMap.get(item.getIfCode());
            if(record == null){
                return ;
            }

            record.addExt("applyId", item.getApplyId()); // 申请编号
            record.addExt("applyState", item.getState()); //
            record.addExt("applyErrorInfo", item.getApplyErrorInfo());
        });


        return ApiRes.ok(allMap.values());
    }

    @PreAuthorize("hasAuthority('ENT_MCH_APPLYMENT_LIST')")
    @GetMapping
    public ApiRes list() {
        MchApplyment searchRecord = getObject(MchApplyment.class);
        LambdaQueryWrapper<MchApplyment> queryWrapper = new LambdaQueryWrapper<>();

        // 商户号
        queryWrapper.eq(MchApplyment::getMchNo, getCurrentMchNo());

        // 进件商户名
        queryWrapper.like(StringUtils.isNotEmpty(searchRecord.getMchFullName()), MchApplyment::getMchFullName, searchRecord.getMchFullName());
        // 商户类型
        queryWrapper.eq(searchRecord.getMerchantType() != null, MchApplyment::getMerchantType, searchRecord.getMerchantType());
        // 状态
        queryWrapper.eq(searchRecord.getState() != null, MchApplyment::getState, searchRecord.getState());

        // 渠道
        queryWrapper.eq(StringUtils.isNotEmpty(searchRecord.getIfCode()), MchApplyment::getIfCode, searchRecord.getIfCode());

        // 多合一搜索
        if(StringUtils.isNotEmpty(getValString("unionSearchId"))){
            queryWrapper.and(wr ->
                    wr.like(MchApplyment::getApplyId, getValString("unionSearchId"))
                            .or().like(MchApplyment::getMchFullName, getValString("unionSearchId"))
            );
        }

        // 时间搜索
        Date[] searchDateRange = searchRecord.buildQueryDateRange();
        queryWrapper.ge(searchDateRange[0] != null, MchApplyment::getCreatedAt, searchDateRange[0]);
        queryWrapper.le(searchDateRange[1] != null, MchApplyment::getCreatedAt, searchDateRange[1]);

        queryWrapper.orderByDesc(MchApplyment::getCreatedAt); // 按照时间倒叙
        IPage<MchApplyment> pages = mchApplymentService.page(getIPage(), queryWrapper);

        // 列表中所有接口代码
        ArrayList<String> ifCodeList = new ArrayList<>();
        pages.getRecords().stream().forEach(item -> {
            ifCodeList.add(item.getIfCode());
        });
        // 接口代码配置
        if (CollectionUtils.isNotEmpty(ifCodeList)) {
            HashMap<String, PayInterfaceDefine> defineMap = new HashMap<>();
            payInterfaceDefineService.list(PayInterfaceDefine.gw()
                    .select(PayInterfaceDefine::getIfCode, PayInterfaceDefine::getBgColor, PayInterfaceDefine::getIcon, PayInterfaceDefine::getIfName)
                    .in(PayInterfaceDefine::getIfCode, ifCodeList)
            ).stream().forEach(item -> {
                defineMap.put(item.getIfCode(), item);
            });
            pages.getRecords().stream().forEach(item -> {
                PayInterfaceDefine define = defineMap.get(item.getIfCode());
                if (define == null) {
                    return;
                }
                item.addExt("bgColor", define.getBgColor());
                item.addExt("icon", define.getIcon());
                item.addExt("ifName", define.getIfName());
            });
        }

        return ApiRes.page(pages);
    }

    @PreAuthorize("hasAuthority('ENT_MCH_APPLYMENT_GET_INFO')")
    @GetMapping("/channelState/{recordId}")
    public ApiRes channelState(@PathVariable("recordId") String recordId) {
        MchApplyment record = mchApplymentService.getById(recordId);

        if(record == null){
             throw new BizException("数据不存在");
        }

        // 只有 1 4 5 需要查询
        if(record.getState() != MchApplyment.STATE_AUDITING &&
                record.getState() != MchApplyment.STATE_WAIT_VERIFY &&  record.getState() != MchApplyment.STATE_WAIT_SIGN){
            throw new BizException("当前状态无需查询");
        }

        IIsvmchApplymentService isvmchApplymentService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(record.getIfCode()) + "MchApplymentService", IIsvmchApplymentService.class);

        // 调起进件接口
        com.jeequan.jeepay.core.entity.MchApplyment applymentResultByRPC = isvmchApplymentService.query(record);
        MchApplyment applymentResult = new MchApplyment();
        BeanUtils.copyProperties(applymentResultByRPC, applymentResult);


        // 当状态发生了变化时
        if(!record.getState().equals(applymentResult.getState())){

            // 更新数据
            applymentResult.setApplyId(recordId);
            applymentResult.setLastApplyAt(new Date());
            mchApplymentService.updateById(applymentResult);

            // 自动配置商户应用参数，进件成功 && 自动配置应用不为空
            if (applymentResult.getState() == MchApplyment.STATE_SUCCESS && StringUtils.isNotBlank(record.getAutoConfigMchAppId())) {
                AutoConfigMchAppPayInfoResult result = mchApplymentService.autoConfigMchAppPayInfo(record.getApplyId(), null, false);

                // 参数配置成功，mq更新参数
                if (result.getParamsState() == CS.YES) {
                    mqSender.send(ResetIsvMchAppInfoConfigMQ.build(ResetIsvMchAppInfoConfigMQ.RESET_TYPE_MCH_APP, null, result.getMchNo(), result.getAppId()));
                }

                // 斗拱渠道执行支付宝、微信实名认证
                String applyIfCode = JeepayKit.getIfCodeOrigin(record.getIfCode());
                if (CS.IF_CODE.DGPAY.equals(applyIfCode)) {
                    IDgApplymentApiService dgApplymentApiService = SpringBeansUtil.getBean(applyIfCode + "ApplymentApiService", IDgApplymentApiService.class);
                    if (dgApplymentApiService != null) {
                        // 异步调用实名认证
                        ThreadUtil.execAsync(() -> {
                            // 支付宝实名认证
                            dgApplymentApiService.alipayRealName(record);
                            // 微信实名认证
                            dgApplymentApiService.wechatRealName(record);
                        });
                    }
                }
            }
        }
        return ApiRes.ok(applymentResult);
    }


    @PreAuthorize("hasAnyAuthority('ENT_MCH_APPLYMENT_VIEW', 'ENT_MCH_APPLYMENT_EDIT')")
    @GetMapping("/{recordId}")
    public ApiRes detail(@PathVariable("recordId") String recordId) {
        Byte originData = getValByteDefault("originData", CS.NO);
        MchApplyment record = null;
        if (CS.NO == originData) {
            record = mchApplymentService.getInfoById(recordId);
        }else {
            record = mchApplymentService.getById(recordId);
        }
        if(record == null || !record.getMchNo().equals(getCurrentMchNo())){
            return ApiRes.ok(null);
        }
        return ApiRes.ok(record);
    }

    /** 获取合并的进件信息 **/
    @GetMapping("/mergeApplyDetailInfos")
    public ApiRes mergeApplyDetailInfos() {

        // 指定记录中读取
        String fixApplyId = getValString("fixApplyId");

        // 当前进件页面操作的 ifCode
        String currentPageIfCode = getValString("currentPageIfCode");

        ApplymentBasicInfo result = new ApplymentBasicInfo();

        String mergeIfCode = "";

        List<MchApplyment> mergeList = mchApplymentService.list(MchApplyment.gw()
                .select( MchApplyment::getIfCode, MchApplyment::getApplyDetailInfo)
                .eq(StringUtils.isNotEmpty(fixApplyId), MchApplyment::getApplyId, fixApplyId)
                .eq(MchApplyment::getMchNo, getCurrentMchNo()));

        // 1. 获取到 读取到的列表数据
        for (MchApplyment info : mergeList) {
            mergeIfCode = info.getIfCode();
        }

        // 2. 包含fixApplyId 的话， 为：读取副本 操作   && 读取到的和 当前是同一个接口的
        if(StringUtils.isNotEmpty(fixApplyId) && mergeList.size() > 0 && StringUtils.isNotEmpty(mergeIfCode) && mergeIfCode.equals(currentPageIfCode)){

            result = JSON.parseObject(mergeList.get(0).getApplyDetailInfo(), ApplymentBasicInfo.getImplInfoClass(currentPageIfCode));

            result.setPaywayFeeList(null); // 清空费率信息
            result.setUploadImgCache(null); // 清空： 上传图片的缓存信息
            return ApiRes.ok(result);
        }

        // 其他 智能读取 场景 。
        for (MchApplyment info : mergeList) {
            if (StringUtils.isNotEmpty(info.getApplyDetailInfo())) {
                ApplymentBasicInfo bean = JSON.parseObject(info.getApplyDetailInfo(), ApplymentBasicInfo.class);
                BeanUtils.copyProperties(bean, result); // 合并信息
            }
        }

        // 点击智能读取，mcc，areacode，bankcode因不通用，可不用读取
        result.setMccCode(null);
        result.setAreaCode(null);
        result.setCompanyAccountBankBranchAreaCode(null);
        result.setSettAccountBankBranchAreaCode(null);
        result.setPaywayFeeList(null); // 清空费率信息
        result.setUploadImgCache(null); // 清空： 上传图片的缓存信息
        return ApiRes.ok(result);
    }


    /** 首次发起进件申请 **/
    @PreAuthorize("hasAuthority('ENT_MCH_APPLYMENT_ADD')")
    @PostMapping
    public ApiRes firstApplyment(){

        MchApplyment record = getObject(MchApplyment.class);

        // 进件来源
        record.setApplyPageType(CS.SYS_ROLE_TYPE.MCH + "_" + getCurrentUser().getLoginType());

        record.setMchNo(getCurrentMchNo());

        // 通用检查项
        commonCheck(record.getMchNo(), record.getIfCode(), true);

        boolean isTempData = record.extv().getBooleanValue("isTempData"); // 是否保存为草稿

        MchInfo mchInfo = mchInfoService.getById(record.getMchNo());

        if(mchInfo == null || StringUtils.isEmpty(mchInfo.getIsvNo())){
            throw new BizException("请选择特约商户类型");
        }

        // 校验商户的进件费率
        ApplymentBasicInfo applymentBasicInfo = JSON.parseObject(record.getApplyDetailInfo(), ApplymentBasicInfo.class);
        if(applymentBasicInfo != null && applymentBasicInfo.getPaywayFeeList() != null){
            rateConfigService.checkFeeByMch(record.getMchNo(), "", record.getIfCode(), applymentBasicInfo.getPaywayFeeList());
        }

        // 判断是否创建新应用，创建新应用需同时更新自动配置应用appId
        String newAppObjectStr = getValString("newAppObject");
        if (StringUtils.isNotBlank(newAppObjectStr)) {
            JSONObject newAppObject = JSONObject.parseObject(newAppObjectStr);

            Boolean isAdd = newAppObject.getBoolean("isAdd");
            if (isAdd != null && isAdd) {
                MchApp mchApp = new MchApp();
                mchApp.setAppId(IdUtil.objectId());
                mchApp.setAppName(newAppObject.getString("appName"));
                mchApp.setMchNo(mchInfo.getMchNo());
                mchApp.setAgentNo(mchInfo.getAgentNo());
                mchApp.setTopAgentNo(mchInfo.getTopAgentNo());
                mchApp.setIsvNo(mchInfo.getIsvNo());
                mchApp.setDefaultFlag(CS.NO);
                mchApp.setState(CS.YES);
                mchApp.setAppSecret(RandomUtil.randomString(RandomUtil.BASE_CHAR.toUpperCase() + RandomUtil.BASE_CHAR_NUMBER, 128));
                mchAppService.save(mchApp);

                record.setAutoConfigMchAppId(mchApp.getAppId());
            }
        }

        // 设置名称
        record.setIfName(payInterfaceDefineService.getById(record.getIfCode()).getIfName());

        record.setApplyId(SeqKit.genMchApplymentApplyNo()); //生成申请单号
        record.setState(MchApplyment.STATE_SAVE); // 保存状态
        record.setIsvNo(mchInfo.getIsvNo());
        record.setAgentNo(mchInfo.getAgentNo());
        record.setTopAgentNo(mchInfo.getTopAgentNo());

        record.setEpUserId(mchInfo.getCreatedUid());
        record.setCreatedUid(getCurrentUser().getSysUserId());
        record.setCreatedBy(getCurrentUser().getSysUser().getRealname());

        mchApplymentService.save(record);

        if(isTempData){ // 保存草稿
            return ApiRes.ok();
        }

        // 是否在商户进件允许的时间范围内
        if(sysConfigService.queryMchApplymentTimeLimit()){
            throw new BizException("当前时间不允许进件，可进件时间范围为：" + sysConfigService.queryMchApplymentTime());
        }

        // 系统预审环节
        if(sysConfigService.queryMchApplymentPreAudit()){
            MchApplyment auditMchApplyment = new MchApplyment();
            auditMchApplyment.setApplyId(record.getApplyId());
            auditMchApplyment.setState(MchApplyment.STATE_WAIT_PRE_AUDITING); //系统预审
            mchApplymentService.updateById(auditMchApplyment);
            return ApiRes.ok();
        }

        // 调起接口
        IIsvmchApplymentService isvmchApplymentService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(record.getIfCode()) + "MchApplymentService", IIsvmchApplymentService.class);

        // 调起进件接口
        com.jeequan.jeepay.core.entity.MchApplyment applymentResultByRPC = isvmchApplymentService.firstApplyment(record);
        MchApplyment applymentResult = new MchApplyment();
        BeanUtils.copyProperties(applymentResultByRPC, applymentResult);


        // 更新数据
        applymentResult.setApplyId(record.getApplyId());
        applymentResult.setLastApplyAt(new Date());
        mchApplymentService.updateById(applymentResult);

        // 调起 进件接口

        // 返回了 审核中， 成功。 失败。 异常的情况认为是： 做失败处理。   异常最好在三方接口处理掉。

        // 审核中： 页面支持: 【查询最新状态】。

        // 驳回待修改：【查询最新状态】 【修改进件信息】 --》 修改接口、 补充进件、 重新进件 三选一。  根据上游渠道的不同调起的接口不一样。  接口内部消化吧。

        // 待验证、 待签约： 全部在备注信息中体现信息。 这种只能手动点击查询接口。  【查询最新状态】

        // 成功  修改进件信息（优先级低）

        // 失败 按照驳回待修改
        return ApiRes.ok();
    }

    /** 修改再次提交进件资料 **/
    @PreAuthorize("hasAuthority('ENT_MCH_APPLYMENT_EDIT')")
    @PutMapping("/{recordId}")
    public ApiRes rejectModify(@PathVariable("recordId") String recordId){

        MchApplyment dbRecord = mchApplymentService.getById(recordId);

        if(dbRecord == null || ( dbRecord.getState() != MchApplyment.STATE_REJECT_WAIT_MODIFY && dbRecord.getState() != MchApplyment.STATE_SAVE && dbRecord.getState() != MchApplyment.STATE_WAIT_PRE_AUDIT_REJECT )){
            throw new BizException("当前申请单状态不是待修改或草稿，无法继续。");
        }

        // 请求参数
        MchApplyment record = getObject(MchApplyment.class);

        // 通用检查项
        commonCheck(dbRecord.getMchNo(), dbRecord.getIfCode(), false);

        boolean isTempData = record.extv().getBooleanValue("isTempData"); // 是否保存为草稿

        // 校验商户的进件费率
        ApplymentBasicInfo applymentBasicInfo = JSON.parseObject(record.getApplyDetailInfo(), ApplymentBasicInfo.class);
        if(applymentBasicInfo != null && applymentBasicInfo.getPaywayFeeList() != null){
            rateConfigService.checkFeeByMch(record.getMchNo(), "", record.getIfCode(), applymentBasicInfo.getPaywayFeeList());
        }

        if(isTempData){
            record.setApplyId(recordId);
            mchApplymentService.updateById(record);
            return ApiRes.ok();
        }

        // 是否在商户进件允许的时间范围内
        if(sysConfigService.queryMchApplymentTimeLimit()){
            throw new BizException("当前时间不允许进件，可进件时间范围为：" + sysConfigService.queryMchApplymentTime());
        }

        // 预审核失败的修改 --> 待审核
        if(sysConfigService.queryMchApplymentPreAudit()){

            MchApplyment auditRecord = new MchApplyment();
            auditRecord.setApplyId(recordId);
            auditRecord.setApplyErrorInfo("");
            auditRecord.setApplyDetailInfo(record.getApplyDetailInfo());
            auditRecord.setState(MchApplyment.STATE_WAIT_PRE_AUDITING);
            mchApplymentService.updateById(auditRecord);
            return ApiRes.ok();
        }

        MchInfo mchInfo = mchInfoService.getById(dbRecord.getMchNo());

        if(mchInfo == null || StringUtils.isEmpty(mchInfo.getIsvNo())){
            throw new BizException("请选择特约商户类型");
        }

        // 更新DB数据， 重新发起申请
        record.setState(MchApplyment.STATE_SAVE);
        record.setApplyErrorInfo(""); //清空错误信息
        mchApplymentService.update(record, MchApplyment.gw().eq(MchApplyment::getApplyId, recordId).in(MchApplyment::getState,
                Arrays.asList(MchApplyment.STATE_SAVE, MchApplyment.STATE_REJECT_WAIT_MODIFY)));

        IIsvmchApplymentService isvmchApplymentService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(record.getIfCode()) + "MchApplymentService", IIsvmchApplymentService.class);

        // 重新获取最新数据
        dbRecord = mchApplymentService.getById(recordId);

        // 调起进件接口
        com.jeequan.jeepay.core.entity.MchApplyment applymentResultByRPC = isvmchApplymentService.rejectModify(dbRecord);
        MchApplyment applymentResult = new MchApplyment();
        BeanUtils.copyProperties(applymentResultByRPC, applymentResult);


        // 更新数据
        applymentResult.setApplyId(record.getApplyId());
        applymentResult.setLastApplyAt(new Date());
        mchApplymentService.updateById(applymentResult);

        return ApiRes.ok();
    }

    /** 通用校验： 商户 / 商户类型 / 服务商 / 接口开关 / 服务商参数配置开关  **/
    private void commonCheck(String mchNo, String ifCode, boolean checkHasRecord){

        MchInfo mchInfo = mchInfoService.getById(mchNo);

        if(mchInfo == null || mchInfo.getState() != CS.YES){
            throw new BizException("当前商户不可用");
        }

        if(mchInfo.getIsvNo() == null){

            throw new BizException("请选择特约商户");
        }

        IsvInfo isvInfo = isvInfoService.getById(mchInfo.getIsvNo());
        if(isvInfo == null || !isvInfo.getState().equals(CS.YES)){
            throw new BizException("当前服务商不可用");
        }

        PayInterfaceDefine payInterfaceDefine = payInterfaceDefineService.getById(ifCode);
        if(payInterfaceDefine == null || !payInterfaceDefine.getState().equals(CS.YES)){
            throw new BizException("当前支付接口不可用");
        }
        if (payInterfaceDefine.getIsSupportApplyment() != CS.YES || payInterfaceDefine.getIsOpenApplyment() != CS.YES) {
            throw new BizException("当前支付接口不支持或未开启进件");
        }

        PayInterfaceConfig payInterfaceConfig = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.ISV, isvInfo.getIsvNo(), ifCode);

        if(payInterfaceConfig == null || payInterfaceConfig.getState() != CS.YES){
            throw new BizException("当前服务商支付接口配置不可用");
        }
        if (payInterfaceConfig.getIsOpenApplyment() != CS.YES) {
            throw new BizException("当前服务商支付接口配置未开启进件");
        }

        // 存在代理商，校验代理商是否开启进件
        if (StringUtils.isNotBlank(mchInfo.getAgentNo())) {
            AgentInfo agentInfo = agentInfoService.getById(mchInfo.getAgentNo());
            if (agentInfo == null || agentInfo.getState() != CS.YES) {
                throw new BizException("当前代理商不可用");
            }

            // 全部上级代理商号
            List<String> parentAgentNoList = agentInfoService.queryAllParentAgentNo(agentInfo.getAgentNo());

            // 校验所有上级代理，其中有未开启进件的，则报错
            List<PayInterfaceConfig> agentIfConfigList = payInterfaceConfigService.list(PayInterfaceConfig.gw()
                    .select(PayInterfaceConfig::getInfoId, PayInterfaceConfig::getState, PayInterfaceConfig::getIsOpenApplyment)
                    .in(PayInterfaceConfig::getInfoId, parentAgentNoList)
                    .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.AGENT)
                    .eq(PayInterfaceConfig::getIfCode, ifCode)
            );
            if (CollUtil.isEmpty(agentIfConfigList)) {
                throw new BizException("当前代理商支付接口配置未开启进件");
            }
            for (PayInterfaceConfig agentIfConfig : agentIfConfigList) {
                if (agentIfConfig.getState() != CS.YES || agentIfConfig.getIsOpenApplyment() != CS.YES) {
                    throw new BizException("代理商【" + agentIfConfig.getInfoId() + "】支付接口配置未开启进件");
                }
            }

        }

        if(checkHasRecord){
            // 20220708 允许一个商户进件多次的情况
//            int count = mchApplymentService.count(MchApplyment.gw().eq(MchApplyment::getMchNo, mchNo).eq(MchApplyment::getIfCode, ifCode));
//            if(count > 0 ){
//                throw new BizException("该商户在当前通道已存在进件数据，不可再次发起");
//            }
        }
    }


    /** 预先校验当前商户是否可完成该通道的进件 **/
    @GetMapping("/applyPreCheck/{ifCode}")
    public ApiRes applyPreCheck(@PathVariable("ifCode") String ifCode){
        commonCheck(getCurrentMchNo(), ifCode, true);
        return ApiRes.ok();
    }



    /** 查询合同最新信息 **/
    @GetMapping("/channelSignInfo/{recordId}")
    public ApiRes channelSignInfo(@PathVariable("recordId") String recordId) {
        MchApplyment record = mchApplymentService.getById(recordId);

        if(record == null || !getCurrentMchNo().equals(record.getMchNo())){
            throw new BizException("数据不存在");
        }

        // 放置签约额外参数（用于标识是否重签等）
        record.addExt("extSignInfo", getValString("extSignInfo"));
        // 调起接口
        IIsvmchApplymentService isvmchApplymentService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(record.getIfCode()) + "MchApplymentService", IIsvmchApplymentService.class);
        return ApiRes.ok( isvmchApplymentService.signInfo(record));
    }


    /** 查询最新的微信开户意愿状态 **/
    @GetMapping("/channelWxOpenInfo/{recordId}")
    public ApiRes channelWxOpenInfo(@PathVariable("recordId") String recordId) {
        MchApplyment record = mchApplymentService.getById(recordId);

        if(record == null || !getCurrentMchNo().equals(record.getMchNo())){
            throw new BizException("数据不存在");
        }

        // 调起接口
        IIsvmchWxConfigService isvmchWxConfigService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(record.getIfCode()) + "IsvmchWxConfigService", IIsvmchWxConfigService.class);
        return ApiRes.ok( isvmchWxConfigService.wxOpenSignInfo(record));
    }


    /** 查询最新的支付宝开户意愿状态 **/
    @GetMapping("/channelAlipayOpenInfo/{recordId}")
    public ApiRes channelAlipayOpenInfo(@PathVariable("recordId") String recordId) {
        MchApplyment record = mchApplymentService.getById(recordId);

        if(record == null){
            throw new BizException("数据不存在");
        }

        // 调起接口
        IIsvmchAlipayConfigService isvmchAlipayConfigService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(record.getIfCode()) + "IsvmchAlipayConfigService", IIsvmchAlipayConfigService.class);

        // 避免报错
        if(isvmchAlipayConfigService == null){
            return ApiRes.ok();
        }

        return ApiRes.ok( isvmchAlipayConfigService.alipayOpenSignInfo(record));
    }


    /** 门店入驻 **/
    @PostMapping("/storeApplyment/{storeId}/{state}/{recordId}")
    public ApiRes storeApplyment(@PathVariable("storeId") String storeId, @PathVariable("state") Byte state, @PathVariable("recordId") String recordId) {

        MchApplyment dbRecord = mchApplymentService.getById(recordId);

        if (dbRecord == null || dbRecord.getState() != MchApplyment.STATE_SUCCESS) {
            throw new BizException("当前申请单状态不是成功，无法继续。");
        }
        MchStore mchStore = mchStoreService.getById(storeId);
        if (mchStore == null) {
            throw new BizException("所选门店不存在。");
        }
        if (StringUtils.isEmpty(mchStore.getStoreOuterImg()) || StringUtils.isEmpty(mchStore.getStoreInnerImg()) ||
                mchStore.getAreaCode() == null || StringUtils.isEmpty(mchStore.getStoreLogo()) || StringUtils.isEmpty(mchStore.getContactPhone())) {
            throw new BizException("所选门店信息不完整，请先将门店信息填写完整再发起入驻申请。");
        }

        IIsvmchStoreApplymentService isvmchStoreApplymentService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "MchStoreApplymentService", IIsvmchStoreApplymentService.class);

        // 调起进件接口
        com.jeequan.jeepay.core.entity.MchApplyment applymentResultByRPC = null;
        if (MchApplyment.STATE_AUDITING == state) {
            throw new BizException("门店正在审核中");
        }

        if (MchApplyment.STATE_REJECT_WAIT_MODIFY == state) {
            // 驳回待修改
            applymentResultByRPC = isvmchStoreApplymentService.storeApplymentModify(dbRecord, mchStore, getReqParamJSON());
        } else {
            applymentResultByRPC = isvmchStoreApplymentService.firstStoreApplyment(dbRecord, mchStore);
        }
        MchApplyment applymentResult = new MchApplyment();
        BeanUtils.copyProperties(applymentResultByRPC, applymentResult);
        applymentResult.setApplyId(recordId);
        // 状态不为失败时进行更新
        if (applymentResult.getState() != MchApplyment.STATE_REJECT_WAIT_MODIFY) {
            // db门店入驻信息
            String storeSuccResParameter = dbRecord.getStoreSuccResParameter();
            JSONArray jsonArray = new JSONArray();
            JSONArray arrayStore = getJSONArrayStore(jsonArray, storeSuccResParameter, storeId, applymentResult);

            applymentResult.setStoreSuccResParameter(arrayStore.toJSONString());
            // 不更新进件状态、渠道单号
            applymentResult.setState(null);
            applymentResult.setChannelApplyNo(null);
            // 更新数据
            mchApplymentService.updateById(applymentResult);
        }
        return ApiRes.ok();
    }

    /** 河马付门店入驻查询 **/
    @GetMapping("/storeApplyment/{recordId}")
    public ApiRes storeApplymentQuery(@PathVariable("recordId") String recordId) {

        MchApplyment dbRecord = mchApplymentService.getById(recordId);

        if (dbRecord == null || dbRecord.getState() != MchApplyment.STATE_SUCCESS) {
            throw new BizException("当前申请单状态不是成功，无法继续。");
        }

        // db入驻详情
        MchApplyment record = mchApplymentService.getById(recordId);

        IIsvmchStoreApplymentService isvmchStoreApplymentService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(record.getIfCode()) + "MchStoreApplymentService", IIsvmchStoreApplymentService.class);

        // 调起门店查询接口
        com.jeequan.jeepay.core.entity.MchApplyment applymentResultByRPC = isvmchStoreApplymentService.storeApplymentQuery(dbRecord);

        if (applymentResultByRPC == null) {
            return ApiRes.ok();
        }

        try {
            MchApplyment applymentResult = new MchApplyment();
            applymentResult.setApplyId(recordId);
            applymentResult.setStoreSuccResParameter(applymentResultByRPC.getStoreSuccResParameter());
            if (StringUtils.isNotEmpty(applymentResultByRPC.getSuccResParameter())) {
                applymentResult.setSuccResParameter(applymentResultByRPC.getSuccResParameter());
            }
            // 更新数据
            mchApplymentService.updateById(applymentResult);
        }catch (Exception e) {
            logger.error("门店入驻更新数据库门店信息失败，申请单号{}", recordId);
        }

        return ApiRes.ok(applymentResultByRPC.getStoreSuccResParameter());
    }

    public static JSONArray getJSONArrayStore(JSONArray jsonArray, String storeSuccResParameter, String storeId, MchApplyment applymentResult) {
        if (StringUtils.isEmpty(storeSuccResParameter)) {
            JSONObject storeJson = new JSONObject();
            storeJson.put("storeId", storeId);
            storeJson.put("store_no", applymentResult.getChannelApplyNo());
            storeJson.put("state", applymentResult.getState());
            jsonArray.add(storeJson);
            applymentResult.setStoreSuccResParameter(jsonArray.toJSONString());
        } else {
            jsonArray = JSONArray.parseArray(storeSuccResParameter);
            for (int i = 0; i < jsonArray.size(); i++) {
                JSONObject json = (JSONObject) jsonArray.get(i);
                if (storeId.equals(json.getString("storeId")) && applymentResult.getChannelApplyNo().equals(json.getString("store_no"))) {
                    jsonArray.remove(i);
                    break;
                }
            }
            JSONObject storeJson = new JSONObject();
            storeJson.put("storeId", storeId);
            storeJson.put("store_no", applymentResult.getChannelApplyNo());
            storeJson.put("state", applymentResult.getState());
            jsonArray.add(storeJson);
        }
        return jsonArray;
    }

    /**
     * @author: xiaoyu
     * @date: 2022/4/24 9:47
     * @describe: 河马付门店参数绑定
     */
    public void hmpaySubMchParamsModify(String configVal, String mchNo, String mchAppId) {
        try {

            MchApplyment mchApplyment = JSONObject.parseObject(configVal, MchApplyment.class);
            if (mchApplyment == null || StringUtils.isEmpty(mchApplyment.getChannelApplyNo())) {
                throw new BizException("参数为空！mchApplyment=" + mchApplyment);
            }
            if (StringUtils.isEmpty(mchApplyment.getStoreSuccResParameter())) {
                throw new BizException("门店信息为空！mchApplyment=" + mchApplyment);
            }

            // 获取到 服务商配置信息
            ConfigContextQueryService configContextQueryService = SpringBeansUtil.getBean(ConfigContextQueryService.class);

            HmpayIsvsubMchParams hmpayIsvsubMchParams = (HmpayIsvsubMchParams) configContextQueryService.queryIsvsubMchParams(mchNo, mchAppId, CS.IF_CODE.HMPAY);
            if (hmpayIsvsubMchParams == null) {
                hmpayIsvsubMchParams = new HmpayIsvsubMchParams();
            }
            PayInterfaceConfig updateRecord = new PayInterfaceConfig();
            // 门店信息
            hmpayIsvsubMchParams.setMchStoreConfig(mchApplyment.getStoreSuccResParameter());
            // 子商户号
            if (StringUtils.isEmpty(hmpayIsvsubMchParams.getSubAppId())) {
                hmpayIsvsubMchParams.setSubAppId(mchApplyment.getChannelApplyNo());
            }
            updateRecord.setIfParams(hmpayIsvsubMchParams.getJsonParams().toString());

            // 接口配置
            PayInterfaceConfig payInterfaceConfig = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.MCH_APP, mchAppId, mchApplyment.getIfCode());

            if (payInterfaceConfig != null) {
                updateRecord.setId(payInterfaceConfig.getId());
                payInterfaceConfigService.updateById(updateRecord);
            } else {

                updateRecord.setInfoType(CS.SYS_ROLE_TYPE.MCH_APP);
                updateRecord.setInfoId(mchAppId);
                updateRecord.setIfCode(mchApplyment.getIfCode());
                payInterfaceConfigService.save(updateRecord);

            }

        } catch (BizException e) {
            throw new BizException(e.getMessage());
        }
    }
    /**  动态获取微信收付通  银行支行列表 **/
    @GetMapping("/bankList/{mchNo}/{ifCode}")
    public ApiRes bankList(@PathVariable("mchNo") String mchNo, @PathVariable("ifCode") String ifCode){

        MchInfo mchInfo = mchInfoService.getById(getCurrentMchNo());
        if(mchInfo == null || StringUtils.isEmpty(mchInfo.getIsvNo())){
            throw new BizException("请选择特约商户类型");
        }

        String bankAliasCode = getValStringRequired("bankAliasCode");
        String cityCode = getValStringRequired("cityCode");

        IGetApplymentDataService getApplymentDataService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "GetApplymentDataService", IGetApplymentDataService.class);

        try {
            // 调起接口
            List<JSONObject> list = getApplymentDataService.getBankBranchInfo(mchInfo.getIsvNo(), bankAliasCode, cityCode);

            return ApiRes.ok(list);

        }catch (BizException e) {
            throw e;
        }
    }

    /** 富友  电子协议生成 **/
    @PostMapping("/elecContractGenerate/{recordId}")
    public ApiRes elecContractGenerate(@PathVariable("recordId") String recordId){

        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if(dbRecord == null || !getCurrentMchNo().equals(dbRecord.getMchNo()) || (dbRecord.getState() != MchApplyment.STATE_WAIT_SIGN && dbRecord.getState() != MchApplyment.STATE_WAIT_VERIFY)){
            throw new BizException("当前申请单状态错误，无法继续。");
        }

        IFuiouApplymentApiService fuiouApplymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IFuiouApplymentApiService.class);

        try {
            // 调起接口
            com.jeequan.jeepay.core.entity.MchApplyment applymentResult = fuiouApplymentApiService.elecContractGenerate(dbRecord);

            MchApplyment updateRecord = new MchApplyment();
            BeanUtils.copyProperties(applymentResult, updateRecord);

            // 更新数据
            updateRecord.setApplyId(recordId);
            mchApplymentService.updateById(updateRecord);

        }catch (BizException e) {
            throw e;
        }

        return ApiRes.ok(mchApplymentService.getById(recordId));
    }

    /** 富友  电子协议签署 **/
    @PostMapping("/elecContractSign/{recordId}")
    public ApiRes elecContractSign(@PathVariable("recordId") String recordId){

        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if(dbRecord == null || !getCurrentMchNo().equals(dbRecord.getMchNo()) || dbRecord.getState() != MchApplyment.STATE_WAIT_SIGN){
            throw new BizException("当前申请单状态不是待签约，无法继续。");
        }

        IFuiouApplymentApiService fuiouApplymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IFuiouApplymentApiService.class);

        try {
            // 调起接口
            com.jeequan.jeepay.core.entity.MchApplyment applymentResult = fuiouApplymentApiService.elecContractSign(dbRecord);

            MchApplyment updateRecord = new MchApplyment();
            BeanUtils.copyProperties(applymentResult, updateRecord);

            // 更新数据
            updateRecord.setApplyId(recordId);
            mchApplymentService.updateById(updateRecord);
        }catch (BizException e) {
            throw e;
        }

        return ApiRes.ok();
    }

    /** 富友  上传图片 **/
    @PostMapping("/fuiouUpload/{recordId}")
    public ApiRes fuiouUpload(@PathVariable("recordId") String recordId){

        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if(dbRecord == null || !getCurrentMchNo().equals(dbRecord.getMchNo()) || (dbRecord.getState() != MchApplyment.STATE_AUDITING &&
                dbRecord.getState() != MchApplyment.STATE_WAIT_SIGN && dbRecord.getState() != MchApplyment.STATE_FINISH_SIGN)){
            throw new BizException("当前申请单状态错误，无法继续。");
        }

        IFuiouApplymentApiService fuiouApplymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IFuiouApplymentApiService.class);

        try {
            // 调起接口
            boolean result = fuiouApplymentApiService.uploadImg(dbRecord);
            if (!result) {
                return ApiRes.customFail("图片上传失败");
            }

            // 上传成功，提交审核
            com.jeequan.jeepay.core.entity.MchApplyment applymentResult = fuiouApplymentApiService.attachConfirm(dbRecord);

            MchApplyment updateRecord = new MchApplyment();
            BeanUtils.copyProperties(applymentResult, updateRecord);

            // 更新数据
            updateRecord.setApplyId(recordId);
            mchApplymentService.updateById(updateRecord);

        }catch (BizException e) {
            throw e;
        }

        return ApiRes.ok();
    }

    /** 富友  提交审核 **/
    @PostMapping("/fuiouConfirm/{recordId}")
    public ApiRes fuiouConfirm(@PathVariable("recordId") String recordId){

        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if(dbRecord == null || !getCurrentMchNo().equals(dbRecord.getMchNo()) || (dbRecord.getState() != MchApplyment.STATE_AUDITING &&
                dbRecord.getState() != MchApplyment.STATE_WAIT_SIGN && dbRecord.getState() != MchApplyment.STATE_FINISH_SIGN)){
            throw new BizException("当前申请单状态错误，无法继续。");
        }

        IFuiouApplymentApiService fuiouApplymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IFuiouApplymentApiService.class);

        try {
            // 调起接口
            com.jeequan.jeepay.core.entity.MchApplyment applymentResult = fuiouApplymentApiService.attachConfirm(dbRecord);

            MchApplyment updateRecord = new MchApplyment();
            BeanUtils.copyProperties(applymentResult, updateRecord);

            // 更新数据
            updateRecord.setApplyId(recordId);
            mchApplymentService.updateById(updateRecord);

        }catch (BizException e) {
            throw e;
        }

        return ApiRes.ok();
    }

    /** 富友  富友微信参数配置 **/
    @PostMapping("/fuiouWxConfigSet/{recordId}")
    public ApiRes fuiouWxConfigSet(@PathVariable("recordId") String recordId){

        String jsapiPath = getValString("configWxPayBaseUrl");
        String subAppid = getValString("configWxBindAppId");
        String subscribeAppid = getValString("configWxSubscribeAppId");

        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if(dbRecord == null || !getCurrentMchNo().equals(dbRecord.getMchNo()) || (dbRecord.getState() != MchApplyment.STATE_WAIT_SIGN && dbRecord.getState() != MchApplyment.STATE_AUDITING
                && dbRecord.getState() != MchApplyment.STATE_SUCCESS && dbRecord.getState() != MchApplyment.STATE_FINISH_SIGN)){
            throw new BizException("当前申请单状态错误，无法继续。");
        }

        IFuiouApplymentApiService fuiouApplymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IFuiouApplymentApiService.class);

        try {
            // 调起接口
            fuiouApplymentApiService.wechatConfigSet(dbRecord, jsapiPath, subAppid, subscribeAppid);

        }catch (BizException e) {
            throw e;
        }

        return ApiRes.ok();
    }

    /** 富友  获取微信参数配置 **/
    @PostMapping("/fuiouWxConfigGet/{recordId}")
    public ApiRes fuiouWxConfigGet(@PathVariable("recordId") String recordId){

        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if(dbRecord == null || !getCurrentMchNo().equals(dbRecord.getMchNo()) || (dbRecord.getState() != MchApplyment.STATE_WAIT_SIGN && dbRecord.getState() != MchApplyment.STATE_WAIT_VERIFY
                && dbRecord.getState() != MchApplyment.STATE_SUCCESS && dbRecord.getState() != MchApplyment.STATE_FINISH_SIGN)){
            throw new BizException("当前申请单状态错误，无法继续。");
        }

        IFuiouApplymentApiService fuiouApplymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IFuiouApplymentApiService.class);

        try {
            // 调起接口
            String wechatConfig = fuiouApplymentApiService.wechatConfigGet(dbRecord);
            return ApiRes.ok(JSONObject.parseObject(wechatConfig));
        }catch (BizException e) {
            throw e;
        }

    }

    /** 斗拱 实名认证 **/
    @PostMapping("/dgpayRealName/{recordId}/{applyType}")
    public ApiRes dgpayRealName(@PathVariable("recordId") String recordId, @PathVariable("applyType") String applyType){
        JSONObject paramJSON = getReqParamJSON();
        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if(dbRecord == null || (dbRecord.getState() != MchApplyment.STATE_WAIT_SIGN && dbRecord.getState() != MchApplyment.STATE_WAIT_VERIFY
                && dbRecord.getState() != MchApplyment.STATE_SUCCESS && dbRecord.getState() != MchApplyment.STATE_FINISH_SIGN)){
            throw new BizException("当前申请单状态错误，无法继续。");
        }

        IDgApplymentApiService dgApplymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IDgApplymentApiService.class);

        try {
            dbRecord.setApplyDetailInfo(paramJSON.toString());

            ChannelRetMsg channelRetMsg = new ChannelRetMsg();
            // 支付宝实名认证
            if (CS.IF_CODE.ALIPAY.equals(applyType)) {
                channelRetMsg = dgApplymentApiService.alipayRealName(dbRecord);
            }else if (CS.IF_CODE.WXPAY.equals(applyType)) {
                channelRetMsg = dgApplymentApiService.wechatRealName(dbRecord);
            }
            return ApiRes.ok(channelRetMsg);
        }catch (BizException e) {
            logger.error(e.getMessage());
            throw new BizException("实名认证异常");
        }
    }


    /** 获取银行编码 **/
    @GetMapping("/bankCode/{ifCode}")
    public ApiRes getBankCode(@PathVariable("ifCode") String ifCode) {

        JSONObject queryParams = getReqParamJSON();

        IApplymentResourceService applymentResourceService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "ApplymentResourceService", IApplymentResourceService.class);

        IPage<JSONObject> page = applymentResourceService.getBankCode(ifCode, getIPage(), queryParams);

        return ApiRes.page(page);
    }

    /** 获取地区信息 **/
    @GetMapping("/areaCode/{ifCode}")
    public ApiRes getAreaCode(@PathVariable("ifCode") String ifCode) {
        JSONObject queryParams = getReqParamJSON();
        MchInfo mchInfo = mchInfoService.getById(getCurrentMchNo());
        if (mchInfo == null || StringUtils.isEmpty(mchInfo.getIsvNo())) {
            throw new BizException("请选择特约商户类型");
        }

        // 服务商参数
        IsvParams isvParams = configContextQueryService.queryIsvParams(mchInfo.getIsvNo(), ifCode);
        IApplymentResourceService applymentResourceService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "ApplymentResourceService", IApplymentResourceService.class);
        List<JSONObject> list = applymentResourceService.getAreaCode(isvParams, queryParams);
        return ApiRes.ok(list);
    }

    /** 拉卡拉获取银行信息列表 **/
    @GetMapping("/getLklBankList/{areaCode}")
    public ApiRes getLklBankList(@PathVariable("areaCode") String areaCode) {
        try {
            String result = null;
            if (StringUtils.isNotEmpty(areaCode)) {
                String bankName = getValStringDefault("bankName", "");
                result = HttpRequest.get("https://tkapi.lakala.com/registration/bank?areaCode=" + areaCode + "&bankName=" + bankName).execute().body();
            }
            return ApiRes.ok(result);
        }catch (Exception e) {
            throw new BizException(e.getMessage());
        }
    }

    /** 银盛  上传图片 **/
    @PostMapping("/yspayUpload/{recordId}")
    public ApiRes yspayUpload(@PathVariable("recordId") String recordId){
        JSONObject paramJSON = getReqParamJSON();
        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if(dbRecord == null || (dbRecord.getState() != MchApplyment.STATE_AUDITING && dbRecord.getState() != MchApplyment.STATE_WAIT_VERIFY &&
                dbRecord.getState() != MchApplyment.STATE_WAIT_SIGN && dbRecord.getState() != MchApplyment.STATE_FINISH_SIGN)){
            throw new BizException("当前申请单状态错误，无法继续。");
        }
        IYsApplymentApiService ysApplymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IYsApplymentApiService.class);
        String respJSONStr = "";
        try {
            // 更新参数
            dbRecord.setApplyDetailInfo(paramJSON.toJSONString());

            // 调起接口
            com.jeequan.jeepay.core.entity.MchApplyment mchApplymentImg = ysApplymentApiService.uploadImg(dbRecord);

            respJSONStr = mchApplymentImg.getChannelVar1();

            MchApplyment updateRecord = new MchApplyment();
            updateRecord.setApplyDetailInfo(dbRecord.getApplyDetailInfo());
            BeanUtils.copyProperties(mchApplymentImg, updateRecord);

            // 更新数据
            updateRecord.setApplyId(recordId);
            mchApplymentService.updateById(updateRecord);

        }catch (BizException e) {
            throw e;
        }

        return ApiRes.ok(respJSONStr);
    }

    /** 银盛  资料确认 **/
    @PostMapping("/yspayConfirm/{recordId}")
    public ApiRes yspayConfirm(@PathVariable("recordId") String recordId){
        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if(dbRecord == null || (dbRecord.getState() != MchApplyment.STATE_AUDITING && dbRecord.getState() != MchApplyment.STATE_WAIT_VERIFY &&
                dbRecord.getState() != MchApplyment.STATE_WAIT_SIGN && dbRecord.getState() != MchApplyment.STATE_FINISH_SIGN)){
            throw new BizException("当前申请单状态错误，无法继续。");
        }
        IYsApplymentApiService ysApplymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IYsApplymentApiService.class);
        String respJSONStr = "";
        try {

            // 提交审核
            com.jeequan.jeepay.core.entity.MchApplyment applymentResult = ysApplymentApiService.attachConfirm(dbRecord);

            respJSONStr = applymentResult.getApplyErrorInfo();

            MchApplyment updateRecordAudit = new MchApplyment();
            BeanUtils.copyProperties(applymentResult, updateRecordAudit);

            // 更新数据
            updateRecordAudit.setApplyId(recordId);
            mchApplymentService.updateById(updateRecordAudit);

        }catch (BizException e) {
            throw e;
        }

        return ApiRes.ok(respJSONStr);
    }

    /** 银盛 发起合同签约 **/
    @PostMapping("/ysSignApply/{recordId}")
    public ApiRes ysSignApply(@PathVariable("recordId") String recordId) {

        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if (dbRecord == null || dbRecord.getState() != MchApplyment.STATE_SUCCESS) {
            throw new BizException("请刷新当前申请单状态，该申请单当前状态无法执行该操作。");
        }

        IYsApplymentApiService ysApplymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IYsApplymentApiService.class);

        // 调起接口
        com.jeequan.jeepay.core.entity.MchApplyment applymentResult = ysApplymentApiService.signApply(getReqParamJSON(), dbRecord);

        // 更新商户费率配置
        MchApplyment updateRecordAudit = new MchApplyment();
        BeanUtils.copyProperties(applymentResult, updateRecordAudit);

        // 更新数据
        updateRecordAudit.setApplyId(recordId);
        mchApplymentService.updateById(updateRecordAudit);

        return ApiRes.ok(applymentResult.getChannelVar2());
    }

    /** 银盛 查询合同签约状态 **/
    @PostMapping("/ysSignQuery/{recordId}")
    public ApiRes ysSignQuery(@PathVariable("recordId") String recordId) {

        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if (dbRecord == null || dbRecord.getState() != MchApplyment.STATE_SUCCESS) {
            throw new BizException("请刷新当前申请单状态，该申请单当前状态无法执行该操作。");
        }

        // 获取当前进件签约信息，未发起签约时为空
        if (StringUtils.isBlank(dbRecord.getChannelVar2())) {
            return ApiRes.ok();
        }

        IYsApplymentApiService ysApplymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IYsApplymentApiService.class);

        // 调起接口
        com.jeequan.jeepay.core.entity.MchApplyment applymentResult = ysApplymentApiService.signQuery(dbRecord);

        // 更新商户费率配置
        MchApplyment updateRecordAudit = new MchApplyment();
        BeanUtils.copyProperties(applymentResult, updateRecordAudit);

        // 更新数据
        updateRecordAudit.setApplyId(recordId);
        mchApplymentService.updateById(updateRecordAudit);

        return ApiRes.ok(applymentResult.getChannelVar2());
    }

    /** 银盛 签约重发 **/
    @PostMapping("/ysSignSendAgain/{recordId}")
    public ApiRes ysSignSendAgain(@PathVariable("recordId") String recordId) {

        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if (dbRecord == null || dbRecord.getState() != MchApplyment.STATE_SUCCESS) {
            throw new BizException("请刷新当前申请单状态，该申请单当前状态无法执行该操作。");
        }

        IYsApplymentApiService ysApplymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IYsApplymentApiService.class);

        // 调起接口
        com.jeequan.jeepay.core.entity.MchApplyment applymentResult = ysApplymentApiService.signSendAgain(getReqParamJSON(), dbRecord);

        // 更新数据
        MchApplyment updateRecordAudit = new MchApplyment();
        updateRecordAudit.setApplyId(recordId);
        mchApplymentService.updateById(updateRecordAudit);

        return ApiRes.ok(applymentResult.getChannelVar2());
    }

    /**
     * 进件类 继承自IApplymentResourceService
     * type 自定义业务种类 获取商户号和json数据对象进行特定操作
     * 现用于：国通星驿付安心签签署
     **/
    @PostMapping("iApplyRes/sendPubRequst/{ifCode}")
    public ApiRes sendPubRequst(@PathVariable("ifCode") String ifCode) {
        // 获取业务类型，用于前端调一个接口可执行不同的逻辑 不必传
        String type = getValString("operationType");
        // 获取当前商户信息
        String mchNo = getCurrentMchNo();
        String applyId = getValString("applyId");
        String jsonStr = getValStringRequired("jsonStr");
        IApplymentResourceService applymentResourceService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "ApplymentResourceService", IApplymentResourceService.class);
        return ApiRes.ok(applymentResourceService.sendPubRequst(ifCode, type, mchNo, applyId, jsonStr));
    }

    /** 乐刷 开通业务 **/
    @PostMapping("/leshuapayConfigOpen/{recordId}")
    public ApiRes leshuapayConfigOpen(@PathVariable("recordId") String recordId) {
        JSONObject paramJSON = getReqParamJSON();
        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if (dbRecord == null || (dbRecord.getState() != MchApplyment.STATE_SUCCESS)) {
            throw new BizException("当前申请单状态错误，无法继续，只有进件成功，才能进行业务开通。");
        }
        ILeshuaApplymentApiService leshuaApplymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", ILeshuaApplymentApiService.class);
        try {
            dbRecord.setApplyDetailInfo(paramJSON.toString());
            com.jeequan.jeepay.core.entity.MchApplyment mchApplyment = leshuaApplymentApiService.leshuapayConfigOpen(dbRecord);
            // 更新数据
            MchApplyment updateRecord = new MchApplyment();
            BeanUtils.copyProperties(mchApplyment, updateRecord);
            updateRecord.setApplyId(recordId);
            mchApplymentService.updateById(updateRecord);
            return ApiRes.ok();
        } catch (BizException e) {
            throw e;
        }
    }


    /** 斗拱 分账配置 **/
    @PostMapping("/dgpayConfigOpen/{recordId}")
    public ApiRes dgpayConfigOpen(@PathVariable("recordId") String recordId){
        JSONObject paramJSON = getReqParamJSON();
        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if(dbRecord == null || (dbRecord.getState() != MchApplyment.STATE_WAIT_SIGN && dbRecord.getState() != MchApplyment.STATE_WAIT_VERIFY
                && dbRecord.getState() != MchApplyment.STATE_SUCCESS && dbRecord.getState() != MchApplyment.STATE_FINISH_SIGN)){
            throw new BizException("当前申请单状态错误，无法继续。");
        }

        IDgApplymentApiService dgApplymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IDgApplymentApiService.class);
        try {
            com.jeequan.jeepay.core.entity.MchApplyment mchApplyment = dgApplymentApiService.dgpayConfigOpen(dbRecord, paramJSON);
            // 状态未改为待验证 则抛出错误信息
            if (StringUtils.isNotEmpty(mchApplyment.getApplyErrorInfo())) {
                return ApiRes.customFail(mchApplyment.getApplyErrorInfo());
            }
            // 更新数据
            if (StringUtils.isNotEmpty(mchApplyment.getChannelVar1())) {
                MchApplyment updateRecord = new MchApplyment();
                updateRecord.setApplyId(recordId);
                // 不为空更新状态
                if (mchApplyment.getState() != null) {
                    updateRecord.setState(mchApplyment.getState());
                }
                updateRecord.setChannelVar1(mchApplyment.getChannelVar1());
                mchApplymentService.updateById(updateRecord);
            }
            // 不为空返回结果
            if (StringUtils.isNotEmpty(mchApplyment.getChannelVar2())) {
                return ApiRes.ok(mchApplyment.getChannelVar2());
            }
            return ApiRes.ok();
        }catch (BizException e) {
            throw e;
        }
    }

    /** 斗拱 分账配置查询 **/
    @GetMapping("/dgpayConfigOpenQuery/{recordId}")
    public ApiRes dgpayConfigOpenQuery(@PathVariable("recordId") String recordId){
        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if(dbRecord == null || (dbRecord.getState() != MchApplyment.STATE_WAIT_SIGN && dbRecord.getState() != MchApplyment.STATE_WAIT_VERIFY
                && dbRecord.getState() != MchApplyment.STATE_SUCCESS && dbRecord.getState() != MchApplyment.STATE_FINISH_SIGN)){
            throw new BizException("当前申请单状态错误，无法继续。");
        }

        IDgApplymentApiService dgApplymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IDgApplymentApiService.class);

        try {

            com.jeequan.jeepay.core.entity.MchApplyment mchApplyment = dgApplymentApiService.dgpayConfigOpenQuery(dbRecord);
            // 状态未改为待验证 则抛出错误信息
            if (StringUtils.isNotEmpty(mchApplyment.getApplyErrorInfo())) {
                return ApiRes.customFail(mchApplyment.getApplyErrorInfo());
            }
            return ApiRes.ok(mchApplyment.getChannelVar2());
        }catch (BizException e) {
            throw e;
        }

    }

    /** 进件api  **/
    @PostMapping("/applymentNextBiz/{applyId}")
    public ApiRes applymentNextBiz(@PathVariable("applyId") String applyId) {
        String method = getValStringRequired("method");
        JSONObject paramJSON = getReqParamJSON();

        try {
            MchApplyment mchApplyment = mchApplymentService.getById(applyId);

            IApplymentApiService applymentApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(mchApplyment.getIfCode()) + "ApplymentApiService", IApplymentApiService.class);
            com.jeequan.jeepay.core.entity.MchApplyment applymentResultByRPC = applymentApiService.entry(method, mchApplyment, paramJSON);

            // 更新数据
            MchApplyment applymentResult = new MchApplyment();
            BeanUtils.copyProperties(applymentResultByRPC, applymentResult);
            applymentResult.setApplyId(applyId);
            mchApplymentService.updateById(applymentResult);

            return ApiRes.ok(applymentResult);
        } catch (Exception e) {
            throw new BizException(e.getMessage());
        }
    }

    /** 获取服务商渠道配置参数 **/
    @GetMapping("/getIsvChannelConfig/{mchNo}/{ifCode}")
    public ApiRes applyPregetIsvChannelConfigCheck(@PathVariable("mchNo") String mchNo, @PathVariable("ifCode") String ifCode) {

        // 已过校验，跳过校验步骤

        // 商户信息
        MchInfo mchInfo = mchInfoService.getById(getCurrentMchNo());
        // 服务商信息
        IsvInfo isvInfo = isvInfoService.getById(mchInfo.getIsvNo());
        // 渠道配置
        PayInterfaceConfig payInterfaceConfig = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.ISV, isvInfo.getIsvNo(), ifCode);
        // 返回渠道配置参数
        IsvChannelConfig channelConfig = JSONObject.parseObject(payInterfaceConfig.getIfParams(), IsvChannelConfig.class);
        if (channelConfig != null && StringUtils.isNotEmpty(channelConfig.getOperationalType())) {
            return ApiRes.ok(channelConfig);
        }
        return ApiRes.ok();
    }

    /** 服务商展示返回参数接口 **/
    @GetMapping("/getParamsIsvToBack/{mchNo}/{ifCode}")
    public ApiRes getParamsIsvToBack(@PathVariable("mchNo") String mchNo, @PathVariable("ifCode") String ifCode) {

        // 商户信息
        MchInfo mchInfo = mchInfoService.getById(getCurrentMchNo());
        // 服务商信息
        IsvInfo isvInfo = isvInfoService.getById(mchInfo.getIsvNo());
        // 渠道配置
        PayInterfaceConfig payInterfaceConfig = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.ISV, isvInfo.getIsvNo(), ifCode);

        // 银盛渠道返回参数
        if (CS.IF_CODE.YSPAY.equals(JeepayKit.getIfCodeOrigin(ifCode))) {
            // 返回渠道配置参数
            YspayIsvParams isvParams = JSONObject.parseObject(payInterfaceConfig.getIfParams(), YspayIsvParams.class);
            if (isvParams != null){
                return ApiRes.ok(isvParams.getYsFeeConfig(isvParams));
            }
        } else if (CS.IF_CODE.YEEPAY.equals(JeepayKit.getIfCodeOrigin(ifCode))) {
            // 返回渠道配置参数
            YeepayIsvParams isvParams = JSONObject.parseObject(payInterfaceConfig.getIfParams(), YeepayIsvParams.class);
            if (isvParams != null){
                return ApiRes.ok(isvParams.getShowConfig(isvParams));
            }
        }
        return ApiRes.ok();
    }

    /** 渠道接口请求 **/
    @PostMapping("/channelApiRealName/{recordId}/{applyType}")
    public ApiRes channelApiRealName(@PathVariable("recordId") String recordId, @PathVariable("applyType") String applyType){
        JSONObject paramJSON = getReqParamJSON();
        MchApplyment dbRecord = mchApplymentService.getById(recordId);
        if(dbRecord == null || (dbRecord.getState() != MchApplyment.STATE_WAIT_SIGN && dbRecord.getState() != MchApplyment.STATE_WAIT_VERIFY
                && dbRecord.getState() != MchApplyment.STATE_SUCCESS && dbRecord.getState() != MchApplyment.STATE_FINISH_SIGN)){
            throw new BizException("当前申请单状态错误，无法继续。");
        }

        try {
            ChannelRetMsg channelRetMsg = new ChannelRetMsg();
            // 是否更新进件信息 默认-更新
            boolean isUpdateInfo = true;
            if (paramJSON.size() > 0) {
                dbRecord.setApplyDetailInfo(paramJSON.toString());
            }

            if (CS.IF_CODE.DGPAY.equals(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()))) {
                IDgApplymentApiService apiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IDgApplymentApiService.class);
                // 支付宝实名认证
                if (CS.IF_CODE.ALIPAY.equals(applyType)) {
                    channelRetMsg = apiService.alipayRealName(dbRecord);
                }else if (CS.IF_CODE.WXPAY.equals(applyType)) {
                    channelRetMsg = apiService.wechatRealName(dbRecord);
                }
            } else if (CS.IF_CODE.SXYPAY.equals(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()))) {
                ISxypayApplymentApiService apiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", ISxypayApplymentApiService.class);
                // 支付宝实名认证
                if (CS.IF_CODE.ALIPAY.equals(applyType)) {
                    channelRetMsg = apiService.alipayRealName(dbRecord);
                }else if (CS.IF_CODE.WXPAY.equals(applyType)) {
                    channelRetMsg = apiService.wechatRealName(dbRecord);
                }else if ("alipayReport".equals(applyType)) {
                    isUpdateInfo = false;
                    channelRetMsg = apiService.alipayReport(dbRecord);
                }else if ("wechatReport".equals(applyType)) {
                    isUpdateInfo = false;
                    channelRetMsg = apiService.wechatReport(dbRecord);
                }else if ("queryReport".equals(applyType)) {
                    isUpdateInfo = false;
                    channelRetMsg = apiService.queryReport(dbRecord);
                }
            } else if (CS.IF_CODE.YEEPAY.equals(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()))) {
                IYeepayApplymentApiService apiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(dbRecord.getIfCode()) + "ApplymentApiService", IYeepayApplymentApiService.class);
                JSONObject paramJson = getReqParamJSON();
                if ("queryReceiver".equals(applyType)) {    // 查询分账接收方入网进度
                    isUpdateInfo = false;
                    channelRetMsg = apiService.queryReceiver(paramJson, dbRecord);
                } else if ("queryAuthState".equals(applyType)) {    // 查询分账接收方入网进度
                    isUpdateInfo = false;
                    channelRetMsg = apiService.queryAuthState(paramJson, dbRecord);
                }
            }

            // 确认更新 且 更新数据不为空
            if (isUpdateInfo && paramJSON.size() > 0) {
                // 更新数据
                MchApplyment updateRecord = new MchApplyment();
                updateRecord.setApplyDetailInfo(dbRecord.getApplyDetailInfo());
                updateRecord.setApplyId(recordId);
                mchApplymentService.updateById(updateRecord);
            }

            return ApiRes.ok(channelRetMsg);
        }catch (BizException e) {
            logger.error("渠道接口请求异常：", e);
            throw new BizException("渠道接口请求异常" + applyType);
        }
    }

}
