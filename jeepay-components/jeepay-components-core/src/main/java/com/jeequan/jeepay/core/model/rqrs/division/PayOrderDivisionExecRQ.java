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
* 发起订单分账 请求参数
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/8/26 17:21
*/
@Data
public class PayOrderDivisionExecRQ extends AbstractMchAppRQ {

    /** 商户订单号 **/
    @Length(max=64, message="商户订单号字段长度超限【64】")
    private String mchOrderNo;

    /** 支付系统订单号 **/
    @Length(max=30, message="支付订单号字段长度超限【30】")
    private String payOrderId;

    /**
     * 是否解冻剩余未分资金： 0-否 1-是
     **/
    private Byte autoFinish;

    /**
     * 分账模板
     **/
    private Long templateId;

    /** 接收者账号列表（JSONArray 转换为字符串类型）
     * 参考：
     *
     * 方式1： 按账号纬度
     * [{
     *     receiverId: 800001,
     *     divisionProfit: 0.1 (若不填入则使用系统默认配置值)
     * }]
     *
     *
     * **/
    private String receivers;

    @Override
    public String apiName() {
        return CS.MCH_APP_API_ENUM.API_DIVISION_EXEC;
    }

}
