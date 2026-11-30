package com.jeequan.jeepay.core.model.smsconfig;

import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/** 短信验证码的缓存存放数据  **/
@Data
@AllArgsConstructor
@Builder
public class SmsBizVercodeModel{

    /** 手机号 **/
    private String phoneNo;

    /** 验证码 **/
    private String smsVercode;

    /** 业务类型 **/
    private String smsBizType;

    /** 过期时间 **/
    private int expiredMin;


    public String toJSONString(){
        return JSON.toJSONString(this);
    }
}
