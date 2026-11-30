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
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.paychannel.IDivisionService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.division.DivisionReceiverChannelBalanceCashoutRQ;
import com.jeequan.jeepay.core.model.rqrs.division.DivisionReceiverChannelBalanceCashoutRS;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SeqKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.ChannelAccountCashoutRecord;
import com.jeequan.jeepay.db.entity.DivisionReceiver;
import com.jeequan.jeepay.pay.ctrl.ApiController;
import com.jeequan.jeepay.pay.util.ApiResKit;
import com.jeequan.jeepay.service.impl.ChannelAccountCashoutRecordService;
import com.jeequan.jeepay.service.impl.DivisionReceiverService;
import com.jeequan.jeepay.service.impl.PayInterfaceConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
* 分账账号 渠道余额提现
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/05/11 10:46
*/
@Slf4j
@RestController
public class MchDivisionReceiverChannelBalanceCashoutController extends ApiController {

    @Autowired private IConfigContextQueryService configContextQueryService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private DivisionReceiverService divisionReceiverService;
    @Autowired private ChannelAccountCashoutRecordService channelAccountCashoutRecordService;

    /** 对分账用户的渠道余额发起提现 **/
    @MethodLog(remark = "对分账用户的渠道余额发起提现API")
    @PostMapping("/api/division/receiver/channelBalanceCashout")
    public ApiRes channelBalanceCashout(){

        //获取参数 & 验签
        DivisionReceiverChannelBalanceCashoutRQ bizRQ = getRQByWithMchSign(DivisionReceiverChannelBalanceCashoutRQ.class);

        // 校验商户单号
        if(channelAccountCashoutRecordService.count(ChannelAccountCashoutRecord.gw().eq(ChannelAccountCashoutRecord::getMchNo, bizRQ.getMchNo()).eq(ChannelAccountCashoutRecord::getMchOrderNo, bizRQ.getMchOrderNo())) > 0){
            throw new BizException("商户单号[" + bizRQ.getMchOrderNo() + "]已存在");
        }
        try {

            DivisionReceiver divisionReceiver = divisionReceiverService.getOne(DivisionReceiver.gw()
                    .eq(DivisionReceiver::getReceiverId, bizRQ.getReceiverId())
                    .eq(DivisionReceiver::getMchNo, bizRQ.getMchNo())
            );

            if(divisionReceiver == null){
                throw new BizException("分账用户不存在");
            }

            //检查商户应用是否存在该接口
            String ifCode = divisionReceiver.getIfCode();

            // 商户配置信息
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(bizRQ.getMchNo(), bizRQ.getAppId());
            if(mchAppConfigContext == null){
                throw new BizException("获取商户应用信息失败");
            }

            if(!payInterfaceConfigService.mchAppHasAvailableIfCode(bizRQ.getAppId(), ifCode)){
                throw new BizException("商户应用的支付配置不存在或已关闭");
            }

            //调起上游接口
            IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "DivisionService", IDivisionService.class);
            if(divisionService == null){
                throw new BizException("系统不支持该分账接口");
            }

            // 提现记录入库
            String rid = SeqKit.genCashoutRecordId();
            ChannelAccountCashoutRecord cashoutRecord = channelAccountCashoutRecordService.initRecord(rid, bizRQ.getCashoutAmount(), 0L, mchAppConfigContext.getMchNo(), mchAppConfigContext.getMchInfo().getMchName(),
                    mchAppConfigContext.getAppId(), mchAppConfigContext.getMchInfo().getAgentNo(), mchAppConfigContext.getMchInfo().getIsvNo(), ifCode, divisionReceiver.getChannelAccNo(), null, null, null,
                    bizRQ.getMchOrderNo(), null, null, bizRQ.getRemark(), ChannelAccountCashoutRecord.PAGE_LOCATION_DIVISION);

            ChannelRetMsg retMsg = divisionService.cashout(cashoutRecord, divisionReceiver, bizRQ.getCashoutAmount(), mchAppConfigContext);
            channelAccountCashoutRecordService.processChannelOrderId(retMsg, rid);

            DivisionReceiverChannelBalanceCashoutRS bizRes = DivisionReceiverChannelBalanceCashoutRS.buildByRecord(channelAccountCashoutRecordService.getById(rid));
            if(retMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS || retMsg.getChannelState() == ChannelRetMsg.ChannelState.WAITING){
                bizRes.setState(CS.YES);
            } else{
                bizRes.setState(CS.NO);
                bizRes.setErrCode(retMsg.getChannelErrCode());
                bizRes.setErrMsg(retMsg.getChannelErrMsg());
            }
            bizRes.setReceiverId(divisionReceiver.getReceiverId()); // 分账接收方ID

            return ApiResKit.okWithSign(bizRes, mchAppConfigContext.getMchApp(), bizRQ.getSignType(), bizRQ);

        }  catch (BizException e) {
            return ApiRes.customFail(e.getMessage());

        } catch (Exception e) {
            log.error("系统异常：{}", e);
            return ApiRes.customFail("系统异常");
        }
    }

}
