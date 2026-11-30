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
package com.jeequan.jeepay.core.model.params.yeepay;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvsubMchParams;
import lombok.Data;

/*
 * 易宝
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2024/3/29 8:48
 */
@Data
public class YeepayIsvsubMchParams extends IsvsubMchParams {

    /** 商户类型  ①标准商户收款时，该参数为标准商户商编 ②平台商收款或平台商入驻商户收款时，该参数为平台商商编。 **/
    public static final byte ORDINARY_MERCHANT = 1;
    public static final byte PLATFORM_MERCHANT = 2;
    public static final byte SETTLED_MERCHANT = 3;

    /** 商户类型  1 标准商户  2 平台商  3 入驻商户（需要填写服务商参数中的平台商编号） */
    private Byte mchType;

    /** 商户编号 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String merchantNo;

    /** 默认提现卡账号 */
    private String bankAccountNo;

    public String deSenData() {
        YeepayIsvsubMchParams isvsubMchParams = this;
        return JSONObject.toJSONString(isvsubMchParams);
    }
}
