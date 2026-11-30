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
package com.jeequan.jeepay.core.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 微信公众号提醒配置
 **/
@Data
public class DBAppPushConfig implements Serializable {

    public final static String GT_APP_PUSH = "https://restapi.getui.cn";

    /** uniPush版本，1-1.0   2-2.0 **/
    private Byte uniPushVersion;

    /** AppID **/
    private String uniPushAppId;

    /** AppKey **/
    private String uniPushAppKey;

    /** MasterSecret **/
    private String uniPushMasterSecret;

    /** uniPush2.0 uniPush云函数URL **/
    private String uniPushCloudUrl;

    /** uniPush2.0  uniPush查询失效cid云函数URL **/
    private String uniPushQueryInvalidatedCidsUrl;

}
