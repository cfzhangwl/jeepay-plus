package com.jeequan.jeepay.core.model.terminal;

import lombok.Data;
import lombok.experimental.Accessors;

/***
* 终端渠道绑定设备 model
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/4/29 10:18
*/
@Data
@Accessors(chain = true)
public class TerminalChannelModel {

    public static final byte STATE_NOT_BIND = 0;
    public static final byte STATE_SUCCESS = 1;
    public static final byte STATE_FAIL = 2;

    /** 终端编号（jeepay系统内，商户自行录入的编号） **/
    private String trmNo;

    /** 渠道终端编号（ 由上游返回的数据信息 ） **/
    private String channelTrmNo;

    // 状态
    private Byte state;

    /** 错误信息 **/
    public String errInfo;


}
