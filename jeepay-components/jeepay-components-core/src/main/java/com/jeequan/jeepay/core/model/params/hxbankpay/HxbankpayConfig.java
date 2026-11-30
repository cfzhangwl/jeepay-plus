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
package com.jeequan.jeepay.core.model.params.hxbankpay;

import lombok.Data;

/*
 * 华夏银行 通用配置信息
 *
 * @author system
 * @site https://www.jeequan.com
 * @date 2025/03/20
 */
@Data
public class HxbankpayConfig {

    /** 网关地址 */
    public static String PROD_SERVER_URL = "https://pay.hxb.com.cn";
    public static String SANDBOX_SERVER_URL = "https://paytest.95577.com.cn";

    public static final String CNY = "CNY";
    public static final String DEFAULT_CHARSET = "UTF-8";

    /** 接口版本 */
    public static final String VERSION = "2.0";

    /** 交易码 */
    /** 条码支付被扫 */
    public static final String TXNCODE_BAR_PAY = "OPC103040202000100002500";
    /** 主扫下单 */
    public static final String TXNCODE_QR_PAY = "OPC103040202000100002600";
    /** 微信统一下单 */
    public static final String TXNCODE_WX_UNIFY = "OPC103040202000100002800";
    /** 退款 */
    public static final String TXNCODE_REFUND = "OPC103040202000100002900";
    /** 撤销 */
    public static final String TXNCODE_VOID = "OPC103040202000100003000";
    /** 交易查询 */
    public static final String TXNCODE_QUERY = "OPC103040202000100003100";
    /** 支付宝预下单 */
    public static final String TXNCODE_ALI_PREORDER = "OPC103040202000100003200";
    /** 支付宝订单创建 */
    public static final String TXNCODE_ALI_ORDER = "OPC103040202000100003300";
    /** 数字人民币主扫下单 */
    public static final String TXNCODE_DCEP_QR = "OPC103040202000100004000";
    /** 银联token转换（获取userId） */
    public static final String TXNCODE_UNION_TOKEN_CONVERT = "OPC103040202000100004200";

    /** 返回码 */
    public static final String RESP_CODE_SUCCESS = "000000";
    public static final String RESP_CODE_PROCESSING = "10400";

    /** 支付状态响应码 */
    public static final String STATUS_CODE_SUCCESS = "OO";
    public static final String STATUS_CODE_WAITING = "WI";
    public static final String STATUS_CODE_FAIL = "FL";

    /** 异步通知返回状态 */
    public static final String NOTIFY_STATUS_SUCCESS = "SUCCESS";

}
