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
package com.jeequan.jeepay.bizcommons.manage;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.impl.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
* 商户通道配置信息
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/3/30 16:27
*/
@Component
public class MchPayPassageConfigManage {

    @Autowired private MchPayPassageService mchPayPassageService;
    @Autowired private PayWayService payWayService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private MchAppService mchAppService;
    @Autowired private RateConfigService rateConfigService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private PayInterfaceDefineService payInterfaceDefineService;

    /**
     * 支付方式 <--> 通道配置
     * 左侧列表（支付方式）
     *
     * **/
    public ApiRes queryPaywayList(String appId, String wayCode, String wayName, String wayType, String unionSearchId, IPage page) {

        //支付方式集合
        LambdaQueryWrapper<PayWay> wrapper = PayWay.gw();
        wrapper.eq(StrUtil.isNotBlank(wayType), PayWay::getWayType, wayType);
        wrapper.eq(StrUtil.isNotBlank(wayCode), PayWay::getWayCode, wayCode);
        wrapper.like(StrUtil.isNotBlank(wayName), PayWay::getWayName, wayName);

        // app模糊搜索
        if (StringUtils.isNotBlank(unionSearchId)) {
            wrapper.and(i -> {
               i.like(PayWay::getWayCode, unionSearchId)
               .or().like(PayWay::getWayName, unionSearchId);
            });
        }

        // 查询分页数据
        IPage<PayWay> result = payWayService.page(page, wrapper);

        // 无数据
        if(result.getRecords().isEmpty()){
            return ApiRes.page(result);
        }

        // 全部的支付方式
        Set<String> paywayCodeList = new HashSet<>();
        result.getRecords().stream().forEach(r -> paywayCodeList.add(r.getWayCode()));

        // 3、查询应用、服务商、代理商已配置参数的通道，以获取支付方式配置状态
        Map<String, Byte> paywayCodeStateMap = new HashMap<>();

        // 3.1 查询当前应用、支付方式的通道数据
        // 以通道状态判断
        List<MchPayPassage> mchPayPassages = mchPayPassageService.list(MchPayPassage.gw()
                .select(MchPayPassage::getWayCode, MchPayPassage::getState, MchPayPassage::getIfCode)
                .eq(MchPayPassage::getAppId, appId)
                .eq(MchPayPassage::getState, CS.YES)
                .in(MchPayPassage::getWayCode, paywayCodeList));
        if (CollUtil.isEmpty(mchPayPassages)) {
            return ApiRes.page(result);
        }

        // 当前操作应用
        MchApp mchApp = mchAppService.getById(appId);
        // 通道配置的所有支付接口
        Set<String> ifCodeSet = mchPayPassages.stream().map(MchPayPassage::getIfCode).collect(Collectors.toSet());

        // 3.2 筛选当前应用已配置参数的
        ifCodeSet = payInterfaceConfigService.list(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode)
                .eq(PayInterfaceConfig::getInfoId, appId).eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.MCH_APP)
                .in(PayInterfaceConfig::getIfCode, ifCodeSet)
                .eq(PayInterfaceConfig::getState, CS.YES)
                .isNotNull(PayInterfaceConfig::getIfParams)
        ).stream().map(PayInterfaceConfig::getIfCode).collect(Collectors.toSet());
        if (CollUtil.isEmpty(ifCodeSet)) {
            return ApiRes.page(result);
        }

        MchInfo mchInfo = mchInfoService.getById(mchApp.getMchNo());

        // 存在服务商，查询服务商支付参数配置是否开启
        if (StringUtils.isNotBlank(mchInfo.getIsvNo())) {
            ifCodeSet = payInterfaceConfigService.list(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode)
                    .eq(PayInterfaceConfig::getInfoId, mchInfo.getIsvNo())
                    .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
                    .in(PayInterfaceConfig::getIfCode, ifCodeSet)
                    .eq(PayInterfaceConfig::getState, CS.YES)
            ).stream().map(PayInterfaceConfig::getIfCode).collect(Collectors.toSet());
            if (CollUtil.isEmpty(ifCodeSet)) {
                return ApiRes.page(result);
            }
        }


        // 存在上级代理，查询上级代理支付参数配置是否开启
        if (StringUtils.isNotBlank(mchApp.getAgentNo())) {
            ifCodeSet = payInterfaceConfigService.list(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode)
                    .eq(PayInterfaceConfig::getInfoId, mchApp.getAgentNo())
                    .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.AGENT)
                    .in(PayInterfaceConfig::getIfCode, ifCodeSet)
                    .eq(PayInterfaceConfig::getState, CS.YES)
            ).stream().map(PayInterfaceConfig::getIfCode).collect(Collectors.toSet());
            if (CollUtil.isEmpty(ifCodeSet)) {
                return ApiRes.page(result);
            }
        }

        // 费率appId转换
        String appendInfoByMchApp = RateConfig.appendInfoByMchApp(appId);

        // 查询出 通道已配置的所有支付接口中  已配置费率的
        ifCodeSet = rateConfigService.list(RateConfig.gw().select(RateConfig::getIfCode)
                .eq(RateConfig::getInfoId, appendInfoByMchApp)
                .eq(RateConfig::getInfoType, CS.SYS_ROLE_TYPE.MCH_APP)
                .in(RateConfig::getWayCode, paywayCodeList)
                .in(RateConfig::getIfCode, ifCodeSet)
        ).stream().map(RateConfig::getIfCode).collect(Collectors.toSet());
        if (CollUtil.isEmpty(ifCodeSet)) {
            return ApiRes.page(result);
        }

        // 查询ifCode所有接口
        ifCodeSet = payInterfaceDefineService.list(PayInterfaceDefine.gw().select(PayInterfaceDefine::getIfCode)
                .eq(PayInterfaceDefine::getState, CS.YES)
                .in(PayInterfaceDefine::getIfCode, ifCodeSet)
        ).stream().map(PayInterfaceDefine::getIfCode).collect(Collectors.toSet());
        if (CollUtil.isEmpty(ifCodeSet)) {
            return ApiRes.page(result);
        }

        for (MchPayPassage r : mchPayPassages) {
            if(ifCodeSet.contains(r.getIfCode())){
                paywayCodeStateMap.put(r.getWayCode(), CS.YES);
            }
        }

        result.getRecords().stream().forEach(r -> {
            // 是否已经配置
            r.addExt("isConfig", paywayCodeStateMap.get(r.getWayCode()) != null ? CS.YES : CS.NO);
        });

        return ApiRes.page(result);
    }

}
