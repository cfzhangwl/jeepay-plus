package com.jeequan.jeepay.core.sms;

import com.jeequan.jeepay.core.model.smsconfig.AbstractSmsConfig;
import com.jeequan.jeepay.core.model.smsconfig.SmsBizDiyContentModel;
import com.jeequan.jeepay.core.model.smsconfig.SmsBizVercodeModel;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/***
* mocktest 短信通道
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2023/8/18 16:34
*/
@Slf4j
@Service
public class MocktestSmsHandler implements ISmsHandler {


    @Override
    public void sendVercode(SmsBizVercodeModel smsBizVercodeModel, AbstractSmsConfig smsConfig) {

    }

    @Override
    public void sendDiyContent(SmsBizDiyContentModel smsBizDiyContentModel, AbstractSmsConfig smsConfig) {


    }

    @Override
    public String querySmsInfo(AbstractSmsConfig smsConfig, String bizQueryType) {
        return null;
    }

}
