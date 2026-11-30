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

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/*
* 申请转账 请求参数
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/8/10 11:31
*/
@Data
public class TransferOrderRQ extends AbstractMchAppRQ {

    /** 商户订单号 **/
    @NotBlank(message="商户订单号不能为空")
    @Length(max=64, message="商户订单号字段长度超限【64】")
    private String mchOrderNo;

    /** 支付接口代码   **/
    @NotBlank(message="支付接口代码不能为空")
    @Length(max=20, message="支付接口代码字段长度超限【20】")
    private String ifCode;

    /** 入账方式  **/
    @NotBlank(message="入账方式不能为空")
    @Length(max=20, message="入账方式字段长度超限【20】")
    private String entryType;

    /** 支付金额， 单位：分 **/
    @NotNull(message="转账金额不能为空")
    @Min(value = 1, message = "转账金额不能小于1分")
    private Long amount;

    /** 货币代码 **/
    @NotBlank(message="货币代码不能为空")
    @Length(max=3, message="货币代码字段长度超限【3】")
    private String currency;

    /** 收款账号 **/
    @NotBlank(message="收款账号不能为空")
    @Length(max=64, message="收款账号字段长度超限【64】")
    private String accountNo;

    /** 收款人姓名 **/
    @Length(max=64, message="收款人姓名字段长度超限【64】")
    private String accountName;

    /** 收款人开户行名称 **/
    @Length(max=32, message="收款人开户行名称字段长度超限【32】")
    private String bankName;

    /** 客户端IP地址 **/
    @Length(max=128, message="客户端IP地址字段长度超限【128】")
    private String clientIp;

    /** 转账备注信息 **/
    @NotBlank(message="转账备注信息不能为空")
    @Length(max=128, message="转账备注信息字段长度超限【128】")
    private String transferDesc;

    /** 异步通知地址 **/
    @Length(max=128, message="异步通知地址字段长度超限【128】")
    private String notifyUrl;

    /** 特定渠道发起额外参数 **/
    @Length(max=512, message="渠道参数字段长度超限【512】")
    private String channelExtra;

    /** 商户扩展参数 **/
    @Length(max=128, message="商户扩展参数字段长度超限【128】")
    private String extParam;

    @Override
    public String apiName() {
        return CS.MCH_APP_API_ENUM.API_TRANS_ORDER;
    }

}
