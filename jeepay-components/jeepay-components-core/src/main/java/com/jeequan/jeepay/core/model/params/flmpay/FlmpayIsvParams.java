package com.jeequan.jeepay.core.model.params.flmpay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.model.params.IsvParams;
import lombok.Data;

/**
 * 付临门支付
 */
@Data
public class FlmpayIsvParams extends IsvParams {

    /** 是否沙箱环境 */
    private Byte sandbox;
    /** 机构号 */
    private String extOrgNo;
    /** 代理商账号 */
    private String agentNo;
    /** 品牌号 */
    private String extOrgBranchId;

    /** 登陆账号 */
    private String accountNo;
    /** 通行证 */
    private String token;

    /** SHA1KEY */
    private String sha1Key;
    /** DES3KEY */
    private String des3Key;
    /** 支付URL */
    private String sendUrl;
    /** 进件请求地址 */
    private String applyMentUrl;
    /** 加密私钥 */
    private String privateKey;
    /** 解密公钥 */
    private String publicKey;


    @Override
    public String deSenData() {
        FlmpayIsvParams isvParams = this;
        return ((JSONObject) JSON.toJSON(isvParams)).toJSONString();
    }
}
