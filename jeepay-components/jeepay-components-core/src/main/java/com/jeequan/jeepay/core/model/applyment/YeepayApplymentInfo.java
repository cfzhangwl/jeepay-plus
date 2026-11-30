package com.jeequan.jeepay.core.model.applyment;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.MchApplyment;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.utils.AmountUtil;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Data
public class YeepayApplymentInfo extends ApplymentBasicInfo {
    // 计费策略 单笔百分比
    private final static String SINGLE_PERCENT = "SINGLE_PERCENT";
    // 计费策略 单笔百分比+封顶值
    private final static String PERCENT_MIX_CAP = "PERCENT_MIX_CAP";
    // 计费策略 单笔金额阶梯
    private final static String LADDER_NO_ACC = "LADDER_NO_ACC";

    // 入驻商户
    public final static String BUSINESS_ROLE_SETTLED_MERCHANT = "SETTLED_MERCHANT";
    // 标准商户
    public final static String BUSINESS_ROLE_ORDINARY_MERCHANT = "ORDINARY_MERCHANT";

    /** 收单场景，多选，包括：线下收单和线上收单 **/
    protected String acquiringScene;

    /** 商户进件页面传入的【商户结算周期】 **/
    protected String mchSettleCycle;
    /** 开户行行号 **/
    protected String bankCode;
    /** 法人手机号 **/
    protected String legalPhone;
    /** 退款产品信息 FAST_REFUND, QUICK_REFUND **/
    protected String refundWay;
    /** 客服电话  */
    protected String servicePhone;
    /** 银行账户类型 **/
    protected String bankAccountType;
    /** 入网商户业务角色 SETTLED_MERCHANT-入驻商户 ORDINARY_MERCHANT-标准商户 **/
    protected String businessRole;

    /** 是否开通分账产品 **/
    protected Byte isDivision;
    /** 分账场景 **/
    protected String shareScene;
    /** 分账证明 **/
    protected String shareCertificate;

    /** 支付宝备份数量 可以输入0~20以内正整数（包含20） 我方范围0-20，默认5 **/
    protected String alipayBackupCount;
    /** 微信备份数量 可以输入0~200以内正整数（包含200） 我方范围0-20，默认5 **/
    protected String wechatBackupCount;

    /* ---------------------------产品资质信息start---------------------------- **/
    /** 近三个月发票 **/
    protected String transactionReceiptsUrl;
    /** 非面对面形态 **/
    protected String internetType;
    /** 手机端类型 **/
    protected String terminalType;
    /** 手机端名称/地址 **/
    protected String terminalName;
    /** 手机端测试账号 **/
    protected String terminalTestAccount;
    /** 手机端测试账号密码 **/
    protected String terminalTestPassword;
    /** 手机端认证证明 **/
    protected String phoneCertificationUrl;
    /** 手机端支付流程截图 **/
    protected String screenshotOfPaymentProcessUrl;
    /** 手机端安装包 **/
    protected String installationPackageUrl;
    /** 手机端推广声明 **/
    protected String promotionStatementUrl;
    /** 手机端授权使用证明 **/
    protected String proofOfAuthorizingUrl;
    /** PC端网站地址 **/
    protected String pcName;
    /** PC端测试账号 **/
    protected String pcTestAccount;
    /** PC端测试账号密码 **/
    protected String pcTestPassword;
    /** ICP备案号 **/
    protected String icpNumber;
    /** ICP备案证明 **/
    protected String icpCertificationUrl;
    /** PC端支付流程截图 **/
    protected String pcScreenshotOfPaymentProcessUrl;
    /** ICP备案授权证明 **/
    protected String icpRecordCertificationUrl;
    /** 法人申请ICP备案证明 **/
    protected String icpRecordCertificationOfLegalPersonUrl;

    /* ---------------------------产品资质信息end---------------------------- **/

    /** 结算方向 ACCOUNT:结算到支付账户;BANKCARD:结算到银行账户**/
    protected String settlementDirection;

    /** 非同名对私经营结算时必填
     请传入对私经营人与本单位的关系用于审核，枚举见下：
     SHAREHOLDER_OR_EMPLOY("股东/雇佣关系")
     HEAD_BRANCH("总分公司关系")
     SUBSIDIARY("子公司关系")
     KINSHIP("亲属关系")
     **/
    protected String relation;

    /** 对私经营人与本单位的关系证明 **/
    protected String relationCertUrl;

    /* ---------------------------入账方信息start---------------------------- **/
    /** 入账方类型
     TO_PUBLIC_MANAGER:对公
     TO_PRIVATE_MANAGER:对私
     **/
    protected String balanceReceiverType;
    /* ---------------------------入账方信息end---------------------------- **/

    /**
     *  商户类型 转换个体和企业
     */
    public String convertMerchantType(){
        if(this.merchantType == MchApplyment.MERCHANT_TYPE_INDIVIDUAL){
            return "INDIVIDUAL";
        } else if(this.merchantType == MchApplyment.MERCHANT_TYPE_ENTERPRISE){
            return "ENTERPRISE";
        } else if(this.merchantType == MchApplyment.MERCHANT_TYPE_GOV){
            // 事业单位：包括国内各级、各类政府机构、事业单位等（如：公安、党 团、司法、交通、旅游、工商税务、市政、医疗、教育、学校等机构）
            return "INSTITUTION";
        }
        return "";
    }

    public String convertBankCardType(){
        if (StringUtils.contains(this.bankAccountType, "DEBIT_CARD")) {
            return "DEBIT_CARD";
        }
        return this.bankAccountType;
    }

    /**
     * 转换线下费率
     **/
    public List<JSONObject> convertOffLinePayFee() {
        List<JSONObject> funcInfoList = new ArrayList<>();
        List<PaywayFee> paywayFeeList = this.paywayFeeList;
        // 费率设置列表
        if (paywayFeeList == null || CollectionUtils.isEmpty(paywayFeeList)) {
            throw new BizException("请至少开通一种支付产品！");
        }
        for (PaywayFee item : paywayFeeList) {
            if (PaywayFee.FEE_TYPE_SINGLE.equals(item.getFeeType())) {
                switch (item.getWayCode()) {
                    case CS.PAY_WAY_CODE.WX_BAR:
                        // 商家扫码_微信_线下
                        funcInfoList.add(this.addSingleFee("MERCHANT_SCAN_WECHAT_OFFLINE", item.getFeeRate()));
                        break;
                    case CS.PAY_WAY_CODE.WX_JSAPI:
                        // 公众号支付_微信_线下
                        funcInfoList.add(this.addSingleFee("WECHAT_OFFIACCOUNT_WECHAT_OFFLINE", item.getFeeRate()));
                        break;
                    case CS.PAY_WAY_CODE.WX_LITE:
                        // 小程序支付_微信_线下
                        funcInfoList.add(this.addSingleFee("MINI_PROGRAM_WECHAT_OFFLINE", item.getFeeRate()));
                        break;
                    case CS.PAY_WAY_CODE.WX_NATIVE:
                        // 用户扫码_微信_线下
                        funcInfoList.add(this.addSingleFee("USER_SCAN_WECHAT_OFFLINE", item.getFeeRate()));
                        break;
                    case CS.PAY_WAY_CODE.WX_H5:
                        // H5支付_微信_线下
                        funcInfoList.add(this.addSingleFee("H5_PAY_M_WECHAT_OFFLINE", item.getFeeRate()));
                        break;
                    default:
                        // 转换支付宝线下费率
                        this.convertAliOfflineRate(funcInfoList, item);
                        break;
                }
                continue;
            }

            // 阶梯费率
            this.convertLadderFee(funcInfoList, item);
        }
        if (funcInfoList.isEmpty()) {
            throw new BizException("请至少上送一种支付产品！");
        }
        return funcInfoList;
    }

    /**
     * 转换线上费率（微信费率类型为线上）https://open.yeepay.com/docs/v2/products/fwssfk/others/5f59fc1720289f001ba82528/5f61d542ea6f3e001bc36cbf/index.html
     **/
    public List<JSONObject> convertOnLinePayFee() {
        List<JSONObject> funcInfoList = new ArrayList<>();
        List<PaywayFee> paywayFeeList = this.paywayFeeList;
        // 费率设置列表
        if (paywayFeeList == null || CollectionUtils.isEmpty(paywayFeeList)) {
            throw new BizException("请至少开通一种支付产品！");
        }
        for (PaywayFee item : paywayFeeList) {
            if (PaywayFee.FEE_TYPE_SINGLE.equals(item.getFeeType())) {
                switch (item.getWayCode()) {
                    case CS.PAY_WAY_CODE.WX_BAR:
                        // 商家扫码_微信_线上
                        funcInfoList.add(this.addSingleFee("MERCHANT_SCAN_WECHAT_ONLINE", item.getFeeRate()));
                        break;
                    case CS.PAY_WAY_CODE.WX_JSAPI:
                        // 公众号支付_微信_线上
                        funcInfoList.add(this.addSingleFee("WECHAT_OFFIACCOUNT_WECHAT_ONLINE", item.getFeeRate()));
                        break;
                    case CS.PAY_WAY_CODE.WX_LITE:
                        // 小程序支付_微信_线上
                        funcInfoList.add(this.addSingleFee("MINI_PROGRAM_WECHAT_ONLINE", item.getFeeRate()));
                        break;
                    case CS.PAY_WAY_CODE.WX_NATIVE:
                        // 用户扫码_微信_线上
                        funcInfoList.add(this.addSingleFee("USER_SCAN_WECHAT_ONLINE", item.getFeeRate()));
                        break;
                    case CS.PAY_WAY_CODE.WX_H5:
                        // H5支付_微信_线上
                        funcInfoList.add(this.addSingleFee("H5_PAY_M_WECHAT_ONLINE", item.getFeeRate()));
                        break;
                    default:
                        // 转换支付宝线下费率
                        this.convertAliOfflineRate(funcInfoList, item);
                        break;
                }
                continue;
            }

            // 阶梯费率
            this.convertLadderFee(funcInfoList, item);
        }
        if (funcInfoList.isEmpty()) {
            throw new BizException("请至少上送一种支付产品！");
        }
        return funcInfoList;
    }

    public static String convertRate(BigDecimal rate) {
        return rate == null ? null : String.valueOf(rate.multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP));
    }


    /**
     * 添加单笔费率 单笔百分比（微信、支付宝、POS的贷记卡）
     **/
    private JSONObject addSingleFee(String productCode, BigDecimal feeRate) {
        JSONObject feeJson = new JSONObject();
        feeJson.put("productCode", productCode);
        feeJson.put("rateType", SINGLE_PERCENT);
        feeJson.put("percentRate", convertRate(feeRate));
        return feeJson;
    }

    /**
     * 添加单笔费率 单笔百分比+封顶（POS借记卡使用）
     **/
    private JSONObject addSingleAndMaxFee(String productCode, BigDecimal feeRate, Long maxFee) {
        JSONObject feeJson = new JSONObject();
        feeJson.put("productCode", productCode);
        feeJson.put("rateType", PERCENT_MIX_CAP);
        feeJson.put("percentRate", convertRate(feeRate));
        feeJson.put("fixedRate", AmountUtil.convertCent2Dollar(maxFee));
        return feeJson;
    }

    /**
     * 添加阶梯费率（百分比 和 百分比）
     **/
    private JSONObject addLadderFee(String productCode, BigDecimal minFeeRate, BigDecimal maxFeeRate) {
        return addLadderFee(productCode, minFeeRate, maxFeeRate, null, false);
    }
    /**
     * 添加阶梯费率（百分比 和 百分比+封顶）
     **/
    private JSONObject addLadderFee(String productCode, BigDecimal minFeeRate, BigDecimal maxFeeRate, Long maxFee) {
        return addLadderFee(productCode, minFeeRate, maxFeeRate, maxFee, true);
    }
    private JSONObject addLadderFee(String productCode, BigDecimal minFeeRate, BigDecimal maxFeeRate, Long maxFee, boolean maxFeeFlag) {
        JSONObject bankJson = new JSONObject();
        bankJson.put("productCode", productCode);
        bankJson.put("rateType", LADDER_NO_ACC);

        // 阶梯计费策略
        List<JSONObject> ladderFeeList = new ArrayList<>();
        // 第一阶梯[0, 1000)
        JSONObject ladderFirstFee = new JSONObject();
        // 阶梯区间起始值
        ladderFirstFee.put("ladderMin", "0");
        // 阶梯区间结束值
        ladderFirstFee.put("ladderMax", "1000.01");
        // 阶梯计费策略
        ladderFirstFee.put("rateType", SINGLE_PERCENT);
        // 单笔百分比
        ladderFirstFee.put("percentRate", convertRate(minFeeRate));
        ladderFeeList.add(ladderFirstFee);

        // 第二阶梯[1000, +∞)
        JSONObject ladderSecondFee = new JSONObject();
        // 阶梯区间起始值
        ladderSecondFee.put("ladderMin", "1000.01");
        if (maxFeeFlag) {
            // 阶梯计费策略
            ladderSecondFee.put("rateType", PERCENT_MIX_CAP);
            // 单笔百分比+封顶值
            ladderSecondFee.put("percentRate", convertRate(maxFeeRate));
            ladderSecondFee.put("fixedRate", AmountUtil.convertCent2Dollar(maxFee));
        } else {
            // 阶梯计费策略
            ladderSecondFee.put("rateType", SINGLE_PERCENT);
            // 单笔百分比
            ladderSecondFee.put("percentRate", convertRate(maxFeeRate));
        }
        ladderFeeList.add(ladderSecondFee);
        bankJson.put("ladderFeeList", ladderFeeList); // 阶梯计费项
        return bankJson;
    }

    /** 转换支付宝线下支付费率 **/
    private void convertAliOfflineRate(List<JSONObject> funcInfoList, PaywayFee item) {
        switch (item.getWayCode()) {
            case CS.PAY_WAY_CODE.ALI_BAR:
                // 商家扫码_支付宝_线下
                funcInfoList.add(this.addSingleFee("MERCHANT_SCAN_ALIPAY_OFFLINE", item.getFeeRate()));
                break;
            case CS.PAY_WAY_CODE.ALI_JSAPI:
                // 生活号支付_支付宝_线下
                funcInfoList.add(this.addSingleFee("ALIPAY_LIFE_ALIPAY_OFFLINE", item.getFeeRate()));
                break;
            case CS.PAY_WAY_CODE.ALI_LITE:
                // 小程序支付_支付宝_线下
                funcInfoList.add(this.addSingleFee("MINI_PROGRAM_ALIPAY_OFFLINE", item.getFeeRate()));
                break;
            case CS.PAY_WAY_CODE.ALI_QR:
                // 用户扫码_支付宝_线下
                funcInfoList.add(this.addSingleFee("USER_SCAN_ALIPAY_OFFLINE", item.getFeeRate()));
                break;
            case CS.PAY_WAY_CODE.ALI_WAP:
                // H5支付_支付宝_线下
                funcInfoList.add(this.addSingleFee("H5_PAY_M_ALIPAY_OFFLINE", item.getFeeRate()));
                break;
        }
    }


    /** 转换阶梯费率 **/
    private void convertLadderFee(List<JSONObject> funcInfoList, PaywayFee item) {
        // 阶梯费率
        if ((item.getWayCode().startsWith("YSF_") || item.getWayCode().startsWith("UP_") || item.getWayCode().startsWith("AUTO_POS")) && PaywayFee.FEE_TYPE_LEVEL.equals(item.getFeeType())) {
            // 借记卡费率 格式：阶梯，0到1000.01 单笔百分比 和 1000.01到+∞ 单笔百分比 + 封顶值 元/笔
            if (CollUtil.isNotEmpty(item.getLevelList())) {
                switch (item.getWayCode()) {
                    case CS.PAY_WAY_CODE.UP_WAP:
                        // H5支付_银联_借记卡
                        funcInfoList.add(this.addLadderFee("H5_PAY_UNIONPAY_DEBIT", item.getLevelList().get(0).getFeeRate(), item.getLevelList().get(1).getFeeRate(), item.getMaxFee()));
                        break;
                    case CS.PAY_WAY_CODE.YSF_JSAPI:
                        // JS支付_银联_借记卡
                        funcInfoList.add(this.addLadderFee("JS_PAY_UNIONPAY_DEBIT", item.getLevelList().get(0).getFeeRate(), item.getLevelList().get(1).getFeeRate(), item.getMaxFee()));
                        break;
                    case CS.PAY_WAY_CODE.YSF_BAR:
                    case CS.PAY_WAY_CODE.UP_BAR:
                        // 商家扫码 银联_借记卡  查询是否存在产品码为MERCHANT_SCAN_UNIONPAY_DEBIT
                        boolean hasTargetObject = funcInfoList.stream().anyMatch(jsonObject -> "MERCHANT_SCAN_UNIONPAY_DEBIT".equals(jsonObject.get("productCode")));
                        if (!hasTargetObject) {
                            funcInfoList.add(this.addLadderFee("MERCHANT_SCAN_UNIONPAY_DEBIT", item.getLevelList().get(0).getFeeRate(), item.getLevelList().get(1).getFeeRate(), item.getMaxFee()));
                        }
                        break;
                    case CS.PAY_WAY_CODE.UP_QR:
                        // 用户扫码_银联_借记卡
                        funcInfoList.add(this.addLadderFee("USER_SCAN_UNIONPAY_DEBIT", item.getLevelList().get(0).getFeeRate(), item.getLevelList().get(1).getFeeRate(), item.getMaxFee()));
                        break;
                    case CS.PAY_WAY_CODE.AUTO_POS:
                        // 刷卡支付_借记卡
                        funcInfoList.add(this.addSingleAndMaxFee("POS_DEBIT", item.getLevelList().get(0).getFeeRate(), item.getMaxFee()));
                        break;
                }
            }
            // 贷记卡费率（信用卡）格式：阶梯，0到1000.01 和 1000.01到+∞ 都是单笔百分比
            if (item.getCreditCardPaywayFee() != null && CollUtil.isNotEmpty(item.getCreditCardPaywayFee().getLevelList())) {
                switch (item.getWayCode()) {
                    case CS.PAY_WAY_CODE.UP_WAP:
                        // H5支付_银联_贷记卡
                        funcInfoList.add(this.addLadderFee("H5_PAY_UNIONPAY_CREDIT", item.getCreditCardPaywayFee().getLevelList().get(0).getFeeRate(), item.getCreditCardPaywayFee().getLevelList().get(1).getFeeRate()));
                        break;
                    case CS.PAY_WAY_CODE.YSF_JSAPI:
                        // JS支付_银联_贷记卡
                        funcInfoList.add(this.addLadderFee("JS_PAY_UNIONPAY_CREDIT", item.getCreditCardPaywayFee().getLevelList().get(0).getFeeRate(), item.getCreditCardPaywayFee().getLevelList().get(1).getFeeRate()));
                        break;
                    case CS.PAY_WAY_CODE.YSF_BAR:
                    case CS.PAY_WAY_CODE.UP_BAR:
                        // 商家扫码_银联_贷记卡  查询是否存在产品码为MERCHANT_SCAN_UNIONPAY_CREDIT
                        boolean hasTargetObject = funcInfoList.stream().anyMatch(jsonObject -> "MERCHANT_SCAN_UNIONPAY_CREDIT".equals(jsonObject.get("productCode")));
                        if (!hasTargetObject) {
                            funcInfoList.add(this.addLadderFee("MERCHANT_SCAN_UNIONPAY_CREDIT", item.getCreditCardPaywayFee().getLevelList().get(0).getFeeRate(), item.getCreditCardPaywayFee().getLevelList().get(1).getFeeRate()));
                        }
                        break;
                    case CS.PAY_WAY_CODE.UP_QR:
                        // 用户扫码_银联_贷记卡
                        funcInfoList.add(this.addLadderFee("USER_SCAN_UNIONPAY_CREDIT", item.getCreditCardPaywayFee().getLevelList().get(0).getFeeRate(), item.getCreditCardPaywayFee().getLevelList().get(1).getFeeRate()));
                        break;
                    case CS.PAY_WAY_CODE.AUTO_POS:
                        // 刷卡支付_贷记卡
                        funcInfoList.add(this.addSingleFee("POS_CREDIT", item.getCreditCardPaywayFee().getLevelList().get(0).getFeeRate()));
                        break;
                }
            }
        }
    }
}
