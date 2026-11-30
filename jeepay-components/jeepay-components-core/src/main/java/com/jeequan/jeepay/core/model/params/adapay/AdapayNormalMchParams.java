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
package com.jeequan.jeepay.core.model.params.adapay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.NormalMchParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/*
 * 汇付天下 配置信息
 *
 * @author pangxiaoyu
 * @site https://www.jeequan.com
 * @date 2021/6/8 18:02
 */
@Data
public class AdapayNormalMchParams extends NormalMchParams {

    /** 是否沙箱环境 */
    private Byte sandbox;

    /** appId **/
    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String appId;

    /** apiKey **/
    private String apiKey;

    /** rsaPrivateKey **/
    private String rsaPrivateKey;

    /** publicKey 汇付公钥**/
    private String publicKey;

    @Override
    public String deSenData() {

        AdapayNormalMchParams adaParams = this;
        if (StringUtils.isNotBlank(this.apiKey)) {
            adaParams.setApiKey(StringKit.str2Star(this.apiKey, 0, 3, 6));
        }
        if (StringUtils.isNotBlank(this.publicKey)) {
            adaParams.setPublicKey(StringKit.str2Star(this.publicKey, 0, 3, 6));
        }
        if (StringUtils.isNotBlank(this.rsaPrivateKey)) {
            adaParams.setRsaPrivateKey(StringKit.str2Star(this.rsaPrivateKey, 0, 3, 6));
        }
        return ((JSONObject) JSON.toJSON(adaParams)).toJSONString();
    }

}
