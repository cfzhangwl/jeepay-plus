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
package com.jeequan.jeepay.core.model.rqrs.payorder.payway;

import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.rqrs.payorder.UnifiedOrderRQ;
import lombok.Data;

/*
 * 支付方式： AUTO_POS
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2021/6/8 17:34
 */
@Data
public class AutoPosOrderRQ extends UnifiedOrderRQ {

    /** 支付渠道，银行卡：CARD， 扫一扫：SCAN， 付款码：QRCODE **/
    private String channelType;

    /** 支付方式，参考CS.PAY_WAY_CODE_TYPE  **/
    private String payType;

    /** 构造函数 **/
    public AutoPosOrderRQ(){
        this.setWayCode(CS.PAY_WAY_CODE.AUTO_POS);
    }

    /** 构造函数 **/
    public AutoPosOrderRQ(String channelType, String payType) {
        this.channelType = channelType;
        this.payType = payType;
    }

    /** 构造函数 **/
    public static AutoPosOrderRQ getDefaultAutoPosOrderRQ(){
           return new AutoPosOrderRQ("CARD", "UNIONPAY");
    }

}
