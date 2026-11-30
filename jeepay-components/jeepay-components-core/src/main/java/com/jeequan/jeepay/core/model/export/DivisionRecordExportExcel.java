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

import java.util.Date;

/**
 * <p>
 * 分账记录导出类(公共)
 * </p>
 *
 * @since 2024-10-31
 */
@Data
public class DivisionRecordExportExcel {

    /**
     * 分账记录ID
     */
    @Excel(name = "分账单号", width = 15, orderNum = "5")
    private String recordId;

    /**
     * 计算该接收方的分账金额,单位分
     */
    @Excel(name = "分账金额（首次）", width = 18, orderNum = "10")
    private String calDivisionAmount;

    /**
     * 订单实际分账金额, 单位：分（订单金额 - 商户手续费 - 已退款金额） , 是否减去手续费取决对商户的配置
     */
    @Excel(name = "分账基数（首次）", width = 18, orderNum = "15")
    private String payOrderDivisionAmount;

    /**
     * 退款总金额,单位分
     */
    @Excel(name = "回退金额", width = 15, orderNum = "20")
    private String refundAmount;

    /**
     * 分账金额（首次）- 回退金额
     */
    @Excel(name = "实际入账金额", width = 15, orderNum = "25")
    private String calRealAmount;

    /**
     * 订单金额
     */
    @Excel(name = "订单金额", width = 15, orderNum = "30")
    private String payOrderAmount;

    /**
     * 系统支付订单号
     */
    @Excel(name = "订单号", width = 25, orderNum = "35")
    private String payOrderId;

    /**
     * 系统分账批次号
     */
    @Excel(name = "分账批次号", width = 25, orderNum = "40")
    private String batchOrderId;

    /**
     * 支付接口代码
     */
    @Excel(name = "所属渠道", width = 25, orderNum = "55")
    private String ifCode;

    /**
     * 账号快照》 分账接收账号
     */
    @Excel(name = "接收账号", width = 20, orderNum = "60", suffix = "\t")
    private String accNo;

    /**
     * 账号快照》 分账接收账号名称
     */
    @Excel(name = "接收账号名称", width = 20, orderNum = "65")
    private String accName;

    /**
     * 账号快照》 分账接收者别名
     */
    @Excel(name = "接收账号别名", width = 20, orderNum = "70")
    private String receiverAlias;

    /**
     * 账号快照》 配置的实际分账比例
     */
    @Excel(name = "分账比例", width = 15, orderNum = "75")
    private String divisionProfit;

    /**
     * 分账状态
     */
    @Excel(name = "分账状态", width = 15, orderNum = "80", replace = {"待分账_0", "分账成功_1", "分账失败_2", "待分账_3", "分帐中_4"})
    private String state;

    /**
     * 分账类型
     */
    @Excel(name = "分账类型", width = 15, orderNum = "83", replace = {"余额分账_BALANCE", "订单分账_ORDER"})
    private String divisionWay;

    /**
     * 账号快照》 当选择自定义时，需要录入该字段。 否则为对应的名称
     */
    @Excel(name = "分账关系类型", width = 15, orderNum = "85")
    private String relationTypeName;

    /**
     * 创建时间
     */
    @Excel(name = "创建时间", width = 20, exportFormat = "yyyy-MM-dd HH:mm:ss", orderNum = "90", suffix = "\t")
    private Date createdAt;
}
