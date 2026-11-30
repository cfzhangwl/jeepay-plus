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
 * 支付订单表
 * </p>
 *
 * @since 2021-09-28
 */
@Data
public class PayOrderExportExcel {

    /**
     * 支付订单号
     */
    @Excel(name = "支付订单号", orderNum = "5")
    private String payOrderId;

    /**
     * 商户订单号
     */
    @Excel(name = "商户订单号", orderNum = "10")
    private String mchOrderNo;

    /**
     * 渠道订单号
     */
    @Excel(name = "渠道订单号", orderNum = "15")
    private String channelOrderNo;

    /**
     * 用户支付凭证交易单号
     */
    @Excel(name = "用户支付凭证交易单号", orderNum = "20")
    private String platformOrderNo;

    /**
     * 用户支付凭证商户单号
     */
    @Excel(name = "用户支付凭证商户单号", orderNum = "25")
    private String platformMchOrderNo;

    /**
     * 门店ID
     */
    @Excel(name = "门店ID", orderNum = "30")
    private String storeId;

    /**
     * 门店名称
     */
    @Excel(name = "门店名称", orderNum = "35")
    private String storeName;

    /**
     * 应用AppID
     */
    @Excel(name = "应用AppID", orderNum = "40")
    private String appId;

    /**
     * 支付状态: 0-订单生成, 1-支付中, 2-支付成功, 3-支付失败, 4-已撤销, 5-已退款, 6-订单关闭
     */
    @Excel(name = "支付状态", orderNum = "50", replace = {"订单生成_0", "支付中_1", "支付成功_2", "支付失败_3", "已撤销_4", "已退款_5", "订单关闭_6"})
    private String state;

    /**
     * 退款状态: 0-未发生实际退款, 1-部分退款, 2-全额退款
     */
    @Excel(name = "退款状态", orderNum = "55", replace = {"未退款_0", "部分退款_1", "全额退款_2"})
    private String refundState;

    /**
     * 支付接口
     */
    @Excel(name = "支付接口", orderNum = "65")
    private String ifCodeAndName;

    /**
     * 支付方式
     */
    @Excel(name = "支付方式", orderNum = "70")
    private String wayName;

    /**
     * 支付金额
     */
    @Excel(name = "支付金额", orderNum = "75")
    private BigDecimal amount;

    /**
     * 退款金额
     */
    @Excel(name = "退款金额", orderNum = "80")
    private BigDecimal refundAmount;

    /**
     * 实际手续费
     */
    @Excel(name = "实际手续费", orderNum = "85")
    private BigDecimal mchFeeAmount;

    /**
     * 收单手续费
     */
    @Excel(name = "收单手续费", orderNum = "90")
    private BigDecimal mchOrderFeeAmount;

    /**
     * 渠道用户ID
     */
    @Excel(name = "渠道用户ID", orderNum = "95")
    private String channelUser;

    /**
     * 买家备注
     */
    @Excel(name = "买家备注", orderNum = "100")
    private String buyerRemark;

    /**
     * 卖家备注
     */
    @Excel(name = "卖家备注", orderNum = "105")
    private String sellerRemark;

    /**
     * 创建时间
     */
    @Excel(name = "创建时间", orderNum = "110", exportFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /**
     * 订单支付成功时间
     */
    @Excel(name = "支付成功时间", orderNum = "115", exportFormat = "yyyy-MM-dd HH:mm:ss")
    private Date successTime;

}
