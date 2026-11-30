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
package com.jeequan.jeepay.core.model.division;

import lombok.Data;

/**
 * 分账开通过程  记录的全部响应信息
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2025/01/15 10:46
 */
@Data
public class DivisionOpenRes {

    public static String STATE_WAIT_AUDIT = "WAIT_AUDIT"; // 待审核
    public static String STATE_SIGN = "SIGN"; // 待签约
    public static String STATE_SIGN_FINISH = "SIGN_FINISH"; // 已签约
    public static String STATE_SIGN_FAILED = "SIGN_FAILED"; // 签约失败
    public static String STATE_BIND_ING = "BIND_ING"; // 绑定中
    public static String STATE_BIND_FAILED = "BIND_FAILED"; // 绑定失败
    public static String STATE_BIND_SUCCESS = "BIND_SUCCESS"; // 绑定成功
    public static String STATE_COMPLEMENT = "COMPLEMENT"; // 补充资料

    /** 渠道商户号 */
    private String mchNo;

    /** 渠道状态   **/
    private String state;

    /** 签约链接   **/
    private String signUrl;

    /** 补充资料链接   **/
    private String complementUrl;

}
