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
public class StatisticDeviceExportExcel extends StatisticBaseExportExcel{

    @Excel(name = "设备类型", width = 15, orderNum = "1", replace = {"码牌_qr_code", "扫码POS_scan_pos", "智能POS_auto_pos", "收银插件_cash_plugin", "刷脸设备_face_app", "如意Lite_ruyi_lite", "云打印_printer", "其他_null"})
    private String deviceType;

    @Excel(name = "设备名称", width = 15, orderNum = "2")
    private String deviceName;

    @Excel(name = "设备号", width = 15, orderNum = "3")
    private String deviceNo;

}
