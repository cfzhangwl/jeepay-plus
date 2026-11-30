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
package com.jeequan.jeepay.core.interfaces.wxmp;

import com.jeequan.jeepay.core.entity.MchWxmpUser;
import com.jeequan.jeepay.core.model.DBWxMpConfig;
import com.jeequan.jeepay.core.model.wx.wxmp.WxUserInfo;

import java.util.List;

/*
* 接口：微信公众号授权回调 code -> openid
*
* @author zx
* @site https://www.jeequan.com
* @date 2021/5/8 15:14
*/
public interface IWxMpTemplateMsgService {

    /**
     * 回调code 获取accessToken 获取wxUserInfo
     * @param code
     * @return
     */
    WxUserInfo code2WxUserInfo(String code, DBWxMpConfig wxMpConfig);

    /**
     * 发送模板消息
     * @param userList
     * @param templateMessage
     */
    void sendTemplateMessage(List<MchWxmpUser> userList, String templateMessage, DBWxMpConfig wxMpConfig);
}
