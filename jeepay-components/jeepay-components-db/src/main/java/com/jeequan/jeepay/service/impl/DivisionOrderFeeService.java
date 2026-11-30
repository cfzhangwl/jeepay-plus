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

import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.applyment.PaywayFee;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.db.entity.InfoAccountHistory;
import com.jeequan.jeepay.db.entity.OrderProfitSettRecord;
import com.jeequan.jeepay.db.entity.PayOrderDivisionRecord;
import com.jeequan.jeepay.db.entity.PayOrderDivisionRefundRecord;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.MutablePair;
import org.apache.commons.lang3.tuple.MutableTriple;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 订单分润结算记录 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-03-22
 */
@Service
@Slf4j
public class DivisionOrderFeeService {

    @Autowired private OrderProfitSettRecordService orderProfitSettRecordService;
    @Autowired private RateConfigService rateConfigService;
    @Autowired private AgentInfoService agentInfoService;
    @Autowired private InfoAccountService infoAccountService;
    @Autowired private PayOrderDivisionRecordService payOrderDivisionRecordService;
    @Autowired private PayOrderDivisionRefundRecordService payOrderDivisionRefundRecordService;


    /** 分账订单退款退分润 :  此处专门计算： 分账手续费。
     * **/
    @Transactional
    public MutableTriple<String, BigDecimal, BigDecimal> insertProfitByDivisionFeeRefund(String divisionRefundId, Long divisionRecordId){

        // 退分订单
        PayOrderDivisionRefundRecord payOrderDivisionRefundRecord = payOrderDivisionRefundRecordService.getById(divisionRefundId);

        // 分账订单
        PayOrderDivisionRecord payOrderDivisionRecord = payOrderDivisionRecordService.getById(divisionRecordId);

        // 无商户分账手续费， 无需计算
        if(payOrderDivisionRecord.getMchDivisionFeeAmount() == null || payOrderDivisionRecord.getMchDivisionFeeAmount().compareTo(BigDecimal.ZERO) <= 0){
            return null;
        }

        // 订单的实际收款金额 = 首次收款 - 全部退款金额
        Long calBaseAmount = payOrderDivisionRecord.getCalDivisionAmount() - payOrderDivisionRecord.getRefundAmount();

        // 查询全部的分佣数据
        OrderProfitSettRecord mchRecord = null;
        BigDecimal mchAllRefundProfit = BigDecimal.ZERO; // 商户全部退款利润 （一定是负数）
        BigDecimal mchAllRefundFee = BigDecimal.ZERO; // 商户全部退款费用  （一定是负数）

        // 平台利润账户
        OrderProfitSettRecord platformProfitRecord = null;
        BigDecimal platformProfitAllRefundProfit = BigDecimal.ZERO; // 全部退款利润 （一定是负数）
        BigDecimal platformProfitAllRefundFee = BigDecimal.ZERO; // 全部退款费用  （一定是负数）

        // 代理商的快照
        Map<String, OrderProfitSettRecord> agentRecordMap = new HashMap<>();
        Map<String, BigDecimal> agentAllRefundProfitMap = new HashMap<>();
        Map<String, BigDecimal> agentAllRefundFeeMap = new HashMap<>();

        // 查询全部的订单分润记录
        List<OrderProfitSettRecord> allList = orderProfitSettRecordService.list(OrderProfitSettRecord.gw()
                .eq(OrderProfitSettRecord::getPayOrderId, payOrderDivisionRefundRecord.getDivisionRecordId())
                .in(OrderProfitSettRecord::getCalType, Arrays.asList(OrderProfitSettRecord.CAL_TYPE_DIV_DIVISION, OrderProfitSettRecord.CAL_TYPE_DIV_DIVISION_REFUND
                        , OrderProfitSettRecord.CAL_TYPE_DIV_ORDER_DIVISION, OrderProfitSettRecord.CAL_TYPE_DIV_BALANCE_DIVISION_REFUND))
        );

        // 说明订单不存在 扣费
        if(allList.isEmpty()){
            return null;
        }

        for (OrderProfitSettRecord r : allList) {
            // 支付订单计算佣金的记录
            if(r.getCalType() == OrderProfitSettRecord.CAL_TYPE_DIV_DIVISION || r.getCalType() == OrderProfitSettRecord.CAL_TYPE_DIV_ORDER_DIVISION){

                if(CS.SYS_ROLE_TYPE.MCH.equals(r.getInfoType())){

                    mchRecord = r;

                }else if(CS.INFO_ID_ENUM.PLATFORM_PROFIT.equals(r.getInfoId()) && CS.SYS_ROLE_TYPE.PLATFORM.equals(r.getInfoType()) ){

                    platformProfitRecord = r;

                }else if(CS.SYS_ROLE_TYPE.AGENT.equals(r.getInfoType())){

                    agentRecordMap.put(r.getInfoId(), r);
                }

            }else{ // 退款退佣

                if(CS.SYS_ROLE_TYPE.MCH.equals(r.getInfoType())){

                    mchAllRefundProfit = AmountUtil.bigAdd(mchAllRefundProfit , r.getCalProfitAmount()) ;
                    mchAllRefundFee = AmountUtil.bigAdd(mchAllRefundFee , r.getCalFeeAmount());

                }else if(CS.INFO_ID_ENUM.PLATFORM_PROFIT.equals(r.getInfoId()) && CS.SYS_ROLE_TYPE.PLATFORM.equals(r.getInfoType()) ){

                    platformProfitAllRefundProfit = AmountUtil.bigAdd(platformProfitAllRefundProfit, r.getCalProfitAmount());
                    platformProfitAllRefundFee = AmountUtil.bigAdd(platformProfitAllRefundFee , r.getCalFeeAmount());

                }else if(CS.SYS_ROLE_TYPE.AGENT.equals(r.getInfoType())){

                    if(agentAllRefundProfitMap.get(r.getInfoId()) == null){
                        agentAllRefundProfitMap.put(r.getInfoId(), BigDecimal.ZERO);
                    }
                    if(agentAllRefundFeeMap.get(r.getInfoId()) == null){
                        agentAllRefundFeeMap.put(r.getInfoId(), BigDecimal.ZERO);
                    }

                    agentAllRefundProfitMap.put(r.getInfoId(), AmountUtil.bigAdd(agentAllRefundProfitMap.get(r.getInfoId()) , r.getCalProfitAmount()));
                    agentAllRefundFeeMap.put(r.getInfoId(), AmountUtil.bigAdd(agentAllRefundFeeMap.get(r.getInfoId()) , r.getCalFeeAmount()));

                }
            }
        }

        // 以下为 ：  --   重新计算订单分润   --

        // 代理商的底价
        List<MutablePair<String, PaywayFee>> paywayFeeByAgentList = new ArrayList<>();

        // 特约商户 && 商户的所属代理商
        if(CS.MCH_TYPE_ISVSUB == payOrderDivisionRecord.getMchType() && StringUtils.isNotEmpty(payOrderDivisionRecord.getAgentNo())) {
            // 全部的代理商号  三级 --》 二级 --》 顶级
            List<String> allAgentNo = agentInfoService.queryAllParentAgentNo(payOrderDivisionRecord.getAgentNo());
            Collections.reverse(allAgentNo);
            for (String agentNo : allAgentNo) {
                if(agentRecordMap.get(agentNo) != null){ // 20231031修改后： 可能存在空的情况： 因为代理商扣费的情况下： 记录不存在当前代理商的利润记录。
                    paywayFeeByAgentList.add(MutablePair.of(agentNo, agentRecordMap.get(agentNo).getInfoPaywayFeeDetail().toJavaObject(PaywayFee.class)));
                }
            }
        }

        if(mchRecord == null || platformProfitRecord == null){ // 业务验证， 解决 fortify检测问题
            log.error("mchRecord = {}, platformProfitRecord = {}", mchRecord, platformProfitRecord);
            throw new BizException("数据异常");
        }

        //  商户实际费用(F) = 首次订单费用(A) - （本次之前的全部退还的费用[正数]）(B) - 当次计算退还费用(X)
        //  那么可得：  当次计算退还费用(X)   = 首次订单费用(A) - （本次之前的全部退还的费用[正数]）(B)  - 商户实际费用(F)
        //  X = A - B -F
        // 注意 【当次计算退还费用X】 是一个正数， 保存到DB需要取负数
        List<OrderProfitSettRecord> resultByOrigin = orderProfitSettRecordService.calAllRoleProfit(payOrderDivisionRecord.getMchNo(), calBaseAmount, mchRecord.getInfoPaywayFeeDetail().toJavaObject(PaywayFee.class),
                platformProfitRecord.getInfoPaywayFeeDetail().toJavaObject(PaywayFee.class), paywayFeeByAgentList, false );

        // 需要排除掉： 三方入账的账户
        List<OrderProfitSettRecord> result = new ArrayList<>();
        for (OrderProfitSettRecord item : resultByOrigin) {

            if(CS.INFO_ID_ENUM.PLATFORM_INACCOUNT.equals(item.getInfoId()) && CS.SYS_ROLE_TYPE.PLATFORM.equals(item.getInfoType())){
                continue;
            }

            result.add(item);
        }


        for (OrderProfitSettRecord record : result) {

            record.setRid(null);
            record.setCreatedAt(null);
            record.setUpdatedAt(null);

            record.setPayOrderId(payOrderDivisionRecord.getRecordId().toString()); // 分账批次号
            record.setRefundOrderId(divisionRefundId); // 退款订单号
            record.setCalType(OrderProfitSettRecord.CAL_TYPE_DIV_DIVISION_REFUND); // 7-分账佣金手续费退费
            record.setCalBaseAmount(calBaseAmount); // 计算基数金额
            record.setEntryState(CS.YES); // 支付费率费用： 全部是入账状态

            // 已入账， 那么需要记录当前日期， 并且直接扣减钱包余额
            record.setEntryTime(new Date());
            record.setTaskTime(record.getEntryTime());

            if(CS.SYS_ROLE_TYPE.MCH.equals(record.getInfoType())){ // 商户的

                record.setCalProfitAmount( AmountUtil.bigAddAfterSub( mchRecord.getCalProfitAmount() , mchAllRefundProfit , record.getCalProfitAmount())); // 结果一定是 0
                record.setCalFeeAmount(AmountUtil.bigAddAfterSub(mchRecord.getCalFeeAmount() , mchAllRefundFee , record.getCalFeeAmount())); // 费率费用的本次退还费用： 结果是正数。

            }else if(CS.INFO_ID_ENUM.PLATFORM_PROFIT.equals(record.getInfoId()) && CS.SYS_ROLE_TYPE.PLATFORM.equals(record.getInfoType()) ){

                record.setCalProfitAmount(AmountUtil.bigAddAfterSub(platformProfitRecord.getCalProfitAmount() , platformProfitAllRefundProfit , record.getCalProfitAmount()));
                record.setCalFeeAmount(AmountUtil.bigAddAfterSub(platformProfitRecord.getCalFeeAmount() , platformProfitAllRefundFee , record.getCalFeeAmount()));

            } else if(CS.SYS_ROLE_TYPE.AGENT.equals(record.getInfoType())){

                // 避免为null
                BigDecimal agentAllRefundProfit = agentAllRefundProfitMap.get(record.getInfoId()) == null ? BigDecimal.ZERO : agentAllRefundProfitMap.get(record.getInfoId()) ;
                BigDecimal agentAllRefundFee = agentAllRefundFeeMap.get(record.getInfoId()) == null ?  BigDecimal.ZERO : agentAllRefundFeeMap.get(record.getInfoId()) ;

                record.setCalProfitAmount(AmountUtil.bigAddAfterSub(agentRecordMap.get(record.getInfoId()).getCalProfitAmount() , agentAllRefundProfit , record.getCalProfitAmount()));
                record.setCalFeeAmount(AmountUtil.bigAddAfterSub(agentRecordMap.get(record.getInfoId()).getCalFeeAmount() , agentAllRefundFee , record.getCalFeeAmount()));
            }


            // 结果一定是负数值
            record.setCalProfitAmount( AmountUtil.bigSubtract( BigDecimal.ZERO , record.getCalProfitAmount())) ;
            record.setCalFeeAmount(AmountUtil.bigSubtract(  BigDecimal.ZERO , record.getCalFeeAmount()));

            if(record.getCalProfitAmount().compareTo(BigDecimal.ZERO) > 0 ){
                record.setCalProfitAmount(BigDecimal.ZERO);
            }
            if(record.getCalFeeAmount().compareTo(BigDecimal.ZERO) > 0 ){
                record.setCalFeeAmount(BigDecimal.ZERO);
            }

        }

        // 入库
        orderProfitSettRecordService.saveBatch(result);

        // 排序
        orderProfitSettRecordService.recordListOrderByInfo(result);

        // 动账 ( 在途余额 or  钱包 )
        for (OrderProfitSettRecord orderProfitSettRecord : result) {

            // 商户的也在list中， 但是 profit为 0 不会在商户侧动账。
            infoAccountService.changeAmountBySettProfit(orderProfitSettRecord, InfoAccountHistory.OP_ACCOUNT_TYPE_BALANCE);

        }

        // 返回当前最新费率计算公式， 需要更新到订单上
        MutablePair<String, BigDecimal> feeAndSnapshot = mchRecord.getInfoPaywayFeeDetail().toJavaObject(PaywayFee.class).calFeeAndSnapshot(calBaseAmount);
        feeAndSnapshot.right = mchRecord.getInfoPaywayFeeDetail().toJavaObject(PaywayFee.class).calFeeByScale2(calBaseAmount);

        return PaywayFee.convert2MutableTriple(feeAndSnapshot, payOrderDivisionRecord.getMchDivisionFeeAmount());

    }


    /**
     * 计算分润， 此处专门计算： 分账手续费。
     * 注意： 此处需要使用独立事务， 不可影响主service业务， 否则可能导致死锁发生。
     * payOrderDivisionRecord ： 需要程序传递， 因为是独立事务， 很有可能查询不到。
     * **/
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void insertProfitByDivision(PayOrderDivisionRecord payOrderDivisionRecord){

        Byte orderInfoMchType = null;
        String orderInfoWayCode = null;  // 支付方式：  可能是APICOST_PAY 或者 是 APICOST_TRS
        String orderInfoIsvNo = null;
        String orderInfoIfCode = null;
        String orderInfoOrderAgentNo = null;
        String orderInfoMchAppId = null;
        String orderInfoMchNo = null;
        Long orderInfoAmount = null;
        Byte calType =  null;

        // 无商户分账手续费， 无需计算
        if(payOrderDivisionRecord == null || payOrderDivisionRecord.getMchDivisionFeeAmount() == null || payOrderDivisionRecord.getMchDivisionFeeAmount().compareTo(BigDecimal.ZERO) <= 0){
            return;
        }

        orderInfoMchType = payOrderDivisionRecord.getMchType();
        orderInfoWayCode = CS.PAY_WAY_CODE.ORDER_DIVISION;  // 默认订单分账类型
        calType = OrderProfitSettRecord.CAL_TYPE_DIV_DIVISION;  // 默认订单分账类型
        if(PayOrderDivisionRecord.WAY_BALANCE.equals(payOrderDivisionRecord.getDivisionWay())){ // 余额分账类型
            orderInfoWayCode = CS.PAY_WAY_CODE.BALANCE_DIVISION;
            calType = OrderProfitSettRecord.CAL_TYPE_DIV_ORDER_DIVISION;
        }

        orderInfoIsvNo = payOrderDivisionRecord.getIsvNo();
        orderInfoIfCode = payOrderDivisionRecord.getIfCode();
        orderInfoOrderAgentNo = payOrderDivisionRecord.getAgentNo();
        orderInfoMchAppId = payOrderDivisionRecord.getAppId();
        orderInfoMchNo = payOrderDivisionRecord.getMchNo();
        orderInfoAmount = payOrderDivisionRecord.getCalDivisionAmount();

        // 商户配置费率
        PaywayFee paywayFeeByMch = rateConfigService.getPaywayFeeByMch(orderInfoIfCode, orderInfoWayCode, orderInfoMchAppId);

        // 平台底价
        PaywayFee paywayFeeByIsv = null;

        // 普通商户 : 平台底价为 0
        if(CS.MCH_TYPE_NORMAL == orderInfoMchType){
            paywayFeeByIsv = new PaywayFee();
            paywayFeeByIsv.setFeeType(PaywayFee.FEE_TYPE_SINGLE); paywayFeeByIsv.setFeeRate(BigDecimal.ZERO);
            paywayFeeByIsv.setState(CS.YES); paywayFeeByIsv.setWayCode(orderInfoWayCode);

        }else{ // 特约商户： 查询服务商
            paywayFeeByIsv = rateConfigService.getPaywayFeeByIsvCost(orderInfoIfCode, orderInfoWayCode, orderInfoIsvNo);
        }

        // 代理商的底价
        List<MutablePair<String, PaywayFee>> paywayFeeByAgentList = new ArrayList<>();

        // 特约商户 && 商户的所属代理商
        if(CS.MCH_TYPE_ISVSUB == orderInfoMchType && StringUtils.isNotEmpty(orderInfoOrderAgentNo)) {
            // 全部的代理商号  三级 --》 二级 --》 顶级
            List<String> allAgentNo = agentInfoService.queryAllParentAgentNo(orderInfoOrderAgentNo);
            Collections.reverse(allAgentNo);

            for (String agentNo : allAgentNo) {
                PaywayFee paywayFeeByAgent = rateConfigService.getPaywayFeeByAgent(orderInfoIfCode, orderInfoWayCode, agentNo);
                paywayFeeByAgentList.add(MutablePair.of(agentNo, paywayFeeByAgent));
            }

        }

        // 计算佣金
        List<OrderProfitSettRecord> resultByOrigin = orderProfitSettRecordService.calAllRoleProfit(orderInfoMchNo, orderInfoAmount,
                paywayFeeByMch, paywayFeeByIsv, paywayFeeByAgentList, false);

        orderProfitSettRecordService.recordListOrderByInfo(resultByOrigin); // 排序

        // 需要排除掉： 三方入账的账户
        List<OrderProfitSettRecord> result = new ArrayList<>();
        for (OrderProfitSettRecord item : resultByOrigin) {

            if(CS.INFO_ID_ENUM.PLATFORM_INACCOUNT.equals(item.getInfoId()) && CS.SYS_ROLE_TYPE.PLATFORM.equals(item.getInfoType())){
                continue;
            }

            result.add(item);
        }

        for (OrderProfitSettRecord orderProfitSettRecord : result) {

            orderProfitSettRecord.setPayOrderId(payOrderDivisionRecord.getRecordId().toString());
            orderProfitSettRecord.setCalType(calType);
            orderProfitSettRecord.setCalBaseAmount(orderInfoAmount);
            orderProfitSettRecord.setEntryState(CS.YES); //已入账
            orderProfitSettRecord.setEntryTime(new Date()); // 字段非空， 保存当前时间。
        }

        // 入库
        orderProfitSettRecordService.saveBatch(result);

        // 动账 ( 钱包余额 )
        for (OrderProfitSettRecord orderProfitSettRecord : result) {
            // 商户的也在list中， 但是 profit为 0 （ 函数内会更改为费用字段  ）。
            infoAccountService.changeAmountBySettProfit(orderProfitSettRecord, InfoAccountHistory.OP_ACCOUNT_TYPE_BALANCE);
        }

    }



}
