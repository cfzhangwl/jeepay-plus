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
package com.jeequan.jeepay.core.model.export.statistic;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

@Data
public class StatisticBaseExportExcel {

    @Excel(name = "成交金额", width = 20, orderNum = "5")
    private String allAmount;

    @Excel(name = "实收金额", width = 20, orderNum = "10")
    private String payAmount;

    @Excel(name = "退款金额", width = 20, orderNum = "15")
    private String refundAmount;

    @Excel(name = "退款笔数", width = 20, orderNum = "20")
    private String refundCount;

    @Excel(name = "成交笔数", width = 20, orderNum = "25")
    private String payCount;

    @Excel(name = "总交易笔数", width = 20, orderNum = "30")
    private String allCount;

    @Excel(name = "成功率", width = 20, orderNum = "35")
    private String round;

}
