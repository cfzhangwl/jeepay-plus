/**
 * cljpay.com
 * Copyright (C) 2015-2023 All Rights Reserved.
 */
package com.jeequan.jeepay.thirdparty.service.zw.model.response;

import lombok.Data;

/**
 * @author yangjun
 * @version ZwPayQueryResult.java, v 0.1 2023-02-20 14:34 yangjun
 */
@Data
public class ZwPayQueryResult {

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
     * 唯一交易序号
     * 必须与请求交易的uuid相同
     */
    private String uuid;

    /**
     * 支付小票打印内容，内容与3.1.2中的pd报文结构一致
     */
    private String bill;
}