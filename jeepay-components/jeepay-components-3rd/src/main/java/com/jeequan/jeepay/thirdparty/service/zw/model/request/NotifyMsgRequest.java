/**
 * cljpay.com
 * Copyright (C) 2015-2023 All Rights Reserved.
 */
package com.jeequan.jeepay.thirdparty.service.zw.model.request;

import lombok.Data;

/**
 * @author yangjun
 * @version NotifyMsgRequest.java, v 0.1 2023-02-20 10:29 yangjun
 */
@Data
public class NotifyMsgRequest {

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
     * 通知消息内容，长度最长128个字节
     */
    private String message;

    /**
     * 交易单号/商户单号/交易流水号
     */
    private String trace_no;

    /**
     * 指音量设置值，范围为 0 到 100	60
     */
    private String vol;

    /**
     * tts语速，速度范围为0-100，默认为65
     */
    private String speed;
}