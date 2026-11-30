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

import com.jeequan.jeepay.core.model.applyment.CashoutFee;
import lombok.Data;

/**
* DB的默认配置
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/5/16 17:05
*/
@Data
public class DBDefaultConfig {

    /** 默认服务商号 */
    private String defaultIsvNo;

    /** 自营商户号 */
    private String platformSelfMchNo;

    /** 商户注册是否必填邀请码 */
    private Byte mchRegisterInviteCodeRequired;

    /** 商户注册是否开启便捷收银台 */
    private Byte mchRegisterSelfCashierState;

    /** 商户注册是否开启WEB收银台 */
    private Byte mchRegisterWebCashierState;

    /** 商户注册是否开启会员功能 */
    private Byte mchRegisterMemberState;

    /** 商户会员最大储值余额 */
    private Long mchMbrMaxBalance;

    /** 商户注册默认级别 */
    private String mchRegisterLevel;

    /** 微信小程序审核帐号 */
    private String wxAuditUser;

    /** 提现手续费配置 */
    private CashoutFee castOutFeeRule;

    /** 默认登录密码 */
    private String defaultPassword;

    /** 是否开启商户进件预审功能 */
    private Byte mchApplymentPreAudit;
    /** 商户自主进件时间限制 */
    private String mchApplyTimeLimit;

    /** 是否开启代理商进件预审功能 */
    private Byte agentApplymentPreAudit;
    /** 代理商发起进件默认时间限制 */
    private String agentApplyTimeLimit;

    /** 代理商注册时是否审核 */
    private Byte agentRegisterIsAudit;

    /** 代理商新增下级代理时是否审核 */
    private String agentNewSubIsAudit;

    /** 代理商注册是否必填邀请码 */
    private Byte agentRegisterInviteCodeRequired;

    /** 代理商是否支持划拨码牌、设备 */
    private Byte isSupportAgentAllot;

    /** 进件图片上传大小 M **/
    private String applymentImgUploadSize;
}



