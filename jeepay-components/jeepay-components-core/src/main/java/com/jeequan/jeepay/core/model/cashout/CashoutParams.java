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
package com.jeequan.jeepay.core.model.cashout;

import lombok.Data;

/*
 * 提现配置信息
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2021/6/8 18:02
 */
@Data
public class CashoutParams {

    /** 服务商是否开启提现 */
    private Byte isOpenIsvCashout;

    /** 商户是否开启  订单支付成功 自动提现 **/
    private Byte isOpenMchOrderCashout;

    /** 商户是否开启 定时任务 自动提现 **/
    private Byte isOpenMchTaskCashout;

    /** 最小提现金额 **/
    private String minCashoutAmount;

    /** 最大提现金额 **/
    private String maxCashoutAmount;

    /** 提现开始时间 **/
    private String startTime;

    /** 提现结束时间 **/
    private String endTime;

}
