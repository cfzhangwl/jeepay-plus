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
package com.jeequan.jeepay.mch.ctrl.merchant;

import com.jeequan.jeepay.core.interfaces.push.IBaiduBceService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.DBBaiduBceConfig;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.MchAppPushInfoService;
import com.jeequan.jeepay.service.impl.SysConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/**
 * 商户App推送 + 语音播报
 *
 * @author zhuxiao
 * @site https://www.jeequan.com
 * @date 2021-06-16 09:15
 */
@RestController
@RequestMapping("/api/pushinfo")
public class MchAppPushInfoController extends CommonCtrl {

    @Autowired private MchAppPushInfoService mchAppPushInfoService;
    @Autowired private SysConfigService sysConfigService;

    /** 商户app推送设备注册 **/
    @RequestMapping(value = "/register", method = RequestMethod.POST)
    public ApiRes register() {

        // 查询用户app推送设备是否注册
        mchAppPushInfoService.saveMchCid(getReqParamJSON(), getCurrentMchNo(), getCurrentUser().getSysUserId());

        return ApiRes.ok();
    }

    /** 获取百度语音播报token **/
    @RequestMapping(value = "/getBaiduToken", method = RequestMethod.GET)
    public ApiRes getBaiduToken() {

        DBBaiduBceConfig baiduBceConfig = sysConfigService.getDBBaiduBceConfig();
        IBaiduBceService baiduBceService = SpringBeansUtil.getBean("baiduBceService", IBaiduBceService.class);
        return ApiRes.ok(baiduBceService.getBaiduBceToken(baiduBceConfig));
    }

}
