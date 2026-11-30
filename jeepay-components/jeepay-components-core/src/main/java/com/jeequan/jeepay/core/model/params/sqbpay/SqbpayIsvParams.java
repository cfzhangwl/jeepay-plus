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
package com.jeequan.jeepay.core.model.params.sqbpay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 收钱吧 服务商配置
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/3/8 14:45
 */
@Data
public class SqbpayIsvParams extends IsvParams {

    /** 开发者序列号 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.ISV_NO)
    private String vendorSn;

    /** 开发者序秘钥 */
    private String vendorKey;

    /** 应用ID */
    private String appId;

    /** 收钱吧公钥 */
    private String publicKey;

    @Override
    public String deSenData() {
        SqbpayIsvParams isvParams = this;
        if (StringUtils.isNotBlank(this.publicKey)) {
            isvParams.setPublicKey(StringKit.autoDesensitization(this.publicKey));
        }
        return ((JSONObject) JSON.toJSON(isvParams)).toJSONString();
    }

}
