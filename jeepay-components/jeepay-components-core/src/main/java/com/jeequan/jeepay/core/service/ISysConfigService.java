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
package com.jeequan.jeepay.core.service;

import cn.hutool.crypto.symmetric.SM4;
import com.jeequan.jeepay.core.model.*;

public interface ISysConfigService {

    /** 获取应用的配置参数 **/
    DBApplicationConfig getDBApplicationConfig();

    /** 获取公众号消息配置参数 **/
    DBWxMpConfig getDBWxMpConfig();

    /** 获取OCR配置参数 **/
    DBOCRConfig getOcrConfig();

    /** 获取OSS配置参数 **/
    DBOSSConfig getOssConfig();

    /** 获取OSS配置参数 **/
    DBOEMConfig getOemConfig();

    /** 获取app  push配置参数 **/
    DBAppPushConfig getDBAppPushConfig();

    /** 获取百度语音配置参数 **/
    DBBaiduBceConfig getDBBaiduBceConfig();

    /** 获取隐私政策与服务协议配置参数 **/
    DBTreatyConfig getTreatyConfig();

    /** 高德地图 配置参数 **/
    DBApiMapConfig getDBApiMapConfig();

    /** 系统安全 配置参数 **/
    DBsecurityConfig getDBSecurityConfig();

    /** 默认配置 配置参数 **/
    DBDefaultConfig getDBDefaultConfig();

    /** 获取SM4对象（http请求参数相关） **/
    SM4 getHttpMessageSM4();

}
