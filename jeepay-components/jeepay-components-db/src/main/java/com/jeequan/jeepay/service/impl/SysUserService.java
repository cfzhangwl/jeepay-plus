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
package com.jeequan.jeepay.service.impl;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.utils.InviteCodeUtil;
import com.jeequan.jeepay.core.utils.google.GoogleAuthUtil;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.mapper.AgentInfoMapper;
import com.jeequan.jeepay.service.mapper.MchInfoMapper;
import com.jeequan.jeepay.service.mapper.SysUserMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * <p>
 * 系统操作员表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2020-06-13
 */
@Service
public class SysUserService extends ServiceImpl<SysUserMapper, SysUser> {

    @Autowired private SysUserAuthService sysUserAuthService;
    @Autowired private SysUserRoleRelaService sysUserRoleRelaService;
    @Autowired private SysConfigService sysConfigService;
    @Autowired private MchInfoMapper mchInfoMapper;
    @Autowired private AgentInfoMapper agentInfoMapper;
    @Autowired private SysUserMchStoreRelaService mchStoreRelaService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private SysUserEntruleRelaService entruleRelaService;
    @Autowired private MchStoreDeviceService mchStoreDeviceService;
    @Autowired private AgentInfoService agentInfoService;

    /** 添加系统用户 **/
    @Transactional
    public void addSysUser(SysUser sysUser, String sysType, String loginPassword){

        //判断获取到选择的角色集合
//        String roleIdListStr = sysUser.extv().getString("roleIdListStr");
//        if(StringKit.isEmpty(roleIdListStr)) throw new BizException("请选择角色信息！");
//
//        List<String> roleIdList = JSONArray.parseArray(roleIdListStr, String.class);
//        if(roleIdList.isEmpty()) throw new BizException("请选择角色信息！");

        // 判断数据来源
        if( StringUtils.isEmpty(sysUser.getLoginUsername()) ) {
            throw new BizException("登录用户名不能为空！");
        }
        if( StringUtils.isEmpty(sysUser.getRealname()) ) {
            throw new BizException("姓名不能为空！");
        }
        if (sysUser.getRealname().length() > 12) {
            throw new BizException("姓名不得超过12个字符");
        }
        if( StringUtils.isEmpty(sysUser.getTelphone()) ) {
            throw new BizException("手机号不能为空！");
        }
        if(sysUser.getSex() == null ) {
            throw new BizException("性别不能为空！");
        }

        //登录用户名不可重复
        if( count(SysUser.gw().eq(SysUser::getSysType, sysType).eq(SysUser::getLoginUsername, sysUser.getLoginUsername())) > 0 ){
            throw new BizException("登录用户名已存在！");
        }
        //手机号不可重复 -校验平台类型用户
        if(CS.SYS_ROLE_TYPE.PLATFORM.equals(sysType) && count(SysUser.gw().eq(SysUser::getSysType, sysType).eq(SysUser::getTelphone, sysUser.getTelphone())) > 0 ){
            throw new BizException("手机号已存在！");
        }
        //员工号不可重复
        if( count(SysUser.gw().eq(SysUser::getSysType, sysType).eq(SysUser::getBelongInfoId, sysUser.getBelongInfoId()).eq(SysUser::getUserNo, sysUser.getUserNo())) > 0 ){
            throw new BizException("员工号已存在！");
        }

        //女  默认头像
        if(sysUser.getSex() != null && CS.SEX_FEMALE == sysUser.getSex()){
            sysUser.setAvatarUrl("https://jeequan.oss-cn-beijing.aliyuncs.com/jeepay/img/defava_f.png");
        }else{
            sysUser.setAvatarUrl("https://jeequan.oss-cn-beijing.aliyuncs.com/jeepay/img/defava_m.png");
        }

        // 商户拓展员类型 且是队长
        if (sysUser.getUserType() == com.jeequan.jeepay.core.entity.SysUser.UEST_TYPE_EXPAND && sysUser.getIsTeamLeader() == CS.YES) {
            LambdaUpdateWrapper<SysUser> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(com.jeequan.jeepay.core.entity.SysUser::getTeamId, sysUser.getTeamId());
            wrapper.set(com.jeequan.jeepay.core.entity.SysUser::getIsTeamLeader, CS.NO);
            this.update(wrapper);
        }

        resetSysUserPwdTime(sysUser, loginPassword);

        //1. 插入用户主表
        sysUser.setSysType(sysType); // 系统类型
        this.save(sysUser);

        Long sysUserId = sysUser.getSysUserId();

        // 添加邀请码， 邀请码不可重复
        String inviteCode = InviteCodeUtil.idToCode(sysUserId);
        if( count(SysUser.gw().eq(SysUser::getInviteCode, inviteCode)) > 0 ){
            throw new BizException("邀请码重复，请联系平台管理员！");
        }
        SysUser updateRecord = new SysUser();
        updateRecord.setSysUserId(sysUserId);
        updateRecord.setInviteCode(inviteCode);
        this.updateById(updateRecord);


        sysUserAuthService.addUserAuthDefault(sysUserId, sysUser.getLoginUsername(), sysUser.getTelphone(), loginPassword, sysType);

    }

    // password为空，代表是默认密码
    public void resetSysUserPwdTime(SysUser sysUser, String password) {

        // 过期天数
        Integer expireDay = sysConfigService.getDBSecurityConfig().getPasswordExpireDay();
        if (StringUtils.isBlank(password) || expireDay == null) {
            expireDay = 0;
        }

        Date date = new Date();
        sysUser.setLastResetPwdTime(date);
        sysUser.setPwdExpiredTime(expireDay == 0 ? date : DateUtil.offsetDay(date, expireDay));

    }

    //修改用户信息
    // resetAuthInfo: 当更改操作员信息功能时需要更新  true
    // 重置商户信息，代理商信息时，不需要更新。 因为会与密码同时更新，避免多余的update操作。
    @Transactional
    public void updateSysUser(SysUser sysUser, boolean resetAuthInfo){

        Long sysUserId = sysUser.getSysUserId();
        SysUser dbRecord = getById(sysUserId);

        if (dbRecord == null) {
            throw new BizException("该用户不存在");
        }

        // 商户拓展员类型 且是队长
        if (sysUser.getUserType() != null && sysUser.getIsTeamLeader() != null
                && sysUser.getUserType() == com.jeequan.jeepay.core.entity.SysUser.UEST_TYPE_EXPAND && sysUser.getIsTeamLeader() == CS.YES) {
            LambdaUpdateWrapper<SysUser> wrapper = new LambdaUpdateWrapper<>();
            wrapper.eq(com.jeequan.jeepay.core.entity.SysUser::getTeamId, sysUser.getTeamId());
            wrapper.set(com.jeequan.jeepay.core.entity.SysUser::getIsTeamLeader, CS.NO);
            this.update(wrapper);
        }

        // 避免更新空串
        if(StringUtils.isEmpty(sysUser.getTelphone())){
            sysUser.setTelphone(null);
        }

        //修改了手机号， 需要修改auth表信息
        if(StringUtils.isNotEmpty(sysUser.getTelphone()) && !dbRecord.getTelphone().equals(sysUser.getTelphone())){

            if (CS.SYS_ROLE_TYPE.PLATFORM.equals(dbRecord.getSysType())) {
                if(count(SysUser.gw().eq(SysUser::getSysType, dbRecord.getSysType()).eq(SysUser::getTelphone, sysUser.getTelphone())) > 0){
                    throw new BizException("该手机号已关联其他用户！");
                }
            }

            if(count(SysUser.gw().eq(SysUser::getSysType, dbRecord.getSysType()).eq(SysUser::getTelphone, sysUser.getTelphone())) > 0){
//                throw new BizException("该手机号已关联其他用户！");
                resetAuthInfo = true;
            }

            if(resetAuthInfo){
                sysUserAuthService.resetAuthInfo(sysUserId, null, sysUser.getTelphone(), false, null, dbRecord.getSysType());
            }

        }

        //修改了编号
        if(StringUtils.isNotEmpty(sysUser.getUserNo()) && dbRecord.getUserNo() != null && !dbRecord.getUserNo().equals(sysUser.getUserNo())){
            if(count(SysUser.gw().eq(SysUser::getSysType, dbRecord.getSysType()).eq(SysUser::getBelongInfoId, dbRecord.getBelongInfoId()).eq(SysUser::getUserNo, sysUser.getUserNo())) > 0){
                throw new BizException("该员工编号已关联其他用户！");
            }
        }

        // 避免更新空串
        if(StringUtils.isEmpty(sysUser.getLoginUsername())){
            sysUser.setLoginUsername(null);
        }
        //修改了登录名， 需要修改auth表信息
        if(StringUtils.isNotEmpty(sysUser.getLoginUsername()) && !dbRecord.getLoginUsername().equals(sysUser.getLoginUsername())){

            if(count(SysUser.gw().eq(SysUser::getSysType, dbRecord.getSysType()).eq(SysUser::getLoginUsername, sysUser.getLoginUsername())) > 0){
                throw new BizException("该登录用户名已关联其他用户！");
            }

            if(resetAuthInfo){
                sysUserAuthService.resetAuthInfo(sysUserId, sysUser.getLoginUsername(), null, false, null, dbRecord.getSysType());
            }
        }

        //修改用户主表
        baseMapper.updateById(sysUser);
    }


    /** 分配用户角色 **/
    @Transactional
    public void saveUserRole(Long userId, List<String> roleIdList) {

        //删除用户之前的 角色信息
        sysUserRoleRelaService.remove(SysUserRoleRela.gw().eq(SysUserRoleRela::getUserId, userId));
        for (String roleId : roleIdList) {
            SysUserRoleRela addRecord = new SysUserRoleRela();
            addRecord.setUserId(userId); addRecord.setRoleId(roleId);
            sysUserRoleRelaService.save(addRecord);
        }
    }

    /** 删除用户 **/
    @Transactional
    public void removeUser(SysUser sysUser, String sysType) {
        // 1.删除用户登录信息
        sysUserAuthService.remove(SysUserAuth.gw()
                .eq(SysUserAuth::getSysType, sysType)
                .in(SysUserAuth::getUserId, sysUser.getSysUserId())
        );
        // 2.删除用户角色信息
        sysUserRoleRelaService.remove(SysUserRoleRela.gw().eq(SysUserRoleRela::getUserId, sysUser.getSysUserId()));
        // 3.删除用户信息
        removeById(sysUser.getSysUserId());
        // 4.删除绑定门店信息
        mchStoreRelaService.remove(SysUserMchStoreRela.gw()
                .eq(SysUserMchStoreRela::getSysUserId, sysUser.getSysUserId())
        );
        // 删除用户权限关联表
        entruleRelaService.removeById(sysUser.getSysUserId());
    }


    /** 获取到商户的超管用户ID  **/
    public Long findMchAdminUserId(String mchNo){
        return mchInfoMapper.selectById(mchNo).getInitUserId();
    }

    /** 获取到代理商的超管用户ID  **/
    public Long findAgentAdminUserId(String agentNo){
        return agentInfoMapper.selectById(agentNo).getInitUserId();
    }

    /** 查询用户列表 **/
    public List<JSONObject> selectList(IPage iPage, SysUser queryObject) {

        Map<String, Object> params = genQueryParams(queryObject);
        params.put("limit", iPage.getSize());
        params.put("offset", iPage.offset());

        return baseMapper.selectUserPage(params);
    }

    /** 查询用户总数 **/
    public long queryCount(SysUser queryObject) {
        return baseMapper.selectUserCount(genQueryParams(queryObject));
    }

    public Map<String, Object> genQueryParams(SysUser queryObject) {

        Map<String, Object> params = new HashMap<>();

        if (StringUtils.isNotBlank(queryObject.getSysType())) {
            params.put("sysType", queryObject.getSysType());
        }
        if (StringUtils.isNotBlank(queryObject.getBelongInfoId())) {
            params.put("belongInfoId", queryObject.getBelongInfoId());
        }
        if (queryObject.getSysUserId() != null) {
            params.put("sysUserId", queryObject.getSysUserId());
        }
        if (StringUtils.isNotBlank(queryObject.getRealname())) {
            params.put("realname", queryObject.getRealname());
        }
        if (StringUtils.isNotBlank(queryObject.getTelphone())) {
            params.put("telphone", queryObject.getTelphone());
        }
        if (queryObject.getState() != null) {
            params.put("state", queryObject.getState());
        }
        if (queryObject.getTeamId() != null) {
            params.put("teamId", queryObject.getTeamId());
        }
        if (queryObject.getIsTeamLeader() != null) {
            params.put("isTeamLeader", queryObject.getIsTeamLeader());
        }
        if (queryObject.getUserType() != null) {
            params.put("userType", queryObject.getUserType());
        }

        return params;
    }


    /** 重置密码,  如果 resetPassword = true && newPwd = null 那么使用的系统默认密码。   */
    @Transactional
    public void resetUserAndAuthInfo(Long resetUserId, String authLoginUserName, String telphone, boolean resetPassword, String newPwd, String sysType){

        // 有更新基础信息
        if(StringUtils.isNotEmpty(authLoginUserName) || StringUtils.isNotEmpty(telphone)){
            SysUser sysUser = new SysUser();
            sysUser.setSysUserId(resetUserId).setLoginUsername(authLoginUserName).setTelphone(telphone);
            this.updateSysUser(sysUser, false);
        }

        // 更新认证信息
        sysUserAuthService.resetAuthInfo(resetUserId, authLoginUserName, telphone, resetPassword, newPwd, sysType);

    }


    @Transactional
    public void updateMFASecret(Long userId, String secretKey, Byte bindState){
        SysUser updateInfo = new SysUser();
        updateInfo.setSysUserId(userId);
        if (StringUtils.isNotEmpty(secretKey)) {
            updateInfo.setMfaSecretKey(secretKey);
        }
        if (bindState != null) {
            updateInfo.setMfaBindState(bindState);
        }
        updateById(updateInfo);
    }

    /** MFA验证 **/
    public void checkMFACode(Long userId, String verCode) {
        SysUser dbUser = getById(userId);
        if (dbUser == null || StringUtils.isEmpty(dbUser.getMfaSecretKey())) {
            throw new BizException("用户未绑定MFA验证！");
        }
        Boolean result = GoogleAuthUtil.checkByCode(verCode, dbUser.getMfaSecretKey());
        if (!result) {
            throw new BizException("MFA验证失败！");
        }
    }

    /** 绑定MFA验证 **/
    public void bindMFA(Long userId) {
        SysUser dbUser = getById(userId);
        if (dbUser == null) {
            throw new BizException("用户不存在");
        }
        if (dbUser.getMfaBindState() == CS.YES) {
            throw new BizException("当前用户已绑定MFA验证");
        }
        // 修改绑定信息
        SysUser updateInfo = new SysUser();
        updateInfo.setSysUserId(dbUser.getSysUserId());
        updateInfo.setMfaBindState(CS.YES);
        boolean result = updateById(updateInfo);
        if (!result) {
            throw new BizException("绑定MFA验证失败");
        }
    }

    /** 解除MFA验证 **/
    @Transactional
    public void relieveMFA(Long userId, String sysType) {
        SysUser dbUser = getOne(SysUser.gw().eq(SysUser::getSysUserId, userId).eq(StringUtils.isNotEmpty(sysType), SysUser::getSysType, sysType));
        if (dbUser == null) {
            throw new BizException("用户不存在");
        }
        if (dbUser.getMfaBindState() == CS.NO) {
            throw new BizException("用户未绑定MFA验证");
        }

        SysUser updateInfo = new SysUser();
        updateInfo.setMfaBindState(CS.NO);
        updateInfo.setMfaSecretKey("");
        // 修改绑定信息
        boolean result = update(updateInfo,
                SysUser.gw()
                .eq(SysUser::getSysUserId, dbUser.getSysUserId())
                .eq(SysUser::getMfaBindState, CS.YES)
        );
        if (!result) {
            throw new BizException("解除MFA验证失败");
        }
    }

    /** 解除操作员MFA验证 **/
    public void relieveOperatorMFA(Long currentUserId, Long operatorId) {
        // 当前用户是否为超管
        SysUser currentUser = getById(currentUserId);
        if (currentUser.getUserType() != SysUser.UEST_TYPE_ADMIN) {
            throw new BizException("用户权限不足");
        }
        String sysType = currentUser.getSysType();
        if (CS.SYS_ROLE_TYPE.PLATFORM.equals(sysType)) {
            sysType = null;
        }
        // 解除MFA验证
        relieveMFA(operatorId, sysType);
    }


    /** 更新上次登录时间 */
    public void updateLastLoginTime(Long sysUserId){

        if(sysUserId == null){
            return ;
        }

        SysUser updateRecord = new SysUser();
        updateRecord.setSysUserId(sysUserId);
        updateRecord.setLastLoginTime(new Date());
        updateById(updateRecord);
    }

    /**
     * @author: xiaoyu
     * @date: 2022/10/11 15:11
     * @describe: 绑定信息修改
     */
    @Transactional(rollbackFor = Exception.class)
    public void updateUserBindStore(SysUser sysUser, Byte dbUserType) {

        if (sysUser.getUserType() != null) {

            if (SysUser.UEST_TYPE_DIRECTOR == sysUser.getUserType() || SysUser.UEST_TYPE_CASHIER == sysUser.getUserType()) {

                MchInfo mchInfo = mchInfoService.getById(sysUser.getBelongInfoId());
                if (mchInfo == null) {
                    throw new BizException("商户不存在");
                }

                // 判断当前商户类型是否为M1商户
                if (!MchInfo.MCH_LEVEL_M1.equals(mchInfo.getMchLevel())) {
                    throw new BizException("请先修改为M1商户");
                }
            }

            // 如果用户类型更改 判断是否为店长与操作员类型修改
            if ((SysUser.UEST_TYPE_DIRECTOR == dbUserType || SysUser.UEST_TYPE_CASHIER == dbUserType) && !dbUserType.equals(sysUser.getUserType())) {
                // 清空当前用户已绑定的门店信息
                mchStoreRelaService.remove(SysUserMchStoreRela.gw().eq(SysUserMchStoreRela::getSysUserId, sysUser.getSysUserId()));

                // 删除用户权限关联
                entruleRelaService.removeById(sysUser.getSysUserId());
            }
        }
    }

    /**
     * 功能描述: 更新用户， 保证事务， 避免ctrl出现事务不回滚的问题。
     *
     * @param sysUser 更新的用户信息数据
     * @param recordId 更新的用户信息ID
     * @param currentUserId 当前登录用户ID
     * @Return: boolean  是否清空redis用户缓存
     * @Author: terrfly
     * @Date: 2022/10/14 10:29
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUserOnTx(SysUser sysUser, Long recordId, Long currentUserId) {

        //判断是否自己禁用自己
        if(recordId.equals(currentUserId) && sysUser.getState() != null && sysUser.getState() == CS.PUB_DISABLE){
            throw new BizException("系统不允许禁用当前登陆用户！");
        }

        Boolean isResetPass = sysUser.extv().getBoolean("resetPass"); // 是否重置密码
        Boolean isDefaultPass = sysUser.extv().getBoolean("defaultPass"); // 是否重置为默认密码
        String confirmNewPwd = sysUser.extv().getString("confirmPwd"); // 重置密码 && 自定义密码 时的密码原始数据
        Boolean isSetInviteCode = sysUser.extv().getBoolean("setInviteCode"); // 是否重置邀请码

        boolean delAuthenticationFlag = false;

        //如果用户被禁用，需要更新redis数据
        if(sysUser.getState() != null && sysUser.getState() == CS.PUB_DISABLE){
            delAuthenticationFlag = true;
        }

        // 查询所属用户的系统类型（ 不一定是运营平台用户 ）
        SysUser dbUserInfo = this.getById(recordId);

        // 绑定门店信息修改
        this.updateUserBindStore(sysUser, dbUserInfo.getUserType());

        //判断是否重置密码
        if (isResetPass != null && isResetPass) {
            String updatePwd = isDefaultPass == false ? Base64.decodeStr(confirmNewPwd) : null;

            sysUserAuthService.resetAuthInfo(recordId, null, null, true, updatePwd, dbUserInfo.getSysType());

            // 需要删除用户redis缓存信息
            delAuthenticationFlag = true;
        }

        // 是否重置邀请码
        if (isSetInviteCode != null && isSetInviteCode) {
            sysUser.setInviteCode(InviteCodeUtil.idToCode(recordId));
        }

        // 若手机号变更
        if (StringUtils.isNotEmpty(sysUser.getTelphone()) && !dbUserInfo.getTelphone().equals(sysUser.getTelphone())) {
            // 商户类型用户
            if (CS.SYS_ROLE_TYPE.MCH.equals(dbUserInfo.getSysType())) {
                MchInfo mchInfo = mchInfoService.getById(dbUserInfo.getBelongInfoId());
                // 用户为初始用户 同步修改商户信息商户联系人手机号
                if (mchInfo != null && mchInfo.getInitUserId().equals(dbUserInfo.getSysUserId())) {
                    MchInfo updateInfo = new MchInfo();
                    updateInfo.setMchNo(mchInfo.getMchNo());
                    updateInfo.setContactTel(sysUser.getTelphone());
                    mchInfoService.updateById(updateInfo);
                }
            }
            // 代理商类型用户
            if (CS.SYS_ROLE_TYPE.AGENT.equals(dbUserInfo.getSysType())) {
                AgentInfo agentInfo = agentInfoService.getById(dbUserInfo.getBelongInfoId());
                // 用户为初始用户 同步修改商户信息商户联系人手机号
                if (agentInfo != null && agentInfo.getInitUserId().equals(dbUserInfo.getSysUserId())) {
                    AgentInfo updateInfo = new AgentInfo();
                    updateInfo.setAgentNo(agentInfo.getAgentNo());
                    updateInfo.setContactTel(sysUser.getTelphone());
                    agentInfoService.updateById(updateInfo);
                }
            }
        }

        this.updateSysUser(sysUser, true);

        return delAuthenticationFlag;
    }

    /**
     * 商户编辑用户方法重写
     * @param sysUser
     * @param recordId
     * @param currentUserId
     * @param storeIdList
     * @param rulesList
     * @param userType
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUserOnTx2(SysUser sysUser, Long recordId, Long currentUserId, String storeIdList, String rulesList, byte userType) {
        boolean updateUserOnTx = this.updateUserOnTx(sysUser, recordId, currentUserId);

        if (sysUser.getUserType() != null) {
            // 修改用户为店长、店员
            if (SysUser.UEST_TYPE_DIRECTOR == sysUser.getUserType() || SysUser.UEST_TYPE_CASHIER == sysUser.getUserType()) {
                // 如果修改用户为店长、修改店长门店 跳过该操作
                if (SysUser.UEST_TYPE_DIRECTOR == sysUser.getUserType() && SysUser.UEST_TYPE_DIRECTOR == userType)  {

                }else {
                    // 绑定门店
                    mchStoreRelaService.bindStore(sysUser, storeIdList);

                    // APP无需传入此数据。
                    if(StringUtils.isEmpty(rulesList) && SysUser.UEST_TYPE_DIRECTOR == sysUser.getUserType()){
                        rulesList = JSONArray.toJSONString(Arrays.asList("USER_TYPE_11_INIT"));
                    }

                    if(StringUtils.isEmpty(rulesList) && SysUser.UEST_TYPE_CASHIER == sysUser.getUserType()){
                        rulesList = JSONArray.toJSONString(Arrays.asList("USER_TYPE_12_INIT"));
                    }

                    // 关联用户权限
                    entruleRelaService.userRela(sysUser, rulesList);
                }
            }else {
                // 删除绑定门店信息
                mchStoreRelaService.remove(SysUserMchStoreRela.gw()
                        .eq(SysUserMchStoreRela::getSysUserId, sysUser.getSysUserId())
                );
                // 删除用户权限关联
                entruleRelaService.removeById(recordId);
            }
        }

        return updateUserOnTx;
    }

    /** 添加系统用户 **/
    @Transactional
    public void addSysUser2(SysUser sysUser, String sysType, String loginPassword, String storeIdList, String rulesList){

        this.addSysUser(sysUser, sysType, loginPassword);

        // 如果当前用户为店长、店员
        if (SysUser.UEST_TYPE_DIRECTOR == sysUser.getUserType() || SysUser.UEST_TYPE_CASHIER == sysUser.getUserType()) {

            // 绑定门店
            mchStoreRelaService.bindStore(sysUser, storeIdList);

            // APP无需传入此数据。
            if(StringUtils.isEmpty(rulesList) && SysUser.UEST_TYPE_DIRECTOR == sysUser.getUserType()){
                rulesList = JSONArray.toJSONString(Arrays.asList("USER_TYPE_11_INIT"));
            }

            if(StringUtils.isEmpty(rulesList) && SysUser.UEST_TYPE_CASHIER == sysUser.getUserType()){
                rulesList = JSONArray.toJSONString(Arrays.asList("USER_TYPE_12_INIT"));
            }

            entruleRelaService.userRela(sysUser, rulesList);
        }
    }

    /** 验证刷脸设备是否允许当前用户登录 **/
    public MchStoreDevice checkFaceApp(com.jeequan.jeepay.core.entity.SysUser sysUser, String faceDevice) {
        if (StringUtils.isBlank(faceDevice)) {
            throw new BizException("设备参数不能为空");
        }
        if (sysUser.getUserType() != SysUser.UEST_TYPE_ADMIN && sysUser.getUserType() != SysUser.UEST_TYPE_DIRECTOR && sysUser.getUserType() != SysUser.UEST_TYPE_CASHIER) {
            throw new BizException("仅支持超管、店长、店员登录");
        }

        MchStoreDevice info = JSONObject.parseObject(faceDevice, MchStoreDevice.class);
        if (StringUtils.isAnyBlank(info.getDeviceNo(), info.getProvider())) {
            throw new BizException("设备参数不能为空");
        }

        MchStoreDevice mchStoreDevice = mchStoreDeviceService.getOne(MchStoreDevice.gw()
                .eq(MchStoreDevice::getDeviceNo, info.getDeviceNo())
                .eq(MchStoreDevice::getDeviceType, MchStoreDevice.DEVICE_TYPE_FACE_APP)
                .eq(MchStoreDevice::getProvider, info.getProvider())
                .eq(MchStoreDevice::getMchNo, sysUser.getBelongInfoId())
                .eq(MchStoreDevice::getBindState, CS.YES)
        );
        if (mchStoreDevice == null) {
            throw new BizException("请联系平台绑定设备或前往商户平台-设备管理-新建刷脸设备");
        }
        if (mchStoreDevice.getState() != CS.YES) {
            throw new BizException("当前设备已禁用");
        }
        if (sysUser.getUserType() == SysUser.UEST_TYPE_DIRECTOR || sysUser.getUserType() == SysUser.UEST_TYPE_CASHIER) {
            List<SysUserMchStoreRela> storeRelaList = mchStoreRelaService.list(SysUserMchStoreRela.gw().eq(SysUserMchStoreRela::getSysUserId, sysUser.getSysUserId()));
            if (CollUtil.isEmpty(storeRelaList)) {
                throw new BizException("当前用户未绑定门店，请先联系商户绑定门店");
            }
            if (storeRelaList.stream().noneMatch(i -> i.getStoreId().equals(mchStoreDevice.getStoreId()))) {
                throw new BizException("当前账号绑定门店与设备绑定门店不匹配");
            }
        }
        return mchStoreDevice;
    }


    /** 支付密码是否已经设置 **/
    public boolean hasSipwValidate(Long sysUserId){
        SysUser sysUser = this.getById(sysUserId);
        if(sysUser != null && StringUtils.isNotEmpty(sysUser.getSipw())){
            return true;
        }
        return false;
    }


    /** 验证密码是否正确 **/
    public boolean userSipwValidate(Long sysUserId, String originalPwd, boolean isEx) {

        SysUser sysUser = this.getById(sysUserId);
        if(sysUser == null || StringUtils.isEmpty(sysUser.getSipw())){
            throw new BizException("当前用户未设置支付密码，请进入[个人信息-安全信息]设置支付密码");
        }

        if(new BCryptPasswordEncoder().matches(originalPwd, sysUser.getSipw())){
            return true;
        }

        if(isEx){
            throw new BizException("支付密码验证失败");
        }

        return false;
    }

    /** 修改支付密码： confirmPwd= 是解密后的  **/
    public void updateUserSipw(Long sysUserId, String confirmPwd, String originalPwd) {

        // 如果设置了支付密码， 那么需要验证。
        if(hasSipwValidate(sysUserId)){
            // 验证支付密码
            this.userSipwValidate(sysUserId, originalPwd, true);
        }

        SysUser sysUser = new SysUser();
        sysUser.setSysUserId(sysUserId);
        sysUser.setSipw(new BCryptPasswordEncoder().encode(confirmPwd));
        this.updateById(sysUser);
    }

}
