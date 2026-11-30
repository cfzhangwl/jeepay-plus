package com.jeequan.jeepay.core.interfaces.paychannel;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;

/*
 * 沧州银行
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2024/4/10 14:46
 */
public interface IBankczpayApplymentApiService {

    /** 商户与平台信息交换 **/
    ChannelRetMsg infoExchange(JSONObject paramJson);
}
