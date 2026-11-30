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

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.applyment.PaywayFee;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

/***
* 费率配置信息
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/3/21 0:13
*/
@RestController
@RequestMapping("/api/rateConfig")
public class RateConfigController extends CommonCtrl {

    @Autowired private AgentInfoService agentInfoService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private MchAppService mchAppService;
    @Autowired private RateConfigService rateConfigService;
    @Autowired private PayWayService payWayService;


    /** 查询所有可配置的支付方式  payways **/
    @GetMapping("/payways")
    public ApiRes payways() {

        String ifCode = getValStringRequired("ifCode"); // ifCode
        String infoId = getValStringRequired("infoId"); // infoId
        String configMode = getValStringRequired("configMode"); // 设置类型

        // 所属服务商ID
        String belongIsvNo = null;

        // 商户代理商或者代理商的父ID (用于过滤掉关闭的支付方式)
        String belongAgentNo = null;

        // 是否仅显示 支持进件的支付方式（用作进件使用）
        boolean isOnlyApplymentSupport = false;

        // 运营平台  配置 服务商显示全部的就可以。
        if(RateConfig.CONFIG_MODE_MGRISV.equals(configMode)){

            // 给服务商配置， 显示所有的就可以。

        // 运营平台配置代理商的费率
        }else if(RateConfig.CONFIG_MODE_MGRAGENT.equals(configMode)){

            AgentInfo agentInfo = agentInfoService.getById(infoId);
            belongIsvNo = agentInfo.getIsvNo();
            belongAgentNo = agentInfo.getPid();

            // 运营平台 配置 商户应用费率 || 商户发起的进件
        }else if(RateConfig.CONFIG_MODE_MGRMCH.equals(configMode) || RateConfig.CONFIG_MODE_MGRAPPLYMENT.equals(configMode)){

            String mchNo = "";

            // 运营平台进件模式 :  infoId =  applyId_mchNo 的拼接方式。
            if(RateConfig.CONFIG_MODE_MGRAPPLYMENT.equals(configMode)){
                mchNo = infoId.split("_")[1];
            }else{
                MchApp mchApp = mchAppService.getById(infoId);
                mchNo = mchApp.getMchNo();
            }

            MchInfo mchInfo = mchInfoService.getById(mchNo);

            belongIsvNo = mchInfo.getIsvNo();
            belongAgentNo = mchInfo.getAgentNo();
            isOnlyApplymentSupport = RateConfig.CONFIG_MODE_MGRAPPLYMENT.equals(configMode);

        }

        return ApiRes.page(payWayService.queryWayListByRate(ifCode, belongIsvNo, belongAgentNo, isOnlyApplymentSupport));
    }



    /** 查询当前已经配置的列表 **/
    @GetMapping(value="/savedMapData")
    public ApiRes savedMapData() {

        String ifCode = getValStringRequired("ifCode"); // ifCode
        String infoId = getValStringRequired("infoId"); // infoId
        String configMode = getValStringRequired("configMode"); // 设置类型

        // 配置服务商费率
        if(RateConfig.CONFIG_MODE_MGRISV.equals(configMode)){
            Map<String, Object> result = new HashMap<>();
            result.put(RateConfig.ISVCOST, rateConfigService.queryPaywayFeeMap(infoId + "_" + RateConfig.ISVCOST, commonGetInfoType(configMode), ifCode));
            result.put(RateConfig.AGENTDEF, rateConfigService.queryPaywayFeeMap(infoId + "_" + RateConfig.AGENTDEF, commonGetInfoType(configMode), ifCode));
            result.put(RateConfig.MCHAPPLYDEF, rateConfigService.queryPaywayFeeMap(infoId + "_" + RateConfig.MCHAPPLYDEF, commonGetInfoType(configMode), ifCode));
            return ApiRes.ok(result);
        }

        // 配置代理商费率
        if(RateConfig.CONFIG_MODE_MGRAGENT.equals(configMode)){
            Map<String, Object> result = new HashMap<>();
            result.put(RateConfig.AGENTRATE, rateConfigService.queryPaywayFeeMap(infoId + "_" + RateConfig.AGENTRATE, commonGetInfoType(configMode), ifCode));
            result.put(RateConfig.AGENTDEF, rateConfigService.queryPaywayFeeMap(infoId + "_" + RateConfig.AGENTDEF, commonGetInfoType(configMode), ifCode));
            result.put(RateConfig.MCHAPPLYDEF, rateConfigService.queryPaywayFeeMap(infoId + "_" + RateConfig.MCHAPPLYDEF, commonGetInfoType(configMode), ifCode));

            AgentInfo agentInfo = agentInfoService.getById(infoId);

            // 查询服务商底价
            result.put(RateConfig.READONLYISVCOST, rateConfigService.queryPaywayFeeMap(agentInfo.getIsvNo() + "_" + RateConfig.ISVCOST, CS.SYS_ROLE_TYPE.ISV, ifCode));

            // 查询上级代理商的费率
            if(StringUtils.isNotEmpty(agentInfo.getPid())){
                result.put(RateConfig.READONLYPARENTAGENT, rateConfigService.queryPaywayFeeMap(agentInfo.getPid() + "_" + RateConfig.AGENTRATE, CS.SYS_ROLE_TYPE.AGENT, ifCode));

                // 默认费率
                result.put(RateConfig.READONLYPARENTDEFRATE, rateConfigService.queryPaywayFeeMap(agentInfo.getPid() + "_" + RateConfig.AGENTDEF, CS.SYS_ROLE_TYPE.AGENT, ifCode));


            }else{ // 无上级代理商， 查询服务商配置的。

                // 默认费率
                result.put(RateConfig.READONLYPARENTDEFRATE, rateConfigService.queryPaywayFeeMap(agentInfo.getIsvNo() + "_" + RateConfig.AGENTDEF, CS.SYS_ROLE_TYPE.ISV, ifCode));
            }

            return ApiRes.ok(result);
        }

        // 配置商户费率 || 服务商进件模式
        if(RateConfig.CONFIG_MODE_MGRMCH.equals(configMode) || RateConfig.CONFIG_MODE_MGRAPPLYMENT.equals(configMode)){
            Map<String, Object> result = new HashMap<>();

            String mchNo = "";
            String applyId = "";

            // 运营平台进件模式 :  infoId =  applyId_mchNo 的拼接方式。
            if(RateConfig.CONFIG_MODE_MGRAPPLYMENT.equals(configMode)){
                applyId = infoId.split("_")[0];
                mchNo = infoId.split("_")[1];
            }else{
                MchApp mchApp = mchAppService.getById(infoId);
                mchNo = mchApp.getMchNo();
            }

            // 查询已经配置的信息
            if(RateConfig.CONFIG_MODE_MGRAPPLYMENT.equals(configMode)){  // 运营平台进件模式
                result.put(RateConfig.MCHRATE, rateConfigService.queryPaywayFeeMapByApplyment(applyId));
            }else{
                result.put(RateConfig.MCHRATE, rateConfigService.queryPaywayFeeMap(infoId + "_" + RateConfig.MCHRATE, commonGetInfoType(configMode), ifCode));
            }

            MchInfo mchInfo = mchInfoService.getById(mchNo);

            // 特约商户
            if(mchInfo.getType() == CS.MCH_TYPE_ISVSUB){
                // 查询服务商底价
                result.put(RateConfig.READONLYISVCOST, rateConfigService.queryPaywayFeeMap(mchInfo.getIsvNo() + "_" + RateConfig.ISVCOST, CS.SYS_ROLE_TYPE.ISV, ifCode));

                // 默认费率
                result.put(RateConfig.READONLYPARENTDEFRATE, rateConfigService.queryPaywayFeeMap(mchInfo.getIsvNo() + "_" + RateConfig.MCHAPPLYDEF, CS.SYS_ROLE_TYPE.ISV, ifCode));

                // 查询上级代理商的费率
                if(StringUtils.isNotEmpty(mchInfo.getAgentNo())){
                    result.put(RateConfig.READONLYPARENTAGENT, rateConfigService.queryPaywayFeeMap(mchInfo.getAgentNo() + "_" + RateConfig.AGENTRATE, CS.SYS_ROLE_TYPE.AGENT, ifCode));

                    // 默认费率
                    result.put(RateConfig.READONLYPARENTDEFRATE, rateConfigService.queryPaywayFeeMap(mchInfo.getAgentNo() + "_" + RateConfig.MCHAPPLYDEF, CS.SYS_ROLE_TYPE.AGENT, ifCode));

                }
            }

            return ApiRes.ok(result);
        }

        return ApiRes.ok();
    }

    /** 保存费率信息 **/
    @MethodLog(remark = "配置服务商费率")
    @PostMapping(value="")
    public ApiRes reset() {

        // 需要删除的集合， 比如：  配置服务商底价， 关闭了某些渠道， 那么需要将下属的配置删除掉。
        List<RateConfig> delList = new ArrayList<>();

        String configMode = getValStringRequired("configMode");

        // 运营平台： 是否 不校验商户规则
        Byte noCheckRuleFlag = getValByteDefault("noCheckRuleFlag", CS.NO);

        // 主对象
        RateConfig mainRateConfig = getObject(RateConfig.class);

        mainRateConfig.setInfoType(commonGetInfoType(configMode)); // 必须设置infoType, 检查费率会使用

        List<RateConfig> list = new ArrayList<>();

        // 服务商底价 infoId = ISVNO_ISVCOST   infoType = 1(服务商)
        if(StringUtils.isNotEmpty(mainRateConfig.extv().getString(RateConfig.ISVCOST))){
            JSON.parseArray(mainRateConfig.extv().getString(RateConfig.ISVCOST), PaywayFee.class).stream().forEach(r -> {
                list.add(getFillInfoIdAndType(mainRateConfig, r, RateConfig.ISVCOST, configMode));
            });

            // 配置服务商需要删除 下属配置。
            delList = this.genDelRateConfigList(mainRateConfig.getInfoId(), null, mainRateConfig.getIfCode());
        }

        // 代理商默认费率 infoId = ISVNO_AGENTDEF  infoType = 1(服务商)
        if(StringUtils.isNotEmpty(mainRateConfig.extv().getString(RateConfig.AGENTDEF))){
            JSON.parseArray(mainRateConfig.extv().getString(RateConfig.AGENTDEF), PaywayFee.class).stream().forEach(r -> {
                list.add(getFillInfoIdAndType(mainRateConfig, r, RateConfig.AGENTDEF, configMode));
            });
        }

        // 商户默认费率 infoId = ISVNO_MCHAPPLYDEF   infoType = 1(服务商)
        if(StringUtils.isNotEmpty(mainRateConfig.extv().getString(RateConfig.MCHAPPLYDEF))){
            JSON.parseArray(mainRateConfig.extv().getString(RateConfig.MCHAPPLYDEF), PaywayFee.class).stream().forEach(r -> {
                list.add(getFillInfoIdAndType(mainRateConfig, r, RateConfig.MCHAPPLYDEF, configMode));
            });
        }

        // 商户费率
        if(StringUtils.isNotEmpty(mainRateConfig.extv().getString(RateConfig.MCHRATE))){
            JSON.parseArray(mainRateConfig.extv().getString(RateConfig.MCHRATE), PaywayFee.class).stream().forEach(r -> {
                list.add(getFillInfoIdAndType(mainRateConfig, r, RateConfig.MCHRATE, configMode));
            });
        }

        // 代理商费率
        if(StringUtils.isNotEmpty(mainRateConfig.extv().getString(RateConfig.AGENTRATE))){
            JSON.parseArray(mainRateConfig.extv().getString(RateConfig.AGENTRATE), PaywayFee.class).stream().forEach(r -> {
                list.add(getFillInfoIdAndType(mainRateConfig, r, RateConfig.AGENTRATE, configMode));
            });

            // 配置 代理商 需要删除 下属配置。
            delList = this.genDelRateConfigList(null, mainRateConfig.getInfoId(), mainRateConfig.getIfCode());
        }

        LambdaQueryWrapper<RateConfig> delWrapper = RateConfig.gw();
        delWrapper.eq(RateConfig::getIfCode, mainRateConfig.getIfCode());
        delWrapper.eq(RateConfig::getInfoType, commonGetInfoType(configMode));
        delWrapper.in(RateConfig::getInfoId, commonGetInfoId(configMode, mainRateConfig.getInfoId())
        );

        // 删除的wayCode集合
        String delPaywayCodeListStr = getValString("delPaywayCodeListStr");
        rateConfigService.resetRate(list, delWrapper, mainRateConfig, (noCheckRuleFlag == CS.YES) , delList, delPaywayCodeListStr);
        return ApiRes.ok();
    }


    private RateConfig getFillInfoIdAndType(RateConfig mainRateConfig, PaywayFee paywayFee, String infoSuffix, String configMode){

        RateConfig result = new RateConfig();
        result.setInfoId(mainRateConfig.getInfoId() + "_" + infoSuffix);
        result.setIfCode(mainRateConfig.getIfCode());
        result.setWayCode(paywayFee.getWayCode());
        result.setFeeType(paywayFee.getFeeType());
        result.setFeeRate(paywayFee.getFeeRate());
        result.setApplymentSupport(paywayFee.getApplymentSupport());
        result.setPaywayFeeDetail((JSONObject) JSONObject.toJSON(paywayFee));
        result.setInfoType(commonGetInfoType(configMode));


        return result;
    }



    private String commonGetInfoType(String configMode){

        //设置服务商信息
        if(RateConfig.CONFIG_MODE_MGRISV.equals(configMode)){

            return CS.SYS_ROLE_TYPE.ISV;

        }else if(RateConfig.CONFIG_MODE_MGRAGENT.equals(configMode)){

            return CS.SYS_ROLE_TYPE.AGENT;

        }else if(RateConfig.CONFIG_MODE_MGRMCH.equals(configMode)){

            return CS.SYS_ROLE_TYPE.MCH_APP;

        }else if(RateConfig.CONFIG_MODE_AGENTSELF.equals(configMode)){

            return CS.SYS_ROLE_TYPE.AGENT;

        }else if(RateConfig.CONFIG_MODE_AGENTSUBAGENT.equals(configMode)){

            return CS.SYS_ROLE_TYPE.AGENT;

        }else if(RateConfig.CONFIG_MODE_AGENTEMCH.equals(configMode)){

            return CS.SYS_ROLE_TYPE.MCH_APP;

        }

        return "";
    }

    private List<String> commonGetInfoId(String configMode, String infoId){

        //设置服务商信息
        if(RateConfig.CONFIG_MODE_MGRISV.equals(configMode)){

            return Arrays.asList(
                    (infoId + "_" + RateConfig.ISVCOST),
                    (infoId + "_" + RateConfig.AGENTDEF),
                    (infoId + "_" + RateConfig.MCHAPPLYDEF)
            );

        }else if(RateConfig.CONFIG_MODE_MGRAGENT.equals(configMode)){

            return Arrays.asList(
                    (infoId + "_" + RateConfig.AGENTRATE),
                    (infoId + "_" + RateConfig.AGENTDEF),
                    (infoId + "_" + RateConfig.MCHAPPLYDEF)
            );

        }else if(RateConfig.CONFIG_MODE_MGRMCH.equals(configMode)){

            return Arrays.asList(
                    (infoId + "_" + RateConfig.MCHRATE)
            );

        }else if(RateConfig.CONFIG_MODE_AGENTSELF.equals(configMode)){

            return Arrays.asList(
                    (infoId + "_" + RateConfig.AGENTDEF),
                    (infoId + "_" + RateConfig.MCHAPPLYDEF)
            );

        }else if(RateConfig.CONFIG_MODE_AGENTSUBAGENT.equals(configMode)){

            return Arrays.asList(
                    (infoId + "_" + RateConfig.AGENTRATE)
            );

        }else if(RateConfig.CONFIG_MODE_AGENTEMCH.equals(configMode)){

            return Arrays.asList(
                    (infoId + "_" + RateConfig.MCHRATE)
            );

        }

        return new ArrayList<>();
    }


    /**
    获取待删除的列表集合  info_id/ info_type  if_code  way_code

    以下三个场景需要判断：
     服务商底价
     运营平台 --》 设置代理商费率
     代理商 配置 下级代理商费率 (代理商)
     **/
    private List<RateConfig> genDelRateConfigList(String isvNo, String agentNo, String ifCode){

        String delPaywayCodeListStr = getValString("delPaywayCodeListStr");
        if(StringUtils.isEmpty(delPaywayCodeListStr)){
            return null;
        }

        List<String> delWayCodeList = JSON.parseArray(delPaywayCodeListStr, String.class);

        // 没有待删除的列表
        if(delWayCodeList.isEmpty()){
            return null;
        }

        List<RateConfig> result = new ArrayList<>();


        Set<String> allAgentNoList = new HashSet<>();
        Set<String> allMchNoList = new HashSet<>();
        Set<String> allAppIdList = new HashSet<>();


        // 服务商不为空
        if(StringUtils.isNotEmpty(isvNo)){


            // 判断是否支持代理商
            if(SysConfigService.IS_HAS_AGENT_ENT){

                // 查询所有的代理商列表 ( 一级代理商 )
                agentInfoService.list(AgentInfo.gw().select(AgentInfo::getAgentNo).eq(AgentInfo::getIsvNo, isvNo)).stream().forEach(r -> allAgentNoList.add(r.getAgentNo()));

            }

            // 查询所有的商户列表  [ 无需查询代理商的所属了， 已经是全部代理商下的商户了。  ]
            mchInfoService.list(MchInfo.gw().select(MchInfo::getMchNo).eq(MchInfo::getIsvNo, isvNo)).stream().forEach(r -> allMchNoList.add(r.getMchNo()));

            // 查询下级代理商的 子代理商【递归】
            Set<String> tempAgentNoSet = new HashSet<>(); // 避免出现：ConcurrentModificationException
            for (String agentNoItem : allAgentNoList) {
                tempAgentNoSet.addAll(agentInfoService.queryAllSubAgentNo(agentNoItem));
            }
            allAgentNoList.addAll(tempAgentNoSet);

        }

        // 代理商不为空
        if(StringUtils.isNotEmpty(agentNo)){

            // 查询所有的代理商列表 （ 当前代理商的 直属 代理商  ）
            agentInfoService.list(AgentInfo.gw().select(AgentInfo::getAgentNo).eq(AgentInfo::getPid, agentNo)).stream().forEach(r -> allAgentNoList.add(r.getAgentNo()));

            // 查询所有的商户列表  （ 当前代理商的 直属 商户  ） 【 当前代理商的所属商户 】
            mchInfoService.list(MchInfo.gw().select(MchInfo::getMchNo).eq(MchInfo::getAgentNo, agentNo)).stream().forEach(r -> allMchNoList.add(r.getMchNo()));

            // 查询下级代理商的 子代理商【递归】

            Set<String> tempAgentNoSet = new HashSet<>(); // 避免出现：ConcurrentModificationException
            for (String agentNoItem : allAgentNoList) {
                tempAgentNoSet.addAll(agentInfoService.queryAllSubAgentNo(agentNoItem));
            }
            allAgentNoList.addAll(tempAgentNoSet);

            // 查询下级代理商 所属的商户集合
            for (String agentNoItem : allAgentNoList) {
                mchInfoService.list(MchInfo.gw().select(MchInfo::getMchNo).eq(MchInfo::getAgentNo, agentNoItem)).stream().forEach(r -> allMchNoList.add(r.getMchNo()));
            }

        }

        if(!allMchNoList.isEmpty()){

            // 查询所有的商户列表
            mchAppService.list(MchApp.gw().select(MchApp::getAppId).in(MchApp::getMchNo, allMchNoList)).stream().forEach(r -> allAppIdList.add(r.getAppId()));

        }


        // 代理商：  包括 代理商配置， 下级代理商默认、  代理商商户默认
        for (String agentNoItem : allAgentNoList) {
            for (String wayCode : delWayCodeList) {

                RateConfig r = new RateConfig();
                r.setInfoId(RateConfig.buildInfoId(agentNoItem, RateConfig.AGENTRATE)); r.setInfoType(CS.SYS_ROLE_TYPE.AGENT); r.setIfCode(ifCode); r.setWayCode(wayCode);
                result.add(r);

                RateConfig r1 = new RateConfig();
                r1.setInfoId(RateConfig.buildInfoId(agentNoItem, RateConfig.AGENTDEF)); r1.setInfoType(CS.SYS_ROLE_TYPE.AGENT); r1.setIfCode(ifCode); r1.setWayCode(wayCode);
                result.add(r1);

                RateConfig r2 = new RateConfig();
                r2.setInfoId(RateConfig.buildInfoId(agentNoItem, RateConfig.MCHAPPLYDEF)); r2.setInfoType(CS.SYS_ROLE_TYPE.AGENT); r2.setIfCode(ifCode); r2.setWayCode(wayCode);
                result.add(r2);
            }
        }


        // 商户：  包括 商户应用费率
        for (String appIdItem : allAppIdList) {
            for (String wayCode : delWayCodeList) {

                RateConfig r = new RateConfig();
                r.setInfoId(RateConfig.buildInfoId(appIdItem, RateConfig.MCHRATE)); r.setInfoType(CS.SYS_ROLE_TYPE.MCH_APP); r.setIfCode(ifCode); r.setWayCode(wayCode);
                result.add(r);
            }
        }

        return result;
    }


}
