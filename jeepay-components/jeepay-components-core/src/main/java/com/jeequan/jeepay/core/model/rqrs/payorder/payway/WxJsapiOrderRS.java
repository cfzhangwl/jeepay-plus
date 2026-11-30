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
import com.jeequan.jeepay.core.model.rqrs.payorder.UnifiedOrderRS;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/*
 * 支付方式： WX_JSAPI
 *
 * @author zhuxiao
 * @site https://www.jeequan.com
 * @date 2021/6/8 17:34
 */
@Data
public class WxJsapiOrderRS extends UnifiedOrderRS {

    /** 预支付数据包 **/
    private String payInfo;

    /** 跳转支付地址 **/
    private String payUrl;

    @Override
    public String buildPayDataType(){
        if (StringUtils.isNotEmpty(payUrl)) {
            return CS.PAY_DATA_TYPE.PAY_URL;
        }
        return CS.PAY_DATA_TYPE.WX_APP;
    }

    @Override
    public String buildPayData(){
        if (StringUtils.isNotEmpty(payUrl)) {
            return payUrl;
        }
        return payInfo;
    }

}
