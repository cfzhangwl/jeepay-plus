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
package com.jeequan.jeepay.core.interfaces.device;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.device.PayOrderInfo4Device;

/**
 * 调起播报接口
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2021/12/16 11:31
 */
public interface IPrinterService {

    /** 调起打印
     * @param deviceParams
     * @param printPayOrderInfo
     * **/
    void send(JSONObject deviceParams, PayOrderInfo4Device printPayOrderInfo) throws BizException;

    /** 打印机  自定义语音播报
     * @param deviceParams
     * @param printPayOrderInfo
     * **/
    void sendCustomMsg(JSONObject deviceParams, PayOrderInfo4Device printPayOrderInfo) throws BizException;

    /** 添加打印机
     * @param deviceParams
     * **/
    String addPrinter(JSONObject deviceParams);

    /** 修改打印机
     * @param deviceParams
     * **/
    String editPrinter(JSONObject deviceParams);

    /** 清除打印队列
     * @param deviceParams
     * **/
    String clearPrinter(JSONObject deviceParams);

}
