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
package com.jeequan.jeepay.mgr.ctrl.alipay;

import com.jeequan.jeepay.bizcommons.manage.alipay.AlipayOpenSpOperationManage;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/***
* 支付宝设备绑定
*
* @author zx
* @site https://www.jeequan.com
* @date 2023/03/13 15:26
*/
@RestController
@RequestMapping("/api/alipaySpOperation")
public class AlipayOpenSpOperationController extends CommonCtrl {

    @Autowired private AlipayOpenSpOperationManage alipayOpenSpOperationManage;

    /** 获取授权码  **/
    @PreAuthorize("hasAnyAuthority('ENT_MCH_ALIPAY_SP_OPERATION')")
    @GetMapping( "/queryQrcode")
    public ApiRes queryQrcode() {
        return alipayOpenSpOperationManage.queryQrcode(getValStringRequired("mchNo"), getValStringRequired("alipayAccount"));
    }

    /** 发起授权  **/
    @PreAuthorize("hasAnyAuthority('ENT_MCH_ALIPAY_SP_OPERATION')")
    @PostMapping("/apply")
    public ApiRes apply() {
        return alipayOpenSpOperationManage.apply(getValStringRequired("mchNo"), getValStringRequired("alipayAccount"));
    }

    /** 查询支付宝授权结果  **/
    @PreAuthorize("hasAnyAuthority('ENT_MCH_ALIPAY_SP_OPERATION')")
    @GetMapping("/queryResult")
    public ApiRes queryResult() {
        return alipayOpenSpOperationManage.queryResult(getValStringRequired("mchNo"));
    }

    /** 查询当前商户支付宝授权信息  **/
    @PreAuthorize("hasAnyAuthority('ENT_MCH_ALIPAY_SP_OPERATION')")
    @GetMapping("/authInfo")
    public ApiRes authInfo() {
        return alipayOpenSpOperationManage.authInfo(getValStringRequired("mchNo"));
    }

}
