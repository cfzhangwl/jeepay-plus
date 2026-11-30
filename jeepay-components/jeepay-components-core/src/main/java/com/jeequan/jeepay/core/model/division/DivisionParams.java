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
package com.jeequan.jeepay.core.model.division;

import lombok.Data;

/*
 * 提现配置信息
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2021/6/8 18:02
 */
@Data
public class DivisionParams {

    /** 服务商是否开启余额分账 */
    private Byte isOpenIsvBalanceDivision;

    /** 分账手续费退分规则 1-退 0-不退 */
    private Byte divisionRefundFeeRule;

}
