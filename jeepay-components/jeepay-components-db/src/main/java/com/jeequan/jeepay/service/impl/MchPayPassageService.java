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
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.mapper.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 商户支付通道表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-04-27
 */
@Service
public class MchPayPassageService extends ServiceImpl<MchPayPassageMapper, MchPayPassage> {

    @Autowired private MchInfoMapper mchInfoMapper;
    @Autowired private MchAppMapper mchAppMapper;
    @Autowired private PayInterfaceDefineService payInterfaceDefineService;
    @Autowired private PayInterfaceConfigMapper payInterfaceConfigMapper;
    @Autowired private RateConfigMapper rateConfigMapper;


    /**
     * 支付方式 <--> 通道配置
     * 右侧列表（可用的支付接口）
     *
     * **/
    public List<PayInterfaceDefine> availablePayInterface(String appId, String wayCode) {

        MchApp mchApp = mchAppMapper.selectById(appId);
        MchInfo mchInfo = mchInfoMapper.selectById(mchApp.getMchNo());

        Set<String> ifCodes = new HashSet<>();

        // 查询出 商户配置过费率的支付接口
        Map<String, RateConfig> rateConfigMap = new HashMap<>();
        for (RateConfig rateConfig : rateConfigMapper.selectList(
                RateConfig.gw()
                        .eq(RateConfig::getInfoId, RateConfig.appendInfoByMchApp(appId))
                        .eq(RateConfig::getInfoType, CS.SYS_ROLE_TYPE.MCH_APP)
                        .eq(RateConfig::getWayCode, wayCode)
        )) {
            rateConfigMap.put(rateConfig.getIfCode(), rateConfig);
            ifCodes.add(rateConfig.getIfCode());
        }

        if(rateConfigMap.isEmpty()){
            return new ArrayList<>();
        }

        // 查询出 商户配置过 支付接口参数的  列表
        Map<String, PayInterfaceConfig> payInterfaceConfigMap = new HashMap<>();

        payInterfaceConfigMapper.selectList(PayInterfaceConfig.gw().eq(PayInterfaceConfig::getInfoId, appId).eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.MCH_APP)
                .in(PayInterfaceConfig::getIfCode, ifCodes)
                .eq(PayInterfaceConfig::getState, CS.YES)
        ).stream().forEach(r -> payInterfaceConfigMap.put(r.getIfCode(), r));

        if(payInterfaceConfigMap.isEmpty()){
            return new ArrayList<>();
        }

        // 筛选 删除未配置支付参数的渠道
        ifCodes = ifCodes.stream().filter(r -> payInterfaceConfigMap.get(r) != null).collect(Collectors.toSet());
        if (CollUtil.isEmpty(ifCodes)) {
            return new ArrayList<>();
        }

        // 特约商户筛选上级代理和服务商已配置支付参数的通道
        if(mchInfo.getType() == CS.MCH_TYPE_ISVSUB){
            // 查询服务商开通的进件接口
            ifCodes = payInterfaceConfigMapper.selectList(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode)
                    .eq(PayInterfaceConfig::getInfoId, mchInfo.getIsvNo())
                    .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
                    .eq(PayInterfaceConfig::getState, CS.YES)
                    .in(PayInterfaceConfig::getIfCode, ifCodes)
            ).stream().map(PayInterfaceConfig::getIfCode).collect(Collectors.toSet());
            if (CollUtil.isEmpty(ifCodes)) {
                return new ArrayList<>();
            }

            // 查询代理商开通的进件接口
            if(StringUtils.isNotEmpty(mchInfo.getAgentNo())){
                ifCodes = payInterfaceConfigMapper.selectList(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode)
                        .eq(PayInterfaceConfig::getInfoId, mchInfo.getAgentNo())
                        .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.AGENT)
                        .eq(PayInterfaceConfig::getState, CS.YES)
                        .in(PayInterfaceConfig::getIfCode, ifCodes)
                ).stream().map(PayInterfaceConfig::getIfCode).collect(Collectors.toSet());
                if (CollUtil.isEmpty(ifCodes)) {
                    return new ArrayList<>();
                }
            }
        }

        // 查询当前开启的配置
        MchPayPassage mchPayPassage = this.findMchPayPassage(mchInfo.getMchNo(), mchApp, wayCode);
        String currentOpenIfCode = mchPayPassage != null ? mchPayPassage.getIfCode() : "";

        // 查询支付接口
        List<PayInterfaceDefine> result = payInterfaceDefineService.list(PayInterfaceDefine.gw().in(PayInterfaceDefine::getIfCode, ifCodes).eq(PayInterfaceDefine::getState, CS.YES));
        result.stream().forEach( r->  {

            r.addExt("configState", currentOpenIfCode.equals(r.getIfCode()) ? CS.YES : CS.NO );
            r.addExt("paywayFee", rateConfigMap.get(r.getIfCode()).getPaywayFeeDetail());

        });

        return result;
    }

    /** 根据唯一索引， 查询出商户可用的支付接口 **/
    public MchPayPassage findMchPayPassageByUniqueKey(String ifCode, String appId, String wayCode) {
        PayInterfaceDefine interfaceDefine = payInterfaceDefineService.getById(ifCode);
        if (interfaceDefine == null || interfaceDefine.getState() != CS.YES) {
            throw new BizException("当前选择的支付渠道不可用");
        }

        return getOne(MchPayPassage.gw()
                .eq(MchPayPassage::getIfCode, ifCode)
                .eq(MchPayPassage::getAppId, appId)
                .eq(MchPayPassage::getWayCode, wayCode));
    }

    /** 根据应用ID 和 支付方式， 查询出商户可用的支付接口 **/
    public MchPayPassage findMchPayPassage(String mchNo, com.jeequan.jeepay.core.entity.MchApp mchApp, String ifCode, String wayCode){
        MchPayPassage mchPayPassage = null;

        // 应用开启自选渠道时，需通过接口传入ifCode字段
        if (mchApp.getChooseIfCodeFlag() == CS.YES && StringUtils.isNotBlank(ifCode)) {
            mchPayPassage = this.findMchPayPassageByUniqueKey(ifCode, mchApp.getAppId(), wayCode);

            if (mchPayPassage == null) {
                mchPayPassage = new MchPayPassage();
                mchPayPassage.setIfCode(ifCode);
                mchPayPassage.setWayCode(wayCode);
            }
        }

        if (mchPayPassage == null) {
            // 根据支付方式， 查询出 该商户 可用的支付接口
            mchPayPassage = this.findMchPayPassage(mchNo, mchApp, wayCode);
        }

        return mchPayPassage;
    }

    /** 根据应用ID 和 支付方式， 查询出商户可用的支付接口 **/
    public MchPayPassage findMchPayPassage(String mchNo, com.jeequan.jeepay.core.entity.MchApp mchApp, String wayCode){
        String appId = mchApp.getAppId();

        List<MchPayPassage> list = list(MchPayPassage.gw()
                .eq(MchPayPassage::getMchNo, mchNo)
                .eq(MchPayPassage::getAppId, appId)
                .eq(MchPayPassage::getState, CS.YES)
                .eq(MchPayPassage::getWayCode, wayCode)
        );
        if (list.isEmpty()) {
            return null;
        }else { // 返回一个可用通道

            MchInfo mchInfo = mchInfoMapper.selectById(mchNo);

            // 通道配置的所有支付接口
            Set<String> ifCodeSet = list.stream().map(MchPayPassage::getIfCode).collect(Collectors.toSet());

            // 存在服务商，查询服务商支付参数配置是否开启
            if (StringUtils.isNotBlank(mchInfo.getIsvNo())) {
                ifCodeSet = payInterfaceConfigMapper.selectList(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode)
                        .eq(PayInterfaceConfig::getInfoId, mchInfo.getIsvNo())
                        .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
                        .in(PayInterfaceConfig::getIfCode, ifCodeSet)
                        .eq(PayInterfaceConfig::getState, CS.YES)
                ).stream().map(PayInterfaceConfig::getIfCode).collect(Collectors.toSet());
            }
            if (CollUtil.isEmpty(ifCodeSet)) {
                return null;
            }


            // 存在上级代理，查询上级代理支付参数配置是否开启
            if (StringUtils.isNotBlank(mchApp.getAgentNo())) {
                ifCodeSet = payInterfaceConfigMapper.selectList(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode)
                        .eq(PayInterfaceConfig::getInfoId, mchApp.getAgentNo())
                        .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.AGENT)
                        .in(PayInterfaceConfig::getIfCode, ifCodeSet)
                        .eq(PayInterfaceConfig::getState, CS.YES)
                ).stream().map(PayInterfaceConfig::getIfCode).collect(Collectors.toSet());
            }
            if (CollUtil.isEmpty(ifCodeSet)) {
                return null;
            }

            // 查询出  通道已配置的所有支付接口中  已配置参数的 列表
            ifCodeSet = payInterfaceConfigMapper.selectList(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode)
                    .eq(PayInterfaceConfig::getInfoId, appId).eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.MCH_APP)
                    .in(PayInterfaceConfig::getIfCode, ifCodeSet)
                    .eq(PayInterfaceConfig::getState, CS.YES)
                    .isNotNull(PayInterfaceConfig::getIfParams)
            ).stream().map(PayInterfaceConfig::getIfCode).collect(Collectors.toSet());
            if (CollUtil.isEmpty(ifCodeSet)) {
                return null;
            }

            // 查询出 通道已配置的所有支付接口中  已配置费率的
            ifCodeSet = rateConfigMapper.selectList(RateConfig.gw().select(RateConfig::getIfCode)
                    .eq(RateConfig::getInfoId, RateConfig.appendInfoByMchApp(appId))
                    .eq(RateConfig::getInfoType, CS.SYS_ROLE_TYPE.MCH_APP)
                    .eq(RateConfig::getWayCode, wayCode)
                    .in(RateConfig::getIfCode, ifCodeSet)
            ).stream().map(RateConfig::getIfCode).collect(Collectors.toSet());
            if (CollUtil.isEmpty(ifCodeSet)) {
                return null;
            }

            HashMap<String, MchPayPassage> mchPayPassageMap = new HashMap<>();

            for (MchPayPassage mchPayPassage:list) {
                if (ifCodeSet.contains(mchPayPassage.getIfCode())) {
                    mchPayPassageMap.put(mchPayPassage.getIfCode(), mchPayPassage);
                }
            }
            if (CollUtil.isEmpty(mchPayPassageMap.keySet())) {
                return null;
            }
            // 查询ifCode所有接口
            PayInterfaceDefine interfaceDefine = payInterfaceDefineService
                    .getOne(PayInterfaceDefine.gw()
                            .select(PayInterfaceDefine::getIfCode, PayInterfaceDefine::getState)
                            .eq(PayInterfaceDefine::getState, CS.YES)
                            .in(PayInterfaceDefine::getIfCode, mchPayPassageMap.keySet()), false);

            if (interfaceDefine != null) {
                return mchPayPassageMap.get(interfaceDefine.getIfCode());
            }
        }
        return null;
    }

    @Transactional
    public void updateMchPassageState(String appId, String wayCode, String ifCode, Byte state){

        MchApp mchApp = mchAppMapper.selectById(appId);

        // 全部关闭
        update(new LambdaUpdateWrapper<MchPayPassage>()
                .eq(MchPayPassage::getAppId, appId).eq(MchPayPassage::getWayCode, wayCode).set(MchPayPassage::getState, CS.NO));


        // 查询当前数据
        MchPayPassage mchPayPassage = getOne(MchPayPassage.gw().eq(MchPayPassage::getAppId, appId).eq(MchPayPassage::getWayCode, wayCode).eq(MchPayPassage::getIfCode, ifCode));

        if(mchPayPassage != null){
            MchPayPassage updateRecord = new MchPayPassage();
            updateRecord.setId(mchPayPassage.getId());
            updateRecord.setState(state);
            updateById(updateRecord);
        }else{

            // 插入
            MchPayPassage insertRecord = new MchPayPassage();
            insertRecord.setMchNo(mchApp.getMchNo());
            insertRecord.setAppId(appId);
            insertRecord.setIfCode(ifCode);
            insertRecord.setWayCode(wayCode);
            insertRecord.setState(state);
            save(insertRecord);
        }
    }


}
