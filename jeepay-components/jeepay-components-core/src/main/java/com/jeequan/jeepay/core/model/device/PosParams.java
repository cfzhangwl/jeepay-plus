package com.jeequan.jeepay.core.model.device;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/***
* 扫码POS  参数
*
* @author zx
* @site https://www.jeequan.com
* @date 2021/12/30 9:01
*/
@Data
public class PosParams {

    /**
     * appId
     */
    private String appId;

    /**
     * appSecret
     */
    private String appSecret;


    public String deSenData() {

        if (StringUtils.isNotBlank(this.appSecret)) {
            this.appSecret = StringKit.autoDesensitization(this.appSecret);
        }

        return JSONObject.toJSONString(this);
    }

}
