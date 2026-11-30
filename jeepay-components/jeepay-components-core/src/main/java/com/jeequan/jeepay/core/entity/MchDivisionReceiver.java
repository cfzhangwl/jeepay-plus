package com.jeequan.jeepay.core.entity;

import com.jeequan.jeepay.core.model.BaseModel;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 商户分账接收者账号绑定关系表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-08-19
 */
@Data
@Accessors(chain = true)
public class MchDivisionReceiver extends BaseModel {

    // 渠道账号使用场景（比如指定账户类型：ORDER-订单分账接收方，BALANCE-余额分账入账方）
    public static final String CHANNEL_ACCNO_SCENE_ORDER = "ORDER"; // 订单分账接收方
    public static final String CHANNEL_ACCNO_SCENE_BALANCE = "BALANCE"; // 余额分账入账方

    public static final String CHANNEL_ACCNO_SCENE_NO_LIMIT = "NO_LIMIT"; // 不限制账户类型

    private static final long serialVersionUID=1L;

    /**
     * 分账接收者ID
     */
    private Long receiverId;

    /**
     * 接收者别名
     */
    private String receiverAlias;

    /**
     * 状态: 1-启用, 0-停用
     */
    private Byte state;

    /**
     * 支付接口代码
     */
    private String ifCode;

    /**
     * 渠道子商户号( 分账商户的 )
     */
    private String channelMchNo;

    /**
     * 进件请求单号
     */
    private String applyNo;

    /**
     * 应用AppId
     */
    private String appId;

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
     * 商户分账用户ID
     */
    private String mchReceiverId;

    /**
     * 分账接收账号类型: 0-个人(对私) 1-商户(对公)
     */
    private Byte accType;

    /**
     * 分账接收账号
     */
    private String accNo;

    /**
     * 分账接收账号名称
     */
    private String accName;

    /**
     * 默认分账比例
     */
    private BigDecimal divisionProfit;

    /**
     * 分账关系类型（参考微信）， 如： SERVICE_PROVIDER 服务商等
     */
    private String relationType;

    /**
     * 当选择自定义时，需要录入该字段。 否则为对应的名称
     */
    private String relationTypeName;

    /**
     * 渠道账号使用场景（比如指定账户类型：ORDER-订单分账接收方，BALANCE-余额分账入账方）
     */
    private String channelAccnoScene;

    /**
     * 渠道分账接收账号（账号创建完成后渠道侧账号）( 分账接收方的 )
     */
    private String channelAccNo;

    /**
     * 渠道绑定状态: 0-绑定异常, 1-绑定成功, 2-绑定处理中 （同步自“绑定分账用户API”中的绑定状态）
     */
    private Byte channelBindState;

    /**
     * 以用于存放绑定，分账接收方账户信息，处理绑定流程或后续使用参数
     */
    private String channelBindResult;

    /**
     * 渠道错误码
     */
    private String errCode;

    /**
     * 渠道错误描述
     */
    private String errMsg;

    /**
     * 渠道特殊信息（发起创建分账用户时渠道特殊参数，参考盛付通）
     */
    private String channelExtInfo;

    /**
     * 绑定成功时间
     */
    private Date bindSuccessTime;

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
