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

import jakarta.validation.constraints.NotBlank;

/*
 * 支付方式： SXY_JSAPI
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2024/4/22 15:28
 */
@Data
public class SxyJsapiOrderRQ extends UnifiedOrderRQ {

    /** 首信易钱包ID **/
    @NotBlank(message = "钱包ID不能为空")
    private String channelUserId;

    /** 构造函数 **/
    public SxyJsapiOrderRQ(){
        this.setWayCode(CS.PAY_WAY_CODE.SXY_JSAPI);
    }

    @Override
    public String getChannelUserId(){
        return this.channelUserId;
    }

}
