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
package com.jeequan.jeepay.core.model.params.terpay;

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
 * 国通星驿 服务商参数定义
 *
 * @author yr
 * @site https://www.jeequan.com
 * @date 2022/10/17 16:00
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class TerpayIsvParams extends IsvParams {

    /** 是否沙箱环境 */
    private Byte sandbox;

    /** 机构号 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.ISV_NO)
    private String agetId;

    /** 移动支付appid（微信渠道号）[用于入网即切到指定渠道，可在入网前向运营人员获取] */
    private String agetAppid;

    /** 服务商的微信公众号AppSecret[用于公众号AppId配置] */
    private String wxJsapiAppSecret;

    /** 服务商的微信小程序AppSecret[用于小程序AppId配置] */
    private String wxLiteAppSecret;

    /** 服务商机构标识码 银联 备注：之前交易已经在三方配好的，这个字段可以不上送 */
    private String fpid;

    /** 机构公钥 */
    private String publicKey;

    /** 免签免密结算费率 % **/
    private String ratePosM;

    /** 云闪付结算费率 % **/
    private String ratePosS;

    /** 渠道异步通知地址域名（将我方支付网关域名配置到星驿付后，得到的星驿付内部通知地址域名。如http://192.168.130.163:8009/yyfToIsvhbjqkj/） */
    private String notifyUrl;

    // ============================== 分账产品费用信息（XZY001 costProduct） ==============================
    // 仅保留需服务商配置的项目；其余费用项由后端固定值上送（见 buildCostProduct）

    /** 商户分账手续费配置（%，XZY001 开通分账时上送，默认 0.01） */
    private String divisionFee;

    /** 分账手续费承担方（share-出款方 receiver-入账方），XZY016 分账发起时按此决定 feeOutRatio/feeInRatio，未配置默认出款方 */
    private String feePayer;

    /** 默认年费项目版本（0-标准版，1-高级版，2-纯年费版，4-基础版） */
    private String splitCostVersion;

    @Override
    public String deSenData() {
        TerpayIsvParams isvParams = this;
        if (StringUtils.isNotBlank(this.publicKey)) {
            isvParams.setPublicKey(StringKit.autoDesensitization(this.publicKey));
        }
        if (StringUtils.isNotBlank(this.wxJsapiAppSecret)) {
            isvParams.setWxJsapiAppSecret(StringKit.autoDesensitization(this.wxJsapiAppSecret));
        }
        if (StringUtils.isNotBlank(this.wxLiteAppSecret)) {
            isvParams.setWxLiteAppSecret(StringKit.autoDesensitization(this.wxLiteAppSecret));
        }
        return ((JSONObject) JSON.toJSON(isvParams)).toJSONString();
    }
}
