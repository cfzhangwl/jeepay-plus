package com.jeequan.jeepay.db.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 商户码牌、设备关联表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-05-26
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_mch_qrc_device_rela")
public class MchQrcDeviceRela implements Serializable {

    // gw
    public static final LambdaQueryWrapper<MchQrcDeviceRela> gw(){
        return new LambdaQueryWrapper<>();
    }

    private static final long serialVersionUID=1L;

    /**
     * 码牌ID
     */
    private Long qrcId;

    /**
     * 设备ID
     */
    private Long deviceId;


}
