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

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.MchDivisionReceiver;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.paychannel.IDivisionService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.division.DivisionReceiverBindQueryRQ;
import com.jeequan.jeepay.core.model.rqrs.division.DivisionReceiverBindQueryRS;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.DivisionReceiver;
import com.jeequan.jeepay.pay.ctrl.ApiController;
import com.jeequan.jeepay.pay.util.ApiResKit;
import com.jeequan.jeepay.service.impl.DivisionReceiverService;
import com.jeequan.jeepay.service.impl.PayInterfaceConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
* 分账账号绑定结果查询
*
* @author yr
* @site https://www.jeequan.com
* @date 2021/8/25 9:07
*/
@Slf4j
@RestController
public class MchDivisionReceiverBindQueryController extends ApiController {

    @Autowired private IConfigContextQueryService configContextQueryService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private DivisionReceiverService divisionReceiverService;

    /** 分账账号绑定结果查询 **/
    @MethodLog(remark = "查询分账用户绑定结果API")
    @PostMapping("/api/division/receiver/bindQuery")
    public ApiRes bindQuery(){

        //获取参数 & 验签
        DivisionReceiverBindQueryRQ bizRQ = getRQByWithMchSign(DivisionReceiverBindQueryRQ.class);
        if (bizRQ.getReceiverId() == null && StringUtils.isBlank(bizRQ.getMchReceiverId())) {
            throw new BizException("平台分账接收方ID或商户分账用户ID二选一必填");
        }

        try {
            // 商户配置信息
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(bizRQ.getMchNo(), bizRQ.getAppId());
            if(mchAppConfigContext == null){
                throw new BizException("获取商户应用信息失败");
            }

            // 查询分账接收方，优先根据平台分账接收方ID查询，找不到再根据商户分账用户ID查询
            DivisionReceiver receiver = divisionReceiverService.getById(bizRQ.getReceiverId());
            if (receiver == null){
                receiver = divisionReceiverService.selectByMchReceiverId(bizRQ.getMchNo(), bizRQ.getMchReceiverId());

                if (receiver == null) {
                    throw new BizException("分账接收方不存在");
                }
            }

            // 非绑定处理中状态，直接返回结果
            if (receiver.getChannelBindState() != null && receiver.getChannelBindState() != DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING) {
                DivisionReceiverBindQueryRS bizRes = DivisionReceiverBindQueryRS.buildByRecord(receiver);
                bizRes.setBindState(receiver.getChannelBindState());

                if (receiver.getChannelBindState() == DivisionReceiver.CHANNEL_BIND_STATE_FAIL) {
                    bizRes.setErrCode("9999");
                    bizRes.setErrMsg(receiver.getErrMsg()); // 失败原因
                }

                return ApiResKit.okWithSign(bizRes, mchAppConfigContext.getMchApp(), bizRQ.getSignType(), bizRQ);
            }

            // 检查商户应用是否存在该接口
            String ifCode = receiver.getIfCode();

            if(!payInterfaceConfigService.mchAppHasAvailableIfCode(bizRQ.getAppId(), ifCode)){
                throw new BizException("商户应用的支付配置不存在或已关闭");
            }

            // 调起上游接口
            IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "DivisionService", IDivisionService.class);
            if(divisionService == null){
                throw new BizException("系统不支持该分账接口");
            }

            ChannelRetMsg retMsg = divisionService.bindQuery(receiver, mchAppConfigContext);
            String channelBindResult = retMsg.getChannelBizData() != null ? retMsg.getChannelBizData().toJSONString() : null;
            if(retMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS){
                // 明确成功
                divisionReceiverService.update(new LambdaUpdateWrapper<DivisionReceiver>().set(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_SUCCESS)
                        .set(DivisionReceiver::getState, CS.YES).set(DivisionReceiver::getBindSuccessTime, new Date()).eq(DivisionReceiver::getReceiverId, bizRQ.getReceiverId())
                        .set(StringUtils.isNotBlank(retMsg.getChannelAttach()), MchDivisionReceiver::getChannelAccNo, retMsg.getChannelAttach())
                        .set(StringUtils.isNotBlank(channelBindResult), MchDivisionReceiver::getChannelBindResult, channelBindResult)
                        .eq(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING));
            } else if(retMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_FAIL){
                // 明确失败
                divisionReceiverService.update(new LambdaUpdateWrapper<DivisionReceiver>().set(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_FAIL)
                        .set(DivisionReceiver::getErrMsg, retMsg.getChannelErrMsg())
                        .set(DivisionReceiver::getErrCode, retMsg.getChannelErrCode())
                        .set(DivisionReceiver::getState, CS.NO).eq(DivisionReceiver::getReceiverId, bizRQ.getReceiverId())
                        .eq(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING));
            }else if(retMsg.getChannelState() == ChannelRetMsg.ChannelState.WAITING){
                // 渠道侧channelAttach/channelBindResult有变更时，更新
                if ((StringUtils.isNotBlank(retMsg.getChannelAttach()) && !StringUtils.equals(receiver.getChannelAccNo(), retMsg.getChannelAttach()))
                        || (StringUtils.isNotBlank(retMsg.getChannelErrMsg()) && !StringUtils.equals(receiver.getErrMsg(), retMsg.getChannelErrMsg()))
                        || (StringUtils.isNotBlank(channelBindResult) && !StringUtils.equals(receiver.getChannelBindResult(), channelBindResult))) {
                    divisionReceiverService.update(new LambdaUpdateWrapper<DivisionReceiver>()
                            .set(StringUtils.isNotBlank(retMsg.getChannelAttach()), MchDivisionReceiver::getChannelAccNo, retMsg.getChannelAttach())
                            .set(StringUtils.isNotBlank(retMsg.getChannelErrMsg()), MchDivisionReceiver::getErrMsg, retMsg.getChannelErrMsg())
                            .set(StringUtils.isNotBlank(retMsg.getChannelErrCode()), MchDivisionReceiver::getErrCode, retMsg.getChannelErrCode())
                            .set(StringUtils.isNotBlank(channelBindResult), MchDivisionReceiver::getChannelBindResult, channelBindResult)
                            .eq(DivisionReceiver::getReceiverId, receiver.getReceiverId())
                            .eq(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING));
                    // 本次响应返回最新签约链接
                    if (StringUtils.isNotBlank(channelBindResult)) {
                        receiver.setChannelBindResult(channelBindResult);
                    }
                }
            }

            DivisionReceiverBindQueryRS bizRes = DivisionReceiverBindQueryRS.buildByRecord(receiver);

            if(retMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS){
                bizRes.setBindState(CS.YES);
            } else if(retMsg.getChannelState() == ChannelRetMsg.ChannelState.WAITING){
                bizRes.setBindState(DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING);
            }else{
                bizRes.setBindState(CS.NO);
                bizRes.setErrCode(retMsg.getChannelErrCode());
                bizRes.setErrMsg(retMsg.getChannelErrMsg());
            }

            return ApiResKit.okWithSign(bizRes, mchAppConfigContext.getMchApp(), bizRQ.getSignType(), bizRQ);

        }  catch (BizException e) {
            return ApiRes.customFail(e.getMessage());

        } catch (Exception e) {
            log.error("系统异常：{}", e);
            return ApiRes.customFail("系统异常");
        }
    }
}
