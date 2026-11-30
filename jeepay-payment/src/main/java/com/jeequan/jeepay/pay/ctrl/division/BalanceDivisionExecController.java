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

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.division.CustomerDivisionReceiver;
import com.jeequan.jeepay.core.model.rqrs.division.BalanceDivisionExecRQ;
import com.jeequan.jeepay.core.model.rqrs.division.BalanceDivisionExecRS;
import com.jeequan.jeepay.core.model.rqrs.division.BalanceDivisionQueryRQ;
import com.jeequan.jeepay.core.model.rqrs.division.BalanceDivisionQueryRS;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.db.entity.PayOrderDivisionRecord;
import com.jeequan.jeepay.pay.ctrl.ApiController;
import com.jeequan.jeepay.pay.service.PayOrderDivisionProcessService;
import com.jeequan.jeepay.pay.util.ApiResKit;
import com.jeequan.jeepay.service.impl.DivisionReceiverService;
import com.jeequan.jeepay.service.impl.PayInterfaceConfigService;
import com.jeequan.jeepay.service.impl.PayOrderDivisionRecordService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 发起余额分账请求
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2025/1/13 8:01
 */
@Slf4j
@RestController
public class BalanceDivisionExecController extends ApiController {

    @Autowired private IConfigContextQueryService configContextQueryService;
    @Autowired private DivisionReceiverService divisionReceiverService;
    @Autowired private PayOrderDivisionProcessService payOrderDivisionProcessService;
    @Autowired private PayOrderDivisionRecordService payOrderDivisionRecordService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;

    /** 发起余额分账 **/
    @MethodLog(remark = "发起余额分账API")
    @PostMapping("/api/division/balance/exec")
    public ApiRes balance(){

        //获取参数 & 验签
        BalanceDivisionExecRQ bizRQ = getRQByWithMchSign(BalanceDivisionExecRQ.class);

        try {
            // 商户配置信息
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(bizRQ.getMchNo(), bizRQ.getAppId());
            if(mchAppConfigContext == null){
                throw new BizException("获取商户应用信息失败");
            }

            // 校验商户分账单号
            if(payOrderDivisionRecordService.count(PayOrderDivisionRecord.gw()
                    .eq(PayOrderDivisionRecord::getMchNo, mchAppConfigContext.getMchNo())
                    .eq(PayOrderDivisionRecord::getMchDivisionNo, bizRQ.getMchDivisionNo())) > 0){
                throw new BizException("商户分账单号["+bizRQ.getMchDivisionNo()+"]已存在");
            }

            // 获取子商户号
            String[] channelMchNo = payInterfaceConfigService.getChannelMchNo(mchAppConfigContext, bizRQ.getIfCode());

            // 验证账号是否合法
            List<CustomerDivisionReceiver> receiverList = divisionReceiverService.checkReceivers(bizRQ.getAppId(), bizRQ.getIfCode(), null,
                    bizRQ.getReceivers(), null, channelMchNo[1]);
            if (CollUtil.isEmpty(receiverList)) {
                throw new BizException("分账接收方账号列表不能为空");
            }

            //处理分账请求
            ChannelRetMsg channelRetMsg = payOrderDivisionProcessService.processBalanceDivision(bizRQ, receiverList, null);

            BalanceDivisionExecRS bizRS = new BalanceDivisionExecRS();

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
            bizRS.setMchDivisionNo(bizRQ.getMchDivisionNo());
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
    @PostMapping("/api/division/balance/query")
    public ApiRes query(){

        //获取参数 & 验签
        BalanceDivisionQueryRQ bizRQ = getRQByWithMchSign(BalanceDivisionQueryRQ.class);

        try {
            if(StringUtils.isAllEmpty(bizRQ.getMchDivisionNo(), bizRQ.getBatchOrderId())){
                throw new BizException("mchOrderNo和batchOrderId不能同时为空");
            }

            // 商户配置信息
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(bizRQ.getMchNo(), bizRQ.getAppId());
            if(mchAppConfigContext == null){
                throw new BizException("获取商户应用信息失败");
            }

            List<PayOrderDivisionRecord> result = payOrderDivisionRecordService.list(PayOrderDivisionRecord.gw()
                    .select(PayOrderDivisionRecord::getRecordId, PayOrderDivisionRecord::getBatchOrderId, PayOrderDivisionRecord::getChannelBatchOrderId, PayOrderDivisionRecord::getState, PayOrderDivisionRecord::getMchDivisionNo,
                            PayOrderDivisionRecord::getReceiverId, PayOrderDivisionRecord::getReceiverAlias, PayOrderDivisionRecord::getAccType
                            , PayOrderDivisionRecord::getAccNo, PayOrderDivisionRecord::getAccName, PayOrderDivisionRecord::getCalDivisionAmount)
                    .eq(com.jeequan.jeepay.core.entity.PayOrderDivisionRecord::getMchNo, bizRQ.getMchNo())
                    .eq(StringUtils.isNotBlank(bizRQ.getMchDivisionNo()), PayOrderDivisionRecord::getMchDivisionNo, bizRQ.getMchDivisionNo())
                    .eq(StringUtils.isNotBlank(bizRQ.getBatchOrderId()), PayOrderDivisionRecord::getBatchOrderId, bizRQ.getBatchOrderId())
                    .eq(bizRQ.getReceiverId() != null, PayOrderDivisionRecord::getReceiverId, bizRQ.getReceiverId())
            );
            if(CollUtil.isEmpty(result)){
                throw new BizException("查询结果为空");
            }

            BalanceDivisionQueryRS bizRS = new BalanceDivisionQueryRS();

            bizRS.setBatchOrderId(result.get(0).getBatchOrderId());
            bizRS.setMchDivisionNo(result.get(0).getMchDivisionNo());
            bizRS.setChannelBatchOrderId(result.get(0).getChannelBatchOrderId());
            bizRS.setRecords(JSONObject.toJSONString(result));

            return ApiResKit.okWithSign(bizRS, mchAppConfigContext.getMchApp(), bizRQ.getSignType(), bizRQ);

        }  catch (BizException e) {
            return ApiRes.customFail(e.getMessage());

        } catch (Exception e) {
            log.error("系统异常：{}", bizRQ, e);
            return ApiRes.customFail("系统异常");
        }
    }


}
