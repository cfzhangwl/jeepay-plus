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
import com.alipay.api.domain.AlipayFundAuthOrderVoucherCreateModel;
import com.alipay.api.request.AlipayFundAuthOrderVoucherCreateRequest;
import com.alipay.api.response.AlipayFundAuthOrderVoucherCreateResponse;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.PayOrder;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.AbstractRS;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.model.rqrs.payorder.UnifiedOrderRQ;
import com.jeequan.jeepay.core.model.rqrs.payorder.payway.AliPreQrOrderRQ;
import com.jeequan.jeepay.core.model.rqrs.payorder.payway.AliPreQrOrderRS;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.thirdparty.channel.alipay.AlipayKit;
import com.jeequan.jeepay.thirdparty.channel.alipay.AlipayPaymentService;
import com.jeequan.jeepay.thirdparty.util.ApiResBuilder;
import org.springframework.stereotype.Service;

import java.util.Date;

/*
 * 支付宝 二维码支付 预授权
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2021/6/8 17:20
 */
@Service("alipayPaymentByAliPreQrService") //Service Name需保持全局唯一性
public class AliPreqr extends AlipayPaymentService {

    @Override
    public String preCheck(UnifiedOrderRQ rq, PayOrder payOrder) {
        return null;
    }

    @Override
    public AbstractRS pay(UnifiedOrderRQ rq, PayOrder payOrder, MchAppConfigContext mchAppConfigContext){

        AliPreQrOrderRQ bizRQ = (AliPreQrOrderRQ) rq;

        AlipayFundAuthOrderVoucherCreateRequest req = new AlipayFundAuthOrderVoucherCreateRequest();
        AlipayFundAuthOrderVoucherCreateModel model = new AlipayFundAuthOrderVoucherCreateModel();
        // 付款码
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

        //调起支付宝 （如果异常， 将直接跑出   ChannelException ）
        AlipayFundAuthOrderVoucherCreateResponse alipayResp = configContextQueryService.getAlipayClientWrapper(mchAppConfigContext, payOrder.getIfCode()).execute(req);

        // 构造函数响应数据
        AliPreQrOrderRS res = ApiResBuilder.buildSuccess(AliPreQrOrderRS.class);
        ChannelRetMsg channelRetMsg = new ChannelRetMsg();
        res.setChannelRetMsg(channelRetMsg);

        //放置 响应数据
        channelRetMsg.setChannelAttach(alipayResp.getBody());

        // ↓↓↓↓↓↓ 调起接口成功后业务判断务必谨慎！！ 避免因代码编写bug，导致不能正确返回订单状态信息  ↓↓↓↓↓↓

        if(alipayResp.isSuccess()){ //处理成功

            if(CS.PAY_DATA_TYPE.CODE_IMG_URL.equals(bizRQ.getPayDataType())){ //二维码地址
                res.setCodeImgUrl(sysConfigService.getDBApplicationConfig().genScanImgUrl(alipayResp.getCodeValue()));

            }else{ //默认都为跳转地址方式
                res.setCodeUrl(alipayResp.getCodeValue());
            }

            channelRetMsg.setChannelState(ChannelRetMsg.ChannelState.WAITING);

        }else{  //其他状态, 表示下单失败
            channelRetMsg.setChannelState(ChannelRetMsg.ChannelState.CONFIRM_FAIL);
            channelRetMsg.setChannelErrCode(AlipayKit.appendErrCode(alipayResp.getCode(), alipayResp.getSubCode()));
            channelRetMsg.setChannelErrMsg(AlipayKit.appendErrMsg(alipayResp.getMsg(), alipayResp.getSubMsg()));
        }

        return res;

    }
}
