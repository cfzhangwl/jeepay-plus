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
package com.jeequan.jeepay.mgr.ctrl.merchant;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.paychannel.ISqbApiService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.DBApplicationConfig;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.MchApp;
import com.jeequan.jeepay.db.entity.MchConfig;
import com.jeequan.jeepay.db.entity.MchInfo;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.MchAppService;
import com.jeequan.jeepay.service.impl.MchConfigService;
import com.jeequan.jeepay.service.impl.MchInfoService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商户配置管理类
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2021-06-16 09:15
 */
@RestController
@RequestMapping("/api/mchConfig")
public class MchConfigController extends CommonCtrl {

    @Autowired private MchConfigService mchConfigService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private MchAppService mchAppService;

    /**
     * @Author: zx
     * @Description: 查询商户配置
     * @Date: 9:59 2021/6/16
    */
    @PreAuthorize("hasAuthority('ENT_MCH_CONFIG_PAGE')")
    @GetMapping
    public ApiRes list() {

        String groupKey = getValString("groupKey");

        LambdaQueryWrapper<MchConfig> queryWrapper = MchConfig.gw().eq(MchConfig::getMchNo, getValStringRequired("mchNo"));
        if (StringUtils.isNotBlank(groupKey)) {
            queryWrapper.eq(MchConfig::getGroupKey, groupKey);
        }

        List<MchConfig> list = mchConfigService.list(queryWrapper);
        return ApiRes.ok(list);
    }

    /**
     * @Author: zx
     * @Description: 根据configKey查询商户配置
     * @Date: 9:59 2021/6/16
     */
    @PreAuthorize("hasAuthority('ENT_MCH_CONFIG_PAGE')")
    @GetMapping("/{configKey}")
    public ApiRes get(@PathVariable("configKey") String configKey) {

        MchConfig mchConfig = mchConfigService.getOne(MchConfig.gw().eq(MchConfig::getMchNo, getValStringRequired("mchNo")).eq(MchConfig::getConfigKey, configKey));
        return ApiRes.ok(mchConfig);
    }

    /**
     * @author: zx
     * @Description: 批量更新商户配置信息
     * @Date: 10:11 2021/6/16
     */
    @PreAuthorize("hasAuthority('ENT_MCH_CONFIG_PAGE')")
    @MethodLog(remark = "批量更新商户配置信息")
    @PutMapping("/{groupKey}")
    public ApiRes updateBatch(@PathVariable("groupKey") String groupKey) {

        String params = getValStringRequired("configData");

        List<MchConfig> mchConfigList = JSONArray.parseArray(params, MchConfig.class);

        int update = mchConfigService.updateBatch(mchConfigList, getValStringRequired("mchNo"), groupKey);
        if(update <= 0) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
        }

        return ApiRes.ok();
    }


    /**
     * 收钱吧 商户激活配置参数
     * @return
     */
    @PreAuthorize("hasAuthority('ENT_MCH_CONFIG_PAGE')")
    @PostMapping("/activation")
    public ApiRes activation() {
        JSONObject paramJSON = getReqParamJSON();
        String mchAppId = paramJSON.getString("mchAppId");
        // 应用信息
        MchApp mchApp = mchAppService.getById(mchAppId);
        if (mchApp == null) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }
        // 商户信息 [商户类型必须为特约商户]
        MchInfo mchInfo = mchInfoService.getById(mchApp.getMchNo());
        if (mchInfo == null || mchInfo.getType() == CS.MCH_TYPE_NORMAL) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }
        paramJSON.put("isvNo", mchInfo.getIsvNo());
        paramJSON.put("mchNo", mchInfo.getMchNo());
        ISqbApiService sqbpayApiService = SpringBeansUtil.getBean(CS.IF_CODE.SQBPAY + "ApiService", ISqbApiService.class);

        JSONObject activationRes = sqbpayApiService.activation(paramJSON);
        return ApiRes.ok(activationRes);
    }

    /** 收银台地址 **/
    @PreAuthorize("hasAnyAuthority('ENT_MCH_CASHIER_URL')")
    @PostMapping("/createCashier")
    public ApiRes createCashier() {

        //获取请求参数
        String appId = getValString("appId");
        String mchNo = getValString("mchNo");
        Long storeId = getValLongRequired("storeId");

        // 当前没有传入应用，那么使用默认应用
        if(StringUtils.isBlank(appId)){
            appId = mchAppService.getDefaultApp(mchNo).getAppId();
        }

        MchApp mchApp = mchAppService.getById(appId);
        if(mchApp == null || mchApp.getState() != CS.PUB_USABLE || !mchApp.getAppId().equals(appId)){
            throw new BizException("商户应用不存在或不可用");
        }

        DBApplicationConfig dbApplicationConfig = sysConfigService.getDBApplicationConfig();
        try {
            String payUrl = dbApplicationConfig.genCashierPayUrl(appId, storeId+"");
            return ApiRes.ok(payUrl);
        } catch (Exception e) {
            throw new BizException(e.getMessage());
        }
    }
}
