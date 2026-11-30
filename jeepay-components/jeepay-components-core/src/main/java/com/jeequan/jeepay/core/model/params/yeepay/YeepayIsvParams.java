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
package com.jeequan.jeepay.core.model.params.yeepay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/*
 * 易宝
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2024/3/29 8:48
 */
@Data
public class YeepayIsvParams extends IsvParams {

    /** 商户入驻类型  1 线下  2 线上 **/
    public static final byte OFFLINE = 1;
    public static final byte ONLINE = 2;

    /** 商户结算周期 */
    public static final String SETTLE_CYCLE_T1 = "T1";
    public static final String SETTLE_CYCLE_D1 = "D1";
    public static final String SETTLE_CYCLE_T1_MANUAL = "T1_MANUAL";
    public static final String SETTLE_CYCLE_D1_MANUAL = "D1_MANUAL";

    /** T1/D1计费策略  SINGLE_FIXED :单笔固定  单笔百分比: SINGLE_PERCENT */
    public static final String RATE_TYPE_SINGLE_FIXED = "SINGLE_FIXED";
    public static final String RATE_TYPE_SINGLE_PERCENT = "SINGLE_PERCENT";


    /** 商户入驻类型  1 线下  2 线上 */
    private Byte mchApplyType;

    /**T1/D1结算计费策略  SINGLE_FIXED :单笔固定  单笔百分比: SINGLE_PERCENT , 默认是： SINGLE_FIXED */
    private String rateType;

    /** 结算手续费，单位：元（不填默认0.00） */
    private String settleFee;

    /** 企业账户提现标准版单笔固定值,单位元（不填默认0.00） */
    private String eWithdrawFixfee;

    /** 微信公众号下单默认APPID  1-oauth2 0-不上送 */
    private Byte wxJsapiAppIdDefault;

    /** 服务商编号（主体商编） */
    @ChannelMchId(type = ChannelMchIdTypeEnum.ISV_NO)
    private String parentMerchantNo;

    /** 平台商编号（填写时，入网的商户将会挂载在平台商下） */
    private String platformMchNo;

    /** 应用标识 **/
    private String appKey;

    /** 微信渠道号 **/
    private String wxChannelId;

    /** 私钥 **/
    private String privateKey;

    /** 微信开户意愿地址 */
    private String wxUrl;
    /** 支付宝商家认证地址 */
    private String aliUrl;

    @Override
    public String deSenData() {
        YeepayIsvParams isvParams = this;
        if (StringUtils.isNotBlank(this.privateKey)) {
            isvParams.setPrivateKey(StringKit.autoDesensitization(this.privateKey));
        }
        return ((JSONObject) JSON.toJSON(isvParams)).toJSONString();
    }

    /** 服务商展示参数 **/
    public Object getShowConfig(YeepayIsvParams isvParams) {
        JSONObject result = new JSONObject();
        result.put("mchApplyType", isvParams.getMchApplyType());
        return result;
    }
}
