package com.jeequan.jeepay.db.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.core.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <p>
 * 商户分账通道表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2024-09-14
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_mch_division_passage")
public class MchDivisionPassage extends BaseModel {

    //gw
    public static final LambdaQueryWrapper<MchDivisionPassage> gw(){
        return new LambdaQueryWrapper<>();
    }

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 门店ID
     */
    private Long storeId;

    /**
     * 商户号
     */
    private String mchNo;

    /**
     * 代理商号
     */
    private String agentNo;

    /**
     * 支付接口代码
     */
    private String ifCode;

    /**
     * 分账模式：0-不分账, 1-自动分账, 2-手动分账
     */
    private Byte divisionMode;

    /**
     * 是否以接口指定为准，1-是  0-否
     */
    private Byte isApiFirst;

    /**
     * 分账模板ID
     */
    private Long templateId;

    /**
     * 分账规则，JSON字符串
     */
    private String divisionRules;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;


}
