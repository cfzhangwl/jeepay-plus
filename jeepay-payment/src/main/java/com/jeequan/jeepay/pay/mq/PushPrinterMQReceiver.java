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
package com.jeequan.jeepay.pay.mq;

import com.jeequan.jeepay.components.mq.model.PushPrinterMQ;
import com.jeequan.jeepay.pay.service.payorderpush.impl.PushPrinterService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 接收MQ消息
 * 业务： 新订单提醒 通知
 * @author zx
 * @site https://www.jeequan.com
 * @date 2021/01/04 15:25
 */
@Slf4j
@Component
public class PushPrinterMQReceiver implements PushPrinterMQ.IMQReceiver {

    @Autowired private PushPrinterService pushPrinterService;

    @Override
    public void receive(PushPrinterMQ.MsgPayload payload) {

        log.info("接收支付成功云打印MQ, msg={}", payload.toString());

        String orderId = payload.getOrderId();
        Byte orderType = payload.getOrderType();

        // 云打印
        pushPrinterService.send(orderId, orderType);

        log.info("云打印业务结束。");

    }


}
