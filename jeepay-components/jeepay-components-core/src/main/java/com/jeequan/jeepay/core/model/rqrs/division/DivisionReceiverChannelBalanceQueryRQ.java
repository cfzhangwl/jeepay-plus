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

import jakarta.validation.constraints.NotNull;

/**
 * 分账账号 渠道余额查询
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2022/05/11 10:46
 */
@Data
public class DivisionReceiverChannelBalanceQueryRQ extends AbstractMchAppRQ {

    /** 分账接收者ID   **/
    @NotNull(message="分账接收者ID不能为空")
    private Long receiverId;


    @Override
    public String apiName() {
        return CS.MCH_APP_API_ENUM.API_DIVISION_CHANNEL_BALANCE;
    }

}
