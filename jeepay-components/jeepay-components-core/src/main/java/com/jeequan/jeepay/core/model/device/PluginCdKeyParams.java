package com.jeequan.jeepay.core.model.device;

import lombok.Data;

/***
* 收银插件  激活码参数
*
* @author zx
* @site https://www.jeequan.com
* @date 2021/12/30 9:01
*/
@Data
public class PluginCdKeyParams {

    /**
     * 激活码， 8-16数字
     */
    private String cdKey;

    /**
     * 有效期止，0-长期
     */
    private String expiredTime;

    /**
     * 激活时间
     */
    private String activeTime;

    /**
     * 解除激活时间
     */
    private String deActiveTime;

}
