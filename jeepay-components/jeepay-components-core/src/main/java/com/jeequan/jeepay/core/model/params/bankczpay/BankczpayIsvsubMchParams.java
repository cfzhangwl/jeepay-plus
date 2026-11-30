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
package com.jeequan.jeepay.core.model.params.bankczpay;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvsubMchParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/** 
 * 
 * 
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2024/4/8 14:55
 */
@Data
public class BankczpayIsvsubMchParams extends IsvsubMchParams {

    /** 商户号 merchantNo**/
    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String merchantNo;

    /** 加密秘钥 */
    private String encryptionKey;

    /** 终端号 */
    private String terminalCode;

    /** 商户公钥 **/
    private String terminalPublicKey;

    /** 终端秘钥 **/
    private String terminalPrivateKey;

    /** 平台公钥 **/
    private String publicKey;

    public String deSenData() {
        BankczpayIsvsubMchParams mchParams = this;
        if (StringUtils.isNotBlank(mchParams.terminalPublicKey)) {
            mchParams.setTerminalPublicKey(StringKit.autoDesensitization(mchParams.terminalPublicKey));
        }
        if (StringUtils.isNotBlank(mchParams.terminalPrivateKey)) {
            mchParams.setTerminalPrivateKey(StringKit.autoDesensitization(mchParams.terminalPrivateKey));
        }
        if (StringUtils.isNotBlank(mchParams.publicKey)) {
            mchParams.setPublicKey(StringKit.autoDesensitization(mchParams.publicKey));
        }
        return JSONObject.toJSONString(mchParams);
    }
}
