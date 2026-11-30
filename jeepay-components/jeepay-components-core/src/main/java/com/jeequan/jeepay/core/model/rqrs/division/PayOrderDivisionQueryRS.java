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
package com.jeequan.jeepay.core.model.rqrs.division;

import com.jeequan.jeepay.core.model.rqrs.AbstractRS;
import lombok.Data;

/***
* 分账查询
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2024/5/20 14:05
*/
@Data
public class PayOrderDivisionQueryRS extends AbstractRS {

    /** 支付系统订单号 **/
    private String payOrderId;

    /** 系统分账批次号 **/
    private String batchOrderId;

    /**
     * 上游分账批次号
     */
    private String channelBatchOrderId;

    /**
     * 订单分账状态 0-未分账, 1-待分账, 2-分账中, 3-已分账, 4-完结中, 5-已完结, 6-已分账完结失败
     */
    private Byte divisionState;

    /** 详细信息 **/
    private String records;

}
