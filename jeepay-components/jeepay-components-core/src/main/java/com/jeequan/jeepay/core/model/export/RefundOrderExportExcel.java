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
package com.jeequan.jeepay.core.model.export;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 退款订单表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-04-27
 */
@Data
public class RefundOrderExportExcel {

    /**
     * 退款订单号（支付系统生成订单号）
     */
    @Excel(name = "退款订单号", orderNum = "5")
    private String refundOrderId;

    /**
     * 商户退款单号（商户系统的订单号）
     */
    @Excel(name = "商户退款单号", orderNum = "10")
    private String mchRefundNo;

    /**
     * 支付订单号（与t_pay_order对应）
     */
    @Excel(name = "支付订单号", orderNum = "15")
    private String payOrderId;

    /**
     * 渠道支付单号（与t_pay_order channel_order_no对应）
     */
    @Excel(name = "渠道支付单号", orderNum = "20")
    private String channelPayOrderNo;

    /**
     * 门店ID
     */
    @Excel(name = "门店ID", orderNum = "25")
    private String storeId;

    /**
     * 门店名称
     */
    @Excel(name = "门店名称", orderNum = "30")
    private String storeName;

    /**
     * 应用AppID
     */
    @Excel(name = "应用AppID", orderNum = "35")
    private String appId;

    /**
     * 支付方式代码
     */
    @Excel(name = "支付方式代码", orderNum = "40")
    private String wayCode;

    /**
     * 支付接口代码
     */
    @Excel(name = "支付接口代码", orderNum = "45")
    private String ifCode;

    /**
     * 支付金额
     */
    @Excel(name = "支付金额", orderNum = "50")
    private BigDecimal payAmount;

    /**
     * 退款金额
     */
    @Excel(name = "退款金额", orderNum = "55")
    private BigDecimal refundAmount;

    /**
     * 退款金额
     */
    @Excel(name = "手续费退还金额", orderNum = "60")
    private BigDecimal refundFeeAmount;

    /**
     * 退款状态:0-订单生成,1-退款中,2-退款成功,3-退款失败,4-退款任务关闭
     */
    @Excel(name = "退款状态", replace = {"订单生成_0", "退款中_1", "退款成功_2", "退款失败_3", "退款任务关闭_4"}, orderNum = "65")
    private String state;

    /**
     * 退款原因
     */
    @Excel(name = "退款原因", orderNum = "70")
    private String refundReason;

    /**
     * 订单退款成功时间
     */
    @Excel(name = "订单退款成功时间", exportFormat = "yyyy-MM-dd HH:mm:ss", orderNum = "75")
    private Date successTime;

    /**
     * 创建时间
     */
    @Excel(name = "创建时间", exportFormat = "yyyy-MM-dd HH:mm:ss", orderNum = "80")
    private Date createdAt;

}
