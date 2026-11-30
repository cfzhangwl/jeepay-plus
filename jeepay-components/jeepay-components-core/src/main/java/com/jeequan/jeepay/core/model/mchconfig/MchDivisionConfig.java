package com.jeequan.jeepay.core.model.mchconfig;

import lombok.Data;

/**
* 商户分账设置model
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/5/26 15:18
*/
@Data
public class MchDivisionConfig {

    /** 计算分账金额的分账基数规则： ORDER_AMOUNT-订单金额， INCOME_AMOUNT-入账金额（订单金额-手续费）  **/
    public static final String CAL_BASE_AMOUNT_TYPE_ORDER_AMOUNT = "ORDER_AMOUNT";
    public static final String CAL_BASE_AMOUNT_TYPE_INCOME_AMOUNT = "INCOME_AMOUNT";

    /** 模板分账规则是否使用商户默认规则： DEFAULT-使用商户规则， CUSTOM-自定义规则 **/
    public static final String USE_TEMPLATE_DIVISION_CONFIG_DEFAULT = "DEFAULT";
    public static final String USE_TEMPLATE_DIVISION_CONFIG_CUSTOM = "CUSTOM";

    /** 订单初始分账模式：0-该笔订单不允许分账, 1-支付成功按配置自动完成分账, 2-商户手动分账(解冻商户金额) */
    private Byte divisionMode;

    /** 商户拥有权限  */
    private Byte mchDivisionEntFlag;

    /** 商户余额分账权限  */
    private Byte mchBalanceDivisionEntFlag;

    /** 全局自动分账规则 */
    private AutoDivisionRule autoDivisionRules;

    /** 计算分账金额基数的类型， 如果为空 默认为：INCOME_AMOUNT-入账金额  */
    private String calBaseAmountType;

    /** 全局自动分账规则  */
    @Data
    public static class AutoDivisionRule{

        /** 模板分账规则是否使用商户默认规则  */
        private String useTemplateDivisionConfig;

        /** 自动分账最低金额  */
        private Long amountLimit;

        /** 延迟时间 */
        private Integer delayTime;

    }

}
