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
package com.jeequan.jeepay.mch.ctrl.anon;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.DBOEMConfig;
import com.jeequan.jeepay.core.service.ISysConfigService;
import com.jeequan.jeepay.core.utils.JsonKit;
import com.jeequan.jeepay.db.entity.SysAdvertConfig;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.SysAdvertConfigService;
import com.jeequan.jeepay.service.impl.SysConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
* 网站信息ctrl
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/2/14 20:56
*/
@RestController
@RequestMapping("/api/anon/siteInfos")
public class SiteInfoController extends CommonCtrl {

	@Autowired private ISysConfigService sysConfigService;
	@Autowired private SysAdvertConfigService advertConfigService;

	@GetMapping(value = "")
	public ApiRes getSiteInfos() throws BizException {

		// 是否查询配置信息（兼容历史接口）
		Byte queryConfig = getValByteDefault("queryConfig", CS.NO);

		DBOEMConfig dboemConfig = sysConfigService.getOemConfig();
		if(queryConfig == CS.YES){

			JSONObject result = new JSONObject();
			result.put("siteInfo", dboemConfig);
			result.put("sysConfig", JsonKit.newJson("httpMsgIsEncrypt", SysConfigService.HTTP_MSG_IS_ENCRYPT));

			// 登录页背景为轮播时获取轮播配置
			if (dboemConfig.getMch().getLoginBgType() != null && dboemConfig.getMch().getLoginBgType() == CS.YES) {
				SysAdvertConfig advertConfig = advertConfigService.getById(dboemConfig.getMch().getLoginBgId());
				if (advertConfig != null && StringUtils.isNotEmpty(advertConfig.getAppContent())) {
					dboemConfig.getMch().setBannerConfig(advertConfig.getAppContent());
					// 复写配置
					result.put("siteInfo", dboemConfig);
				}
			}
			return ApiRes.ok(result);
		}

		return ApiRes.ok(dboemConfig);
	}

}
