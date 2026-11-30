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

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.division.CustomerDivisionReceiver;
import com.jeequan.jeepay.core.model.rqrs.division.*;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.db.entity.PayOrder;
import com.jeequan.jeepay.db.entity.PayOrderDivisionRecord;
import com.jeequan.jeepay.pay.ctrl.ApiController;
import com.jeequan.jeepay.pay.service.PayOrderDivisionProcessService;
import com.jeequan.jeepay.pay.util.ApiResKit;
import com.jeequan.jeepay.service.impl.DivisionReceiverService;
import com.jeequan.jeepay.service.impl.PayOrderDivisionRecordService;
import com.jeequan.jeepay.service.impl.PayOrderService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
* 发起分账请求
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/8/27 8:01
*/
@Slf4j
@RestController
public class PayOrderDivisionExecController extends ApiController {

    @Autowired private IConfigContextQueryService configContextQueryService;
    @Autowired private PayOrderService payOrderService;
    @Autowired private DivisionReceiverService divisionReceiverService;
    @Autowired private PayOrderDivisionProcessService payOrderDivisionProcessService;
    @Autowired private PayOrderDivisionRecordService payOrderDivisionRecordService;

    /** 分账执行 **/
    @MethodLog(remark = "发起订单分账API")
    @PostMapping("/api/division/exec")
    public ApiRes exec(){

        //获取参数 & 验签
        PayOrderDivisionExecRQ bizRQ = getRQByWithMchSign(PayOrderDivisionExecRQ.class);

        try {
            if(StringUtils.isAllEmpty(bizRQ.getMchOrderNo(), bizRQ.getPayOrderId())){
                throw new BizException("mchOrderNo 和 payOrderId不能同时为空");
            }

            PayOrder payOrder = payOrderService.queryMchOrder(bizRQ.getMchNo(), bizRQ.getPayOrderId(), bizRQ.getMchOrderNo());
            if(payOrder == null){
                throw new BizException("订单不存在");
            }
            // 支付订单状态不正确
            if(payOrder.getState() != PayOrder.STATE_SUCCESS){
                throw new BizException("当前支付订单状态不支持分账");
            }
            if(payOrder.getDivisionMode() != PayOrder.DIVISION_MODE_MANUAL && payOrder.getDivisionMode() != PayOrder.DIVISION_MODE_AUTO_TO_MANUAL){
                throw new BizException("当前订单不支持手动分账");
            }

            // 验证账号是否合法
            List<CustomerDivisionReceiver> receiverList = divisionReceiverService.checkReceivers(bizRQ.getAppId(), payOrder.getIfCode(), bizRQ.getTemplateId(),
                    bizRQ.getReceivers(), null, payOrder.getChannelMchNo());

            // 商户配置信息
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(bizRQ.getMchNo(), bizRQ.getAppId());
            if(mchAppConfigContext == null){
                throw new BizException("获取商户应用信息失败");
            }

            //处理分账请求
            ChannelRetMsg channelRetMsg = payOrderDivisionProcessService.processPayOrderDivision(payOrder.getPayOrderId(), receiverList, bizRQ.getAutoFinish(), null, false);

            PayOrderDivisionExecRS bizRS = new PayOrderDivisionExecRS();

            // 确认分账成功
            if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS) {
                bizRS.setState(PayOrderDivisionRecord.STATE_SUCCESS);

            }else if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_FAIL){ //分账失败
                bizRS.setState(PayOrderDivisionRecord.STATE_FAIL);

            }else if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.WAITING){ // 分账中
                bizRS.setState(PayOrderDivisionRecord.STATE_ING);

            }else{  // 其他状态都认为待分账。
                bizRS.setState(PayOrderDivisionRecord.STATE_WAIT);
            }

            bizRS.setBatchOrderId(channelRetMsg.getChannelUserId());
            bizRS.setChannelBatchOrderId(channelRetMsg.getChannelOrderId());
            bizRS.setErrCode(channelRetMsg.getChannelErrCode());
            bizRS.setErrMsg(channelRetMsg.getChannelErrMsg());

            return ApiResKit.okWithSign(bizRS, mchAppConfigContext.getMchApp(), bizRQ.getSignType(), bizRQ);

        }  catch (BizException e) {
            return ApiRes.customFail(e.getMessage());

        } catch (Exception e) {
            log.error("系统异常：{}", bizRQ, e);
            return ApiRes.customFail("系统异常");
        }
    }


    /** 分账查询 **/
    @MethodLog(remark = "查询分账详情API")
    @PostMapping("/api/division/query")
    public ApiRes query(){

        //获取参数 & 验签
        PayOrderDivisionQueryRQ bizRQ = getRQByWithMchSign(PayOrderDivisionQueryRQ.class);

        try {

            if(StringUtils.isAllEmpty(bizRQ.getMchOrderNo(), bizRQ.getPayOrderId())){
                throw new BizException("mchOrderNo 和 payOrderId不能同时为空");
            }

            // 商户配置信息
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(bizRQ.getMchNo(), bizRQ.getAppId());
            if(mchAppConfigContext == null){
                throw new BizException("获取商户应用信息失败");
            }

            PayOrder payOrder = payOrderService.queryMchOrder(bizRQ.getMchNo(), bizRQ.getPayOrderId(), bizRQ.getMchOrderNo());
            if(payOrder == null){
                throw new BizException("订单不存在");
            }

            // 查询结果集
            List<PayOrderDivisionRecord> result = payOrderDivisionRecordService.list(PayOrderDivisionRecord.gw()
                    .select(PayOrderDivisionRecord::getRecordId, PayOrderDivisionRecord::getBatchOrderId, PayOrderDivisionRecord::getChannelBatchOrderId, PayOrderDivisionRecord::getState,
                            PayOrderDivisionRecord::getReceiverId, PayOrderDivisionRecord::getReceiverAlias, PayOrderDivisionRecord::getAccType
                            , PayOrderDivisionRecord::getAccNo, PayOrderDivisionRecord::getAccName, PayOrderDivisionRecord::getDivisionProfit, PayOrderDivisionRecord::getCalDivisionAmount)
                    .eq(PayOrderDivisionRecord::getPayOrderId, payOrder.getPayOrderId()).eq(PayOrderDivisionRecord::getBatchOrderId, bizRQ.getBatchOrderId())
                    .eq(bizRQ.getReceiverId() != null, PayOrderDivisionRecord::getReceiverId, bizRQ.getReceiverId())
            );

            if(result.isEmpty()){
                throw new BizException("查询结果为空");
            }

            PayOrderDivisionQueryRS bizRS = new PayOrderDivisionQueryRS();

            bizRS.setDivisionState(payOrder.getDivisionState());
            bizRS.setBatchOrderId(result.get(0).getBatchOrderId());
            bizRS.setChannelBatchOrderId(result.get(0).getChannelBatchOrderId());
            bizRS.setPayOrderId(result.get(0).getPayOrderId());
            bizRS.setRecords(JSONObject.toJSONString(result));

            return ApiResKit.okWithSign(bizRS, mchAppConfigContext.getMchApp(), bizRQ.getSignType(), bizRQ);

        }  catch (BizException e) {
            return ApiRes.customFail(e.getMessage());

        } catch (Exception e) {
            log.error("系统异常：{}", bizRQ, e);
            return ApiRes.customFail("系统异常");
        }
    }

    /** 分账完结 **/
    @MethodLog(remark = "完结分账API")
    @PostMapping("/api/division/finish")
    public ApiRes finish(){

        //获取参数 & 验签
        PayOrderDivisionFinishRQ bizRQ = getRQByWithMchSign(PayOrderDivisionFinishRQ.class);

        try {
            if(StringUtils.isAllEmpty(bizRQ.getMchOrderNo(), bizRQ.getPayOrderId())){
                throw new BizException("mchOrderNo 和 payOrderId不能同时为空");
            }

            PayOrder payOrder = payOrderService.queryMchOrder(bizRQ.getMchNo(), bizRQ.getPayOrderId(), bizRQ.getMchOrderNo());
            if(payOrder == null){
                throw new BizException("订单不存在");
            }
            if (payOrder.getDivisionMode() != PayOrder.DIVISION_MODE_MANUAL && payOrder.getDivisionMode() != PayOrder.DIVISION_MODE_AUTO_TO_MANUAL) {
                throw new BizException("当前订单模式不允许完结");
            }

            // 商户配置信息
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(bizRQ.getMchNo(), bizRQ.getAppId());
            if(mchAppConfigContext == null){
                throw new BizException("获取商户应用信息失败");
            }

            // 调用上游
            ChannelRetMsg channelRetMsg = payOrderDivisionProcessService.divisionFinish(payOrder.getPayOrderId(), mchAppConfigContext);

            PayOrderDivisionFinishRS bizRS = new PayOrderDivisionFinishRS();

            // 确认完结成功
            if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS) {
                bizRS.setState(PayOrder.DIVISION_FINISH_SUCCESS);

            }else if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_FAIL){ // 已分账完结失败
                bizRS.setState(PayOrder.DIVISION_FINISH_FAIL);

            }else{  // 其他状态都认为分账完结中。
                bizRS.setState(PayOrder.DIVISION_FINISH_ING);
            }

            bizRS.setErrCode(channelRetMsg.getChannelErrCode());
            bizRS.setErrMsg(channelRetMsg.getChannelErrMsg());

            return ApiResKit.okWithSign(bizRS, mchAppConfigContext.getMchApp(), bizRQ.getSignType(), bizRQ);

        }  catch (BizException e) {
            return ApiRes.customFail(e.getMessage());

        } catch (Exception e) {
            log.error("系统异常：{}", bizRQ, e);
            return ApiRes.customFail("系统异常");
        }
    }


}
