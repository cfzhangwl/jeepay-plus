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
package com.jeequan.jeepay.core.model.params.jlpay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 嘉联支付
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2024/3/11 9:47
 */
@Data
public class JlpayIsvParams extends IsvParams {

    /** 是否沙箱环境 */
    private Byte sandbox;

    /** 微信公众号下单默认APPID  1-oauth2 0-不上送 */
    private Byte wxJsapiAppIdDefault;

    /** 商户登录账号短信通知  0：不发送 1：发送 */
    private String merchLoginNotify;

    /** 提现初始密码短信通知  0：不发送 1：发送 */
    private String withdrawPasswordNotify;

    /** 商户签约短信通知  0：不发送 1：发送 */
    private String signNotify;

    /** 微信支付宝实名认证短信通知  0：不发送 1：发送 */
    private String realnameNotify;

    /** T0结算费率 */
    private String settleT0Fee;

    /** appId **/
    private String appId;

    /** 机构号 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.ISV_NO)
    private String orgCode;

    /** 开发者私钥（V5） **/
    private String privateKey;

    /** 嘉联公钥（V5） **/
    private String publicKey;

    /** 嘉联POS验签公钥（RSA） **/
    private String posPublicKey;


    @Override
    public String deSenData() {
        JlpayIsvParams isvParams = this;
        if (StringUtils.isNotBlank(this.privateKey)) {
            isvParams.setPrivateKey(StringKit.autoDesensitization(this.privateKey));
        }
        if (StringUtils.isNotBlank(this.publicKey)) {
            isvParams.setPublicKey(StringKit.autoDesensitization(this.publicKey));
        }
        if (StringUtils.isNotBlank(this.posPublicKey)) {
            isvParams.setPosPublicKey(StringKit.autoDesensitization(this.posPublicKey));
        }
        return ((JSONObject) JSON.toJSON(isvParams)).toJSONString();
    }
}
