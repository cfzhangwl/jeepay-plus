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

import cn.hutool.core.collection.CollectionUtil;
import com.jeequan.jeepay.bizcommons.manage.sms.SmsManager;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.SysUser;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.SysConfigService;
import com.jeequan.jeepay.service.impl.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/*
* 短信验证
*
* @author xiaoyu
* @site https://www.jeequan.com
* @date 2021/6/8 17:09
*/
@RestController
@RequestMapping("/api/anon/sms")
public class SmsCodeController extends CommonCtrl {

	@Autowired private SysUserService sysUserService;
	@Autowired private SysConfigService sysConfigService;
	@Autowired private SmsManager smsManager;

	/** 发送短信验证码  **/
	@RequestMapping(value = "/code", method = RequestMethod.POST)
	public ApiRes code() throws BizException {
		// 验证参数 手机号, 已做base64处理
		String phone = getValStringRequired("phone");
		String smsType = getValStringRequired("smsType");

		// 校验用户
		checkUser(phone, smsType);

		smsManager.sendSmsVercodeBycaptcha(phone, smsType, getValStringRequired("captcheCheckData"));
		return ApiRes.ok();
	}

	/**
	 * @author: xiaoyu
	 * @date: 2022/1/14 9:01
	 * @describe: 校验用户是否存在
	 */
	private void checkUser(String phone, String smsType) {
		List<SysUser> userList = sysUserService.list(SysUser.gw().eq(SysUser::getTelphone, phone).eq(SysUser::getSysType, CS.SYS_ROLE_TYPE.MCH));
		if (CS.SMS_TYPE_API_ENUM.TYPE_REGISTER.equals(smsType)) {

		} else {
			if (CollectionUtil.isEmpty(userList)) {
				throw new BizException("用户不存在");
			}
		}

	}
}
