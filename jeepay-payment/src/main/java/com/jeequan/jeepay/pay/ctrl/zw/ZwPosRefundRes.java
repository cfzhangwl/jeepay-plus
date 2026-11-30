package com.jeequan.jeepay.pay.ctrl.zw;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.jeequan.jeepay.core.entity.PayOrder;
import com.jeequan.jeepay.core.model.rqrs.refund.RefundOrderRS;
import com.jeequan.jeepay.core.utils.AmountUtil;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class ZwPosRefundRes {

    /** 业务响应码 **/
    private Integer code;

    /** 错误码 **/
    private Integer errcode;

    /** 业务响应信息 **/
    private String message;

    /** 数据对象 **/
    private String uuid;

    /** 支付交易流水号 **/
    private String trade_no;

    /** 退款交易流水号 **/
    private String refund_no;

    /** 实际退款金额 以元为单位**/
    private String refund_amount;

    /** 退款时间 YYYYMMDDhhmmss **/
    private String refund_time;

    public static ZwPosRefundRes error(String uuid, String message) {
        return new ZwPosRefundRes(1, 9999, message, uuid, null, null, null, null);
    }

    public static ZwPosRefundRes success(String uuid, PayOrder payOrder, RefundOrderRS refundOrderRS) {
        String refundAmount = AmountUtil.convertCent2Dollar(refundOrderRS.getRefundAmount());
        String refundTime = DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN);
        return new ZwPosRefundRes(0, 0, "退款成功", uuid, payOrder.getPayOrderId(), refundOrderRS.getRefundOrderId(), refundAmount, refundTime);
    }

}
