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
* 余额分账回退结果查询
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2024/5/20 14:05
*/
@Data
public class BalanceDivisionRefundQueryRS extends AbstractRS {

    /** 分账回退单号 **/
    private String divisionRefundId;

    /** 商户回退单号 */
    private String mchRefundNo;

    /** 系统分账批次号   **/
    private String batchOrderId;

    /** 渠道回退单号 */
    private String channelOrderNo;

    /** 回退金额 */
    private Long refundAmount;

    /** 分账状态: 0-退款中 1-退款成功 2-退款失败 */
    private Byte state;

    /** 支付渠道错误码 */
    private String errCode;

    /** 支付渠道错误信息 */
    private String errMsg;

    /** 备注 */
    private String remark;

}
