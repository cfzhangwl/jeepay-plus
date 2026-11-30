package com.jeequan.jeepay.core.model.applyment;

import lombok.Data;

/***
* 合同签订信息
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/1/21 10:21
*/
@Data
public class ApplymentSignInfo {

    public static final String IMG_TYPE_BASE64 = "base64";
    public static final String IMG_TYPE_IMGURL = "imgUrl";
    public static final String IMG_TYPE_QRCONTENT = "qrContent";

    /** 签约地址 **/
    private String signUrl;

    /** 图片类型 base64、imgUrl、qrContent **/
    private String imgType;

    /** 状态 **/
    private String state;

    /** 原始参数 **/
    private String originData;

    /** 错误信息 **/
    private String errInfo;
}
