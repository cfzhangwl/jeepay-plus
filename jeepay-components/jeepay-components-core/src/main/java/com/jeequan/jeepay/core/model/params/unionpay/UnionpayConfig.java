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
package com.jeequan.jeepay.core.model.params.unionpay;

import com.jeequan.jeepay.core.constants.CS;
import lombok.Data;

/*
 * 银联支付， 通用配置信息
 *
 * @author jmdhappy
 * @site https://www.jeequan.com
 * @date 2021/12/1 10:32
 */
@Data
public class UnionpayConfig{

    /** 网关地址 */
    public static String PROD_SERVER_URL = "https://gateway.95516.com";
    public static String SANDBOX_SERVER_URL = "https://gateway.test.95516.com";

    /** 默认配置的是UTF-8 */
    public static String ENCODING = "UTF-8";

    /** 版本号 固定值 5.1.0 */
    public static String VERSION = "5.1.0";

    /** 签名方法 非对称签名： 01（表示采用RSA签名） HASH表示散列算法 11：支持散列方式验证SHA-256 12：支持散列方式验证SM3 */
    public static String SIGN_METHOD = "01";

    public static String getServerUrl(Byte sandbox) {
        return sandbox == CS.YES ? SANDBOX_SERVER_URL : PROD_SERVER_URL;
    }

}
