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
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.core.model.params.IsvParams;

import java.util.List;

/*
* @Description: 获取mcc、银行编码、省市编码等
* @author zx
* @date 2021/5/2 15:10
*/
public interface IApplymentResourceService {

    /** 获取mcc **/
    String getMcc();

    /** 获取银行编码 **/
    IPage<JSONObject> getBankCode(String ifCode, IPage<JSONObject> iPage, JSONObject queryParams);

    /** 获取省市编码  **/
    List<JSONObject> getAreaCode(IsvParams isvParams, JSONObject reqParams);

    /** type 自定义业务种类 获取商户号和json数据对象进行特定操作  **/
    String sendPubRequst(String ifCode, String type, String mchNo, String applyId, String jsonStr);

}
