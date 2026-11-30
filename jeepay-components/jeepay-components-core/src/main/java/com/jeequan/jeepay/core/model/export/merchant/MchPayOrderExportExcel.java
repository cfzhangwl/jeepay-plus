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
package com.jeequan.jeepay.core.model.export.merchant;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.jeequan.jeepay.core.model.export.PayOrderExportExcel;
import lombok.Data;

/**
 * <p>
 * 支付订单表
 * </p>
 *
 * @since 2021-09-28
 */
@Data
public class MchPayOrderExportExcel extends PayOrderExportExcel {

    /**
     * 分账状态: 0-未发生分账, 1-等待分账任务处理, 2-分账处理中, 3-分账任务已结束
     */
    @Excel(name = "分账状态", orderNum = "60", replace = {"未发生分账_0", "等待分账任务处理_1", "分账处理中_2", "分账任务已结束_3"})
    private String divisionState;

}
