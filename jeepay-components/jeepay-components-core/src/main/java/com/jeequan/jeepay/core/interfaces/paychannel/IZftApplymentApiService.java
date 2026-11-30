package com.jeequan.jeepay.core.interfaces.paychannel;

import com.jeequan.jeepay.core.entity.MchInfo;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;

/**
 * 支付宝直付通进件相关接口
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2023/10/23 15:12
 */
public interface IZftApplymentApiService {

    /** 商户号作废接口 **/
    ChannelRetMsg zftMchDelete(MchInfo mchInfo, String smId);

}
