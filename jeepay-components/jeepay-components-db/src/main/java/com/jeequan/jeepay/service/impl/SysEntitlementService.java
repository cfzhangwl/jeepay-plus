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

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.EntMatchRuleModel;
import com.jeequan.jeepay.db.entity.SysEntitlement;
import com.jeequan.jeepay.db.entity.SysRole;
import com.jeequan.jeepay.db.entity.SysUserEntruleRela;
import com.jeequan.jeepay.service.mapper.SysEntitlementMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * <p>
 * 系统权限表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2020-06-13
 */
@Service
public class SysEntitlementService extends ServiceImpl<SysEntitlementMapper, SysEntitlement> {

    /** 过滤系统通用权限
     *
     * filterOnly : 是否过滤出仅这个角色的权限，    false: 一般用作 分配权限时，需要显示所有的菜单。
     * **/
    public List<SysEntitlement> filterRole(List<SysEntitlement> list, String roleId, boolean filterOnly){

        if(StringUtils.isEmpty(roleId)){
            return list;
        }

        // 代理商拓展员 || 运营平台扩展员
        if(SysRole.ROLE_AGENTEP.equals(roleId) || SysRole.ROLE_MGREP.equals(roleId) ){

            List<SysEntitlement> list2 = this.list(SysEntitlement.gw().eq(SysEntitlement::getSysType, this.querySysTypeByRole(roleId)));
            if(!filterOnly){  // 不需要查询出仅包含的， 那么直接返回当前系统的所有权限。
                return list2;
            }

            List<SysEntitlement> result = new ArrayList<>();
            for (SysEntitlement r : list2) {
                // 查询扩展员可见的菜单集合
                if(StringUtils.isNotEmpty(r.getMatchRule())){
                    EntMatchRuleModel entMatchRuleModel = JSONObject.parseObject(r.getMatchRule(), EntMatchRuleModel.class);
                    if(entMatchRuleModel.getEpUserEnt() != null && entMatchRuleModel.getEpUserEnt()){
                        result.add(r);
                    }
                }
            }
            return result;
        }

        // 商户门店店长 || 店员
        if(SysRole.ROLE_MCHSTOREMGR.equals(roleId) || SysRole.ROLE_MCHSTOREUSER.equals(roleId)){

            List<SysEntitlement> list2 = this.list(SysEntitlement.gw().eq(SysEntitlement::getSysType, this.querySysTypeByRole(roleId)));
            if(!filterOnly){  // 不需要查询出仅包含的， 那么直接返回当前系统的所有权限。
                return list2;
            }


            JSONArray rules = new JSONArray();
            if(SysRole.ROLE_MCHSTOREMGR.equals(roleId)){ // 店长
                rules.add(SysUserEntruleRela.USER_TYPE_11_INIT);
            }
            if(SysRole.ROLE_MCHSTOREUSER.equals(roleId)){ // 店员
                rules.add(SysUserEntruleRela.USER_TYPE_12_INIT);
            }

            List<SysEntitlement> result = new ArrayList<>();
            for (SysEntitlement r : list2) {

                // 查询店长店员的可见的菜单集合
                if(StringUtils.isNotEmpty(r.getMatchRule())){
                    EntMatchRuleModel entMatchRuleModel = JSONObject.parseObject(r.getMatchRule(), EntMatchRuleModel.class);
                    if(entMatchRuleModel.matchUserEntRules(rules.toJSONString())){
                        result.add(r);
                    }
                }
            }
            return result;

        }

        return list;

    }



    /** 系统通用权限的修改 **/
    @Transactional
    public void resetRelaBySysDefault(String roleId, List<String> entIdList){

        // 当前的配置信息
        List<SysEntitlement> dbRecord = this.filterRole(null, roleId, true);

        // 第一个循环：：：  删除原配置属性
        for (SysEntitlement r : dbRecord) {

            // 代理商拓展员 || 运营平台拓展员
            if(SysRole.ROLE_AGENTEP.equals(roleId) || SysRole.ROLE_MGREP.equals(roleId) ){
                if(StringUtils.isNotEmpty(r.getMatchRule())){
                    EntMatchRuleModel entMatchRuleModel = JSONObject.parseObject(r.getMatchRule(), EntMatchRuleModel.class);
                    if(entMatchRuleModel.getEpUserEnt() != null && entMatchRuleModel.getEpUserEnt()){ // 匹配成功
                        entMatchRuleModel.setEpUserEnt(false);
                        this.updateRuleModel(entMatchRuleModel, r);
                    }
                }

            }

            // 商户门店店长 || 店员
            if(SysRole.ROLE_MCHSTOREMGR.equals(roleId) || SysRole.ROLE_MCHSTOREUSER.equals(roleId)){

                String sysUserEntruleRela = null;
                JSONArray rules = new JSONArray();
                if(SysRole.ROLE_MCHSTOREMGR.equals(roleId)){ // 店长
                    sysUserEntruleRela = SysUserEntruleRela.USER_TYPE_11_INIT;
                    rules.add(SysUserEntruleRela.USER_TYPE_11_INIT);
                }
                if(SysRole.ROLE_MCHSTOREUSER.equals(roleId)){ // 店员
                    sysUserEntruleRela = SysUserEntruleRela.USER_TYPE_12_INIT;
                    rules.add(SysUserEntruleRela.USER_TYPE_12_INIT);
                }

                if(StringUtils.isNotEmpty(r.getMatchRule())){
                    EntMatchRuleModel entMatchRuleModel = JSONObject.parseObject(r.getMatchRule(), EntMatchRuleModel.class);
                    if(entMatchRuleModel.matchUserEntRules(rules.toJSONString())){ // 匹配成功

                        List<String> userEntRules = entMatchRuleModel.getUserEntRules();
                        userEntRules.remove(sysUserEntruleRela);
                        entMatchRuleModel.setUserEntRules(userEntRules);
                        this.updateRuleModel(entMatchRuleModel, r);
                    }
                }

            }


        }


        // 不包含任何权限
        if(entIdList == null || entIdList.isEmpty()){
            return ;
        }

        // 第二个循环：：：  将选择的记录进行赋值
        List<SysEntitlement> addRecord = this.list(SysEntitlement.gw().in(SysEntitlement::getEntId, entIdList).eq(SysEntitlement::getSysType, this.querySysTypeByRole(roleId)));
        for (SysEntitlement r : addRecord) {

            // 代理商拓展员
            if(SysRole.ROLE_AGENTEP.equals(roleId) || SysRole.ROLE_MGREP.equals(roleId)){

                if(StringUtils.isEmpty(r.getMatchRule())){
                    r.setMatchRule(new JSONObject().toJSONString());
                }

                EntMatchRuleModel entMatchRuleModel = JSONObject.parseObject(r.getMatchRule(), EntMatchRuleModel.class);
                if(entMatchRuleModel.getEpUserEnt() == null || !entMatchRuleModel.getEpUserEnt()){ // 未匹配成功需要更新
                    entMatchRuleModel.setEpUserEnt(true);
                    this.updateRuleModel(entMatchRuleModel, r);
                }

            }

            // 商户门店店长 || 店员
            if(SysRole.ROLE_MCHSTOREMGR.equals(roleId) || SysRole.ROLE_MCHSTOREUSER.equals(roleId)){

                if(StringUtils.isEmpty(r.getMatchRule())){
                    r.setMatchRule(new JSONObject().toJSONString());
                }

                String sysUserEntruleRela = null;
                JSONArray rules = new JSONArray();
                if(SysRole.ROLE_MCHSTOREMGR.equals(roleId)){ // 店长
                    sysUserEntruleRela = SysUserEntruleRela.USER_TYPE_11_INIT;
                    rules.add(SysUserEntruleRela.USER_TYPE_11_INIT);
                }
                if(SysRole.ROLE_MCHSTOREUSER.equals(roleId)){ // 店员
                    sysUserEntruleRela = SysUserEntruleRela.USER_TYPE_12_INIT;
                    rules.add(SysUserEntruleRela.USER_TYPE_12_INIT);
                }

                EntMatchRuleModel entMatchRuleModel = JSONObject.parseObject(r.getMatchRule(), EntMatchRuleModel.class);
                if(!entMatchRuleModel.matchUserEntRules(rules.toJSONString())){ // 未匹配成功需要更新

                    List<String> userEntRules = entMatchRuleModel.getUserEntRules();
                    if(userEntRules == null){
                        userEntRules = new ArrayList<>();
                    }
                    userEntRules.add(sysUserEntruleRela);
                    entMatchRuleModel.setUserEntRules(userEntRules);
                    this.updateRuleModel(entMatchRuleModel, r);
                }

            }

        }

    }

    private void updateRuleModel(EntMatchRuleModel entMatchRuleModel, SysEntitlement sysEntitlement){
        SysEntitlement updateRecord = new SysEntitlement();
        updateRecord.setMatchRule(JSON.toJSONString(entMatchRuleModel));
        this.update(updateRecord, SysEntitlement.gw().eq(SysEntitlement::getEntId, sysEntitlement.getEntId()).eq(SysEntitlement::getSysType, sysEntitlement.getSysType()));
    }


    // 根据固定权限ID判断需要查询的系统
    public String querySysTypeByRole(String roleId){

        if(SysRole.ROLE_AGENTEP.equals(roleId)){
            return CS.SYS_ROLE_TYPE.AGENT;
        }

        if(SysRole.ROLE_MGREP.equals(roleId)){
            return CS.SYS_ROLE_TYPE.PLATFORM;
        }

        if(SysRole.ROLE_MCHSTOREMGR.equals(roleId) || SysRole.ROLE_MCHSTOREUSER.equals(roleId)){
            return CS.SYS_ROLE_TYPE.MCH;
        }

        return null;
    }








}
