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

import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.rqrs.AbstractMchAppRQ;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/*
* 余额分账回退 请求参数
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/8/26 17:21
*/
@Data
public class BalanceDivisionRefundRQ extends AbstractMchAppRQ {

    /** 系统分账批次号   **/
    @Length(max=30, message="系统分账批次号字段长度超限【30】")
    private String batchOrderId;

    /** 商户分账单号 **/
    @Length(max=64, message="商户分账单号字段长度超限【64】")
    private String mchDivisionNo;

    /** 商户回退单号   **/
    @NotBlank(message="商户回退单号不能为空")
    @Length(max=64, message="商户回退单号字段长度超限【64】")
    private String mchRefundNo;

    /** 分账接收者ID **/
    @NotNull(message="分账接收者ID不能为空")
    private Long receiverId;

    /** 退款金额， 单位：分 **/
    @NotNull(message="回退金额不能为空")
    @Min(value = 1, message = "回退金额请大于1分")
    private Long refundAmount;

    /** 备注 **/
    @Length(max=256, message="备注字段长度超限【256】")
    private String remark;

    @Override
    public String apiName() {
        return CS.MCH_APP_API_ENUM.API_BALANCE_DIVISION_REFUND;
    }

}
