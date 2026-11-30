package com.jeequan.jeepay.db.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.core.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <p>
 * 分账模板&分账接收方 关联表 
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2024-09-14
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_division_template_receiver_rela")
public class DivisionTemplateReceiverRela extends BaseModel {

    //gw
    public static final LambdaQueryWrapper<DivisionTemplateReceiverRela> gw(){
        return new LambdaQueryWrapper<>();
    }

    private static final long serialVersionUID=1L;

    // 分账方式：FIX-固定金额，RATE-入账比例
    public static String DIVISION_TYPE_RATE = "RATE";
    public static String DIVISION_TYPE_FIX = "FIX";

    /**
     * 分账模板ID
     */
    private Long templateId;

    /**
     * 分账接收者ID
     */
    private Long receiverId;

    /**
     * 支付接口代码
     */
    private String ifCode;

    /**
     * 分账方式：FIX-固定金额，RATE-入账比例
     */
    private String divisionType;

    /**
     * 分账金额或比例
     */
    private String divisionProfit;

    /**
     * 模板名称
     */
    private String templateName;

    /**
     * 接收者别名
     */
    private String receiverAlias;

    /**
     * 分账接收账号
     */
    @TableField(exist = false)
    private Byte state;

    /**
     * 分账接收账号
     */
    private String accNo;

    /**
     * 分账接收账号名称
     */
    private String accName;

    /**
     * 渠道分账接收账号
     */
    private String channelAccNo;

    /**
     * 渠道账号使用场景（比如指定账户类型：ORDER-订单分账接收方，BALANCE-余额分账入账方）
     */
    @TableField(exist = false)
    private String channelAccnoScene;

    /**
     * 渠道子商户号
     */
    private String channelMchNo;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;


}
