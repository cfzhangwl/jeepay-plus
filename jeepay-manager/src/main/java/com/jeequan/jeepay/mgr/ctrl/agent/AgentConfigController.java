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
package com.jeequan.jeepay.mgr.ctrl.agent;

import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.AgentConfig;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.AgentConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 代理商代理商配置管理类
 *
 * @author yr
 * @site https://www.jeequan.com
 * @date 2023-03-30 14:15
 */
@RestController
@RequestMapping("/api/agentConfig")
public class AgentConfigController extends CommonCtrl {

    @Autowired private AgentConfigService agentConfigService;

    /**
     * 查询代理商配置
    */
    @PreAuthorize("hasAuthority('ENT_AGENT_CONFIG_PAGE')")
    @GetMapping
    public ApiRes list() {

        String groupKey = getValString("groupKey");

        LambdaQueryWrapper<AgentConfig> queryWrapper = AgentConfig.gw().eq(AgentConfig::getAgentNo, getValStringRequired("agentNo"));
        if (StringUtils.isNotBlank(groupKey)) {
            queryWrapper.eq(AgentConfig::getGroupKey, groupKey);
        }
        List<AgentConfig> list = agentConfigService.list(queryWrapper);
        return ApiRes.ok(list);
    }

    /**
     * 根据configKey查询代理商配置
     */
    @PreAuthorize("hasAuthority('ENT_AGENT_CONFIG_PAGE')")
    @GetMapping("/{configKey}")
    public ApiRes get(@PathVariable("configKey") String configKey) {

        AgentConfig agentConfig = agentConfigService.getOne(AgentConfig.gw().eq(AgentConfig::getAgentNo, getValStringRequired("agentNo")).eq(AgentConfig::getConfigKey, configKey));
        return ApiRes.ok(agentConfig);
    }

    /**
     * 批量更新代理商配置信息
     */
    @PreAuthorize("hasAuthority('ENT_AGENT_CONFIG_PAGE')")
    @MethodLog(remark = "批量更新代理商配置信息")
    @PutMapping("/{groupKey}")
    public ApiRes updateBatch(@PathVariable("groupKey") String groupKey) {

        String params = getValStringRequired("configData");

        List<AgentConfig> agentConfigList = JSONArray.parseArray(params, AgentConfig.class);
        // 判断是否需要同步当前及下级所有代理商
        String ifUpdateAllSubAgent = getValString("updateType");
        int update;
        if (StringUtils.isNotEmpty(ifUpdateAllSubAgent) && ifUpdateAllSubAgent.equals(AgentConfig.IF_ALL_CURRENT_AND_SUB_AGENT)) {
            update = agentConfigService.updateBatchAll(agentConfigList, getValStringRequired("agentNo"), groupKey);
        } else {
            update = agentConfigService.updateBatch(agentConfigList, getValStringRequired("agentNo"), groupKey);
        }
        if(update <= 0) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
        }

        return ApiRes.ok();
    }

}
