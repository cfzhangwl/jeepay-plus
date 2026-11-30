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
package com.jeequan.jeepay.core.interfaces.cashout;

import com.jeequan.jeepay.core.entity.ChannelAccountCashoutRecord;
import com.jeequan.jeepay.core.model.cashout.CashoutRetMsg;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.tuple.MutablePair;

/*
* 渠道提现通知解析实现
*
* @author zx
* @site https://www.jeequan.com
* @date 2021/5/8 15:14
*/
public interface IChannelCashoutNoticeService {

    /** 获取到接口code **/
    String getIfCode();

    /** 解析参数： 提现rid 和 请求参数
     *  异常需要自行捕捉，并返回null , 表示已响应数据。
     * **/
    MutablePair<String, Object> parseParams(HttpServletRequest request, String rid);

    /** 返回需要更新的提现状态 和响应数据 **/
    CashoutRetMsg doNotice(HttpServletRequest request,
                           Object params, ChannelAccountCashoutRecord cashoutRecord, MchAppConfigContext mchAppConfigContext);

}
