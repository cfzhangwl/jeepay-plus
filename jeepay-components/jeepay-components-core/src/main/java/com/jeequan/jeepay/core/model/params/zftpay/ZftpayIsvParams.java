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
package com.jeequan.jeepay.core.model.params.zftpay;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.model.params.alipay.AlipayIsvParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/*
* 支付宝直付通 isv参数定义
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/6/8 16:34
*/
@Data
public class ZftpayIsvParams extends AlipayIsvParams {

    /** 结算方式 */
    private Byte settType;

    /** 结算时间类型 */
    private String settDayType;

    /** 结算时间天数 */
    private int settDay;

    @Override
    public String deSenData() {

        ZftpayIsvParams isvParams = this;
        if (StringUtils.isNotBlank(isvParams.getPrivateKey())) {
            isvParams.setPrivateKey(StringKit.str2Star(isvParams.getPrivateKey(), 4, 4, 6));
        }
        if (StringUtils.isNotBlank(isvParams.getAlipayPublicKey())) {
            isvParams.setAlipayPublicKey(StringKit.str2Star(isvParams.getAlipayPublicKey(), 6, 6, 6));
        }

        return JSONObject.toJSONString(isvParams);
    }
}
