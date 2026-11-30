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
package com.jeequan.jeepay.pay.service;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.components.mq.model.PayOrderDivisionMQ;
import com.jeequan.jeepay.components.mq.vender.IMQSender;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.paychannel.IDivisionService;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.division.CustomerDivisionReceiver;
import com.jeequan.jeepay.core.model.division.DivisionAccountBalanceQueryRes;
import com.jeequan.jeepay.core.model.division.DivisionParams;
import com.jeequan.jeepay.core.model.mchconfig.MchDivisionConfig;
import com.jeequan.jeepay.core.model.rqrs.division.BalanceDivisionExecRQ;
import com.jeequan.jeepay.core.model.rqrs.division.PayOrderDivisionFinishRS;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SeqKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.impl.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.*;

/**
 * 业务： 支付订单分账处理逻辑
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2021/8/27 9:43
 *
 *
 *   订单支付成功后（自动分账）
 *   mqSender.send(PayOrderDivisionMQ.build(payOrder.getPayOrderId(), CS.YES,null), 80); //80s 后执行
 *      PayOrderDivisionMQReceiver.receive (MQ接收消息)
 *          payOrderDivisionProcessService.processPayOrderDivision()
 *   //:  插入分账用户表、 调起接口、 更新状态。
 *
 *
 *
 *   重试接口
 *   mqSender.send(PayOrderDivisionMQ.build(record.getPayOrderId(), null, null, true));
 *      PayOrderDivisionMQReceiver.receive (MQ接收消息)
 *          payOrderDivisionProcessService.processPayOrderDivision()
 *   // 查询分账用户表、 调起接口、 更新状态。
 *
 *
 *   商户API接口：
 *   PayOrderDivisionExecController.exec()
 *      payOrderDivisionProcessService.processPayOrderDivision()
 *   // 插入分账、 调起接口， 更新状态。
 *
 *
 */
@Slf4j
@Component
public class PayOrderDivisionProcessService {

    @Autowired private PayOrderService payOrderService;
    @Autowired private DivisionReceiverService divisionReceiverService;
    @Autowired private PayOrderDivisionRecordService payOrderDivisionRecordService;
    @Autowired private IConfigContextQueryService configContextQueryService;
    @Autowired private MchConfigService mchConfigService;
    @Autowired private PayInterfaceDefineService payInterfaceDefineService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private IMQSender mqSender;
    @Autowired private DivisionOrderFeeService divisionOrderFeeService;

    /***
     * 处理订单分账，
     * 1. 向外抛异常： 系统检查没有通过 / 系统级别异常
     * 2 若正常调起接口将返回渠道侧响应结果
     *
     * @author terrfly
     * @site https://www.jeequan.com
     * @date 2021/8/27 9:44
     */
    public ChannelRetMsg processPayOrderDivision(String payOrderId, List<CustomerDivisionReceiver> receiverList, Byte autoFinish, Long resendRecordId, Boolean isResendAll) {
        String logPrefix = "订单["+payOrderId+"]执行分账";

        // 查询订单信息
        PayOrder payOrder = payOrderService.getById(payOrderId);
        if(payOrder == null){
            log.error("{}，订单不存在", logPrefix);
            throw new BizException("订单不存在");
        }
        // 订单全额退款，待分账的记录，直接更新为失败
        if (payOrder.getState() == PayOrder.STATE_REFUND) {
            log.info("{}，订单已全额退款", logPrefix);
            payOrderDivisionRecordService.updateRecords2Fail(payOrderId, "订单已全额退款");
            return null;
        }

        PayInterfaceDefine payInterfaceDefine = payInterfaceDefineService.getById(payOrder.getIfCode());
        if (payInterfaceDefine == null || payInterfaceDefine.getState() != CS.YES) {
            throw new BizException("支付接口不存在或状态不正确");
        }
        if (payInterfaceDefine.getIsSupportDivision() != CS.YES || payInterfaceDefine.getIsOpenDivision() != CS.YES) {
            throw new BizException("支付接口不支持分账");
        }
        // 支付订单状态不正确
        if(payOrder.getState() != PayOrder.STATE_SUCCESS){
            log.error("{}, 支付订单状态不正确, payOrderId={}, orderState={}", logPrefix, payOrder.getPayOrderId(), payOrder.getState());
            throw new BizException("当前支付订单状态不支持分账");
        }
        // 分账状态不正确
        if (payOrder.getDivisionState() != PayOrder.DIVISION_UNHAPPEN && payOrder.getDivisionState() != PayOrder.DIVISION_WAIT &&
                payOrder.getDivisionState() != PayOrder.DIVISION_HAPPENED && payOrder.getDivisionState() != PayOrder.DIVISION_FINISH_FAIL) {
            log.error("{}, 分账状态不正确, payOrderId={}, orderState={}, divisionState={}", logPrefix, payOrder.getPayOrderId(), payOrder.getState(), payOrder.getDivisionState());
            throw new BizException("当前支付订单的分账状态不支持分账");
        }
        // 存在分账中的记录
        if (payOrderDivisionRecordService.count(PayOrderDivisionRecord.gw()
                .eq(PayOrderDivisionRecord::getPayOrderId, payOrderId)
                .eq(PayOrderDivisionRecord::getState, PayOrderDivisionRecord.STATE_ING)
        ) > 0) {
            log.error("{}, 当前订单存在分账处理中的记录, payOrderId={}", logPrefix, payOrder.getPayOrderId());
            throw new BizException("当前订单存在分账处理中的记录，请稍后尝试");
        }


        // 所有的分账列表
        List<PayOrderDivisionRecord> recordList = new ArrayList<>();
        // 查询当前订单的盛付通待分账记录，存在分账记录则仅入库，不调用渠道侧
        long shengpayWaitCount = 0;


        // 是否重新计算分账金额，比如盛付通第二天再发起分账并且产出了退款的情况
        if (isResendAll != null && isResendAll) {
            recordList = payOrderDivisionRecordService.list(PayOrderDivisionRecord.gw()
                    .eq(PayOrderDivisionRecord::getPayOrderId, payOrderId)
                    .eq(PayOrderDivisionRecord::getState, PayOrderDivisionRecord.STATE_WAIT)
            );
            if(recordList.isEmpty()){
                log.info(logPrefix + "分账记录分账金额重新计算时，未查询到分账记录");
                return null;
            }
            resendAndRecalAmount(payOrder, recordList);

            // 批次号去重
            Set<String> batchOrderIdSet = new HashSet<>();
            for (PayOrderDivisionRecord payOrderDivisionRecord : recordList) {
                batchOrderIdSet.add(payOrderDivisionRecord.getBatchOrderId());
            }

            // 按分账批次重新分账
            for (String batchOrderId : batchOrderIdSet) {
                // 通过 batchId 查询出列表
                List<PayOrderDivisionRecord> recordList4Batch = payOrderDivisionRecordService.list(PayOrderDivisionRecord.gw()
                        .eq(PayOrderDivisionRecord::getState, PayOrderDivisionRecord.STATE_WAIT)
                        .eq(PayOrderDivisionRecord::getBatchOrderId, batchOrderId)
                );

                ChannelRetMsg channelRetMsg = callChannelDivision(logPrefix, payOrder, recordList4Batch, shengpayWaitCount);
                log.info(logPrefix + "【分账批次：{}，分账结果：{}】", batchOrderId, channelRetMsg);
            }

            return null;
        }
        // 分账记录失败重试：更新分账订单状态为：待分账，重新设置批次号、重新计算分账金额、修改不自动完结
        else if(resendRecordId != null){
            PayOrderDivisionRecord resendRecord = payOrderDivisionRecordService.updateResendState(resendRecordId, payOrder);
            recordList.add(resendRecord);

        }else{
            // 查询&过滤 所有的分账接收对象
            List<DivisionReceiver> allReceiver = divisionReceiverService.buildDivisionReceivers(payOrder, receiverList);
            // 全部可用的接收方 与 用户传入的接收方 数量不一致
            // 2025-07-09 自动分账报错，下方判断空指针，临时把报错去掉： || allReceiver.size() != receiverList.size()
            if (CollUtil.isEmpty(allReceiver)) {
                throw new BizException("receivers包含不可用的接收方账号");
            }

            // 生成分账记录
            recordList = payOrderDivisionRecordService.genDivisionRecords(payOrder, allReceiver, autoFinish);

            Long totalDivisionAmount = 0L;
            for (PayOrderDivisionRecord record : recordList) {
                totalDivisionAmount += record.getCalDivisionAmount();
            }

            // 分账基数
            Long payOrderDivisionAmount = recordList.get(0).getPayOrderDivisionAmount();

            // 已分账金额
            Long divisionAmount = payOrderDivisionRecordService.sumSuccessDivisionAmount(payOrder.getPayOrderId());
            if (totalDivisionAmount > payOrderDivisionAmount - divisionAmount) {
                throw new BizException("订单剩余金额不足");
            }

            // 查询当前订单的盛付通待分账记录，存在分账记录则仅入库，不调用渠道侧
            if (payOrder.getIfCode().equals(CS.IF_CODE.SHENGPAY)) {
                shengpayWaitCount = payOrderDivisionRecordService.count(PayOrderDivisionRecord.gw()
                        .eq(com.jeequan.jeepay.core.entity.PayOrderDivisionRecord::getPayOrderId, payOrderId)
                        .eq(com.jeequan.jeepay.core.entity.PayOrderDivisionRecord::getState, PayOrderDivisionRecord.STATE_WAIT)
                );
            }

            // 入库保存 && 更新订单分账状态：未分账 ==》 待分账
            payOrderDivisionRecordService.saveRecords(payOrder, recordList);
        }

        ChannelRetMsg channelRetMsg = callChannelDivision(logPrefix, payOrder, recordList, shengpayWaitCount);


        // channeluserId  放置：  batchOrderId
        if(recordList.size() > 0 ){
            channelRetMsg.setChannelUserId(recordList.get(0).getBatchOrderId());
        }

        return channelRetMsg;
    }

    /***
     * 处理余额分账  失败重试
     */
    public ChannelRetMsg processBalanceDivision(PayOrderDivisionRecord resendRecord) {

        BalanceDivisionExecRQ bizRQ = new BalanceDivisionExecRQ();
        bizRQ.setIfCode(resendRecord.getIfCode());
        bizRQ.setTotalAmount(resendRecord.getPayOrderAmount());
        bizRQ.setMchNo(resendRecord.getMchNo());
        bizRQ.setAppId(resendRecord.getAppId());

        CustomerDivisionReceiver divisionReceiver = new CustomerDivisionReceiver();
        divisionReceiver.setReceiverId(resendRecord.getReceiverId());
        divisionReceiver.setDivisionAmount(resendRecord.getCalDivisionAmount());

        return processBalanceDivision(bizRQ, Collections.singletonList(divisionReceiver), resendRecord.getRecordId());
    }

    /***
     * 处理余额分账
     * 1. 向外抛异常： 系统检查没有通过 / 系统级别异常
     * 2 若正常调起接口将返回渠道侧响应结果
     *
     * @author terrfly
     * @site https://www.jeequan.com
     * @date 2021/8/27 9:44
     */
    public ChannelRetMsg processBalanceDivision(BalanceDivisionExecRQ bizRQ, List<CustomerDivisionReceiver> receiverList, Long resendRecordId) {
        String logPrefix = "执行余额分账";

        // 商户配置信息
        MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(bizRQ.getMchNo(), bizRQ.getAppId());

        Long totalDivisionAmount = 0L;
        for (CustomerDivisionReceiver customerDivisionReceiver : receiverList) {
            totalDivisionAmount += customerDivisionReceiver.getDivisionAmount();
        }
        if (!totalDivisionAmount.equals(bizRQ.getTotalAmount())) {
            throw new BizException("分账接收方列表累计金额应等于分账总金额");
        }

        PayInterfaceDefine payInterfaceDefine = payInterfaceDefineService.getById(bizRQ.getIfCode());
        if (payInterfaceDefine == null || payInterfaceDefine.getState() != CS.YES) {
            throw new BizException("支付接口不存在或状态不正确");
        }
        if (payInterfaceDefine.getIsSupportBalanceDivision() != CS.YES || payInterfaceDefine.getIsOpenBalanceDivision() != CS.YES) {
            throw new BizException("支付接口不支持余额分账");
        }

        // 服务商开启余额分账
        if (mchAppConfigContext.isIsvsubMch()) {
            PayInterfaceConfig isvPayInterfaceConfig = payInterfaceConfigService.getOne(PayInterfaceConfig.gw()
                    .select(PayInterfaceConfig::getId, PayInterfaceConfig::getIfCode, PayInterfaceConfig::getInfoId, PayInterfaceConfig::getDivisionParams)
                    .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
                    .eq(PayInterfaceConfig::getInfoId, mchAppConfigContext.getMchInfo().getIsvNo())
                    .eq(PayInterfaceConfig::getState, CS.YES)
                    .eq(PayInterfaceConfig::getIfCode, bizRQ.getIfCode())
            );
            if (isvPayInterfaceConfig == null || StringUtils.isBlank(isvPayInterfaceConfig.getDivisionParams())) {
                throw new BizException("服务商未开启余额分账功能");
            }
            DivisionParams divisionParams = JSONObject.parseObject(isvPayInterfaceConfig.getDivisionParams(), DivisionParams.class);
            if (divisionParams == null || divisionParams.getIsOpenIsvBalanceDivision() == null || divisionParams.getIsOpenIsvBalanceDivision() != CS.YES) {
                throw new BizException("服务商未开启余额分账功能");
            }
        }

        // 商户开通余额分账
        MchConfig mchConfig = mchConfigService.getOne(MchConfig.gw()
                        .eq(MchConfig::getConfigKey, "divisionConfig")
                        .eq(MchConfig::getMchNo, mchAppConfigContext.getMchNo())
                , false);
        if(mchConfig == null || StringUtils.isBlank(mchConfig.getConfigVal())){
            throw new BizException("商户未开启余额分账功能");
        }
        MchDivisionConfig mchDivisionConfig = JSON.parseObject(mchConfig.getConfigVal(), MchDivisionConfig.class);
        if (mchDivisionConfig == null || mchDivisionConfig.getMchDivisionEntFlag() == null || mchDivisionConfig.getMchDivisionEntFlag() != CS.YES
                || mchDivisionConfig.getMchBalanceDivisionEntFlag() == null || mchDivisionConfig.getMchBalanceDivisionEntFlag() != CS.YES) {
            throw new BizException("商户未开启余额分账功能");
        }

        //调用渠道侧分账接口
        IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(bizRQ.getIfCode()) + "DivisionService", IDivisionService.class);
        if(divisionService == null){
            throw new BizException("通道无此分账接口");
        }

        try {
            // 查询分账发起商户  上游分账余额
            com.jeequan.jeepay.core.entity.MchDivisionReceiver mchDivisionReceiver = new com.jeequan.jeepay.core.entity.MchDivisionReceiver();
            mchDivisionReceiver.setIfCode(bizRQ.getIfCode());
            DivisionAccountBalanceQueryRes queryRes = divisionService.queryBalanceAmount(mchDivisionReceiver, mchAppConfigContext);
            if (queryRes != null && queryRes.getBalanceAmount() != null && queryRes.getBalanceAmount() < totalDivisionAmount) {
                return ChannelRetMsg.confirmFail("9999", "可分账余额不足");
            }
        }catch (Exception e){
            log.error("查询分账余额失败，不校验分账金额，bizRQ={}", JSON.toJSONString(bizRQ), e);
        }


        // 所有的分账列表
        List<PayOrderDivisionRecord> recordList = new ArrayList<>();

        // 分账记录失败重试：更新分账订单状态为：待分账，重新设置批次号、重新计算分账金额
        if(resendRecordId != null){
            PayOrderDivisionRecord resendRecord = payOrderDivisionRecordService.updateResendState(resendRecordId, null);
            recordList.add(resendRecord);

        }else{
            // 查询&过滤 所有的分账接收对象
            List<DivisionReceiver> allReceiver = divisionReceiverService.buildBalanceDivisionReceivers(receiverList, bizRQ.getIfCode(), mchAppConfigContext.getMchNo());
            // 全部可用的接收方 与 用户传入的接收方 数量不一致
            if (CollUtil.isEmpty(allReceiver) || allReceiver.size() != receiverList.size()) {
                throw new BizException("receivers包含不可用的接收方账号");
            }

            // 生成分账记录
            String batchOrderId = SeqKit.genDivisionBatchId();
            for (DivisionReceiver receiver : allReceiver) {
                PayOrderDivisionRecord record = payOrderDivisionRecordService.genRecord4BalanceDivision(batchOrderId, mchAppConfigContext, receiver,
                        bizRQ.getIfCode(), bizRQ.getTotalAmount(), bizRQ.getMchDivisionNo());
                recordList.add(record);
            }

            // 入库保存 && 更新订单分账状态：未分账 ==》 待分账
            payOrderDivisionRecordService.saveBatch(recordList);
        }

        ChannelRetMsg channelRetMsg;

        try{
            // 注意: 不可放置到分账接口的前置校验，因为： 如果前置的话没有插入分账订单导致订单一直处于待分账状态， 若自动分账的话无法再次处理了。
            // 调用三方
            List<com.jeequan.jeepay.core.entity.PayOrderDivisionRecord> recordList2 = new ArrayList<>();
            recordList2.addAll(recordList);
            channelRetMsg = divisionService.balanceDivision(recordList2, mchAppConfigContext);

            // 确认分账成功
            if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS) {

                payOrderDivisionRecordService.updateRecordSuccessOrFail(recordList, PayOrderDivisionRecord.STATE_SUCCESS,
                        channelRetMsg.getChannelOrderId(), channelRetMsg.getChannelOriginResponse(), null);

                // 分账成功计算分账手续费
                try {
                    for (PayOrderDivisionRecord item : recordList) {
                        divisionOrderFeeService.insertProfitByDivision(item);
                    }
                }catch (Exception e){
                    log.error("计算分账成功手续费异常", e);
                }

            }else if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_FAIL){ // 分账失败（明确失败）

                payOrderDivisionRecordService.updateRecordSuccessOrFail(recordList, PayOrderDivisionRecord.STATE_FAIL,
                        channelRetMsg.getChannelOrderId(), channelRetMsg.getChannelOriginResponse(), channelRetMsg.getChannelErrMsg());

            }else if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.WAITING){ // 分账中

                payOrderDivisionRecordService.updateRecordSuccessOrFail(recordList, PayOrderDivisionRecord.STATE_ING,
                        channelRetMsg.getChannelOrderId(), channelRetMsg.getChannelOriginResponse(), channelRetMsg.getChannelErrMsg());

            }

        } catch (Exception e) {
            log.error("{}, 调用分账接口异常", logPrefix, e);
            payOrderDivisionRecordService.updateRecordSuccessOrFail(recordList, PayOrderDivisionRecord.STATE_FAIL,
                    null, null, "系统异常：" + e.getMessage());

            channelRetMsg = ChannelRetMsg.confirmFail(null, null, e.getMessage());
        }

        // channeluserId  放置：  batchOrderId
        if(recordList.size() > 0 ){
            channelRetMsg.setChannelUserId(recordList.get(0).getBatchOrderId());
        }

        return channelRetMsg;
    }


    /** 调用渠道侧分账  **/
    private ChannelRetMsg callChannelDivision(String logPrefix, PayOrder payOrder, List<PayOrderDivisionRecord> recordList, long shengpayWaitCount){
        ChannelRetMsg channelRetMsg = new ChannelRetMsg();

        try{
            //调用渠道侧分账接口
            IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(payOrder.getIfCode()) + "DivisionService", IDivisionService.class);
            if(divisionService == null){
                throw new BizException("通道无此分账接口");
            }

            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(payOrder.getMchNo(), payOrder.getAppId());

            // 当前订单的盛付通待分账记录，存在分账记录则仅入库，不调用渠道侧
            if (shengpayWaitCount > 0) {
                channelRetMsg.setChannelState(ChannelRetMsg.ChannelState.UNKNOWN);
                return channelRetMsg;
            }

            // 调用三方
            List<com.jeequan.jeepay.core.entity.PayOrderDivisionRecord> recordList2 = new ArrayList<>();
            recordList2.addAll(recordList);
            channelRetMsg = divisionService.singleDivision(payOrder, recordList2, mchAppConfigContext);

            // 确认分账成功
            if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS) {

                payOrderDivisionRecordService.updateRecordSuccessOrFail(recordList, PayOrderDivisionRecord.STATE_SUCCESS,
                        channelRetMsg.getChannelOrderId(), channelRetMsg.getChannelOriginResponse(), null);
                // 分账成功计算分账手续费
                try {
                    for (PayOrderDivisionRecord item : recordList) {
                        divisionOrderFeeService.insertProfitByDivision(item);
                    }
                }catch (Exception e){
                    log.error("计算分账成功手续费异常", e);
                }

                // 自动分账完结
                if (recordList.get(0).getAutoFinish() != null && recordList.get(0).getAutoFinish() == CS.YES) {
                    divisionFinish(payOrder.getPayOrderId(), mchAppConfigContext);
                }

            }else if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_FAIL){ // 分账失败（明确失败）

                payOrderDivisionRecordService.updateRecordSuccessOrFail(recordList, PayOrderDivisionRecord.STATE_FAIL,
                        channelRetMsg.getChannelOrderId(), channelRetMsg.getChannelOriginResponse(), channelRetMsg.getChannelErrMsg());

            }else if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.WAITING){ // 分账中

                payOrderDivisionRecordService.updateRecordSuccessOrFail(recordList, PayOrderDivisionRecord.STATE_ING,
                        channelRetMsg.getChannelOrderId(), channelRetMsg.getChannelOriginResponse(), channelRetMsg.getChannelErrMsg());

            }else if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.UNKNOWN){ // 待分账（一般为渠道侧或定时任务）

                /*payOrderDivisionRecordService.updateRecordSuccessOrFail(recordList, PayOrderDivisionRecord.STATE_WAIT,
                        channelRetMsg.getChannelOrderId(), channelRetMsg.getChannelErrMsg());*/

                // 等待MQ的下一次触发
                if(StringUtils.isNotBlank(channelRetMsg.getChannelAttach())){
                    JSONObject jsonObject = JSON.parseObject(channelRetMsg.getChannelAttach());
                    if(jsonObject.getInteger("mqDelayTime") != null){
                        mqSender.send(PayOrderDivisionMQ.build(payOrder.getPayOrderId(), null, null, null, true),
                                jsonObject.getInteger("mqDelayTime"));
                    }
                }
            }

        } catch (Exception e) {
            log.error("{}, 调用分账接口异常", logPrefix, e);
            payOrderDivisionRecordService.updateRecordSuccessOrFail(recordList, PayOrderDivisionRecord.STATE_FAIL,
                    null, null, "系统异常：" + e.getMessage());

            channelRetMsg = ChannelRetMsg.confirmFail(null, null, e.getMessage());
        }

        return channelRetMsg;
    }


    /** 重新计算分账金额  && 更新  **/
    private void resendAndRecalAmount(PayOrder dbPayOrder, List<PayOrderDivisionRecord> recordList){
        //重新获取： 计算分账金额 = 商家实际入账金额
        Long payOrderDivisionAmount = payOrderService.calMchIncomeAmount(dbPayOrder, recordList.get(0).getCalBaseAmountType());

        // 金额相同， 无需重新计算
        if(recordList.get(0).getPayOrderDivisionAmount().equals(payOrderDivisionAmount)){
            return ;
        }


        //得到全部分账比例 (所有待分账账号的分账比例总和)
        BigDecimal allDivisionProfit = BigDecimal.ZERO;
        // 全部分账金额 (固定金额分账的 总分总金额)
        Long allDivisionAmount = 0L;

        for (PayOrderDivisionRecord record : recordList) {
            if (record.getDivisionType().equals(DivisionTemplateReceiverRela.DIVISION_TYPE_RATE)) {
                allDivisionProfit = allDivisionProfit.add(record.getDivisionProfit());
            }else {
                allDivisionAmount += record.getCalDivisionAmount();
            }
        }

        //剩余待分账金额 (用作最后一个分账账号的 计算， 避免出现分账金额超出最大) [结果向下取整 ， 避免出现金额溢出的情况。 ]
        Long subDivisionAmount = AmountUtil.calPercentageFee(payOrderDivisionAmount, allDivisionProfit, BigDecimal.ROUND_FLOOR).longValue() + allDivisionAmount;
        subDivisionAmount = Math.min(subDivisionAmount, payOrderDivisionAmount);

        for (PayOrderDivisionRecord record : recordList) {
            record.setPayOrderDivisionAmount(payOrderDivisionAmount); // 订单分账计算基数

            if (record.getDivisionType().equals(DivisionTemplateReceiverRela.DIVISION_TYPE_FIX)) {
                // 计算实际的百分比
                record.setDivisionProfit(new BigDecimal(record.getCalDivisionAmount()).divide(new BigDecimal(payOrderDivisionAmount), 4, BigDecimal.ROUND_HALF_UP));
                continue;
            }else {
                // 计算订单的分佣金额
                if( subDivisionAmount <= 0 ) {
                    record.setCalDivisionAmount(0L);
                }else{

                    //计算的分账金额
                    record.setCalDivisionAmount(AmountUtil.calPercentageFee(payOrderDivisionAmount, record.getDivisionProfit()).longValue());
                    if(record.getCalDivisionAmount() > subDivisionAmount){ // 分账金额超过剩余总金额时： 将按照剩余金额进行分账。
                        record.setCalDivisionAmount(subDivisionAmount);
                    }
                }
            }

            //剩余金额
            subDivisionAmount = subDivisionAmount - record.getCalDivisionAmount();

        }

        // 批量更新 计算后的分账金额
        payOrderDivisionRecordService.batchUpdateRecordDivisionAmount(recordList);
    }


    /** 分账完结  **/
    public ChannelRetMsg divisionFinish(String payOrderId, MchAppConfigContext mchAppConfigContext){

        PayOrder payOrder = payOrderService.getById(payOrderId);
        // 订单分账状态需满足： 未分账、待分账、已分账、已分账完结失败
        if (payOrder.getDivisionState() != PayOrder.DIVISION_UNHAPPEN && payOrder.getDivisionState() != PayOrder.DIVISION_WAIT &&
                payOrder.getDivisionState() != PayOrder.DIVISION_HAPPENED && payOrder.getDivisionState() != PayOrder.DIVISION_FINISH_FAIL) {
            throw new BizException("当前订单状态不允许完结");
        }
        // 存在分账中的记录
        if (payOrderDivisionRecordService.count(PayOrderDivisionRecord.gw()
                .eq(PayOrderDivisionRecord::getPayOrderId, payOrder.getPayOrderId())
                .in(PayOrderDivisionRecord::getState, Arrays.asList(PayOrderDivisionRecord.STATE_WAIT, PayOrderDivisionRecord.STATE_ING))
        ) > 0) {
            log.error("当前订单存在分账处理中的记录，无法完结, payOrderId={}", payOrder.getPayOrderId());
            throw new BizException("当前订单存在分账处理中的记录，无法完结");
        }

        // 分账记录
        List<PayOrderDivisionRecord> recordList = payOrderDivisionRecordService.list(PayOrderDivisionRecord.gw()
                .eq(PayOrderDivisionRecord::getPayOrderId, payOrder.getPayOrderId())
                .eq(PayOrderDivisionRecord::getState, PayOrderDivisionRecord.STATE_SUCCESS)
        );

        // 调用渠道侧分账完结接口
        IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(payOrder.getIfCode()) + "DivisionService", IDivisionService.class);
        if(divisionService == null){
            throw new BizException("通道无此分账接口");
        }

        ChannelRetMsg channelRetMsg;

        // 分账成功的记录
        PayOrderDivisionRecord mchSelfRecord = genMchSelfDivisionRecord(divisionService, payOrder, recordList, mchAppConfigContext);
        if (mchSelfRecord != null) {
            // 处理分账请求
            channelRetMsg = divisionService.divisionFinishAfterDivision(payOrder, Arrays.asList(mchSelfRecord), mchAppConfigContext);

        }else {
            List<com.jeequan.jeepay.core.entity.PayOrderDivisionRecord> recordList2 = new ArrayList<>();
            recordList2.addAll(recordList);

            // 处理分账请求
            channelRetMsg = divisionService.divisionFinishAfterDivision(payOrder, recordList2, mchAppConfigContext);
        }


        PayOrderDivisionFinishRS bizRS = new PayOrderDivisionFinishRS();
        Byte divisionState;

        // 确认完结成功
        if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS) {
            bizRS.setState(PayOrder.DIVISION_FINISH_SUCCESS);
            divisionState = PayOrderDivisionRecord.STATE_SUCCESS;

        }else if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_FAIL){ // 已分账完结失败
            bizRS.setState(PayOrder.DIVISION_FINISH_FAIL);
            divisionState = PayOrderDivisionRecord.STATE_FAIL;

        }else{  // 其他状态都认为分账完结中。
            bizRS.setState(PayOrder.DIVISION_FINISH_ING);
            divisionState = PayOrderDivisionRecord.STATE_ING;
        }

        // 更新分账完结状态，完结失败时，订单改为自动转手动
        payOrderService.updateDivisionFinishState(payOrder, bizRS.getState());

        // 更新商户自身分账记录状态
        if (mchSelfRecord != null) {
            PayOrderDivisionRecord updateRecord = new PayOrderDivisionRecord();
            updateRecord.setState(divisionState);
            updateRecord.setChannelBatchOrderId(channelRetMsg.getChannelOrderId());
            updateRecord.setChannelRespResult(channelRetMsg.getChannelAttach());

            boolean result = payOrderDivisionRecordService.update(updateRecord, PayOrderDivisionRecord.gw().eq(PayOrderDivisionRecord::getRecordId, mchSelfRecord.getRecordId())
                    .eq(PayOrderDivisionRecord::getState, PayOrderDivisionRecord.STATE_WAIT)); // 分账处理中也可变更状态
            if (!result) {
                throw new BizException("更新分账记录分账状态失败");
            }
        }

        return channelRetMsg;
    }

    // 保存商户自身分账记录，用于分账完结
    private PayOrderDivisionRecord genMchSelfDivisionRecord(IDivisionService divisionService, PayOrder payOrder, List<PayOrderDivisionRecord> recordList,
                                                            MchAppConfigContext mchAppConfigContext) {

        PayOrderDivisionRecord mchSelfRecord = new PayOrderDivisionRecord();
        mchSelfRecord.setBatchOrderId(SeqKit.genDivisionBatchId());
        mchSelfRecord.setState(PayOrderDivisionRecord.STATE_WAIT);
        mchSelfRecord.setMchNo(payOrder.getMchNo());
        mchSelfRecord.setAgentNo(payOrder.getAgentNo());
        mchSelfRecord.setIsvNo(payOrder.getIsvNo());
        mchSelfRecord.setAppId(payOrder.getAppId());
        mchSelfRecord.setMchName(payOrder.getMchName());
        mchSelfRecord.setMchType(payOrder.getMchType());
        mchSelfRecord.setIfCode(payOrder.getIfCode());
        mchSelfRecord.setPayOrderId(payOrder.getPayOrderId());
        mchSelfRecord.setPayOrderChannelOrderNo(payOrder.getChannelOrderNo());
        mchSelfRecord.setPayOrderAmount(payOrder.getAmount());

        // 商户分账接收方账号、渠道分账账号、分账金额
        boolean channelResult = divisionService.setMchSelfDivisionRecordChannelAccNo(payOrder, mchSelfRecord, mchAppConfigContext);
        if (!channelResult) {
            return null;
        }

        // 计算分账基数
        String calBaseAmountType = mchConfigService.queryCalBaseAmountType(payOrder.getAppId(), payOrder.getIfCode());
        Long payOrderDivisionAmount = payOrderService.calMchIncomeAmount(payOrder, calBaseAmountType);

        // 无可分账金额时，不再进行计算，直接返回外层，进行分账完结
        if (payOrderDivisionAmount == null || payOrderDivisionAmount <= 0) {
            return null;
        }

        // 分账金额，默认查询渠道剩余金额
        Long calDivisionAmount = mchSelfRecord.getCalDivisionAmount();
        if (calDivisionAmount == null) {
            calDivisionAmount = payOrderDivisionAmount;
            // 扣除已分账金额
            if (CollUtil.isNotEmpty(recordList)) {
                long totalDivisionAmount = recordList.stream().mapToLong(PayOrderDivisionRecord::getCalDivisionAmount).sum();
                calDivisionAmount -= totalDivisionAmount;
            }
        }

        mchSelfRecord.setPayOrderDivisionAmount(payOrderDivisionAmount);
        mchSelfRecord.setCalBaseAmountType(calBaseAmountType);

        // 商户自身分账金额
        mchSelfRecord.setCalDivisionAmount(calDivisionAmount);
        // 计算实际的百分比（分账基数/商户收入金额）
        mchSelfRecord.setDivisionProfit(new BigDecimal(calDivisionAmount).divide(new BigDecimal(payOrderDivisionAmount), 4, BigDecimal.ROUND_HALF_UP));

        mchSelfRecord.setReceiverId(null);
        mchSelfRecord.setReceiverAlias(payOrder.getMchName());
        mchSelfRecord.setAccType((byte) 1);
        mchSelfRecord.setAccName(payOrder.getMchName());
        // mchSelfRecord.setChannelAccNo(null);
        mchSelfRecord.setAutoFinish(CS.NO);
        mchSelfRecord.setRelationType(PayOrderDivisionRecord.RELATION_TYPE_MCH_SELF);
        mchSelfRecord.setRelationTypeName("商户自身分账");

        payOrderDivisionRecordService.save(mchSelfRecord);
        return mchSelfRecord;
    }

}
