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
package com.jeequan.jeepay.core.model.params.yspay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvsubMchParams;
import lombok.Data;

/**
 * 银盛 特约商户参数定义
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/7/8 11:02
 */
@Data
public class YspayIsvsubMchParams extends IsvsubMchParams {

    /** 商户支付分账模式 **/
    public static final Byte PAY_TYPE_PAY = 1;
    public static final Byte PAY_TYPE_DIVISION = 2;

    /** 商户号 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String mercId;

    /** 商户支付模式 1-支付 2-分账 */
    private Byte payType;

    /** 结算方式 1- T1  2-D1 3-D0 */
    private String settType;

    public String deSenData() {
        YspayIsvsubMchParams mchParams = this;

        return ((JSONObject) JSON.toJSON(mchParams)).toJSONString();
    }
}
