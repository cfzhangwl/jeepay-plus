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
package com.jeequan.jeepay.mgr.ctrl.division;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.mchconfig.MchDivisionConfig;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.db.entity.DivisionReceiver;
import com.jeequan.jeepay.db.entity.DivisionTemplate;
import com.jeequan.jeepay.db.entity.DivisionTemplateReceiverRela;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.DivisionReceiverService;
import com.jeequan.jeepay.service.impl.DivisionTemplateReceiverRelaService;
import com.jeequan.jeepay.service.impl.DivisionTemplateService;
import com.jeequan.jeepay.service.impl.MchConfigService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 分账模板管理
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2024-09-14 14:50
 */
@RestController
@RequestMapping("api/divisionTemplate")
public class DivisionTemplateController extends CommonCtrl {

	@Autowired private DivisionTemplateService divisionTemplateService;
	@Autowired private DivisionReceiverService divisionReceiverService;
	@Autowired private DivisionTemplateReceiverRelaService receiverRelaService;
	@Autowired private MchConfigService mchConfigService;

	/** list */
	@PreAuthorize("hasAuthority( 'ENT_DIVISION_TEMPLATE_LIST')")
	@GetMapping
	public ApiRes list() {
		DivisionTemplate queryObject = getObject(DivisionTemplate.class);

		// 扩展员仅查询自己的数据
		if(getCurrentUser().isEpUser()){
			queryObject.addExt("queryEpUserMchList", getCurrentUser().getSysUserId());
		}

		IPage<DivisionTemplate> records = divisionTemplateService.selectPage(getIPage(true), queryObject);
		// 商户名称存入
		setMchName(records.getRecords());
		setIfName(records.getRecords());

		return ApiRes.page(records);
	}

	/** detail */
	@PreAuthorize("hasAuthority( 'ENT_DIVISION_TEMPLATE_VIEW' )")
	@GetMapping("/{recordId}")
	public ApiRes detail(@PathVariable("recordId") Long recordId) {
		DivisionTemplate record = divisionTemplateService
				.getOne(DivisionTemplate.gw()
						.eq(DivisionTemplate::getTemplateId, recordId));
		if (record == null) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }

		// 模板的自动分账配置，使用商户默认规则时，返回商户分账配置
		if (StringUtils.isNotBlank(record.getAutoDivisionRules())) {
			MchDivisionConfig.AutoDivisionRule templateRule = JSON.parseObject(record.getAutoDivisionRules(), MchDivisionConfig.AutoDivisionRule.class);
			// 使用商户默认规则
			if (!MchDivisionConfig.USE_TEMPLATE_DIVISION_CONFIG_CUSTOM.equals(templateRule.getUseTemplateDivisionConfig())) {
				MchDivisionConfig mchDivisionConfig = mchConfigService.queryMchDivisionConfigByDefault(record.getMchNo());

				BeanUtil.copyProperties(mchDivisionConfig.getAutoDivisionRules(), templateRule, CopyOptions.create().ignoreNullValue());

				record.setAutoDivisionRules(JSON.toJSONString(templateRule));
			}
		}

		// 绑定的接收方列表
		List<DivisionTemplateReceiverRela> receiverRelaList = receiverRelaService.list(DivisionTemplateReceiverRela.gw()
				.eq(DivisionTemplateReceiverRela::getTemplateId, record.getTemplateId())
		);

		Map<Long, DivisionReceiver> receiveMap = new HashMap<>();
		if (CollUtil.isNotEmpty(receiverRelaList)) {
			Set<Long> receiverIdSet = receiverRelaList.stream().map(DivisionTemplateReceiverRela::getReceiverId).collect(Collectors.toSet());
			List<DivisionReceiver> list = divisionReceiverService.list(DivisionReceiver.gw().in(DivisionReceiver::getReceiverId, receiverIdSet));

			for (DivisionReceiver divisionReceiver : list) {
				receiveMap.put(divisionReceiver.getReceiverId(), divisionReceiver);
			}

			for (DivisionTemplateReceiverRela rela : receiverRelaList) {
				DivisionReceiver divisionReceiver = receiveMap.get(rela.getReceiverId());
				if (divisionReceiver != null) {
					rela.setState(divisionReceiver.getState());
					rela.setAccName(divisionReceiver.getAccName());
					rela.setAccNo(divisionReceiver.getAccNo());
					rela.setChannelAccnoScene(divisionReceiver.getChannelAccnoScene());
				}

				if (DivisionTemplateReceiverRela.DIVISION_TYPE_RATE.equals(rela.getDivisionType())) {
					rela.setDivisionProfit(new BigDecimal(rela.getDivisionProfit()).multiply(new BigDecimal(100)).toPlainString());
				}else if (DivisionTemplateReceiverRela.DIVISION_TYPE_FIX.equals(rela.getDivisionType())) {
					rela.setDivisionProfit(AmountUtil.convertCent2Dollar(rela.getDivisionProfit()));
				}
			}
			record.addExt("templateReceiverRelas", JSONArray.toJSONString(receiverRelaList));
		}

		return ApiRes.ok(record);
	}

	/** 新增模板的可选渠道 */
	@PreAuthorize("hasAuthority( 'ENT_DIVISION_TEMPLATE_LIST')")
	@GetMapping("/channelList")
	public ApiRes channelList() {
		List<DivisionReceiver> divisionReceiverList = divisionReceiverService.list(DivisionReceiver.gw()
				.select(DivisionReceiver::getIfCode)
				.eq(DivisionReceiver::getMchNo, getValStringRequired("mchNo"))
				.eq(DivisionReceiver::getState, CS.YES)
				.groupBy(DivisionReceiver::getIfCode)
		);
		setIfName(divisionReceiverList);

		return ApiRes.ok(divisionReceiverList);
	}

	/** add */
	@PreAuthorize("hasAuthority( 'ENT_DIVISION_TEMPLATE_ADD' )")
	@PostMapping
	@MethodLog(remark = "新增分账模板")
	public ApiRes add() {
		DivisionTemplate record = getObject(DivisionTemplate.class);
		record.setCreatedUid(getCurrentUser().getSysUser().getSysUserId());
		record.setCreatedBy(getCurrentUser().getSysUser().getRealname());
		divisionTemplateService.addRecord(record, getValStringRequired("templateReceiverRelas"));
		return ApiRes.ok();
	}

	/** update */
	@PreAuthorize("hasAuthority( 'ENT_DIVISION_TEMPLATE_EDIT' )")
	@PutMapping("/{recordId}")
	@MethodLog(remark = "更新分账模板")
	public ApiRes update(@PathVariable("recordId") Long recordId) {
		DivisionTemplate reqRecord = getObject(DivisionTemplate.class);
		reqRecord.setTemplateId(recordId);
		divisionTemplateService.updateRecord(reqRecord, getValStringRequired("templateReceiverRelas"));
		return ApiRes.ok();
	}

	/** delete */
	@PreAuthorize("hasAuthority('ENT_DIVISION_TEMPLATE_DELETE')")
	@DeleteMapping("/{recordId}")
	@MethodLog(remark = "删除分账模板")
	public ApiRes del(@PathVariable("recordId") Long recordId) {
		divisionTemplateService.removeRecord(recordId, null, null);
		return ApiRes.ok();
	}


}
