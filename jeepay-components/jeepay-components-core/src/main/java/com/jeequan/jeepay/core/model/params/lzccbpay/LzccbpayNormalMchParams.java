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
package com.jeequan.jeepay.core.model.params.lzccbpay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.NormalMchParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/*
 * 泸州银行 普通商户配置
 *
 * @author jmdhappy
 * @site https://www.jeequan.com
 * @date 2021/12/13 16:00
 */
@Data
public class LzccbpayNormalMchParams extends NormalMchParams {

    /** 是否沙箱环境 */
    private Byte sandbox;

    /** 商户号 **/
    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String merchantNo;

    /** 门店号 */
    private String storeNo;

    /** 机具号 */
    private String termNo;

    /** SM2公钥 **/
    private String sm2PublicKey;

    /** SM2私钥 **/
    private String sm2PrivateKey;

    /** 签名SM3秘钥 **/
    private String sm3PrivateKey;

    /** SM4私钥 **/
    private String sm4Key;

    @Override
    public String deSenData() {

        LzccbpayNormalMchParams isvParams = this;
        if (StringUtils.isNotBlank(this.sm2PublicKey)) {
            isvParams.setSm2PublicKey(StringKit.str2Star(this.sm2PublicKey, 0, 3, 6));
        }
        if (StringUtils.isNotBlank(this.sm2PrivateKey)) {
            isvParams.setSm2PrivateKey(StringKit.str2Star(this.sm2PrivateKey, 0, 3, 6));
        }
        if (StringUtils.isNotBlank(this.sm3PrivateKey)) {
            isvParams.setSm3PrivateKey(StringKit.str2Star(this.sm3PrivateKey, 0, 3, 6));
        }
        if (StringUtils.isNotBlank(this.sm4Key)) {
            isvParams.setSm4Key(StringKit.str2Star(this.sm4Key, 0, 3, 6));
        }
        return ((JSONObject) JSON.toJSON(isvParams)).toJSONString();
    }

}
