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
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.ctrls.AbstractCtrl;
import com.jeequan.jeepay.core.entity.MchDivisionReceiver;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.exception.ResponseException;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.DivisionReceiver;
import com.jeequan.jeepay.service.impl.DivisionReceiverService;
import com.jeequan.jeepay.thirdparty.channel.AbstractDivisionReceiverBindNotifyService;
import com.jeequan.jeepay.thirdparty.service.ConfigContextQueryService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Date;

/*
* 分账绑定通知入口Controller
*
* @author yr
* @site https://www.jeequan.com
* @date 2025/06/25 10:35
*/
@Slf4j
@Controller
public class DivisionReceiverBindNotifyController extends AbstractCtrl {

    @Autowired private DivisionReceiverService divisionReceiverService;
    @Autowired private ConfigContextQueryService configContextQueryService;


    /** 异步回调入口
     * 异步通知是加密的场景：由于分账接收人的添加，是先请求上游成功后才存储的绑定记录，所以无法上送分账接收人ID，只能上送申请单号 **/
    @ResponseBody
    @RequestMapping(value= {"/api/divisionReceiverBindNotify/{ifCode}", "/api/divisionReceiverBindNotify/{ifCode}/{applyNo}"})
    public ResponseEntity doNotify(HttpServletRequest request, @PathVariable("ifCode") String ifCode, @PathVariable(value = "applyNo", required = false) String applyNo){

        Long divisionReceiverId = null;
        String logPrefix = "进入[" +ifCode+ "]分账绑定回调";
        log.info("===== {} =====" , logPrefix);
        try {
            // 参数有误
            if(StringUtils.isEmpty(ifCode)){
                return ResponseEntity.badRequest().body("ifCode is empty");
            }

            // 查询绑定通知接口是否存在
            AbstractDivisionReceiverBindNotifyService receiverBindNoticeService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "DivisionReceiverBindNotifyService", AbstractDivisionReceiverBindNotifyService.class);

            // 支付通道接口实现不存在
            if(receiverBindNoticeService == null){
                log.error("{}, interface not exists ", logPrefix);
                return ResponseEntity.badRequest().body("[" + ifCode + "] interface not exists");
            }

            // 解析接收人ID 和 请求参数
            MutablePair<Long, Object> mutablePair = receiverBindNoticeService.parseParams(request, applyNo, ifCode);
            if(mutablePair == null){ // 解析数据失败， 响应已处理
                log.error("{}, mutablePair is null ", logPrefix);
                throw new BizException("解析数据异常！"); //需要实现类自行抛出ResponseException, 不应该在这抛此异常。
            }

            // 解析到分账接收人ID
            divisionReceiverId = mutablePair.left;
            log.info("{}, 解析数据为：divisionReceiverId:{}, params:{}", logPrefix, divisionReceiverId, mutablePair.getRight());

            // 通过 receiverId 查询出分账接收人
            DivisionReceiver divisionReceiver = divisionReceiverService.getById(divisionReceiverId);

            // 接收人不存在
            if(divisionReceiver == null){
                log.error("{}, 待处理分账接收人不存在. divisionReceiverId={} ", logPrefix, divisionReceiverId);
                return receiverBindNoticeService.doNotifyReceiverNotExists(request);
            }

            // 非绑定处理中状态
            if(divisionReceiver.getChannelBindState() != null && divisionReceiver.getChannelBindState() != DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING){
                log.error("{}, 分账接收人状态不是处理中. divisionReceiverId={}, state={}", logPrefix, divisionReceiverId, divisionReceiver.getChannelBindState());
                throw new BizException("分账接收人状态不是处理中！");
            }

            // 查询出商户应用的配置信息
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(divisionReceiver.getMchNo(), divisionReceiver.getAppId());

            // 调起接口的回调判断
            ChannelRetMsg notifyResult = receiverBindNoticeService.doNotify(request, mutablePair.getRight(), divisionReceiver, mchAppConfigContext);

            // 返回null 表明出现异常， 无需处理通知下游等操作。
            if(notifyResult == null || notifyResult.getChannelState() == null || notifyResult.getResponseEntity() == null){
                log.error("{}, 处理回调事件异常  notifyResult data error, notifyResult ={} ",logPrefix, notifyResult);
                throw new BizException("处理回调事件异常！"); //需要实现类自行抛出ResponseException, 不应该在这抛此异常。
            }

            // 更新记录状态
            if(notifyResult.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS) {
                // 明确成功
                divisionReceiverService.update(new LambdaUpdateWrapper<DivisionReceiver>().set(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_SUCCESS)
                        .set(DivisionReceiver::getState, CS.YES).set(DivisionReceiver::getBindSuccessTime, new Date()).eq(DivisionReceiver::getReceiverId, divisionReceiverId)
                        .set(StringUtils.isNotBlank(notifyResult.getChannelAttach()), MchDivisionReceiver::getChannelAccNo, notifyResult.getChannelAttach())
                        .set(notifyResult.getChannelBizData() != null, MchDivisionReceiver::getChannelBindResult, notifyResult.getChannelBizData())
                        .eq(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING));
            }else if(notifyResult.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_FAIL) {
                // 明确失败
                divisionReceiverService.update(new LambdaUpdateWrapper<DivisionReceiver>().set(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_FAIL)
                        .set(DivisionReceiver::getErrMsg, notifyResult.getChannelErrMsg())
                        .set(DivisionReceiver::getErrCode, notifyResult.getChannelErrCode())
                        .set(DivisionReceiver::getState, CS.NO).eq(DivisionReceiver::getReceiverId, divisionReceiverId)
                        .eq(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING));
            } else {
                // 渠道侧channelAttach有变更时，更新
                if ((StringUtils.isNotBlank(notifyResult.getChannelAttach()) && !StringUtils.equals(divisionReceiver.getChannelAccNo(), notifyResult.getChannelAttach()))
                        || (StringUtils.isNotBlank(notifyResult.getChannelErrMsg()) && !StringUtils.equals(divisionReceiver.getErrMsg(), notifyResult.getChannelErrMsg()))) {
                    divisionReceiverService.update(new LambdaUpdateWrapper<DivisionReceiver>()
                            .set(StringUtils.isNotBlank(notifyResult.getChannelAttach()), MchDivisionReceiver::getChannelAccNo, notifyResult.getChannelAttach())
                            .set(StringUtils.isNotBlank(notifyResult.getChannelErrMsg()), MchDivisionReceiver::getErrMsg, notifyResult.getChannelErrMsg())
                            .set(StringUtils.isNotBlank(notifyResult.getChannelErrCode()), MchDivisionReceiver::getErrCode, notifyResult.getChannelErrCode())
                            .set(notifyResult.getChannelBizData() != null, MchDivisionReceiver::getChannelBindResult, notifyResult.getChannelBizData())
                            .eq(DivisionReceiver::getReceiverId, divisionReceiver.getReceiverId())
                            .eq(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING));
                }
            }
            // 响应通知结果
            log.info("===== {}, 通知完成。 divisionReceiverId={}, parseState = {} =====", logPrefix, divisionReceiverId, notifyResult);
            return notifyResult.getResponseEntity();
        } catch (BizException e) {
            log.error("{}, divisionReceiverId={}, BizException", logPrefix, divisionReceiverId, e);
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (ResponseException e) {
            log.error("{}, divisionReceiverId={}, ResponseException", logPrefix, divisionReceiverId, e);
            return e.getResponseEntity();

        } catch (Exception e) {
            log.error("{}, divisionReceiverId={}, 系统异常", logPrefix, divisionReceiverId, e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

}
