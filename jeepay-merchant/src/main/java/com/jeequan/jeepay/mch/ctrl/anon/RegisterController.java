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
import cn.hutool.core.util.ObjectUtil;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.bizcommons.manage.sms.SmsManager;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.utils.InviteCodeUtil;
import com.jeequan.jeepay.db.entity.SysUser;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.MchInfoService;
import com.jeequan.jeepay.service.impl.SysUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedList;
import java.util.List;

/**
 * 商户注册
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2021/12/30 14:59
 */
@RestController
@RequestMapping("/api/anon/register")
public class RegisterController extends CommonCtrl {

	@Autowired private SysUserService sysUserService;
	@Autowired private MchInfoService mchInfoService;
	@Autowired private SmsManager smsManager;

	/** 商户注册接口  **/
	@RequestMapping(value = "/mchRegister", method = RequestMethod.POST)
	@MethodLog(remark = "商户注册")
	public ApiRes retrieve() throws BizException {

		// 商户全称
		String mchName = getValString("mchName");
		// 商户简称
		String mchShortName = getValString("mchShortName");
		// 登录用户名
		String loginUserName = getValString("loginUserName");
		// 联系人姓名
		String contactName = getValString("contactName");
		// 手机号, 已做base64处理
		String phone = Base64.decodeStr(getValStringRequired("phone"));
		// 验证码,  已做base64处理
		String code = Base64.decodeStr(getValStringRequired("code"));
		// 确认密码 confirmPassword,  已做base64处理
		String confirmPwd = Base64.decodeStr(getValString("confirmPwd"));
		// 商户类型 特约商户、普通商户
//		Byte mchType = getValByteRequired("mchType");
		// 邀请码
		String inviteCode = getValString("inviteCode");

		// 验证短信验证码
		smsManager.checkSmsVercodeThrowBizEx(phone, code, CS.SMS_TYPE_API_ENUM.TYPE_REGISTER);
		// 注册信息为空时查询用户信息
		if (StringUtils.isAllEmpty(mchName, mchShortName, loginUserName)) {
			// 校验用户
			List<SysUser> userList = sysUserService.list(SysUser.gw()
					.eq(SysUser::getTelphone, phone)
					.eq(SysUser::getSysType, CS.SYS_ROLE_TYPE.MCH)
					.orderByDesc(SysUser::getCreatedAt)
			);
			JSONObject result = getResultUserList(userList, true);
			if (result != null) {
				return ApiRes.ok(result);
			}else {
				return ApiRes.ok();
			}
		}else if (StringUtils.isAnyEmpty(mchName, mchShortName, loginUserName, contactName, confirmPwd)) {
			throw new BizException("注册资料不完整，请检查后重试");
		}
		// 注册商户信息 *默认注册为特约商户
		mchInfoService.mchRegister(mchName, mchShortName, loginUserName, contactName, phone, confirmPwd, CS.MCH_TYPE_ISVSUB, inviteCode);

		return ApiRes.ok();
	}

	/** 处理邀请码  **/
	@RequestMapping(value = "/inviteCode", method = RequestMethod.POST)
	public ApiRes inviteCode() throws BizException {
		List<SysUser> sysUserList = sysUserService.list();
		List<SysUser> updateList = new LinkedList<>();

		for (SysUser sysUser : sysUserList) {
			SysUser update = new SysUser();
			update.setSysUserId(sysUser.getSysUserId());
			update.setInviteCode(InviteCodeUtil.idToCode(sysUser.getSysUserId()));

			updateList.add(update);
		}

		sysUserService.updateBatchById(updateList);

		return ApiRes.ok();
	}

	/** 登录名校验  **/
	@RequestMapping(value = "/checkLoginUserName", method = RequestMethod.POST)
	public ApiRes checkLoginUserName() throws BizException {
		String loginUserName = getValStringRequired("loginUserName");
		List<SysUser> dbUserList = sysUserService.list(SysUser.gw()
				.eq(SysUser::getLoginUsername, loginUserName)
				.eq(SysUser::getSysType, CS.SYS_ROLE_TYPE.MCH)
		);

		JSONObject result = new JSONObject();
		result.put("isUsed", false);
		if (CollectionUtil.isNotEmpty(dbUserList)) {
			result.put("isUsed", true);
			return ApiRes.ok(result);
		}
		return ApiRes.ok(result);
	}

	/**
	 * 校验是否允许发展下级
	 **/
	@RequestMapping(value = "/checkSuperiorAgent/{inviteCode}", method = RequestMethod.GET)
	public ApiRes checkSuperiorAgent(@PathVariable("inviteCode") String inviteCode) {
		SysUser sysUser = sysUserService.getById(InviteCodeUtil.codeToId(inviteCode));
		if (ObjectUtil.isEmpty(sysUser)) {
			throw new BizException("邀请码错误");
		}
		//属于平台
		if ("PLATFORM".equals(sysUser.getSysType())) {
			return ApiRes.ok(true);
		}

		boolean result = mchInfoService.checkSuperiorUser(sysUser);
		return ApiRes.ok(result);
	}
}
