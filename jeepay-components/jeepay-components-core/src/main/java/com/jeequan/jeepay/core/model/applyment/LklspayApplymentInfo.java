package com.jeequan.jeepay.core.model.applyment;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.entity.MchApplyment;
import com.jeequan.jeepay.core.utils.AmountUtil;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;

@Data
public class LklspayApplymentInfo extends ApplymentBasicInfo{

    /** 商户注册名称 **/
    public String merRegName;

    /** 是否为法人 **/
    public String isLegalInfo;

    /** 商户经营内容 **/
    public String licenseBusiness;

    /** 省市县编码 (包含省市县三级编码) **/
    protected JSONArray mchAreaCode;

    /** 经度 **/
    public String latitude;

    /** 纬度 **/
    public String longtude;

    /** 银行查询地区类型 **/
    public String selectAreaCode;

    /** 联行行号 **/
    public String openningBankCode;

    /** 清算行号 **/
    public String clearingBankCode;

    /** 其他附件 **/
    public String otherFile;

    /** 协议照片 **/
    public String agreeMentImg;

    /** 开户许可证照片 **/
    public String openingPermitImg;

    /** 法人授权函照片 **/
    public String letterOfAuthorizationImg;

    /** 结算方式 D0、D1 **/
    public String settleType;


    /** 结算账户类型 **/
    public String getSettAccType() {
        if ("B".equalsIgnoreCase(this.settAccountType)) {   // 对公
            return "57";
        }else if ("C".equalsIgnoreCase(this.settAccountType)) { // 对私
            return "58";
        }
        return "";
    }

    /** MCC **/
    public String coverMcc() {
        if (StringUtils.isNotEmpty(this.mccCode)) {
            String[] split = this.mccCode.split("_");
            return split[1];
        }
        return null;
    }

    /** 商户类型 **/
    public String coverMerType() {
        if (MchApplyment.MERCHANT_TYPE_PERSONAL == this.merchantType) {
            return "TP_PERSONAL";
        }else if (MchApplyment.MERCHANT_TYPE_ENTERPRISE == this.merchantType) {
            return "TP_MERCHANT";
        }
        return "";
    }

    /** 日期转换 **/
    public String convertDateEnd(String dateEndStr){
        if ("长期".equals(dateEndStr)) {
            return "9999-12-31";
        }else {
            return dateEndStr;
        }
    }

    /** 类型转换：标准格式 ---》 接口自定义格式 **/
    public JSONArray convertPaywayFeeList(){

        if(this.paywayFeeList == null){
            return null;
        }
        Boolean wxConfig = false;
        Boolean aliConfig = false;
        Boolean upConfig = false;

        JSONArray result = new JSONArray();
        for (PaywayFee paywayFee : this.paywayFeeList) {

            if ((paywayFee.getWayCode().startsWith("UP_") || paywayFee.getWayCode().startsWith("YSF_"))) {

                // 阶梯费率
                if (PaywayFee.FEE_TYPE_LEVEL.equals(paywayFee.getFeeType())) {
                    if (upConfig) continue;

                    // 借记卡费率
                    if(CollUtil.isNotEmpty(paywayFee.getLevelList())){
                        String feeValue = convertRate(paywayFee.getLevelList().get(0).getFeeRate()) + "";
                        String dollar = AmountUtil.convertCent2Dollar(paywayFee.getCreditCardPaywayFee().getMaxFee());
                        JSONObject json1 = new JSONObject();
                        json1.put("feeValue", feeValue); // 借记卡手续费费率（单笔交易≤1000元） 参数单位为‰
                        json1.put("topFee", dollar);
                        // 借记卡费率
                        json1.put("feeCode", "DEBIT_CARD");
                        result.add(json1);

                        JSONObject json2 = new JSONObject();
                        json2.put("feeValue", feeValue); // 借记卡手续费费率（单笔交易≤1000元） 参数单位为‰
                        json2.put("topFee", dollar);
                        // 银联借记卡费率
                        json2.put("feeCode", "UNIONPAY_WALLET_DEBIT_FEE");
                        result.add(json2);

                        JSONObject json3 = new JSONObject();
                        json3.put("feeValue", feeValue); // 借记卡手续费费率（单笔交易≤1000元） 参数单位为‰
                        // 扫码费率
                        json3.put("feeCode", "SCAN_PAY");
                        result.add(json3);
                    }

                    // 贷记卡费率
                    if(paywayFee.getCreditCardPaywayFee() != null && CollUtil.isNotEmpty(paywayFee.getCreditCardPaywayFee().getLevelList())){
                        String feeValue = convertRate(paywayFee.getCreditCardPaywayFee().getLevelList().get(0).getFeeRate()) + "";
//                        String dollar = AmountUtil.convertCent2Dollar(paywayFee.getLevelList().get(0).getMaxFee());
                        JSONObject json1 = new JSONObject();
                        json1.put("feeValue", feeValue); // 贷记卡手续费费率 （单笔交易≤1000元） 参数单位为‰
                        // 贷记卡费率
                        json1.put("feeCode", "CREDIT_CARD");
                        result.add(json1);

                        JSONObject json2 = new JSONObject();
                        // 银联二维码贷记卡费率
                        json2.put("feeValue", feeValue); // 贷记卡手续费费率 （单笔交易≤1000元） 参数单位为‰
                        // 贷记卡费率
                        json2.put("feeCode", "UNIONPAY_WALLET_CREDIT_FEE");
                        result.add(json2);
                    }
                    upConfig = true;
                }

            }

            if ((paywayFee.getWayCode().startsWith("WX_"))) {
                if (wxConfig) continue;

                JSONObject json1 = new JSONObject();
                // 微信费率
                json1.put("feeCode", "WECHAT");
                json1.put("feeValue", convertRate(paywayFee.getFeeRate()));
                result.add(json1);

//                JSONObject json2 = new JSONObject();
//                // 微信线上费率
//                json2.put("feeCode", "LINE_WECHAT");
//                json2.put("feeValue", convertRate(paywayFee.getFeeRate()));
//                result.add(json2);

                wxConfig = true;
            }

            if ((paywayFee.getWayCode().startsWith("ALI_"))) {
                if (aliConfig) continue;

                JSONObject json1 = new JSONObject();
                // 支付宝费率
                json1.put("feeCode", "ALIPAY");
                json1.put("feeValue", convertRate(paywayFee.getFeeRate()));
                result.add(json1);

                aliConfig = true;
            }

        }

        // TODO 特殊支付费率 暂固定
        JSONObject scanPaySecond = new JSONObject();
        // 扫码d0费率
        scanPaySecond.put("feeCode", "SCAN_PAY_SECOND");
        scanPaySecond.put("feeValue", "0.02");
        result.add(scanPaySecond);

        JSONObject cardSecond = new JSONObject();
        // 刷卡D0费率
        cardSecond.put("feeCode", "CARD_SECOND");
        cardSecond.put("feeValue", "0.02");
        result.add(cardSecond);

        return result;

    }

    public static String convertRate(BigDecimal rate){
        return rate == null ? null : String.valueOf(rate.multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP));
    }



    // 活动ID-业务类型
    public String convertBusiType(String activity) {
        switch (activity) {
            case "25": return BUSI_CODE_TYPE.B2B_SYT;           // B2B收银台
            case "21": return BUSI_CODE_TYPE.SUPER_POS_PRO;     // 智能pos
            case "15": return BUSI_CODE_TYPE.QRCODE;            // 收款王
            case "14": return BUSI_CODE_TYPE.KLYX;              // 云音箱
            case "13": return BUSI_CODE_TYPE.WECHAT_PAY;        // 专业化扫码
            case "12": return BUSI_CODE_TYPE.PAPER_CODE;        // 码牌
            case "11": return BUSI_CODE_TYPE.BPOS;              // 传统POS
            case "10": return BUSI_CODE_TYPE.SUPER_POS;         // 智能pos
            default: return BUSI_CODE_TYPE.WECHAT_PAY;
        }
    }


    // 业务类型 分类字典
    // B2B收银台：25，智能POSPro：21，收款王：15，云音箱：14，专业化扫码：13，码牌：12，传统语音大POS：11，智能POS：10
    private interface BUSI_CODE_TYPE {
        String B2B_SYT = "B2B_SYT"; //
        String SUPER_POS_PRO = "SUPER_POS_PRO";
        String QRCODE = "QRCODE";
        String KLYX = "KLYX";
        String WECHAT_PAY = "WECHAT_PAY";
        String PAPER_CODE = "PAPER_CODE";
        String BPOS = "BPOS";
        String SUPER_POS = "SUPER_POS";
    }
}
