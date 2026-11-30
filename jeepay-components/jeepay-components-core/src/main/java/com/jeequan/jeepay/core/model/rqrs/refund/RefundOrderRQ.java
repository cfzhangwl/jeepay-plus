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
package com.jeequan.jeepay.core.model.rqrs.refund;

import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.rqrs.AbstractMchAppRQ;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/*
* 创建退款订单请求参数对象
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/6/16 15:41
*/
@Data
public class RefundOrderRQ extends AbstractMchAppRQ {

    /** 商户订单号 **/
    @Length(max=64, message="商户订单号字段长度超限【64】")
    private String mchOrderNo;

    /** 支付系统订单号 **/
    @Length(max=30, message="支付订单号字段长度超限【30】")
    private String payOrderId;

    /** 商户系统生成的退款单号   **/
    @NotBlank(message="商户退款单号不能为空")
    @Length(max=64, message="商户退款单号字段长度超限【64】")
    private String mchRefundNo;

    /** 退款金额， 单位：分 **/
    @NotNull(message="退款金额不能为空")
    @Min(value = 1, message = "退款金额请大于1分")
    private Long refundAmount;

    /** 货币代码 **/
    @NotBlank(message="货币代码不能为空")
    @Length(max=3, message="货币代码字段长度超限【3】")
    private String currency;

    /** 退款原因 **/
    @NotBlank(message="退款原因不能为空")
    @Length(max=256, message="退款原因字段长度超限【256】")
    private String refundReason;

    /** 客户端IP地址 **/
    @Length(max=128, message="客户端IP地址字段长度超限【128】")
    private String clientIp;

    /** 异步通知地址 **/
    @Length(max=128, message="异步通知地址字段长度超限【128】")
    private String notifyUrl;

    /** 特定渠道发起额外参数 **/
    @Length(max=512, message="渠道参数字段长度超限【512】")
    private String channelExtra;

    /** 商户扩展参数 **/
    @Length(max=512, message="商户扩展参数字段长度超限【512】")
    private String extParam;

    /** 渠道特殊业务数据 **/
    private String channelBizData;

    @Override
    public String apiName() {
        return CS.MCH_APP_API_ENUM.API_REFUND_ORDER;
    }

}
