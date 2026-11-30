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
* 发起余额分账 请求参数
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/8/26 17:21
*/
@Data
public class BalanceDivisionExecRQ extends AbstractMchAppRQ {

    /** 支付接口代码   **/
    @NotBlank(message="支付接口代码不能为空")
    @Length(max=20, message="支付接口代码字段长度超限【20】")
    private String ifCode;

    /** 商户订单号 **/
    @NotNull(message="商户分账单号不能为空")
    @Length(max=64, message="商户分账单号字段长度超限【64】")
    private String mchDivisionNo;

    /** 分账总金额， 单位：分 **/
    @NotNull(message="分账总金额不能为空")
    @Min(value = 1, message = "分账总金额需大于0")
    private Long totalAmount;

    /** 接收者账号列表（JSONArray 转换为字符串类型）
     * 参考：
     * [{
     *     receiverId: 800001,
     *     divisionAmount: 100 ( 实际分账金额，单位：分 )
     * }]
     * **/
    private String receivers;

    @Override
    public String apiName() {
        return CS.MCH_APP_API_ENUM.API_BALANCE_DIVISION_EXEC;
    }

}
