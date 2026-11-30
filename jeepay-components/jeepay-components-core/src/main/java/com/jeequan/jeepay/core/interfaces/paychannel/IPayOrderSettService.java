package com.jeequan.jeepay.core.interfaces.paychannel;

import com.jeequan.jeepay.core.entity.PayOrder;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;

/**
 * 项目拆分， 给zft单独加的接口 = =。
 * TODO 需要整改！！！     与渠道sdk打交道一定不要跟DB层打交道。  这里只返回成功，或者异常。 所有的业务全部抛到外层处理。
 * 若业务代码有冗余需要封装一层service或manager ！！
 *
 * **/
public interface IPayOrderSettService {

    public ChannelRetMsg tradeSettleConfirm(PayOrder payOrder, String alipayTradeNo);

}
