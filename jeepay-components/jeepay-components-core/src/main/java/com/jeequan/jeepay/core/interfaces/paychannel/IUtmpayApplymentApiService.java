package com.jeequan.jeepay.core.interfaces.paychannel;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;

/***
* 商户进件配置接口
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/12/30 11:36
*/
public interface IUtmpayApplymentApiService {

    ChannelRetMsg getMchPartner(String apiCode, String isvNo, String mchNo, String mchAppId);

    ChannelRetMsg mchPayConfAdd(JSONObject configJSON, String isvNo, String mchNo, String mchAppId);

}
