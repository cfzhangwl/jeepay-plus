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
package com.jeequan.jeepay.core.model.params.pfpay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.NormalMchParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 浦发银行 普通商户参数定义
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/5/9 14:16
 */
@Data
public class PfpayNormalMchParams extends NormalMchParams {

    /** 是否沙箱环境 */
    private Byte sandbox;

    /** 商户号 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String mchNo;

    /** 门店编号 */
    private String storeNo;

    /** 终端号 */
    private String terminalNo;

    /** 应用标识 */
    private String appClientId;

    /** 请求秘钥 */
    private String clientSecret;

    /** 商户RSA私钥 **/
    private String mchPrivateKey;

    /** 浦发公钥 */
    private String pfpayPublicKey;

    @Override
    public String deSenData() {
        PfpayNormalMchParams mchParams = this;
        if (StringUtils.isNotBlank(this.mchPrivateKey)) {
            mchParams.setMchPrivateKey(StringKit.autoDesensitization(this.mchPrivateKey));
        }
        if (StringUtils.isNotBlank(this.pfpayPublicKey)) {
            mchParams.setPfpayPublicKey(StringKit.autoDesensitization(this.pfpayPublicKey));
        }
        if (StringUtils.isNotBlank(this.clientSecret)) {
            mchParams.setClientSecret(StringKit.autoDesensitization(this.clientSecret));
        }

        return ((JSONObject) JSON.toJSON(mchParams)).toJSONString();
    }
}
