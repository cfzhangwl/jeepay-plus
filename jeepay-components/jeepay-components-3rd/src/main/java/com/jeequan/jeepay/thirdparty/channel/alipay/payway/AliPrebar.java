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
package com.jeequan.jeepay.thirdparty.channel.alipay.payway;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alipay.api.domain.AlipayFundAuthOrderFreezeModel;
import com.alipay.api.request.AlipayFundAuthOrderFreezeRequest;
import com.alipay.api.response.AlipayFundAuthOrderFreezeResponse;
import com.jeequan.jeepay.core.entity.PayOrder;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.AbstractRS;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.model.rqrs.payorder.UnifiedOrderRQ;
import com.jeequan.jeepay.core.model.rqrs.payorder.payway.AliBarOrderRS;
import com.jeequan.jeepay.core.model.rqrs.payorder.payway.AliPreBarOrderRQ;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.thirdparty.channel.alipay.AlipayKit;
import com.jeequan.jeepay.thirdparty.channel.alipay.AlipayPaymentService;
import com.jeequan.jeepay.thirdparty.util.ApiResBuilder;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Date;

/*
 * 支付宝 条码支付 预授权
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2021/6/8 17:20
 */
@Service("alipayPaymentByAliPreBarService") //Service Name需保持全局唯一性
public class AliPrebar extends AlipayPaymentService {

    @Override
    public String preCheck(UnifiedOrderRQ rq, PayOrder payOrder) {

        AliPreBarOrderRQ bizRQ = (AliPreBarOrderRQ) rq;
        if(StringUtils.isEmpty(bizRQ.getAuthCode())){
            throw new BizException("用户支付条码[authCode]不可为空");
        }

        return null;
    }

    @Override
    public AbstractRS pay(UnifiedOrderRQ rq, PayOrder payOrder, MchAppConfigContext mchAppConfigContext){

        AliPreBarOrderRQ bizRQ = (AliPreBarOrderRQ) rq;

        AlipayFundAuthOrderFreezeRequest req = new AlipayFundAuthOrderFreezeRequest();
        AlipayFundAuthOrderFreezeModel model = new AlipayFundAuthOrderFreezeModel();
        // 付款码
        model.setAuthCode(bizRQ.getAuthCode());
        // 付款码类型 1.条码场景：bar_code 2.刷脸场景：security_code
        model.setAuthCodeType("bar_code");
        // 商户授权资金订单号
        model.setOutOrderNo(payOrder.getPayOrderId());
        // 商户本次资金操作的请求流水号，用于标示请求流水的唯一性 可与out_order_no相同，仅支持字母、数字、下划线
        model.setOutRequestNo(payOrder.getPayOrderId());
        // 订单标题
        model.setOrderTitle(payOrder.getSubject());
        // 冻结金额
        model.setAmount(AmountUtil.convertCent2Dollar(payOrder.getAmount().toString()));
        // 销售产品码 预授权支付产品固定为 PREAUTH_PAY
        model.setProductCode("PREAUTH_PAY");

        long betweenTime = DateUtil.between(new Date(), payOrder.getExpiredTime(), DateUnit.MINUTE);
        model.setTimeoutExpress(betweenTime+"m");  // 订单超时时间
        req.setNotifyUrl(getNotifyUrl()); // 设置异步通知地址
        req.setBizModel(model);

        //统一放置 isv接口必传信息
        AlipayKit.putApiIsvInfo(mchAppConfigContext, req, model, payOrder.getIfCode());

        //调起支付宝 （如果异常， 将直接跑出   ChannelException ）
        AlipayFundAuthOrderFreezeResponse alipayResp = configContextQueryService.getAlipayClientWrapper(mchAppConfigContext, payOrder.getIfCode()).execute(req);

        // 构造函数响应数据
        AliBarOrderRS res = ApiResBuilder.buildSuccess(AliBarOrderRS.class);
        ChannelRetMsg channelRetMsg = new ChannelRetMsg();
        res.setChannelRetMsg(channelRetMsg);

        //放置 响应数据
        channelRetMsg.setChannelAttach(alipayResp.getBody());
        channelRetMsg.setPlatformMchOrderNo(payOrder.getPayOrderId());
        channelRetMsg.setChannelUserId(alipayResp.getPayerUserId()); //渠道用户标识

        // ↓↓↓↓↓↓ 调起接口成功后业务判断务必谨慎！！ 避免因代码编写bug，导致不能正确返回订单状态信息  ↓↓↓↓↓↓

        //当条码重复发起时，支付宝返回的code = 10003, subCode = null [等待用户支付], 此时需要特殊判断 = = 。
        if("10000".equals(alipayResp.getCode()) && alipayResp.isSuccess()){ //支付成功, 更新订单成功 || 等待支付宝的异步回调接口

            channelRetMsg.setChannelState(ChannelRetMsg.ChannelState.WAITING);

            channelRetMsg.setNeedQuery(true);
        }else if("10003".equals(alipayResp.getCode())){ //10003 表示为 处理中, 例如等待用户输入密码

            channelRetMsg.setChannelState(ChannelRetMsg.ChannelState.WAITING);
            channelRetMsg.setNeedQuery(true);
        }else{  //其他状态, 表示下单失败

            channelRetMsg.setChannelState(ChannelRetMsg.ChannelState.CONFIRM_FAIL);
            channelRetMsg.setChannelErrCode(AlipayKit.appendErrCode(alipayResp.getCode(), alipayResp.getSubCode()));
            channelRetMsg.setChannelErrMsg(AlipayKit.appendErrMsg(alipayResp.getMsg(), alipayResp.getSubMsg()));
        }

        return res;

    }
}
