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
package com.jeequan.jeepay.core.model.params.ruipay;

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
 * 瑞银信 服务商参数定义
 *
 * @author yr
 * @site https://www.jeequan.com
 * @date 2022/8/23 16:00
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RuipayIsvParams extends IsvParams {

    /** 是否沙箱环境 */
    private Byte sandbox;

    /** 商户私钥文件（交易使用） ryxss_pkcs8_rsa_private_key */
    private String cooperatorPriKey;

    /** 瑞银信公钥文件（交易使用） ryxsmzf_rsa_public_key */
    private String smzfPubKey;

    /** 合作方标识Cooperator */
    @ChannelMchId(type = ChannelMchIdTypeEnum.ISV_NO)
    private String cooperator;

    /** 接入方id（进件使用） */
    private String accessId;

    /** 机构Id（进件使用） */
    private String orgId;

    /** 服务商机构标识码 银联 */
    private String pnrInsIdCd;

    /** 服务端公钥（进件使用） */
    private String publicKey;

    /** 客户端私钥（进件使用） */
    private String privateKey;

    /** 微信开户意愿地址 */
    private String wxUrl;

    /** 支付宝商家认证地址 */
    private String aliUrl;

    /** 支付授权目录 */
    private String jsapiPath;

    /** 子商户号 */
    private String subAppId;


    @Override
    public String deSenData() {
        RuipayIsvParams isvParams = this;
        if (StringUtils.isNotBlank(this.publicKey)) {
            isvParams.setPublicKey(StringKit.autoDesensitization(this.publicKey));
        }
        if (StringUtils.isNotBlank(this.privateKey)) {
            isvParams.setPrivateKey(StringKit.autoDesensitization(this.privateKey));
        }
        return ((JSONObject) JSON.toJSON(isvParams)).toJSONString();
    }
}
