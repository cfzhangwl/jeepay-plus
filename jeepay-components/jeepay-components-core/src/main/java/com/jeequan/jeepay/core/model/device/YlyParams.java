package com.jeequan.jeepay.core.model.device;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/***
 * 厂商设备参数   易联云
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2021/12/30 9:01
 */
@Data
public class YlyParams extends DeviceParams {

    public ProviderParams providerParams;

    public DeviceParams deviceParams;

    public BizConfigParams bizConfigParams;

    public YlyParams(ProviderParams providerParams) {
        this.providerParams = providerParams;
    }

    public YlyParams(ProviderParams providerParams, DeviceParams deviceParams, BizConfigParams bizConfigParams) {
        this.providerParams = providerParams;
        this.deviceParams = deviceParams;
        this.bizConfigParams = bizConfigParams;
    }

    /** 一级关键字 **/
    public static final String BASE_CLASS_CLASS_A = "classA";
    /** 二级关键字 **/
    public static final String BASE_CLASS_CLASS_B = "classB";

    /** 关键词白名单 **/
    public static final String KEYWORDS_CONFIG_WHITE = "white";
    /** 关键词黑名单 **/
    public static final String KEYWORDS_CONFIG_BLACK = "black";

    /** 支付关键词 **/
    public static final String SET_KEYWORDS_KEY_ORDER_PAYMENT = "order_payment";
    /** 重打关键词 **/
    public static final String SET_KEYWORDS_KEY_ORDER_ID = "order_id";
    /** 退款关键词 **/
    public static final String SET_KEYWORDS_KEY_ORDER_REFUND = "order_refund";
    /** 特定关键词 **/
    public static final String SET_KEYWORDS_KEY_ORDER_NON_PAYMENT = "order_non_payment";
    /** 白名单 **/
    public static final String SET_KEYWORDS_TYPE_WHITE_LIST = "white_list";
    /** 白名单二级 **/
    public static final String SET_KEYWORDS_TYPE_TWO_WHITE_LIST = "two_white_list";
    /** 黑名单 **/
    public static final String SET_KEYWORDS_TYPE_BLACK_LIST = "black_list";
    /** 黑名单二级 **/
    public static final String SET_KEYWORDS_TYPE_TWO_BLACK_LIST = "two_black_list";

    @Data
    public static class ProviderParams {
        /**
         * clientId
         */
        private String clientId;

        /**
         * clientSecret
         */
        private String clientSecret;

        /**
         * accessToken
         */
        private String accessToken;

        /**
         * pushMsgKey 推送应用公钥
         */
        private String pushPublicKey;

        /**
         * pushMsgKey 易联云公钥
         */
        private String platPublicKey;

    }

    @Data
    public static class DeviceParams {

        /** 设备号 **/
        private String deviceNo;

        /** 终端秘钥 **/
        private String deviceKey;

        /** 是否配置打印机参数 0-不配置 1-配置 **/
        private Byte configFlag;

        /** 选择配置的软件厂商 **/
        private String softProvider;

        /** 打印LOGO配置 **/
        private String printSetIcon;

        // https://www.kancloud.cn/ly6886/oauth-api/3208324
        /** 【高级设置】 USB打印设置 0=直接打印；1=扫码支付后打印 **/
        private Byte usbPrintMode;
        /** 【高级设置】 USB输入方式设置 0=键盘输入；1=刷脸或扫码设备输入 **/
        private Byte usbInputMode;
        /** 【高级设置】 扫码输出设置 0=输出到服务器；1=输出到收银机 **/
        private Byte cameraDecodeTxMode;

        // https://www.kancloud.cn/ly6886/oauth-api/3208323
        /** 【推送开关设置】 推送开关 open=开启；close=关闭 **/
        private Byte qrPushStatus;

        // https://www.kancloud.cn/ly6886/oauth-api/3198288
        /** 【关键词设置】 支付 **/
        private KeywordsConfig payment;
        /** 【关键词设置】 重打 **/
        private KeywordsConfig reprint;
        /** 【关键词设置】 退款 **/
        private KeywordsConfig refund;
        /** 【关键词设置】 特定 **/
        private KeywordsConfig specific;
    }

    @Data
    public static class BizConfigParams {

        /**
         * 打印联数
         */
        private Integer printNum;

        /**
         * 打印机模式
         */
        private Byte printMode;

    }

    @Override
    public String deSenData() {
        ProviderParams params = this.getProviderParams();
        if (params != null && StringUtils.isNotBlank(params.getClientSecret())) {
            params.setClientSecret(StringKit.autoDesensitization(params.getClientSecret()));
        }
        if (params != null && StringUtils.isNotBlank(params.getAccessToken())) {
            params.setAccessToken(StringKit.autoDesensitization(params.getAccessToken()));
        }
        if (params != null && StringUtils.isNotBlank(params.getPushPublicKey())) {
            params.setPushPublicKey(StringKit.autoDesensitization(params.getPushPublicKey()));
        }
        if (params != null && StringUtils.isNotBlank(params.getPlatPublicKey())) {
            params.setPlatPublicKey(StringKit.autoDesensitization(params.getPlatPublicKey()));
        }

        return JSONObject.toJSONString(params);
    }

    /** 白名单、黑名单 **/
    @Data
    public static class BaseClass {
        // 一级
        private String classA;
        // 二级
        private String classB;
        // 说明
        private String label;
    }

    /** 关键字配置 **/
    @Data
    public static class KeywordsConfig {
        // 白名单
        private BaseClass white;
        // 黑名单
        private BaseClass black;
    }

    public static JSONObject getClassValue(KeywordsConfig config, String keywordsType) {
        JSONObject configJson = (JSONObject) JSON.toJSON(config);
        if (config != null && StringUtils.isNotEmpty(configJson.getString(keywordsType))) {
            return configJson.getJSONObject(keywordsType);
        }
        return null;
    }
}
