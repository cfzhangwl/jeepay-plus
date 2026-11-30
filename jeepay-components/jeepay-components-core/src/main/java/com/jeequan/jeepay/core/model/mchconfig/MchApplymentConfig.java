package com.jeequan.jeepay.core.model.mchconfig;

import com.jeequan.jeepay.core.constants.CS;
import lombok.Data;

import java.util.List;

/**
* 商户进件配置
*
* @author zx
* @site https://www.jeequan.com
* @date 2022/5/26 15:18
*/
@Data
public class MchApplymentConfig {

    // 商户进件配置管理方式
    public static String AUDIT_MODE_DEFAULT = "DEFAULT"; // 使用默认配置
    public static String AUDIT_MODE_CUSTOM = "CUSTOM"; // 自定义配置

    /** 商户进件配置管理方式  */
    private String auditMode;

    /** 商户进件是否需要运营平台预审核  */
    private Byte preAuditConfig;

    private List<MchApplymentChannelNoInfo> mchApplymentChannelNoInfoList;

    public static MchApplymentConfig init() {
        MchApplymentConfig config = new MchApplymentConfig();
        config.setAuditMode(MchApplymentConfig.AUDIT_MODE_DEFAULT); // 商户进件配置管理方式使用默认配置
        config.setPreAuditConfig(CS.NO); // 默认无需预审

        return config;
    }

    /** 获取平台配置的商户微信渠道号 **/
    public String getWxChannelNoByIfCode(String ifCode){
        if(mchApplymentChannelNoInfoList == null || mchApplymentChannelNoInfoList.isEmpty()){
            return null;
        }
        for (MchApplymentChannelNoInfo mchApplymentChannelNoInfo : mchApplymentChannelNoInfoList) {
            if(ifCode != null && ifCode.equals(mchApplymentChannelNoInfo.getIfCode())){
                return mchApplymentChannelNoInfo.getWxChannelNo();
            }
        }

        return null;
    }

    /** 获取平台配置的支付宝渠道号 **/
    public String getZfbChannelNoByIfCode(String ifCode){
        if(mchApplymentChannelNoInfoList == null || mchApplymentChannelNoInfoList.isEmpty()){
            return null;
        }
        for (MchApplymentChannelNoInfo mchApplymentChannelNoInfo : mchApplymentChannelNoInfoList) {
            if(ifCode != null && ifCode.equals(mchApplymentChannelNoInfo.getIfCode())){
                return mchApplymentChannelNoInfo.getZfbChannelNo();
            }
        }

        return null;
    }

    /** 微信渠道号配置 **/
    @Data
    static class MchApplymentChannelNoInfo{

        private String ifCode;
        private String wxChannelNo;
        private String zfbChannelNo;

    }

}
