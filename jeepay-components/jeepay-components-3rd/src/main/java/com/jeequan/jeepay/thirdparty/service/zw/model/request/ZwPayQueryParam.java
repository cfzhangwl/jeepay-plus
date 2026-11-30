/**
 * cljpay.com
 * Copyright (C) 2015-2023 All Rights Reserved.
 */
package com.jeequan.jeepay.thirdparty.service.zw.model.request;

import lombok.Data;

/**
 * @author yangjun
 * @version ZwPayQueryParam.java, v 0.1 2023-02-20 14:33 yangjun
 */
@Data
public class ZwPayQueryParam {

    /**
     * 云音箱/云打印sn
     */
    private String sn;

    /**
     * 商户号
     */
    private String shopid;

    /**
     * 终端号-门店号
     */
    private String termid;

    /**
     * 唯一交易号
     */
    private String uuid;

    /**
     * md5签名
     */
    private String md5;
}