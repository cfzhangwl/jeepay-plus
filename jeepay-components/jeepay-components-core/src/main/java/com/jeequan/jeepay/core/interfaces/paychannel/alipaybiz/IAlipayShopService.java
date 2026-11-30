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

import com.jeequan.jeepay.core.entity.MchStore;
import com.jeequan.jeepay.core.model.params.alipay.AlipayIsvParams;

/*
* 蚂蚁店铺接口
*
* @author zx
* @site https://www.jeequan.com
* @date 2023/3/14 15:13
*/
public interface IAlipayShopService {

    /** 查询店铺详情 **/
    MchStore query(AlipayIsvParams alipayIsvParams, String storeId, String ipRoleId);

    /** 创建店铺 **/
    MchStore create(AlipayIsvParams alipayIsvParams, MchStore mchStore, String ipRoleId);

    /** 修改店铺 **/
    MchStore update(AlipayIsvParams left, MchStore mchStore);

    /** 关闭店铺 **/
    void close(AlipayIsvParams alipayIsvParams, String alipayShopId);

    /** 根据申请单查询店铺创建结果 **/
    MchStore createResultQuery(AlipayIsvParams alipayIsvParams, String orderId);
}
