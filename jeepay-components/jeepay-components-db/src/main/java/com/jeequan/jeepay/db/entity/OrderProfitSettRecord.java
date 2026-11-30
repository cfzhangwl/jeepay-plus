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
package com.jeequan.jeepay.db.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import com.jeequan.jeepay.core.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 订单分润结算记录
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-03-22
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName(value = "t_order_profit_sett_record", autoResultMap = true)
public class OrderProfitSettRecord extends BaseModel {


    /** 计算类型： 1-支付订单入账, 2-退款退佣金, 3-转账业务佣金入账, 6-订单分账佣金手续费, 7-订单分账佣金手续费退费, 8-余额分账佣金手续费, 9-余额分账佣金手续费退费 **/
    public static final byte CAL_TYPE_PAY_ORDER = 1;
    public static final byte CAL_TYPE_REFUND_ORDER = 2;
    public static final byte CAL_TYPE_TRANS_ORDER = 3;
    public static final byte CAL_TYPE_DIV_DIVISION = 6;
    public static final byte CAL_TYPE_DIV_DIVISION_REFUND = 7;
    public static final byte CAL_TYPE_DIV_ORDER_DIVISION = 8;
    public static final byte CAL_TYPE_DIV_BALANCE_DIVISION_REFUND = 9;

    public static final LambdaQueryWrapper<OrderProfitSettRecord> gw(){
        return new LambdaQueryWrapper<>();
    }


    private static final long serialVersionUID=1L;

    /**
     * 结算记录ID
     */
    @TableId(value = "rid", type = IdType.AUTO)
    private Long rid;

    /**
     * 运营平台标识/代理商号
     */
    private String infoId;

    /**
     * 系统类型： 参考：SYS_TYPE
     */
    private String infoType;

    /**
     * 名称快照
     */
    private String infoName;

    /**
     * 费率配置快照 (参考： ApplymentBasicInfo.paywayFeeList)
     */
    @TableField(typeHandler = FastjsonTypeHandler.class)
    private JSONObject infoPaywayFeeDetail;

    /**
     * 支付订单号（与t_pay_order对应）
     */
    private String payOrderId;

    /**
     * 退款订单号 (默认空串: 作用为使得唯一索引生效)
     */
    private String refundOrderId;

    /**
     * 计算类型：计算类型： 1-支付订单入账, 2-退款退佣金, 3-转账业务佣金入账, 6-订单分账佣金手续费, 7-订单分账佣金手续费退费, 8-余额分账佣金手续费, 9-余额分账佣金手续费退费
     */
    private Byte calType;

    /**
     * 计算基数金额, 单位分 （ 订单支付金额、 退款金额 ）
     */
    private Long calBaseAmount;

    /**
     * 利润结算金额, 单位：分
     */
    private BigDecimal calProfitAmount;

    /**
     * 费用金额, 单位：分
     */
    private BigDecimal calFeeAmount;

    /**
     * 入账状态： 0-未入账, 1-已入账
     */
    private Byte entryState;

    /**
     * 预计入账日期(比如在途转钱包)
     */
    private Date entryTime;

    /**
     * 结算任务执行时间
     */
    private Date taskTime;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;


}
