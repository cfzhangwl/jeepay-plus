package com.jeequan.jeepay.thirdparty.device.speaker.csyzSpeaker;

import cn.hutool.core.util.IdUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSONObject;
import com.aliyun.iot20180120.Client;
import com.aliyun.iot20180120.models.PubRequest;
import com.aliyun.iot20180120.models.PubResponse;
import com.aliyun.tea.TeaModel;
import com.aliyun.teaopenapi.models.Config;
import com.google.gson.Gson;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.device.CsyzParams;
import com.jeequan.jeepay.core.model.device.PayOrderInfo4Device;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.core.utils.DateKit;
import com.jeequan.jeepay.core.utils.JeepayKit;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.Base64Utils;

import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Base64;
import java.util.Locale;
import java.util.TreeMap;

@Slf4j
public class CsyzUtil {

    private static final String REQ_URL_TEST = "https://voicetest.tysmartpos.com/api/bank/pushmsg";
    private static final String REQ_URL = "https://voice.tysmartpos.com/api/bank/pushmsg";

    /**
     * 发送Topic消息到设备
     */
    public static JSONObject pubSample(CsyzParams csyzParams, JSONObject reqParams) {
        try {
            // 参数配置类型
            String paramsType = csyzParams.getProviderParams().getParamsType();

            // 若配置不为空且为0，请求方式为HTTP请求
            if ("0".equals(paramsType)) {
                JSONObject resJSON = post(REQ_URL_TEST, csyzParams, reqParams);

                if (resJSON == null) {
                    throw new BizException("请求失败");
                }
                if (!resJSON.getString("code").equals("0000")) {
                    throw new BizException(resJSON.getString("msg"));
                }

                return resJSON;
            }else {
                String commonParams = packageCommonParams(csyzParams, reqParams);

                log.info("传盛语智设备号：{}，请求参数：{}", csyzParams.getDeviceParams().getDeviceNo(), reqParams.toJSONString());
                // 使用AK&SK初始化账号Client
                Config config = new Config().setAccessKeyId(csyzParams.getProviderParams().getAccessKey()).setAccessKeySecret(csyzParams.getProviderParams().getAccessSecret()).setRegionId("cn-shanghai");
                Client client = new Client(config);
                //向指定Topic发布消息
                PubRequest request = new PubRequest()
                        .setIotInstanceId(csyzParams.getProviderParams().getIotInstanceId())
                        .setProductKey(csyzParams.getProviderParams().getProductKey())
                        .setMessageContent(commonParams)
                        .setTopicFullName("/" + csyzParams.getProviderParams().getProductKey() + "/" + csyzParams.getDeviceParams().getDeviceNo() + "/user/boardcast")
                        .setQos(0);

                PubResponse response = client.pub(request);
                log.info("传盛语智设备号：{}，返回结果：{}", csyzParams.getDeviceParams().getDeviceNo(), new Gson().toJson(response.getBody()));
                return JSONObject.parseObject(JSONObject.toJSONString(TeaModel.buildMap(response)));
            }

        } catch (Exception e) {
            log.error(e.getMessage());
            throw new BizException("请求失败");
        }
    }

    /**
     * 获取播报内容   pay_state：0-未支付（预推，唤醒播报）  1-已支付 2-取消支付
     */
    public static JSONObject getSpeakData(String customContent, PayOrderInfo4Device payOrderInfo) {
        JSONObject voiceJson = new JSONObject();
        voiceJson.put("amount", AmountUtil.convertCent2Dollar(payOrderInfo.getAmount()));
        voiceJson.put("pay_type", getPayTypeCode(payOrderInfo.getWayCodeType()));
        // 防逃单播报走自定义模式
        if (PayOrderInfo4Device.BOARD_TYPE_CANCEL.equals(payOrderInfo.getWayCodeType())) {
            voiceJson.put("pay_state", 2);
            voiceJson.put("pay_content", "客户取消付款" + AmountUtil.convertCent2Dollar(payOrderInfo.getAmount()) + "元");
            return voiceJson;
        }
        if (StringUtils.isNotBlank(customContent)) {
            // 配置了自定义播报内容
            voiceJson.put("pay_state", 1);
            voiceJson.put("pay_type", 0);
            voiceJson.put("pay_content", customContent + AmountUtil.convertCent2Dollar(payOrderInfo.getAmount()) + "元");
        }else {
            // 未配置 自定义播报内容，走默认播报语音
            voiceJson.put("pay_state", 1);
            voiceJson.put("pay_type", getPayTypeCode(payOrderInfo.getWayCodeType()));  //1-收款成功   2-支付宝收款成功  3-微信收款成功
            voiceJson.put("pay_content", AmountUtil.convertCent2Dollar(payOrderInfo.getAmount()) + "元");
        }

        return voiceJson;
    }


    /**
     * 支付方式
     */
    public static Integer getPayTypeCode(String wayCodeType) {
        if (CS.PAY_WAY_CODE_TYPE.WECHAT.equals(wayCodeType)) { // 微信
            return 3;
        } else if (CS.PAY_WAY_CODE_TYPE.ALIPAY.equals(wayCodeType)) { // 支付宝
            return 2;
        } else if (CS.PAY_WAY_CODE_TYPE.UNIONPAY.equals(wayCodeType)) { // 云闪付
            return 4;
        } else if(PayOrderInfo4Device.BOARD_TYPE_MEMBER.equals(wayCodeType)){ //会员支付
            return 5;
        }
        else {
            // TTS交易播报
            return 0;
        }
    }


    private static String packageCommonParams(CsyzParams csyzParams, JSONObject reqParams) {
        reqParams.put("charset", "utf-8");
        reqParams.put("msg_id", IdUtil.getSnowflake(1,1).nextIdStr());
        reqParams.put("timestamp", DateKit.currentTimeMillis());
        reqParams.put("version", "V1.0");  //请求ID 唯一
        String data = reqParams.toString();
        try {
            String des3Code = csyzParams.getProviderParams().getDes3Code();
            byte[] key = hexStringToByteArray(des3Code);
            byte[] gbkBytes = data.getBytes("GBK");
            byte[] encryptedBytes = encrypt(gbkBytes, key);

            //拼接发送内容{byte数组转16进账字符串}
            String sendHex = String.format("{%s}", bytesToHex(encryptedBytes));
            byte[] sendBytes = sendHex.getBytes();
            // 对字节数组进行Base64编码
            return Base64.getEncoder().encodeToString(sendBytes);
        } catch (Exception e) {
            throw new BizException(e.getMessage());
        }
    }

    //3des加密
    public static byte[] encrypt(byte[] plainBytes, byte[] keyBytes) throws Exception {
        int len = 8 - (plainBytes.length % 8);
        byte[] data = appendBytes(plainBytes, len, (byte) 0x00);
        SecretKeySpec secretKeySpec = new SecretKeySpec(keyBytes, "DESede");
        Cipher cipher = Cipher.getInstance("DESede/ECB/NoPadding");
        cipher.init(Cipher.ENCRYPT_MODE, secretKeySpec);

        return cipher.doFinal(data);
    }

    public static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            // 将低四位和高四位转换为十六进制字符
            char hexHigh = Character.forDigit((b & 0xF0) >> 4, 16);
            char hexLow = Character.forDigit(b & 0x0F, 16);
            // 添加到StringBuilder中
            sb.append(hexHigh);
            sb.append(hexLow);
        }
        return sb.toString().toUpperCase(Locale.ROOT);
    }


    public static byte[] appendBytes(byte[] originalArray, int numZeroesToAppend, byte b) {
        byte[] newArray = new byte[originalArray.length + numZeroesToAppend];
        System.arraycopy(originalArray, 0, newArray, 0, originalArray.length);
        Arrays.fill(newArray, originalArray.length, newArray.length, (byte) b);
        return newArray;
    }

    public static byte[] hexStringToByteArray(String s) {
        int len = s.length();
        byte[] data = new byte[len / 2];
        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(s.charAt(i), 16) << 4)
                    + Character.digit(s.charAt(i + 1), 16));
        }
        return data;
    }


    /**
     * 发起post请求
     */
    public static JSONObject post(String reqUrl, CsyzParams csyzParams, JSONObject reqParams) {

        packageCommonParamsHttp(csyzParams, reqParams);

        log.info("传盛语智设备号：{}，请求参数：{}", csyzParams.getDeviceParams().getDeviceNo(), reqParams.toJSONString());
        String responseStr = HttpUtil.createPost(reqUrl)
                .header("Content-Type", "application/json")
                .body(reqParams.toJSONString())
                .timeout(60000)
                .execute().body();
        log.info("传盛语智设备号：{}，返回结果：{}", csyzParams.getDeviceParams().getDeviceNo(), responseStr);
        if (StringUtils.isBlank(responseStr)) {
            throw new BizException("请求失败");
        }
        return JSONObject.parseObject(responseStr);
    }

    private static void packageCommonParamsHttp(CsyzParams csyzParams, JSONObject reqParams) {
        reqParams.put("accessKeyId", csyzParams.getProviderParams().getAccessKeyId());
        reqParams.put("requestId", IdUtil.getSnowflake(1, 1).nextIdStr());
        reqParams.put("timestamp", DateKit.currentTimeMillis().toString());
        reqParams.put("deviceId", csyzParams.getDeviceParams().getDeviceNo());
        reqParams.put("sign", getSign(reqParams, csyzParams.getProviderParams().getAccessKeySecret()));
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
