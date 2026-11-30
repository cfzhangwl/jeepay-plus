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
public class DBBaiduBceConfig implements Serializable {

    public final static String BAIDU_OAUTH_URL = "https://aip.baidubce.com/oauth/2.0/token?";

    public static String TEXT_TO_SPEECH_TYPE_BAIDU = "baidu"; // 百度
    public static String TEXT_TO_SPEECH_TYPE_CUSTOM = "custom"; // 自组合
    public static String TEXT_TO_SPEECH_TYPE_WECHAT = "wechat"; // 微信同声传译

    /** 商户移动端到账语音消息播报方式 **/
    private String textToSpeechType;

    /** baiduBceAppKey **/
    private String baiduBceAppKey;

    /** baiduBceAppSecret **/
    private String baiduBceAppSecret;

}
