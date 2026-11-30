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
package com.jeequan.jeepay.mgr.ctrl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.ctrls.AbstractCtrl;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.BaseModel;
import com.jeequan.jeepay.core.model.security.JeeUserDetails;
import com.jeequan.jeepay.db.entity.AgentInfo;
import com.jeequan.jeepay.db.entity.MchInfo;
import com.jeequan.jeepay.db.entity.MchStore;
import com.jeequan.jeepay.db.entity.PayInterfaceDefine;
import com.jeequan.jeepay.mgr.config.SystemYmlConfig;
import com.jeequan.jeepay.service.impl.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

/*
* 定义通用CommonCtrl
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/6/8 17:09
*/
public abstract class CommonCtrl extends AbstractCtrl {

    @Autowired protected SystemYmlConfig mainConfig;

    @Autowired protected PayInterfaceDefineService payInterfaceDefineService;

    @Autowired protected MchInfoService mchInfoService;

    @Autowired protected MchStoreService mchStoreService;

    @Autowired protected AgentInfoService agentInfoService;

    @Autowired protected SysConfigService sysConfigService;

    /** 获取当前用户ID */
    protected JeeUserDetails getCurrentUser(){

        return (JeeUserDetails)SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    /**
     * 获取当前用户登录IP
     * @return
     */
    protected String getIp() {
        return getClientIp();
    }

    /** model 存入商户名称 **/
    public void setMchName(List<? extends BaseModel> modeList) {

        if(modeList == null || modeList.isEmpty()){
            return ;
        }
        ArrayList<String> mchNoList = new ArrayList<>();
        for (BaseModel model:modeList) {
            JSONObject json = (JSONObject) JSONObject.toJSON(model);
            String mchNo = json.getString("mchNo");
            mchNoList.add(mchNo);
        }
        List<MchInfo> mchInfoList = mchInfoService.list(MchInfo.gw().select(MchInfo::getMchNo, MchInfo::getMchName).in(MchInfo::getMchNo, mchNoList));
        for (BaseModel model:modeList) {
            JSONObject json = (JSONObject) JSONObject.toJSON(model);
            String mchNo = json.getString("mchNo");

            if(StringUtils.isBlank(mchNo)) {
                continue;
            }

            for (MchInfo info:mchInfoList) {
                if (mchNo.equals(info.getMchNo())) {
                    model.addExt("mchName", info.getMchName());
                }
            }
        }
    }

    /** model 存入门店名称 **/
    public void setStoreName(List<? extends BaseModel> modeList) {

        if(modeList == null || modeList.isEmpty()){
            return ;
        }
        ArrayList<Long> storeIdList = new ArrayList<>();
        for (BaseModel model:modeList) {
            JSONObject json = (JSONObject) JSONObject.toJSON(model);
            Long storeId = json.getLong("storeId");
            storeIdList.add(storeId);
        }
        List<MchStore> mchInfoList = mchStoreService.list(MchStore.gw().select(MchStore::getStoreId, MchStore::getStoreName).in(MchStore::getStoreId, storeIdList));
        for (BaseModel model:modeList) {
            JSONObject json = (JSONObject) JSONObject.toJSON(model);
            Long storeId = json.getLong("storeId");

            if(storeId == null) {
                continue;
            }

            for (MchStore store : mchInfoList) {
                if (storeId.equals(store.getStoreId())) {
                    model.addExt("storeName", store.getStoreName());
                }
            }
        }
    }

    /** model 存入代理商名称 **/
    public void setAgentName(List<? extends BaseModel> modeList) {
        // 判断是否支持代理商
        if(!SysConfigService.IS_HAS_AGENT_ENT){
            return;
        }

        if(modeList == null || modeList.isEmpty()){
            return ;
        }
        ArrayList<String> agentNoList = new ArrayList<>();
        for (BaseModel model:modeList) {
            JSONObject json = (JSONObject) JSONObject.toJSON(model);
            String agentNo = json.getString("agentNo");
            agentNoList.add(agentNo);
        }
        List<AgentInfo> agentInfoList = agentInfoService.list(AgentInfo.gw().select(AgentInfo::getAgentNo, AgentInfo::getAgentName).in(AgentInfo::getAgentNo, agentNoList));
        for (BaseModel model:modeList) {
            JSONObject json = (JSONObject) JSONObject.toJSON(model);
            String agentNo = json.getString("agentNo");

            if(StringUtils.isBlank(agentNo)) {
                continue;
            }

            for (AgentInfo info:agentInfoList) {
                if (agentNo.equals(info.getAgentNo())) {
                    model.addExt("agentName", info.getAgentName());
                }
            }
        }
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
        List<PayInterfaceDefine> defineList = payInterfaceDefineService.list(PayInterfaceDefine.gw().select(PayInterfaceDefine::getIfCode, PayInterfaceDefine::getIfName).in(PayInterfaceDefine::getIfCode, ifCodeList));
        for (BaseModel model : modeList) {
            JSONObject json = (JSONObject) JSONObject.toJSON(model);
            String ifCode = json.getString("ifCode");

            if(StringUtils.isBlank(ifCode)) {
                continue;
            }

            for (PayInterfaceDefine define : defineList) {
                if (ifCode.equals(define.getIfCode())) {
                    model.addExt("ifName", define.getIfName());
                }
            }
        }
    }

    /** 根据代理商号，查询代理商下的商户号List **/
    public List<String> getMchNoListByAgentNo(String agentNo) {

        if (StringUtils.isBlank(agentNo)) {
            return null;
        }

        AgentInfo agentInfo = agentInfoService.getById(agentNo);
        if (agentInfo == null || agentInfo.getState() != CS.YES) {
            throw new BizException("代理商不存在或状态不正确");
        }

        List<MchInfo> list = mchInfoService.list(MchInfo.gw().eq(com.jeequan.jeepay.core.entity.MchInfo::getAgentNo, agentNo));
        if (CollUtil.isEmpty(list)) {
            return null;
        }

        List<String> mchNoList = new LinkedList<>();
        list.forEach(mchInfo -> mchNoList.add(mchInfo.getMchNo()));
        return mchNoList;
    }

    /** 会员头像地址默认值获取 **/
    public String getMemberAvatarDefault() {
        Collections.shuffle(CS.MEMBER_AVATAR_ICON);
        return CS.MEMBER_AVATAR_ICON.get(0);
    }
}
