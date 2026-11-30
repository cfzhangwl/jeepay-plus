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
package com.jeequan.jeepay.core.model.params.cloudpay;

/**
 * @author yangjun
 * @version CloudpayConfig.java, v 0.1 2022-09-27 21:14 yangjun
 */
public class CloudpayConfig {

    /**
     * 重复核销-标识
     */
    public static final String ERROR_VERIFY = "USED_REDEEM_CODE";

    /**
     * 网关成功code
     */
    public static final String GW_CODE_SUCCESS = "10000";

    /**
     * 系统未知异常（下层功能域调用失败） 需要轮询
     */
    public static final String GW_CODE_QUERY = "20000";

    /**
     * 业务结果：01 查询成功
     */
    public static final String RESULT_CODE_SUCCESS = "01";
    /**
     * 业务结果：02 查询失败
     */
    public static final String RESULT_CODE_FAIL = "02";
    /**
     * 01成功
     */
    public static final String PAY_SUCCESS = "01";
    /**
     * 02失败
     */
    public static final String PAY_FAIL = "02";
    /**
     * 03支付中
     */
    public static final String PAY_ING = "03";
    /**
     * 99该条码暂不支持支付类型自动匹配
     */
    public static final String PAY_ERROR = "99";

    /**
     * 订单状态
     */
    public static final String ORDER_SUCCESS = "ORDER_SUCCESS";
    public static final String ORDER_CLOSED = "ORDER_CLOSED";
    public static final String WAIT_PAY = "WAIT_PAY";
    /**
     * 退款订单状态
     * REFUND_INIT：退款中
     * REFUND_SUCCESS：退款成功
     * REFUND_FAIL：退款失败
     */
    public static final String ORDER_REFUND_SUCCESS = "REFUND_SUCCESS";
    public static final String ORDER_REFUND_FAIL = "REFUND_FAIL";
    public static final String ORDER_REFUND_REFUNDING = "REFUND_INIT";
    /**
     * 云支付请求地址
     */
    public static String PROD_SERVER_URL = "https://cloudpaygw.alipay-eco.com/";   // 正式环境
    public static String SANDBOX_SERVER_URL = "https://pre-cloudpaygw.alipay-eco.com/";  // 预开发环境
}