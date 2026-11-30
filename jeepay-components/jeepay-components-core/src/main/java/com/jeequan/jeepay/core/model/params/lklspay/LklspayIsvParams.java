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
package com.jeequan.jeepay.core.model.params.lklspay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 拉卡拉 isv参数定义
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/4/13 17:08
 */
@Data
public class LklspayIsvParams extends IsvParams {

    /** 是否沙箱环境 */
    private Byte sandbox;

    /** appId */
    private String appId;

    /** 合作方编号 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.ISV_NO)
    private String userNo;

    /** 用户名 */
    private String clientId;
    /** 密码 */
    private String clientSecret;

    /** APP用户名 （用于商户进件成功后的修改--更换token使用） */
    private String appUserName;
    /** APP密码 （用于商户进件成功后的修改--更换token使用） */
    private String appPassword;

    /** 机构代码 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.ISV_NO)
    private String orgCode;

    /** 归属活动信息 拓客SAAS分配 */
    private String activityId;

    /** 汇拓客平台用户RSA私钥 */
    private String rsaPrivateKey;
    /** 汇拓客平台RSA公钥 */
    private String rsaPublicKey;

    /** 微信开通意愿二维码url */
    private String wxOpenUrl;
    /** 支付宝开通意愿二维码url */
    private String aliChannelExtUrl;

    /** 【POS推送】用户私钥 订单通知模式，仅需公钥解密即可 */
//    private String posPrivateKey;
    /** 【POS推送】汇拓客平台公钥 */
    private String posPublicKey;

    /** 拉卡拉证书序列号 */
    private String serialNo;
    /** 交易私钥证书 */
    private String privateCert;
    /** 交易公钥证书 */
    private String publicCert;

    @Override
    public String deSenData() {
        LklspayIsvParams isvParams = this;
        if (StringUtils.isNotBlank(this.rsaPrivateKey)) {
            isvParams.setRsaPrivateKey(StringKit.autoDesensitization(this.rsaPrivateKey));
        }
        if (StringUtils.isNotBlank(this.rsaPublicKey)) {
            isvParams.setRsaPublicKey(StringKit.autoDesensitization(this.rsaPublicKey));
        }
        if (StringUtils.isNotBlank(this.posPublicKey)) {
            isvParams.setPosPublicKey(StringKit.autoDesensitization(this.posPublicKey));
        }
        return ((JSONObject) JSON.toJSON(isvParams)).toJSONString();
    }
}
