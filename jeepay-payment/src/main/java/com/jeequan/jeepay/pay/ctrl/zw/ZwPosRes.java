package com.jeequan.jeepay.pay.ctrl.zw;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@Data
@AllArgsConstructor
public class ZwPosRes {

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

    /** 交易金额，以元为单位 **/
    private String trade_amount;

    /** 实际支付金额，以元为单位 **/
    private String pay_amount;

    /** 支付交易时间  YYYYMMDDhhmmss **/
    private String trade_time;

    public static ZwPosRes ing(String uuid, String message) {
        return new ZwPosRes(2, 0, message, uuid, null, null, null, null);
    }

    public static ZwPosRes error(String uuid, String message) {
        return new ZwPosRes(1, 9999, message, uuid, null, null, null, null);
    }

    public static ZwPosRes success(String uuid, String message, String tradeNo, String amount) {
        String refundTime = DateUtil.format(new Date(), DatePattern.PURE_DATETIME_PATTERN);
        return new ZwPosRes(0, 0, message, uuid, tradeNo, amount, amount, refundTime);
    }
}
