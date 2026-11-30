package com.jeequan.jeepay.core.model;

import lombok.Data;

/**
 * 系统 隐私政策与服务协议配置
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/2/16 14:40
 */
@Data
public class DBTreatyConfig {

    /** 隐私政策 */
    private String privacyPolicy;

    /** 服务协议  */
    private String serviceAgreement;

    /** 隐私政策 */
    private String agentPrivacyPolicy;

    /** 服务协议  */
    private String agentServiceAgreement;

    /** 隐私政策 */
    private String storePrivacyPolicy;

    /** 服务协议  */
    private String storeServiceAgreement;

}

