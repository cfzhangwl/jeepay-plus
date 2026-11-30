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
package com.jeequan.jeepay.thirdparty.model;

import lombok.Data;

import java.util.HashMap;
import java.util.Map;

/*
 * Isv支付参数信息 放置到内存， 避免多次查询操作
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2021/6/8 17:28
 */
@Data
public class IsvConfigBy3rdContext extends com.jeequan.jeepay.core.model.context.IsvConfigContext {

    /** 缓存 缓存支付宝client 对象 ( 支付相关 )  k-v: alipay(或者apipay_1), AlipayClientWrapper  **/
    private Map<String, AlipayClientWrapper> alipayClientWrapperByPayClientMap = new HashMap<>();
    /** 缓存直付通client 对象, 同上 **/
    private Map<String, ZftpayClientWrapper> zftpayClientWrapperByPayClientMap = new HashMap<>();
    /** 缓存 wxServiceWrapper 对象, 同上 **/
    private Map<String, WxServiceWrapper> wxServiceWrapperByPayClientMap = new HashMap<>();

    /** 缓存 缓存支付宝client 对象 ( 其他oauth2配置项 )  k-v: v1313_LIST_202201010101, AlipayClientWrapper  **/
    private Map<String, AlipayClientWrapper> alipayClientWrapperByOauth2diyMap = new HashMap<>();

    /** 缓存 wxServiceWrapper 对象( 其他oauth2配置项 )  **/
    private Map<String, WxServiceWrapper> wxServiceWrapperByOauth2diyMap = new HashMap<>();

}
