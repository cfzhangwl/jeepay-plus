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
package com.jeequan.jeepay.thirdparty.device.speaker.jsdSpeaker;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.device.ISpeakerService;
import com.jeequan.jeepay.core.model.device.JsdParams;
import com.jeequan.jeepay.core.model.device.PayOrderInfo4Device;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/*
* 云喇叭厂商： 金士盾
*
* @author xy
* @site https://www.jeequan.com
* @date 2021/6/8 18:10
*/
@Slf4j
@Service
public class JsdSpeakerService implements ISpeakerService {

    private static final String REQ_URL = "http://139.224.51.127/push";

    @Override
    public void send(JSONObject deviceParams, PayOrderInfo4Device payOrderInfo) throws BizException {
        sendCustomMsg(deviceParams, payOrderInfo);
    }

    @Override
    public void sendCustomMsg(JSONObject deviceParams, PayOrderInfo4Device payOrderInfo) {

        JsdParams jsdParams = getJsdParams(deviceParams);
        JSONObject reqParams = JsdUtil.getSpeakData(jsdParams.getProviderParams().getCustomContent(), payOrderInfo);

        JSONObject resJSON = JsdUtil.post(REQ_URL, jsdParams, reqParams);

        if (resJSON == null) {
            throw new BizException("请求失败");
        }
        if (resJSON.getIntValue("code") != 0) {
            throw new BizException(resJSON.getString("msg"));
        }
    }

    private JsdParams getJsdParams(JSONObject deviceParams) {
        JSONObject jsdJSON = new JSONObject();
        jsdJSON.put("providerParams", JSON.parseObject(deviceParams.getString("providerParams")));
        jsdJSON.put("deviceParams", JSON.parseObject(deviceParams.getString("deviceParams")));

        return JSON.parseObject(jsdJSON.toJSONString(), JsdParams.class);
    }

}
