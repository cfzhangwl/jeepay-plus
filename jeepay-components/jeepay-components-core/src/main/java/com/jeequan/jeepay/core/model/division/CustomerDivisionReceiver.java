package com.jeequan.jeepay.core.model.division;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * <p>
 * 自定义定义接收账号定义信息
 * </p>
 *
 * @since 2024-03-01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CustomerDivisionReceiver implements Serializable {

    private static final long serialVersionUID=1L;

    /**
     * 分账接收者ID
     */
    private Long receiverId;

    /**
     * 分账比例 （可以为空， 为空表示使用系统默认值）
     */
    private BigDecimal divisionProfit;

    /**
     * 分账金额 （与divisionProfit 二选一）
     */
    private Long divisionAmount;

    /**
     * 备注
     */
    private String remark;

}
