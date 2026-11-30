package com.jeequan.jeepay.core.entity;

import com.jeequan.jeepay.core.model.BaseModel;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 提现结算记录表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-11-09
 */
@Data
@Accessors(chain = true)
public class ChannelAccountCashoutRecord extends BaseModel implements Serializable {

    private static final long serialVersionUID=1L;

    /** 提现状态 结算状态: 0-提现单创建, 1-提现中, 2-提现成功, 3-提现失败 **/
    public static final byte CASHOUT_STATE_CREATE = 0;
    public static final byte CASHOUT_STATE_ING = 1;
    public static final byte CASHOUT_STATE_SUCCESS = 2;
    public static final byte CASHOUT_STATE_FAIL = 3;

    /** 提现来源  task-定时任务  order-订单  division-分账 **/
    public static final String CASHOUT_FROM_TASK = "task";
    public static final String CASHOUT_FROM_ORDER = "order";
    public static final String CASHOUT_FROM_DIVISION = "division";


    /** 提现记录页面位置：cashout-提现账户, division-分账提现 **/
    public static final String PAGE_LOCATION_CASHOUT = "cashout";
    public static final String PAGE_LOCATION_DIVISION = "division";


    /**
     * 提现记录ID
     */
    private String rid;

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 商户号
     */
    private String mchNo;

    /**
     * 商户名称
     */
    private String mchName;

    /**
     * 代理商号
     */
    private String agentNo;

    /**
     * 服务商号
     */
    private String isvNo;

    /**
     * 支付接口代码
     */
    private String ifCode;

    /**
     * 渠道子商户号
     */
    private String channelSubMchId;

    /**
     * 商户提现单号
     */
    private String mchOrderNo;

    /**
     * 支付订单号
     */
    private String payOrderId;

    /**
     * 当前查询余额,单位分 （不准确，可能此时账户余额有变动）
     */
    private Long currentBalance;

    /**
     * 申请提现金额,单位分
     */
    private Long cashoutAmount;

    /**
     * 提现状态: 0-提现单创建, 1-提现中, 2-提现成功, 3-提现失败
     */
    private Byte state;

    /**
     * 提现记录页面位置：cashout-提现账户, division-分账提现
     */
    private String pageLocation;

    /**
     * 特定渠道发起额外参数
     */
    private String channelExtra;

    /**
     * 渠道提现单ID
     */
    private String channelRid;

    /**
     * 渠道支付错误码
     */
    private String errCode;

    /**
     * 渠道支付错误描述
     */
    private String errMsg;

    /**
     * 提现成功时间
     */
    private Date successTime;

    /**
     * 异步通知地址
     */
    private String notifyUrl;

    /**
     * 备注
     */
    private String remark;

    /**
     * 提现银行名称
     */
    private String bankName;

    /**
     * 提现账户
     */
    private String bankAccount;

    /**
     * 提现账户名称
     */
    private String bankAccountName;

    /**
     * 创建者用户ID
     */
    private Long createdUid;

    /**
     * 创建人名称
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;


}
