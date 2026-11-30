package com.jeequan.jeepay.core.model.export;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

/**
 * 云喇叭
 * @author zhm
 * @since 2024-09-18
 */
@Data
public class CloudSpeakerExportExcel extends EquipmentInfoExportExcel {

    @Excel(name = "码牌id")
    private String codePlateId;
}
