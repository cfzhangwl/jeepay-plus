package com.jeequan.jeepay.thirdparty.device.speaker.tYSpeaker;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.device.ISpeakerService;
import com.jeequan.jeepay.core.model.device.PayOrderInfo4Device;
import com.jeequan.jeepay.core.model.device.TyParams;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class TySpeakerService implements ISpeakerService {

    private static final String REQ_URL_TEST = "https://voicetest.tysmartpos.com/api/bank/pushmsg";
    private static final String REQ_URL = "https://voice.tysmartpos.com/api/bank/pushmsg";

    @Override
    public void send(JSONObject deviceParams, PayOrderInfo4Device payOrderInfo) throws BizException {
        sendCustomMsg(deviceParams, payOrderInfo);
    }

    @Override
    public void sendCustomMsg(JSONObject deviceParams, PayOrderInfo4Device payOrderInfo) throws BizException {
        TyParams tyParams = getTyParams(deviceParams);

        JSONObject reqParams = TyUtil.getSpeakData(tyParams.getProviderParams().getCustomContent(), payOrderInfo);

        JSONObject resJSON = TyUtil.post(REQ_URL, tyParams, reqParams);

        if (resJSON == null) {
            throw new BizException("请求失败");
        }
        if (!resJSON.getString("code").equals("0000")) {
            throw new BizException(resJSON.getString("msg"));
        }

    }

    private TyParams getTyParams(JSONObject deviceParams) {
        JSONObject csyzJSON = new JSONObject();
        csyzJSON.put("providerParams", JSON.parseObject(deviceParams.getString("providerParams")));
        csyzJSON.put("deviceParams", JSON.parseObject(deviceParams.getString("deviceParams")));
        return JSONObject.parseObject(csyzJSON.toJSONString(), TyParams.class);
    }
}
