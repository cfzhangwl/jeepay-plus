package com.jeequan.jeepay.core.entity;

import com.jeequan.jeepay.core.model.BaseModel;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 渠道账户流水表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2023-11-27
 */
@Data
public class ChannelAccountHistory extends BaseModel implements Serializable {

    private static final long serialVersionUID=1L;

    /** 状态 1-初始化、2-处理中、3-处理成功、4-处理失败 **/
    public static final byte STATE_INIT = 1;
    public static final byte STATE_ING = 2;
    public static final byte STATE_SUCCESS = 3;
    public static final byte STATE_FAIL = 4;

    /** 业务类型 1-提现、2-付款 **/
    public static final byte BIZ_TYPE_CASHOUT = 1;
    public static final byte BIZ_TYPE_PAY = 2;

    /** 收支类型 1-支出、2-收入**/
    public static final byte FUND_TYPE_OUT = 1;
    public static final byte FUND_TYPE_IN = 2;

    /**
     * 流水ID
     */
    private Long hid;

    /**
     * 渠道流水ID
     */
    private String channelHid;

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
     * 订单金额，单位分
     */
    private Long amount;

    /**
     * 手续费，单位分
     */
    private Long fee;

    /**
     * 业务类型 1-提现、2-付款
     */
    private Byte bizType;

    /**
     * 收支类型 1-支出、2-收入
     */
    private Byte fundType;

    /**
     * 状态 1-初始化、2-处理中、3-处理成功、4-处理失败
     */
    private Byte state;

    /**
     * 收款账户
     */
    private String accountNo;

    /**
     * 收款账户名称
     */
    private String accountName;

    /**
     * 收款账户银行名称
     */
    private String bankName;

    /**
     * 渠道服务商机构号
     */
    private String channelIsvNo;

    /**
     * 渠道子商户号
     */
    private String channelMchNo;

    /**
     * 渠道业务订单号
     */
    private String channelOrderNo;

    /**
     * 流水创建时间
     */
    private Date channelCreatedTime;

    /**
     * 备注
     */
    private String channelRemark;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;


}
