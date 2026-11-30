/**
 * cljpay.com
 * Copyright (C) 2015-2023 All Rights Reserved.
 */
package com.jeequan.jeepay.thirdparty.service.zw.model.request;

import lombok.Data;

/**
 * 智网支付参数
 *
 * @author yangjun
 * @version ZwPayResponse.java, v 0.1 2023-02-20 14:27 yangjun
 */
@Data
public class ZwRefundParam extends ZwPayParam{


    /**
     * 支付交易流水号
     */
    private String trade_no;

    /**
     * 退款金额、以元为单位
     */
    private String trade_amount;

    /**
     * 交易时间
     * YYYYMMDDhhmmss
     */
    private String trade_time;

}