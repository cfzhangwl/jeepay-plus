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

import com.jeequan.jeepay.components.mq.model.CleanTnDayCacheMQ;
import com.jeequan.jeepay.core.cache.RedisUtil;
import com.jeequan.jeepay.core.constants.CS;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * 接收MQ消息
 * 业务： 清空所有T+N日期缓存
 * @author zx
 * @site https://www.jeequan.com
 * @date 2023/9/22 9:23
 */
@Slf4j
@Component
public class CleanTnDayCacheMQReceiver implements CleanTnDayCacheMQ.IMQReceiver {

    @Override
    public void receive(CleanTnDayCacheMQ.MsgPayload payload) {

        log.info("成功接收【清空所有T+N日期缓存】的订阅通知, msg={}", payload);
        RedisUtil.delByPrefix(CS.CACHE_KEY_DATE_TN_PREFIX);
        log.info("系统已清空所有T+N日期缓存");
    }
}
