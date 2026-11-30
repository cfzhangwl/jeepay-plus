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
package com.jeequan.jeepay.mch.ctrl.applyment;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.DBDefaultConfig;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 系统默认配置
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2023/4/11 9:38
 */
@RestController
@RequestMapping("/api/defaultConfig")
public class DefaultConfigController extends CommonCtrl {

    /** 平台默认配置查询 **/
    @GetMapping("")
    public ApiRes getDefaultConfig() {
        JSONObject result = new JSONObject();
        // 进件图片大小默认配置
        DBDefaultConfig defaultConfig = sysConfigService.getDBDefaultConfig();
        result.put("applymentImgUploadSize", defaultConfig.getApplymentImgUploadSize());

        return ApiRes.ok(result);
    }


}
