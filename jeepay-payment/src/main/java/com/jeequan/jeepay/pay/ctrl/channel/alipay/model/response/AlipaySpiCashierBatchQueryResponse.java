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
package com.jeequan.jeepay.pay.ctrl.channel.alipay.model.response;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

/*
* 支付宝SPI  收银员签到接口返回对象
*
* @author zx
* @site https://www.jeequan.com
* @date 2023/3/7 10:35
*/
@EqualsAndHashCode(callSuper = true)
@Data
public class AlipaySpiCashierBatchQueryResponse extends SpiBaseResponse {

    /** 签到失败原因 **/
    @JSONField(name = "cashier_list")
    private List<Cashier> cashierList;

    @Data
    public static class Cashier {
        /** 签到失败原因 **/
        @JSONField(name = "cashier_id")
        private String cashierId;

        /** 签到失败原因 **/
        @JSONField(name = "cashier_account")
        private String cashierAccount;

        /** 签到失败原因 **/
        @JSONField(name = "cashier_name")
        private String cashierName;
    }

}
