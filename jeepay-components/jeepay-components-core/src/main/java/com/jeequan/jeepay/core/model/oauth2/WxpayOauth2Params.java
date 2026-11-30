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
package com.jeequan.jeepay.core.model.oauth2;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
* 微信 oauth2相关参数
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/11/9 14:26
*/
@Data
public class WxpayOauth2Params extends Oauth2Params{

    /** 是否使用子商户的 小程序账号（ 目前仅小程序使用 ） 1-是 0-否  **/
    private Byte isUseSubmchAccount;

    /** 申请服务商的 公众号的 appID */
    private String appId;

    /** 申请服务商的 公众号应用AppSecret */
    private String appSecret;

    /** 小程序的 appID */
    private String liteAppId;

    /** 小程序的 AppSecret */
    private String liteAppSecret;

    /** 小程序的 原始ID */
    private String liteGhid;

    /** 小程序的 版本（env :  release - 正式、test - 开发、 preview - 体验） */
    private String liteEnv;

    /** 小程序的 页面路径 */
    private String litePagePath;

    /** 小程序的中间页URL  */
    private String litePageRedirectPageUrl;

    /** 小程序的链接占位符  */
    private String urlPlaceholder;

    /** oauth2地址 */
    private String oauth2Url;

    /** 跳转链接 */
    private String qrUrl;

    @Override
    public String deSenData() {

        WxpayOauth2Params isvParams = this;
        if (StringUtils.isNotBlank(this.appSecret)) {
            isvParams.setAppSecret(StringKit.str2Star(this.appSecret, 4, 4, 6));
        }
        if (StringUtils.isNotBlank(this.liteAppSecret)) {
            isvParams.setLiteAppSecret(StringKit.str2Star(this.liteAppSecret, 4, 4, 6));
        }
        return ((JSONObject)JSON.toJSON(isvParams)).toJSONString();
    }
}
