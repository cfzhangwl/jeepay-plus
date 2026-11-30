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
package com.jeequan.jeepay.core.model.params.allinpay;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.NormalMchParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 普通商户参数定义
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/9/14 9:57
 */
@Data
public class AllinpayNormalMchParams extends NormalMchParams {

    /** 环境配置 1-沙箱环境  0-生产环境 **/
    private Byte sandbox;

    /** 签名类型 RSA SM2 **/
    private String signType;

    /** 商户ID */
    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String cusid;

    /** appid */
    private String appId;

    /** 应用私钥 **/
    private String privateKey;

    /** 通联公钥 **/
    private String publicKey;

    @Override
    public String deSenData() {

        AllinpayNormalMchParams mchParams = this;
        if (StringUtils.isNotBlank(mchParams.privateKey)) {
            mchParams.setPrivateKey(StringKit.autoDesensitization(mchParams.privateKey));
        }
        if (StringUtils.isNotBlank(mchParams.publicKey)) {
            mchParams.setPublicKey(StringKit.autoDesensitization(mchParams.publicKey));
        }

        return JSONObject.toJSONString(mchParams);
    }

}
