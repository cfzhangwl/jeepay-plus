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
package com.jeequan.jeepay.mgr.ctrl.payconfig;

import cn.hutool.core.codec.Base64;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.components.mq.model.ResetIsvMchAppInfoConfigMQ;
import com.jeequan.jeepay.components.mq.vender.IMQSender;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.params.IsvParams;
import com.jeequan.jeepay.core.model.params.NormalMchParams;
import com.jeequan.jeepay.core.utils.JsonKit;
import com.jeequan.jeepay.core.utils.StringKit;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;

/***
* 支付配置
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/3/21 0:13
*/
@RestController
@RequestMapping("/api/payConfig")
public class PayConfigController extends CommonCtrl {

    @Autowired private AgentInfoService agentInfoService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private MchAppService mchAppService;
    @Autowired private PayInterfaceDefineService payInterfaceDefineService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private IMQSender mqSender;


    /** 查询可用的支付接口
     *
     * 使用功能项目：  参数及费率的填写
     * 服务商查询全部支付接口
     * 代理商查询服务商开启的支付接口
     *
     * **/
    @GetMapping(value="/ifCodes")
    public ApiRes ifCodes() {

        // 搜索条件
        String ifName = getValString("ifName");
        String ifCode = getValString("ifCode");

        String infoId = getValStringRequired("infoId"); // infoId    运营平台 发起 商户进件， 此时infoId是商户的所属 商户ID
        String configMode = getValStringRequired("configMode"); // 设置类型
        String searchInfo = getValString("searchInfo");

        // 支付接口列表
        LambdaQueryWrapper<PayInterfaceDefine> lambdaQueryWrapper = PayInterfaceDefine.gw();
        lambdaQueryWrapper.eq(PayInterfaceDefine::getState, CS.YES); // 查询可用的支付接口列表

        lambdaQueryWrapper.like(StringUtils.isNotEmpty(ifName), PayInterfaceDefine::getIfName, ifName);
        lambdaQueryWrapper.like(StringUtils.isNotEmpty(ifCode), PayInterfaceDefine::getIfCode, ifCode);

        String infoType = null;

        // 配置服务商 支付参数
        if(RateConfig.CONFIG_MODE_MGRISV.equals(configMode)){

            lambdaQueryWrapper.eq(PayInterfaceDefine::getIsIsvMode, CS.YES); // 查询支持服务商的接口。

            //查询全部
            infoType = CS.SYS_ROLE_TYPE.ISV;


        }else if (RateConfig.CONFIG_MODE_MGRAGENT.equals(configMode)) {
            infoType = CS.SYS_ROLE_TYPE.AGENT;
        }


        // 进件 支付参数
        if(RateConfig.CONFIG_MODE_MGRAPPLYMENT.equals(configMode)){

            lambdaQueryWrapper.eq(PayInterfaceDefine::getIsSupportApplyment, CS.YES); // 查询支持进件的接口

            MchInfo mchInfo = mchInfoService.getById(infoId);

            // CURRENT 查询将返回空
            if(mchInfo == null || StringUtils.isEmpty(mchInfo.getIsvNo())){
                return ApiRes.ok();
            }

            if(StringUtils.isNotEmpty(mchInfo.getAgentNo())){
                // 查询代理商开通的进件接口
                List<String> ifCodeList = new ArrayList<>();
                payInterfaceConfigService.list(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode)
                        .eq(PayInterfaceConfig::getInfoId, mchInfo.getAgentNo())
                        .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.AGENT)
                        .eq(PayInterfaceConfig::getState, CS.YES)
                        .eq(PayInterfaceConfig::getIsOpenApplyment, CS.YES)
                ).stream().forEach(r -> ifCodeList.add(r.getIfCode()));

                if(ifCodeList.isEmpty()){ // 没有可用的接口
                    return ApiRes.ok(ifCodeList);
                }
                lambdaQueryWrapper.in(PayInterfaceDefine::getIfCode, ifCodeList);

            }else{
                // 查询服务商开通的进件接口
                List<String> ifCodeList = new ArrayList<>();
                payInterfaceConfigService.list(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode)
                        .eq(PayInterfaceConfig::getInfoId, mchInfo.getIsvNo())
                        .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
                        .eq(PayInterfaceConfig::getState, CS.YES)
                        .eq(PayInterfaceConfig::getIsOpenApplyment, CS.YES)
                ).stream().forEach(r -> ifCodeList.add(r.getIfCode()));

                if(ifCodeList.isEmpty()){ // 没有可用的接口
                    return ApiRes.ok(ifCodeList);
                }
                lambdaQueryWrapper.in(PayInterfaceDefine::getIfCode, ifCodeList);
            }


        }

        // 运营平台 配置 代理商费率 【显示  服务商的所有接口】
        if(RateConfig.CONFIG_MODE_MGRAGENT.equals(configMode)){

            lambdaQueryWrapper.eq(PayInterfaceDefine::getIsIsvMode, CS.YES); // 查询支持服务商的接口。

            // 查询当前代理商
            AgentInfo agentInfo = agentInfoService.getById(infoId);
            List<String> ifCodeList = new ArrayList<>();
            payInterfaceConfigService.list(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode)
                    .eq(PayInterfaceConfig::getInfoId, agentInfo.getIsvNo())
                    .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
                    .eq(PayInterfaceConfig::getState, CS.YES)
            ).stream().forEach(r -> ifCodeList.add(r.getIfCode()));

            if(ifCodeList.isEmpty()){ // 没有可用的接口
                return ApiRes.ok(ifCodeList);
            }
            lambdaQueryWrapper.in(PayInterfaceDefine::getIfCode, ifCodeList);
        }


        // 运营平台 配置 商户费率 【显示  服务商的所有接口】
        if(RateConfig.CONFIG_MODE_MGRMCH.equals(configMode)){

            infoType = CS.SYS_ROLE_TYPE.MCH_APP;

            // 查询当前代理商
            MchApp mchApp = mchAppService.getById(infoId);
            MchInfo mchInfo = mchInfoService.getById(mchApp.getMchNo());

            // 特约商户
            if(mchInfo.getType() == CS.MCH_TYPE_ISVSUB){
                List<String> ifCodeList = new ArrayList<>();
                payInterfaceConfigService.list(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode)
                        .eq(PayInterfaceConfig::getInfoId, mchInfo.getIsvNo())
                        .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
                        .eq(PayInterfaceConfig::getState, CS.YES)
                ).stream().forEach(r -> ifCodeList.add(r.getIfCode()));

                if(ifCodeList.isEmpty()){ // 没有可用的接口
                    return ApiRes.ok(ifCodeList);
                }
                lambdaQueryWrapper.in(PayInterfaceDefine::getIfCode, ifCodeList);
            }else{

                // 普通商户
                lambdaQueryWrapper.eq(PayInterfaceDefine::getIsMchMode, CS.YES); // 查询支持普通商户的接口。
            }
        }


        lambdaQueryWrapper.orderByAsc(PayInterfaceDefine::getCreatedAt);
        List<PayInterfaceDefine> list = payInterfaceDefineService.list(lambdaQueryWrapper);



        if(list.isEmpty()){
            return ApiRes.ok(list);
        }



        Map<String, Byte> stateMap = new HashMap<>();
        payInterfaceConfigService.list(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode, PayInterfaceConfig::getState)
                .eq(PayInterfaceConfig::getInfoId, infoId)
                .eq(PayInterfaceConfig::getInfoType, infoType)
        ).stream().forEach(r -> stateMap.put(r.getIfCode(), r.getState()));

        list.stream().forEach(r -> {

            // 是否已配置
            if(RateConfig.CONFIG_MODE_MGRAGENT.equals(configMode)){ // 代理商查询的就是已经配置的接口，无需填入
                r.addExt("configState", stateMap.get(r.getIfCode()));
            }else{

                r.addExt("configState", stateMap.get(r.getIfCode()));
            }


        });

        return ApiRes.ok(list);
    }



    /** 查询已经配置的参数信息
     *
     * **/
    @GetMapping(value="/interfaceSavedConfigs")
    public ApiRes interfaceSavedConfigs() {

        String ifCode = getValStringRequired("ifCode"); // ifCode
        String infoId = getValStringRequired("infoId"); // infoId
        String configMode = getValStringRequired("configMode"); // 设置类型

        // 是否查询真实配置信息
        boolean queryConfigRealInfos = getValByteDefault("qcreals", CS.NO) == CS.YES;

        PayInterfaceDefine payInterfaceDefine = payInterfaceDefineService.getById(ifCode);

        String infoType = null;
        JSONArray ifDefineArray = null;

        Byte mchType = null; // 商户类型
        Byte isvIsOpenApplyment = 0; // 服务商是否开启进件

        // 运营平台 配置服务商信息  --》
        if(RateConfig.CONFIG_MODE_MGRISV.equals(configMode)){
            infoType = CS.SYS_ROLE_TYPE.ISV;
            ifDefineArray = JSONArray.parseArray(payInterfaceDefine.getIsvParams());

        }
        // 运营平台 配置商户应用信息
        else if(RateConfig.CONFIG_MODE_MGRMCH.equals(configMode)){
            infoType = CS.SYS_ROLE_TYPE.MCH_APP;

            MchInfo mchInfo = mchInfoService.getById(mchAppService.getById(infoId).getMchNo());
            mchType = mchInfo.getType();

            if(mchType == CS.MCH_TYPE_NORMAL){
                ifDefineArray = JSONArray.parseArray(payInterfaceDefine.getNormalMchParams());
            }else{
                ifDefineArray = JSONArray.parseArray(payInterfaceDefine.getIsvsubMchParams());
            }
        }
        // 运营平台 配置代理商信息
        else if(RateConfig.CONFIG_MODE_MGRAGENT.equals(configMode)){
            infoType = CS.SYS_ROLE_TYPE.AGENT;

            AgentInfo agentInfo = agentInfoService.getById(infoId);
            if (agentInfo != null && StringUtils.isNotBlank(agentInfo.getIsvNo())) {
                PayInterfaceConfig isvIfConfig = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.ISV, agentInfo.getIsvNo(), ifCode);
                isvIsOpenApplyment = isvIfConfig != null ? isvIfConfig.getIsOpenApplyment() : 0;
            }
        }

        // 查询已经配置的信息
        PayInterfaceConfig payInterfaceConfig = payInterfaceConfigService.getByInfoIdAndIfCode(infoType, infoId, ifCode);

        if(payInterfaceConfig == null){
            payInterfaceConfig = new PayInterfaceConfig();
        }

        // 处理脱敏数据
        if(StringUtils.isNotEmpty(payInterfaceConfig.getIfParams())){

            // 查询真实数据 && base64脱敏
            if(queryConfigRealInfos){

                payInterfaceConfig.setIfParams(Base64.encode(payInterfaceConfig.getIfParams()));

            }else{

                if(RateConfig.CONFIG_MODE_MGRISV.equals(configMode)){
                    IsvParams isvParams = IsvParams.factory(ifCode, payInterfaceConfig.getIfParams());
                    if (isvParams != null) {
                        payInterfaceConfig.setIfParams(isvParams.deSenData());
                    }
                }
                else if(RateConfig.CONFIG_MODE_MGRMCH.equals(configMode)){
                    if(mchType == CS.MCH_TYPE_NORMAL){
                        NormalMchParams isvParams = NormalMchParams.factory(ifCode, payInterfaceConfig.getIfParams());
                        if (isvParams != null) {
                            payInterfaceConfig.setIfParams(isvParams.deSenData());
                        }
                    }else{
                    }
                }
            }
        }

        payInterfaceConfig.addExt("ifDefineArray", ifDefineArray);
        payInterfaceConfig.addExt("mchType", mchType);
        payInterfaceConfig.addExt("configPageType", payInterfaceDefine.getConfigPageType());
        payInterfaceConfig.addExt("isSupportApplyment", payInterfaceDefine.getIsSupportApplyment()); // 支付接口是否支持进件
        payInterfaceConfig.addExt("isSupportCheckBill", payInterfaceDefine.getIsSupportCheckBill()); // 支付接口是否支持对账
        payInterfaceConfig.addExt("isSupportCashout", payInterfaceDefine.getIsSupportCashout()); // 支付接口是否支持提现
        payInterfaceConfig.addExt("isvIsOpenApplyment", isvIsOpenApplyment); // 上级服务商是否开启进件
        payInterfaceConfig.addExt("isSupportDivision", payInterfaceDefine.getIsSupportDivision()); // 支付接口是否支持分账
        payInterfaceConfig.addExt("isSupportBalanceDivision", payInterfaceDefine.getIsSupportBalanceDivision()); // 支付接口是否支持余额分账
        return ApiRes.ok(payInterfaceConfig);
    }




    /** 更新支付参数 **/
    @PostMapping("/interfaceParams")
    @MethodLog(remark = "更新支付参数")
    public ApiRes saveOrUpdate() {

        PayInterfaceConfig payInterfaceConfig = getObject(PayInterfaceConfig.class);

        String configMode = payInterfaceConfig.extv().getString("configMode");  // 设置类型

        String infoType = null;

        // 运营平台 配置服务商信息  --》
        if(RateConfig.CONFIG_MODE_MGRISV.equals(configMode)){
            infoType = CS.SYS_ROLE_TYPE.ISV;
        }
        // 运营平台 配置商户应用
        else if(RateConfig.CONFIG_MODE_MGRMCH.equals(configMode)){
            infoType = CS.SYS_ROLE_TYPE.MCH_APP;
        }
        // 运营平台 配置代理商
        else if(RateConfig.CONFIG_MODE_MGRAGENT.equals(configMode)){
            infoType = CS.SYS_ROLE_TYPE.AGENT;
        }

        payInterfaceConfig.setInfoType(infoType);

        //添加更新者信息
        Long userId = getCurrentUser().getSysUser().getSysUserId();
        String realName = getCurrentUser().getSysUser().getRealname();
        payInterfaceConfig.setUpdatedUid(userId);
        payInterfaceConfig.setUpdatedBy(realName);

        //根据 服务商号、接口类型 获取商户参数配置
        PayInterfaceConfig dbRecoed = payInterfaceConfigService.getByInfoIdAndIfCode(payInterfaceConfig.getInfoType(), payInterfaceConfig.getInfoId(), payInterfaceConfig.getIfCode());
        //若配置存在，为saveOrUpdate添加ID，第一次配置添加创建者
        if (dbRecoed != null) {
            payInterfaceConfig.setId(dbRecoed.getId());

            // 合并支付参数
            payInterfaceConfig.setIfParams(StringKit.marge(dbRecoed.getIfParams(), payInterfaceConfig.getIfParams(), dbRecoed.getIfCode()));
        }else {
            payInterfaceConfig.setCreatedUid(userId);
            payInterfaceConfig.setCreatedBy(realName);
        }

        boolean result = payInterfaceConfigService.saveOrUpdate(payInterfaceConfig);
        if (!result) {
            return ApiRes.fail(ApiCodeEnum.SYSTEM_ERROR, "配置失败");
        }


        // 推送mq到目前节点进行更新数据

        // 运营平台 配置服务商信息  --》
        if(RateConfig.CONFIG_MODE_MGRISV.equals(configMode)){
            mqSender.send(ResetIsvMchAppInfoConfigMQ.build(ResetIsvMchAppInfoConfigMQ.RESET_TYPE_ISV_INFO, payInterfaceConfig.getInfoId(), null, null));

        }else if(RateConfig.CONFIG_MODE_MGRMCH.equals(configMode)){ // 配置商户参数

            MchApp mchApp = mchAppService.getById(payInterfaceConfig.getInfoId());
            mqSender.send(ResetIsvMchAppInfoConfigMQ.build(ResetIsvMchAppInfoConfigMQ.RESET_TYPE_MCH_APP, null, mchApp.getMchNo(), payInterfaceConfig.getInfoId()));
        }

        return ApiRes.ok();
    }

    /**
     *  查询商户应用支付参数、费率是否配置
     *  用于发起进件  自动配置到应用时的提示
     */
    @GetMapping("/existPayParams/{appId}/{ifCode}")
    public ApiRes existPayParams(@PathVariable("appId") String appId, @PathVariable("ifCode") String ifCode) {

        // 应用参数配置
        PayInterfaceConfig interfaceConfig = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.MCH_APP, appId, ifCode);
        if (interfaceConfig == null || StringUtils.isBlank(interfaceConfig.getIfParams()) || interfaceConfig.getIfParams().equals("{}")) {
            return ApiRes.ok();
        }

        JSONObject resJSON = JsonKit.newJson("existMchParams", CS.YES);

        // 查询已进件数量
        MchApp mchApp = mchAppService.getById(appId);
        long count = mchAppService.count(MchApp.gw()
                .eq(MchApp::getMchNo, mchApp.getMchNo())
        );
        resJSON.put("newAppCount", ++count);

        return ApiRes.ok(resJSON);
    }

    /**
     *  查询进件资料页需展示的信息
     */
    @GetMapping("/getApplymentShowInfo")
    public ApiRes existPayParams() {
        JSONObject result = new JSONObject();
        String ifCode = getValString("ifCode");
        String mchNo = getValString("mchNo");

        PayInterfaceDefine interfaceDefine = payInterfaceDefineService.getById(ifCode);
        if (interfaceDefine != null) {
            // 渠道名
            result.put("ifName", interfaceDefine.getIfName());
            result.put("ifCode", ifCode);
        }
        MchInfo mchInfo = mchInfoService.getById(mchNo);
        if (mchInfo != null) {
            // 商户名
            result.put("mchName", mchInfo.getMchName());
            result.put("mchNo", mchNo);
        }
        return ApiRes.ok(result);
    }
}
