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
 * 转账订单表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-08-11
 */
@Data
public class TransferOrderExportExcel {

    /**
     * 转账订单号
     */
    @Excel(name = "转账订单号", orderNum = "5")
    private String transferId;

    /**
     * 转账商户单号
     */
    @Excel(name = "转账商户单号", orderNum = "10")
    private String mchOrderNo;

    /**
     * 转账渠道单号
     */
    @Excel(name = "转账渠道单号", orderNum = "15")
    private String channelOrderNo;

    /**
     * 应用AppID
     */
    @Excel(name = "应用AppID", orderNum = "20")
    private String appId;

    /**
     * 支付接口代码
     */
    @Excel(name = "支付接口代码", orderNum = "25")
    private String ifCode;

    /**
     * 入账类型： WX_CASH-微信零钱; ALIPAY_CASH-支付宝转账; BANK_CARD-银行卡;  BANK_CARD_CORPORATE-企业银行卡; CHANNEL_CASH-渠道预存账户'
     */
    @Excel(name = "入账类型", replace = {"微信_WXCASH", "支付宝_ALIPAYCASH", "银行卡_BANK_CARD", "企业银行卡_BANK_CARD_CORPORATE", "渠道预存账户_CHANNEL_CASH"}, orderNum = "30")
    private String entryType;

    /**
     * 转账金额
     */
    @Excel(name = "转账金额", orderNum = "35")
    private BigDecimal amount;

    /**
     * 手续费
     */
    @Excel(name = "手续费", orderNum = "40")
    private BigDecimal mchOrderFeeAmount;

    /**
     * 收款账号
     */
    @Excel(name = "收款账号", orderNum = "45")
    private String accountNo;

    /**
     * 收款人姓名
     */
    @Excel(name = "收款人姓名", orderNum = "50")
    private String accountName;

    /**
     * 收款人开户行名称
     */
    @Excel(name = "收款人开户行名称", orderNum = "55")
    private String bankName;

    /**
     * 转账备注信息
     */
    @Excel(name = "转账备注信息", orderNum = "60")
    private String transferDesc;

    /**
     * 转账状态: 0-订单生成, 1-转账中, 2-转账成功, 3-转账失败, 4-订单关闭
     */
    @Excel(name = "转账状态", replace = {"订单生成_0", "转账中_1", "转账成功_2", "转账失败_3", "订单关闭_4"}, orderNum = "65")
    private String state;

    /**
     * 转账成功时间
     */
    @Excel(name = "转账成功时间", exportFormat = "yyyy-MM-dd HH:mm:ss", orderNum = "70")
    private Date successTime;

    /**
     * 创建时间
     */
    @Excel(name = "创建时间", exportFormat = "yyyy-MM-dd HH:mm:ss", orderNum = "75")
    private Date createdAt;

}
