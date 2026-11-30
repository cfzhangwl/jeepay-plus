package com.jeequan.jeepay.core.interfaces.paychannel;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;

/*
 * 泸州银行
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2025/2/10 14:08
 */
public interface ILzccbpayApplymentApiService {

    /** 获取SM4 **/
    ChannelRetMsg refreshSM4Key(JSONObject paramJson);
}
