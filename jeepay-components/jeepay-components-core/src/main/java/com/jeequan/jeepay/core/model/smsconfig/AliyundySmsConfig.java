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
package com.jeequan.jeepay.core.model.smsconfig;

import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.io.Serializable;

/**
 * application.yml 移植到DB中的配置变量 阿里大于短信配置
 **/
@Data
@Slf4j
public class AliyundySmsConfig extends AbstractSmsConfig implements Serializable {

    public static final String endpointName = "cn-hangzhou";

    public static final String regionId = "cn-hangzhou";

    /** 产品名称:云通信短信API产品,开发者无需替换 **/
    public static final String product = "Dysmsapi";

    /** 产品域名,开发者无需替换 **/
    public static final String domain = "dysmsapi.aliyuncs.com";

    public static final byte BIZ_TYPE_REGISTER = 10;


    public static final AliyundySmsConfig parse(String val){

        if(StringUtils.isEmpty(val)){
            return null;
        }

        try {
            return JSONObject.parseObject(val, AliyundySmsConfig.class);
        } catch (Exception e) {
            log.error("【阿里大于短信配置】数据转换异常", e);
            return null;
        }
    }


    /** id **/
    private String accessKeyId;

    /** key **/
    private String accessKeySecret;

    /** 签名串 **/
    private String signName;

    /** 忘记密码模板ID **/
    private String forgetPwdTemplateId;

    /** 商户注册模板ID **/
    private String registerMchTemplateId;

    /** 商户登录模板ID **/
    private String loginMchTemplateId;

    /** 账号开通提醒模板ID **/
    private String accountOpenTemplateId;

    /** 会员手机号绑定模板ID **/
    private String mbrTelBindTemplateId;



}
