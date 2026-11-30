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

import com.anji.captcha.model.vo.CaptchaVO;
import com.anji.captcha.service.CaptchaService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/***
* 人机交互验证码
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2023/11/22 15:45
*/
@RestController
@RequestMapping("/api/anon/captcha")
public class CaptchaController extends CommonCtrl {

	@Autowired
	private CaptchaService captchaService;

	@PostMapping("/get")
	public ApiRes get() {
		CaptchaVO data = getObject(CaptchaVO.class);
		data.setBrowserInfo(getRemoteBrowerInfo());
		return ApiRes.ok(captchaService.get(data));
	}

	@PostMapping("/check")
	public ApiRes check() {
		CaptchaVO data = getObject(CaptchaVO.class);
		data.setBrowserInfo(getRemoteBrowerInfo());
		return ApiRes.ok(captchaService.check(data));
	}

	private String getRemoteBrowerInfo() {
		String ip = getIp();
		String ua = request.getHeader("user-agent");
		if (StringUtils.isNotBlank(ip)) {
			return ip + ua;
		}
		return request.getRemoteAddr() + ua;
	}
}
