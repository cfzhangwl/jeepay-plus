package com.jeequan.jeepay.thirdparty.device.speaker.csyzSpeaker;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.device.ISpeakerService;
import com.jeequan.jeepay.core.model.device.CsyzParams;
import com.jeequan.jeepay.core.model.device.PayOrderInfo4Device;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class CsyzSpeakerService implements ISpeakerService {
    @Override
    public void send(JSONObject deviceParams, PayOrderInfo4Device payOrderInfo) throws BizException {
        sendCustomMsg(deviceParams, payOrderInfo);
    }

    @Override
    public void sendCustomMsg(JSONObject deviceParams, PayOrderInfo4Device payOrderInfo) throws BizException {
        CsyzParams csyzParams = getCsyzParams(deviceParams);

        JSONObject reqParams = CsyzUtil.getSpeakData(csyzParams.getProviderParams().getCustomContent(), payOrderInfo);

        JSONObject resJSON = CsyzUtil.pubSample(csyzParams, reqParams);

        if (resJSON == null) {
            throw new BizException("请求失败");
        }
        if (resJSON.getIntValue("code") != 0) {
            throw new BizException(resJSON.getString("msg"));
        }

    }

    private CsyzParams getCsyzParams(JSONObject deviceParams) {
        JSONObject csyzJSON = new JSONObject();
        csyzJSON.put("providerParams", JSON.parseObject(deviceParams.getString("providerParams")));
        csyzJSON.put("deviceParams", JSON.parseObject(deviceParams.getString("deviceParams")));
        return JSONObject.parseObject(csyzJSON.toJSONString(), CsyzParams.class);
    }
}
