package com.jeequan.jeepay.core.model.applyment;

import lombok.Data;

@Data
public class SxypayApplymentInfo extends ApplymentBasicInfo{


    /** 法人电话号 **/
    protected String legalPersonPhone;
    /** 法人职业 **/
    protected String profession;
    /** 证书类型 **/
    protected String cerType;
    /** 营业面积 A:500平米以上 B:200-500平米（含） C:200平米以下 商户类型不为自然人时必传 **/
    protected String sellingArea;
    /** 公司员工规模 A:100人以上 B:50-100人（含） C:50人以下 商户类型不为自然人时必传 **/
    protected String staffSize;
    /** 交易场景说明 WEBSITE 网站 APP APP WECHAT_APPLET 公众号/小程序/生活号 可多选，多选时参数用英文半角逗号隔开，商户类型不为自然人或被分账方时必传**/
    protected String tradingScenarios;
    /** 公众号/小程序/生活号名称 **/
    protected String wechatAppletName;
    /** 公众号/小程序/生活号业务流程图 **/
    protected String wechatAppletPath;
    /** 其他资质图 **/
    protected String otherQualification;
    /** 客服电话 **/
    protected String servicePhone;
    /** 银行预留手机号 **/
    protected String reservedPhoneNo;
    /** 备注 **/
    protected String remark;
    /** 【微信实名认证】 小微经营类型  MICRO_TYPE_STORE 门店场所 MICRO_TYPE_MOBILE 流动经营/便民服务 MICRO_TYPE_ONLINE 线上商品/服务交易*/
    protected String microBizType;

    /**
     * 商户类型
     * @return
     */
    public String getSxyMerchantType() {
        // 1-个人, 2-个体工商户, 3-企业, 4-党政、机关及事业单位, 5-其他组织, 6-个人卖家, 7-事业单位, 8-社会组织
        if (this.merchantType == 1) {   // 个人
            return "NATURAL_PERSON";
        }else if (this.merchantType == 2) { // 个体工商
            return "INDIVIDUAL_BUSINESS";
        }else if (this.merchantType == 3) { // 企业法人
            return "ENTERPRISE_LEGAL_PERSON";
        }else if (this.merchantType == 4) { // 政府机关
            return "GOVERNMENT_AGENCIES";
        }else if (this.merchantType == 5) { // 其他
            return "OTHERS";
        }else if (this.merchantType == 7) { // 事业单位
            return "PUBLIC_INSTITUTIONS";
        }else if (this.merchantType == 8) { // 社会团体
            return "SOCIAL_ORGANIZATION";
        }
        return null;
    }

    /** 支付宝小微经营类型 **/
    public String getAliMicroBizType() {
        if ("MICRO_TYPE_STORE".equals(this.microBizType) || "MICRO_TYPE_ONLINE".equals(this.microBizType)) {
            return "STORE"; // 线上商品/服务交易----门店场所
        }else {
            return "STALL"; // 流动经营/便民服务----流动经营
        }
    }

}
