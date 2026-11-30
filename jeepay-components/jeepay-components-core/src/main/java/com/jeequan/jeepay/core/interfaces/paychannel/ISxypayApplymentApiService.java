package com.jeequan.jeepay.core.interfaces.paychannel;

import com.jeequan.jeepay.core.entity.MchApplyment;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;

/*
 * 首信易
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2024/4/17 14:06
 */
public interface ISxypayApplymentApiService {


    /** 查询实名报备  **/
    ChannelRetMsg queryReport(MchApplyment mchApplyment);

    /** 微信实名报备  **/
    ChannelRetMsg wechatReport(MchApplyment mchApplyment);

    /** 支付宝实名报备  **/
    ChannelRetMsg alipayReport(MchApplyment mchApplyment);

    /** 微信实名认证  **/
    ChannelRetMsg wechatRealName(MchApplyment mchApplyment);

    /** 支付宝实名认证  **/
    ChannelRetMsg alipayRealName(MchApplyment mchApplyment);

    /** 支付宝&微信实名认证同步执行  **/
    ChannelRetMsg signRequestAll(MchApplyment mchApplyment);
}
