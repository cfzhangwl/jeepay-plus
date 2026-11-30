/**
 * cljpay.com
 * Copyright (C) 2015-2022 All Rights Reserved.
 */
package com.jeequan.jeepay.core.model.params.leshuapay;

import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvsubMchParams;
import lombok.Data;

/**
 * @author yangjun
 * @version LeshuapayIsvsubMchParams.java, v 0.1 2022-10-26 17:28 yangjun
 */
@Data
public class LeshuapayIsvsubMchParams extends IsvsubMchParams {

    /**
     * 商户号
     */
    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String merchantId;

    /**
     * 指定支付方式
     * 1：禁止使用信用卡；
     * 0或者不填：不限制
     */
    private String limitPay;

    /**
     * 默认为0
     * 0：d1交易
     * 1：d0交易
     */
    private String t0;

    /**
     * 商户公众号appid
     */
    private String wxSubAppid;

    /**
     * 商户小程序appid
     */
    private String wxSubLiteAppid;
}