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
 * 会员信息表
 * </p>
 *
 * @since 2021-09-28
 */
@Data
public class MemberInfoExportExcel {

    /**
     * 会员ID
     */
    @Excel(name = "会员ID", width = 20, orderNum = "10")
    private String mbrId;

    /**
     * 会员名称
     */
    @Excel(name = "会员名称", width = 15, orderNum = "20")
    private String mbrName;

    /**
     * 会员手机号
     */
    @Excel(name = "会员手机号", width = 20, orderNum = "30")
    private String mbrTel;


    /**
     * 账户余额
     */
    @Excel(name = "账户余额", width = 15, orderNum = "40")
    private String balance;

    /**
     * 状态
     */
    @Excel(name = "状态", width = 15, replace = {"停用_0", "启用_1"}, orderNum = "50")
    private String state;

    /**
     * 会员备注
     */
    @Excel(name = "会员备注", width = 30, orderNum = "60")
    private String remark;

    /**
     * 创建时间
     */
    @Excel(name = "创建时间", width = 20, exportFormat = "yyyy-MM-dd HH:mm:ss", orderNum = "70")
    private Date createdAt;

}
