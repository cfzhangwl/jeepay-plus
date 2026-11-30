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
package com.jeequan.jeepay.core.model.rqrs.msg;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.experimental.Accessors;
import lombok.extern.slf4j.Slf4j;

import java.io.Serializable;

/*
* 渠道用户ID信息包装类
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/10/11 15:31
*/
@Slf4j
@Data
@Accessors(chain = true)
@AllArgsConstructor
public class ChannelUserInfoMsg implements Serializable {

    /** 获取用户ID的授权地址 **/
    private String redirectUrl;

    /** 渠道的唯一获取用户信息标识， 微信： 公众号appId, 支付宝为固定2088开头的appId  **/
    private String channelAppId;

    /** 生成 **/
    public static ChannelUserInfoMsg gen(String redirectUrl, String channelAppId){
        return new ChannelUserInfoMsg(redirectUrl, channelAppId);
    }

}





