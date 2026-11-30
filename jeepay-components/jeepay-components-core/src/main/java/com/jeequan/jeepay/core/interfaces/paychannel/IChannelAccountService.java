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
package com.jeequan.jeepay.core.interfaces.paychannel;

import com.jeequan.jeepay.core.entity.ChannelAccountCashoutRecord;
import com.jeequan.jeepay.core.model.cashout.CashoutRetMsg;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import cn.hutool.core.lang.Pair;

/**
* 渠道账号操作service
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/11/09 08:59
*/
public interface IChannelAccountService {

    /** 获取到接口code **/
    String getIfCode();

    /** 查询分账账户余额  **/
    Pair<String, Long> queryBalanceAmount(MchAppConfigContext mchAppConfigContext, String ifCode, String channelExtra);

    /** 账户提现  **/
    CashoutRetMsg cashout(ChannelAccountCashoutRecord cashoutRecord, MchAppConfigContext mchAppConfigContext, String ifCode);

    /** 账户提现查询  **/
    CashoutRetMsg cashoutQuery(ChannelAccountCashoutRecord cashoutRecord, MchAppConfigContext mchAppConfigContext, String ifCode);

}
