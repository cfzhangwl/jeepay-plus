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
package com.jeequan.jeepay.core.model.autopos;

import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * 渠道处理返回数据类
 *
 * @since 2021-09-28
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Accessors(chain = true)
public class ChannelOrderAcceptRetMsg extends ChannelRetMsg {

    /** 上游渠道返回订单/退款金额，单位分 **/
    private Long channelAmount;

    /** 上游渠道返回订单手续费，单位分 **/
    private Long channelFee;

    /** 上游渠道返回支付方式 **/
    private String channelWayCode;

    /** 上游渠道返回支付方式类型 **/
    private String channelWayCodeType;

    /** 系统订单号/退款单号（一般用于pos机订单接收模式，根据此订单号查询重复订单） **/
    private String bizOrderId;

    /** 原渠道订单号(对应支付订单的渠道订单号)，退款时使用 **/
    private String channelPayOrderId;

    /** 原渠道订单是否需要分账  0-不分账  1-自动分账  2-手动分账。此字段为空，则使用系统默认分账配置 **/
    private Byte channelDivisionMode;

    /** 原渠道订单是否自动退分账  0-需主动分账  1-渠道自动退分账，系统不主动调用。 此字段为空，则系统主动调用退分账 **/
    private Byte channelDivisionRefundMode;

    /** 支付卡类型 1-借记卡 2-贷记卡 **/
    private Byte payCardType;

    /** 渠道服务商机构号 **/
    private String channelIsvNo;

    /** 渠道子商户号 **/
    private String channelMchNo;

    /** 订单创建时间 **/
    private Date createdAt;

    /** 订单支付成功时间 **/
    private Date successTime;
}
