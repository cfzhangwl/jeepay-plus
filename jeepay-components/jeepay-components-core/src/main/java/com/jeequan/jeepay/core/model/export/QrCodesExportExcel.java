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
 * 商户码牌导出
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/3/3 10:07
 */
@Data
public class QrCodesExportExcel {

    @Excel(name = "码牌ID", width = 20)
    private String qrcId;

    @Excel(name = "批次号")
    private String batchId;

    @Excel(name = "码牌别名")
    private String qrcAlias;

    @Excel(name = "绑定商户号", width = 15)
    private String mchNo;

    @Excel(name = "绑定门店ID", width = 15, replace = {"-_0"})
    private String storeId;

    @Excel(name = "绑定状态", width = 15, replace = {"未绑定_0", "已绑定_1"})
    private String bindState;

    @Excel(name = "是否固定支付金额", width = 20, replace = {"否_0", "是_1"})
    private String fixedFlag;

    @Excel(name = "固定支付金额", width = 15)
    private BigDecimal fixedPayAmount;

    @Excel(name = "二维码地址", width = 120)
    private String qrCodeUrl;

    @Excel(name = "创建时间", width = 25, exportFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

}
