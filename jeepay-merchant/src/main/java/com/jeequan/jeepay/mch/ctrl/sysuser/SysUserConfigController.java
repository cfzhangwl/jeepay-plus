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
package com.jeequan.jeepay.mch.ctrl.sysuser;

import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.SysUser;
import com.jeequan.jeepay.db.entity.SysUserConfig;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.SysUserConfigService;
import com.jeequan.jeepay.service.impl.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户配置
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2024/1/17 14:26
 */
@RestController
@RequestMapping("/api/sysUsers/config")
public class SysUserConfigController extends CommonCtrl {

	@Autowired SysUserConfigService sysUserConfigService;
	@Autowired SysUserService sysUserService;

	/** update */
	@RequestMapping(value="/currentConfigs", method = RequestMethod.PUT)
	@MethodLog(remark = "更新当前用户配置")
	public ApiRes updateCurrentConfigs() {

		SysUserConfig userConfig = getObject(SysUserConfig.class);
		userConfig.setConfigKey(userConfig.getConfigKey());
		userConfig.setSysType(CS.SYS_ROLE_TYPE.MCH);
		userConfig.setSysUserId(getCurrentUser().getSysUserId());
		userConfig.setBelongInfoId(getCurrentUser().getSysUser().getBelongInfoId());

		int count = sysUserConfigService.saveOrUpdateConfig(userConfig);
		if(count <= 0) {
			return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
		}
		return ApiRes.ok();
	}

	/** update */
	@RequestMapping(value="/{sysUserId}", method = RequestMethod.PUT)
	@MethodLog(remark = "更新用户配置")
	public ApiRes update(@PathVariable("sysUserId") Long sysUserId) {

		// 校验是否存在、是否属于当前商户
		SysUser sysUser = sysUserService.getById(sysUserId);
		if (sysUser == null || !getCurrentMchNo().equals(sysUser.getBelongInfoId())) {
			return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
		}

		SysUserConfig userConfig = getObject(SysUserConfig.class);
		userConfig.setConfigKey(userConfig.getConfigKey());
		userConfig.setSysType(CS.SYS_ROLE_TYPE.MCH);
		userConfig.setSysUserId(sysUserId);
		userConfig.setBelongInfoId(getCurrentMchNo());

		int count = sysUserConfigService.saveOrUpdateConfig(userConfig);
		if(count <= 0) {
			return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
		}
		return ApiRes.ok();
	}

	@GetMapping("/{sysUserId}")
	public ApiRes get(@PathVariable("sysUserId") Long sysUserId) {

		String configKey = getValStringRequired("configKey");
		// 校验是否存在、是否属于当前商户
		SysUser sysUser = sysUserService.getById(sysUserId);
		if (sysUser == null || !getCurrentMchNo().equals(sysUser.getBelongInfoId())) {
			return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
		}

		SysUserConfig userConfig = sysUserConfigService.getOne(
				SysUserConfig.gw()
						.eq(SysUserConfig::getSysUserId, sysUserId)
						.eq(SysUserConfig::getConfigKey, configKey)
						.eq(SysUserConfig::getSysType, CS.SYS_ROLE_TYPE.MCH)
						.eq(SysUserConfig::getBelongInfoId, getCurrentMchNo())
		);

		return ApiRes.ok(userConfig);
	}
}
