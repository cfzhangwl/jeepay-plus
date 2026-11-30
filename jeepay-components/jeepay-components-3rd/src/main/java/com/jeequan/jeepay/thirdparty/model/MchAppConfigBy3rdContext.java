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
* 商户应用支付参数信息
* 放置到内存， 避免多次查询操作
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/6/8 17:29
*/
@Data
public class MchAppConfigBy3rdContext extends com.jeequan.jeepay.core.model.context.MchAppConfigContext {

    /** 缓存 缓存支付宝client 对象 ( 支付相关 )  k-v: alipay(或者alipay_1), AlipayClientWrapper  **/
    private Map<String, AlipayClientWrapper> alipayClientWrapperByPayClientMap = new HashMap<>();
    /** 缓存wxclient 对象, 同上 **/
    private Map<String, WxServiceWrapper> wxServiceWrapperByPayClientMap = new HashMap<>();
    /** 缓存 PaypalWrapper 对象, 同上 **/
    private Map<String, PaypalWrapper> paypalWrapperByPayClientMap = new HashMap<>();



    public AlipayClientWrapper getAlipayClientWrapper(String ifCode){
        return isIsvsubMch() ? ((IsvConfigBy3rdContext)isvConfigContext).getAlipayClientWrapperByPayClientMap().get(ifCode): alipayClientWrapperByPayClientMap.get(ifCode);
    }

    public WxServiceWrapper getWxServiceWrapper(String ifCode){
        return isIsvsubMch() ? ((IsvConfigBy3rdContext)isvConfigContext).getWxServiceWrapperByPayClientMap().get(ifCode): wxServiceWrapperByPayClientMap.get(ifCode);
    }

    public PaypalWrapper getPaypalWrapper(String ifCode){
        return paypalWrapperByPayClientMap.get(ifCode);
    }

}
