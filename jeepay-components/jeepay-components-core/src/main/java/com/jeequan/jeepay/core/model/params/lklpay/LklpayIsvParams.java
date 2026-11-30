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
package com.jeequan.jeepay.core.model.params.lklpay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvParams;
import lombok.Data;

/**
 * 拉卡拉 isv参数定义
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/4/13 17:08
 */
@Data
public class LklpayIsvParams extends IsvParams {

    /** 是否沙箱环境 */
    private Byte sandbox;

    /** appId */
    private String appId;

    /** 证书序列号 */
    private String serialNo;

    /** 机构代码 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.ISV_NO)
    private String orgCode;

    /** 微信渠道号 */
    private String wxChannelId;

    /** 微信开通意愿二维码url */
    private String wxOpenUrl;

    /** 支付宝开通意愿二维码url */
    private String aliChannelExtUrl;

    /** 私钥证书 */
    private String privateCert;

    /** 公钥证书 */
    private String publicCert;

    @Override
    public String deSenData() {
        LklpayIsvParams isvParams = this;
//        if (StringUtils.isNotBlank(this.appId)) {
//            isvParams.setAppId(StringKit.autoDesensitization(this.appId));
//        }
//        if (StringUtils.isNotBlank(this.serialNo)) {
//            isvParams.setSerialNo(StringKit.autoDesensitization(this.serialNo));
//        }
        return ((JSONObject) JSON.toJSON(isvParams)).toJSONString();
    }
}
