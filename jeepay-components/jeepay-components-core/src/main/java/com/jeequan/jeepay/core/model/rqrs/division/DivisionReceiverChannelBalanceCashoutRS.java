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

import com.jeequan.jeepay.core.entity.ChannelAccountCashoutRecord;
import com.jeequan.jeepay.core.model.rqrs.AbstractRS;
import lombok.Data;
import org.springframework.beans.BeanUtils;

/**
 * 分账账号 渠道余额提现
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2022/05/11 10:46
 */
@Data
public class DivisionReceiverChannelBalanceCashoutRS extends AbstractRS {

    /**
     * 分账接收者ID
     */
    private Long receiverId;

    /** 分账提现记录单号 **/
    private String rid;

    /** 提现发起状态: 1-成功, 0-失败  **/
    private Byte state;

    /** 提现状态: 0-提现单创建, 1-提现中, 2-提现成功, 3-提现失败  **/
    private Byte cashoutState;

    /** 渠道返回错误代码 **/
    private String errCode;

    /** 渠道返回错误信息 **/
    private String errMsg;

    public static DivisionReceiverChannelBalanceCashoutRS buildByRecord(ChannelAccountCashoutRecord record){
        DivisionReceiverChannelBalanceCashoutRS result = new DivisionReceiverChannelBalanceCashoutRS();
        if(record == null){
            return result;
        }
        BeanUtils.copyProperties(record, result);
        result.setRid(record.getRid());  // 分账提现单号
        result.setCashoutState(record.getState());  // 提现单真实状态
        return result;
    }
}
