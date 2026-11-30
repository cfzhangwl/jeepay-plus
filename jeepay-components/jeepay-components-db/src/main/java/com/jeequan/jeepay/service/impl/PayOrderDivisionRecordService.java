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

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.applyment.PaywayFee;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.core.utils.SeqKit;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.mapper.PayOrderDivisionRecordMapper;
import com.jeequan.jeepay.service.mapper.RefundOrderMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

/**
 * <p>
 * 分账记录表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-08-19
 */
@Slf4j
@Service
public class PayOrderDivisionRecordService extends ServiceImpl<PayOrderDivisionRecordMapper, PayOrderDivisionRecord> {

    @Autowired private MchInfoService mchInfoService;
    @Autowired private PayOrderService payOrderService;
    @Autowired private MchConfigService mchConfigService;
    @Autowired private RefundOrderMapper refundOrderMapper;
    @Autowired private RateConfigService rateConfigService;
    @Autowired private DivisionOrderFeeService divisionOrderFeeService;

    /** 更新分账记录为分账成功  ( 单条 )  将：  分账已受理（上游受理）  更新为： 其他状态    **/
    public void updateRecordSuccessOrFailBySingleItem(Long recordId, Byte state, String channelRespResult){
        this.updateRecordSuccessOrFailBySingleItem(recordId, state, null, channelRespResult);
    }
    public void updateRecordSuccessOrFailBySingleItem(Long recordId, Byte state, String channelDetailOrderId, String channelRespResult){
        PayOrderDivisionRecord updateRecord = new PayOrderDivisionRecord();
        updateRecord.setState(state);
        if (StringUtils.isNotEmpty(channelDetailOrderId)) {
            updateRecord.setChannelReceiverOrderId(channelDetailOrderId);
        }
        updateRecord.setChannelRespResult( state == PayOrderDivisionRecord.STATE_SUCCESS ? "" : channelRespResult); // 若明确成功，清空错误信息。
        boolean isTrue = update(updateRecord, PayOrderDivisionRecord.gw().eq(PayOrderDivisionRecord::getRecordId, recordId).eq(PayOrderDivisionRecord::getState, PayOrderDivisionRecord.STATE_ING));

        if(isTrue && state == PayOrderDivisionRecord.STATE_SUCCESS){
            // 分账成功计算分账手续费并扣费
            try {
                PayOrderDivisionRecord dbRecord = getById(recordId);
                divisionOrderFeeService.insertProfitByDivision(dbRecord);
            }catch (Exception e){
                log.error("计算订单分账手续费异常", e);
            }
        }

    }

    public void updateRecords2Fail(String payOrderId, String errMsg){
        try {
            this.update(new LambdaUpdateWrapper<PayOrderDivisionRecord>()
                    .set(PayOrderDivisionRecord::getState, PayOrderDivisionRecord.STATE_FAIL)
                    .set(StringUtils.isNotBlank(errMsg), PayOrderDivisionRecord::getErrMsg, errMsg)
                    .eq(PayOrderDivisionRecord::getPayOrderId, payOrderId)
                    .eq(PayOrderDivisionRecord::getState, PayOrderDivisionRecord.STATE_WAIT)
            );
        }catch (Exception e) {
            log.error("更新分账记录失败 payOrderId={}", payOrderId, e);
        }
    }

    /** 更新分账记录为分账成功**/
    @Transactional
    public void updateRecordSuccessOrFail(List<PayOrderDivisionRecord> records, Byte state, String channelBatchOrderId, String channelRespResult, String errMsg){

        if(records == null || records.isEmpty()){
            return ;
        }

        // 处理分账记录明细单号
        for (PayOrderDivisionRecord record : records) {
            if(StringUtils.isBlank(record.getChannelReceiverOrderId())){
                continue;
            }
            PayOrderDivisionRecord updRecord = new PayOrderDivisionRecord();
            updRecord.setRecordId(record.getRecordId());
            // 上游分账明细单号（每个分账接收方对应的上游分账单号）
            updRecord.setChannelReceiverOrderId(record.getChannelReceiverOrderId());
            this.updateById(updRecord);
        }

        List<Long> recordIds = new ArrayList<>();
        records.stream().forEach(r -> recordIds.add(r.getRecordId()));

        PayOrderDivisionRecord updateRecord = new PayOrderDivisionRecord();
        updateRecord.setState(state);
        updateRecord.setChannelBatchOrderId(channelBatchOrderId);
        updateRecord.setChannelRespResult(channelRespResult);
        updateRecord.setErrMsg(errMsg);

        boolean result = update(updateRecord, PayOrderDivisionRecord.gw().in(PayOrderDivisionRecord::getRecordId, recordIds)
                .eq(PayOrderDivisionRecord::getState, PayOrderDivisionRecord.STATE_WAIT));
        if (!result) {
            throw new BizException("更新分账记录分账状态失败");
        }

        // 更新订单   新增：余额分账无订单，以下逻辑无需执行
        String payOrderId = records.get(0).getPayOrderId();
        if (StringUtils.isBlank(payOrderId)) {
            return;
        }
        PayOrder payOrder = payOrderService.getById(payOrderId);
        if (payOrder == null) {
            return;
        }

        // 订单不是待分账、分账中，直接返回
        if (payOrder.getDivisionState() != PayOrder.DIVISION_WAIT && payOrder.getDivisionState() != PayOrder.DIVISION_ING) {
            return;
        }

        // 分账失败 || 分账成功，订单状态更新：待分账、分账中 ==》 已分账
        if (PayOrderDivisionRecord.STATE_FAIL == state || PayOrderDivisionRecord.STATE_SUCCESS == state) {

            LambdaUpdateWrapper<PayOrder> updateWrapper = new LambdaUpdateWrapper<PayOrder>()
                    .set(PayOrder::getDivisionState, PayOrder.DIVISION_HAPPENED)
                    .eq(PayOrder::getPayOrderId, payOrderId)
                    .in(PayOrder::getDivisionState, Arrays.asList(PayOrder.DIVISION_WAIT, PayOrder.DIVISION_ING));

            // 自动分账订单，分账失败时，分账模式更新：自动分账 ==》 自动转手动
            if (PayOrderDivisionRecord.STATE_FAIL == state && payOrder.getDivisionMode() == PayOrder.DIVISION_MODE_AUTO) {
                updateWrapper.set(PayOrder::getDivisionMode, PayOrder.DIVISION_MODE_AUTO_TO_MANUAL);
            }

            result = payOrderService.update(updateWrapper);
            if (!result) {
                throw new BizException("更新支付订单分账状态失败");
            }

        }else if (PayOrderDivisionRecord.STATE_ING == state) {
            // 分账中，订单状态更新：待分账 ==》分账中
            result = payOrderService.update(new LambdaUpdateWrapper<PayOrder>()
                    .set(PayOrder::getDivisionState, PayOrder.DIVISION_ING)
                    .eq(PayOrder::getPayOrderId, payOrderId)
                    .eq(PayOrder::getDivisionState, PayOrder.DIVISION_WAIT)
            );
            if (!result) {
                throw new BizException("更新支付订单分账状态失败");
            }
        }

    }


    /** 批量更新分账金额（用于重新计算逻辑）  要求有事务 **/
    @Transactional
    public void batchUpdateRecordDivisionAmount(List<PayOrderDivisionRecord> recordList){

        for (PayOrderDivisionRecord record : recordList) {
            PayOrderDivisionRecord updateRecord = new PayOrderDivisionRecord();
            updateRecord.setRecordId(record.getRecordId());
            updateRecord.setPayOrderDivisionAmount(record.getPayOrderDivisionAmount());
            updateRecord.setCalDivisionAmount(record.getCalDivisionAmount());
            updateRecord.setDivisionProfit(record.getDivisionProfit());
            this.updateById(updateRecord);
        }
    }



    public IPage<PayOrderDivisionRecord> listByPage(IPage iPage, PayOrderDivisionRecord queryObject) {
        LambdaQueryWrapper<PayOrderDivisionRecord> condition = getWrapper(queryObject);
        condition.orderByDesc(PayOrderDivisionRecord::getCreatedAt); //时间倒序
        return page(iPage, condition);

    }

    private LambdaQueryWrapper<PayOrderDivisionRecord> getWrapper(PayOrderDivisionRecord queryObject) {
        LambdaQueryWrapper<PayOrderDivisionRecord> condition = PayOrderDivisionRecord.gw();
        if (StringUtils.isNotEmpty(queryObject.getMchNo())) {
            condition.eq(PayOrderDivisionRecord::getMchNo, queryObject.getMchNo());
        }
        if (StringUtils.isNotEmpty(queryObject.getAppId())) {
            condition.eq(PayOrderDivisionRecord::getAppId, queryObject.getAppId());
        }
        if (StringUtils.isNotEmpty(queryObject.getAgentNo())) {
            condition.eq(PayOrderDivisionRecord::getAgentNo, queryObject.getAgentNo());
        }
        if(queryObject.getRecordId() != null){
            condition.eq(PayOrderDivisionRecord::getRecordId, queryObject.getRecordId());
        }
        condition.eq(StringUtils.isNotBlank(queryObject.getBatchOrderId()), PayOrderDivisionRecord::getBatchOrderId, queryObject.getBatchOrderId());
        condition.eq(StringUtils.isNotBlank(queryObject.getMchDivisionNo()), PayOrderDivisionRecord::getMchDivisionNo, queryObject.getMchDivisionNo());
        if(queryObject.getReceiverId() != null){
            condition.eq(PayOrderDivisionRecord::getReceiverId, queryObject.getReceiverId());
        }
        if(StringUtils.isNotBlank(queryObject.getReceiverAlias())){
            condition.eq(PayOrderDivisionRecord::getReceiverAlias, queryObject.getReceiverAlias());
        }

        if(StringUtils.isNotEmpty(queryObject.getAppId())){
            condition.like(PayOrderDivisionRecord::getAppId, queryObject.getAppId());
        }

        if(queryObject.getState() != null){
            condition.eq(PayOrderDivisionRecord::getState, queryObject.getState());
        }

        if(StringUtils.isNotEmpty(queryObject.getPayOrderId())){
            condition.eq(PayOrderDivisionRecord::getPayOrderId, queryObject.getPayOrderId());
        }

        if(StringUtils.isNotEmpty(queryObject.getAccNo())){
            condition.eq(PayOrderDivisionRecord::getAccNo, queryObject.getAccNo());
        }
        if(StringUtils.isNotEmpty(queryObject.getAccName())){
            condition.like(PayOrderDivisionRecord::getAccName, queryObject.getAccName());
        }
        condition.like(StringUtils.isNotEmpty(queryObject.getChannelAccNo()), PayOrderDivisionRecord::getChannelAccNo, queryObject.getChannelAccNo());

        if(StringUtils.isNotEmpty(queryObject.getIfCode())){
            condition.eq(PayOrderDivisionRecord::getIfCode, queryObject.getIfCode());
        }
        condition.eq(StringUtils.isNotBlank(queryObject.getDivisionWay()), PayOrderDivisionRecord::getDivisionWay, queryObject.getDivisionWay());

        // 时间范围条件
        Date[] dateRange = queryObject.buildQueryDateRange();
        if (dateRange[0] != null) {
            condition.ge(PayOrderDivisionRecord::getCreatedAt, dateRange[0]);
        }
        if (dateRange[1] != null) {
            condition.le(PayOrderDivisionRecord::getCreatedAt, dateRange[1]);
        }

        // 扩展员仅查询自己的数据
        condition.in(queryObject.extv().getLong("queryEpUserMchList") != null, PayOrderDivisionRecord::getMchNo, mchInfoService.queryEpUserMchList(queryObject.extv().getLong("queryEpUserMchList")));

        // 是否显示商户自身分账记录
        String showMchSelfRecord = queryObject.extv().getString("showMchSelfRecord");
        if (!"1".equals(showMchSelfRecord)) {
            condition.ne(PayOrderDivisionRecord::getRelationType, PayOrderDivisionRecord.RELATION_TYPE_MCH_SELF);
        }

        return condition;
    }


    /** 更新分账订单为： 待分账  **/
    @Transactional
    public PayOrderDivisionRecord updateResendState(Long resendRecordId, PayOrder payOrder){

        PayOrderDivisionRecord payOrderDivisionRecord = this.getById(resendRecordId);

        PayOrderDivisionRecord updateRecordByDiv = new PayOrderDivisionRecord();
        updateRecordByDiv.setBatchOrderId(SeqKit.genDivisionBatchId()); // 重新生成batchOrderId, 避免部分失败导致： out_trade_no重复。
        updateRecordByDiv.setState(PayOrderDivisionRecord.STATE_WAIT); // 待分账
        updateRecordByDiv.setAutoFinish(CS.NO); // 不自动完结
        updateRecordByDiv.setChannelRespResult("");
        updateRecordByDiv.setChannelBatchOrderId("");

        if (payOrder != null) {
            // 订单存在退款 && 分账金额按费率计算的，重新计算金额
            long refundCount = refundOrderMapper.selectCount(RefundOrder.gw()
                    .eq(RefundOrder::getPayOrderId, payOrder.getPayOrderId()).
                    eq(RefundOrder::getState, RefundOrder.STATE_SUCCESS));

            if (refundCount > 0 && DivisionTemplateReceiverRela.DIVISION_TYPE_RATE.equals(payOrderDivisionRecord.getDivisionType())) {
                // 计算分账基数
                String calBaseAmountType = mchConfigService.queryCalBaseAmountType(payOrderDivisionRecord.getAppId(), payOrderDivisionRecord.getIfCode());
                Long payOrderDivisionAmount = payOrderService.calMchIncomeAmount(payOrder, calBaseAmountType);

                updateRecordByDiv.setCalBaseAmountType(calBaseAmountType);
                updateRecordByDiv.setPayOrderDivisionAmount(payOrderDivisionAmount);
                // 计算的分账金额
                updateRecordByDiv.setCalDivisionAmount(AmountUtil.calPercentageFee(payOrderDivisionAmount, payOrderDivisionRecord.getDivisionProfit()).longValue());
            }
        }

        boolean recordUpdateFlag = update(updateRecordByDiv,
                PayOrderDivisionRecord.gw().eq(PayOrderDivisionRecord::getRecordId, resendRecordId)
                        .eq(PayOrderDivisionRecord::getState, PayOrderDivisionRecord.STATE_FAIL)
        );
        if (!recordUpdateFlag) {
            throw new BizException("分账重试，更新分账记录失败");
        }

        return this.getById(resendRecordId);
    }

    @Transactional(rollbackFor = Exception.class)
    public void saveRecords(PayOrder payOrder, List<PayOrderDivisionRecord> recordList) {
        boolean result = saveBatch(recordList);
        if (!result) {
            throw new BizException("新增分账记录失败");
        }

        if (payOrder.getDivisionState() == PayOrder.DIVISION_UNHAPPEN) {
            // 修改订单分账状态：未分账 ---》 待分账
            result = payOrderService.update(new LambdaUpdateWrapper<PayOrder>()
                    .set(PayOrder::getDivisionState, PayOrder.DIVISION_WAIT)
                    .set(PayOrder::getDivisionLastTime, new Date())
                    .eq(PayOrder::getPayOrderId, payOrder.getPayOrderId())
                    .eq(PayOrder::getDivisionState, PayOrder.DIVISION_UNHAPPEN)
            );
            if (!result) {
                throw new BizException("更新支付订单分账状态失败");
            }
        }
    }

    /** 生成分账记录 */
    public List<PayOrderDivisionRecord> genDivisionRecords(PayOrder payOrder, List<DivisionReceiver> allReceiver, Byte autoFinish) {

        // 分账完成，默认不完结
        if (autoFinish == null) {
            autoFinish = CS.NO;
        }

        // 全部分账比例 (按比例分账的用户的 分账比例总和)
        BigDecimal allDivisionProfit = BigDecimal.ZERO;
        // 全部分账金额 (固定金额分账的 总分总金额)
        Long allDivisionAmount = 0L;

        for (DivisionReceiver receiver : allReceiver) {
            if (receiver.extv().getLong("divisionAmount") != null) {
                allDivisionAmount += receiver.extv().getLong("divisionAmount");
            }else {
                allDivisionProfit = allDivisionProfit.add(receiver.getDivisionProfit());
            }
        }

        // 计算分账基数
        String calBaseAmountType = mchConfigService.queryCalBaseAmountType(payOrder.getAppId(), payOrder.getIfCode());
        Long payOrderDivisionAmount = payOrderService.calMchIncomeAmount(payOrder, calBaseAmountType);

        //剩余待分账金额 (用作最后一个分账账号的 计算， 避免出现分账金额超出最大) [结果向下取整 ， 避免出现金额溢出的情况。 ]
        Long subDivisionAmount = AmountUtil.calPercentageFee(payOrderDivisionAmount, allDivisionProfit, BigDecimal.ROUND_FLOOR).longValue() + allDivisionAmount;
        subDivisionAmount = Math.min(subDivisionAmount, payOrderDivisionAmount);

        List<PayOrderDivisionRecord> recordList = new ArrayList<>();

        //计算订单分账金额, 并插入到记录表
        String batchOrderId = SeqKit.genDivisionBatchId();

        for (DivisionReceiver receiver : allReceiver) {
            PayOrderDivisionRecord record = this.genRecord(batchOrderId, payOrder, receiver, payOrderDivisionAmount, subDivisionAmount, calBaseAmountType, autoFinish);
            //剩余金额
            subDivisionAmount = subDivisionAmount - record.getCalDivisionAmount();

            recordList.add(record);
        }

        return recordList;
    }

    /** 生成对象信息 **/
    public PayOrderDivisionRecord genRecord(String batchOrderId, PayOrder payOrder, DivisionReceiver receiver,
                                            Long payOrderDivisionAmount, Long subDivisionAmount, String calBaseAmountType, Byte autoFinish){


        // customerDivisionAmount: 接入传入的 自定义金额
        Long customerDivisionAmount = receiver.extv().getLong("divisionAmount");

        PayOrderDivisionRecord record = new PayOrderDivisionRecord();
        record.setMchNo(payOrder.getMchNo());
        record.setAgentNo(payOrder.getAgentNo());
        record.setIsvNo(payOrder.getIsvNo());
        record.setAppId(payOrder.getAppId());
        record.setMchName(payOrder.getMchName());
        record.setMchType(payOrder.getMchType());
        record.setIfCode(payOrder.getIfCode());
        record.setDivisionWay(PayOrderDivisionRecord.WAY_ORDER);
        record.setPayOrderId(payOrder.getPayOrderId());
        record.setPayOrderChannelOrderNo(payOrder.getChannelOrderNo()); //支付订单渠道订单号
        record.setPayOrderAmount(payOrder.getAmount()); //订单金额
        record.setPayOrderDivisionAmount(payOrderDivisionAmount); // 订单计算分账金额
        record.setBatchOrderId(batchOrderId); //系统分账批次号
        record.setState(PayOrderDivisionRecord.STATE_WAIT); //状态: 待分账
        record.setAutoFinish(autoFinish); //状态: 待分账
        record.setReceiverId(receiver.getReceiverId());
        record.setReceiverAlias(receiver.getReceiverAlias());
        record.setAccType(receiver.getAccType());
        record.setAccNo(receiver.getAccNo());
        record.setAccName(receiver.getAccName());
        record.setChannelAccNo(receiver.getChannelAccNo());
        record.setRelationType(receiver.getRelationType());
        record.setRelationTypeName(receiver.getRelationTypeName());
        record.setDivisionProfit(receiver.getDivisionProfit());
        record.setCalBaseAmountType(calBaseAmountType); // 分账基数类型
        record.setRemark(receiver.getRemark());
        record.setCreatedAt(new Date());

        // 接口直接传入分账金额
        if(customerDivisionAmount != null){
            record.setCalDivisionAmount(customerDivisionAmount);
            if(customerDivisionAmount <= 0){
                record.setDivisionProfit(BigDecimal.ZERO);
            }else{
                // 计算实际的百分比
                record.setDivisionProfit(new BigDecimal(customerDivisionAmount).divide(new BigDecimal(payOrderDivisionAmount), 4, BigDecimal.ROUND_HALF_UP));
            }

            record.setDivisionType(DivisionTemplateReceiverRela.DIVISION_TYPE_FIX);

        }else{

            // 原逻辑：  根据比例计算分账金额

            // 计算订单的分佣金额
            if( subDivisionAmount <= 0 ) {
                record.setCalDivisionAmount(0L);
            }else{

                //计算的分账金额
                record.setCalDivisionAmount(AmountUtil.calPercentageFee(record.getPayOrderDivisionAmount(), record.getDivisionProfit()).longValue());
                if(record.getCalDivisionAmount() > subDivisionAmount){ // 分账金额超过剩余总金额时： 将按照剩余金额进行分账。
                    record.setCalDivisionAmount(subDivisionAmount);
                }
            }

            record.setDivisionType(DivisionTemplateReceiverRela.DIVISION_TYPE_RATE);
        }

        // 查询订单分账费率
        PaywayFee paywayFee = rateConfigService.queryCreateOrderPaywayFee(record.getMchNo(), record.getAppId(), record.getIfCode(), CS.PAY_WAY_CODE.ORDER_DIVISION);

        // 如果没有配置分账费率，则认为无手续费，详见：https://e.gitee.com/jiquantech/issues/list?issue=ID12T7
        if(paywayFee != null){
            MutablePair<String, BigDecimal> feeAndSnapshot = paywayFee.calFeeAndSnapshot(record.getCalDivisionAmount());
            record.setMchDivisionFeeRate(feeAndSnapshot.left);
            record.setMchDivisionFeeAmount(feeAndSnapshot.right);
        }

        return record;
    }

    /**  余额分账 生成分账记录 **/
    public PayOrderDivisionRecord genRecord4BalanceDivision(String batchOrderId, MchAppConfigContext mchAppConfigContext, DivisionReceiver receiver,
                                                            String ifCode, Long totalAmount, String mchDivisionNo){

        com.jeequan.jeepay.core.entity.MchApp mchApp = mchAppConfigContext.getMchApp();
        com.jeequan.jeepay.core.entity.MchInfo mchInfo = mchAppConfigContext.getMchInfo();

        // customerDivisionAmount: 接入传入的 自定义金额
        Long customerDivisionAmount = receiver.extv().getLong("divisionAmount");

        PayOrderDivisionRecord record = new PayOrderDivisionRecord();
        record.setMchNo(mchInfo.getMchNo());
        record.setAgentNo(mchInfo.getAgentNo());
        record.setIsvNo(mchInfo.getIsvNo());
        record.setAppId(mchApp.getAppId());
        record.setMchName(mchInfo.getMchName());
        record.setMchType(mchInfo.getType());
        record.setMchDivisionNo(mchDivisionNo);
        record.setIfCode(ifCode);
        record.setDivisionWay(PayOrderDivisionRecord.WAY_BALANCE);
        record.setPayOrderAmount(totalAmount); //订单金额
        record.setPayOrderDivisionAmount(totalAmount); // 订单计算分账金额
        record.setBatchOrderId(batchOrderId); //系统分账批次号
        record.setState(PayOrderDivisionRecord.STATE_WAIT); //状态: 待分账
        record.setAutoFinish(CS.NO); // 余额分账  无需完结
        record.setReceiverId(receiver.getReceiverId());
        record.setReceiverAlias(receiver.getReceiverAlias());
        record.setAccType(receiver.getAccType());
        record.setAccNo(receiver.getAccNo());
        record.setAccName(receiver.getAccName());
        record.setChannelAccNo(receiver.getChannelAccNo());
        record.setRelationType(receiver.getRelationType());
        record.setRelationTypeName(receiver.getRelationTypeName());
        record.setDivisionProfit(receiver.getDivisionProfit());
        record.setRemark(receiver.getRemark());
        record.setCreatedAt(new Date());

        // 接口直接传入分账金额
        record.setCalDivisionAmount(customerDivisionAmount);
        if(customerDivisionAmount <= 0){
            record.setDivisionProfit(BigDecimal.ZERO);
        }else{
            // 计算实际的百分比
            record.setDivisionProfit(new BigDecimal(customerDivisionAmount).divide(new BigDecimal(totalAmount), 4, RoundingMode.HALF_UP));
        }
        record.setDivisionType(DivisionTemplateReceiverRela.DIVISION_TYPE_FIX);

        // 查询订单分账费率
        PaywayFee paywayFee = rateConfigService.queryCreateOrderPaywayFee(record.getMchNo(), record.getAppId(), record.getIfCode(), CS.PAY_WAY_CODE.BALANCE_DIVISION);
        // 如果没有配置分账费率，则认为无手续费，详见：https://e.gitee.com/jiquantech/issues/list?issue=ID12T7
        if(paywayFee != null){
            MutablePair<String, BigDecimal> feeAndSnapshot = paywayFee.calFeeAndSnapshot(record.getCalDivisionAmount());
            record.setMchDivisionFeeRate(feeAndSnapshot.left);
            record.setMchDivisionFeeAmount(feeAndSnapshot.right);
        }

        return record;
    }


    /** 订单已分账成功金额 **/
    public Long sumSuccessDivisionAmount(String payOrderId){
        return baseMapper.sumSuccessDivisionAmount(payOrderId);
    }

    /** 订单已分账成功金额 **/
    public Integer sumSuccessDivisionCount(String payOrderId){
        return baseMapper.sumSuccessDivisionCount(payOrderId);
    }

    /** 根据批次号或商户分账单号  &&  接收方ID  查询分账记录 **/
    public PayOrderDivisionRecord queryDivisionRecord(String mchNo, String batchOrderId, String mchDivisionNo, Long receiverId) {
        if(StringUtils.isNotEmpty(batchOrderId)){
            return getOne(PayOrderDivisionRecord.gw()
                    .eq(PayOrderDivisionRecord::getMchNo, mchNo)
                    .eq(PayOrderDivisionRecord::getBatchOrderId, batchOrderId)
                    .eq(PayOrderDivisionRecord::getReceiverId, receiverId)
            );
        }else if(StringUtils.isNotEmpty(mchDivisionNo)){
            return getOne(PayOrderDivisionRecord.gw()
                    .eq(PayOrderDivisionRecord::getMchNo, mchNo)
                    .eq(PayOrderDivisionRecord::getMchDivisionNo, mchDivisionNo)
                    .eq(PayOrderDivisionRecord::getReceiverId, receiverId)
            );
        }else{
            return null;
        }
    }

    /** 分账列表页面  数据统计 */
    public JSONObject orderCount(PayOrderDivisionRecord queryObject) {
        LambdaQueryWrapper<PayOrderDivisionRecord> condition = getWrapper(queryObject);
        return baseMapper.selectDivisionAmountData(condition);
    }

}
