package com.jeequan.jeepay.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.applyment.PaywayFee;
import com.jeequan.jeepay.core.model.division.DivisionParams;
import com.jeequan.jeepay.core.model.mchconfig.MchDivisionConfig;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SeqKit;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.mapper.PayOrderDivisionRecordMapper;
import com.jeequan.jeepay.service.mapper.PayOrderDivisionRefundRecordMapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.MutablePair;
import org.apache.commons.lang3.tuple.MutableTriple;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 支付订单分账退款记录表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-06-09
 */
@Service
public class PayOrderDivisionRefundRecordService extends ServiceImpl<PayOrderDivisionRefundRecordMapper, PayOrderDivisionRefundRecord> {

    @Autowired private PayOrderDivisionRecordMapper payOrderDivisionRecordMapper;
    @Autowired private OrderProfitSettRecordService orderProfitSettRecordService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private DivisionOrderFeeService divisionOrderFeeService;

    public IPage<PayOrderDivisionRefundRecord> listByPage(IPage iPage, PayOrderDivisionRefundRecord queryObject) {

        LambdaQueryWrapper<PayOrderDivisionRefundRecord> condition = PayOrderDivisionRefundRecord.gw();
        if (StringUtils.isNotEmpty(queryObject.getMchNo())) {
            condition.eq(PayOrderDivisionRefundRecord::getMchNo, queryObject.getMchNo());
        }

        if (StringUtils.isNotEmpty(queryObject.getAgentNo())) {
            condition.eq(PayOrderDivisionRefundRecord::getAgentNo, queryObject.getAgentNo());
        }

        condition.eq(StringUtils.isNotBlank(queryObject.getDivisionRefundId()), PayOrderDivisionRefundRecord::getDivisionRefundId, queryObject.getDivisionRefundId());
        condition.eq(queryObject.getDivisionRecordId() != null, PayOrderDivisionRefundRecord::getDivisionRecordId, queryObject.getDivisionRecordId());
        condition.eq(StringUtils.isNotEmpty(queryObject.getPayOrderRefundOrderId()), PayOrderDivisionRefundRecord::getPayOrderRefundOrderId, queryObject.getPayOrderRefundOrderId());

        if(queryObject.getReceiverId() != null){
            condition.eq(PayOrderDivisionRefundRecord::getReceiverId, queryObject.getReceiverId());
        }
        if(StringUtils.isNotBlank(queryObject.getReceiverAlias())){
            condition.eq(PayOrderDivisionRefundRecord::getReceiverAlias, queryObject.getReceiverAlias());
        }

        if(StringUtils.isNotEmpty(queryObject.getAppId())){
            condition.eq(PayOrderDivisionRefundRecord::getAppId, queryObject.getAppId());
        }

        if(queryObject.getState() != null){
            condition.eq(PayOrderDivisionRefundRecord::getState, queryObject.getState());
        }

        if(StringUtils.isNotEmpty(queryObject.getPayOrderId())){
            condition.eq(PayOrderDivisionRefundRecord::getPayOrderId, queryObject.getPayOrderId());
        }

        if(StringUtils.isNotEmpty(queryObject.getAccNo())){
            condition.eq(PayOrderDivisionRefundRecord::getAccNo, queryObject.getAccNo());
        }
        if(StringUtils.isNotEmpty(queryObject.getAccName())){
            condition.eq(PayOrderDivisionRefundRecord::getAccName, queryObject.getAccName());
        }
        if(StringUtils.isNotEmpty(queryObject.getIfCode())){
            condition.eq(PayOrderDivisionRefundRecord::getIfCode, queryObject.getIfCode());
        }

        // 时间范围条件
        Date[] dateRange = queryObject.buildQueryDateRange();
        if (dateRange[0] != null) {
            condition.ge(PayOrderDivisionRefundRecord::getCreatedAt, dateRange[0]);
        }
        if (dateRange[1] != null) {
            condition.le(PayOrderDivisionRefundRecord::getCreatedAt, dateRange[1]);
        }

        // 扩展员仅查询自己的数据
        condition.in(queryObject.extv().getLong("queryEpUserMchList") != null, PayOrderDivisionRefundRecord::getMchNo, mchInfoService.queryEpUserMchList(queryObject.extv().getLong("queryEpUserMchList")));

        condition.orderByDesc(PayOrderDivisionRefundRecord::getCreatedAt); //时间倒序

        return page(iPage, condition);

    }


    /** 更新退款单状态  and  记录状态 **/
    @Transactional
    public void updateRefundRecordAndDivisionRecord(PayOrderDivisionRefundRecord updateRecord, Long divisionRecordId, Long refundAmount){

        // 更新退款表
        updateById(updateRecord);

        // 支付成功后， 更新主表
        if(updateRecord.getState() == PayOrderDivisionRefundRecord.STATE_SUCCESS){
            // 更新订单退款金额和次数
            payOrderDivisionRecordMapper.updateRefundAmountAndCount(divisionRecordId, refundAmount);
            // 退分后需要退还分账手续费
            try {
                PayOrderDivisionRefundRecord dbRecord = this.getById(updateRecord.getDivisionRefundId());
                // 默认未配置的情况为退分账手续费
                boolean isRefundFee = true;
                // 服务商支付渠道开启退分账手续费
                if (CS.MCH_TYPE_ISVSUB == dbRecord.getMchType()) {
                    PayInterfaceConfig isvPayInterfaceConfig = payInterfaceConfigService.getOne(PayInterfaceConfig.gw()
                            .select(PayInterfaceConfig::getId, PayInterfaceConfig::getIfCode, PayInterfaceConfig::getInfoId, PayInterfaceConfig::getDivisionParams)
                            .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
                            .eq(PayInterfaceConfig::getInfoId, dbRecord.getIsvNo())
                            .eq(PayInterfaceConfig::getState, CS.YES)
                            .eq(PayInterfaceConfig::getIfCode, dbRecord.getIfCode())
                    );
                    if (isvPayInterfaceConfig != null && StringUtils.isNotBlank(isvPayInterfaceConfig.getDivisionParams())) {
                        DivisionParams divisionParams = JSONObject.parseObject(isvPayInterfaceConfig.getDivisionParams(), DivisionParams.class);
                        // 指定配置为不退分账手续费，那么不执行退分账手续费
                        if (divisionParams != null && divisionParams.getDivisionRefundFeeRule() != null && divisionParams.getDivisionRefundFeeRule() == CS.NO) {
                            isRefundFee = false;
                        }
                    }

                }

                if (isRefundFee) {
                    // 5. 分账手续费 退费
                    MutableTriple<String, BigDecimal, BigDecimal> calFeeAndSnapshotByDivision =  divisionOrderFeeService.insertProfitByDivisionFeeRefund(updateRecord.getDivisionRefundId(), divisionRecordId);
                    if(calFeeAndSnapshotByDivision != null){
                        // 更新到订单
                        PayOrderDivisionRecord updateRateRecord = new PayOrderDivisionRecord();
                        updateRateRecord.setRecordId(divisionRecordId).setMchDivisionFeeAmount(calFeeAndSnapshotByDivision.middle);
                        payOrderDivisionRecordMapper.updateById(updateRateRecord);

                        // 更新到退款订单
                        PayOrderDivisionRefundRecord refundOrder2 = new PayOrderDivisionRefundRecord();
                        refundOrder2.setDivisionRefundId(updateRecord.getDivisionRefundId()).setDivisionRefundFeeAmount(calFeeAndSnapshotByDivision.right.longValue());
                        this.updateById(refundOrder2);
                    }
                }

            }catch (Exception e){
                log.error("退款退分退还分账手续费异常", e);
            }
        }
    }

    /** 生成分账退回记录
     *
     * 业务操作是否入库：
     * 不入库：  一般用作： 订单退款时，查询退分金额， 比如直付通需要再退款时调用退分明细。
     * 入库： 一般是事后退分， 计算退分金额的时候
     *
     * **/
    public PayOrderDivisionRefundRecord genRecord(PayOrderDivisionRecord record, RefundOrder refundOrder, PayOrder refundBeforePayOrder){
        // 是否强制全额退分（星驿付固定为true：渠道不支持指定回退金额，只能全额退）
        boolean allAmountRefundFlag = false;
        // 星驿付的分账回退只支持全额退（能执行到此，说明allowRefundDivision是true,对应星驿付：分账订单且全额退）
        if (CS.IF_CODE.TERPAY.equals(JeepayKit.getIfCodeOrigin(refundOrder.getIfCode()))) {
            allAmountRefundFlag = true;
        }

        // --  重新计算分账金额  --
        // 计算基数： 用于重新计算分账金额
        Long calBaseAmount = null;
        if (allAmountRefundFlag) {
            // 计算基数： 全额退模式，直接固定0“支付订单金额” - “全部退款金额”
            calBaseAmount = 0L;
        } else {
            // 计算基数： 支付订单金额 -  已成功退款金额 - 本次退款金额
            calBaseAmount = refundBeforePayOrder.getAmount() - refundBeforePayOrder.getRefundAmount() - refundOrder.getRefundAmount();
        }

        // 避免基数小于 0
        if(calBaseAmount < 0){
            calBaseAmount = 0L;
        }

        // 商户订单中的商户实际手续费
        Long mchFee = refundBeforePayOrder.getMchFeeAmount().longValue();

        // 如果分账金额订单是基于： 订单金额， 那么不应该再减去手续费了。
        if(MchDivisionConfig.CAL_BASE_AMOUNT_TYPE_ORDER_AMOUNT.equals(record.getCalBaseAmountType())){
            mchFee = 0L;
        }

        // （ （ 支付订单金额 -  已成功退款金额 - 本次退款金额 ） - 商户订单中的商户实际手续费  ） X 分账比例
        Long calDivisionAmount = AmountUtil.calPercentageFee((calBaseAmount - mchFee), record.getDivisionProfit()).longValue();
        if (calDivisionAmount <= 0L) {
            // 避免重新计算的分账金额小于0
            calDivisionAmount = 0L;
        }
        // 本次退款金额 = 已分账金额 - 已退分金额 - 重新计算的分账金额。
        Long divisionRefundAmount = record.getCalDivisionAmount() - record.getRefundAmount() - calDivisionAmount;

        // 第一次退款失败， 可以发起第二次。  此时 已分账金额 - 已退分金额 可能为 0， 避免出现负数。
        if(divisionRefundAmount < 0){
            divisionRefundAmount = 0L;
        }

        PayOrderDivisionRefundRecord refundRecord = new PayOrderDivisionRefundRecord();
        refundRecord.setDivisionRefundId(SeqKit.genRefundOrderId()); // 分账退款订单号（支付系统生成订单号）
        refundRecord.setMchNo(record.getMchNo()); // 商户号
        refundRecord.setAgentNo(record.getAgentNo()); // 代理商号
        refundRecord.setIsvNo(record.getIsvNo()); // 服务商号
        refundRecord.setAppId(record.getAppId()); // 应用ID
        refundRecord.setMchName(record.getMchName()); // 商户名称
        refundRecord.setMchType(record.getMchType()); // 类型: 1-普通商户, 2-特约商户(服务商模式)',
        refundRecord.setIfCode(record.getIfCode()); // 支付接口代码
        refundRecord.setPayOrderId(record.getPayOrderId()); // 系统支付订单号
        refundRecord.setPayOrderChannelOrderNo(record.getPayOrderChannelOrderNo()); // 支付订单渠道订单号
        refundRecord.setPayOrderAmount(record.getPayOrderAmount()); // 订单支付金额
        refundRecord.setPayOrderRefundOrderId(refundOrder.getRefundOrderId()); // 支付订单退款订单号
        refundRecord.setPayOrderRefundAmount(refundOrder.getRefundAmount()); // 支付订单退款发生金额, 单位：分
        refundRecord.setDivisionRecordId(record.getRecordId()); // 分账记录ID
        refundRecord.setDivisionBatchOrderId(record.getBatchOrderId()); // 系统分账批次号
        refundRecord.setReceiverId(record.getReceiverId()); // 账号快照》 分账接收者ID
        // refundRecord.setReceiverGroupId(record.getReceiverGroupId()); // 账号快照》 组ID（便于商户接口使用）
        refundRecord.setReceiverAlias(record.getReceiverAlias()); // 接收者账号别名
        refundRecord.setAccType(record.getAccType()); // 账号快照》 分账接收账号类型: 0-个人 1-商户
        refundRecord.setAccNo(record.getAccNo()); // 账号快照》 分账接收账号
        refundRecord.setAccName(record.getAccName()); // 账号快照》 分账接收账号名称
        refundRecord.setChannelAccNo(record.getChannelAccNo()); // 账号快照》 渠道分账接收账号（账号创建完成后渠道侧账号）
        refundRecord.setRelationType(record.getRelationType()); // 账号快照》 分账关系类型（参考微信）， 如： SERVICE_PROVIDER 服务商等
        refundRecord.setRelationTypeName(record.getRelationTypeName()); // 账号快照》 当选择自定义时，需要录入该字段。 否则为对应的名称
        refundRecord.setDivisionAmount(record.getCalDivisionAmount()); // 分账金额,单位分
        refundRecord.setDivisionProfit(record.getDivisionProfit()); // 账号快照》 配置的实际分账比例
        refundRecord.setDivisionRefundAmount(divisionRefundAmount); // 分账退款金额,单位分

        refundRecord.setState(PayOrderDivisionRefundRecord.STATE_ING); // 状态: 0-退款中 1-退款成功 2-退款失败

        // 是否退分账手续费
        // 默认未配置的情况为退分账手续费
        boolean isRefundFee = true;
        // 服务商支付渠道开启退分账手续费
        if (CS.MCH_TYPE_ISVSUB == record.getMchType()) {
            PayInterfaceConfig isvPayInterfaceConfig = payInterfaceConfigService.getOne(PayInterfaceConfig.gw()
                    .select(PayInterfaceConfig::getId, PayInterfaceConfig::getIfCode, PayInterfaceConfig::getInfoId, PayInterfaceConfig::getDivisionParams)
                    .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
                    .eq(PayInterfaceConfig::getInfoId, record.getIsvNo())
                    .eq(PayInterfaceConfig::getState, CS.YES)
                    .eq(PayInterfaceConfig::getIfCode, record.getIfCode())
            );
            if (isvPayInterfaceConfig != null && StringUtils.isNotBlank(isvPayInterfaceConfig.getDivisionParams())) {
                DivisionParams divisionParams = JSONObject.parseObject(isvPayInterfaceConfig.getDivisionParams(), DivisionParams.class);
                // 指定配置为不退分账手续费，那么不执行退分账手续费
                if (divisionParams != null && divisionParams.getDivisionRefundFeeRule() != null && divisionParams.getDivisionRefundFeeRule() == CS.NO) {
                    isRefundFee = false;
                }
            }
        }

        // 如果退分账手续费
        if (isRefundFee) {
            PaywayFee paywayFee;
            // 含分账手续费，取分账手续费费率计算
            if(record.getMchDivisionFeeAmount() != null && record.getMchDivisionFeeAmount().compareTo(BigDecimal.ZERO) > 0){
                String orderInfoWayCode = CS.PAY_WAY_CODE.ORDER_DIVISION;  // 默认订单分账类型
                Byte calType = OrderProfitSettRecord.CAL_TYPE_DIV_DIVISION;
                if(PayOrderDivisionRecord.WAY_BALANCE.equals(record.getDivisionWay())){ // 余额分账类型
                    orderInfoWayCode = CS.PAY_WAY_CODE.BALANCE_DIVISION;
                    calType = OrderProfitSettRecord.CAL_TYPE_DIV_ORDER_DIVISION;
                }

                // 重写支付类型
                refundBeforePayOrder.setWayCode(orderInfoWayCode);
                paywayFee = orderProfitSettRecordService.findByPayOrderMchProfit(refundBeforePayOrder, calType);
            }else {
                // 不含分账手续费，以查询方式进行
                paywayFee = orderProfitSettRecordService.findByPayOrderMchProfit(refundBeforePayOrder, null);
            }
            MutablePair<String, BigDecimal> feeAndSnapshotFee = paywayFee.calFeeAndSnapshot(calDivisionAmount);
            refundRecord.setDivisionRefundFeeAmount(record.getMchDivisionFeeAmount().longValue() - feeAndSnapshotFee.right.longValue());
        }

        return refundRecord;
    }

}
