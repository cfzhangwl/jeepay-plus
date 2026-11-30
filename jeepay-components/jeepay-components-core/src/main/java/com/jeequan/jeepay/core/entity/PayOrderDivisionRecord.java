package com.jeequan.jeepay.core.entity;

import com.jeequan.jeepay.core.model.BaseModel;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 分账记录表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-08-19
 */
@Data
@Accessors(chain = true)
public class PayOrderDivisionRecord extends BaseModel {

    public static final byte STATE_SUCCESS = 1; // 分账成功（明确成功）
    public static final byte STATE_FAIL = 2; // 分账失败（明确失败）
    public static final byte STATE_WAIT = 3; // 待分账
    public static final byte STATE_ING = 4; // 分账中

    public static final String RELATION_TYPE_MCH_SELF = "MCH_SELF"; // 商户自身分账标识

    public static final String WAY_ORDER = "ORDER"; // 分账类型：ORDER-订单分账，BALANCE-余额分账
    public static final String WAY_BALANCE = "BALANCE"; // 分账类型：ORDER-订单分账，BALANCE-余额分账

    private static final long serialVersionUID=1L;

    /**
     * 分账记录ID
     */
    private Long recordId;

    /**
     * 商户号
     */
    private String mchNo;

    /**
     * 代理商号
     */
    private String agentNo;

    /**
     * 服务商号
     */
    private String isvNo;

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 商户名称
     */
    private String mchName;

    /**
     * 类型: 1-普通商户, 2-特约商户(服务商模式)
     */
    private Byte mchType;

    /**
     * 支付接口代码
     */
    private String ifCode;

    /**
     * 分账类型：ORDER-订单分账，BALANCE-余额分账
     */
    private String divisionWay;

    /**
     * 商户分账单号
     */
    private String mchDivisionNo;

    /**
     * 系统支付订单号
     */
    private String payOrderId;

    /**
     * 支付订单渠道支付订单号
     */
    private String payOrderChannelOrderNo;

    /**
     * 订单金额,单位分
     */
    private Long payOrderAmount;

    /**
     * 订单实际分账金额, 单位：分（订单金额 - 商户手续费 - 已退款金额） , 是否减去手续费取决对商户的配置
     */
    private Long payOrderDivisionAmount;

    /**
     * 计算分账金额的分账基数规则(退分使用)： ORDER_AMOUNT-订单金额， INCOME_AMOUNT-入账金额（订单金额-手续费）
     */
    private String calBaseAmountType;

    /**
     * 系统分账批次号
     */
    private String batchOrderId;

    /**
     * 上游分账批次号
     */
    private String channelBatchOrderId;

    /**
     * 上游分账明细单号（每个分账接收方对应的上游分账单号）
     */
    private String channelReceiverOrderId;

    /**
     * 状态: 0-待分账 1-分账成功, 2-分账失败, 3-待分账, 4-分账中
     */
    private Byte state;

    /**
     * 分账完成是否自动分账完结： 0-否 1-是
     */
    private Byte autoFinish;

    /**
     * 上游返回数据包
     */
    private String channelRespResult;

    /**
     * 系统主动更新失败时的错误描述
     */
    private String errMsg;

    /**
     * 账号快照》 分账接收者ID
     */
    private Long receiverId;

    /**
     * 账号快照》 分账接收者别名
     */
    private String receiverAlias;

    /**
     * 账号快照》 分账接收账号类型: 0-个人 1-商户
     */
    private Byte accType;

    /**
     * 账号快照》 分账接收账号
     */
    private String accNo;

    /**
     * 账号快照》 分账接收账号名称
     */
    private String accName;

    /**
     * 渠道分账接收账号（账号创建完成后渠道侧账号）
     */
    private String channelAccNo;

    /**
     * 账号快照》 分账关系类型（参考微信）， 如： SERVICE_PROVIDER 服务商等
     */
    private String relationType;

    /**
     * 账号快照》 当选择自定义时，需要录入该字段。 否则为对应的名称
     */
    private String relationTypeName;

    /**
     * 账号快照》 配置的实际分账比例
     */
    private BigDecimal divisionProfit;

    /**
     * 分账方式：FIX-固定金额，RATE-入账比例
     */
    private String divisionType;

    /**
     * 计算该接收方的分账金额,单位分
     */
    private Long calDivisionAmount;

    /**
     * 商户分账手续费费率快照
     */
    private String mchDivisionFeeRate;

    /**
     * 商户分账手续费,单位分 (订单快照)
     */
    private BigDecimal mchDivisionFeeAmount;

    /**
     * 退款次数
     */
    private Integer refundTimes;

    /**
     * 退款总金额,单位分
     */
    private Long refundAmount;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;


}
