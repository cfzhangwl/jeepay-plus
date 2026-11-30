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
package com.jeequan.jeepay.core.model.params.dgpay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.NormalMchParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 汇付 斗拱 配置信息
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/6/6 10:31
 */
@Data
public class DgpayNormalMchParams extends NormalMchParams {

    /** 商户号 huifu_id**/
    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String huifuId;

    /** 产品ID **/
    private String productId;

    /** rsaPrivateKey **/
    private String rsaPrivateKey;

    /** publicKey 汇付公钥 **/
    private String rsaPublicKey;

    /** 支付场景类型 **/
    private String payScene;

    @Override
    public String deSenData() {

        DgpayNormalMchParams params = this;
        if (StringUtils.isNotBlank(this.rsaPublicKey)) {
            params.setRsaPublicKey(StringKit.autoDesensitization(this.rsaPublicKey));
        }
        if (StringUtils.isNotBlank(this.rsaPrivateKey)) {
            params.setRsaPrivateKey(StringKit.autoDesensitization(this.rsaPrivateKey));
        }
        return ((JSONObject) JSON.toJSON(params)).toJSONString();
    }

}
