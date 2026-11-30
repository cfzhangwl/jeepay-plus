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
public class ZwPayParam {

    /**
     * 云音箱/云打印sn
     */
    private String sn;

    /**
     * 商户号
     */
    private String shopid;

    /**
     * 终端号
     */
    private String termid;

    /**
     * 支付码
     */
    private String paycode;

    /**
     * 交易金额、以元为单位
     */
    private String amount;

    /**
     * 唯一交易序号
     */
    private String uuid;

    /**
     * 收银小票数据
     * 3.2中bill_upload = 1时上送
     */
    private String bill_data;

    /**
     * md5签名
     */
    private String md5;
}