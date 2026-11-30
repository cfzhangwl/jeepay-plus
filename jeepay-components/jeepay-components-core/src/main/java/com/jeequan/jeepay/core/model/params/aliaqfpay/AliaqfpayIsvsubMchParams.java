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
package com.jeequan.jeepay.core.model.params.aliaqfpay;

import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvsubMchParams;
import lombok.Data;

/*
 * 支付宝安全发 特约商户参数定义
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2023/4/3 10:11
 */
@Data
public class AliaqfpayIsvsubMchParams extends IsvsubMchParams {

    /** 签约协议编号 **/
    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String agreementNo;

    /** 记账本ID **/
    private String accountBookId;


}
