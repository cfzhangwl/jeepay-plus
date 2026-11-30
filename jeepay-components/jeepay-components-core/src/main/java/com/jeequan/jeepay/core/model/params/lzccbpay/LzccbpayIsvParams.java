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
import com.jeequan.jeepay.core.model.params.IsvParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 泸州银行 isv参数定义
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/4/13 17:08
 */
@Data
public class LzccbpayIsvParams extends IsvParams {

    /** 是否沙箱环境 */
    private Byte sandbox;

    /** channelNo-渠道商编 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.ISV_NO)
    private String channelNo;

    /** SM2公钥 **/
    private String sm2PublicKey;

    /** SM2私钥 **/
    private String sm2PrivateKey;

    /** 签名SM3秘钥 **/
    private String sm3PrivateKey;

    /** SM4秘钥 **/
    private String sm4Key;

    /** 微信开通意愿二维码url */
    private String wxOpenUrl;

    /** 支付宝开通意愿二维码url */
    private String aliChannelExtUrl;

    @Override
    public String deSenData() {
        LzccbpayIsvParams isvParams = this;
        if (StringUtils.isNotBlank(this.sm2PublicKey)) {
            isvParams.setSm2PublicKey(StringKit.autoDesensitization(this.sm2PublicKey));
        }
        if (StringUtils.isNotBlank(this.sm2PrivateKey)) {
            isvParams.setSm2PrivateKey(StringKit.autoDesensitization(this.sm2PrivateKey));
        }
        if (StringUtils.isNotBlank(this.sm3PrivateKey)) {
            isvParams.setSm3PrivateKey(StringKit.autoDesensitization(this.sm3PrivateKey));
        }
        if (StringUtils.isNotBlank(this.sm4Key)) {
            isvParams.setSm4Key(StringKit.autoDesensitization(this.sm4Key));
        }
        return ((JSONObject) JSON.toJSON(isvParams)).toJSONString();
    }
}
