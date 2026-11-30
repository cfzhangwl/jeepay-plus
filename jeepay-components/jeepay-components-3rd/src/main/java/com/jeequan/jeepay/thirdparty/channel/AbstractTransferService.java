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
package com.jeequan.jeepay.thirdparty.channel;


import com.jeequan.jeepay.core.interfaces.paychannel.ITransferService;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.service.impl.SysConfigService;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.beans.factory.annotation.Autowired;

/*
* 支付接口抽象类
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/6/8 17:18
*/
public abstract class AbstractTransferService implements ITransferService {

    @Autowired protected SysConfigService sysConfigService;

    protected String getPaySiteUrl() {
        return sysConfigService.getDBApplicationConfig().getPaySiteUrl();
    }

    protected String getNotifyUrl(){
        return getPaySiteUrl() + "/api/transfer/notify/" + getIfCode();
    }

    protected String getNotifyUrl(String payOrderId){
        return getPaySiteUrl() + "/api/transfer/notify/" + getIfCode() + "/" + payOrderId;
    }

    @Override
    public MutablePair<String, Long> queryBalanceAmount(MchAppConfigContext mchAppConfigContext, String ifCode) {
        return MutablePair.of(null, null);
    }

}
