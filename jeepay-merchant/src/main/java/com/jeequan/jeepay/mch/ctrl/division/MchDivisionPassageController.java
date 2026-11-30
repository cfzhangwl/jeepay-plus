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
package com.jeequan.jeepay.mch.ctrl.division;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.MchAppService;
import com.jeequan.jeepay.service.impl.MchDivisionPassageService;
import com.jeequan.jeepay.service.impl.PayInterfaceConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 商户分账通道管理
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2024-09-14 14:50
 */
@RestController
@RequestMapping("/api/divisionPassage")
public class MchDivisionPassageController extends CommonCtrl {

	@Autowired private MchDivisionPassageService divisionPassageService;
	@Autowired private MchAppService mchAppService;
	@Autowired private PayInterfaceConfigService payInterfaceConfigService;

	/** list */
	@PreAuthorize("hasAuthority( 'ENT_MCH_APP_DIVISION')")
	@GetMapping
	public ApiRes list() {
		MchDivisionPassage queryObject = getObject(MchDivisionPassage.class);
		queryObject.setMchNo(getCurrentMchNo());
		queryObject.setAppId(getValStringRequired("appId"));
		IPage<MchDivisionPassage> records = divisionPassageService.selectPage(getIPage(true), queryObject);
		return ApiRes.page(records);
	}

	/** detail */
	@PreAuthorize("hasAuthority( 'ENT_MCH_APP_DIVISION' )")
	@GetMapping("/{appId}/{ifCode}")
	public ApiRes detail(@PathVariable("appId") String appId, @PathVariable("ifCode") String ifCode) {
		MchApp mchApp = mchAppService.getById(appId);
		if (mchApp == null || mchApp.getState() != CS.PUB_USABLE || !mchApp.getMchNo().equals(getCurrentMchNo())) {
			throw new BizException("商户应用不存在或不可用");
		}

		return ApiRes.ok(divisionPassageService.selectPassageList(appId, ifCode));
	}

	/** add */
	@PreAuthorize("hasAuthority( 'ENT_MCH_APP_DIVISION' )")
	@PostMapping
	@MethodLog(remark = "修改应用分账配置")
	public ApiRes add() {
		String divisionConfigs = getValStringRequired("divisionConfigs");
		List<MchDivisionPassage> passageList = JSONArray.parseArray(divisionConfigs, MchDivisionPassage.class);
		passageList.forEach(record -> {
			record.setMchNo(getCurrentMchNo());
			// 禁止修改 是否以接口为准
			record.setIsApiFirst(null);

			MchApp mchApp = mchAppService.getById(record.getAppId());
			if (mchApp == null || mchApp.getState() != CS.PUB_USABLE || !mchApp.getMchNo().equals(getCurrentMchNo())) {
				throw new BizException("商户应用不存在或不可用");
			}
		});

		divisionPassageService.saveRecord(passageList, true);
		return ApiRes.ok();
	}

	/** delete */
	@PreAuthorize("hasAuthority( 'ENT_MCH_APP_DIVISION' )")
	@DeleteMapping("/{id}")
	public ApiRes delete(@PathVariable("id") Long id) {
		return ApiRes.ok(divisionPassageService.removeById(id));
	}

	/**
	 * 查询可用的支付接口
	 *
	 * 使用功能项目： 商户应用 -- 分账配置
	 * 已配置支付参数、开启分账的渠道
	 */
	@PreAuthorize("hasAuthority( 'ENT_MCH_APP_DIVISION' )")
	@GetMapping(value="/ifCodes")
	public ApiRes ifCodes() {

		String ifCodeOrName = getValString("ifCodeOrName"); // 搜索条件
		String appId = getValStringRequired("appId"); // 应用appId

		MchApp mchApp = mchAppService.getById(appId);
		if (mchApp == null || !getCurrentMchNo().equals(mchApp.getMchNo())) {
			throw new BizException("应用不存在");
		}

		// 支付接口列表
		LambdaQueryWrapper<PayInterfaceDefine> lambdaQueryWrapper = PayInterfaceDefine.gw();
		lambdaQueryWrapper.eq(PayInterfaceDefine::getState, CS.YES); // 查询可用的支付接口列表
		lambdaQueryWrapper.and(k -> {
			k.and(r -> {
						r.eq(PayInterfaceDefine::getIsSupportDivision, CS.YES)
								.eq(PayInterfaceDefine::getIsOpenDivision, CS.YES);
					})
					.or(r -> {
						r.eq(PayInterfaceDefine::getIsSupportBalanceDivision, CS.YES)
								.eq(PayInterfaceDefine::getIsOpenBalanceDivision, CS.YES);
					});
		});

		MchInfo mchInfo = mchInfoService.getById(mchApp.getMchNo());
		if(mchInfo.getType() == CS.MCH_TYPE_ISVSUB){
			// 特约商户
			lambdaQueryWrapper.eq(PayInterfaceDefine::getIsIsvMode, CS.YES); //支持特约商户模式
		}else{
			// 普通商户
			lambdaQueryWrapper.eq(PayInterfaceDefine::getIsMchMode, CS.YES); //支持普通商户模式
		}

		// 联合查询条件
		if (StringUtils.isNotEmpty(ifCodeOrName)) {
			lambdaQueryWrapper.and(r ->{
				r.like(PayInterfaceDefine::getIfCode, ifCodeOrName).or()
						.like(PayInterfaceDefine::getIfName, ifCodeOrName);
			});
		}

		// 已配置支付参数的渠道
		Set<String> ifCodeSet = payInterfaceConfigService.list(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode, PayInterfaceConfig::getState)
				.eq(PayInterfaceConfig::getInfoId, appId)
				.eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.MCH_APP)
				.eq(PayInterfaceConfig::getState, CS.YES)
		).stream().map(PayInterfaceConfig::getIfCode).collect(Collectors.toSet());
		if (CollUtil.isEmpty(ifCodeSet)) {
			return ApiRes.ok();
		}

		lambdaQueryWrapper.in(PayInterfaceDefine::getIfCode, ifCodeSet);

		lambdaQueryWrapper.orderByDesc(PayInterfaceDefine::getSort);
		lambdaQueryWrapper.orderByAsc(PayInterfaceDefine::getIfCode);
		List<PayInterfaceDefine> list = payInterfaceDefineService.list(lambdaQueryWrapper);

		return ApiRes.ok(list);
	}

}
