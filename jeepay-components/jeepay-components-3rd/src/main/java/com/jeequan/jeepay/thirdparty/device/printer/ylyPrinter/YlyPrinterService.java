/*
 * Copyright (c) 2021-2031, 河北计全科技有限公司 (https://www.jeequan.com & jeequan@126.com).
 * <p>
 * Licensed under the GNU LESSER GENERAL PUBLIC LICENSE 3.0;
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.gnu.org/licenses/lgpl.html
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.jeequan.jeepay.thirdparty.device.printer.ylyPrinter;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.device.IPrinterService;
import com.jeequan.jeepay.core.model.device.DeviceParams;
import com.jeequan.jeepay.core.model.device.PayOrderInfo4Device;
import com.jeequan.jeepay.core.model.device.YlyParams;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.thirdparty.device.printer.ylyPrinter.sdk.RequestMethod;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Arrays;

/*
 * 云打印厂商： 易联云
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2023/4/11 16:36
 */
@Slf4j
@Service
public class YlyPrinterService implements IPrinterService {

    @Override
    public void send(JSONObject deviceParams, PayOrderInfo4Device payOrderInfo) throws BizException {
        YlyParams ylyParams = getParams(deviceParams);
        // 设备信息
        YlyParams.DeviceParams printConfig = ylyParams.getDeviceParams();
        // 厂商信息
        YlyParams.ProviderParams providerParams = ylyParams.getProviderParams();

        String content = "";
        // 打印内容
        String contentPrint = createMessage(payOrderInfo, providerParams);

        if (PayOrderInfo4Device.BOARD_TYPE_CANCEL.equals(payOrderInfo.getWayCodeType())) {
            content = "<VI>039</VI><VI>043</VI><VD>"+AmountUtil.convertCent2Dollar(payOrderInfo.getAmount())+"</VD><VI>032</VI>";
        }else {
            content = getPayTypeCode(payOrderInfo.getWayCodeType()) + "<VI>041</VI><VI>031</VI><VD>"+AmountUtil.convertCent2Dollar(payOrderInfo.getAmount())+"</VD><VI>032</VI>";
        }

        // 仅播报
        if (ylyParams.getBizConfigParams().getPrintMode() == DeviceParams.MODE_SPEAK) {
            RequestMethod.getInstance().printIndex(providerParams, printConfig, content, payOrderInfo.getPayOrderId());
        }
        // 仅打印
        else if (ylyParams.getBizConfigParams().getPrintMode() == DeviceParams.MODE_PRINT) {
            RequestMethod.getInstance().printIndex(providerParams, printConfig, contentPrint, payOrderInfo.getPayOrderId());
        }
        // 打印并播报
        else {
            // 播报+打印结果
            content = content + contentPrint;
            RequestMethod.getInstance().printIndex(providerParams, printConfig, content, payOrderInfo.getPayOrderId());
        }

        // 打印联数
        int printNum = ylyParams.getBizConfigParams().getPrintNum() != null ? ylyParams.getBizConfigParams().getPrintNum() : 1;
        if (printNum > 1) {
            // 遍历打印
            for (int i = 1; i < printNum; i++) {
                RequestMethod.getInstance().printIndex(providerParams, printConfig, contentPrint, payOrderInfo.getPayOrderId());
            }
        }

    }

    @Override
    public void sendCustomMsg(JSONObject deviceParams, PayOrderInfo4Device payOrderInfo) throws BizException {}

    @Override
    public String addPrinter(JSONObject deviceParams) {

        try {
            YlyParams ylyParams = getParams(deviceParams);
            // 设备信息
            YlyParams.DeviceParams printConfig = ylyParams.getDeviceParams();
            // 厂商信息
            YlyParams.ProviderParams providerParams = ylyParams.getProviderParams();

            // 解绑&取消授权
            RequestMethod.getInstance().printerDeletePrinter(providerParams, printConfig);

            // 绑定设备
            Thread.sleep(1000);
            RequestMethod.getInstance().addPrinter(providerParams, printConfig);

            // 设置打印logo (配置参数不为空)
            if (StringUtils.isNotEmpty(printConfig.getPrintSetIcon())) {
                // logo设置
                Thread.sleep(1000);
                RequestMethod.getInstance().printSetIcon(providerParams, printConfig);
            }else {
                // logo删除
                Thread.sleep(1000);
                RequestMethod.getInstance().printDeleteIcon(providerParams, printConfig);
            }

            // 推送开关配置
            if (printConfig.getQrPushStatus() != null) {
                // 高级配置更新
                Thread.sleep(1000);
                RequestMethod.getInstance().printerPushSwitch(providerParams, printConfig, printConfig.getQrPushStatus());
            }

            // 高级设置 - usb打印设置
            if (printConfig.getUsbPrintMode() != null || printConfig.getUsbInputMode() != null || printConfig.getCameraDecodeTxMode() != null) {
                // 高级配置更新
                Thread.sleep(1000);
                RequestMethod.getInstance().printerSetting(providerParams, printConfig, printConfig.getUsbPrintMode(), printConfig.getUsbInputMode(), printConfig.getCameraDecodeTxMode());
            }

        }catch (BizException e) {
            throw new BizException("易联云打印设置异常" + e.getMessage());
        }
        catch (Exception e) {
            log.error("易联云打印设置异常：{}", e.getMessage());
            throw new BizException("易联云打印设置异常" + e.getMessage());
        }

        return "success";
    }

    @Override
    public String editPrinter(JSONObject deviceParams) {
        addPrinter(deviceParams);
        return "success";
    }

    @Override
    public String clearPrinter(JSONObject deviceParams) {
        YlyParams ylyParams = getParams(deviceParams);
        // 设备信息
        YlyParams.DeviceParams printConfig = ylyParams.getDeviceParams();
        // 厂商信息
        YlyParams.ProviderParams providerParams = ylyParams.getProviderParams();
        // 调用
        RequestMethod.getInstance().printCancelAll(providerParams, printConfig);
        return null;
    }


    private YlyParams getParams(JSONObject deviceParams) {
        JSONObject params = new JSONObject();
        params.put("providerParams", JSON.parseObject(deviceParams.getString("providerParams")));
        params.put("deviceParams", JSON.parseObject(deviceParams.getString("deviceParams")));
        params.put("bizConfigParams", JSON.parseObject(deviceParams.getString("bizConfigParams")));
        return JSON.parseObject(params.toJSONString(), YlyParams.class);
    }

    /**
     * 支付方式
     */
    public static String getPayTypeCode(String wayCodeType) {
        if (CS.PAY_WAY_CODE_TYPE.WECHAT.equals(wayCodeType)) { // 微信
            return "<VI>033</VI>";
        }else if (CS.PAY_WAY_CODE_TYPE.ALIPAY.equals(wayCodeType)) { // 支付宝
            return "<VI>034</VI>";
        }else if (CS.PAY_WAY_CODE_TYPE.YSFPAY.equals(wayCodeType)) { // 云闪付
            return "<VI>050</VI>";
        }else {
            return "";
        }
    }

    /**
     *  根据订单  生成云打印机打印内容
     *
     * */
    public String createMessage(PayOrderInfo4Device printPayOrderInfo, YlyParams.ProviderParams providerParams) {

        String payOrderId = printPayOrderInfo.getPayOrderId();

        //  标签说明：
        //  文档地址：https://www.kancloud.cn/ly6886/oauth-api/3170341

        //  门店名称
        String storeName = StringUtils.defaultString(printPayOrderInfo.getStoreName(), "门店名称");

        // 打印内容
        String content = "";
        content = "<FS2><center>----------</center></FS2>\n"+
                "<FS2>"+storeName+"</FS2>\n\n" +
                "下单时间: "+ DateUtil.format(printPayOrderInfo.getCreatedAt(), DatePattern.NORM_DATETIME_PATTERN)+"\n" +
                "订单号: "+payOrderId+"\n" +
                "订单金额: "+AmountUtil.convertCent2Dollar(printPayOrderInfo.getAmount())+"\n" +
                "<FS2><center>----------</center></FS2>";
        return content;
    }


    public void keywordsConfig(JSONObject deviceParams, JSONObject reqParamJSON) {
        YlyParams ylyParams = getParams(deviceParams);
        // 设备信息
        YlyParams.DeviceParams printConfig = JSONObject.parseObject(reqParamJSON.toJSONString(), YlyParams.DeviceParams.class);

        // 厂商信息
        YlyParams.ProviderParams providerParams = ylyParams.getProviderParams();

        String keysStr = reqParamJSON.getString("keys");
        String keyType = reqParamJSON.getString("keyType");
        String configType = reqParamJSON.getString("configType");
        String classType = reqParamJSON.getString("classType");

        String changeKey = "";
        String changeType = "";
        if ("payment".equals(keyType)) {
            // 支付类型
            changeKey = YlyParams.SET_KEYWORDS_KEY_ORDER_PAYMENT;
        }else if ("reprint".equals(keyType)) {
            // 重打类型
            changeKey = YlyParams.SET_KEYWORDS_KEY_ORDER_ID;
        }else if ("refund".equals(keyType)) {
            // 退款类型
            changeKey = YlyParams.SET_KEYWORDS_KEY_ORDER_REFUND;
        }else if ("specific".equals(keyType)) {
            // 特殊类型
            changeKey = YlyParams.SET_KEYWORDS_KEY_ORDER_NON_PAYMENT;
        }

        if (YlyParams.KEYWORDS_CONFIG_WHITE.equals(configType) && YlyParams.BASE_CLASS_CLASS_A.equals(classType)) {
            // 白名单 一级关键词
            changeType = YlyParams.SET_KEYWORDS_TYPE_WHITE_LIST;
        }else if (YlyParams.KEYWORDS_CONFIG_WHITE.equals(configType) && YlyParams.BASE_CLASS_CLASS_B.equals(classType)) {
            // 白名单 二级关键词
            changeType = YlyParams.SET_KEYWORDS_TYPE_TWO_WHITE_LIST;
        }else if (YlyParams.KEYWORDS_CONFIG_BLACK.equals(configType) && YlyParams.BASE_CLASS_CLASS_A.equals(classType)) {
            // 黑名单 一级关键词
            changeType = YlyParams.SET_KEYWORDS_TYPE_BLACK_LIST;
        }else if (YlyParams.KEYWORDS_CONFIG_BLACK.equals(configType) && YlyParams.BASE_CLASS_CLASS_B.equals(classType)) {
            // 黑名单 二级关键词
            changeType = YlyParams.SET_KEYWORDS_TYPE_TWO_BLACK_LIST;
        }

        keywordsToChange(providerParams, printConfig, keysStr, changeKey, changeType);
    }

    public static void keywordsToChange(YlyParams.ProviderParams providerParams, YlyParams.DeviceParams printConfig,
                                        String keysStr, String changeKey, String changeType) {
        try {
            JSONArray array = new JSONArray();
            if (StringUtils.isNotEmpty(keysStr)) {
                // 去空格，替换中文逗号
                String configClass = keysStr.trim().replace("，", ",");
                String[] strings = configClass.split(",");
                Arrays.stream(strings).forEach(item ->{
                    array.add(item);
                });
            }
            Thread.sleep(1000);
            RequestMethod.getInstance().printerSetKeywords(providerParams, printConfig, changeKey, changeType, array.toJSONString());
        }catch (Exception e) {
            log.error("易联云打印关键字设置异常：" + e.getMessage());
        }
    }
}
