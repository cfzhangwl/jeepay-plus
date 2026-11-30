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
package com.jeequan.jeepay.core.entity;

import com.jeequan.jeepay.core.model.BaseModel;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <p>
 * 系统用户表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-04-23
 */
@Data
@Accessors(chain = true)
public class SysUser extends BaseModel {

    private static final long serialVersionUID=1L;

    public final static byte UEST_TYPE_ADMIN = 1;
    public final static byte UEST_TYPE_NORMAL = 2;
    public final static byte UEST_TYPE_EXPAND = 3;
    public final static byte UEST_TYPE_DIRECTOR = 11;
    public final static byte UEST_TYPE_CASHIER = 12;

    /**
     * 系统用户ID
     */
    private Long sysUserId;

    /**
     * 登录用户名
     */
    private String loginUsername;

    /**
     * 真实姓名
     */
    private String realname;

    /**
     * 手机号
     */
    private String telphone;

    /**
     * 性别 0-未知, 1-男, 2-女
     */
    private Byte sex;

    /**
     * 头像地址
     */
    private String avatarUrl;

    /**
     * 员工编号
     */
    private String userNo;

    /**
     * 邀请码
     */
    private String inviteCode;

    /**
     * 用户类型： 1-超级管理员 2-普通用户 3-拓展员
     */
    private Byte userType;

    /**
     * 团队ID
     */
    private Long teamId;

    /**
     * 是否队长 1-是 0-否
     */
    private Byte isTeamLeader;

    /**
     * 状态 0-停用 1-启用
     */
    private Byte state;

    /**
     * 所属系统： MGR-运营平台, MCH-商户中心
     */
    private String sysType;

    /**
     * 所属商户ID / 0(平台)
     */
    private String belongInfoId;

    /**
     * MFA绑定状态 0-未绑定 1-已绑定
     */
    private Byte mfaBindState;

    /**
     * MFA验证秘钥
     */
    private String mfaSecretKey;

    /**
     * 预留信息（最多十个字）
     */
    private String safeWord;

    /**
     * 密码过期时间
     */
    private Date pwdExpiredTime;

    /**
     * 最后一次重置密码时间
     */
    private Date lastResetPwdTime;

    /**
     * 上次登录时间
     */
    private Date lastLoginTime;

    /**
     * 支付密码(敏感信息密码Sensitive information password)
     */
    private String sipw;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;


}
