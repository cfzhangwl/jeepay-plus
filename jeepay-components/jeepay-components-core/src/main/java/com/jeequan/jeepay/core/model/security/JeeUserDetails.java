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
package com.jeequan.jeepay.core.model.security;

import com.jeequan.jeepay.core.entity.SysUser;
import com.jeequan.jeepay.core.jwt.JWTPayload;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/*
* 实现Spring Security的UserDetails接口
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/6/8 16:34
*/
@Slf4j
@Data
public class JeeUserDetails implements UserDetails {

    /** 系统用户信息 **/
    private SysUser sysUser;

    /** 密码 **/
    private String credential;

    /** 角色+权限 集合   （角色必须以： ROLE_ 开头） **/
    private Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();

    /** 缓存标志 **/
    private String cacheKey;

    /** 登录类型 */
    private String loginType;

    /** 登录IP **/
    private String loginIp;

    /** 商户类型 **/
    private Byte mchType;

    /** 认证类型，见  CREDENTIAL_AUTH_TYPE **/
    private String authType;

    /** 门店ID列表 **/
    private List<Long> storeIdList;

    /** 登录代理商/商户/平台状态 **/
    private Byte infoState;

    //此处的无参构造，为json反序列化提供
    public JeeUserDetails() {
    }

    public JeeUserDetails(SysUser sysUser, String credential) {

        this.setSysUser(sysUser);
        this.setCredential(credential);

        //做一些初始化操作
    }

    public JeeUserDetails(SysUser sysUser, String credential, List<Long> storeIdList) {
        this.setSysUser(sysUser);
        this.setCredential(credential);
        this.setStoreIdList(storeIdList);
        //做一些初始化操作
    }

    public JeeUserDetails(SysUser sysUser, String credential, Byte infoState) {
        this.setSysUser(sysUser);
        this.setCredential(credential);
        this.setInfoState(infoState);
        //做一些初始化操作
    }

    /** spring-security 需要验证的密码 **/
    @Override
    public String getPassword() {
        return getCredential();
    }

    /** spring-security 登录名 **/
    @Override
    public String getUsername() {
        return getSysUser().getSysUserId() + "";
    }

    /** 账户是否过期 **/
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /** 账户是否已解锁 **/
    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    /** 密码是否过期 **/
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /** 账户是否开启 **/
    @Override
    public boolean isEnabled() {
        return true;
    }

    /** 获取权限集合 **/
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    public static JeeUserDetails getCurrentUserDetails() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) {
            return null;
        }

        try {
            return (JeeUserDetails) authentication.getPrincipal();
        }catch (Exception e) {
            return null;
        }
    }


    // 判断是否app登录
    public boolean isAppLogin(){
        return JWTPayload.LOGIN_PAGE_TYPE.APP.equals(getLoginType()) || JWTPayload.LOGIN_PAGE_TYPE.LITE.equals(getLoginType());
    }


    /** 是否扩展员登录 **/
    public boolean isEpUser(){
        return this.getSysUser() != null && this.getSysUser().getUserType() != null && this.getSysUser().getUserType() == SysUser.UEST_TYPE_EXPAND;
    }

    /** 获取当前登录者ID **/
    public Long getSysUserId(){
        return this.getSysUser() != null ? this.getSysUser().getSysUserId() : null;
    }


}
