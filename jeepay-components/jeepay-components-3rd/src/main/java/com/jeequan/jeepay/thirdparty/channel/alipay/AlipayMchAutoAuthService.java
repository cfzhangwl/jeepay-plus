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
package com.jeequan.jeepay.thirdparty.channel.alipay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alipay.api.domain.AlipayOpenAuthTokenAppModel;
import com.alipay.api.request.AlipayOpenAuthTokenAppRequest;
import com.alipay.api.response.AlipayOpenAuthTokenAppResponse;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.paychannel.IMchAutoAuthService;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.thirdparty.model.AlipayClientWrapper;
import com.jeequan.jeepay.thirdparty.service.ConfigContextQueryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/*
* 支付宝： 商户授权实现类
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/6/8 17:21
*/
@Service
@Slf4j
public class AlipayMchAutoAuthService implements IMchAutoAuthService {

    @Autowired private ConfigContextQueryService configContextQueryService;


    @Override
    public JSONObject mchAuth(MchAppConfigContext mchAppConfigContext, String appAuthCode) {

        AlipayClientWrapper alipayClientWrapper = configContextQueryService.getAlipayClientWrapper(mchAppConfigContext, CS.IF_CODE.ALIPAY);

        AlipayOpenAuthTokenAppRequest request = new AlipayOpenAuthTokenAppRequest();
        AlipayOpenAuthTokenAppModel model = new AlipayOpenAuthTokenAppModel();
        model.setGrantType("authorization_code");
        model.setCode(appAuthCode);
        request.setBizModel(model);

        // expiresIn: 该字段已作废，应用令牌长期有效，接入方不需要消费该字段
        // reExpiresIn: 刷新令牌的有效时间（从接口调用时间作为起始时间），单位到秒
        // DateUtil.offsetSecond(new Date(), Integer.parseInt(resp.getExpiresIn()));
        AlipayOpenAuthTokenAppResponse resp = alipayClientWrapper.execute(request);
        if(!resp.isSuccess()){
            throw new BizException(AlipayKit.appendErrMsg(resp.getMsg(), resp.getSubMsg()));
        }

        return (JSONObject) JSON.toJSON(resp);
    }
}
