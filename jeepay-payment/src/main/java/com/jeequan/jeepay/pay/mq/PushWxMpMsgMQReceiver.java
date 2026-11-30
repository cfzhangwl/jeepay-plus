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

import com.jeequan.jeepay.components.mq.model.PushWxMpMsgMQ;
import com.jeequan.jeepay.pay.service.payorderpush.impl.PushWxMpTemplateMsgService;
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
public class PushWxMpMsgMQReceiver implements PushWxMpMsgMQ.IMQReceiver {

    @Autowired private PushWxMpTemplateMsgService pushWxMpMessageService;

    @Override
    public void receive(PushWxMpMsgMQ.MsgPayload payload) {

        log.info("接收支付成功微信公众号提醒通知MQ, msg={}", payload.toString());

        try {
            String payOrderId = payload.getPayOrderId();

            // 微信公众号消息提醒
            pushWxMpMessageService.send(payOrderId);

            log.info("微信公众号提醒业务结束。");

        }catch (Exception e) {
            log.error("微信公众号提醒异常" + e.getMessage());
        }
    }


}
