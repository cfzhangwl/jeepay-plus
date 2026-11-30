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
package com.jeequan.jeepay.core.model.division;

import lombok.Data;

/**
 * 分账账号 渠道余额查询
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2022/05/11 10:46
 */
@Data
public class DivisionAccountBalanceQueryRes {

    /**
     * 渠道商户号
     */
    private String channelMchNo;

    /** 可用余额, 单位：分   **/
    private Long balanceAmount;

    /** 不可用余额, 单位：分   **/
    private Long unBalanceAmount;

    public DivisionAccountBalanceQueryRes(String channelMchNo, Long balanceAmount, Long unBalanceAmount) {
        this.channelMchNo = channelMchNo;
        this.balanceAmount = balanceAmount;
        this.unBalanceAmount = unBalanceAmount;
    }
}
