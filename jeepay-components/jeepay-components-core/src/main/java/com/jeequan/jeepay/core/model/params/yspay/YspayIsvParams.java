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
package com.jeequan.jeepay.core.model.params.yspay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvParams;
import lombok.Data;

/**
 * 银盛 isv参数定义
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/7/8 11:02
 */
@Data
public class YspayIsvParams extends IsvParams {

    /** 加密方式 RSA/SM */
    private String signType;

    /** 结算方式 1- T1  2-D1 3-D0 */
    private String settType;

    /** 服务商号 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.ISV_NO)
    private String partnerId;

    /** 代理商编号 */
    private String agtMercId;

    /** 客户经理 */
    private String cusMgrNm;

    /** 微信渠道拓展二维码URL */
    private String wxOpenUrl;

    /** 微信公众号/小程序 appId **/
    private String wxAppId;

    /** 支付宝渠道拓展二维码URL **/
    private String aliChannelExtUrl;

    /** 银盛机构号 【已废弃】*/
    private String src;

    /** D1费率（%） **/
    private String day1RateFee;

    /** D1最低收费（单位元） **/
    private String day1RateBottom;

    /** D0费率（%） **/
    private String day0RateFee;

    /** D0最低收费（单位元） **/
    private String day0RateBottom;

    /** POS秘钥 */
    private String posPrivateKey;

    /** 私钥证书秘钥 */
    private String privateKeyPassword;

    /** 私钥证书文件 （.pfx/.sm2） */
    private String privateKeyFile;

    /** 银盛公钥证书文件 （.cer） */
    private String publicKeyFile;

    /** 银盛国密公钥证书文件 （.cer） */
    private String publicKeySm2File;

    @Override
    public String deSenData() {
        YspayIsvParams isvParams = this;
        return ((JSONObject) JSON.toJSON(isvParams)).toJSONString();
    }

    /** 银盛垫资费率 **/
    public JSONObject getYsFeeConfig(YspayIsvParams isvParams) {
        JSONObject result = new JSONObject();
        result.put("day1RateFee", isvParams.getDay1RateFee());
        result.put("day1RateBottom", isvParams.getDay1RateBottom());
        result.put("day0RateFee", isvParams.getDay0RateFee());
        result.put("day0RateBottom", isvParams.getDay0RateBottom());
        return result;

    }
}
