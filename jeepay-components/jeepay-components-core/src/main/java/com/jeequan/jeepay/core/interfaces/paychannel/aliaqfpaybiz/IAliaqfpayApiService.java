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
package com.jeequan.jeepay.core.interfaces.paychannel.aliaqfpaybiz;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.params.aliaqfpay.AliaqfpayIsvParams;

/*
 * 支付宝安全发API接口
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2023/4/3 9:52
 */
public interface IAliaqfpayApiService {

    /** 获取支付宝个人协议页面签约接口 **/
    String userAgreementPageSign(AliaqfpayIsvParams aliaqfpayIsvParams, String appId);

    /** 查询支付宝个人协议页面签约接口 **/
    String queryUserAgreementPageSign(AliaqfpayIsvParams aliaqfpayIsvParams, String appId);

    /** 资金记账本开通接口 **/
    String fundAccountbookCreate(AliaqfpayIsvParams aliaqfpayIsvParams, String appId, String mchNo, String agreementNo);

    /** 资金转账页面接口 **/
    String fundTransPage(AliaqfpayIsvParams aliaqfpayIsvParams, String appId, String mchNo, Long transAmount);

    /** 记账本信息查询接口 **/
    JSONObject fundAccountbookQuery(MchAppConfigContext mchAppConfigContext);


}
