package com.jeequan.jeepay.core.model.params.sqbpay;
/**
 * 收钱吧 通用配置信息
 */
public class SqbpayConfig {
    //接口名称
    public static String API_DOMAIN = "https://vsi-api.shouqianba.com";     //收钱吧接入域名
    public static String TERMINAL_CHECKIN = "/terminal/checkin";            //签到
    public static String UPAY_V2_PAY = "/upay/v2/pay";                      //付款码支付
    public static String UPAY_V2_PRECREATE = "/upay/v2/precreate";          //预下单支付
    public static String UPAY_V2_REFUND = "/upay/v2/refund";                //退款
    public static String UPAY_V2_CANCEL = "/upay/v2/cancel";                //撤单
    public static String UPAY_V2_QUERY = "/upay/v2/query";                  //查询
    public static String TERMINAL_ACTIVATE = "/terminal/activate";          //激活接口

    public static String RESPONSE_STATE_SUCCESS = "200";                    //成功响应状态

    public static String RESPONSE_PAY_STATE_SUCCESS = "PAY_SUCCESS";          //订单成功状态
    public static String RESPONSE_PAY_STATE_ING = "PAY_IN_PROGRESS";          //订单支付中
    public static String RESPONSE_PAY_STATE_FAIL = "PAY_FAIL";          //订单交易失败
    public static String RESPONSE_PAY_STATE_INVALID_PARAMS = "INVALID_PARAMS";          //订单支付失败

    public static String RESPONSE_PRECREATE_SUCCESS = "PRECREATE_SUCCESS";          //订单预下单成功

    //网关地址
    public static String GATEWAY= "https://qr.shouqianba.com/gateway";



}
