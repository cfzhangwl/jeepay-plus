package com.jeequan.jeepay.core.model.mchconfig;

import com.jeequan.jeepay.core.constants.CS;
import lombok.Data;

/**
* 渠道提现配置
*
* @author zx
* @site https://www.jeequan.com
* @date 2022/5/26 15:18
*/
@Data
public class ChannelCashoutConfig {

    /** 是否开启提现管理  */
    private Byte openCashoutState;

    /** 是否允许商户设置自动提现规则  */
    private Byte autoCashoutConfig;

    /** 是否允许商户手动提现  */
    private Byte handCashout;

    public static ChannelCashoutConfig init() {
        ChannelCashoutConfig config = new ChannelCashoutConfig();
        config.setOpenCashoutState(CS.NO);
        config.setAutoCashoutConfig(CS.NO);
        config.setHandCashout(CS.NO);

        return config;
    }

}
