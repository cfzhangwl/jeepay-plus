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
package com.jeequan.jeepay.core.model.params.unionpay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.NormalMchParams;
import lombok.Data;

/*
 * 银联支付 普通商户参数定义
 *
 * @author jmdhappy
 * @site https://www.jeequan.com
 * @date 2021/12/01 10:51
 */
@Data
public class UnionpayNormalMchParams extends NormalMchParams {

    /** 是否沙箱环境 */
    private Byte sandbox;

    /** 商户号 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String merId;

    /** 敏感加密证书 */
    private String encryptCert;

    /** 商户私钥证书,签名使用 */
    private String merPrivateCert;

    /** 商户私钥证书密码 */
    private String merPrivateCertPwd;

    /** 验签中级证书 */
    private String unionMiddleCert;

    /** 验签根证书 */
    private String unionRootCert;

    @Override
    public String deSenData() {
        UnionpayNormalMchParams mchParams = this;
        return ((JSONObject) JSON.toJSON(mchParams)).toJSONString();
    }

}
