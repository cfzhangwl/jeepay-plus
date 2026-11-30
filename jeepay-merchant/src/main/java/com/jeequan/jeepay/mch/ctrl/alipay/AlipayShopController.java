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

import com.jeequan.jeepay.bizcommons.manage.alipay.AlipayShopManage;
import com.jeequan.jeepay.core.entity.MchStore;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/***
* 蚂蚁门店ctrl
*
* @author zx
* @site https://www.jeequan.com
* @date 2023/03/13 15:26
*/
@RestController
@RequestMapping("/api/alipayShop")
public class AlipayShopController extends CommonCtrl {

    @Autowired private AlipayShopManage alipayShopManage;

    /** 查询店铺详情  **/
    @PreAuthorize("hasAnyAuthority('ENT_MCH_ALIPAY_SHOP_VIEW', 'ENT_MCH_ALIPAY_SHOP_EDIT')")
    @GetMapping( "/{storeId}")
    public ApiRes query(@PathVariable("storeId") Long storeId) {
        return alipayShopManage.query(getCurrentMchNo(), storeId);
    }

    /** 创建店铺  **/
    @PreAuthorize("hasAuthority('ENT_MCH_ALIPAY_SHOP_ADD')")
    @PostMapping("/{storeId}")
    public ApiRes create(@PathVariable("storeId") Long storeId) {
        MchStore mchStore = getObject(MchStore.class);
        return alipayShopManage.create(getCurrentMchNo(), storeId, mchStore);
    }

    /** 修改店铺  **/
    @PreAuthorize("hasAuthority('ENT_MCH_ALIPAY_SHOP_EDIT')")
    @PutMapping("/{storeId}")
    public ApiRes update(@PathVariable("storeId") Long storeId) {
        MchStore mchStore = getObject(MchStore.class);
        return alipayShopManage.update(getCurrentMchNo(), storeId, mchStore);
    }

    /** 关闭店铺  **/
    @PreAuthorize("hasAuthority('ENT_MCH_ALIPAY_SHOP_DELETE')")
    @DeleteMapping( "/{storeId}")
    public ApiRes close(@PathVariable("storeId") Long storeId) {
        return alipayShopManage.close(getCurrentMchNo(), storeId);
    }

    /** 根据申请单查询店铺创建结果  **/
    @PreAuthorize("hasAuthority('ENT_MCH_ALIPAY_SHOP_STATUS')")
    @GetMapping("/createResult/{storeId}")
    public ApiRes createResultQuery(@PathVariable("storeId") Long storeId) {
        return alipayShopManage.createResultQuery(getCurrentMchNo(), storeId);
    }

}
