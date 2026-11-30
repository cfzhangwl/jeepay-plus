package com.jeequan.jeepay.core.interfaces.paychannel;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;

/**
 * 盛付通
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2024/2/29 9:06
 */
public interface IShengpayApplymentApiService {

    /** 结算卡变更 **/
    ChannelRetMsg changeSettleAccountCard(JSONObject paramJson);

    /** 结算卡查询 **/
    ChannelRetMsg querySettleAccountCard(JSONObject paramJson);
}
