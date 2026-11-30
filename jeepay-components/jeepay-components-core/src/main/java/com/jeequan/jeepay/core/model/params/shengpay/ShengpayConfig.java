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
package com.jeequan.jeepay.core.model.params.shengpay;

import lombok.Data;

/*
 * 盛付通 通用配置信息
 *
 * @author pangxiaoyu
 * @site https://www.jeequan.com
 * @date 2021/6/8 18:02
 */
@Data
public class ShengpayConfig {

    /** 网关地址 */
    public static String PROD_SERVER_URL = "http://mchapi.shengpay.com";
    public static String SANDBOX_SERVER_URL = "http://mchapitest.shengpay.com";

    /** 智能pos  网关地址 */
    public static String AUTO_POS_PROD_SERVER_URL = "https://terminalflexiblelink.shengpay.com";
    public static String AUTO_POS_SANDBOX_SERVER_URL = "https://terminalflexiblelinktest.shengpay.com";

    /** 商户营销服务地址 */
    public static String MERCHANT_MARKETING_TEST_URL = "https://mchapitest.shengpay.com";//测试
    public static String MERCHANT_MARKETING_PRODUCT_URL = "https://mchapi.shengpay.com";//生产

    public static final String CNY ="CNY";
    public static final String DEFAULT_CHARSET = "UTF-8";

    /** 创建 */
    public static String PAY_INIT = "PAY_INIT";
    /** 支付中 */
    public static String PAY_ING = "PAY_ING";
    /** 支付成功 */
    public static String PAY_SUCCESS = "PAY_SUCCESS";
    /** 支付失败 */
    public static String PAY_FAIL = "PAY_FAIL";
    /** 返回成功状态 */
    public static String RETURN_SUCCESS = "SUCCESS";
    /** 返回失败状态 */
    public static String RETURN_FAIL = "FAIL";
    /** 部分退款中 */
    public static String REFUND_PART_ING = "REFUND_PART_ING";
    public static String REFUND_PART_SUCCESS = "REFUND_PART_SUCCESS";
    /** 退款中 */
    public static String REFUND_ING = "REFUND_ING";
    /** 退款成功 */
    public static String REFUND_SUCCESS = "REFUND_SUCCESS";
    /** 退款失败 */
    public static String REFUND_FAIL = "REFUND_FAIL";
    /** 已取消 */
    public static String CLOSED = "CLOSED";

    /** 智能POS通知  支付中 */
    public static String POS_PAY_ING = "ING";
    /** 智能POS通知  支付成功 */
    public static String POS_PAY_SUCCESS = "SUCCESS";
    /** 智能POS通知  支付失败 */
    public static String POS_PAY_FAIL = "FAIL";

    /** 分账状态 **/
    public static String DIVISION_SUCCESS = "SUCCESS";
    public static String DIVISION_FAIL = "FAIL";

}
