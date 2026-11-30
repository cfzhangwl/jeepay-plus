package com.jeequan.jeepay.core.model.device;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/***
* 厂商设备参数   传盛语智
*
* @author zx
* @site https://www.jeequan.com
* @date 2021/12/30 9:01
*/
@Data
public class CsyzParams extends DeviceParams {

    public ProviderParams providerParams;

    public DeviceParams deviceParams;

    public BizConfigParams bizConfigParams;

    public CsyzParams(ProviderParams providerParams) {
        this.providerParams = providerParams;
    }

    public CsyzParams(ProviderParams providerParams, DeviceParams deviceParams, BizConfigParams bizConfigParams) {
        this.providerParams = providerParams;
        this.deviceParams = deviceParams;
        this.bizConfigParams = bizConfigParams;
    }

    @Data
    public static class ProviderParams {
        /**
         * accessKey
         */
        private String accessKey;

        /**
         * accessSecret
         */
        private String accessSecret;

        /**
         * des3Code
         */
        private String des3Code;

        /**
         * 实例ID
         */
        private String iotInstanceId;

        /**
         * 产品ID
         */
        private String productKey;

        /**
         * 支付成功语音播报内容
         */
        private String customContent;


        /**
         * 配置参数类型 0-HTTP方式 1-MQTT方式
         */
        private String paramsType;

        /**
         * accessKeyId
         */
        private String accessKeyId;

        /**
         * accessKeySecret
         */
        private String accessKeySecret;

    }

    @Data
    public static class DeviceParams {

        /**
         * 设备号
         */
        private String deviceNo;

    }

    @Data
    public static class BizConfigParams {

    }

    @Override
    public String deSenData() {
        ProviderParams params = this.getProviderParams();
        if (params != null && StringUtils.isNotBlank(params.getAccessSecret())) {
            params.setAccessSecret(StringKit.autoDesensitization(params.getAccessSecret()));
        }
        if (params != null && StringUtils.isNotBlank(params.getAccessKeySecret())) {
            params.setAccessKeySecret(StringKit.autoDesensitization(params.getAccessKeySecret()));
        }

        return JSONObject.toJSONString(params);
    }

}
