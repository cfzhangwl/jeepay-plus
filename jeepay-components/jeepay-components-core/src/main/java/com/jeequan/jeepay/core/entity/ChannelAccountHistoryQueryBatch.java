package com.jeequan.jeepay.core.entity;

import com.jeequan.jeepay.core.model.BaseModel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 渠道账户流水定时任务记录表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2023-11-27
 */
@Data
public class ChannelAccountHistoryQueryBatch extends BaseModel implements Serializable {

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    private Long id;

    /**
     * 任务日期
     */
    private Date queryDate;

    /**
     * 支付接口代码
     */
    private String ifCode;

    /**
     * 商户号
     */
    private String mchNo;

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 代理商号
     */
    private String agentNo;

    /**
     * 服务商号
     */
    private String isvNo;

    /**
     * 状态 0-失败，1-成功
     */
    private Byte state;

    /**
     * 渠道服务商机构号
     */
    private String channelIsvNo;

    /**
     * 渠道子商户号
     */
    private String channelMchNo;

    /**
     * 查询失败原因
     */
    private String errMsg;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;


}
