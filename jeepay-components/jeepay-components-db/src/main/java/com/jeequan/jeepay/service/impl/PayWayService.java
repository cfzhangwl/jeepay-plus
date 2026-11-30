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
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.applyment.PaywayFee;
import com.jeequan.jeepay.db.entity.PayInterfaceDefine;
import com.jeequan.jeepay.db.entity.PayWay;
import com.jeequan.jeepay.db.entity.RateConfig;
import com.jeequan.jeepay.service.mapper.PayWayMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * <p>
 * 支付方式表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-04-27
 */
@Service
public class PayWayService extends ServiceImpl<PayWayMapper, PayWay> {

    @Autowired private PayInterfaceDefineService payInterfaceDefineService;
    @Autowired private RateConfigService rateConfigService;
    @Autowired private AgentInfoService agentInfoService;


    /** 用于费率配置显示时的支付方式查询  **/
    public IPage<PayWay> queryWayListByRate(String ifCode, String belongIsvNo, String belongAgentNo, boolean isOnlyApplymentSupport){

        // 需要查询的所有的支付方式
        Set<String> allWayCodes = new HashSet<>();

        // 查询支付接口 支持的支付方式
        PayInterfaceDefine payInterfaceDefine = payInterfaceDefineService.getById(ifCode);
        if(payInterfaceDefine.getWayCodes().isEmpty()){
            return new Page<>(); //无任何产品
        }

        // 支付接口支持的所有的支付方式
        for (Object wayCodeObject : payInterfaceDefine.getWayCodes()) {
            allWayCodes.add(((JSONObject)wayCodeObject).getString("wayCode"));
        }

        // 服务商的配置信息
        Map<String, PaywayFee> isvPaywayFeeMap = new HashMap<>();

        // 查询服务商所有的配置
        if(StringUtils.isNotEmpty(belongIsvNo)){

            Map<String, PaywayFee> map = rateConfigService.queryPaywayFeeMap(RateConfig.appendInfoByIsvCost(belongIsvNo), CS.SYS_ROLE_TYPE.ISV, ifCode);
            for (PaywayFee paywayFeeItem : map.values()) {

                // 如果只显示进件支持的 && 当前不支持进件
                if(isOnlyApplymentSupport && paywayFeeItem.getApplymentSupport() != CS.YES){
                    continue;
                }

                // 清空信息
                PaywayFee paywayFee = new PaywayFee();
                paywayFee.setApplymentSupport(paywayFeeItem.getApplymentSupport());
                paywayFee.setFeeType(paywayFeeItem.getFeeType());
                if(PaywayFee.FEE_TYPE_LEVEL.equals(paywayFeeItem.getFeeType()) && paywayFeeItem.getLevelList() != null){ // 阶梯费率
                    for (PaywayFee fee : paywayFeeItem.getLevelList()) {
                        fee.setFeeRate(null);
                    }
                    paywayFee.setLevelList(paywayFeeItem.getLevelList());
                }

                if(paywayFeeItem.getCreditCardPaywayFee() != null && paywayFeeItem.getLevelList() != null){
                    for (PaywayFee fee : paywayFeeItem.getCreditCardPaywayFee().getLevelList()) {
                        fee.setFeeRate(null);
                    }
                    paywayFee.setCreditCardPaywayFee(paywayFeeItem.getCreditCardPaywayFee());
                }

                isvPaywayFeeMap.put(paywayFeeItem.getWayCode(), paywayFee);
            }

            // 取两个的交集
            allWayCodes = CollUtil.intersectionDistinct(allWayCodes, isvPaywayFeeMap.keySet());
        }else{
            // 服务商是空： 只有两种清空：  1. 配置服务商的费率， 2.自营商户。
        }

        if(allWayCodes.isEmpty()){
            return new Page<>(); //无任何产品
        }

        if(StringUtils.isNotEmpty(belongAgentNo)){

            List<String> agentInfoIds = new ArrayList<>();
            agentInfoService.queryAllParentAgentNo(belongAgentNo).stream().forEach(a -> agentInfoIds.add(RateConfig.appendInfoByAgent(a)));

            // 查询全部的代理商费率 ( 不可通过 agentInfoIds 需要查询每一个， 然后取到 交集 )
            for (String agentInfoId : agentInfoIds) {
                Set<String> agentWayCodes = rateConfigService.getAllWayCodesByInfoId(ifCode, agentInfoId, CS.SYS_ROLE_TYPE.AGENT);
                allWayCodes = CollUtil.intersectionDistinct(allWayCodes, agentWayCodes);
            }
        }

        if(allWayCodes.isEmpty()){
            return new Page<>(); //无任何产品
        }


        LambdaQueryWrapper<PayWay> condition = PayWay.gw();
        condition.orderByAsc(PayWay::getWayCode);
        condition.in(PayWay::getWayCode, allWayCodes);

        List<PayWay> result = list(condition);
        for (PayWay payWay : result) {

            // 添加服务商的配置参数（包含是否支持进件， 费率模式等） [ 固定格式： 不支持更改 ]
            payWay.addExt("fixConfig", isvPaywayFeeMap.get(payWay.getWayCode()));
        }

        // 构造分页
        return new Page<PayWay>().setRecords(result).setTotal(result.size());
    }

}
