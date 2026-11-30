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
package com.jeequan.jeepay.mch.ctrl.payconfig;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.applyment.PaywayFee;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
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

    @Autowired private MchInfoService mchInfoService;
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


        MchInfo mchInfo = mchInfoService.getById(getCurrentMchNo());

        belongIsvNo = mchInfo.getIsvNo();
        belongAgentNo = mchInfo.getAgentNo();

        // 商户进件模式
        if(RateConfig.CONFIG_MODE_MCHAPPLYMENT.equals(configMode)){
            isOnlyApplymentSupport = true;
        }

        IPage<PayWay> pages = payWayService.queryWayListByRate(ifCode, belongIsvNo, belongAgentNo, isOnlyApplymentSupport);

        if(pages.getRecords().isEmpty()){
            return ApiRes.page(pages);
        }

        // 进件模式 : 只能获取到默认进件费率。
        if(isOnlyApplymentSupport && mchInfo.getType() == CS.MCH_TYPE_ISVSUB){

            Set<String> defWayCodes = new HashSet<>();

            if(StringUtils.isNotEmpty(mchInfo.getAgentNo())){ // 包含上级代理商

                // 上级代理商支持的 支付方式 [默认支付方式]
                defWayCodes = rateConfigService.getAllWayCodesByInfoId(ifCode, RateConfig.appendInfoByMchDef(mchInfo.getAgentNo()), CS.SYS_ROLE_TYPE.AGENT);

            }else{ // 顶级商户

                // 服务商支持的 支付方式 [默认支付方式]
                defWayCodes = rateConfigService.getAllWayCodesByInfoId(ifCode, RateConfig.appendInfoByMchDef(mchInfo.getIsvNo()), CS.SYS_ROLE_TYPE.ISV);
            }


            List<PayWay> result = new ArrayList<>();
            for (PayWay record : pages.getRecords()) {
                if(defWayCodes.contains(record.getWayCode())){
                    result.add(record);
                }
            }

            return ApiRes.page(new Page<PayWay>().setRecords(result).setTotal(result.size()));
        }

        return ApiRes.page(pages);
    }



    /** 查询当前已经配置的列表 **/
    @GetMapping(value="/savedMapData")
    public ApiRes savedMapData() {

        String ifCode = getValStringRequired("ifCode"); // ifCode
        String infoId = getValStringRequired("infoId"); // infoId
        String configMode = getValStringRequired("configMode"); // 设置类型

        // 商户自主进件
        if(RateConfig.CONFIG_MODE_MCHAPPLYMENT.equals(configMode)){
            Map<String, Object> result = new HashMap<>();

            String mchNo = getCurrentMchNo();
            String applyId = null;
            if(infoId.contains("_") && infoId.length() > 2){
                applyId = infoId.split("_")[0];
            }

            Map<String, PaywayFee> paywayFeeMap = new HashMap<>();
            // 查询默认费率
            MchInfo mchInfo = mchInfoService.getById(mchNo);
            // 特约商户
            if(mchInfo.getType() == CS.MCH_TYPE_ISVSUB){

                // 默认费率
                paywayFeeMap = rateConfigService.queryPaywayFeeMap(mchInfo.getIsvNo() + "_" + RateConfig.MCHAPPLYDEF, CS.SYS_ROLE_TYPE.ISV, ifCode);
                // 查询上级代理商的费率
                if(StringUtils.isNotEmpty(mchInfo.getAgentNo())){
                    paywayFeeMap = rateConfigService.queryPaywayFeeMap(mchInfo.getAgentNo() + "_" + RateConfig.MCHAPPLYDEF, CS.SYS_ROLE_TYPE.AGENT, ifCode);
                }
            }

            // 查询已经配置的费率
            if(StringUtils.isNotEmpty(applyId)){
                // 已经配置的费率
                Map<String, PaywayFee> paywayFeeMapByApplyment = rateConfigService.queryPaywayFeeMapByApplyment(applyId);

                // 当进件关闭该支付产品时， 那么需要读取默认费率（避免全部关闭后保存， 再次进入无法保存的问题。）
                for (String wayCode : paywayFeeMap.keySet()) {
                    if(paywayFeeMapByApplyment.get(wayCode) != null){
                        paywayFeeMap.put(wayCode, paywayFeeMapByApplyment.get(wayCode));
                    }else{
                        paywayFeeMap.get(wayCode).setState(CS.NO); // 没有开通
                    }
                }
            }

            result.put(RateConfig.MCHRATE, paywayFeeMap);
            return ApiRes.ok(result);
        }

        // 普通商户的费率配置
        if(RateConfig.CONFIG_MODE_MCHSELFAPP1.equals(configMode)){
            Map<String, Object> result = new HashMap<>();
            result.put(RateConfig.MCHRATE, rateConfigService.queryPaywayFeeMap(RateConfig.appendInfoByMchApp(infoId), commonGetInfoType(configMode), ifCode));
            return ApiRes.ok(result);
        }


        return ApiRes.ok();
    }

    /** 保存费率信息 **/
    @MethodLog(remark = "配置费率")
    @PostMapping(value="")
    public ApiRes reset() {

        String configMode = getValStringRequired("configMode");

        // 主对象
        RateConfig mainRateConfig = getObject(RateConfig.class);

        mainRateConfig.setInfoType(commonGetInfoType(configMode)); // 必须设置infoType, 检查费率会使用

        List<RateConfig> list = new ArrayList<>();

        // 商户费率 (只能是普通商户)
        if(StringUtils.isNotEmpty(mainRateConfig.extv().getString(RateConfig.MCHRATE))){
            JSON.parseArray(mainRateConfig.extv().getString(RateConfig.MCHRATE), PaywayFee.class).stream().forEach(r -> {
                list.add(getFillInfoIdAndType(mainRateConfig, r, RateConfig.MCHRATE, configMode));
            });
        }

        LambdaQueryWrapper<RateConfig> delWrapper = RateConfig.gw();
        delWrapper.eq(RateConfig::getIfCode, mainRateConfig.getIfCode());
        delWrapper.eq(RateConfig::getInfoType, commonGetInfoType(configMode));
        delWrapper.in(RateConfig::getInfoId, commonGetInfoId(configMode, mainRateConfig.getInfoId())
        );

        rateConfigService.resetRate(list, delWrapper, mainRateConfig, false, null, null);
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

        }else if(RateConfig.CONFIG_MODE_MCHSELFAPP1.equals(configMode)){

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

        }else if(RateConfig.CONFIG_MODE_MCHSELFAPP1.equals(configMode)){

            return Arrays.asList(
                    (infoId + "_" + RateConfig.MCHRATE)
            );

        }

        return new ArrayList<>();
    }

}
