package com.jeequan.jeepay.core.model.params.cibpay;

/**
 * 兴业配置
 *
 * @author 独孤伶俜
 * &#064;site  <a href="https://www.jschpay.com">jschpay</a>
 * &#064;date  2023年04月26日11:28:43
 */
public class CibpayConfig {
    public static String BASE_URL_PAY = "https://open.cibfintech.com"; // 支付正式域名
    public static String BASE_URL_PAY_TEST = "https://open.test.cibfintech.com"; // 支付测试域名




    public static String getPayBaseUrl(Byte sandBox) {
        return sandBox == null || sandBox == 0 ? BASE_URL_PAY : BASE_URL_PAY_TEST;
    }


}
