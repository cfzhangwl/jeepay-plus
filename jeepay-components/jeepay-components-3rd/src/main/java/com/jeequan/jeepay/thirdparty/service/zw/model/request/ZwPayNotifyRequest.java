/**
 * cljpay.com
 * Copyright (C) 2015-2023 All Rights Reserved.
 */
package com.jeequan.jeepay.thirdparty.service.zw.model.request;

import lombok.Data;

/**
 * @author yangjun
 * @version ZwPayNotifyRequest.java, v 0.1 2023-02-20 14:41 yangjun
 */
@Data
public class ZwPayNotifyRequest {

    /**
     * 交易结果
     * 0-交易成功
     * 1-交易失败
     * 2-正在交易
     */
    private String code;

    /**
     * 错误信息
     */
    private String message;

    /**
     * 云音箱/云打印sn
     */
    private String sn;

    /**
     * 代理商的 token, 预先通过安全渠道分配，使得代理商对该sn 有操作权限
     */
    private String token;

    /**
     * 唯一交易序号
     * 必须与请求交易的uuid相同
     */
    private String uuid;

    /**
     * 支付小票打印内容，内容与3.1.2中的pd报文结构一致
     */
    private String bill;
}