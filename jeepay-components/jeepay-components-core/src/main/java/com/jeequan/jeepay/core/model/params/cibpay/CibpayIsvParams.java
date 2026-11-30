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
package com.jeequan.jeepay.core.model.params.cibpay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.model.params.IsvParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 兴业银行  服务商配置
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2023/5/30 10:09
 */
@Data
public class CibpayIsvParams extends IsvParams {

    /** 是否沙箱环境  1-是 */
    private Byte sandbox;

    /**
     * 响应报文验签开关，1-将进行验签，0-不进行验签
     */
    private Byte respSignSwitch;

    /** KeyId **/
    private String keyId;

    /** PriKey **/
    private String priKey;

    /** RespPubKey **/
    private String respPubKey;

    /** ReqParamEncryptKey
     *  字段加密密钥
     * */
    private String reqParamEncryptKey;

    /** 微信公众号appid **/
    private String wxSubAppid;

    /** 微信小程序appid **/
    private String wxLiteSubAppid;



    @Override
    public String deSenData() {

        CibpayIsvParams isvParams = this;
       if (StringUtils.isNotBlank(this.priKey)) {
           isvParams.setPriKey(StringKit.autoDesensitization(this.priKey));
       }
       if (StringUtils.isNotBlank(this.respPubKey)) {
           isvParams.setRespPubKey(StringKit.autoDesensitization(this.respPubKey));
       }
       if (StringUtils.isNotBlank(this.reqParamEncryptKey)) {
           isvParams.setReqParamEncryptKey(StringKit.autoDesensitization(this.reqParamEncryptKey));
       }
        return ((JSONObject) JSON.toJSON(isvParams)).toJSONString();
    }

}
