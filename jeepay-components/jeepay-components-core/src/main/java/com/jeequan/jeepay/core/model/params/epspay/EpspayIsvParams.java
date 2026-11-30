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
package com.jeequan.jeepay.core.model.params.epspay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * 易票联 服务商参数定义
 *
 * @author yr
 * @site https://www.jeequan.com
 * @date 2023/03/27
 */
@Data
public class EpspayIsvParams extends IsvParams {

    /** 是否沙箱环境 */
    private Byte sandbox;
    /** 用户公钥证书 */
    private String publicKey;
    /** 用户私钥证书 */
    private String privateKey;
    /** 私钥文件保护密码 */
    private String privateKeyPwd;
    /** 签名证书序列号 */
    private String signNo;

    /** 平台商户编号 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.ISV_NO)
    private String acqSpId;
    /** 平台商户微信渠道号 */
    private String wechatChannelId;
    /** 平台商户支付宝渠道商 PID */
    private String alipayChannelId;

    /** 结算周期（微信、支付宝等的入金业务） **/
    private String settleWay;

    /** 交易分账结算周期 **/
    private String tradeSplitSettleWay;
    /** 交易分账费率方式 0：按单笔收费；1：按比例收费 **/
    private Byte tradeSplitSettleType;

    /** 提现周期 **/
    private String cashOutSettleWay;
    /** 提现费率方式 0：按单笔收费；1：按比例收费 **/
    private Byte cashOutSettleType;

    /** 是否开启代付 */
    private Byte openOtherPaySettle;
    /** 代付周期 **/
    private String otherPaySettleWay;
    /** 代付周期费率方式  0：按单笔收费；1：按比例收费 **/
    private Byte otherPaySettleType;
    /** 代付费率 比例 **/
    private String otherPaySettleRate;
    /** 代付费率 每笔 **/
    private String otherPaySettlePer;

    /** 节假日垫资费率方式 0：按单笔收费；1：按比例收费；结算周期 D+1 时有效 **/
    private Byte holidayType;
    /** D1 交易节假日附加收费的费率（只填数值，例如0.01） 上送时上送100*/
    private String holidayRate;
    /** D1 交易节假日附加收费的单笔加收费用 */
    private String holidayPer;

    /** 微信开户意愿地址 */
    private String wxUrl;
    /** 支付宝商家认证地址 */
    private String aliUrl;


    @Override
    public String deSenData() {
        EpspayIsvParams isvParams = this;
        if (StringUtils.isNotBlank(isvParams.privateKeyPwd)) {
            isvParams.setPrivateKeyPwd(StringKit.autoDesensitization(isvParams.privateKeyPwd));
        }
        return ((JSONObject) JSON.toJSON(isvParams)).toJSONString();
    }
}
