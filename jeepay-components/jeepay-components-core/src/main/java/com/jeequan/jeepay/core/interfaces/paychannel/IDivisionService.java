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
package com.jeequan.jeepay.core.interfaces.paychannel;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.entity.*;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.cashout.CashoutRetMsg;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.division.DivisionAccountBalanceQueryRes;
import com.jeequan.jeepay.core.model.rqrs.division.DivisionReceiverSettleUpdateRQ;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.model.rqrs.refund.RefundOrderRQ;

import java.util.HashMap;
import java.util.List;

/**
* 分账接口
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/8/22 08:59
*/
public interface IDivisionService {

    /** 是否需要退款退分
     *
     * 返回 false :  不需要退款退分： 不管事前事后
     * 返回 true: 按照退款退分逻辑处理
     * **/
    boolean allowRefundDivision(RefundOrderRQ rq, RefundOrder refundOrder);

    /** 是否在支付订单退款业务完成后在发起退分业务
     *
     * 返回 false :  先退分 --》 再 退款主订单
     * 返回 true: 先退款主订单，  并且明确退款成功后再退分。 退分模块：  （ 1. 直接响应成功，  2.渠道特殊处理 ）
     * **/
    boolean divisionRefundIsOrderRefundAfterProc();

    /** 获取到接口code **/
    String getIfCode();

    /** 获取实际使用的接口code，新增于克隆接口 **/
    String getIfCode(MchDivisionReceiver mchDivisionReceiver);

    /** 获取实际使用的接口code，新增于克隆接口 **/
    String getIfCode(PayOrder payOrder);

    /** 获取实际使用的接口code，新增于克隆接口 **/
    String getIfCode(PayOrderDivisionRecord payOrderDivisionRecord);

    /** 是否支持该分账 */
    boolean isSupport();

    /** 绑定关系 **/
    ChannelRetMsg bind(MchDivisionReceiver mchDivisionReceiver, MchAppConfigContext mchAppConfigContext);

    /** 绑定结果查询 **/
    ChannelRetMsg bindQuery(MchDivisionReceiver mchDivisionReceiver, MchAppConfigContext mchAppConfigContext);

    /** 修改分账接收方结算信息 **/
    ChannelRetMsg settleUpdate(DivisionReceiverSettleUpdateRQ bizRQ, MchDivisionReceiver mchDivisionReceiver, MchAppConfigContext mchAppConfigContext);

    /** 单次分账 （无需调用完结接口，或自动解冻商户资金)  **/
    ChannelRetMsg singleDivision(PayOrder payOrder, List<PayOrderDivisionRecord> recordList, MchAppConfigContext mchAppConfigContext);

    /** 余额分账 **/
    ChannelRetMsg balanceDivision(List<PayOrderDivisionRecord> recordList2, MchAppConfigContext mchAppConfigContext);

    /** 查询分账结果  **/
    HashMap<Long, ChannelRetMsg> queryDivision(PayOrder payOrder, List<? extends PayOrderDivisionRecord> recordList, MchAppConfigContext mchAppConfigContext);

    /** 分账退回 **/
    ChannelRetMsg divisionRefund(PayOrderDivisionRecord payOrderDivisionRecord, PayOrderDivisionRefundRecord payOrderDivisionRefundRecord, RefundOrder refundOrder, PayOrder payOrder, MchAppConfigContext mchAppConfigContext);

    /** 余额分账退回 **/
    ChannelRetMsg balanceDivisionRefund(PayOrderDivisionRefundRecord divRefundRecord, PayOrderDivisionRecord payOrderDivisionRecord, MchAppConfigContext mchAppConfigContext);

    /** 查询分账回退结果  **/
    ChannelRetMsg queryDivisionRefund(PayOrderDivisionRecord payOrderDivisionRecord, PayOrderDivisionRefundRecord divRefundRecord, MchAppConfigContext mchAppConfigContext);

    /** 查询分账账户余额   可提现余额和不可提现余额 **/
    DivisionAccountBalanceQueryRes queryBalanceAmount(MchDivisionReceiver mchDivisionReceiver, MchAppConfigContext mchAppConfigContext);

    /** 账户提现  **/
    ChannelRetMsg cashout(ChannelAccountCashoutRecord cashoutRecord, MchDivisionReceiver mchDivisionReceiver, Long amount, MchAppConfigContext mchAppConfigContext);

    /** 账户提现查询  **/
    CashoutRetMsg cashoutQuery(ChannelAccountCashoutRecord cashoutRecord, MchAppConfigContext mchAppConfigContext, String ifCode);

    /** 分账完结  **/
    ChannelRetMsg divisionFinishAfterDivision(PayOrder payOrder, List<PayOrderDivisionRecord> recordList, MchAppConfigContext mchAppConfigContext);

    /** 设置商户自身分账记录参数  **/
    boolean setMchSelfDivisionRecordChannelAccNo(PayOrder payOrder, PayOrderDivisionRecord mchSelfRecord, MchAppConfigContext mchAppConfigContext);

    /** 分账接收方 绑定/解绑/查询/变更信息等api接口 **/
    Object receiverOperate(String method, MchDivisionReceiver mchDivisionReceiver, MchAppConfigContext mchAppConfigContext, JSONObject reqParams);

    /** 查询分账接收方结算记录 **/
    ApiRes settleBillQuery(MchDivisionReceiver mchDivisionReceiver, MchAppConfigContext mchAppConfigContext, JSONObject reqParams);

    /** 查询分账接收方结算账户信息 **/
    ApiRes queryBankCardsInfo(MchDivisionReceiver mchDivisionReceiver, MchAppConfigContext mchAppConfigContext);
}
