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
import com.jeequan.jeepay.core.model.export.RefundOrderExportExcel;
import lombok.Data;

/**
 * <p>
 * 退款订单表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-04-27
 */
@Data
public class MgrRefundOrderExportExcel extends RefundOrderExportExcel {
    /**
     * 商户号
     */
    @Excel(name = "商户号", orderNum = "21")
    private String mchNo;

    /**
     * 商户名称
     */
    @Excel(name = "商户名称", orderNum = "22")
    private String mchName;

    /**
     * 服务商号
     */
    @Excel(name = "服务商号", orderNum = "31")
    private String isvNo;
}
