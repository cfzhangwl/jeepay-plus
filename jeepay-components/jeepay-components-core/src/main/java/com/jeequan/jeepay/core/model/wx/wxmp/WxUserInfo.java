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
package com.jeequan.jeepay.core.model.wx.wxmp;

import lombok.Data;

/**
 * 微信oauth2用户个人信息.
 * @author zx
 * @date 2020-10-11
 */
@Data
public class WxUserInfo {

    /**
     * openid	用户的标识
     */
    private String openid;
    /**
     * nickname	用户昵称
     */
    private String nickname;
    /**
     * headimgurl	用户头像，最后一个数值代表正方形头像大小（有0、46、64、96、132数值可选，0代表640*640正方形头像），
     * 用户没有头像时该项为空
     */
    private String headImgUrl;
    /**
     * unionid	用户统一标识。针对一个微信开放平台帐号下的应用，同一用户的unionid是唯一的。
     */
    private String unionId;

    /**
     * privilege	用户特权信息，json数组，如微信沃卡用户为（chinaunicom）
     */
    private String[] privileges;

}
