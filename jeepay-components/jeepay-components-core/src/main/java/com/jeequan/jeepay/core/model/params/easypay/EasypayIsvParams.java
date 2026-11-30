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
package com.jeequan.jeepay.core.model.params.easypay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;

/**
 * 易生支付 服务商参数定义
 *
 * @author yr
 * @site https://www.jeequan.com
 * @date 2023/01/03
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class EasypayIsvParams extends IsvParams {

    /** 是否沙箱环境 */
    private Byte sandbox;

    /** 微信公众号下单默认APPID  1-oauth2 0-不上送 */
    private Byte wxJsapiAppIdDefault;

    /** 结算方式 1-T1 2-D1 3-D0 */
    private Byte settType;

    /** D0（实时入账）默认扣率，最小值为0.01） */
    private String calcVal;

    /** 交易机构号（客户编号） */
    @ChannelMchId(type = ChannelMchIdTypeEnum.ISV_NO)
    private String orgId;

    /** 交易私钥 */
    private String privateKey;

    /** 交易公钥 */
    private String publicKey;

    /** 进件机构号 */
    private String clientCode;

    /** 渠道秘钥 */
    private String agentSignKey;

    /** 微信开户意愿地址 */
    private String wxUrl;

    /** 支付宝商家认证地址 */
    private String aliUrl;

    /** 支付宝appId-支付宝PID（如果不填，默认使用易生支付的） */
    private String aliAppId;

    /** 服务商微信渠道号（仅用于微信商户简称及客服号码修改） */
    private String wxChannelId;


    @Override
    public String deSenData() {
        EasypayIsvParams isvParams = this;
        if (StringUtils.isNotBlank(isvParams.privateKey)) {
            isvParams.setPrivateKey(StringKit.autoDesensitization(isvParams.privateKey));
        }if (StringUtils.isNotBlank(isvParams.publicKey)) {
            isvParams.setPublicKey(StringKit.autoDesensitization(isvParams.publicKey));
        }
        return ((JSONObject) JSON.toJSON(isvParams)).toJSONString();
    }
}
