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
package com.jeequan.jeepay.core.model.params.demomockpay;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.NormalMchParams;
import lombok.Data;

/***
 * demomockpay 【本地模拟支付通道】
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2023/7/7 16:10
 */
@Data
public class DemomockpayNormalMchParams extends NormalMchParams {

    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String channelMchNo;

    private Integer paySuccessTime;

    private Integer divisionSuccessTime;

    // 分账执行后的再次延时分账时间
    private Integer divisionDelayTime;

    // 1-接口完结  0-分账给商户完结
    private Byte divisionFinishType;

    private Integer refundSuccessTime;


    @Override
    public String deSenData() {
        return JSONObject.toJSONString(this);
    }
}
