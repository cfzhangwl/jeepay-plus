package com.jeequan.jeepay.core.model.export;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

/**
 * 设备
 * @author zhm
 * @since 2024-09-18
 */
@Data
public class EquipmentInfoExportExcel {

    @Excel(name = "设备号")
    private String equipmentId;
}
