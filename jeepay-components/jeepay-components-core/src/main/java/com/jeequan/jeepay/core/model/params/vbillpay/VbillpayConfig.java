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
package com.jeequan.jeepay.core.model.params.vbillpay;

import lombok.Data;

/*
 * 随行付 通用配置信息
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2023/5/22 18:02
 */
@Data
public class VbillpayConfig {

    /** 网关地址 */
    public static String PROD_SERVER_URL = "https://openapi.tianquetech.com";
    public static String SANDBOX_SERVER_URL = "https://openapi-test.tianquetech.com";

    /** 下载对账单地址 */
    public static String URI_BILL_DOWNLOAD = "/capital/fileDownload/getFileUrl";

    public static final String CNY ="CNY";
    public static final String DEFAULT_CHARSET = "UTF-8";

    /** 请求成功状态 */
    public static String REQ_SUCCESS = "0000";

    /** 业务成功状态 */
    public static String BIZ_SUCCESS = "0000";

    /** 下载账单  业务成功状态 */
    public static String BIZ_BILL_SUCCESS = "00";

    /** 支付中，带查询状态 */
    public static String PAY_WAIT_QUERY = "2002";

    /** 支付中 */
    public static String PAY_ING = "PAYING";
    /** 支付成功 */
    public static String PAY_SUCCESS = "SUCCESS";
    /** 支付失败 */
    public static String PAY_FAIL = "FAIL";
    /** 已关闭 */
    public static String CLOSED = "CLOSED";
    /** 已撤销 */
    public static String CANCELED = "CANCELED";

    /** 退款中 */
    public static String REFUND_ING = "REFUNDING";
    /** 退款成功 */
    public static String REFUND_SUCCESS = "REFUNDSUC";
    /** 退款失败 */
    public static String REFUND_FAIL = "REFUNDFAIL";


}
