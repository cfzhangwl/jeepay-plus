package com.jeequan.jeepay.core.model.applyment;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.MchApplyment;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;

import java.math.BigDecimal;
import java.util.List;

@Data
public class FlmpayApplymentInfo extends ApplymentBasicInfo{

    /** 拓展人 */
    private String backup5;
    /** 工商注册详细地址 */
    private String businessDetailedAddress;
    /** 省市县编码 (包含省市县三级编码) **/
    protected JSONArray businessAreaCode;
    /** 工商注册地址-国标区(县) */
    private String businessGbAreaCd;
    /** 工商注册地址-国标市 */
    private String businessGbCityCd;
    /** 工商注册地址-国标省 */
    private String businessGbProvCd;
    /** 营业执照有效期-起始日期 */
    private String businessLicenseBegin;
    /** 营业执照有效期-结束日期 */
    private String businessLicenseEnd;
    /** 营业执照有效期长短期标识 0-非长期 1-长期 */
    private String businessLicenseFlag;
    /** 营业执照 */
    private String businessLicenseImg;
    /** 营业执照号 */
    private String businessLicenseNo;
    /** 工商注册名称 */
    private String businessRegisterName;
    /** 法人证件有效日期-起始 */
    private String certificateBegin;
    /** 法人证件有效日期-结束 */
    private String certificateEnd;
    /** 法人身份证人像面 */
    private String certificateFacePhoto;
    /** 法人证件有效日期标识 0-非长期 1-长期 */
    private String certificateFlag;
    /** 法人姓名 */
    private String certificateName;
    /** 法人身份证号码 */
    private String certificateNo;
    /** 法人身份证国徽面 */
    private String certificateReverseSide;
    /** 法人证件类型 */
    private String certificateType;
    /** 法人手机号 */
    private String corporateMobile;
    /** 经营详细地址	 */
    private String detailedAddress;
    /** 发展人 */
    private String developPerson;
    /** 所属机构	*/
    private String ext1;
    /** 商户营业时间-开始时间	*/
    private String merchantsBusinessBegin;
    /** 商户营业时间-结束时间	*/
    private String merchantsBusinessEnd;
    /** 商户经营类目(MCC)	*/
    private String merchantsBusinessMCC;
    /** 商户证书	*/
    private String merchantsCertificate;
    /** 商户证书类型	*/
    private String merchantsCertificateType;
    /** 省市县编码 (包含省市县三级编码) **/
    protected JSONArray mchAreaCode;
    /** 装机地址编码 (包含省市县三级编码) 实际应用只取到市 **/
    protected JSONArray ucAreaCode;
    /** 商户经营地址-扫码区(县)	*/
    private String merchantsGbAreaCd;
    /** 商户经营地址-扫码市	*/
    private String merchantsGbCityCd;
    /** 商户经营地址-扫码省	*/
    private String merchantsGbProvCd;
    /** 商户自建网站 0-否 1-是 	*/
    private String merchantsSelfWebsite;
    /** 网站地址 */
    private String websiteAddress;
    /** 网站公安备案号 */
    private String websiteRecordsNumber;
    /** 商户类型 0-个体户 1-企业 2-小微  默认企业 */
    private String merchantsType;
    /** 股东证件有效日期标识 1-长期 0-非长期 */
    private String shareCertificateFlag;
    /** 商户简称 */
    private String shopName;
    /** 临时商户号  生成规则， yyMMddhhmmss+3位随机数 */
    private String tmpMerNo;
    /** 交易卡类型: 0全部 1借记卡 2贷记卡 */
    private String upAcCd;
    /** 合作银行子银行code */
    private String workBank;
    /** 股东数量 */
    private String shareNumber;
    /** 是否录入股东信息 */
    private String shareholderFlag;
    /** 国籍 目前默认填：中国 */
    private String nationalCode = "中国";
    /** 职业类型 */
    private String careerTypeCode;
    /** 工作单位 */
    private String workUnitCode;
    /** 股东 json集合转字符串 */
    private String shareTerminalListStr;
    /** 卡号 */
    private String accountCardNo;

    /** 账户名称 */
    private String accountName;

    /** 非法人身份证号 */
    private String noPersonCertificateNo;

    /** 开户行code */
    private String cartBankCode;

    /** 开户行name */
    private String cartBankName;

    /** 支行code */
    private String openingBankCode;

    /** 支行名称 */
    private String openingBankName;

    /** 法人身份证号码 */
    private String personCertificateNo;

    /** 是否法人结算 0-是 1-否 */
    private String personSettleFlag;

    /** 账号属性 0-私人账户 1-企业账户 */
    private String settleType;

    /** 联系人手机号 */
    private String merchantsContactsPhone;

    /** 商户联系人姓名 */
    private String merchantsContactsName;

    /** 短信验证码 */
    private String messageCode;

    /** 门店终端数量 */
    private String shopTerminalNumber;

    /** 转机区域-取市code\银标地区码 */
    private String ucBcCd32;


    /** 微信支付宝扫码-手续费 */
    private String onlineScanFee;

    /** 教优惠准费率 */
    private String onlineScanPrefer;
    /** 教培标准费率 */
    private String onlineScanTeach;
    /** pos转账 0-未选中 1-选中 */
    private String posTransfer;
    /** T1贷记卡手续费 */
    private String tOneCreditCardFee;
    /** T1借记卡额外奖励 */
    private String tOneDebitCardAward;
    /** T1封顶 */
    private String tOneDebitCardCapping;
    /** T1借记卡手续费 */
    private String tOneDebitCardFee;
    /** 刷卡支付T1 0-未选中 1-选中 */
    private String tOneDebitCardFlag;
    /** D0借记卡额外奖励 */
    private String tZeroCreditCardAward;
    /** D0借记卡封顶 */
    private String tZeroCreditCardCapping;
    /** D0贷记卡手续费 */
    private String tZeroCreditCardFee;
    /** D0借记卡手续费 */
    private String tZeroDebitCardFee;
    /** 刷卡支付D0 0-未选中 1-选中 */
    private String tZeroDebitCardFlag;
    /** 1000元以上 */
    private String unionScanAbove;
    /** 1000元及以下 */
    private String unionScanBelow;
    /** 银联扫码 0-D0 1-T1 2-未选中 */
    private String unionScanType;

    /** 非法人身份证人像面 */
    private String noCertificateFacePhoto;
    /** 非法人身份证国徽面 */
    private String noCertificateReverseSide;
    /** 结算银行卡照图片 */
    private String settleBankCardImg;
    /** 收银台照 图片 */
    private String ashierImg;
    /** 签约及结算授权书 图片 */
    private String authorizeImg;
    /** 经营场所照 图片 */
    private String businessImg;
    /** 门头照 图片 */
    private String storefrontImg;
    /** 多终端情况书面 图片 */
    private String terminalDescImg;
    /** 法人手持签约授权书或租赁协议（二选一） 图片 */
    private String handAuthorizeOrRentImg;
    /** 补充资料集合字符串 */
    private String furtherImgListStr;

    /** 终端信息列表 **/
//    public List<TerminalInfo> shopInfoListStr;

    /**
     *  商户类型 0-个体 1-企业 2-小微
     */
    public String convertMerchantType(){
        if(this.merchantType == MchApplyment.MERCHANT_TYPE_PERSONAL){
            return "2";
        }else if(this.merchantType == MchApplyment.MERCHANT_TYPE_INDIVIDUAL){
            return "0";
        }else if(this.merchantType == MchApplyment.MERCHANT_TYPE_ENTERPRISE){
            return "1";
        }
        return "";
    }

    /** 有效期截止日期返回值 */
    public String convertDateEnd(String dateEndStr){
        if ("长期".equals(dateEndStr)) {
            return "9999-12-31";
        }else {
            return dateEndStr;
        }
    }

    /** JSONArray转换String */
    public String convertToStr(Object object){
        if(object instanceof JSONArray){
            return object.toString();
        }else if(object instanceof Integer){
            return String.valueOf(object);
        }else{
            return object.toString();
        }
    }

    public void convertApplymentPayFee(JSONObject dataJson) {
        List<PaywayFee> paywayFeeList = this.paywayFeeList;
        // 费率设置列表
        if (paywayFeeList != null && CollectionUtils.isNotEmpty(paywayFeeList)) {
            paywayFeeList.stream().forEach(item -> {
                if (PaywayFee.FEE_TYPE_SINGLE.equals(item.getFeeType())) {
                    // 微信费率（支付宝统一传参）
                    if (item.getWayCode().startsWith("WX_")) {
                        dataJson.put("onlineScanFee", convertRate(item.getFeeRate())+"");
                    }
                    if (item.getWayCode().startsWith("ALI_")) {
                        dataJson.put("onlineScanFee", convertRate(item.getFeeRate())+"");
                    }
                }
                // 阶梯费率
                if ((item.getWayCode().startsWith("YSF_") || item.getWayCode().startsWith("UP_")) && PaywayFee.FEE_TYPE_LEVEL.equals(item.getFeeType())) {
                    // 贷记卡费率（信用卡）
                    if (item.getCreditCardPaywayFee() != null && CollUtil.isNotEmpty(item.getCreditCardPaywayFee().getLevelList())) {
                        // 信用卡扣率（单位：%） 营销类<1000
                        dataJson.put("unionScanBelow", convertRate(item.getCreditCardPaywayFee().getLevelList().get(0).getFeeRate()) + "");
                        // 信用卡扣率（单位：%） 标准类>1000
                        dataJson.put("unionScanAbove", convertRate(item.getCreditCardPaywayFee().getLevelList().get(1).getFeeRate()) + "");
                    }
                }
                if(CS.PAY_WAY_CODE.AUTO_POS.equals(item.getWayCode())){
                    // 贷记卡费率（信用卡）
                    if (item.getCreditCardPaywayFee() != null && CollUtil.isNotEmpty(item.getCreditCardPaywayFee().getLevelList())) {
                        // 信用卡扣率（单位：%） 标准类>1000
                        dataJson.put("tOneCreditCardFee", convertRate(item.getCreditCardPaywayFee().getLevelList().get(1).getFeeRate()) + "");
                        dataJson.put("tZeroCreditCardFee", convertRate(item.getCreditCardPaywayFee().getLevelList().get(1).getFeeRate()) + "");
                    }
                    // 借记卡费率
                    if (CollUtil.isNotEmpty(item.getLevelList())) {
                        // 借记卡（单位：%） 标准类>1000
                        dataJson.put("tOneDebitCardFee", convertRate(item.getCreditCardPaywayFee().getLevelList().get(1).getFeeRate()) + "");
                        dataJson.put("tZeroDebitCardFee", convertRate(item.getCreditCardPaywayFee().getLevelList().get(1).getFeeRate()) + "");
                    }
                }
            });
        }
    }

    public static String convertRate(BigDecimal rate) {
        return rate == null ? null : String.valueOf(rate.multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP));
    }

}
