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
 * 提现记录表
 * </p>
 *
 * @since 2023-08-30
 */
@Data
public class CashoutRecordExportExcel {

    /**
     * 提现记录ID
     */
    @Excel(name = "申请单号", width = 20, orderNum = "10")
    private String rid;

    /**
     * 申请用户
     */
    @Excel(name = "申请用户", width = 30, orderNum = "20")
    private String infoName;

    /**
     * 申请类型
     */
    @Excel(name = "申请类型", width = 20, orderNum = "25", replace = {"佣金提现_1"})
    private String settType;

    /**
     * 申请金额
     */
    @Excel(name = "申请提现金额", width = 20, orderNum = "30")
    private BigDecimal applyAmount;

    /**
     * 最终结算金额 （申请-手续费）, 单位分
     */
    @Excel(name = "入账金额", width = 20, orderNum = "40")
    private BigDecimal settAmount;

    /**
     * 手续费金额,单位分
     */
    @Excel(name = "手续费金额", width = 20, orderNum = "50")
    private BigDecimal settFeeAmount;

    /**
     * 结算账户类型： WX_CASH-微信零钱; ALIPAY_CASH-支付宝转账; BANK_CARD-银行卡 BANK_PUBLIC对公   BANK_PRIVATE对私
     */
    @Excel(name = "结算账户类型", width = 20, orderNum = "60", replace = {"微信零钱_WXCASH", "支付宝转账_ALIPAYCASH", "银行卡_BANKCARD", "对公_BANKPUBLIC", "对私_BANKPRIVATE"})
    private String settAccountType;

    /**
     * 结算账户名称
     **/
    @Excel(name = "结算账户名称", width = 20, orderNum = "70")
    private String settAccountName;

    /**
     * 结算账户账号
     **/
    @Excel(name = "结算账户账号", width = 30, orderNum = "80")
    private String settAccountNo;

    /**
     * 开户银行名称
     **/
    @Excel(name = "开户银行名称", width = 20, orderNum = "90")
    private String settAccountBank;

    /**
     * 开户支行名称
     **/
    @Excel(name = "开户支行名称", width = 30, orderNum = "100")
    private String settAccountSubBank;

    /**
     * 结算账户联系人手机号（一般为代理商手机号）
     */
    @Excel(name = "结算账户联系人手机号", width = 35, orderNum = "110")
    private String settAccountTelphone;

    /**
     * 结算审核状态: 1-审核中, 2-审核失败, 3-结算中, 4-结算成功, 5-结算失败
     */
    @Excel(name = "状态", width = 20, orderNum = "120", replace = {"审核中_1", "审核失败_2", "结算中_3", "结算成功_4", "结算失败_5"})
    private String state;

    /**
     * 创建时间
     */
    @Excel(name = "申请时间", width = 20, orderNum = "130", exportFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
