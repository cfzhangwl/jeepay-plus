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
package com.jeequan.jeepay.core.interfaces;

import com.jeequan.jeepay.core.entity.MchApp;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.oauth2.Oauth2Params;
import com.jeequan.jeepay.core.model.params.IsvParams;
import com.jeequan.jeepay.core.model.params.IsvsubMchParams;
import com.jeequan.jeepay.core.model.params.NormalMchParams;

/*
* 接口：  配置信息查询服务 （兼容 缓存 和 直接查询方式）
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/11/18 14:41
*/
public interface IConfigContextQueryService {

    public MchApp queryMchApp(String mchNo, String mchAppId);

    public MchAppConfigContext queryMchInfoAndAppInfo(String mchAppId);

    public MchAppConfigContext queryMchInfoAndAppInfo(String mchNo, String mchAppId);

    public NormalMchParams queryNormalMchParams(String mchNo, String mchAppId, String ifCode);

    public IsvsubMchParams queryIsvsubMchParams(String mchNo, String mchAppId, String ifCode);

    public IsvParams queryIsvParams(String isvNo, String ifCode);

    public Oauth2Params queryIsvOauth2Params(String isvNo, String ifCode);

    public Oauth2Params queryNormalOauth2Params(String mchNo, String mchAppId, String ifCode);

    public <T> T queryOauth2Params(String infoType, String infoId, String ifCode, Class<T> cls);

    public String queryWayCodeByPageType(String currentPageType);

    public String queryAgentOrIsvSelectOauth2InfoId(String agentNo, String isvNo, String ifCode);

    public String[] queryChannelMchNo(MchAppConfigContext mchAppConfigContext, String ifCode);
}
