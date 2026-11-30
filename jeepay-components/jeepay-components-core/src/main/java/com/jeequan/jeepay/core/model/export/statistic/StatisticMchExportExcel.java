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
public class StatisticMchExportExcel extends StatisticBaseExportExcel{

    @Excel(name = "商户号", width = 15, orderNum = "1")
    private String mchNo;

    @Excel(name = "商户名", width = 25, orderNum = "2")
    private String mchName;

    @Excel(name = "代理商号", width = 15, orderNum = "3")
    private String agentNo;

    @Excel(name = "服务商号", width = 15, orderNum = "4")
    private String isvNo;

    @Excel(name = "手续费", width = 20, orderNum = "11")
    private String fee;

    @Excel(name = "手续费回退", width = 20, orderNum = "16")
    private String refundFee;

}
