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
package com.jeequan.jeepay.core.model.export.manager;

import cn.afterturn.easypoi.excel.annotation.Excel;
import com.jeequan.jeepay.core.model.export.TransferOrderExportExcel;
import lombok.Data;

/**
 * <p>
 * 转账订单表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-08-11
 */
@Data
public class MgrTransferOrderExportExcel extends TransferOrderExportExcel {

    /**
     * 商户号
     */
    @Excel(name = "商户号", orderNum = "16")
    private String mchNo;

    /**
     * 商户名称
     */
    @Excel(name = "商户名称", orderNum = "17")
    private String mchName;

    /**
     * 服务商号
     */
    @Excel(name = "服务商号", orderNum = "18")
    private String isvNo;

}
