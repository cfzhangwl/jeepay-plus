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
package com.jeequan.jeepay.thirdparty.channel;


import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.entity.*;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.paychannel.IDivisionService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.cashout.CashoutRetMsg;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.division.DivisionAccountBalanceQueryRes;
import com.jeequan.jeepay.core.model.rqrs.division.DivisionReceiverSettleUpdateRQ;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.model.rqrs.refund.RefundOrderRQ;
import com.jeequan.jeepay.service.impl.SysConfigService;
import com.jeequan.jeepay.thirdparty.service.ConfigContextQueryService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashMap;
import java.util.List;

/**
* abstract 分账实现
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/6/13 11:09
*/
public abstract class AbstractDivisionService implements IDivisionService {

    @Autowired protected SysConfigService sysConfigService;
    @Autowired protected ConfigContextQueryService configContextQueryService;

    protected String getPaySiteUrl() {
        return sysConfigService.getDBApplicationConfig().getPaySiteUrl();
    }

    /** 分账回调地址 **/
    protected String getNotifyUrl(){
        return getPaySiteUrl() + "/api/divisionRecordChannelNotify/" + getIfCode();
    }
    /** 分账接收方绑定结果通知地址 **/
    protected String getReceiverBindNotifyUrl(){
        return getPaySiteUrl() + "/api/divisionReceiverBindNotify/" + getIfCode();
    }
    /** 分账接收方绑定结果通知地址 **/
    protected String getReceiverBindNotifyUrl(String applyNo){
        return getPaySiteUrl() + "/api/divisionReceiverBindNotify/" + getIfCode() + "/" + applyNo;
    }
    /** 账户提现的回调地址 **/
    protected String getAccountCashoutNotifyUrl(){
        return getPaySiteUrl() + "/api/channel/cashout/notify/" + getIfCode();
    }

    protected String getAccountCashoutNotifyUrl(String rid){
        return getPaySiteUrl() + "/api/channel/cashout/notify/" + getIfCode() + "/" + rid;
    }

    @Override
    public String getIfCode(MchDivisionReceiver mchDivisionReceiver) {
        return mchDivisionReceiver.getIfCode();
    }

    @Override
    public String getIfCode(PayOrder payOrder) {
        return payOrder.getIfCode();
    }

    @Override
    public String getIfCode(PayOrderDivisionRecord payOrderDivisionRecord) {
        return payOrderDivisionRecord.getIfCode();
    }

    @Override
    public ChannelRetMsg settleUpdate(DivisionReceiverSettleUpdateRQ bizRQ, MchDivisionReceiver mchDivisionReceiver, MchAppConfigContext mchAppConfigContext) {
        throw new BizException("接口不支持");
    }

    @Override
    public boolean allowRefundDivision(RefundOrderRQ rq, RefundOrder refundOrder) {

        String channelBizDataStr = null;
        if(rq != null){
            channelBizDataStr = rq.getChannelBizData();
        }else if (refundOrder != null){
            channelBizDataStr = refundOrder.getChannelBizData();
        }

        if(StringUtils.isBlank(channelBizDataStr)){
            return true; // 默认支持退款退分, 原逻辑
        }

        try {
            JSONObject channelBizData = JSONObject.parseObject(channelBizDataStr);
            if(channelBizData == null || channelBizData.getString("isConfirmNotRefundDivision") == null){
                return true; // 默认支持退款退分, 原逻辑
            }

            // 明确退款不退分
            if("NOT_REFUND_DIV".equalsIgnoreCase(channelBizData.getString("isConfirmNotRefundDivision"))) {
                return false;
            }

        } catch (Exception e) {
        }

        return true;
    }

    @Override
    public boolean divisionRefundIsOrderRefundAfterProc() {
        return false; // 默认分账业务前发起退分处理。
    }

    /** 余额分账 **/
    public ChannelRetMsg balanceDivision(List<PayOrderDivisionRecord> recordList2, MchAppConfigContext mchAppConfigContext) {
        throw new BizException("接口不支持");
    }

    @Override
    public HashMap<Long, ChannelRetMsg> queryDivision(PayOrder payOrder, List<? extends PayOrderDivisionRecord> recordList, MchAppConfigContext mchAppConfigContext){
        throw new BizException("接口不支持");
    }

    @Override
    public ChannelRetMsg divisionRefund(PayOrderDivisionRecord payOrderDivisionRecord, PayOrderDivisionRefundRecord payOrderDivisionRefundRecord, RefundOrder refundOrder, PayOrder payOrder, MchAppConfigContext mchAppConfigContext) {
        throw new BizException("接口不支持");
    }

    @Override
    public ChannelRetMsg balanceDivisionRefund(PayOrderDivisionRefundRecord divRefundRecord, PayOrderDivisionRecord payOrderDivisionRecord, MchAppConfigContext mchAppConfigContext) {
        throw new BizException("接口不支持");
    }

    @Override
    public     ChannelRetMsg queryDivisionRefund(PayOrderDivisionRecord payOrderDivisionRecord, PayOrderDivisionRefundRecord divRefundRecord, MchAppConfigContext mchAppConfigContext) {
        throw new BizException("接口不支持");
    }

    /**  可提现余额，分账接收方账户余额 **/
    @Override
    public DivisionAccountBalanceQueryRes queryBalanceAmount(MchDivisionReceiver mchDivisionReceiver, MchAppConfigContext mchAppConfigContext) {
        throw new BizException("接口不支持");
    }

    @Override
    public ChannelRetMsg cashout(ChannelAccountCashoutRecord cashoutRecord, MchDivisionReceiver mchDivisionReceiver, Long amount, MchAppConfigContext mchAppConfigContext) {
        throw new BizException("接口不支持");
    }

    @Override
    public CashoutRetMsg cashoutQuery(ChannelAccountCashoutRecord cashoutRecord, MchAppConfigContext mchAppConfigContext, String ifCode) {
        throw new BizException("接口不支持");
    }

    @Override
    public ChannelRetMsg divisionFinishAfterDivision(PayOrder payOrder, List<PayOrderDivisionRecord> recordList, MchAppConfigContext mchAppConfigContext) {
        throw new BizException("接口不支持");
    }

    @Override
    public boolean setMchSelfDivisionRecordChannelAccNo(PayOrder payOrder, PayOrderDivisionRecord mchSelfRecord, MchAppConfigContext mchAppConfigContext) {
        return false;
    }

    @Override
    public Object receiverOperate(String method, MchDivisionReceiver mchDivisionReceiver, MchAppConfigContext mchAppConfigContext, JSONObject reqParams) {
        return null;
    }

    @Override
    public ApiRes settleBillQuery(MchDivisionReceiver mchDivisionReceiver, MchAppConfigContext mchAppConfigContext, JSONObject reqParams) {
        return null;
    }

    /**
     * 查询分账接收方银行账户信息
     */
    @Override
    public ApiRes queryBankCardsInfo(MchDivisionReceiver mchDivisionReceiver, MchAppConfigContext mchAppConfigContext) {
        return null;
    }
}
