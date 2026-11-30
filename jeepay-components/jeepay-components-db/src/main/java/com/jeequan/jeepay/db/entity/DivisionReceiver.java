package com.jeequan.jeepay.db.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.core.entity.MchDivisionReceiver;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 分账接收方表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2024-09-14
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_division_receiver")
public class DivisionReceiver extends MchDivisionReceiver {

    /**
     * 渠道绑定状态: 0-绑定异常, 1-绑定成功, 2-绑定处理中 （同步自“绑定分账用户API”中的绑定状态）3-已解绑
     */
    public static final byte CHANNEL_BIND_STATE_UNBIND = 3;
    public static final byte CHANNEL_BIND_STATE_PROCESSING = 2;
    public static final byte CHANNEL_BIND_STATE_SUCCESS = 1;
    public static final byte CHANNEL_BIND_STATE_FAIL = 0;

    //gw
    public static final LambdaQueryWrapper<DivisionReceiver> gw(){
        return new LambdaQueryWrapper<>();
    }

    private static final long serialVersionUID=1L;

    /**
     * 分账接收者ID
     */
    @TableId(value = "receiver_id", type = IdType.AUTO)
    private Long receiverId;


}
