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
package com.jeequan.jeepay.pay.ctrl.division;

import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.entity.PayOrder;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.paychannel.IDivisionService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.division.OrderDivisionRefundQueryRQ;
import com.jeequan.jeepay.core.model.rqrs.division.OrderDivisionRefundQueryRS;
import com.jeequan.jeepay.core.model.rqrs.division.OrderDivisionRefundRQ;
import com.jeequan.jeepay.core.model.rqrs.division.OrderDivisionRefundRS;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SeqKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.PayOrderDivisionRecord;
import com.jeequan.jeepay.db.entity.PayOrderDivisionRefundRecord;
import com.jeequan.jeepay.pay.ctrl.ApiController;
import com.jeequan.jeepay.pay.util.ApiResKit;
import com.jeequan.jeepay.service.impl.PayOrderDivisionRecordService;
import com.jeequan.jeepay.service.impl.PayOrderDivisionRefundRecordService;
import com.jeequan.jeepay.service.impl.PayOrderService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单分账回退请求
 *
 * @author yr
 * @site https://www.jeequan.com
 * @date 2025/11/20 15:01
 */
@Slf4j
@RestController
public class OrderDivisionRefundController extends ApiController {

    @Autowired private PayOrderService payOrderService;
    @Autowired private IConfigContextQueryService configContextQueryService;
    @Autowired private PayOrderDivisionRecordService payOrderDivisionRecordService;
    @Autowired private PayOrderDivisionRefundRecordService payOrderDivisionRefundRecordService;

    /** 余额分账回退 **/
    @MethodLog(remark = "订单分账回退API")
    @PostMapping("/api/division/order/refund")
    public ApiRes refund(){

        //获取参数 & 验签
        OrderDivisionRefundRQ bizRQ = getRQByWithMchSign(OrderDivisionRefundRQ.class);

        try {
            if(StringUtils.isAllEmpty(bizRQ.getBatchOrderId(), bizRQ.getMchDivisionNo())){
                throw new BizException("batchOrderId 和 mchDivisionNo不能同时为空");
            }

            PayOrderDivisionRecord payOrderDivisionRecord = payOrderDivisionRecordService.queryDivisionRecord(bizRQ.getMchNo(),
                    bizRQ.getBatchOrderId(), bizRQ.getMchDivisionNo(), bizRQ.getReceiverId());
            if(payOrderDivisionRecord == null || StringUtils.isBlank(payOrderDivisionRecord.getPayOrderId())){
                throw new BizException("原分账记录不存在");
            }

            if (!PayOrderDivisionRecord.WAY_ORDER.equals(payOrderDivisionRecord.getDivisionWay())) {
                throw new BizException("仅支持订单分账回退");
            }

            PayOrder payOrder = payOrderService.getById(payOrderDivisionRecord.getPayOrderId());
            if(payOrder == null){
                throw new BizException("原分账订单不存在");
            }

            if(payOrderDivisionRecord.getRefundAmount() >= payOrderDivisionRecord.getCalDivisionAmount()){
                throw new BizException("分账已全部回退，本次申请失败");
            }

            if(payOrderDivisionRecord.getState() != PayOrderDivisionRecord.STATE_SUCCESS){
                throw new BizException("仅分账成功状态的订单才可发起回退");
            }

            if(payOrderDivisionRecord.getRefundAmount() + bizRQ.getRefundAmount() > payOrderDivisionRecord.getCalDivisionAmount()){
                throw new BizException("申请的回退金额超出原分账订单可回退余额，请检查");
            }

            if(payOrderDivisionRefundRecordService.count(PayOrderDivisionRefundRecord.gw()
                    .eq(PayOrderDivisionRefundRecord::getDivisionRecordId, payOrderDivisionRecord.getRecordId())
                    .eq(PayOrderDivisionRefundRecord::getState, PayOrderDivisionRefundRecord.STATE_ING)) > 0){
                throw new BizException("原分账订单具有在途回退申请，请稍后再试");
            }

            // 校验商户回退单号
            if(payOrderDivisionRefundRecordService.count(PayOrderDivisionRefundRecord.gw()
                    .eq(PayOrderDivisionRefundRecord::getMchNo, bizRQ.getMchNo())
                    .eq(PayOrderDivisionRefundRecord::getMchRefundNo, bizRQ.getMchRefundNo())) > 0){
                throw new BizException("商户回退单号["+bizRQ.getMchDivisionNo()+"]已存在");
            }

            // 商户配置信息
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(bizRQ.getMchNo(), bizRQ.getAppId());
            if(mchAppConfigContext == null){
                throw new BizException("获取商户应用信息失败");
            }

            // 获取退款接口
            IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(payOrderDivisionRecord.getIfCode()) + "DivisionService", IDivisionService.class);
            if(divisionService == null){
                throw new BizException("当前通道不支持分账回退！");
            }

            // 插入分账回退记录
            PayOrderDivisionRefundRecord divRefundRecord = genAndSaveRecord(bizRQ, payOrderDivisionRecord);

            // 更新状态
            PayOrderDivisionRefundRecord updateRecord = new PayOrderDivisionRefundRecord();
            updateRecord.setDivisionRefundId(divRefundRecord.getDivisionRefundId());

            try {

                // 调用分账回退
                ChannelRetMsg channelRetMsg = divisionService.divisionRefund(payOrderDivisionRecord, divRefundRecord, null, payOrder, mchAppConfigContext);

                // 确认退分成功
                if (channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS) {
                    updateRecord.setState(PayOrderDivisionRefundRecord.STATE_SUCCESS);
                    updateRecord.setChannelOrderNo(channelRetMsg.getChannelOrderId());

                } else if (channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_FAIL) { //分账失败
                    updateRecord.setState(PayOrderDivisionRefundRecord.STATE_FAIL);
                    updateRecord.setChannelOrderNo(channelRetMsg.getChannelOrderId());
                    updateRecord.setErrCode(channelRetMsg.getChannelErrCode());
                    updateRecord.setErrMsg(channelRetMsg.getChannelErrMsg());
                } else {
                    updateRecord.setState(PayOrderDivisionRefundRecord.STATE_ING);
                    updateRecord.setChannelOrderNo(channelRetMsg.getChannelOrderId());
                }

            }catch (Exception e) {
                updateRecord.setState(PayOrderDivisionRefundRecord.STATE_FAIL);
                updateRecord.setErrMsg(e.getMessage());
            }

            // 更新记录状态
            if (PayOrderDivisionRefundRecord.STATE_SUCCESS == updateRecord.getState() || PayOrderDivisionRefundRecord.STATE_FAIL == updateRecord.getState()) {
                payOrderDivisionRefundRecordService.updateRefundRecordAndDivisionRecord(updateRecord,
                        divRefundRecord.getDivisionRecordId(), divRefundRecord.getDivisionRefundAmount());
            }

            PayOrderDivisionRefundRecord dbRecord = payOrderDivisionRefundRecordService.getById(divRefundRecord.getDivisionRefundId());

            // 接口响应
            OrderDivisionRefundRS bizRS = new OrderDivisionRefundRS();
            bizRS.setState(dbRecord.getState());
            bizRS.setBatchOrderId(dbRecord.getDivisionBatchOrderId());
            bizRS.setMchDivisionNo(payOrderDivisionRecord.getMchDivisionNo());
            bizRS.setDivisionRefundId(dbRecord.getDivisionRefundId());
            bizRS.setMchRefundNo(dbRecord.getMchRefundNo());
            bizRS.setChannelOrderNo(dbRecord.getChannelOrderNo());

            return ApiResKit.okWithSign(bizRS, mchAppConfigContext.getMchApp(), bizRQ.getSignType(), bizRQ);

        }  catch (BizException e) {
            return ApiRes.customFail(e.getMessage());

        } catch (Exception e) {
            log.error("系统异常：{}", bizRQ, e);
            return ApiRes.customFail("系统异常");
        }
    }

    private PayOrderDivisionRefundRecord genAndSaveRecord(OrderDivisionRefundRQ bizRQ, PayOrderDivisionRecord payOrderDivisionRecord) {
        PayOrderDivisionRefundRecord refundRecord = new PayOrderDivisionRefundRecord();
        refundRecord.setDivisionRefundId(SeqKit.genRefundOrderId());
        refundRecord.setMchRefundNo(bizRQ.getMchRefundNo());
        refundRecord.setState(PayOrderDivisionRefundRecord.STATE_ING);

        refundRecord.setMchNo(payOrderDivisionRecord.getMchNo());
        refundRecord.setAgentNo(payOrderDivisionRecord.getAgentNo());
        refundRecord.setIsvNo(payOrderDivisionRecord.getIsvNo());
        refundRecord.setAppId(payOrderDivisionRecord.getAppId());
        refundRecord.setMchName(payOrderDivisionRecord.getMchName());
        refundRecord.setMchType(payOrderDivisionRecord.getMchType());
        refundRecord.setIfCode(payOrderDivisionRecord.getIfCode());
        refundRecord.setPayOrderId(payOrderDivisionRecord.getPayOrderId());
        refundRecord.setPayOrderChannelOrderNo(payOrderDivisionRecord.getPayOrderChannelOrderNo());
        refundRecord.setPayOrderAmount(payOrderDivisionRecord.getPayOrderAmount());
        refundRecord.setDivisionWay(payOrderDivisionRecord.getDivisionWay());
        refundRecord.setDivisionRecordId(payOrderDivisionRecord.getRecordId());
        refundRecord.setDivisionBatchOrderId(payOrderDivisionRecord.getBatchOrderId());
        refundRecord.setReceiverId(payOrderDivisionRecord.getReceiverId());
        refundRecord.setReceiverAlias(payOrderDivisionRecord.getReceiverAlias());
        refundRecord.setAccType(payOrderDivisionRecord.getAccType());
        refundRecord.setAccNo(payOrderDivisionRecord.getAccNo());
        refundRecord.setAccName(payOrderDivisionRecord.getAccName());
        refundRecord.setChannelAccNo(payOrderDivisionRecord.getChannelAccNo());
        refundRecord.setRelationType(payOrderDivisionRecord.getRelationType());
        refundRecord.setRelationTypeName(payOrderDivisionRecord.getRelationTypeName());
        refundRecord.setRemark(bizRQ.getRemark());

        refundRecord.setDivisionAmount(payOrderDivisionRecord.getCalDivisionAmount());
        refundRecord.setDivisionProfit(payOrderDivisionRecord.getDivisionProfit());
        refundRecord.setDivisionRefundAmount(bizRQ.getRefundAmount());

        payOrderDivisionRefundRecordService.save(refundRecord);

        return refundRecord;
    }


    /** 分账查询 **/
    @MethodLog(remark = "查询订单分账回退详情API")
    @PostMapping("/api/division/order/refund/query")
    public ApiRes query(){

        //获取参数 & 验签
        OrderDivisionRefundQueryRQ bizRQ = getRQByWithMchSign(OrderDivisionRefundQueryRQ.class);

        try {
            if(StringUtils.isAllEmpty(bizRQ.getMchRefundNo(), bizRQ.getDivisionRefundId())){
                throw new BizException("mchRefundNo 和 divisionRefundId不能同时为空");
            }

            // 商户配置信息
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(bizRQ.getMchNo(), bizRQ.getAppId());
            if(mchAppConfigContext == null){
                throw new BizException("获取商户应用信息失败");
            }

            PayOrderDivisionRefundRecord refundRecord = payOrderDivisionRefundRecordService.getOne(PayOrderDivisionRefundRecord.gw()
                    .select(PayOrderDivisionRefundRecord::getDivisionRefundId, PayOrderDivisionRefundRecord::getDivisionBatchOrderId, PayOrderDivisionRefundRecord::getChannelOrderNo,
                            PayOrderDivisionRefundRecord::getState, PayOrderDivisionRefundRecord::getMchRefundNo, PayOrderDivisionRefundRecord::getDivisionRecordId,
                            PayOrderDivisionRefundRecord::getReceiverId, PayOrderDivisionRefundRecord::getReceiverAlias, PayOrderDivisionRefundRecord::getAccType,
                            PayOrderDivisionRefundRecord::getAccNo, PayOrderDivisionRefundRecord::getAccName, PayOrderDivisionRefundRecord::getDivisionRefundAmount,
                            PayOrderDivisionRefundRecord::getDivisionWay)
                    .eq(PayOrderDivisionRefundRecord::getMchNo, bizRQ.getMchNo())
                    .eq(StringUtils.isNotBlank(bizRQ.getMchRefundNo()), PayOrderDivisionRefundRecord::getMchRefundNo, bizRQ.getMchRefundNo())
                    .eq(StringUtils.isNotBlank(bizRQ.getDivisionRefundId()), PayOrderDivisionRefundRecord::getDivisionRefundId, bizRQ.getDivisionRefundId())
            );
            if(refundRecord == null){
                throw new BizException("查询结果为空");
            }

            if (!PayOrderDivisionRecord.WAY_ORDER.equals(refundRecord.getDivisionWay())) {
                throw new BizException("仅支持订单分账回退查询");
            }

            OrderDivisionRefundQueryRS bizRS = new OrderDivisionRefundQueryRS();

            bizRS.setDivisionRefundId(refundRecord.getDivisionRefundId());
            bizRS.setBatchOrderId(refundRecord.getDivisionBatchOrderId());
            bizRS.setMchRefundNo(refundRecord.getMchRefundNo());
            bizRS.setChannelOrderNo(refundRecord.getChannelOrderNo());
            bizRS.setState(refundRecord.getState());
            bizRS.setRefundAmount(refundRecord.getDivisionRefundAmount());
            bizRS.setRemark(refundRecord.getRemark());
            bizRS.setErrCode(refundRecord.getErrCode());
            bizRS.setErrMsg(refundRecord.getErrMsg());

            return ApiResKit.okWithSign(bizRS, mchAppConfigContext.getMchApp(), bizRQ.getSignType(), bizRQ);

        }  catch (BizException e) {
            return ApiRes.customFail(e.getMessage());

        } catch (Exception e) {
            log.error("系统异常：{}", bizRQ, e);
            return ApiRes.customFail("系统异常");
        }
    }


}
