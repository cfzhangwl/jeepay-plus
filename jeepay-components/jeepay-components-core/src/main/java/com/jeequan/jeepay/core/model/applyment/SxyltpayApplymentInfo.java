package com.jeequan.jeepay.core.model.applyment;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;
import java.util.List;

@Data
public class SxyltpayApplymentInfo extends ApplymentBasicInfo{

    /** 注册手机号 **/
    protected String legalPersonPhone;
    /** 银行预留手机号 */
    protected String bankMobile;

    /** areaInfo格式：名称_地区码 解析地区中的地区码 */
    public String covertAreaCode(String areaInfo) {
        if (StringUtils.isNotEmpty(areaInfo)) {
            String[] areaNameAndCode = areaInfo.split("_");
            return areaNameAndCode.length > 1 ? areaNameAndCode[1] : null;
        }
        return null;
    }

    /** areaInfo格式：名称_地区码 解析地区中的地区名称 */
    public String covertAreaName(String areaInfo) {
        if (StringUtils.isNotEmpty(areaInfo)) {
            return areaInfo.split("_")[0];
        }
        return null;
    }

    /** 费率转换 **/
    public JSONObject convertApplymentPayFee() {
        JSONObject feeJsonObject = new JSONObject();
        List<PaywayFee> paywayFeeList = this.paywayFeeList;
        // 费率设置列表
        if (paywayFeeList != null && CollectionUtils.isNotEmpty(paywayFeeList)) {
            paywayFeeList.stream().forEach(item -> {
                // 阶梯费率
                if ((item.getWayCode().startsWith("OUT_")) && PaywayFee.FEE_TYPE_LEVEL.equals(item.getFeeType())) {
                    // 借记卡费率
                    if (CollUtil.isNotEmpty(item.getLevelList())) {
                        // 借记卡费率(≤1000元) 单位%
                        feeJsonObject.put("card_debit_rate", convertRate(item.getLevelList().get(0).getFeeRate()));
                    }
                    // 贷记卡费率（信用卡）
                    if (item.getCreditCardPaywayFee() != null && CollUtil.isNotEmpty(item.getCreditCardPaywayFee().getLevelList())) {
                        // 贷记卡费率
                        feeJsonObject.put("card_credit_rate", convertRate(item.getCreditCardPaywayFee().getLevelList().get(0).getFeeRate()));
                    }
                }
            });
        }
        return feeJsonObject;
    }

    // 0.6 表示0.6%
    public static String convertRate(BigDecimal rate) {
        return rate == null ? null : String.valueOf(rate.multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP));
    }
}
