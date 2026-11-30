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
public class StatisticStoreExportExcel extends StatisticBaseExportExcel{

    @Excel(name = "门店ID", width = 15, orderNum = "1")
    private String storeId;

    @Excel(name = "门店名称", width = 25, orderNum = "2")
    private String storeName;

    @Excel(name = "手续费", width = 20, orderNum = "11")
    private String fee;

    @Excel(name = "手续费回退", width = 20, orderNum = "16")
    private String refundFee;

}
