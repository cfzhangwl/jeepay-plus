package com.jeequan.jeepay.core.interfaces.paychannel;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;

/**
 * 嘉联
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2025/1/8 17:17
 */
public interface IJlpayApplymentApiService {


    /** 方法中转 **/
    ChannelRetMsg methodsCheck(JSONObject paramJson, String method);

    /** 查询商户基本信息  **/
    ChannelRetMsg queryChannelMchInfo(JSONObject paramJson, String method);

    /** 商户结算规则修改 **/
    ChannelRetMsg channelMchSettRuleModify(JSONObject paramJson, String method);

    /** 申请单查询 **/
    ChannelRetMsg accessIncomingQuery(JSONObject paramJson, String method);
}
