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
package com.jeequan.jeepay.pay.ctrl.advert;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.ctrls.AbstractCtrl;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.SysAdvertConfig;
import com.jeequan.jeepay.service.impl.SysAdvertConfigService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 广告
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2023/2/21 16:13
 */
@RestController
@RequestMapping("/api/advert")
public class AdvertController extends AbstractCtrl {

    @Autowired SysAdvertConfigService advertConfigService;

    /** 支付后广告 **/
    @GetMapping("")
    public ApiRes afterDevice() {
        Byte appPlace = getValByteDefault("appPlace", SysAdvertConfig.APP_PLACE_LITE);
        // 查询平台全局广告
        LambdaQueryWrapper<SysAdvertConfig> wrapper = SysAdvertConfig.gw();
        wrapper.eq(SysAdvertConfig::getAdvertType, SysAdvertConfig.ADVERT_TYPE_AFTER);
        wrapper.eq(SysAdvertConfig::getReleaseState, CS.YES);
        wrapper.eq(appPlace != null, SysAdvertConfig::getAppPlace, appPlace);
        wrapper.orderByDesc(SysAdvertConfig::getCreatedAt);
        List<SysAdvertConfig> list = advertConfigService.list(wrapper);
        if (list.size() > 0) {
            return ApiRes.ok(list.get(0));
        }
        return ApiRes.ok();
    }


}
