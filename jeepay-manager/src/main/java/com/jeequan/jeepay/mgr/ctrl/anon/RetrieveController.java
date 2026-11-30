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
package com.jeequan.jeepay.mgr.ctrl.anon;

import cn.hutool.core.codec.Base64;
import com.jeequan.jeepay.bizcommons.manage.sms.SmsManager;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.SysUser;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.SysConfigService;
import com.jeequan.jeepay.service.impl.SysUserAuthService;
import com.jeequan.jeepay.service.impl.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/*
* 登录密码接口
*
* @author xiaoyu
* @site https://www.jeequan.com
* @date 2021/6/8 17:09
*/
@RestController
@RequestMapping("/api/anon/cipher")
public class RetrieveController extends CommonCtrl {

	@Autowired private SysUserService sysUserService;
	@Autowired private SysUserAuthService sysUserAuthService;
	@Autowired private SysConfigService sysConfigService;
	@Autowired private SmsManager smsManager;

	/** 密码找回接口  **/
	@RequestMapping(value = "/retrieve", method = RequestMethod.POST)
	@MethodLog(remark = "密码找回")
	public ApiRes retrieve() throws BizException {

		// 手机号, 已做base64处理
		String phone = Base64.decodeStr(getValStringRequired("phone"));
		// 验证码,  已做base64处理
		String code = Base64.decodeStr(getValStringRequired("code"));
		//新密码 password,  已做base64处理
        String newPwd = Base64.decodeStr(getValStringRequired("newPwd"));

		// 验证手机号
		smsManager.checkSmsVercodeThrowBizEx(phone, code, CS.SMS_TYPE_API_ENUM.TYPE_RETRIEVE);

		SysUser dbUser = sysUserService.getOne(SysUser.gw().eq(SysUser::getTelphone, phone).eq(SysUser::getSysType, CS.SYS_ROLE_TYPE.PLATFORM));
		if (dbUser == null) {
			throw new BizException("用户不存在");
		}
		// 更新用户登录密码
		sysUserAuthService.resetAuthInfo(dbUser.getSysUserId(), null, null, true, newPwd, CS.SYS_ROLE_TYPE.PLATFORM);
		// TODO mq更新用户密码

		return ApiRes.ok();
	}


	/** 发送短信验证码  **/
	@RequestMapping(value = "/smsCode", method = RequestMethod.POST)
	public ApiRes smsCode() throws BizException {

		// 验证参数 手机号, 已做base64处理
		String phone = getValStringRequired("phone");

		SysUser dbUser = sysUserService.getOne(SysUser.gw().eq(SysUser::getTelphone, phone).eq(SysUser::getSysType, CS.SYS_ROLE_TYPE.PLATFORM));
		if (dbUser == null) {
			throw new BizException("用户不存在");
		}

		smsManager.sendSmsVercodeBycaptcha(phone, CS.SMS_TYPE_API_ENUM.TYPE_RETRIEVE, getValStringRequired("captcheCheckData"));

		return ApiRes.ok();
	}

	/** 获取密码校验规则正则  **/
	@RequestMapping(value = "/pwdRulesRegexp", method = RequestMethod.GET)
	public ApiRes getPwdRulesRegexp() throws BizException {
		return ApiRes.ok(sysConfigService.getDBSecurityConfig().getPasswordRegexp());
	}

}
