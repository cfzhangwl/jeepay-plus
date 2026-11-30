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
package com.jeequan.jeepay.mgr.ctrl.activity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.paychannel.IActivityService;
import com.jeequan.jeepay.core.interfaces.paychannel.ISxyltpayApiService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.IsvInfo;
import com.jeequan.jeepay.db.entity.MchApp;
import com.jeequan.jeepay.db.entity.MchInfo;
import com.jeequan.jeepay.db.entity.RateConfig;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.IsvInfoService;
import com.jeequan.jeepay.service.impl.MchAppService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/***
* 活动管理 （渠道侧活动报名）
*
* @author yr
* @site https://www.jeequan.com
* @date 2023/11/27 15:26
*/
@RestController
@RequestMapping("/api/channel/activities")
public class MchPayActivityController extends CommonCtrl {

    @Autowired private MchAppService mchAppService;
    @Autowired private IsvInfoService isvInfoService;


    /** 活动配置相关信息
     * configType:
     * QUERY_MCH_REFERRER -查询商户推荐人信息
     * QUERY_ISV_ACTIVITY -服务商活动查询接口
     * ISV_JOIN_ACTIVITY -服务商活动报名
     * MCH_JOIN_ACTIVITY -商户活动报名
     * QUERY_ISV_JOIN_RECORD -查询服务商活动报名记录
     * QUERY_MCH_JOIN_RECORD -查询商户活动报名记录
     * DEL_ISV_JOIN_RECORD -删除服务商活动报名记录
     * DEL_MCH_JOIN_RECORD -删除商户活动报名记录
     * QUERY_ISV_JOIN_STATE -活动代理商参与状态查询接口
     * QUERY_MCH_JOIN_STATE -活动商户参与状态查询接口
     * **/
    @PostMapping("/{ifCode}")
    public ApiRes activityConfig(@PathVariable("ifCode") String ifCode) {
        String infoId = getValStringRequired("infoId"); // mchAppId 或 isvNo (渠道配置的商户应用ID 或商户编号 )
        String configMode = getValStringRequired("configMode"); // 设置类型（平台服务商or平台商户）
        String configType = getValStringRequired("configType"); // 配置类型
        String isvNo = "", mchAppId = "", mchNo = "";
        if (configMode.equals(RateConfig.CONFIG_MODE_MGRMCH)) {
            MchApp mchApp = mchAppService.getById(infoId);
            if (mchApp == null) {
                throw new BizException("商户应用信息有误");
            }

            mchNo = mchApp.getMchNo();
            mchAppId = mchApp.getAppId();

            MchInfo mchInfo = mchInfoService.getById(mchNo);
            if (mchInfo == null || !mchInfo.getMchNo().equals(mchNo)) {
                throw new BizException("商户信息有误");
            }

            isvNo = mchInfo.getIsvNo();
        } else if (configMode.equals(RateConfig.CONFIG_MODE_MGRISV)) {
            IsvInfo isvInfo = isvInfoService.getById(infoId);
            if (isvInfo == null) {
                throw new BizException("服务商信息不存在");
            }
            isvNo = isvInfo.getIsvNo();
        } else {
            throw new BizException("不支持的类型[configMode]" + configMode);
        }

        IActivityService activityService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "ActivityService", IActivityService.class);

        if (activityService != null && "QUERY_MCH_REFERRER".equals(configType)) { // 查询商户推荐人信息
            return ApiRes.page(activityService.queryMchReferrer(getIPage(), getReqParamJSON(), isvNo, mchNo, mchAppId, ifCode));
        } else if (activityService != null && "QUERY_ISV_ACTIVITY".equals(configType)) { // 服务商活动查询接口
            return ApiRes.ok(activityService.queryActivity(getIPage(), getReqParamJSON(), isvNo, ifCode));
        } else if (activityService != null && "ISV_JOIN_ACTIVITY".equals(configType)) {  // 服务商活动报名
            return ApiRes.ok(activityService.isvJoinActivity(getReqParamJSON(), isvNo, ifCode));
        } else if (activityService != null && "MCH_JOIN_ACTIVITY".equals(configType)) { // 商户活动报名
            return ApiRes.ok(activityService.mchJoinActivity(getReqParamJSON(), isvNo, mchNo, mchAppId, ifCode));
        } else if (activityService != null && "QUERY_ISV_JOIN_RECORD".equals(configType)) { // 查询服务商活动报名记录（非第三方接口，查询本地存储）
            return ApiRes.ok(activityService.queryJoinRecord(CS.SYS_ROLE_TYPE.ISV, isvNo, ifCode));
        } else if (activityService != null && "QUERY_MCH_JOIN_RECORD".equals(configType)) { // 查询商户活动报名记录（非第三方接口，查询本地存储）
            return ApiRes.ok(activityService.queryJoinRecord(CS.SYS_ROLE_TYPE.MCH_APP, mchAppId, ifCode));
        } else if (activityService != null && "DEL_ISV_JOIN_RECORD".equals(configType)) { // 删除 活动报名记录（非第三方接口，查询本地存储）
            activityService.deleteJoinRecord(getReqParamJSON(), CS.SYS_ROLE_TYPE.ISV, isvNo, ifCode);
            return ApiRes.ok();

        } else if (activityService != null && "DEL_MCH_JOIN_RECORD".equals(configType)) { // 删除 活动报名记录（非第三方接口，查询本地存储）
            activityService.deleteJoinRecord(getReqParamJSON(), CS.SYS_ROLE_TYPE.MCH_APP, mchAppId, ifCode);
            return ApiRes.ok();

        } else if (activityService != null && "QUERY_ISV_JOIN_STATE".equals(configType)) {   // 活动代理商参与状态查询接口
            return ApiRes.ok(activityService.queryIsvJoinState(getReqParamJSON(), isvNo, ifCode));
        } else if (activityService != null && "QUERY_MCH_JOIN_STATE".equals(configType)) { // 活动商户参与状态查询接口
            return ApiRes.ok(activityService.queryMchJoinState(getReqParamJSON(), isvNo, mchNo, mchAppId, ifCode));
        }

        return ApiRes.customFail("没有[" + configType + "]配置");
    }

    /** 服务商渠道配置：获取设备信息 **/
    @GetMapping("/deviceInfo/{ifCode}")
    public ApiRes deviceInfo(@PathVariable("ifCode") String ifCode) {
        String infoId = getValStringRequired("infoId"); // mchAppId 或 isvNo (渠道配置的商户应用ID 或商户编号 )
        String configMode = getValStringRequired("configMode"); // 设置类型（平台服务商or平台商户）
        String isvNo = "";
        if (configMode.equals(RateConfig.CONFIG_MODE_MGRISV)) {
            IsvInfo isvInfo = isvInfoService.getById(infoId);
            if (isvInfo == null) {
                throw new BizException("服务商信息不存在");
            }
            isvNo = isvInfo.getIsvNo();
        } else {
            throw new BizException("不支持的类型[configMode]" + configMode);
        }


        ISxyltpayApiService sxyltpayApiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "ApiService", ISxyltpayApiService.class);
        Page page = sxyltpayApiService.queryDevicePage(getReqParamJSON(), isvNo, ifCode);
        JSONObject extJson = new JSONObject();
        extJson.put("pageSize", page.getSize());
        extJson.put("pages", page.getPages());
        return ApiRes.page(page, extJson);
    }
}
