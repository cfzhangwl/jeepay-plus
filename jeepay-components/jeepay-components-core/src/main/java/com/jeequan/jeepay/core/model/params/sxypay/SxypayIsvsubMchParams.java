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
package com.jeequan.jeepay.core.model.params.sxypay;

import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvsubMchParams;
import lombok.Data;

/*
 * 首信易
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2024/3/29 8:48
 */
@Data
public class SxypayIsvsubMchParams extends IsvsubMchParams {

    /** 商户编号 */
    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String merchantId;

    /** 进件申请单号 **/
    private String applyId;

    /** 报备信息 **/
    private String wxApiReport;

    /** 报备信息 **/
    private String aliApiReport;

    @Data
    public static class ApiReport {
        /** 支付宝报备请求单号 **/
        private String aliReportReqId;
        /** 微信报备请求单号 **/
        private String wxReportReqId;
        /** 报备状态 **/
        private String status;
        /** 微信/支付宝子商户号 **/
        private String mchId;
        /** 错误信息 **/
        private String errorMessage;
        /** 报备序列号 **/
        private String reportSerialNo;
    }
}
