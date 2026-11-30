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

/*
* 支付宝SPI  退款返回对象
*
* @author zx
* @site https://www.jeequan.com
* @date 2023/3/7 10:35
*/
@EqualsAndHashCode(callSuper = true)
@Data
public class AlipaySpiBillstatisticsQueryResponse extends SpiBaseResponse {

    /** 格式：yyyy-MM-dd 00:00:00 , 账单日期 **/
    @JSONField(name = "statistic_time")
    private String statisticTime;

    /** 商家实收总金额（单位：元），精确到小数点后两位 **/
    @JSONField(name = "receipt_amount")
    private String receiptAmount;

    /** 商家实收总笔数（单位：笔） **/
    @JSONField(name = "receipt_count")
    private String receiptCount;

    /** 商家退款总金额（单位：元），精确到小数点后两位 **/
    @JSONField(name = "refund_amount")
    private String refundAmount;

    /** 商家退款总笔数（单位：笔） **/
    @JSONField(name = "refund_count")
    private String refundCount;

    /** 商家收入结余（总实收-总退款，单位：元），精确到小数点后两位 **/
    @JSONField(name = "total_income")
    private String totalIncome;

}
