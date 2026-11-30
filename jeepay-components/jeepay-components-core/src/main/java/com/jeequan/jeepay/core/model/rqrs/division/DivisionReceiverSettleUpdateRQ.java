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

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/*
* 分账账号修改结算信息 请求参数
*
* @author zx
* @site https://www.jeequan.com
* @date 2021/8/25 09:21
*/
@Data
public class DivisionReceiverSettleUpdateRQ extends AbstractMchAppRQ {

    /** 分账接收者ID   **/
    @NotNull(message="分账接收者ID不能为空")
    private Long receiverId;

    /** 结算账号名称 **/
    @NotBlank(message="结算账号名称不能为空")
    @Length(max=30, message="结算账号名称字段长度超限【30】")
    private String settAccountName;

    /** 结算账号 **/
    @NotBlank(message="结算账号不能为空")
    @Length(max=512, message="结算账号名称字段长度超限【512】")
    private String settAccountNo;

    /** 结算银行名称 **/
    @Length(max=512, message="结算银行名称字段长度超限【512】")
    private String settAccountBankName;

    /** 结算银行开户支行联行号 **/
    @Length(max=64, message="结算银行开户支行联行号字段长度超限【64】")
    private String settAccountBankBranchCode;

    /** 结算银行开户支行名称 **/
    @Length(max=512, message="结算银行开户支行名称字段长度超限【512】")
    private String settAccountBankBranchName;

    /** 渠道特殊信息 */
    private String channelExtInfo;

    @Override
    public String apiName() {
        return CS.MCH_APP_API_ENUM.API_DIVISION_SETTLE_UPDATE;
    }
}
