package com.jeequan.jeepay.db.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 操作员和商户门店关联表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-06-15
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_sys_user_mch_store_rela")
public class SysUserMchStoreRela implements Serializable {
    //gw
    public static final LambdaQueryWrapper<SysUserMchStoreRela> gw(){
        return new LambdaQueryWrapper<>();
    }

    private static final long serialVersionUID=1L;

    /**
     * 操作员ID
     */
    private Long sysUserId;

    /**
     * 用户类型： 1-超级管理员 2-普通用户 3-拓展员, 11-店长, 12-店员
     */
    private Byte userType;

    /**
     * 绑定的门店ID，0-表示空
     */
    private Long storeId;

    /**
     * 门店名称
     */
    private String storeName;


}
