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
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.db.entity.PayOrder;
import com.jeequan.jeepay.db.entity.RefundOrder;
import com.jeequan.jeepay.service.mapper.PayOrderMapper;
import com.jeequan.jeepay.service.mapper.RefundOrderMapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.MutableTriple;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Date;

/**
 * <p>
 * 退款订单表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-04-27
 */
@Service
public class RefundOrderService extends ServiceImpl<RefundOrderMapper, RefundOrder> {

    @Autowired private PayOrderMapper payOrderMapper;
    @Autowired private OrderProfitSettRecordService orderProfitSettRecordService;
    @Autowired private MchInfoService mchInfoService;


    /** 查询商户订单 **/
    public RefundOrder queryMchOrder(String mchNo, String mchRefundNo, String refundOrderId){

        if(StringUtils.isNotEmpty(refundOrderId)){
            return getOne(RefundOrder.gw().eq(RefundOrder::getMchNo, mchNo).eq(RefundOrder::getRefundOrderId, refundOrderId));
        }else if(StringUtils.isNotEmpty(mchRefundNo)){
            return getOne(RefundOrder.gw().eq(RefundOrder::getMchNo, mchNo).eq(RefundOrder::getMchRefundNo, mchRefundNo));
        }else{
            return null;
        }
    }


    /** 更新退款单状态  【退款单生成】 --》 【退款中】 **/
    public boolean updateInit2Ing(String refundOrderId, String channelOrderNo){

        RefundOrder updateRecord = new RefundOrder();
        updateRecord.setState(RefundOrder.STATE_ING);
        updateRecord.setChannelOrderNo(channelOrderNo);

        return update(updateRecord, new LambdaUpdateWrapper<RefundOrder>()
                .eq(RefundOrder::getRefundOrderId, refundOrderId).eq(RefundOrder::getState, RefundOrder.STATE_INIT));
    }

    /** 更新退款单状态  【退款中】 --》 【退款成功】 **/
    @Transactional
    public boolean updateIng2Success(String refundOrderId, String channelOrderNo){

        RefundOrder updateRecord = new RefundOrder();
        updateRecord.setState(RefundOrder.STATE_SUCCESS);
        updateRecord.setChannelOrderNo(channelOrderNo);
        updateRecord.setSuccessTime(new Date());

        //1. 更新退款订单表数据
        if(! update(updateRecord, new LambdaUpdateWrapper<RefundOrder>()
                .eq(RefundOrder::getRefundOrderId, refundOrderId).eq(RefundOrder::getState, RefundOrder.STATE_ING))
        ){
            return false;
        }

        //2. 更新订单表数据（更新退款次数,退款状态,如全额退款更新支付状态为已退款）
        RefundOrder refundOrder = getOne(RefundOrder.gw().select(RefundOrder::getPayOrderId, RefundOrder::getRefundAmount).eq(RefundOrder::getRefundOrderId, refundOrderId));
        int updateCount = payOrderMapper.updateRefundAmountAndCount(refundOrder.getPayOrderId(), refundOrder.getRefundAmount());
        if(updateCount <= 0){
            throw new BizException("更新订单数据异常");
        }

        // 全额退款，更新订单分账状态为已完结
        this.updateDivisionFinish(refundOrder.getPayOrderId());

        // 3. 退款退佣  MutableTriple<手续费快照, 商户实际手续费, 本次退还手续费>
        MutableTriple<String, BigDecimal, BigDecimal> calFeeAndSnapshot = orderProfitSettRecordService.insertProfitByRefundOrder(refundOrderId);
        if(calFeeAndSnapshot != null){

            // 更新到订单
            PayOrder updateRateRecord = new PayOrder().setPayOrderId(refundOrder.getPayOrderId()).setMchFeeAmount(calFeeAndSnapshot.middle).setMchFeeRate(calFeeAndSnapshot.left);
            payOrderMapper.updateById(updateRateRecord);

            // 更新到退款订单
            RefundOrder refundOrder2 = new RefundOrder().setRefundOrderId(refundOrderId).setRefundFeeAmount(calFeeAndSnapshot.right);
            this.updateById(refundOrder2);
        }

        return true;
    }


    /** 更新退款单状态  【退款中】 --》 【退款失败】 **/
    @Transactional
    public boolean updateIng2Fail(String refundOrderId, String channelOrderNo, String channelErrCode, String channelErrMsg){

        RefundOrder updateRecord = new RefundOrder();
        updateRecord.setState(RefundOrder.STATE_FAIL);
        updateRecord.setErrCode(channelErrCode);
        updateRecord.setErrMsg(channelErrMsg);
        updateRecord.setChannelOrderNo(channelOrderNo);

        return update(updateRecord, new LambdaUpdateWrapper<RefundOrder>()
                .eq(RefundOrder::getRefundOrderId, refundOrderId).eq(RefundOrder::getState, RefundOrder.STATE_ING));
    }


    /** 更新退款单状态  【退款中】 --》 【退款成功/退款失败】 **/
    @Transactional
    public boolean updateIng2SuccessOrFail(String refundOrderId, Byte updateState, String channelOrderNo, String channelErrCode, String channelErrMsg){

        if(updateState == RefundOrder.STATE_ING){
            return true;
        }else if(updateState == RefundOrder.STATE_SUCCESS){
            return updateIng2Success(refundOrderId, channelOrderNo);
        }else if(updateState == RefundOrder.STATE_FAIL){
            return updateIng2Fail(refundOrderId, channelOrderNo, channelErrCode, channelErrMsg);
        }
        return false;
    }


    /** 更新退款单为 关闭状态 **/
    public Integer updateOrderExpired(){

        RefundOrder refundOrder = new RefundOrder();
        refundOrder.setState(RefundOrder.STATE_CLOSED);

        return baseMapper.update(refundOrder,
                RefundOrder.gw()
                        .in(RefundOrder::getState, Arrays.asList(RefundOrder.STATE_INIT, RefundOrder.STATE_ING))
                        .le(RefundOrder::getExpiredTime, new Date())
        );
    }

    /** 更新退款单状态  【退款关闭】 --》 【退款中】 **/
    public boolean updateClose2Ing(String refundOrderId) {
        RefundOrder refundOrder = new RefundOrder();
        refundOrder.setState(RefundOrder.STATE_CLOSED);

        return update(refundOrder, new LambdaUpdateWrapper<RefundOrder>()
                        .eq(RefundOrder::getRefundOrderId, refundOrderId)
                        .in(RefundOrder::getState, Arrays.asList(RefundOrder.STATE_INIT, RefundOrder.STATE_ING))
                        .le(RefundOrder::getExpiredTime, new Date())
        );
    }


    public IPage<RefundOrder> pageList(IPage iPage, LambdaQueryWrapper<RefundOrder> wrapper, RefundOrder refundOrder, JSONObject paramJSON) {
        wrapper.eq(StringUtils.isNotEmpty(refundOrder.getRefundOrderId()), RefundOrder::getRefundOrderId, refundOrder.getRefundOrderId());
        wrapper.eq(StringUtils.isNotEmpty(refundOrder.getPayOrderId()), RefundOrder::getPayOrderId, refundOrder.getPayOrderId());
        wrapper.eq(StringUtils.isNotEmpty(refundOrder.getChannelPayOrderNo()), RefundOrder::getChannelPayOrderNo, refundOrder.getChannelPayOrderNo());
        wrapper.eq(StringUtils.isNotEmpty(refundOrder.getMchNo()), RefundOrder::getMchNo, refundOrder.getMchNo());
        wrapper.eq(StringUtils.isNotEmpty(refundOrder.getIsvNo()), RefundOrder::getIsvNo, refundOrder.getIsvNo());
        wrapper.eq(refundOrder.getMchType() != null, RefundOrder::getMchType, refundOrder.getMchType());
        wrapper.eq(StringUtils.isNotEmpty(refundOrder.getMchRefundNo()), RefundOrder::getMchRefundNo, refundOrder.getMchRefundNo());
        wrapper.eq(refundOrder.getState() != null, RefundOrder::getState, refundOrder.getState());
        wrapper.eq(StringUtils.isNotEmpty(refundOrder.getAppId()), RefundOrder::getAppId, refundOrder.getAppId());
        wrapper.eq(StringUtils.isNotEmpty(refundOrder.getAgentNo()), RefundOrder::getAgentNo, refundOrder.getAgentNo());
        wrapper.eq(StringUtils.isNotEmpty(refundOrder.getTopAgentNo()), RefundOrder::getTopAgentNo, refundOrder.getTopAgentNo());
        wrapper.like(StringUtils.isNotEmpty(refundOrder.getStoreName()), RefundOrder::getStoreName, refundOrder.getStoreName());
        wrapper.eq(StringUtils.isNotEmpty(refundOrder.getIfCode()), RefundOrder::getIfCode, refundOrder.getIfCode());
        wrapper.eq(refundOrder.getStoreId() != null, RefundOrder::getStoreId, refundOrder.getStoreId());

        // 时间范围条件
        Date[] dateRange = refundOrder.buildQueryDateRange();
        if (dateRange[0] != null) {
            wrapper.ge(RefundOrder::getCreatedAt, dateRange[0]);
        }
        if (dateRange[1] != null) {
            wrapper.le(RefundOrder::getCreatedAt, dateRange[1]);
        }
        // 三合一订单
        if (paramJSON != null && StringUtils.isNotEmpty(paramJSON.getString("unionOrderId"))) {
            wrapper.and(wr -> {
                wr.eq(RefundOrder::getPayOrderId, paramJSON.getString("unionOrderId"))
                        .or().eq(RefundOrder::getRefundOrderId, paramJSON.getString("unionOrderId"))
                        .or().eq(RefundOrder::getChannelPayOrderNo, paramJSON.getString("unionOrderId"))
                        .or().eq(RefundOrder::getMchRefundNo, paramJSON.getString("unionOrderId"));
            });
        }

        // 扩展员仅查询自己的数据
        wrapper.in(refundOrder.extv().getLong("queryEpUserMchList") != null, RefundOrder::getMchNo, mchInfoService.queryEpUserMchList(refundOrder.extv().getLong("queryEpUserMchList")));

        wrapper.orderByDesc(RefundOrder::getCreatedAt);

        return page(iPage, wrapper);
    }

    public void updateDivisionFinish(String payOrderId) {
        try {
            PayOrder payOrder = payOrderMapper.selectById(payOrderId);
            if (payOrder.getState() == PayOrder.STATE_REFUND && payOrder.getDivisionMode() != PayOrder.DIVISION_MODE_FORBID
                    && payOrder.getDivisionState() != PayOrder.DIVISION_FINISH_SUCCESS) {
                PayOrder updateRecord = new PayOrder();
                updateRecord.setPayOrderId(payOrderId);
                updateRecord.setDivisionState(PayOrder.DIVISION_FINISH_SUCCESS);

                payOrderMapper.updateById(updateRecord);
            }
        }catch (Exception e) {
        }
    }
}
