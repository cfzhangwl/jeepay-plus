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

/*
* 余额分账回退查询 请求参数
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/8/26 17:21
*/
@Data
public class BalanceDivisionRefundQueryRQ extends AbstractMchAppRQ {

    /** 分账回退单号   **/
    @Length(max=30, message="分账回退单号【30】")
    private String divisionRefundId;

    /** 商户回退单号 **/
    @Length(max=64, message="商户回退单号字段长度超限【64】")
    private String mchRefundNo;

    @Override
    public String apiName() {
        return CS.MCH_APP_API_ENUM.API_BALANCE_DIVISION_REFUND_QUERY;
    }

}
