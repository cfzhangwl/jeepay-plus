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
package com.jeequan.jeepay.core.model.params.hkpay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvsubMchParams;
import lombok.Data;

/**
 * 海科融通 特约商户参数定义
 *
 * @author yr
 * @site https://www.jeequan.com
 * @date 2022/11/30
 */
@Data
public class HkpayIsvsubMchParams extends IsvsubMchParams {

    /** 商户编号 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String merchNo;

    /** 子商户公众号AppId(置空表示使用服务商) **/
    private String subMchAppId;
    /** 子商户小程序AppId(置空表示使用服务商) **/
    private String subMchLiteAppId;

    public String deSenData() {
        HkpayIsvsubMchParams hkpayIsvsubMchParams = this;
        return ((JSONObject) JSON.toJSON(hkpayIsvsubMchParams)).toJSONString();
    }
}
