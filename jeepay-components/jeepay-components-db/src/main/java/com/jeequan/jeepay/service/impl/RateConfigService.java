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
package com.jeequan.jeepay.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.MchApplyment;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.applyment.ApplymentBasicInfo;
import com.jeequan.jeepay.core.model.applyment.PaywayFee;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.mapper.RateConfigMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * <p>
 * 费率配置表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-03-12
 */
@Service
@Slf4j
public class RateConfigService extends ServiceImpl<RateConfigMapper, RateConfig> {

    @Autowired private MchApplymentService mchApplymentService;
    @Autowired private AgentInfoService agentInfoService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private MchAppService mchAppService;
    @Autowired private MchPayPassageService mchPayPassageService;


    /** 重新设置费率 */
    @Transactional
    public void resetRate(List<RateConfig> list, LambdaQueryWrapper<RateConfig> delWrapper, RateConfig mainRateConfig, boolean noCheckRuleFlag, List<RateConfig> delList,
                          String delPaywayCodeListStr){

        // 先删除
        remove(delWrapper);

        //插入
        saveBatch(list);

        // 校验: 如果有异常， 那么直接回滚！

        // 代理商默认费率 infoId = ISVNO_AGENTDEF ::: 先校验默认费率的设置值
        if(StringUtils.isNotEmpty(mainRateConfig.extv().getString(RateConfig.AGENTDEF))){
            checkByDefaultFee(mainRateConfig.getInfoId(), mainRateConfig.getInfoType(), mainRateConfig.getIfCode(), JSON.parseArray(mainRateConfig.extv().getString(RateConfig.AGENTDEF), PaywayFee.class), "代理商默认费率异常： ");
        }

        // 商户默认费率 infoId = ISVNO_MCHAPPLYDEF ::: 先校验默认费率的设置值
        if(StringUtils.isNotEmpty(mainRateConfig.extv().getString(RateConfig.MCHAPPLYDEF))){
            checkByDefaultFee(mainRateConfig.getInfoId(), mainRateConfig.getInfoType(), mainRateConfig.getIfCode(), JSON.parseArray(mainRateConfig.extv().getString(RateConfig.MCHAPPLYDEF), PaywayFee.class), "商户默认费率异常： ");
        }

        // 服务商底价 infoId = ISVNO_ISVCOST
        if(StringUtils.isNotEmpty(mainRateConfig.extv().getString(RateConfig.ISVCOST))){
            if(!noCheckRuleFlag) { //当不校验规则， 那么直接放行
                checkFeeByIsv(mainRateConfig.getInfoId(), mainRateConfig.getIfCode(), JSON.parseArray(mainRateConfig.extv().getString(RateConfig.ISVCOST), PaywayFee.class));
            }
        }

        // 商户费率
        if(StringUtils.isNotEmpty(mainRateConfig.extv().getString(RateConfig.MCHRATE))){
            if(!noCheckRuleFlag){ //当不校验规则， 那么直接放行
                checkFeeByMch("", mainRateConfig.getInfoId(), mainRateConfig.getIfCode(), JSON.parseArray(mainRateConfig.extv().getString(RateConfig.MCHRATE), PaywayFee.class));
            }
        }

        // 代理商费率
        if(StringUtils.isNotEmpty(mainRateConfig.extv().getString(RateConfig.AGENTRATE))){
            checkFeeByAgent(mainRateConfig.getInfoId(), mainRateConfig.getIfCode(), JSON.parseArray(mainRateConfig.extv().getString(RateConfig.AGENTRATE), PaywayFee.class));
        }


        // 删除集合
        if(delList != null && !delList.isEmpty()){

            boolean isAllSkip = false;

            // 服务商底价 infoId = ISVNO_ISVCOST,  判断是否存在数据， 如果没有数据直接返回， 避免超时查询。
            if(StringUtils.isNotEmpty(mainRateConfig.extv().getString(RateConfig.ISVCOST))  && StringUtils.isNotEmpty(delPaywayCodeListStr)){

                List<String> delWayCodeList = JSON.parseArray(delPaywayCodeListStr, String.class); // 如果除了isv没有任何角色有过配置， 那么直接不需要循环查询了。
                long allCount = this.count(RateConfig.gw()
                        .ne(RateConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
                        .eq(RateConfig::getIfCode, mainRateConfig.getIfCode())
                        .in(RateConfig::getWayCode, delWayCodeList)
                );
                isAllSkip = allCount == 0;
            }

            long delCount = 0L;

            long closeMchPassageCount = 0L;

            for (RateConfig rateConfig : delList) {

                if(isAllSkip){
                    break;
                }

                boolean isDel = this.remove(new LambdaUpdateWrapper<RateConfig>()
                        .eq(RateConfig::getInfoId, rateConfig.getInfoId())
                        .eq(RateConfig::getInfoType, rateConfig.getInfoType())
                        .eq(RateConfig::getIfCode, rateConfig.getIfCode())
                        .eq(RateConfig::getWayCode, rateConfig.getWayCode())
                );

                // 关闭商户费率，  同时关闭 商户开启的支付接口
                if(CS.SYS_ROLE_TYPE.MCH_APP.equals(rateConfig.getInfoType())){
                    boolean isCloseFlag = mchPayPassageService.update(new LambdaUpdateWrapper<MchPayPassage>().set(MchPayPassage::getState, CS.NO)
                            .eq(MchPayPassage::getAppId, RateConfig.getRealInfoId(rateConfig.getInfoId()))
                            .eq(MchPayPassage::getIfCode, rateConfig.getIfCode())
                            .eq(MchPayPassage::getWayCode, rateConfig.getWayCode())
                            .eq(MchPayPassage::getState, CS.YES)
                    );

                    if(isCloseFlag){
                        closeMchPassageCount ++;
                    }
                }

                if(isDel){
                    delCount ++;
                }
            }

            log.info("删除下级配置信息： 共匹配到待删除数据{}条， 删除成功： {}条,  关闭商户通道：{} 个, isAllSkip={} ", delList.size(), delCount, closeMchPassageCount, isAllSkip);
        }
    }

    public Map<String, PaywayFee> queryPaywayFeeMap(String infoId, String infoType, String ifCode){

        Map<String, PaywayFee> result = new HashMap<>();

        list(RateConfig.gw().eq(RateConfig::getInfoId, infoId).eq(RateConfig::getInfoType, infoType).eq(RateConfig::getIfCode, ifCode)).stream().forEach(r -> {
            result.put(r.getWayCode(), r.getPaywayFeeDetail().toJavaObject(PaywayFee.class));
        });

        return result;
    }

    public Map<String, RateConfig> queryRateConfigMap(String infoId, String infoType, String ifCode){
        return queryRateConfigMap(Arrays.asList(infoId), infoType, ifCode);
    }

    public Map<String, RateConfig> queryRateConfigMap(List<String> infoIdList, String infoType, String ifCode){

        Map<String, RateConfig> result = new HashMap<>();
        if(infoIdList.isEmpty()){
            return result;
        }

        list(RateConfig.gw().in(RateConfig::getInfoId, infoIdList).eq(RateConfig::getInfoType, infoType).eq(RateConfig::getIfCode, ifCode)).stream().forEach(r -> {
            result.put(r.getWayCode(), r);
        });

        return result;
    }



    /**  根据进件信息查询 配置过的费率 */
    public Map<String, PaywayFee> queryPaywayFeeMapByApplyment(String applyId){

        Map<String, PaywayFee> result = new HashMap<>();

        // 没有进件信息
        if(StringUtils.isEmpty(applyId)){
            return result;
        }

        MchApplyment mchApplyment = mchApplymentService.getById(applyId);

        if(mchApplyment == null || StringUtils.isEmpty(mchApplyment.getApplyDetailInfo())){
            return result;
        }

        ApplymentBasicInfo applymentBasicInfo = JSON.parseObject(mchApplyment.getApplyDetailInfo(), ApplymentBasicInfo.class);

        if(applymentBasicInfo == null || applymentBasicInfo.getPaywayFeeList() == null){
            return result;
        }

        applymentBasicInfo.getPaywayFeeList().stream().forEach(r -> {
            result.put(r.getWayCode(), r);
        });
        return result;
    }


    /** 查询所有支持的支付方式 **/
    public Set<String> getAllWayCodes(Collection wayCodes, String ifCode, String infoId, String infoType){

        Set<String> result = new HashSet<>();

        list(RateConfig.gw().select(RateConfig::getWayCode)
                .in(RateConfig::getWayCode, wayCodes)
                .eq(RateConfig::getInfoId, infoId)
                .eq(RateConfig::getInfoType, infoType)
                .eq(RateConfig::getIfCode, ifCode)
        ).stream().forEach(r -> result.add(r.getWayCode()));

        return result;

    }

    /** 查询所有支持的支付方式 **/
    public Set<String> getAllWayCodesByInfoId(String ifCode, String infoId, String infoType){
        return getAllWayCodesByInfoIds(ifCode, Arrays.asList(infoId),infoType);
    }


    /** 查询所有支持的支付方式 **/
    public Set<String> getAllWayCodesByInfoIds(String ifCode, List<String> infoIds, String infoType){

        Set<String> result = new HashSet<>();

        if(infoIds.isEmpty()){
            return result;
        }

        list(RateConfig.gw().select(RateConfig::getWayCode)
                .in(RateConfig::getInfoId, infoIds)
                .eq(RateConfig::getInfoType, infoType)
                .eq(RateConfig::getIfCode, ifCode)
        ).stream().forEach(r -> result.add(r.getWayCode()));

        return result;

    }

    /** 获取费率信息 **/
    public PaywayFee getPaywayFee(String ifCode, String wayCode, String infoId, String infoType){

        RateConfig rateConfig = getOne(
                RateConfig.gw().eq(RateConfig::getInfoId, infoId).eq(RateConfig::getInfoType, infoType).eq(RateConfig::getWayCode, wayCode).eq(RateConfig::getIfCode, ifCode)
        );

        if(rateConfig == null){
            return null;
        }

        return JSON.toJavaObject(rateConfig.getPaywayFeeDetail(), PaywayFee.class);
    }


    /** 获取费率信息 (商户的配置信息) **/
    public PaywayFee getPaywayFeeByMch(String ifCode, String wayCode, String appId){
        return getPaywayFee(ifCode, wayCode, RateConfig.buildInfoId(appId, RateConfig.MCHRATE), CS.SYS_ROLE_TYPE.MCH_APP + "");
    }

    /** 获取费率信息 (服务商底价) **/
    public PaywayFee getPaywayFeeByIsvCost(String ifCode, String wayCode, String isvNo){
        return getPaywayFee(ifCode, wayCode, RateConfig.buildInfoId(isvNo, RateConfig.ISVCOST), CS.SYS_ROLE_TYPE.ISV + "");
    }

    /** 获取费率信息 (代理商费率) **/
    public PaywayFee getPaywayFeeByAgent(String ifCode, String wayCode, String agentNo){
        return getPaywayFee(ifCode, wayCode, RateConfig.buildInfoId(agentNo, RateConfig.AGENTRATE), CS.SYS_ROLE_TYPE.AGENT + "");
    }


    /** 校验： 服务商底价 **/
    public void checkFeeByIsv(String isvNo, String ifCode, List<PaywayFee> mainPaywayFeeList){

        if(mainPaywayFeeList.isEmpty()){
            return ;
        }

        // map
        Map<String, PaywayFee> mainPaywayFeeMap = new HashMap<>();
        mainPaywayFeeList.stream().forEach(r -> mainPaywayFeeMap.put(r.getWayCode(), r));


        // 需要比较的所有集合
        Map<String, List<RateConfig>> allRateConfigMap = new HashMap<>();

        //查询一级代理商，
        List<String> agentInfoIdList = new ArrayList<>();

        // 判断是否支持代理商
        if(SysConfigService.IS_HAS_AGENT_ENT){
            agentInfoService.list(AgentInfo.gw().select(AgentInfo::getAgentNo).eq(AgentInfo::getIsvNo, isvNo).eq(AgentInfo::getPid, ""))
                    .stream().forEach(r -> agentInfoIdList.add(RateConfig.appendInfoByAgent(r.getAgentNo())));
        }

        Map<String, RateConfig> agentResult = queryRateConfigMap(agentInfoIdList, CS.SYS_ROLE_TYPE.AGENT, ifCode);
        addAllRateConfigMap(agentResult, allRateConfigMap); // 添加到判断列表

        // 查询代理商默认费率
        Map<String, RateConfig> agentDefResult = queryRateConfigMap(Arrays.asList(isvNo + "_" +RateConfig.AGENTDEF), CS.SYS_ROLE_TYPE.ISV, ifCode);
        addAllRateConfigMap(agentDefResult, allRateConfigMap); // 添加到判断列表


        // 查询商户默认费率
        Map<String, RateConfig> mchDefResult = queryRateConfigMap(Arrays.asList(RateConfig.appendInfoByMchDef(isvNo)), CS.SYS_ROLE_TYPE.ISV, ifCode);
        addAllRateConfigMap(mchDefResult, allRateConfigMap); // 添加到判断列表

        // 查询直属商户费率
        List<String> mchIdList = new ArrayList<>();
        mchInfoService.list(MchInfo.gw().select(MchInfo::getMchNo).eq(com.jeequan.jeepay.core.entity.MchInfo::getIsvNo, isvNo)
                        .and(c -> {
                            c.eq(MchInfo::getAgentNo, "").or().isNull(com.jeequan.jeepay.core.entity.MchInfo::getAgentNo);
                        }))
                .stream().forEach(r -> mchIdList.add(r.getMchNo()));

        List<String> mchAppInfoIdList = new ArrayList<>();
        if(!mchIdList.isEmpty()){
            mchAppService.list(MchApp.gw().select(MchApp::getAppId).in(MchApp::getMchNo, mchIdList)).stream().forEach(r -> mchAppInfoIdList.add(RateConfig.appendInfoByMchApp(r.getAppId())));
        }
        Map<String, RateConfig> mchAppResult = queryRateConfigMap(mchAppInfoIdList, CS.SYS_ROLE_TYPE.MCH_APP, ifCode);
        addAllRateConfigMap(mchAppResult, allRateConfigMap); // 添加到判断列表

        // 比较
        commonCompare(mainPaywayFeeMap, allRateConfigMap, -10, "");
    }

    /** 校验： 代理商费率 **/
    public void checkFeeByAgent(String agentNo, String ifCode, List<PaywayFee> mainPaywayFeeList){

        if(mainPaywayFeeList.isEmpty()){
            return ;
        }

        // map
        Map<String, PaywayFee> mainPaywayFeeMap = new HashMap<>();
        mainPaywayFeeList.stream().forEach(r -> mainPaywayFeeMap.put(r.getWayCode(), r));

        // 需要比较的所有集合 （ 配置费率 》= 上级费率 ）
        Map<String, List<RateConfig>> allRateConfigMapByGe = new HashMap<>();

        // 查询上级代理商
        AgentInfo currentAgentInfo = agentInfoService.getById(agentNo);
        if(StringUtils.isNotEmpty(currentAgentInfo.getPid())){
            Map<String, RateConfig> parentAgentResult = queryRateConfigMap(Arrays.asList(RateConfig.appendInfoByAgent(currentAgentInfo.getPid())), CS.SYS_ROLE_TYPE.AGENT, ifCode);
            addAllRateConfigMap(parentAgentResult, allRateConfigMapByGe); // 添加到判断列表
        }

        // 查询服务商底价
        Map<String, RateConfig> isvResult = queryRateConfigMap(Arrays.asList(RateConfig.appendInfoByIsvCost(currentAgentInfo.getIsvNo())), CS.SYS_ROLE_TYPE.ISV, ifCode);
        addAllRateConfigMap(isvResult, allRateConfigMapByGe); // 添加到判断列表


        // 判断
        commonCompare(mainPaywayFeeMap, allRateConfigMapByGe, 10, "");

        // 需要比较的所有集合 （ 配置费率 《= 下级的费率 ）
        Map<String, List<RateConfig>> allRateConfigMapByLe = new HashMap<>();

        //查询下级代理商，
        List<String> subAgentInfoIdList = new ArrayList<>();
        agentInfoService.list(AgentInfo.gw().select(AgentInfo::getAgentNo).eq(AgentInfo::getPid, agentNo))
                .stream().forEach(r -> subAgentInfoIdList.add(RateConfig.appendInfoByAgent(r.getAgentNo())));

        Map<String, RateConfig> agentResult = queryRateConfigMap(subAgentInfoIdList, CS.SYS_ROLE_TYPE.AGENT, ifCode);
        addAllRateConfigMap(agentResult, allRateConfigMapByLe); // 添加到判断列表


        // 查询代理商默认费率
        Map<String, RateConfig> agentDefResult = queryRateConfigMap(Arrays.asList(RateConfig.appendInfoByAgentDef(agentNo)), CS.SYS_ROLE_TYPE.AGENT, ifCode);
        addAllRateConfigMap(agentDefResult, allRateConfigMapByLe); // 添加到判断列表

        // 查询商户默认费率
        Map<String, RateConfig> mchDefResult = queryRateConfigMap(Arrays.asList(RateConfig.appendInfoByMchDef(agentNo)), CS.SYS_ROLE_TYPE.AGENT, ifCode);
        addAllRateConfigMap(mchDefResult, allRateConfigMapByLe); // 添加到判断列表

        // 查询下级商户费率
        List<String> mchIdList = new ArrayList<>();
        mchInfoService.list(MchInfo.gw().select(MchInfo::getMchNo).eq(com.jeequan.jeepay.core.entity.MchInfo::getAgentNo, agentNo))
                .stream().forEach(r -> mchIdList.add(r.getMchNo()));

        List<String> mchAppInfoIdList = new ArrayList<>();
        if(!mchIdList.isEmpty()){
            mchAppService.list(MchApp.gw().select(MchApp::getAppId).in(MchApp::getMchNo, mchIdList)).stream().forEach(r -> mchAppInfoIdList.add(RateConfig.appendInfoByMchApp(r.getAppId())));
        }
        Map<String, RateConfig> mchAppResult = queryRateConfigMap(mchAppInfoIdList, CS.SYS_ROLE_TYPE.MCH_APP, ifCode);
        addAllRateConfigMap(mchAppResult, allRateConfigMapByLe); // 添加到判断列表

        // 判断
        commonCompare(mainPaywayFeeMap, allRateConfigMapByLe, -10, "");
    }

    /** 校验： 商户费率 可通过 mchNo 或者  mchAppId查询  **/
    public void checkFeeByMch(String mchNo, String mchAppId, String ifCode, List<PaywayFee> mainPaywayFeeList){

        if(mainPaywayFeeList.isEmpty()){
            return ;
        }

        // map
        Map<String, PaywayFee> mainPaywayFeeMap = new HashMap<>();
        mainPaywayFeeList.stream().forEach(r -> mainPaywayFeeMap.put(r.getWayCode(), r));


        // 需要比较的所有集合
        Map<String, List<RateConfig>> allRateConfigMap = new HashMap<>();

        // 查询商户信息
        MchInfo mchInfo = null;
        if(StringUtils.isNotEmpty(mchAppId)){
            mchInfo = mchInfoService.getById(mchAppService.getById(mchAppId).getMchNo());
        }else{
            mchInfo = mchInfoService.getById(mchNo);
        }

        // 普通商户不校验 且 代理商号为空的
        if(mchInfo.getType() == CS.MCH_TYPE_NORMAL && StringUtils.isEmpty(mchInfo.getAgentNo())){
            return ;
        }

        // 代理商下的商户
        if(StringUtils.isNotEmpty(mchInfo.getAgentNo())){

            Map<String, RateConfig> agentResult = queryRateConfigMap(Arrays.asList(RateConfig.appendInfoByAgent(mchInfo.getAgentNo())), CS.SYS_ROLE_TYPE.AGENT, ifCode);
            addAllRateConfigMap(agentResult, allRateConfigMap); // 添加到判断列表

        }else{ // 运营直属商户

            Map<String, RateConfig> agentResult = queryRateConfigMap(Arrays.asList(RateConfig.appendInfoByIsvCost(mchInfo.getIsvNo())), CS.SYS_ROLE_TYPE.ISV, ifCode);
            addAllRateConfigMap(agentResult, allRateConfigMap); // 添加到判断列表
        }

        // 比较
        commonCompare(mainPaywayFeeMap, allRateConfigMap, 10, "");
    }


    /** 校验： 代理商默认费率， 商户默认费率 **/
    public void checkByDefaultFee(String infoId, String infoType, String ifCode, List<PaywayFee> mainPaywayFeeList, String errorInfoPrefix){

        if(mainPaywayFeeList.isEmpty()){
            return ;
        }

        // map
        Map<String, PaywayFee> mainPaywayFeeMap = new HashMap<>();
        mainPaywayFeeList.stream().forEach(r -> mainPaywayFeeMap.put(r.getWayCode(), r));


        // 需要比较的所有集合
        Map<String, List<RateConfig>> allRateConfigMap = new HashMap<>();

        // 查询主配置费率
        String configInfoId = CS.SYS_ROLE_TYPE.ISV.equals(infoType) ? RateConfig.appendInfoByIsvCost(infoId) : RateConfig.appendInfoByAgent(infoId);
        Map<String, RateConfig> agentResult = queryRateConfigMap(Arrays.asList(configInfoId), infoType, ifCode);
        addAllRateConfigMap(agentResult, allRateConfigMap); // 添加到判断列表

        // 比较
        commonCompare(mainPaywayFeeMap, allRateConfigMap, 10,  errorInfoPrefix);
    }


    /** 比较配置信息 与 查询到的 **/
    private void commonCompare(Map<String, PaywayFee> mainPaywayFeeMap, Map<String, List<RateConfig>> allRateConfigMap, int expect, String prefix){

        // 遍历比较
        for (String wayCode : mainPaywayFeeMap.keySet()) {

            PaywayFee mainFee = mainPaywayFeeMap.get(wayCode);
            List<RateConfig> compareRateConfigList = allRateConfigMap.get(wayCode);
            if(CollUtil.isEmpty(compareRateConfigList)){
                continue;
            }

            for (RateConfig rateConfig : compareRateConfigList) {

                PaywayFee compareFee = rateConfig.getPaywayFeeDetail().toJavaObject(PaywayFee.class);
                if(compareFee != null){
                    // 有问题直接抛异常。
                    try {
                        mainFee.compareByFee(compareFee, expect, "$INFONAME$");
                    } catch (Exception e) {
                        throw new BizException(prefix + e.getMessage().replace("$INFONAME$", getInfoName(rateConfig.getInfoId(), rateConfig.getInfoType())));
                    }
                }
            }
        }
    }


    /** 添加配置条目  **/
    private void addAllRateConfigMap(Map<String, RateConfig> dbResult, Map<String, List<RateConfig>> allRateConfigMap){
        for (String wayCode : dbResult.keySet()) {
            if(allRateConfigMap.get(wayCode) == null){
                allRateConfigMap.put(wayCode, new ArrayList<>());
            }
            allRateConfigMap.get(wayCode).add(dbResult.get(wayCode));
        }
    }

    /** 解析infoName **/
    public String getInfoName(String infoId, String infoType){

        if(infoId.indexOf(RateConfig.AGENTRATE) >= 0){ // 代理商费率

//            return "代理商:" + agentInfoService.getById(RateConfig.getRealInfoId(infoId)).getAgentShortName();
            return "代理费率";

        }else if(infoId.indexOf(RateConfig.MCHRATE) >= 0){

            return "商户:" + mchAppService.getById(RateConfig.getRealInfoId(infoId)).getMchNo();


        }else if(infoId.indexOf(RateConfig.ISVCOST) >= 0){

            return "服务商底价";


        }else if(infoId.indexOf(RateConfig.AGENTDEF) >= 0){

            return "代理商默认费率";


        }else if(infoId.indexOf(RateConfig.MCHAPPLYDEF) >= 0){
            return "商户默认费率";
        }

        return "";

    }


    /**  查询服务商支持进件的wayCodes */
    public Set<String> queryWayCodesByIsvApplymentSupport(Collection<String> wayCodes, String ifCode, String isvNo){

        HashSet<String> result = new HashSet<>();

        if(wayCodes.isEmpty()){
            return result;
        }

        list(RateConfig.gw().select(RateConfig::getWayCode)
                .in(RateConfig::getWayCode, wayCodes)
                .eq(RateConfig::getIfCode, ifCode)
                .eq(RateConfig::getInfoId, RateConfig.appendInfoByIsvCost(isvNo))
                .eq(RateConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
                .eq(RateConfig::getApplymentSupport, CS.YES)) //只查询支持进件的
                .stream().forEach(r -> result.add(r.getWayCode()));

        return result;
    }

    /** 查询商户的费率配置 (用作支付下单校验) **/
    public PaywayFee queryCreateOrderPaywayFee(String mchId, String mchAppId, String ifCode, String wayCode){

        boolean isCheckPaywayFeeNull = !StringUtils.equalsAny(wayCode, CS.PAY_WAY_CODE.ORDER_DIVISION, CS.PAY_WAY_CODE.BALANCE_DIVISION);

        MchInfo mchInfo = mchInfoService.getById(mchId);

        // 特约商户
        if(isCheckPaywayFeeNull && mchInfo.getType() == CS.MCH_TYPE_ISVSUB){

            // 检查服务商
            if(getPaywayFeeByIsvCost(ifCode, wayCode, mchInfo.getIsvNo()) == null){
                throw new BizException("费率配置有误[上级服务商底价未配置]");
            }

            // 检查代理商
            if(StringUtils.isNotEmpty(mchInfo.getAgentNo())){

                // 所有的代理商infoId
                List<String> agentInfoIdList = new ArrayList<>();
                agentInfoService.queryAllParentAgentNo(mchInfo.getAgentNo()).stream().forEach(r -> agentInfoIdList.add(RateConfig.appendInfoByAgent(r)));

                // 查询代理商的配置项
                long rateCount = this.count(RateConfig.gw().in(RateConfig::getInfoId, agentInfoIdList).eq(RateConfig::getIfCode, ifCode).eq(RateConfig::getWayCode, wayCode));

                if(agentInfoIdList.size() != rateCount){
                    throw new BizException("费率配置有误[上级代理商未配置]");
                }
            }
        }

        return getPaywayFeeByMch(ifCode, wayCode, mchAppId);
    }

    /**  查询转账费率信息， 可能为空  **/
    public PaywayFee queryTransferCreateOrderPaywayFee(String mchId, String mchAppId, String ifCode, String wayCode){

        // 查询商户是否有配置
        PaywayFee result = getPaywayFeeByMch(ifCode, wayCode, mchAppId);

        // 商户未配置， 直接返回null
        if(result == null){
            return null;
        }

        // 如果有配置， 那么需要判断代理商等一系列是否配置（有异常会向外抛）。
        return queryCreateOrderPaywayFee(mchId, mchAppId, ifCode, wayCode);
    }







}
