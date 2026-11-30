/**
 * cljpay.com
 * Copyright (C) 2015-2023 All Rights Reserved.
 */
package com.jeequan.jeepay.thirdparty.service.zw.model.request;

import lombok.Data;

import java.util.List;

/**
 * @author yangjun
 * @version PrintContextRequest.java, v 0.1 2023-02-20 13:50 yangjun
 */
@Data
public class PrintContextRequest {

    /**
     * 音箱播报内容
     */
    private String sc;

    /**
     * 打印内容
     */
    private List<PrintPdRequest> pd;

    /**
     * 打印机打印联数
     * 如果为空，默认打印一联
     */
    private String cn;

    /**
     * 是否标签打印
     * 0-否 1-是。空则默认为 0
     */
    private String lable;

    /**
     * 小票打印logo时的默认logo名称
     */
    private String logo;

    /**
     * 打印完成后进纸行数，不填的话默认为3
     */
    private String feed_num;
}