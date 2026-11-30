/**
 * cljpay.com
 * Copyright (C) 2015-2023 All Rights Reserved.
 */
package com.jeequan.jeepay.thirdparty.service.zw.model.request;

import lombok.Data;

/**
 * 云打印+语音播报
 *
 * @author yangjun
 * @version PrintRequest.java, v 0.1 2023-02-20 13:49 yangjun
 */
@Data
public class PrintRequest {

    /**
     * 消息唯一ID，推荐使用UUID
     */
    private String index;

    /**
     * 设备SN
     */
    private String sn;

    /**
     * 代理商的 token, 预先通过安全渠道分配，使得代理商对该 SN 有操作权限
     */
    private String token;

    /**
     * 交易单号/商户单号/交易流水号
     */
    private String trace_no;

    /**
     * 消息内容
     */
    private PrintContextRequest context;

}