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
package com.jeequan.jeepay.core.interfaces.paychannel.alipaybiz;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.model.params.alipay.AlipayIsvParams;

/*
* 蚂蚁店铺接口
*
* @author zx
* @site https://www.jeequan.com
* @date 2023/3/14 15:13
*/
public interface IAlipayIotDeviceBindService {

    /** Iot设备-商户-店铺绑定 **/
    void bind(AlipayIsvParams alipayIsvParams, String mchNo, String alipayMerchantNo, String alipayShopId, String supplierId, JSONObject deviceJSON);

    /** Iot设备-商户-店铺解绑 **/
    void unbind(AlipayIsvParams alipayIsvParams, String mchNo, String alipayMerchantNo, String alipayShopId, String supplierId, String deviceSn);

    /** Iot设备-商户-店铺绑定查询 **/
    JSONObject query(AlipayIsvParams alipayIsvParams, String orderId);

}
