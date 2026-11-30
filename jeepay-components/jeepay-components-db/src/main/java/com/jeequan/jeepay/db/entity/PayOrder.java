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

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 * 支付订单表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-04-27
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_pay_order")
public class PayOrder extends com.jeequan.jeepay.core.entity.PayOrder {

    public static final LambdaQueryWrapper<PayOrder> gw(){
        return new LambdaQueryWrapper<>();
    }

    private static final long serialVersionUID=1L;


    public static final byte STATE_INIT = 0; //订单生成
    public static final byte STATE_ING = 1; //支付中
    public static final byte STATE_SUCCESS = 2; //支付成功
    public static final byte STATE_FAIL = 3; //支付失败
    public static final byte STATE_CANCEL = 4; //已撤销
    public static final byte STATE_REFUND = 5; //已退款
    public static final byte STATE_CLOSED = 6; //订单关闭

    public static final String STATE_SUB_REFUND = "subRefund"; // 部分退款。无实际意义，用于订单列表查询

    public static final byte REFUND_STATE_NONE = 0; //未发生实际退款
    public static final byte REFUND_STATE_SUB = 1; //部分退款
    public static final byte REFUND_STATE_ALL = 2; //全额退款

    public static final byte PAY_CARD_TYPE_DEBIT = 1;   // 借记卡类型
    public static final byte PAY_CARD_TYPE_CREDIT = 2;  // 贷记卡类型

    // 设备类型
    public static final String DEVICE_TYPE_QR_CODE = "qr_code"; // 码牌
    public static final String DEVICE_TYPE_SCAN_POS = "scan_pos"; // 扫码POS
    public static final String DEVICE_TYPE_AUTO_POS = "auto_pos"; // 智能POS
    public static final String DEVICE_TYPE_CASH_PLUGIN = "cash_plugin"; // 收银插件
    public static final String DEVICE_TYPE_FACE_APP = "face_app"; // 刷脸设备
    public static final String DEVICE_TYPE_ALIPAY_RUYI_LITE = "ruyi_lite"; // 如意Lite
    public static final String DEVICE_TYPE_PRINTER = "printer"; // 云打印
    public static final String DEVICE_TYPE_CHANNEL_QR_CODE = "channel_qr_code"; // 收款码

    public static final Map<String, String> DEVICE_TYPE_MAP = new HashMap<>();
    static {
        DEVICE_TYPE_MAP.put(DEVICE_TYPE_QR_CODE, "码牌");
        DEVICE_TYPE_MAP.put(DEVICE_TYPE_SCAN_POS, "扫码POS");
        DEVICE_TYPE_MAP.put(DEVICE_TYPE_AUTO_POS, "智能POS");
        DEVICE_TYPE_MAP.put(DEVICE_TYPE_CASH_PLUGIN, "收银插件");
        DEVICE_TYPE_MAP.put(DEVICE_TYPE_FACE_APP, "刷脸设备");
        DEVICE_TYPE_MAP.put(DEVICE_TYPE_ALIPAY_RUYI_LITE, "支付宝如意Lite");
        DEVICE_TYPE_MAP.put(DEVICE_TYPE_PRINTER, "云打印");
        DEVICE_TYPE_MAP.put(DEVICE_TYPE_CHANNEL_QR_CODE, "收款码");
    }

    /**
     * 支付订单号
     */
    @TableId
    private String payOrderId;

    /**
     * 商户号
     */
    private String mchNo;

    /**
     * 服务商号
     */
    private String isvNo;

    /**
     * 代理商号
     */
    private String agentNo;

    /**
     * 顶级代理商号
     */
    private String topAgentNo;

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
     * 商户门店ID
     */
    private Long storeId;

    /**
     * 门店名称
     */
    private String storeName;

    /**
     * 经度
     */
    private String lng;

    /**
     * 纬度
     */
    private String lat;

    /**
     * 所在地址
     */
    private String address;

    /**
     * 设备类型：qr_code-码牌，scan_pos-扫码POS，auto_pos-智能POS
     */
    private String deviceType;

    /**
     * 设备号
     */
    private String deviceNo;

    /**
     * 设备厂商
     */
    private String deviceProvider;

    /**
     * 码牌ID
     */
    private Long qrcId;

    /**
     * 商户订单号
     */
    private String mchOrderNo;

    /**
     * 支付接口代码
     */
    private String ifCode;

    /**
     * 支付方式代码
     */
    private String wayCode;

    /**
     * 支付方式代码分类
     */
    private String wayCodeType;

    /**
     * 支付金额,单位分
     */
    private Long amount;

    /**
     * 商户手续费费率快照
     */
    private String mchFeeRate;

    /**
     * 商户实际手续费,单位分 ( 订单手续费 - 手续费退还金额 )
     */
    private BigDecimal mchFeeAmount;

    /**
     * 商户收单手续费,单位分 (订单快照)
     */
    private BigDecimal mchOrderFeeAmount;

    /**
     * 三位货币代码,人民币:cny
     */
    private String currency;

    /**
     * 支付状态: 0-订单生成, 1-支付中, 2-支付成功, 3-支付失败, 4-已撤销, 5-已退款, 6-订单关闭
     */
    private Byte state;

    /**
     * 向下游回调状态, 0-未发送,  1-已发送
     */
    private Byte notifyState;

    /**
     * 客户端IP
     */
    private String clientIp;

    /**
     * 商品标题
     */
    private String subject;

    /**
     * 商品描述信息
     */
    private String body;

    /**
     * 渠道服务商机构号
     */
    private String channelIsvNo;

    /**
     * 渠道子商户号
     */
    private String channelMchNo;

    /**
     * 特定渠道发起额外参数
     */
    private String channelExtra;

    /**
     * 渠道用户标识,如微信openId,支付宝账号
     */
    private String channelUser;

    /**
     * 渠道订单号
     */
    private String channelOrderNo;

    /**
     * 支付凭证上交易单号(微信、支付宝等交易单号)
     */
    private String platformOrderNo;

    /**
     * 支付凭证上商户单号(微信、支付宝等商户单号)
     */
    private String platformMchOrderNo;

    /**
     * 渠道特殊业务数据，各渠道业务自处理数据
     */
    private String channelBizData;

    /**
     * 支付凭证上商户单号(微信、支付宝等商户单号)
     */
    private Byte refundState;

    /**
     * 退款次数
     */
    private Integer refundTimes;

    /**
     * 退款总金额,单位分
     */
    private Long refundAmount;

    /**
     * 订单分账模式：0-不允许分账, 1-自动分账, 2-手动分账, 3-自动转手动(自动分账处理失败需手动处理)
     */
    private Byte divisionMode;

    /**
     * 订单分账状态：0-未分账, 1-待分账, 2-分账中, 3-已分账, 4-完结中, 5-已完结, 6-已分账完结失败
     */
    private Byte divisionState;

    /**
     * 最新分账时间
     */
    private Date divisionLastTime;

    /**
     * 渠道支付错误码
     */
    private String errCode;

    /**
     * 渠道支付错误描述
     */
    private String errMsg;

    /**
     * 商户扩展参数
     */
    private String extParam;

    /**
     * 异步通知地址
     */
    private String notifyUrl;

    /**
     * 页面跳转地址
     */
    private String returnUrl;

    /**
     * 买家备注
     */
    private String buyerRemark;

    /**
     * 卖家备注
     */
    private String sellerRemark;

    /**
     * 商户拓展员ID
     */
    private Long epUserId;

    /**
     * 门店收银员ID
     */
    private Long storeUserId;

    /**
     * 会员ID
     */
    private String mbrId;

    /**
     * 会员手机号
     */
    private String mbrTel;

    /**
     * 支付卡类型：1-借记卡 2-贷记卡
     */
    private Byte payCardType;

    /**
     * 订单失效时间
     */
    private Date expiredTime;

    /**
     * 订单支付成功时间
     */
    private Date successTime;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

}
