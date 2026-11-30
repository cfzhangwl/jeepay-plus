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
package com.jeequan.jeepay.mch.ctrl;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.DesensitizedUtil;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.ctrls.AbstractCtrl;
import com.jeequan.jeepay.core.entity.SysUser;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.BaseModel;
import com.jeequan.jeepay.core.model.security.JeeUserDetails;
import com.jeequan.jeepay.db.entity.MchInfo;
import com.jeequan.jeepay.db.entity.MemberInfo;
import com.jeequan.jeepay.db.entity.PayInterfaceDefine;
import com.jeequan.jeepay.db.entity.SysUserMchStoreRela;
import com.jeequan.jeepay.mch.config.SystemYmlConfig;
import com.jeequan.jeepay.service.impl.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 通用ctrl类
 *
 * @author terrfly
 * @modify zhuxiao
 * @site https://www.jeequan.com
 * @date 2021-04-27 15:50
 */
public abstract class CommonCtrl extends AbstractCtrl {

    @Autowired protected SystemYmlConfig mainConfig;
    @Autowired protected SysConfigService sysConfigService;
    @Autowired protected MemberInfoService memberInfoService;
    @Autowired protected MchInfoService mchInfoService;
    @Autowired protected SysUserMchStoreRelaService sysUserMchStoreRelaService;
    @Autowired protected PayInterfaceDefineService payInterfaceDefineService;

    /** 获取当前用户ID */
    protected JeeUserDetails getCurrentUser(){

        return (JeeUserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /** 获取当前商户ID **/
    protected String getCurrentMchNo() {
        return getCurrentUser().getSysUser().getBelongInfoId();
    }

    /**
     * 获取当前用户登录IP
     * @return
     */
    protected String getIp() {
        return getClientIp();
    }

    /**
     * 校验当前用户是否为超管
     * @return
     */
    protected ApiRes checkIsAdmin() {
        SysUser sysUser = getCurrentUser().getSysUser();
        if (sysUser.getUserType() != com.jeequan.jeepay.db.entity.SysUser.UEST_TYPE_ADMIN) {
            return ApiRes.fail(ApiCodeEnum.SYS_PERMISSION_ERROR);
        }else {
            return null;
        }

    }

    /** 当前是否为普通商户 **/
    protected boolean getIsNormalMch() {
        return getCurrentUser().getMchType() == CS.MCH_TYPE_NORMAL;
    }

    /** model 存入会员头像 **/
    public void setAvatarUrl(List<? extends BaseModel> modeList) {

        if(modeList == null || modeList.isEmpty()){
            return ;
        }
        ArrayList<String> mbrIdList = new ArrayList<>();
        for (BaseModel model:modeList) {
            JSONObject json = (JSONObject) JSONObject.toJSON(model);
            String mbrId = json.getString("mbrId");
            mbrIdList.add(mbrId);
        }
        List<MemberInfo> defineList = memberInfoService.list(MemberInfo.gw().select(MemberInfo::getAvatarUrl, MemberInfo::getMbrId).in(MemberInfo::getMbrId, mbrIdList));
        for (BaseModel model : modeList) {
            JSONObject json = (JSONObject) JSONObject.toJSON(model);
            String mbrId = json.getString("mbrId");

            if(StringUtils.isBlank(mbrId)) {
                continue;
            }

            for (MemberInfo define : defineList) {
                if (mbrId.equals(define.getMbrId())) {
                    model.addExt("avatarUrl", define.getAvatarUrl());
                }
            }
        }
    }

    /** 会员头像地址默认值获取 **/
    public String getMemberAvatarDefault() {
        Collections.shuffle(CS.MEMBER_AVATAR_ICON);
        return CS.MEMBER_AVATAR_ICON.get(0);
    }

    /** 手机号多用户信息处理返回 **/
    public JSONObject getResultUserList(List<com.jeequan.jeepay.db.entity.SysUser> userList, boolean isSelect) {
        if (CollectionUtil.isEmpty(userList)) {
            return null;
        }
        if (userList.size() > 1 || isSelect) {
            JSONObject result = new JSONObject();
            result.put("hasAnyUser", true);
            ArrayList<JSONObject> userArr = new ArrayList<>();
            userList.stream().forEach(item -> {
                MchInfo mchInfo = mchInfoService.getById(item.getBelongInfoId());

                JSONObject userInfo = new JSONObject();
                userInfo.put("userId", Base64.encode(item.getSysUserId().toString().getBytes(StandardCharsets.UTF_8)));
                userInfo.put("realName", item.getRealname());
                userInfo.put("avatarUrl", item.getAvatarUrl());
                userInfo.put("userType", item.getUserType());
                if (mchInfo != null) {
                    userInfo.put("infoNo", DesensitizedUtil.mobilePhone(mchInfo.getMchNo()));
                    userInfo.put("infoName", mchInfo.getMchName());
                    userInfo.put("createdAt", DateUtil.format(mchInfo.getCreatedAt(), DatePattern.NORM_DATE_PATTERN));
                    if (item.getSysUserId().equals(mchInfo.getInitUserId())) {
                        userInfo.put("initUser", true);
                    }
                }
                // 店员用户返回门店信息
                if (SysUser.UEST_TYPE_CASHIER == item.getUserType()) {
                    List<SysUserMchStoreRela> storeInfo = sysUserMchStoreRelaService.list(
                            SysUserMchStoreRela.gw()
                                    .eq(SysUserMchStoreRela::getSysUserId, item.getSysUserId())
                                    .eq(SysUserMchStoreRela::getUserType, SysUser.UEST_TYPE_CASHIER)
                    );
                    if (CollectionUtil.isNotEmpty(storeInfo)) {
                        userInfo.put("storeName", storeInfo.get(0).getStoreName());
                        userInfo.put("storeId", storeInfo.get(0).getStoreId());
                    }
                }

                userArr.add(userInfo);
            });
            result.put("userArr", userArr);
            return result;
        }
        return null;
    }

    /** model 存入支付接口名称 **/
    public void setIfName(List<? extends BaseModel> modeList) {

        if(modeList == null || modeList.isEmpty()){
            return ;
        }
        ArrayList<String> ifCodeList = new ArrayList<>();
        for (BaseModel model:modeList) {
            JSONObject json = (JSONObject) JSONObject.toJSON(model);
            String ifCode = json.getString("ifCode");
            ifCodeList.add(ifCode);
        }
        List<PayInterfaceDefine> defineList = payInterfaceDefineService.list(PayInterfaceDefine.gw()
                .select(PayInterfaceDefine::getIfCode, PayInterfaceDefine::getIfName, PayInterfaceDefine::getIcon, PayInterfaceDefine::getBgColor)
                .in(PayInterfaceDefine::getIfCode, ifCodeList));
        for (BaseModel model : modeList) {
            JSONObject json = (JSONObject) JSONObject.toJSON(model);
            String ifCode = json.getString("ifCode");

            if(StringUtils.isBlank(ifCode)) {
                continue;
            }

            for (PayInterfaceDefine define : defineList) {
                if (ifCode.equals(define.getIfCode())) {
                    model.addExt("ifName", define.getIfName());
                    model.addExt("icon", define.getIcon());
                    model.addExt("bgColor", define.getBgColor());
                }
            }
        }
    }
}
