package com.jeequan.jeepay.core.entity;

import com.jeequan.jeepay.core.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 对账批次表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-09-09
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
public class CheckBatch extends BaseModel implements Serializable {

    private static final long serialVersionUID=1L;

    /**
     * 对账批次号，支付接口代码ifCode_渠道商户号_对账日期
     */
    private String batchNo;

    /**
     * 支付接口代码
     */
    private String ifCode;

    /**
     * 渠道商户号
     */
    private String channelMchNo;

    /**
     * 对账日期
     */
    private Date billDate;

    /**
     * 对账批次处理状态：0-未处理,1-已处理
     */
    private Byte state;

    /**
     * 所有差错总单数
     */
    private Integer diffCount;

    /**
     * 待处理的差错总单数
     */
    private Integer unHandleDiffCount;

    /**
     * 平台交易总单数
     */
    private Integer totalCount;

    /**
     * 渠道交易总单数
     */
    private Integer channelTotalCount;

    /**
     * 平台交易总金额
     */
    private Long totalAmount;

    /**
     * 渠道交易总金额
     */
    private Long channelTotalAmount;

    /**
     * 平台退款总单数
     */
    private Integer totalRefundCount;

    /**
     * 渠道退款总单数
     */
    private Integer channelTotalRefundCount;

    /**
     * 平台退款总金额
     */
    private Long totalRefundAmount;

    /**
     * 渠道退款总金额
     */
    private Long channelTotalRefundAmount;

    /**
     * 平台总手续费
     */
    private Long totalFee;

    /**
     * 渠道总手续费
     */
    private Long channelTotalFee;

    /**
     * 原始对账文件存放地址
     */
    private String orgBillFilePath;

    /**
     * 下载/解析状态:0-失败,1-成功
     */
    private Byte releaseState;

    /**
     * 下载/解析失败的描述信息
     */
    private String releaseErrMsg;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;


}
