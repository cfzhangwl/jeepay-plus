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
package com.jeequan.jeepay.core.model.params.hmpay;

import lombok.Data;

/**
 * 杉德[河马] 通用配置信息
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2021/12/22 17:20
 */
@Data
public class HmpayConfig {

    /** 成功 **/
    public static String SUCCESS = "SUCCESS";
    /** 失败 **/
    public static String FAILED = "FAILED";
    /** 等待支付 **/
    public static String WAITING_PAYMENT = "WAITING_PAYMENT";
    /** 关闭失败 **/
    public static String CLOSE_FAILED = "CLOSE_FAILED";
    /** 关闭成功 **/
    public static String CLOSE_SUCCESS = "CLOSE_SUCCESS";
    /** 退款成功 **/
    public static String REFUND_SUCCESS = "REFUND_SUCCESS";
    /** 退款失败 **/
    public static String REFUND_FAILED = "REFUND_FAILED";


    /** 测试环境、正式环境交易请求地址 **/
    public static String SANDBOX_HM_PAY_HOST = "http://star.sandgate.cn/gateway/api";
    public static String PROD_HM_PAY_HOST = "https://hmpay.sandpay.com.cn/gateway/api";

    /** 测试环境、正式环境商户报备请求地址 **/
    public static String SANDBOX_HM_APPLY_HOST = "https://star.sandgate.cn/agent-api/api";
    public static String PROD_HM_APPLY_HOST = "https://hmpay.sandpay.com.cn/agent-api/api";

}
