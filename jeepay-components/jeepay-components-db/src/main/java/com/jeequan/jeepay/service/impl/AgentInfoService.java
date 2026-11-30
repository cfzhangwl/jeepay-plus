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

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.core.utils.DateKit;
import com.jeequan.jeepay.core.utils.InviteCodeUtil;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.mapper.AgentInfoMapper;
import com.jeequan.jeepay.service.mapper.RateConfigMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 代理商信息表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-03-12
 */
@Service
public class AgentInfoService extends ServiceImpl<AgentInfoMapper, AgentInfo> {

    @Autowired private SysUserService sysUserService;
    @Autowired private SysUserAuthService sysUserAuthService;
    @Autowired private IsvInfoService isvInfoService;
    @Autowired private PayOrderService payOrderService;
    @Autowired private MchApplymentService mchApplymentService;
    @Autowired private MchAppService mchAppService;
    @Autowired private InfoAccountService infoAccountService;
    @Autowired private RateConfigMapper rateConfigMapper;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private MchStoreDeviceService mchStoreDeviceService;
    @Autowired private SysConfigService sysConfigService;
    @Autowired private AgentInfoService agentInfoService;
    @Autowired private AgentConfigService agentConfigService;

    @Transactional(rollbackFor = Exception.class)
    public void addAgent(AgentInfo agentInfo, String loginPassword, boolean isAudit) {

        // 当前服务商状态是否正确
        IsvInfo isvInfo = isvInfoService.getById(agentInfo.getIsvNo());
        if (isvInfo == null || isvInfo.getState() == CS.NO) {
            throw new BizException("当前服务商不可用");
        }

        // 代理商等级
        agentInfo.setLevel(1); //一级代理商
        // 包含上级代理商
        if(StringUtils.isNotEmpty(agentInfo.getPid())){
            AgentInfo parentAgent = getById(agentInfo.getPid());
            agentInfo.setLevel(parentAgent.getLevel() + 1);
        }

        if (isAudit) {
            // 查询配置是否需要审核
            SysConfig sysConfig = sysConfigService.getById("agentNewSubIsAudit");
            if(sysConfig != null && "1".equals(sysConfig.getConfigVal())){
                // 待平台审核
                agentInfo.setState(AgentInfo.AUDIT_STATE_UN_AUTH);
            }
        }

        // 插入代理商基本信息
        boolean saveResult = save(agentInfo);
        if (!saveResult) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
        }

        // 插入用户信息
        SysUser sysUser = new SysUser();
        sysUser.setLoginUsername(agentInfo.getLoginUsername());
        sysUser.setRealname(agentInfo.getContactName());
        sysUser.setTelphone(agentInfo.getContactTel());
        sysUser.setUserNo(agentInfo.getAgentNo());
        sysUser.setBelongInfoId(agentInfo.getAgentNo());
        sysUser.setSex(CS.SEX_MALE);
        sysUser.setUserType(com.jeequan.jeepay.core.entity.SysUser.UEST_TYPE_ADMIN);
        sysUser.setState(CS.YES);
        sysUserService.addSysUser(sysUser, CS.SYS_ROLE_TYPE.AGENT, loginPassword);

        // 存入代理商的默认用户ID
        AgentInfo updateRecord = new AgentInfo();
        updateRecord.setAgentNo(agentInfo.getAgentNo());
        updateRecord.setInitUserId(sysUser.getSysUserId());
        saveResult = updateById(updateRecord);
        if (!saveResult) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
        }

        // 初始化账户数据
        infoAccountService.initAgentAccount(agentInfo.getAgentNo());

        // 代理商的默认费率
        List<RateConfig> rateConfigList = new ArrayList<>();

        String applyGroupKey = AgentConfig.GROUP_KEY_APPLYMENT_CONFIG;
        List<AgentConfig> agentConfigList = new ArrayList<>();

        // 包含代理商
        if(StringUtils.isNotEmpty(agentInfo.getPid())){

            // 查询上级代理商的
            rateConfigList = rateConfigMapper.selectList(RateConfig.gw()
                    .eq(RateConfig::getInfoId, RateConfig.appendInfoByAgentDef(agentInfo.getPid()))
                    .eq(RateConfig::getInfoType, CS.SYS_ROLE_TYPE.AGENT)
            );
            // 查询上级代理商的进件配置
            LambdaQueryWrapper<AgentConfig> queryWrapper = AgentConfig.gw().eq(AgentConfig::getAgentNo, agentInfo.getPid());
            queryWrapper.eq(AgentConfig::getGroupKey, applyGroupKey);
            agentConfigService.list(queryWrapper).stream().forEach(item -> {
                item.setAgentNo(agentInfo.getAgentNo());
                agentConfigList.add(item);
            });
        }else{
            // 查询服务商的默认费率
            rateConfigList = rateConfigMapper.selectList(RateConfig.gw()
                    .eq(RateConfig::getInfoId, RateConfig.appendInfoByAgentDef(agentInfo.getIsvNo()))
                    .eq(RateConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
            );
            // 查询平台的代理商默认进件配置
            JSONObject applyGroupJson = sysConfigService.selectByGroupKey("defaultConfig");
            // 代理商进件配置管理方式-默认
            agentConfigList.add(new AgentConfig(agentInfo.getAgentNo(), AgentConfig.KEY_APPLYMENT_AUDIT_MODE, AgentConfig.KEY_APPLYMENT_AUDIT_MODE_DEF, applyGroupKey));
            // 代理商进件是否需要运营平台预审核
            agentConfigList.add(new AgentConfig(agentInfo.getAgentNo(), AgentConfig.KEY_AGENT_APPLYMENT_PRE_AUDIT_CONFIG, applyGroupJson.getString("agentApplymentPreAudit"), applyGroupKey));
            // 代理商发起进件时间限制
            agentConfigList.add(new AgentConfig(agentInfo.getAgentNo(), AgentConfig.KEY_AGENT_APPLY_TIME_LIMIT_CONFIG, applyGroupJson.getString("agentApplyTimeLimit"), applyGroupKey));
        }
        if (agentConfigList.size() > 0) {
            // 如果有配置条数再进行插入操作，否则给新用户展示页面初始化的内容（即使用默认配置）
            agentConfigService.saveBatch(agentConfigList);
        }
        for (RateConfig rateConfig : rateConfigList) {
            rateConfig.setInfoId(RateConfig.appendInfoByAgent(agentInfo.getAgentNo()));
            rateConfig.setInfoType(CS.SYS_ROLE_TYPE.AGENT);
            rateConfig.setUpdatedAt(null);
            rateConfig.setUpdatedAt(null);
            rateConfigMapper.insert(rateConfig);
        }

    }


    /** 查询顶级代理商 **/
    public String queryTopAgentNo(String currentAgentNo){

        List<String> allAgentNo = queryAllParentAgentNo(currentAgentNo);
        return allAgentNo.isEmpty() ? null : allAgentNo.get(0);
    }

    /** 所有的代理商号码 : 顺序  顶级代理商 --》 二级 --》 ... --》 商户直接代理商 */
    public List<String> queryAllParentAgentNo(String currentAgentNo){

        List<String> result = new ArrayList<>();
        recursionQueryPid(currentAgentNo, result);

        // 反转
        Collections.reverse(result);

        return result;
    }

    /** 所有的下级代理商号码 （当前 和 所有的下级代理商 ） */
    public List<String> queryAllSubAgentNo(String currentAgentNo){

        List<String> result = new ArrayList<>();
        recursionQuerySubAgentId(currentAgentNo, result);
        return result;
    }

    /** 所有的直接下级代理商号码 （当前 和 所有的直接下级代理商 ） */
    public List<String> querySubAgentNo(String currentAgentNo){

        List<String> result = new ArrayList<>();
        result.add(currentAgentNo);

        // 查询下级代理商
        List<AgentInfo> agentInfoList = this.list(AgentInfo.gw().select(AgentInfo::getAgentNo).eq(AgentInfo::getPid, currentAgentNo));
        if (CollUtil.isEmpty(agentInfoList)) {
            return result;
        }

        result.addAll(agentInfoList.stream().map(AgentInfo::getAgentNo).collect(Collectors.toList()));
        return result;
    }


    /** 递归查询上级代理商 */
    private void recursionQueryPid(String agentNo, List<String> result){

        // 号码为空
        if(StringUtils.isEmpty(agentNo)){
            return ;
        }

        // 加入当前代理商号码
        result.add(agentNo);

        // 查询上级代理商
        AgentInfo agentInfo = this.getOne(AgentInfo.gw().select(AgentInfo::getPid).eq(AgentInfo::getAgentNo, agentNo));

        // 获取不到上级代理商
        if(agentInfo == null || StringUtils.isEmpty(agentInfo.getPid())){
            return;
        }

        // 继续查询
        recursionQueryPid(agentInfo.getPid(), result);
    }



    /** 递归查询下级代理商 */
    private void recursionQuerySubAgentId(String agentNo, List<String> result){

        // 号码为空
        if(StringUtils.isEmpty(agentNo)){
            return ;
        }

        // 加入当前代理商号码
        result.add(agentNo);

        // 查询上级代理商
        List<AgentInfo> agentInfoList = this.list(AgentInfo.gw().select(AgentInfo::getAgentNo).eq(AgentInfo::getPid, agentNo));

        for (AgentInfo agentInfo : agentInfoList) {
            recursionQuerySubAgentId(agentInfo.getAgentNo(), result);
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public List<Long> removeByAgentNo(String agentNo) {
            // 0.当前代理商是否存在
            AgentInfo agentInfo = getById(agentNo);
            if (agentInfo == null) {
                throw new BizException("该代理商不存在");
            }

            // 是否存在商户
            long mchCount = mchInfoService.count(MchInfo.gw().eq(MchInfo::getAgentNo, agentNo));
            if (mchCount > 0) {
                throw new BizException("该代理商已存在下级商户，不可删除");
            }

            // 是否存在下级代理
            long subAgentCount = count(AgentInfo.gw().eq(AgentInfo::getPid, agentNo));
            if (subAgentCount > 0) {
                throw new BizException("该代理商已存在下级代理，不可删除");
            }

            // 是否存在设备
            long deviceCount = mchStoreDeviceService.count(MchStoreDevice.gw().eq(MchStoreDevice::getAgentNo, agentNo));
            if (deviceCount > 0) {
                throw new BizException("该代理商已存在门店设备，不可删除");
            }

            // 1.查看当前代理商是否存在交易数据
            long payCount = payOrderService.count(PayOrder.gw().eq(PayOrder::getAgentNo, agentNo));
            if (payCount > 0) {
                throw new BizException("该代理商已存在交易数据，不可删除");
            }

            // 1.1.2查看当前代理商是否存在交易数据
            long subCount = count(AgentInfo.gw().eq(AgentInfo::getPid, agentNo));
            if (subCount > 0) {
                throw new BizException("该代理商已存在子代理，不可删除");
            }

            // 1.1当前代理商是否存在进件记录
            long applyMentCount = mchApplymentService.count(MchApplyment.gw().eq(MchApplyment::getAgentNo, agentNo));
            if (applyMentCount > 0) {
                throw new BizException("该代理商已存在进件信息，不可删除");
            }

            // 3.删除当前代理商支付接口配置参数
            List<String> appIdList = new LinkedList<>();
            mchAppService.list(MchApp.gw().eq(MchApp::getAgentNo, agentNo)).forEach(item -> appIdList.add(item.getAppId()));

            List<SysUser> userList = sysUserService.list(SysUser.gw()
                    .eq(SysUser::getBelongInfoId, agentNo)
                    .eq(SysUser::getSysType, CS.SYS_ROLE_TYPE.AGENT)
            );

            // 4.删除当前代理商应用信息
            if (CollectionUtils.isNotEmpty(appIdList)) {
                mchAppService.removeByIds(appIdList);
            }

            // 返回的用户id
            List<Long> userIdList = new ArrayList<>();
            for (SysUser user:userList) {
                userIdList.add(user.getSysUserId());
            }

            if (CollectionUtils.isNotEmpty(userList)) {
                // 5.删除当前代理商用户子用户信息
                sysUserAuthService.remove(SysUserAuth.gw().in(SysUserAuth::getUserId, userIdList));
            }

            // 6.删除当前代理商的登录用户
            sysUserService.remove(SysUser.gw()
                    .eq(SysUser::getBelongInfoId, agentNo)
                    .eq(SysUser::getSysType, CS.SYS_ROLE_TYPE.AGENT)
            );

            // 7.删除当前代理商
            boolean removeMchInfo = removeById(agentNo);
            if (!removeMchInfo) {
                throw new BizException("删除当前代理商失败");
            }
            return userIdList;

    }

    public JSONObject agentCount(String agentNo, List<String> agentSubList, JSONObject paramJSON) {
        String dateRange = paramJSON.getString("queryDateRange");
        String isQueryAll = (String) paramJSON.getOrDefault("isQueryAll", "");
        String createdStart = null;
        String createdEnd = null;

        if (StringUtils.isEmpty(isQueryAll)) {
            // 获取查询时间请求参数  [开始时间,  结束时间]
            Date[] queryDateRangeArray = DateKit.getQueryDateRange(dateRange);
            if (StringUtils.isEmpty(dateRange)) {   // 如果未传入参数默认为当天
                // 今日时间范围
                queryDateRangeArray = DateKit.getQueryDateRange("today");
            }

            createdStart = DateUtil.formatDateTime(queryDateRangeArray[0]);
            createdEnd = DateUtil.formatDateTime(queryDateRangeArray[1]);
        }
        JSONObject result = new JSONObject();

        // 代理商总数
        long agentAllCount = count(AgentInfo.gw()
                .eq(StringUtils.isNotBlank(agentNo), AgentInfo::getPid, agentNo)
                .in(CollUtil.isNotEmpty(agentSubList), AgentInfo::getPid, agentSubList)
        );
        result.put("agentAllCount", agentAllCount);

        // 新增代理商数
        long agentNewCount = count(AgentInfo.gw()
                .eq(StringUtils.isNotBlank(agentNo), AgentInfo::getPid, agentNo)
                .in(CollUtil.isNotEmpty(agentSubList), AgentInfo::getPid, agentSubList)
                .ge(StringUtils.isNotEmpty(createdStart), AgentInfo::getCreatedAt, createdStart)
                .le(StringUtils.isNotEmpty(createdEnd), AgentInfo::getCreatedAt, createdEnd)
        );

        result.put("agentNewCount", agentNewCount);
        // 活动代理商数
        long agentOnCount = count(AgentInfo.gw()
                .eq(StringUtils.isNotBlank(agentNo), AgentInfo::getPid, agentNo)
                .in(CollUtil.isNotEmpty(agentSubList), AgentInfo::getPid, agentSubList)
                .eq(AgentInfo::getState, CS.YES)
                .ge(StringUtils.isNotEmpty(createdStart), AgentInfo::getCreatedAt, createdStart)
                .le(StringUtils.isNotEmpty(createdEnd), AgentInfo::getCreatedAt, createdEnd)
        );
        result.put("agentOnCount", agentOnCount);
        return result;
    }


    /** 更新代理商信息， 返回需要清除登录信息的userIdSet  **/
    @Transactional
    public Set<Long> updateAgent(AgentInfo updateInfo, JSONObject updateJson, boolean resetPass, String confirmPwd){

        // 待删除用户登录信息的ID list
        Set<Long> removeCacheUserIdList = new HashSet<>();

        // 如果商户状态为禁用状态，清除该商户用户登录信息
        if (updateInfo.getState() == CS.NO) {
            sysUserService.list( SysUser.gw().select(SysUser::getSysUserId).eq(SysUser::getBelongInfoId, updateInfo.getAgentNo()).eq(SysUser::getSysType, CS.SYS_ROLE_TYPE.AGENT) )
                    .stream().forEach(u -> removeCacheUserIdList.add(u.getSysUserId()));
        }

        // 获取商户超管
        Long agentAdminUserId = sysUserService.findAgentAdminUserId(updateInfo.getAgentNo());


        //判断是否重置密码
        if (resetPass) {

            //删除超管登录信息
            removeCacheUserIdList.add(agentAdminUserId);

        }

        // 转换钱包冻结金额
        if (updateJson != null && StringUtils.isNotBlank(updateJson.getString("freezeAmount"))){
            updateInfo.setFreezeAmount(AmountUtil.convertDollar2CentLong(updateJson.getString("freezeAmount")));
            // 没有冻结金额时，清除冻结原因
            updateInfo.setFreezeDesc(updateInfo.getFreezeAmount() > 0 ? updateInfo.getFreezeDesc() : "");
        }

        //重置超管 手机号 & 密码
        sysUserService.resetUserAndAuthInfo(agentAdminUserId, null, updateInfo.getContactTel(), resetPass, confirmPwd, CS.SYS_ROLE_TYPE.AGENT);

        //更新商户信息
        if (!updateById(updateInfo)) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
        }

        return removeCacheUserIdList;
    }

    /** 代理商审核 **/
    @Transactional
    public void auditInfo(String agentNo, Byte auditState, String auditRemark) {

        AgentInfo agentInfo = getById(agentNo);
        if (agentInfo == null) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }

        AgentInfo updateInfo = new AgentInfo();
        updateInfo.setAgentNo(agentNo);

        // 审核通过
        if (CS.YES == auditState) {
            updateInfo.setState(CS.YES);
            updateInfo.setAuditRemark("");
        }else {
            updateInfo.setAuditRemark(auditRemark);
            updateInfo.setState(AgentInfo.AUDIT_STATE_FALSE);
        }
        boolean update = updateById(updateInfo);

        if (!update) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
        }
    }

    /** 代理商注册 **/
    @Transactional(rollbackFor = Exception.class)
    public void mchRegister(String agentName, String agentShortName, String agentLoginUserName, String contactName, String phone, String loginPassword, String inviteCode) {

        // 判断是否邀请码必填
        SysConfig agentRegisterInviteCodeRequired = sysConfigService.getById("agentRegisterInviteCodeRequired");
        if(agentRegisterInviteCodeRequired != null && "1".equals(agentRegisterInviteCodeRequired.getConfigVal()) && StringUtils.isBlank(inviteCode)){
            throw  new BizException("请填写邀请码");
        }

        String isvNo = null; // 服务商号
        String pid = null; // 注册时邀请码对应的上级代理商号
        String pName = null; // 注册时邀请码对应的上级代理商名称
        Long inviteSysUserId = null; // 商户邀请者ID
        String inviteRealName = null; // 商户邀请者姓名

        // 邀请者信息
        if (StringUtils.isNotBlank(inviteCode)) {
            SysUser sysUser = sysUserService.getById(InviteCodeUtil.codeToId(inviteCode));
            if (sysUser == null) {
                throw new BizException("邀请码错误");
            }
            inviteSysUserId = sysUser.getSysUserId();
            inviteRealName = sysUser.getRealname();

            // 邀请码对应的代理商信息
            if (sysUser.getSysType().equals(CS.SYS_ROLE_TYPE.AGENT)) {
                AgentInfo agentInfo = agentInfoService.getById(sysUser.getBelongInfoId());
                if (agentInfo == null) {
                    throw new BizException("邀请码错误");
                }
                isvNo = agentInfo.getIsvNo();
                pid = agentInfo.getAgentNo();
                // pid对应的代理商是否允许发展下级代理
                if (agentInfo.getAddAgentFlag() != CS.YES) {
                    throw new BizException("无效代理商[所填邀请码不可用]");
                }
                pName = agentInfo.getAgentShortName();
            }
            // 邀请码对应的平台用户
            else if (sysUser.getSysType().equals(CS.SYS_ROLE_TYPE.PLATFORM)) {
                JSONObject defaultIsvJson = sysConfigService.selectByGroupKey("defaultConfig");
                if (defaultIsvJson == null) {
                    throw new BizException("平台未配置服务商");
                }
                isvNo = defaultIsvJson.getString("defaultIsvNo");
                if (StringUtils.isEmpty(isvNo)) {
                    throw new BizException("平台未配置默认服务商");
                }
            }else {
                throw new BizException("邀请码错误");
            }

        }else {
            // 平台默认服务商配置
            JSONObject defaultIsvJson = sysConfigService.selectByGroupKey("defaultConfig");
            if (defaultIsvJson == null) {
                throw new BizException("平台未配置服务商");
            }
            isvNo = defaultIsvJson.getString("defaultIsvNo");
            if (StringUtils.isEmpty(isvNo)) {
                throw new BizException("平台未配置默认服务商");
            }
        }

        /** 参数校验 **/
        if (StringUtils.isEmpty(agentName)) {
            throw new BizException("代理商全称不能为空");
        }
        if (StringUtils.isEmpty(agentShortName)) {
            throw new BizException("代理商简称不能为空");
        }
        if (StringUtils.isEmpty(phone)) {
            throw new BizException("手机号不能为空");
        }
        if (StringUtils.isEmpty(loginPassword)) {
            throw new BizException("密码不能为空");
        }

        AgentInfo agentInfo = new AgentInfo();
        agentInfo.setAgentNo("A" + DateUtil.currentSeconds());
        agentInfo.setAgentName(agentName);
        agentInfo.setAgentShortName(agentShortName);
        agentInfo.setIsvNo(isvNo);  // 服务商号
        agentInfo.setAddAgentFlag(CS.YES);
        agentInfo.setAddMchFlag(CS.YES);
        agentInfo.setContactTel(phone);
        agentInfo.setContactName(contactName);
        // 邀请者对应的代理商信息
        agentInfo.setPid(pid);
        agentInfo.setPname(pName);

        // 代理商等级
        agentInfo.setLevel(1); //一级代理商
        // 包含上级代理商
        if(StringUtils.isNotEmpty(agentInfo.getPid())){
            AgentInfo parentAgent = getById(agentInfo.getPid());
            agentInfo.setLevel(parentAgent.getLevel() + 1);
        }

        // 创建者/邀请者信息
        agentInfo.setCreatedUid(inviteSysUserId);
        agentInfo.setCreatedBy(inviteRealName);
        // 查询配置是否需要审核
        SysConfig sysConfig = sysConfigService.getById("agentRegisterIsAudit");

        if(sysConfig != null && "1".equals(sysConfig.getConfigVal())){
            // 待平台审核
            agentInfo.setState(AgentInfo.AUDIT_STATE_UN_AUTH);
        }

        // 查询登录手机号是否存在用户
        List<SysUser> userList = sysUserService.list(SysUser.gw().eq(SysUser::getTelphone, phone).eq(SysUser::getSysType, CS.SYS_ROLE_TYPE.AGENT));
        // 登录用户名重写
        String loginUserName = "a" + phone;
        if (userList.size() > 0) {
            loginUserName = loginUserName + "U" + (userList.size() + 1);

            // 同手机号多用户名登录校验用户名
            loginUserName = loginUserNameCreate(loginUserName, phone);
        }
        // 登录用户名不为空校验
        if (StringUtils.isNotEmpty(agentLoginUserName)) {
            SysUser dbUser = sysUserService.getOne(SysUser.gw()
                    .eq(com.jeequan.jeepay.core.entity.SysUser::getLoginUsername, agentLoginUserName)
                    .eq(com.jeequan.jeepay.core.entity.SysUser::getSysType, CS.SYS_ROLE_TYPE.AGENT)
            );
            if (dbUser != null) {
                throw new BizException("登录名已存在，请更换后重试。");
            }
            loginUserName = agentLoginUserName;
        }
        // 登录用户名
        agentInfo.setLoginUsername(loginUserName);

        // 插入商户基本信息
        boolean saveResult = save(agentInfo);
        if (!saveResult) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
        }

        // 插入用户信息
        SysUser sysUser = new SysUser();
        sysUser.setLoginUsername(agentInfo.getLoginUsername());
        sysUser.setRealname(agentInfo.getContactName());
        sysUser.setTelphone(agentInfo.getContactTel());
        sysUser.setUserNo(agentInfo.getAgentNo());
        sysUser.setBelongInfoId(agentInfo.getAgentNo());
        sysUser.setSex(CS.SEX_MALE);
        sysUser.setUserType(com.jeequan.jeepay.core.entity.SysUser.UEST_TYPE_ADMIN);
        sysUser.setState(CS.YES);
        sysUserService.addSysUser(sysUser, CS.SYS_ROLE_TYPE.AGENT, loginPassword);

        // 存入代理商的默认用户ID
        AgentInfo updateRecord = new AgentInfo();
        updateRecord.setAgentNo(agentInfo.getAgentNo());
        updateRecord.setInitUserId(sysUser.getSysUserId());
        saveResult = updateById(updateRecord);
        if (!saveResult) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
        }

        // 初始化账户数据
        infoAccountService.initAgentAccount(agentInfo.getAgentNo());

        // 代理商的默认费率
        List<RateConfig> rateConfigList = new ArrayList<>();

        // 包含代理商
        if(StringUtils.isNotEmpty(agentInfo.getPid())){

            // 查询上级代理商的
            rateConfigList = rateConfigMapper.selectList(RateConfig.gw()
                    .eq(RateConfig::getInfoId, RateConfig.appendInfoByAgentDef(agentInfo.getPid()))
                    .eq(RateConfig::getInfoType, CS.SYS_ROLE_TYPE.AGENT)
            );
        }else{
            // 查询服务商的默认费率
            rateConfigList = rateConfigMapper.selectList(RateConfig.gw()
                    .eq(RateConfig::getInfoId, RateConfig.appendInfoByAgentDef(agentInfo.getIsvNo()))
                    .eq(RateConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
            );
        }

        for (RateConfig rateConfig : rateConfigList) {
            rateConfig.setInfoId(RateConfig.appendInfoByAgent(agentInfo.getAgentNo()));
            rateConfig.setInfoType(CS.SYS_ROLE_TYPE.AGENT);
            rateConfig.setUpdatedAt(null);
            rateConfig.setUpdatedAt(null);
            rateConfigMapper.insert(rateConfig);
        }
    }

    /** 代理商列表统计 **/
    public Map<String, Object> countByAccount(LambdaQueryWrapper<AgentInfo> wrapper) {
        return baseMapper.countByAccount(wrapper);
    }

    /** 登录用户名重新生成 **/
    public String loginUserNameCreate(String loginUserName, String phone) {
        // 同手机号多用户名登录校验用户名
        List<SysUser> checkUserList = sysUserService.list(SysUser.gw().eq(SysUser::getLoginUsername, loginUserName).eq(SysUser::getSysType, CS.SYS_ROLE_TYPE.AGENT));
        // 登录用户名已存在，重新生成
        if (checkUserList.size() > 0) {
            loginUserName = "m" + phone + RandomUtil.randomString(4);
            loginUserNameCreate(loginUserName, phone);
        }
        return loginUserName;
    }

    /** 查询邀请者是否允许添加下级*/
    public boolean checkSuperiorUser(SysUser sysUser){
        String belongInfoId = sysUser.getBelongInfoId();
        AgentInfo agentInfo = agentInfoService.getById(belongInfoId);
        if (ObjectUtil.isEmpty(agentInfo)){
            throw new BizException("上级代理商不存在");
        }
        if (agentInfo.getAddAgentFlag()==CS.NO){
            throw new BizException("无效代理商，邀请码所属代理商不支持发展下级代理商");
        }else {
            return true;
        }
    }
}
