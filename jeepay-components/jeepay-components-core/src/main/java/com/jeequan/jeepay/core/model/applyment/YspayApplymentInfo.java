package com.jeequan.jeepay.core.model.applyment;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.params.yspay.YspayIsvParams;
import com.jeequan.jeepay.core.utils.AmountUtil;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;

@Data
public class YspayApplymentInfo extends ApplymentBasicInfo{

    /** 控制人是否同法人 **/
    protected String isControlToLegal;
    /** 实际控制人姓名 **/
    protected String controlName;
    /** 实际控制人证件号 **/
    protected String controlCertNo;
    /** 实际控制人证件起始日期,格式：YYYYMMDD **/
    protected String controlCertBgn;
    /** 实际控制人证件有效期,格式：YYYYMMDD **/
    protected String controlCertExpire;
    /** 实际控制人证件地址 **/
    protected String controlAddr;


    /** 是否非法人结算 Y是 N否，默认否 */
    protected String isUncrpSett;
    /** 自定义结算账户名 */
    protected String diySettAccountName;
    /** 银行预留手机号,非法人结算必填 */
    protected String bankMobile;
    /** 开户证件号,默认法人证件号,非法人结算必填 */
    protected String openCertNo;
    /** 结算非法人地址 **/
    protected String settleAuthAddress;
    /** 结算授权照片,非法人结算必填 **/
    protected String settleAuthLetterPhoto;
    /** 法人手持结算授权书,非法人结算必填 **/
    protected String settleAuthLetterHandlePhoto;

    /** 是否提供备用结算账户信息 */
    protected String isOtherAccountInfo;
    /** 备用结算账户类型,11 对私 21 对公 23 对公存折 24 单位结算卡  **/
    protected String standByStlAccType;
    /** 备用结算账号 **/
    protected String standByStlAccNo;
    /** 备用结算户名 **/
    protected String standByStlAccNm;
    /** 备用结算账户开户行支行编号 **/
    protected String standByBankSubCode;
    /** 备用账户结算银行开户支行区域编码 **/
    protected JSONArray settOtherAccountBankBranchAreaCode;
    /** 备用结算账户卡号面 **/
    protected String standByStlAccCardImg;

    /** 法人电话号 **/
    protected String legalPersonPhone;

    /** 行别编号 **/
    protected String bankType;

    /** 最低结算金额 **/
    protected BigDecimal lowestStlAmt;

    /** 开户行行号 **/
    protected String openAccBanktype;

    /** 开户支行联行号 **/
    protected String bankSubCode;

    /** 是否为法人结算 0-否 1-是 **/
    protected String codeLegalPersonAcc;

    /** 结算非法人姓名 **/
    protected String unincorporatedName;

    /** 是否为法人信息 **/
    protected String isLegalInfo;

    /** 开户行省 **/
    protected String openAccProvince;

    /** 开户行市 **/
    protected String openAccCity;

    /** 商户归属省 **/
    protected String mercProv;

    /** 商户归属市 **/
    protected String mercCity;

    /** 商户归属区 **/
    protected String mercArea;

    /** 结算卡反面照 **/
    protected String settAccountBankImg2;

    /** 收单协议盖章页照片 **/
    protected String acquiringAgreementPhoto;

    /** 其他材料照片1 **/
    protected String other1;

    /** 结算方式 1- T1  2-D1 3-D0 */
    protected String settType;

    /** 备注 **/
    protected String remark;

    /** 小微经营类型 **/
    protected String managementType;



    /**
     * 商户类型
     * @return
     */
    public String getYsMerchantType() {
        if (this.merchantType == 1) {   // 个人
            return "2";
        }else if (this.merchantType == 2) { // 个体工商
            return "3";
        }else if (this.merchantType == 3) { // 企业
            return "4";
        }
        return null;
    }

    public boolean isPersonal(){
        if (this.merchantType == 1) {   // 个人
            return true;
        }
        return false;
    }

    /** 结算账户类型,11 对私 21 对公 23 对公存折 24 单位结算卡 **/
    public static String getYsSettAccountType(String settAccountType){
        if ("B".equals(settAccountType)) {
            // 对公
            return "21";
        }else if ("B2".equals(settAccountType)) {
            // 对公存折
            return "23";
        } else if ("C".equals(settAccountType)) {
            // 对私
            return "11";
        } else if ("D".equals(settAccountType)) {
            // 单位结算卡
            return "24";
        } else if (StringUtils.contains(settAccountType, "C")) {
            // 对私
            return "11";
        }
        return null;
    }

    public String convertDate(String dateStr) {
        if ("长期".equals(dateStr)) {
            return "29991231";
        }else {
            dateStr = dateStr.replace("-", "");
        }
        return dateStr;
    }

    /**
     * 合同签约申请的  费率配置参数
     * 结算方式 settType 1- T1/D1 2-D0
     */
    public static JSONObject convertFeeJSON(List<PaywayFee> paywayFeeList, String settType, YspayIsvParams yspayIsvParams) {

        if (CollUtil.isEmpty(paywayFeeList)) {
            throw new BizException("请配置费率");
        }

        // D0
        if ("3".equals(settType)) {
            // 费率%
            String day0RateFee = yspayIsvParams.getDay0RateFee();
            // 最低收费 元
            String day0RateBottom = yspayIsvParams.getDay0RateBottom();

            JSONObject codeScanD0FeeJSON = new JSONObject();
            codeScanD0FeeJSON.put("rateType", "0"); // 默认为百分比费率
            codeScanD0FeeJSON.put("rateFee", day0RateFee); // 费率值
            codeScanD0FeeJSON.put("rateBottom", "0"); // 默认封底金额

            // 元转分
            if (StringUtils.isNotEmpty(day0RateBottom)) {
                codeScanD0FeeJSON.put("rateBottom", AmountUtil.convertDollar2Cent(day0RateBottom)); // 默认封底金额
            }

            return codeScanD0FeeJSON;
        }

        // D1
        else if ("2".equals(settType)) {
            // 费率%
            String day1RateFee = yspayIsvParams.getDay1RateFee();
            // 最低收费 元
            String day1RateBottom = yspayIsvParams.getDay1RateBottom();

            JSONObject d1FeeJSON = new JSONObject();
            d1FeeJSON.put("rateType", "0"); // 默认为百分比费率
            d1FeeJSON.put("rateFee", day1RateFee); // 费率值
            d1FeeJSON.put("rateBottom", "0"); // 默认封底金额

            // 元转分
            if (StringUtils.isNotEmpty(day1RateBottom)) {
                d1FeeJSON.put("rateBottom", AmountUtil.convertDollar2Cent(day1RateBottom)); // 默认封底金额
            }
            return d1FeeJSON;
        }

        // T1
        else if ("1".equals(settType)) {
            return genCodeScanT1FeeJSON(paywayFeeList);
        }

        return null;
    }

    // 扫码工作日到账费率
    public static JSONObject genCodeScanT1FeeJSON(List<PaywayFee> paywayFeeList) {
        JSONObject codeScanT1FeeJSON = new JSONObject();

        JSONObject wxPayFeeJson = new JSONObject(); // 微信费率
        JSONObject aliPayFeeJson = new JSONObject(); // 支付宝费率
        JSONObject bank1debitFeeJson = new JSONObject(); // 银联一档借记卡扫码费率(>1000)
        JSONObject bank2debitFeeJson = new JSONObject(); // 银联二档借记卡扫码费率(<=1000)
        JSONObject bank1creditFeeJson = new JSONObject(); // 银联一档贷记卡扫码费率(>1000)
        JSONObject bank2creditFeeJson = new JSONObject(); // 银联二档贷记卡扫码费率(<=1000)

        // 费率设置列表
        for (PaywayFee item : paywayFeeList) {
            // 单笔费率下取值
            if (PaywayFee.FEE_TYPE_SINGLE.equals(item.getFeeType())) {
                if (item.getWayCode().startsWith("WX_")) {
                    wxPayFeeJson.put("rateType", "0"); // 默认为百分比费率
                    wxPayFeeJson.put("rateFee", convertRate(item.getFeeRate()) + ""); // 费率值
                    wxPayFeeJson.put("rateBottom", "0"); // 默认封底金额
                }

                // 支付宝费率
                if (item.getWayCode().startsWith("ALI_")) {
                    aliPayFeeJson.put("rateType", "0"); // 默认为百分比费率
                    aliPayFeeJson.put("rateFee", convertRate(item.getFeeRate()) + ""); // 费率值
                    aliPayFeeJson.put("rateBottom", "0"); // 默认封底金额
                }
            }
            // 阶梯费率配置下取值
            if (PaywayFee.FEE_TYPE_LEVEL.equals(item.getFeeType())) {
                if (item.getWayCode().startsWith("WX_")) {
                    wxPayFeeJson.put("rateType", "0"); // 默认为百分比费率
                    wxPayFeeJson.put("rateFee", convertRate(item.getLevelList().get(0).getFeeRate()) + ""); // 费率值
                    wxPayFeeJson.put("rateBottom", item.getMinFee()); // 默认封底金额
                }

                // 支付宝费率
                if (item.getWayCode().startsWith("ALI_")) {
                    aliPayFeeJson.put("rateType", "0"); // 默认为百分比费率
                    aliPayFeeJson.put("rateFee", convertRate(item.getLevelList().get(0).getFeeRate()) + ""); // 费率值
                    aliPayFeeJson.put("rateBottom", item.getMinFee()); // 默认封底金额
                }
            }

            // 银联阶梯费率
            if ((item.getWayCode().startsWith("UP_") || item.getWayCode().startsWith("YSF_")) && PaywayFee.FEE_TYPE_LEVEL.equals(item.getFeeType())) {

                // 借记卡费率
                if(CollUtil.isNotEmpty(item.getLevelList())){

                    // 银联二档借记卡扫码费率(<=1000)
                    bank2debitFeeJson.put("rateType","0");// 收费方式  只支持0按百分比
                    bank2debitFeeJson.put("rateFee", convertRate(item.getLevelList().get(0).getFeeRate()) + ""); // 借记卡手续费费率（单笔交易≤1000元） 参数单位为‰
                    bank2debitFeeJson.put("rateBottom", item.getMinFee() + ""); // 借记卡手续费封底  单位：分
                    bank2debitFeeJson.put("rateTop", item.getMaxFee() + ""); // 借记卡手续费封顶  单位：分

                    // 银联一档借记卡扫码费率(>1000)
                    bank1debitFeeJson.put("rateType","0");// 收费方式  只支持0按百分比
                    bank1debitFeeJson.put("rateFee", convertRate(item.getLevelList().get(1).getFeeRate()) + ""); // 借记卡手续费费率（单笔交易>1000元） 参数单位为‰
                    bank1debitFeeJson.put("rateBottom", item.getMinFee() + ""); // 借记卡手续费封底  单位：分
                    bank1debitFeeJson.put("rateTop", item.getMaxFee() + ""); // 借记卡手续费封顶  单位：分
                }

                // 贷记卡费率
                if(item.getCreditCardPaywayFee() != null && CollUtil.isNotEmpty(item.getCreditCardPaywayFee().getLevelList())){

                    // 银联二档贷记卡扫码费率(<=1000)
                    bank2creditFeeJson.put("rateType","0");// 收费方式  只支持0按百分比
                    bank2creditFeeJson.put("rateFee", convertRate(item.getCreditCardPaywayFee().getLevelList().get(0).getFeeRate()) + ""); // 借记卡手续费费率（单笔交易≤1000元） 参数单位为‰
                    bank2creditFeeJson.put("rateBottom", item.getCreditCardPaywayFee().getMinFee() + ""); // 借记卡手续费封底  单位：分
                    bank2creditFeeJson.put("rateTop", item.getCreditCardPaywayFee().getMaxFee() + ""); // 借记卡手续费封顶  单位：分

                    // 银联一档贷记卡扫码费率(>1000)
                    bank1creditFeeJson.put("rateType","0");// 收费方式  只支持0按百分比
                    bank1creditFeeJson.put("rateFee", convertRate(item.getLevelList().get(1).getFeeRate()) + ""); // 借记卡手续费费率（单笔交易>1000元） 参数单位为‰
                    bank1creditFeeJson.put("rateBottom", item.getCreditCardPaywayFee().getMinFee() + ""); // 借记卡手续费封底  单位：分
                    bank1creditFeeJson.put("rateTop", item.getCreditCardPaywayFee().getMaxFee() + ""); // 借记卡手续费封顶  单位：分

                }
            }
        }

//        if (!wxPayFeeJson.containsKey("rateType")) throw new BizException("请配置微信单笔费率");
//        if (!aliPayFeeJson.containsKey("rateType")) throw new BizException("请配置支付宝单笔费率");
//        if (!bank1debitFeeJson.containsKey("rateType")) throw new BizException("请配置借记卡 (金额>1000) 银联阶梯费率");
//        if (!bank2debitFeeJson.containsKey("rateType")) throw new BizException("请配置借记卡 (金额<=1000) 银联阶梯费率");
//        if (!bank1creditFeeJson.containsKey("rateType")) throw new BizException("请配置贷记卡 (金额>1000) 银联阶梯费率");
//        if (!bank2creditFeeJson.containsKey("rateType")) throw new BizException("请配置贷记卡 (金额<=1000) 银联阶梯费率");

        if (wxPayFeeJson.containsKey("rateType")) {
            codeScanT1FeeJSON.put("wxPayFee", wxPayFeeJson);
        }
        if (aliPayFeeJson.containsKey("rateType")) {
            // 支付宝扫码费率
            codeScanT1FeeJSON.put("aliPayFee", aliPayFeeJson);
            // 支付宝扫码借记卡费率
//            codeScanT1FeeJSON.put("aliPayDebitFee", aliPayFeeJson);
            // 支付宝扫码贷记卡费率
//            codeScanT1FeeJSON.put("aliPayCreditFee", aliPayFeeJson);
        }
        if (bank1debitFeeJson.containsKey("rateType")) {
            codeScanT1FeeJSON.put("bank1debitPayFee", bank1debitFeeJson);
        }
        if (bank2debitFeeJson.containsKey("rateType")) {
            codeScanT1FeeJSON.put("bank2debitPayFee", bank2debitFeeJson);
        }
        if (bank1creditFeeJson.containsKey("rateType")) {
            codeScanT1FeeJSON.put("bank1creditPayFee", bank1creditFeeJson);
        }
        if (bank2creditFeeJson.containsKey("rateType")) {
            codeScanT1FeeJSON.put("bank2creditPayFee", bank2creditFeeJson);
        }
        return codeScanT1FeeJSON;
    }

    // 刷卡实时到账费率
    public static JSONObject genSwCardFeeJSON(List<PaywayFee> paywayFeeList) {
        JSONObject swCardFee = new JSONObject();

        JSONObject debitPayFee = new JSONObject(); // 借记卡费率
        JSONObject creditPayFee = new JSONObject(); // 贷记卡费率

        // 费率设置列表
        for (PaywayFee item : paywayFeeList) {

            // 银联阶梯费率
            if ((item.getWayCode().startsWith("UP_") || item.getWayCode().startsWith("YSF_")) && PaywayFee.FEE_TYPE_LEVEL.equals(item.getFeeType())) {

                // 借记卡费率
                if(CollUtil.isNotEmpty(item.getLevelList())){

                    // 银联二档借记卡扫码费率(<=1000)
                    debitPayFee.put("rateType","0");// 收费方式  只支持0按百分比
                    debitPayFee.put("rateFee", convertRate(item.getLevelList().get(0).getFeeRate()) + ""); // 借记卡手续费费率（单笔交易≤1000元） 参数单位为‰
                    debitPayFee.put("rateBottom", item.getMinFee() + ""); // 借记卡手续费封底  单位：分
                    debitPayFee.put("rateTop", item.getMaxFee() + ""); // 借记卡手续费封顶  单位：分

                }

                // 贷记卡费率
                if(item.getCreditCardPaywayFee() != null && CollUtil.isNotEmpty(item.getCreditCardPaywayFee().getLevelList())){

                    // 银联二档贷记卡扫码费率(<=1000)
                    creditPayFee.put("rateType","0");// 收费方式  只支持0按百分比
                    creditPayFee.put("rateFee", convertRate(item.getCreditCardPaywayFee().getLevelList().get(0).getFeeRate()) + ""); // 借记卡手续费费率（单笔交易≤1000元） 参数单位为‰
                    creditPayFee.put("rateBottom", item.getCreditCardPaywayFee().getMinFee() + ""); // 借记卡手续费封底  单位：分
                    creditPayFee.put("rateTop", item.getCreditCardPaywayFee().getMaxFee() + ""); // 借记卡手续费封顶  单位：分

                }
            }
        }

        if (debitPayFee.containsKey("rateType")) {
            swCardFee.put("debitPayFee", debitPayFee);
        }
        if (creditPayFee.containsKey("rateType")) {
            swCardFee.put("creditPayFee", creditPayFee);
        }
        return swCardFee;
    }

    /**
     * @author: xiaoyu
     * @date: 2022/7/21 9:38
     * @describe: 交易权限及费率配置参数
     */
    public static JSONObject convertPayConfig(List<PaywayFee> paywayFeeList) {
        JSONObject result = new JSONObject();
        // 费率设置列表
        if (CollectionUtils.isNotEmpty(paywayFeeList)) {
            // 交易权限
            ArrayList<String> list = new ArrayList<>();
            // 费率
            JSONObject feeJson = new JSONObject();

            paywayFeeList.stream().forEach(item -> {
                String bizProductCode = "";
                switch (item.getWayCode()){
                    case CS.PAY_WAY_CODE.WX_LITE: bizProductCode = "1"; break;
                    case CS.PAY_WAY_CODE.WX_JSAPI: bizProductCode = "2"; break;
                    case CS.PAY_WAY_CODE.WX_BAR: bizProductCode = "3"; break;
                    case CS.PAY_WAY_CODE.ALI_QR: bizProductCode = "4"; break;
                    case CS.PAY_WAY_CODE.ALI_BAR: bizProductCode = "5"; break;
                    case CS.PAY_WAY_CODE.ALI_JSAPI: bizProductCode = "6"; break;
                    case CS.PAY_WAY_CODE.ALI_LITE: bizProductCode = "6"; break;
                    case CS.PAY_WAY_CODE.UP_BAR: bizProductCode = "8"; break;
                    case CS.PAY_WAY_CODE.YSF_JSAPI: bizProductCode = "9"; break;
                    case CS.PAY_WAY_CODE.UP_QR: bizProductCode = "7"; break;
                }
                if (StringUtils.isNotEmpty(bizProductCode)) {
                    list.add(bizProductCode);
                }
                if (PaywayFee.FEE_TYPE_SINGLE.equals(item.getFeeType())) {
                    // 微信费率
                    if (item.getWayCode().startsWith("WX_")) {
                        // [微信]默认为百分比费率
                        feeJson.put("rscanWxFeeType", "1");
                        // [微信]默认封底金额
                        feeJson.put("rscanWxFeeNum", "1");

                        feeJson.put("rscanWxFeeRate", convertRate(item.getFeeRate()) + "");
                    }
                    // 支付宝费率
                    if (item.getWayCode().startsWith("ALI_")) {
                        // [支付宝]默认为百分比费率
                        feeJson.put("rscanAliFeeType", "1");
                        // [支付宝]默认封底金额
                        feeJson.put("rscanAliFeeNum", "1");

                        feeJson.put("rscanAliFeeRate", convertRate(item.getFeeRate()) + "");
                    }
                }

                // 阶梯费率
                if ((item.getWayCode().startsWith("UP_") || item.getWayCode().startsWith("YSF_")) && PaywayFee.FEE_TYPE_LEVEL.equals(item.getFeeType())) {
                    // 银联借记卡一档费率类型 1-百分比
                    feeJson.put("rscanDebitType1", "1");
                    // 银联借记卡二档费率类型 1-百分比
                    feeJson.put("rscanDebitType2", "1");

                    // 银联贷记卡一档费率类型 1-百分比
                    feeJson.put("rscanCreditType1", "1");
                    // 银联贷记卡二档费率类型 1-百分比
                    feeJson.put("rscanCreditType2", "1");

                    // 借记卡费率
                    if(CollUtil.isNotEmpty(item.getLevelList())){

                        feeJson.put("rscanDebitNum2", convertRate(item.getLevelList().get(0).getFeeRate()) + ""); // 借记卡手续费费率（单笔交易≤1000元） 参数单位为‰
                        feeJson.put("rscanDebitMin2", item.getMinFee() + ""); // 借记卡手续费封底  单位：分
                        feeJson.put("rscanDebitMax2", item.getMaxFee() + ""); // 借记卡手续费封顶  单位：分

                        feeJson.put("rscanDebitNum1", convertRate(item.getLevelList().get(1).getFeeRate()) + ""); // 借记卡手续费费率（单笔交易>1000元） 参数单位为‰
                        feeJson.put("rscanDebitMin1", item.getMinFee() + ""); // 借记卡手续费封底  单位：分
                        feeJson.put("rscanDebitMax1", item.getMaxFee() + ""); // 借记卡手续费封顶  单位：分

                    }

                    // 贷记卡费率
                    if(item.getCreditCardPaywayFee() != null && CollUtil.isNotEmpty(item.getCreditCardPaywayFee().getLevelList())){

                        feeJson.put("rscanCreditNum2", convertRate(item.getCreditCardPaywayFee().getLevelList().get(0).getFeeRate()) + ""); // 贷记卡手续费费率 （单笔交易≤1000元） 参数单位为‰
                        feeJson.put("rscanCreditMin2", item.getMinFee() + ""); // 借记卡手续费封底  单位：分

                        feeJson.put("rscanCreditNum1", convertRate(item.getCreditCardPaywayFee().getLevelList().get(1).getFeeRate()) + ""); // 贷记卡手续费费率（单笔交易>1000元） 参数单位为‰
                        feeJson.put("rscanCreditMin1", item.getMinFee() + ""); // 借记卡手续费封底  单位：分

                    }
                }

            });

            if (CollectionUtil.isNotEmpty(list)) {
                // 开通类型排序去重复
                ArrayList<String> listCollect = new ArrayList<>(new TreeSet<String>(list));
                String collect = listCollect.stream().collect(Collectors.joining(","));
                result.put("scanServiceOpen", collect);
            }
            result.put("easyFeeBean", feeJson);
        }
        return result;
    }

    public String isUncrpSettGet(YspayApplymentInfo applymentInfo){
        String defaultResult = "N";

        // 企业对私结算 默认为非同名结算
        if ("4".equals(getYsMerchantType()) && StringUtils.contains(applymentInfo.getSettAccountType(), "C")) {
            defaultResult = "Y";
        }
        // 个体商户非法人结算 默认为非同名结算
        else if ("3".equals(getYsMerchantType()) && "C2".equals(applymentInfo.getSettAccountType())){
            defaultResult = "Y";
        }
        return defaultResult;
    }

    private static String convertRate(BigDecimal rate){
        return rate == null ? null : String.valueOf(rate.multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP));
    }

    public static void main(String[] args) {
        System.out.println(convertRate(new BigDecimal(0.0025)));
    }
}
