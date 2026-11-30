package com.jeequan.jeepay.db.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 提现结算记录表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-11-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_channel_account_cashout_record")
public class ChannelAccountCashoutRecord extends com.jeequan.jeepay.core.entity.ChannelAccountCashoutRecord {

    public static final LambdaQueryWrapper<ChannelAccountCashoutRecord> gw(){
        return new LambdaQueryWrapper<>();
    }

    private static final long serialVersionUID=1L;
    /** 批量提现补单操作标识 **/
    public static final String CASHOUT_RECORD_REISSUE_REDIS_KEY = "CASHOUT_RECORD_REISSUE";

    /** 提现状态 结算状态: 0-提现单创建, 1-提现中, 2-提现成功, 3-提现失败 **/
    public static final byte CASHOUT_STATE_CREATE = 0;
    public static final byte CASHOUT_STATE_ING = 1;
    public static final byte CASHOUT_STATE_SUCCESS = 2;
    public static final byte CASHOUT_STATE_FAIL = 3;

    /** 提现来源  task-定时任务  order-订单  division-分账 **/
    public static final String CASHOUT_FROM_TASK = "task";
    public static final String CASHOUT_FROM_ORDER = "order";
    public static final String CASHOUT_FROM_DIVISION = "division";

    /**
     * 提现记录ID
     */
    @TableId
    private String rid;

}
