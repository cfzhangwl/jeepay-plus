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

import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.bizcommons.manage.sms.SmsManager;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.SysUser;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.SysConfigService;
import com.jeequan.jeepay.service.impl.SysUserAuthService;
import com.jeequan.jeepay.service.impl.SysUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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
		// 新密码 password,  已做base64处理
        String newPwd = Base64.decodeStr(getValString("newPwd"));
		// 用户ID,  已做base64处理
		String userId = getValString("userId");

        // 验证手机号
		smsManager.checkSmsVercodeThrowBizEx(phone, code, CS.SMS_TYPE_API_ENUM.TYPE_RETRIEVE);

		// 校验当前是否为手机号登录(当前判断为纯数字)，若手机号登录是否已存在多用户，已存在多用户返回已有用户信息
		List<SysUser> userList = sysUserService.list(SysUser.gw()
				.eq(SysUser::getTelphone, phone)
				.eq(SysUser::getSysType, CS.SYS_ROLE_TYPE.MCH)
				.orderByDesc(SysUser::getCreatedAt)
		);

		if (CollectionUtil.isEmpty(userList)) {
			throw new BizException("用户不存在");
		}

		Long loginUserId = null;
		if (userList.size() > 1 && StringUtils.isEmpty(userId)) {
			JSONObject result = getResultUserList(userList, false);
			if (result != null) {
				return ApiRes.ok(result);
			}else {
				return ApiRes.ok();
			}
		}else if (StringUtils.isNotEmpty(userId)){
			loginUserId = Long.valueOf(Base64.decodeStr(userId));
		}else {
			loginUserId = userList.get(0).getSysUserId();
		}

		if (StringUtils.isNotEmpty(newPwd)) {
			// 更新用户登录密码
			sysUserAuthService.resetAuthInfo(loginUserId, null, null, true, newPwd, CS.SYS_ROLE_TYPE.MCH);
			// TODO mq更新用户密码
		}

		return ApiRes.ok();
	}

	/** 获取密码校验规则正则  **/
	@RequestMapping(value = "/pwdRulesRegexp", method = RequestMethod.GET)
	public ApiRes getPwdRulesRegexp() throws BizException {
		return ApiRes.ok(sysConfigService.getDBSecurityConfig().getPasswordRegexp());
	}

}
