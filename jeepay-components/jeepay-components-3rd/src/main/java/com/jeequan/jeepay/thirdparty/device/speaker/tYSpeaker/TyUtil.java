package com.jeequan.jeepay.thirdparty.device.speaker.tYSpeaker;

import cn.hutool.core.util.IdUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.device.PayOrderInfo4Device;
import com.jeequan.jeepay.core.model.device.TyParams;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.core.utils.DateKit;
import com.jeequan.jeepay.core.utils.JeepayKit;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.Base64Utils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.TreeMap;

@Slf4j
public class TyUtil {


    /**
     * 发起post请求
     */
    public static JSONObject post(String reqUrl, TyParams tyParams, JSONObject reqParams) {

        packageCommonParams(tyParams, reqParams);

        log.info("天喻设备号：{}，请求参数：{}", tyParams.getDeviceParams().getDeviceNo(), reqParams.toJSONString());
        String responseStr = HttpUtil.createPost(reqUrl)
                .header("Content-Type", "application/json")
                .body(reqParams.toJSONString())
                .timeout(60000)
                .execute().body();
        log.info("天喻设备号：{}，返回结果：{}", tyParams.getDeviceParams().getDeviceNo(), responseStr);
        if (StringUtils.isBlank(responseStr)) {
            throw new BizException("请求失败");
        }
        return JSONObject.parseObject(responseStr);
    }

    /**
     * 获取播报内容   支持 tts 设备可以直接播报汉字语音，不支持 tts 的设备要分开传 requestData、payType
     */
    public static JSONObject getSpeakData(String customContent, PayOrderInfo4Device payOrderInfo) {
        JSONObject voiceJson = new JSONObject();

        voiceJson.put("requestData", AmountUtil.convertCent2Dollar(payOrderInfo.getAmount()));
        voiceJson.put("payType", getPayTypeCode(payOrderInfo.getWayCodeType()));
        // 防逃单播报自定义模式
        if (PayOrderInfo4Device.BOARD_TYPE_CANCEL.equals(payOrderInfo.getWayCodeType())) {
            voiceJson.put("content", "客户取消付款" + AmountUtil.convertCent2Dollar(payOrderInfo.getAmount()) + "元");
            return voiceJson;
        }
        if (PayOrderInfo4Device.BOARD_TYPE_MEMBER.equals(payOrderInfo.getWayCodeType())) {
            voiceJson.put("content", "会员余额支付" + AmountUtil.convertCent2Dollar(payOrderInfo.getAmount()) + "元");
            return voiceJson;
        }
        if (StringUtils.isNotBlank(customContent)) {
            voiceJson.put("content", customContent + AmountUtil.convertCent2Dollar(payOrderInfo.getAmount()) + "元");
        }
        return voiceJson;
    }


    /**
     * 支付方式
     */
    public static String getPayTypeCode(String wayCodeType) {
        if (CS.PAY_WAY_CODE_TYPE.WECHAT.equals(wayCodeType)) { // 微信
            return "03";
        } else if (CS.PAY_WAY_CODE_TYPE.ALIPAY.equals(wayCodeType)) { // 支付宝
            return "02";
        } else if (CS.PAY_WAY_CODE_TYPE.UNIONPAY.equals(wayCodeType)) { // 云闪付
            return "04";
        } else if (PayOrderInfo4Device.BOARD_TYPE_CANCEL.equals(wayCodeType)) {
            //取消支付
            return "10";
        } else {
            return "99";
        }
    }


    private static void packageCommonParams(TyParams tyParams, JSONObject reqParams) {
        reqParams.put("accessKeyId", tyParams.getProviderParams().getAccessKeyId());
        reqParams.put("requestId", IdUtil.getSnowflake(1, 1).nextIdStr());
        reqParams.put("timestamp", DateKit.currentTimeMillis().toString());
        reqParams.put("deviceId", tyParams.getDeviceParams().getDeviceNo());
        reqParams.put("sign", getSign(reqParams, tyParams.getProviderParams().getAccessKeySecret()));
    }

    /**
     * 生成签名字符串
     */
    public static String getSign(JSONObject params, String accessKeySecret) throws BizException {

        TreeMap<String, Object> tree = new TreeMap<>();

        // 1. 所有参数进行排序
        params.keySet().forEach(key -> {
            if (!"sign".equals(key) && StringUtils.isNotEmpty(params.get(key).toString())) {
                tree.put(key, params.get(key));
            }
        });

        //2. 拼接为 key=value&形式
        String signStr = JeepayKit.genUrlParams(tree);

        //3. 拼接appSecret
        log.info("【待加签字符串】：{}", signStr);
        return generateHmacSHA256(signStr, accessKeySecret);
    }


    public static String generateHmacSHA256(String data, String key) {
        String result = null;
        try {
            SecretKeySpec secretKey = new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(secretKey);
            result = Base64Utils.encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            e.printStackTrace();
        }
        return result;
    }

}
