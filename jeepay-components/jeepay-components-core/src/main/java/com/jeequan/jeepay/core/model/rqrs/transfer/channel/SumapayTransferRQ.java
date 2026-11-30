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
package com.jeequan.jeepay.core.model.rqrs.transfer.channel;

import com.jeequan.jeepay.core.model.rqrs.transfer.TransferOrderRQ;
import lombok.Data;

/*
* 支付接口： 丰付支付
*
* @author zx
* @site https://www.jeequan.com
* @date 2022/12/29 17:34
*/
@Data
public class SumapayTransferRQ extends TransferOrderRQ {

    /** 银行编码 **/
    private String bankCode;
    /** 开户省 **/
    private String openBankProvince;
    /** 开户市 **/
    private String openBankCity;
    /** 开户网点 **/
    private String openBankName;
    /** 联行号 **/
    private String unionBankNum;
    /** 付款审核类型, 0：手工审核  1：自动实时 **/
    private String transferPayType;

}
