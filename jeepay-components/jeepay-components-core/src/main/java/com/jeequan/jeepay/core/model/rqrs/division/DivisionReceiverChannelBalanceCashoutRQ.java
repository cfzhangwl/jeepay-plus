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

/**
 * 分账账号 渠道余额提现
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2022/05/11 10:46
 */
@Data
public class DivisionReceiverChannelBalanceCashoutRQ extends AbstractMchAppRQ {

    /** 商户提现单号 **/
    @NotBlank(message="商户提现单号不能为空")
    @Length(max=30, message="商户提现单号最大长度为30")
    private String mchOrderNo;

    /** 分账接收者ID   **/
    @NotNull(message="分账接收者ID不能为空")
    private Long receiverId;

    /** 提现金额   **/
    @NotNull(message="提现金额不能为空")
    @Min(value = 1, message = "提现金额请大于1")
    private Long cashoutAmount;

    /** 备注 **/
    @Length(max=256, message="备注最大长度为256")
    private String remark;

    @Override
    public String apiName() {
        return CS.MCH_APP_API_ENUM.API_DIVISION_CHANNEL_CASHOUT;
    }

}
