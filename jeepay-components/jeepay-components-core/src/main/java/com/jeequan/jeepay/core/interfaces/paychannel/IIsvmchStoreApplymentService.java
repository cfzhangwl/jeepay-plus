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
package com.jeequan.jeepay.core.interfaces.paychannel;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.entity.MchApplyment;
import com.jeequan.jeepay.core.entity.MchStore;

/**
 * 特约商户 门店入驻
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/3/25 16:35
 */
public interface IIsvmchStoreApplymentService {

    /** 门店发起入驻 **/
    MchApplyment firstStoreApplyment(MchApplyment mchApplyment, MchStore mchStore);

    /** 门店修改入驻信息 **/
    MchApplyment storeApplymentModify(MchApplyment mchApplyment, MchStore mchStore, JSONObject reqJson);

    /** 门店信息查询 **/
    MchApplyment storeApplymentQuery(MchApplyment mchApplyment);
}
