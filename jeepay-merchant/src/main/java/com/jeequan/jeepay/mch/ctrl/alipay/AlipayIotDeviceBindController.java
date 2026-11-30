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
package com.jeequan.jeepay.mch.ctrl.alipay;

import com.jeequan.jeepay.bizcommons.manage.alipay.AlipayIotDeviceBindManage;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/***
* 支付宝Iot设备-店铺绑定ctrl
*
* @author zx
* @site https://www.jeequan.com
* @date 2023/03/13 15:26
*/
@RestController
@RequestMapping("/api/alipayIot")
public class AlipayIotDeviceBindController extends CommonCtrl {

    @Autowired private AlipayIotDeviceBindManage alipayIotDeviceBindManage;

    /** 绑定、解绑蚂蚁店铺  **/
    @PreAuthorize("hasAuthority('ENT_DEVICE_RUYI_BIND')")
    @PostMapping( "/bind/{deviceId}")
    public ApiRes bind(@PathVariable("deviceId") Long deviceId) {
        return alipayIotDeviceBindManage.bind(getCurrentMchNo(), deviceId, getValByteRequired("alipayBindState"), getValLong("storeId"));
    }

}
