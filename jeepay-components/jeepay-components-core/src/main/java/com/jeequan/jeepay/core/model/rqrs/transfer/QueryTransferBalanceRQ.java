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
package com.jeequan.jeepay.core.model.rqrs.transfer;

import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.rqrs.AbstractMchAppRQ;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.NotBlank;

/*
* 查询转账单请求参数对象
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/6/17 14:07
*/
@Data
public class QueryTransferBalanceRQ extends AbstractMchAppRQ {

    /** 支付接口代码   **/
    @NotBlank(message="支付接口代码不能为空")
    @Length(max=20, message="支付接口代码字段长度超限【20】")
    private String ifCode;

    @Override
    public String apiName() {
        return CS.MCH_APP_API_ENUM.API_TRANS_BALANCE_QUERY;
    }

}
