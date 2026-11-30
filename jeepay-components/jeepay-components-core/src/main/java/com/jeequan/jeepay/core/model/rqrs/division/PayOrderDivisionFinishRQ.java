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

/***
* 分账完结
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2024/5/20 14:01
*/
@Data
public class PayOrderDivisionFinishRQ extends AbstractMchAppRQ {

    /** 商户支付单号 **/
    @Length(max=64, message="商户订单号字段长度超限【64】")
    private String mchOrderNo;

    /** 支付系统订单号 **/
    @Length(max=30, message="支付订单号字段长度超限【30】")
    private String payOrderId;

    @Override
    public String apiName() {
        return CS.MCH_APP_API_ENUM.API_DIVISION_FINISH;
    }

}
