package com.jeequan.jeepay.core.model.applyment;

import com.jeequan.jeepay.core.entity.MchApplyment;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;

@Data
public class JlpayApplymentInfo extends ApplymentBasicInfo{
    /** 联系人类型：65：经营者/法人、66：经办人 **/
    private String contactType;

    /** 商户经营范围 **/
    private String businessScope;

    /** 经营者/法人手机号码  用于接收商户对账后台账号密码、收单电子协议签约链接验证码等相关重要信息 **/
    private String legalPersonPhone;

    /** 结算关系: 当结算类型为03和04时，需要填写授权人与被授权人之间的关系。01：股东/雇佣  02：总分公司  03：母子公司  09：其它 **/
    private String settleRelation;

    /** 结算关系详情: 当结算关系为09时必填，填写授权人与被授权人之间的具体关系。 **/
    private String settleRelationDetail;

    /** 开户支行编号 **/
    private String bankBranchId;

    /** 商户经营范围 **/
    private String scopeArea;

    /** 入网手机号 **/
    private String mchLoginPhone;

    /** 协议类型 0:线下纸质协议；1:线上电子协议，不传值默认为纸质协议 **/
    private String accessType;

    /** 银行预留手机号 **/
    private String prePhone;

    /** 结算卡总行银行代码 **/
    private String bankCodeAndName;

    /** 结算类型 **/
    private String settleModel;

    /** 产品类型
     * 01：扫码商户：适用于码牌类商户，支持微信/支付宝/银联二维码交易
     * 02：标准商户：适用于POS类商户，支持银行卡+微信/支付宝/银联二维码交易
     * 03：场景商户：特定准入商户标准,以人工申请结果为准
     * 04：SaaS商户：适用于SaaS类商户，即使用saas软件进行收款的商户，支持微信/支付宝/银联二维码/银行卡交易。说明：仅执照商户支持银行卡交易，小微商户不支持。
     * 建议saas类服务商商户入网请选择“04”，当选择“03”时需要在“场景编号”字段上传对应的场景编号，场景编号与对应的业务员获取，
     * **/
    private String productType;

    /** 小微辅助证明材料 **/
    private String fzzm1;
    private String fzzm2;
    private String fzzm3;
    private String fzzm4;
    private String fzzm5;

    /** 特殊行业许可证 **/
    private String tshyxkz;

    /** 协议签名照片 **/
    private String wxxyqm;

    /** 纸质协议 **/
    private String zzxy1;
    private String zzxy2;
    private String zzxy3;
    private String zzxy4;

    /** 结算人营业执照照片 **/
    private String settLicenseImg;

    /** 结算人授权委托书 **/
    private String authorizationPic;

    /**
     *  1:营业执照商户；
     *  0:小微商户
     */
    public String convertMerchantType(){
        if(this.merchantType == MchApplyment.MERCHANT_TYPE_PERSONAL){
            return "0";
        }else if(this.merchantType == MchApplyment.MERCHANT_TYPE_INDIVIDUAL){
            return "1";
        }else if(this.merchantType == MchApplyment.MERCHANT_TYPE_ENTERPRISE){
            return "1";
        }
        return "0";
    }

    /** mcc转换 **/
    public String convertMcc() {
        if (StringUtils.isNotEmpty(this.mccCode)) {
            String[] code = this.mccCode.split("_");
            return code[1];
        }
        return null;
    }

    /** 开户银行 code 和 name **/
    public String[] convertBankCodeAndName() {
        if (StringUtils.isEmpty(this.bankCodeAndName)) {
            return null;
        } else {
            return this.bankCodeAndName.split("_");
        }
    }

    /** 截止日期转换 **/
    public static String convertDate(String dateStr) {
        if ("长期".equals(dateStr)) {
            return "2099-12-31";
        }
        return dateStr;
    }


    public static String convertRate(BigDecimal rate) {
        return rate == null ? null : String.valueOf(rate.multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP));
    }

}
