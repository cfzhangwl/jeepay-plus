package com.jeequan.jeepay.core.interfaces.paychannel;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.entity.MchApplyment;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;

/**
 * 易宝
 *
 * @author yr
 * @site https://www.jeequan.com
 * @date 2024/07/01 10:06
 */
public interface IYeepayApplymentApiService {

    /** 商户结算卡信息修改  **/
    ChannelRetMsg modifyBankInfo(JSONObject paramJSON, String ifCode);

    /** 查询分账接收方入网进度  **/
    ChannelRetMsg queryReceiver(JSONObject paramJSON, MchApplyment dbRecord);

    /** 查询商户授权状态  **/
    ChannelRetMsg queryAuthState(JSONObject paramJSON, MchApplyment dbRecord);

    /** 提现卡查询 **/
    String queryWithdrawCardInfo(String isvNo, String mchNo, String mchAppId, String ifCode);

    /** 添加提现卡 **/
    ChannelRetMsg addWithdrawCard(String configVal, String isvNo, String mchNo, String mchAppId, String ifCode);

    /** 修改提现卡 **/
    ChannelRetMsg modifyWithdrawCard(String configVal, String isvNo, String mchNo, String mchAppId, String ifCode);

    /** 注销提现卡 **/
    ChannelRetMsg cancelWithdrawCard(String configVal, String isvNo, String mchNo, String mchAppId, String ifCode);

    /** 设置默认提现卡 **/
    boolean configDefCard(String accountNo, String mchNo, String mchAppId, String ifCode, Long updatedUid, String updatedBy);
}
