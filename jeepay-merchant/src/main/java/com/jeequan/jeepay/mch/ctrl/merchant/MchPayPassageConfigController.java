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

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeequan.jeepay.bizcommons.manage.MchPayPassageConfigManage;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.PayInterfaceDefine;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.MchPayPassageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/****
* 新版商户支付通道配置ctrl
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/3/30 16:37
*/
@RestController
@RequestMapping("/api/mch/payPassages")
public class MchPayPassageConfigController extends CommonCtrl {

    @Autowired private MchPayPassageService mchPayPassageService;
    @Autowired private MchPayPassageConfigManage mchPayPassageConfigManage;

    /**
     * 支付方式 <--> 通道配置
     * 左侧列表（支付方式）
     *
     * **/
    @GetMapping
    public ApiRes list() {

        String appId = getValStringRequired("appId");
        String wayCode = getValString("wayCode");
        String wayName = getValString("wayName");
        String wayType = getValString("wayType");

        return mchPayPassageConfigManage.queryPaywayList(appId, wayCode, wayName, wayType,null, getIPage());
    }


    /**
     * 支付方式 <--> 通道配置
     * 右侧列表（可用的支付接口）
     *
     * **/
    @GetMapping("/availablePayInterface/{appId}/{wayCode}")
    public ApiRes availablePayInterface(@PathVariable("appId") String appId, @PathVariable("wayCode") String wayCode) {

        List<PayInterfaceDefine> defineList = mchPayPassageService.availablePayInterface(appId, wayCode);

        return ApiRes.page(new Page().setRecords(defineList).setTotal(defineList.size()));
    }


    /**
     * 更新商户使用的通道信息
     */
    @PostMapping("/mchPassage")
    @MethodLog(remark = "更新商户支付通道")
    public ApiRes updatePassage() {

        String appId = getValStringRequired("appId");
        String ifCode = getValStringRequired("ifCode");
        String wayCode = getValStringRequired("wayCode");
        Byte state = getValByteRequired("state");

        mchPayPassageService.updateMchPassageState(appId, wayCode, ifCode, state);
        return ApiRes.ok();

    }

}
