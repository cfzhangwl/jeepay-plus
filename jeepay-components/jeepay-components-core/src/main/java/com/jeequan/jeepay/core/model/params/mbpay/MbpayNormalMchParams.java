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
package com.jeequan.jeepay.core.model.params.mbpay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.NormalMchParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 米花支付 普通商户参数定义
 *
 * @author yr
 * @site https://www.jeequan.com
 * @date 2022/9/16 11:16
 */
@Data
public class MbpayNormalMchParams extends NormalMchParams {

    /** 是否沙箱环境 */
    private Byte sandbox;

    /** 商户标识 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String merAccount;

    /** 用户编号 */
    private String merNo;

    /** 私钥 */
    private String privateKey;

    /** 公钥 */
    private String mbPublicKey;

    @Override
    public String deSenData() {
        MbpayNormalMchParams mchParams = this;
        if (StringUtils.isNotBlank(this.privateKey)) {
            mchParams.setPrivateKey(StringKit.autoDesensitization(this.privateKey));
        }
        if (StringUtils.isNotBlank(this.mbPublicKey)) {
            mchParams.setMbPublicKey(StringKit.autoDesensitization(this.mbPublicKey));
        }
        return ((JSONObject) JSON.toJSON(mchParams)).toJSONString();
    }
}
