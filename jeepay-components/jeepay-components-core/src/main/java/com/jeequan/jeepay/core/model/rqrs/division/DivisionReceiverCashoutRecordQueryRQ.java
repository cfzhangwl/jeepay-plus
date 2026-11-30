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

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

/**
 * 分账账号 提现记录查询
 *
 * @author yr
 * @site https://www.jeequan.com
 * @date 2024/11/20 08:46
 */
@Data
public class DivisionReceiverCashoutRecordQueryRQ extends AbstractMchAppRQ {

    /** 分账接收者ID   **/
    @NotNull(message="分账接收者ID不能为空")
    private Long receiverId;

    /** 提现记录单号 **/
    @Length(max=30, message="提现记录单号最大长度为30")
    private String rid;

    /** 商户提现单号 **/
    @Length(max=30, message="商户提现单号最大长度为30")
    private String mchOrderNo;

    /** 提现单创建时间范围：起始时间 **/
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$",message = "起始时间格式错误：应为yyyy-MM-dd HH:mm:ss")
    private String queryCreatedAtBegin;

    /** 提现单创建时间范围：结束时间  **/
    @Pattern(regexp = "^\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}$",message = "结束时间格式错误：应为yyyy-MM-dd HH:mm:ss")
    private String queryCreatedAtEnd;

    /** 分页条数 默认20   **/
    @Min(value = 0, message = "分页条数不能小于1")
    private Integer pageSize;

    /** 分页页码 默认1  **/
    @Min(value = 0, message = "分页页码不能小于1")
    private Integer pageNumber;


    @Override
    public String apiName() {
        return CS.MCH_APP_API_ENUM.API_DIVISION_CASHOUT_RECORD_QUERY;
    }

}
