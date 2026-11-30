package com.jeequan.jeepay.core.interfaces.paychannel;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.entity.ChannelRequestHistory;
import com.jeequan.jeepay.core.entity.MchApplyment;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.tuple.MutablePair;

/***
* 商户进件接口
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/12/30 11:36
*/
public interface IYsApplymentApiService {

    /** 图片上传 **/
    MchApplyment uploadImg(MchApplyment mchApplyment);

    /** 提交审核 **/
    MchApplyment attachConfirm(MchApplyment mchApplyment);

    /** 合同签约申请 **/
    MchApplyment signApply(JSONObject reqParamJSON, MchApplyment mchApplyment);

    /** 签约重发 **/
    MchApplyment signSendAgain(JSONObject reqParamJSON, MchApplyment mchApplyment);

    /** 合同签约查询 **/
    MchApplyment signQuery(MchApplyment dbRecord);

    /** 支付费率配置 **/
    MchApplyment payRateConfig(JSONObject reqParamJSON, MchApplyment mchApplyment);

    /** 支付宝实名认证申请单提交 **/
    ChannelRetMsg aliSubmitAuth(MchApplyment mchApplyment);

    /** 微信实名认证申请单提交 **/
    ChannelRetMsg wxSubmitAuth(MchApplyment mchApplyment);

    MutablePair<String, Object> channelNotifyParseParams(HttpServletRequest request, JSONObject reqParamJSON, String ifCode);

    ChannelRetMsg channelDoNotify(HttpServletRequest request, Object params, ChannelRequestHistory requestHistory, MchAppConfigContext mchAppConfigContext);
}
