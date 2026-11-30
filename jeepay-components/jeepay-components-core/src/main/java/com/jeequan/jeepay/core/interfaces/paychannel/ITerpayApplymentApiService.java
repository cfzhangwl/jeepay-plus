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
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;

/**
 * 国通星驿付（terpay） 应用配置相关接口
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2024/3/1 9:06
 */
public interface ITerpayApplymentApiService {

    /** 分账功能开通 (XZY001)，内部对附加材料循环调用 XZY013 上传 **/
    ChannelRetMsg productAddDivision(JSONObject paramJson);

    /** 查询分账功能详情 (XZY005)，按 mainCustId 查最新审核状态 **/
    ChannelRetMsg productDetailQuery(JSONObject paramJson);
}
