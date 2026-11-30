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
package com.jeequan.jeepay.core.model.channelaccount;

import com.jeequan.jeepay.core.entity.ChannelAccountHistory;
import com.jeequan.jeepay.core.entity.ChannelAccountHistoryQueryBatch;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;
import java.util.List;

/*
* 上游渠道账户流水  响应信息包装类
*
* @author zx
* @site https://www.jeequan.com
* @date 2021/6/8 17:31
*/
@Slf4j
@Data
@Accessors(chain = true)
public class QueryChannelAccountHistoryRS implements Serializable {

    /** 对账批次 **/
    private ChannelAccountHistoryQueryBatch channelAccountHistoryQueryBatch;

    /** 渠道对账单列表 **/
    private List<ChannelAccountHistory> channelAccountHistoryList;

}





