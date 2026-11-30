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

import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.JeepayClient;
import com.jeequan.jeepay.components.mq.model.PayOrderDivisionMQ;
import com.jeequan.jeepay.components.mq.vender.IMQSender;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.division.CustomerDivisionReceiver;
import com.jeequan.jeepay.core.model.export.merchant.MchDivisionRecordExportExcel;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.core.utils.ExcelUtil;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.exception.JeepayException;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.model.BalanceDivisionRefundReqModel;
import com.jeequan.jeepay.model.OrderDivisionRefundReqModel;
import com.jeequan.jeepay.model.PayOrderDivisionFinishReqModel;
import com.jeequan.jeepay.request.BalanceDivisionRefundRequest;
import com.jeequan.jeepay.request.OrderDivisionRefundRequest;
import com.jeequan.jeepay.request.PayOrderDivisionFinishRequest;
import com.jeequan.jeepay.response.BalanceDivisionRefundResponse;
import com.jeequan.jeepay.response.OrderDivisionRefundResponse;
import com.jeequan.jeepay.response.PayOrderDivisionFinishResponse;
import com.jeequan.jeepay.service.impl.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 分账记录
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2021-08-25 11:50
 */
@RestController
@RequestMapping("api/division/records")
public class PayOrderDivisionRecordController extends CommonCtrl {

	@Autowired private PayOrderDivisionRecordService payOrderDivisionRecordService;
	@Autowired private IMQSender mqSender;
	@Autowired private PayOrderService payOrderService;
	@Autowired private DivisionReceiverService divisionReceiverService;
	@Autowired private MchAppService mchAppService;
	@Autowired private MchConfigService mchConfigService;
	@Autowired private SysUserService sysUserService;

	/** list */
	@PreAuthorize("hasAnyAuthority( 'ENT_DIVISION_RECORD_LIST' )")
	@RequestMapping(value="", method = RequestMethod.GET)
	public ApiRes list() {

		PayOrderDivisionRecord queryObject = getObject(PayOrderDivisionRecord.class);
		queryObject.setMchNo(getCurrentMchNo());

		// 扩展员仅查询自己的数据
		if(getCurrentUser().isEpUser()){
			queryObject.addExt("queryEpUserMchList", getCurrentUser().getSysUserId());
		}

		IPage<PayOrderDivisionRecord> pages = payOrderDivisionRecordService.listByPage(getIPage(true), queryObject);
		setIfName(pages.getRecords());
		return ApiRes.page(pages);
	}

	/** detail */
	@PreAuthorize("hasAuthority( 'ENT_DIVISION_RECORD_VIEW' )")
	@RequestMapping(value="/{recordId}", method = RequestMethod.GET)
	public ApiRes detail(@PathVariable("recordId") Long recordId) {
		PayOrderDivisionRecord record = payOrderDivisionRecordService
				.getOne(PayOrderDivisionRecord.gw()
						.eq(PayOrderDivisionRecord::getMchNo, getCurrentMchNo())
						.eq(PayOrderDivisionRecord::getRecordId, recordId));
		if (record == null) {
			throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
		}
		PayInterfaceDefine payInterfaceDefine = payInterfaceDefineService.getById(record.getIfCode());
		record.addExt("ifName", payInterfaceDefine.getIfName());
		return ApiRes.ok(record);
	}

	/** 分账列表页面  数据统计 */
	@PreAuthorize("hasAuthority( 'ENT_DIVISION_RECORD_COUNT' )")
	@GetMapping("/count")
	public ApiRes count() {
		PayOrderDivisionRecord payOrderDivisionRecord = getObject(PayOrderDivisionRecord.class);
		payOrderDivisionRecord.setMchNo(getCurrentMchNo());
		return ApiRes.ok(payOrderDivisionRecordService.orderCount(payOrderDivisionRecord));
	}

	/** 分账接口重试 */
	@PreAuthorize("hasAuthority( 'ENT_DIVISION_RECORD_RESEND' )")
	@RequestMapping(value="/resend", method = RequestMethod.POST)
	public ApiRes resend() {
		List<String> recordIds = Arrays.asList(getValStringRequired("recordIds").split(","));

		// 筛选分账失败的账单
		List<PayOrderDivisionRecord> recordList = payOrderDivisionRecordService.list(
				PayOrderDivisionRecord.gw()
						.in(PayOrderDivisionRecord::getRecordId, recordIds)
						.eq(PayOrderDivisionRecord::getMchNo, getCurrentMchNo())
						.eq(PayOrderDivisionRecord::getState, PayOrderDivisionRecord.STATE_FAIL)
		);
		if (CollUtil.isEmpty(recordList)) {
			throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
		}

		// 重发到MQ
		for (PayOrderDivisionRecord divisionRecord : recordList) {
			mqSender.send(PayOrderDivisionMQ.build(divisionRecord.getPayOrderId(), CS.NO, null, divisionRecord.getRecordId()));
		}

		return ApiRes.ok();
	}

	/** 分账完结 */
	@PreAuthorize("hasAuthority( 'ENT_PAY_ORDER_DIVISION_FINISH' )")
	@RequestMapping(value="/finish", method = RequestMethod.POST)
	public ApiRes finish() {
		String payOrderIds = getValStringRequired("payOrderIds");

		List<String> payOrderIdList = JSONArray.parseArray(payOrderIds, String.class);
		if (CollUtil.isEmpty(payOrderIdList)) {
			throw new BizException("请选择订单");
		}

		// 校验订单
		List<PayOrder> payOrderList = payOrderService.list(PayOrder.gw()
				.in(PayOrder::getPayOrderId, payOrderIdList)
				.eq(PayOrder::getMchNo, getCurrentMchNo())
				.eq(PayOrder::getState, PayOrder.STATE_SUCCESS)
				.in(PayOrder::getDivisionState, Arrays.asList(PayOrder.DIVISION_UNHAPPEN, PayOrder.DIVISION_WAIT, PayOrder.DIVISION_HAPPENED, PayOrder.DIVISION_FINISH_FAIL))
				.in(PayOrder::getDivisionMode, Arrays.asList(PayOrder.DIVISION_MODE_MANUAL, PayOrder.DIVISION_MODE_AUTO_TO_MANUAL))
		);
		if (payOrderIdList.size() != payOrderList.size()) {
			throw new BizException("存在不可完结的订单");
		}

		for (PayOrder payOrder : payOrderList) {
			PayOrderDivisionFinishRequest request = new PayOrderDivisionFinishRequest();
			PayOrderDivisionFinishReqModel model = getObject(PayOrderDivisionFinishReqModel.class);
			request.setBizModel(model);
			model.setPas(SysConfigService.PLATFORM_API_SECRET); // 通信秘钥
			model.setMchNo(payOrder.getMchNo());
			model.setAppId(payOrder.getAppId());
			model.setPayOrderId(payOrder.getPayOrderId());

			MchApp mchApp = mchAppService.getById(payOrder.getAppId());

			JeepayClient jeepayClient = new JeepayClient(sysConfigService.getDBApplicationConfig().getPaySiteUrl(), mchApp.getAppSecret());

			try {
				PayOrderDivisionFinishResponse response = jeepayClient.execute(request);
				if (response.getCode() != 0) {
					throw new BizException(response.getMsg());
				}
			} catch (JeepayException e) {
				throw new BizException(e.getMessage());
			}
		}

		return ApiRes.ok();
	}

	/** 分账数据 */
	@PreAuthorize("hasAnyAuthority( 'ENT_PAY_ORDER_DIVISION', 'ENT_PAY_ORDER_BATCH_DIVISION' )")
	@GetMapping("/stats")
	public ApiRes divisionStats() {
		String payOrderId = getValStringRequired("payOrderId");

		PayOrder payOrder = payOrderService.getById(payOrderId);
		if (payOrder == null) {
			throw new BizException("订单不存在");
		}

		// 分账基数
		String calBaseAmountType = mchConfigService.queryCalBaseAmountType(payOrder.getAppId(), payOrder.getIfCode());
		Long payOrderDivisionAmount = payOrderService.calMchIncomeAmount(payOrder, calBaseAmountType);

		// 已分账金额
		Long divisionAmount = payOrderDivisionRecordService.sumSuccessDivisionAmount(payOrderId);
		// 已分账笔数
		Integer divisionCount = payOrderDivisionRecordService.sumSuccessDivisionCount(payOrderId);
		// 已分出比例
		BigDecimal divisionProfit = new BigDecimal(divisionAmount * 100).divide(new BigDecimal(payOrderDivisionAmount), 2, RoundingMode.HALF_UP);

		JSONObject result = new JSONObject();
		result.put("remainAmount", payOrderDivisionAmount);
		result.put("divisionCount", divisionCount);
		result.put("divisionAmount", divisionAmount);
		result.put("divisionProfit", divisionProfit);

		return ApiRes.ok(result);
	}

	/** 分账预览 */
	@PreAuthorize("hasAnyAuthority( 'ENT_PAY_ORDER_DIVISION', 'ENT_PAY_ORDER_BATCH_DIVISION' )")
	@PostMapping("/preview")
	public ApiRes preview() {

		String payOrderIds = getValStringRequired("payOrderIds");
		String receivers = getValStringRequired("receivers");
		String channelMchNo = getValStringRequired("channelMchNo");

		List<String> payOrderIdList = JSONArray.parseArray(payOrderIds, String.class);
		if (CollUtil.isEmpty(payOrderIdList)) {
			throw new BizException("请选择订单");
		}

		// 校验订单
		List<PayOrder> payOrderList = payOrderService.list(PayOrder.gw()
				.in(PayOrder::getPayOrderId, payOrderIdList)
				.eq(PayOrder::getMchNo, getCurrentMchNo())
				.eq(PayOrder::getState, PayOrder.STATE_SUCCESS)
				.eq(PayOrder::getChannelMchNo, channelMchNo)
		);
		// 筛选
		payOrderList = payOrderList.stream().filter(r -> {
			/*boolean result = r.getDivisionMode() == PayOrder.DIVISION_MODE_AUTO &&
					(r.getDivisionState() == PayOrder.DIVISION_HAPPENED || r.getDivisionState() == PayOrder.DIVISION_FINISH_FAIL);*/

			return (r.getDivisionMode() == PayOrder.DIVISION_MODE_MANUAL || r.getDivisionMode() == PayOrder.DIVISION_MODE_AUTO_TO_MANUAL) &&
					(r.getDivisionState() == PayOrder.DIVISION_UNHAPPEN || r.getDivisionState() == PayOrder.DIVISION_WAIT
							|| r.getDivisionState() == PayOrder.DIVISION_HAPPENED || r.getDivisionState() == PayOrder.DIVISION_FINISH_FAIL);
		}).collect(Collectors.toList());
		if (payOrderIdList.size() != payOrderList.size()) {
			throw new BizException("订单信息错误");
		}

		// 分账记录
		List<PayOrderDivisionRecord> recordList = new ArrayList<>();
		// 总分账金额
		long totalAmount = 0;
		// 总订单金额
		long totalOrderAmount = 0;
		// 总基数金额
		long totalBaseAmount = 0;

		for (PayOrder payOrder : payOrderList) {
			// 处理接收方
			List<CustomerDivisionReceiver> receiverList = divisionReceiverService.checkReceivers(payOrder.getAppId(), payOrder.getIfCode(), null,
					receivers, null, payOrder.getChannelMchNo());

			// 获取全部接收方
			List<DivisionReceiver> divisionReceivers = divisionReceiverService.buildDivisionReceivers(payOrder, receiverList);

			// 全部可用的接收方 与 用户传入的接收方 数量不一致
			if (CollUtil.isEmpty(divisionReceivers) || divisionReceivers.size() != receiverList.size()) {
				throw new BizException("receivers包含不可用的接收方账号");
			}
			// 生成分账记录
			List<PayOrderDivisionRecord> payOrderDivisionRecords = payOrderDivisionRecordService.genDivisionRecords(payOrder, divisionReceivers, null);

			// 订单当前分账批次的总分账金额
			long totalDivisionAmount = payOrderDivisionRecords.stream().mapToLong(PayOrderDivisionRecord::getCalDivisionAmount).sum();
			// 总分账金额
			totalAmount += totalDivisionAmount;

			totalOrderAmount += payOrder.getAmount();
			totalBaseAmount += payOrderDivisionRecords.get(0).getPayOrderDivisionAmount();

			// 订单历史已分账金额
			Long historyDivisionAmount = payOrderDivisionRecordService.sumSuccessDivisionAmount(payOrder.getPayOrderId());

			for (PayOrderDivisionRecord payOrderDivisionRecord : payOrderDivisionRecords) {
				if (totalDivisionAmount + historyDivisionAmount > payOrderDivisionRecords.get(0).getPayOrderDivisionAmount()) {
					payOrderDivisionRecord.addExt("isFailRecord", 1);
				}
			}

			recordList.addAll(payOrderDivisionRecords);
		}

		JSONObject result = new JSONObject();
		result.put("totalAmount", totalAmount);
		result.put("totalOrderAmount", totalOrderAmount);
		result.put("totalBaseAmount", totalBaseAmount);
		result.put("records", recordList);

		return ApiRes.ok(result);
	}

	/** 执行分账 */
	@PreAuthorize("hasAnyAuthority( 'ENT_PAY_ORDER_DIVISION', 'ENT_PAY_ORDER_BATCH_DIVISION' )")
	@PostMapping("/exec")
	public ApiRes exec() {
		String payOrderIds = getValStringRequired("payOrderIds");
		String receivers = getValStringRequired("receivers");
		String channelMchNo = getValStringRequired("channelMchNo");
		String remark = getValString("remark");
		Byte autoFinish = getValByteDefault("autoFinish", CS.NO); // 是否自动完结

		List<String> payOrderIdList = JSONArray.parseArray(payOrderIds, String.class);
		if (CollUtil.isEmpty(payOrderIdList)) {
			throw new BizException("请选择订单");
		}

		// 校验订单
		List<PayOrder> payOrderList = payOrderService.list(PayOrder.gw()
				.in(PayOrder::getPayOrderId, payOrderIdList)
				.eq(PayOrder::getState, PayOrder.STATE_SUCCESS)
				.eq(PayOrder::getMchNo, getCurrentMchNo())
				.eq(PayOrder::getChannelMchNo, channelMchNo)
		);
		// 筛选
		payOrderList = payOrderList.stream().filter(r -> {
			/*boolean result = r.getDivisionMode() == PayOrder.DIVISION_MODE_AUTO &&
					(r.getDivisionState() == PayOrder.DIVISION_HAPPENED || r.getDivisionState() == PayOrder.DIVISION_FINISH_FAIL);*/

			return (r.getDivisionMode() == PayOrder.DIVISION_MODE_MANUAL || r.getDivisionMode() == PayOrder.DIVISION_MODE_AUTO_TO_MANUAL) &&
					(r.getDivisionState() == PayOrder.DIVISION_UNHAPPEN || r.getDivisionState() == PayOrder.DIVISION_WAIT
							|| r.getDivisionState() == PayOrder.DIVISION_HAPPENED || r.getDivisionState() == PayOrder.DIVISION_FINISH_FAIL);
		}).collect(Collectors.toList());
		if (payOrderIdList.size() != payOrderList.size()) {
			throw new BizException("订单信息错误");
		}

		for (PayOrder payOrder : payOrderList) {
			// 校验接收方
			List<CustomerDivisionReceiver> receiverList = divisionReceiverService.checkReceivers(payOrder.getAppId(), payOrder.getIfCode(), null,
					receivers, remark, payOrder.getChannelMchNo());

			mqSender.send(PayOrderDivisionMQ.build(payOrder.getPayOrderId(), autoFinish, receiverList, null));
		}

		return ApiRes.ok();
	}

	/** 余额分账回退 */
	@PreAuthorize("hasAuthority( 'ENT_DIVISION_RECORD_REFUND' )")
	@PostMapping("/refund/{divisionRecordId}")
	public ApiRes refund(@PathVariable("divisionRecordId") String divisionRecordId) {
		Long refundAmount = getAmountL("refundAmount");
		String remark = getValString("remark");

		// 验证支付密码
		sysUserService.userSipwValidate(getCurrentUser().getSysUserId(), Base64.decodeStr(getValStringRequired("refundPassword")), true);

		PayOrderDivisionRecord payOrderDivisionRecord = payOrderDivisionRecordService.getById(divisionRecordId);
		if (payOrderDivisionRecord == null || !getCurrentMchNo().equals(payOrderDivisionRecord.getMchNo())) {
			throw new BizException("分账记录不存在");
		}
		if (payOrderDivisionRecord.getState() != PayOrderDivisionRecord.STATE_SUCCESS) {
			throw new BizException("仅支持分账成功的记录发起回退");
		}

		BalanceDivisionRefundRequest request = new BalanceDivisionRefundRequest();
		BalanceDivisionRefundReqModel model = new BalanceDivisionRefundReqModel();
		model.setPas(SysConfigService.PLATFORM_API_SECRET);
		request.setBizModel(model);

		model.setMchNo(payOrderDivisionRecord.getMchNo());
		model.setAppId(payOrderDivisionRecord.getAppId());
		model.setBatchOrderId(payOrderDivisionRecord.getBatchOrderId());
		model.setMchRefundNo(IdUtil.fastSimpleUUID());
		model.setReceiverId(payOrderDivisionRecord.getReceiverId());
		model.setRefundAmount(refundAmount);
		model.setRemark(remark);

		MchApp mchApp = mchAppService.getById(payOrderDivisionRecord.getAppId());

		JeepayClient jeepayClient = new JeepayClient(sysConfigService.getDBApplicationConfig().getPaySiteUrl(), mchApp.getAppSecret());

		try {
			BalanceDivisionRefundResponse response = jeepayClient.execute(request);
			if(response.getCode() != 0){
				throw new BizException(response.getMsg());
			}
			return ApiRes.ok(response.get());
		} catch (JeepayException e) {
			throw new BizException(e.getMessage());
		}
	}

	/** 订单分账回退 */
	@PreAuthorize("hasAuthority( 'ENT_ORDER_DIVISION_RECORD_REFUND' )")
	@PostMapping("/order/refund/{divisionRecordId}")
	public ApiRes orderRefund(@PathVariable("divisionRecordId") String divisionRecordId) {
		Long refundAmount = getRequiredAmountL("refundAmount");
		String remark = getValString("remark");

		// 验证支付密码
		sysUserService.userSipwValidate(getCurrentUser().getSysUserId(), Base64.decodeStr(getValStringRequired("refundPassword")), true);

		PayOrderDivisionRecord payOrderDivisionRecord = payOrderDivisionRecordService.getById(divisionRecordId);
		if (payOrderDivisionRecord == null) {
			throw new BizException("分账记录不存在");
		}
		if (payOrderDivisionRecord.getState() != PayOrderDivisionRecord.STATE_SUCCESS) {
			throw new BizException("仅支持分账成功的记录发起回退");
		}

		OrderDivisionRefundRequest request = new OrderDivisionRefundRequest();
		OrderDivisionRefundReqModel model = new OrderDivisionRefundReqModel();
		model.setPas(SysConfigService.PLATFORM_API_SECRET);
		request.setBizModel(model);

		model.setMchNo(payOrderDivisionRecord.getMchNo());
		model.setAppId(payOrderDivisionRecord.getAppId());
		model.setBatchOrderId(payOrderDivisionRecord.getBatchOrderId());
		model.setMchRefundNo(IdUtil.fastSimpleUUID());
		model.setReceiverId(payOrderDivisionRecord.getReceiverId());
		model.setRefundAmount(refundAmount);
		model.setRemark(remark);

		MchApp mchApp = mchAppService.getById(payOrderDivisionRecord.getAppId());

		JeepayClient jeepayClient = new JeepayClient(sysConfigService.getDBApplicationConfig().getPaySiteUrl(), mchApp.getAppSecret());

		try {
			OrderDivisionRefundResponse response = jeepayClient.execute(request);
			if(response.getCode() != 0){
				throw new BizException(response.getMsg());
			}
			return ApiRes.ok(response.get());
		} catch (JeepayException e) {
			throw new BizException(e.getMessage());
		}
	}

	/**
	 * @author: yr
	 * @date: 2024/10/31
	 * @describe: 分账记录列表导出
	 */
	@RequestMapping(value="/exportExcel", method = RequestMethod.GET)
	public void exportExcel() {
		try {
			PayOrderDivisionRecord queryObject = getObject(PayOrderDivisionRecord.class);
			queryObject.setMchNo(getCurrentMchNo());
			// 扩展员仅查询自己的数据
			if(getCurrentUser().isEpUser()){
				queryObject.addExt("queryEpUserMchList", getCurrentUser().getSysUserId());
			}
			IPage<PayOrderDivisionRecord> records = payOrderDivisionRecordService.listByPage(getIPage(true), queryObject);
			List<MchDivisionRecordExportExcel> linkedList = null;
			if (records == null || records.getRecords().isEmpty()) { // 本次查询无结果, 不再继续查询，存储空表头;
				linkedList = new ArrayList<>();
			} else {
				setIfName(records.getRecords());
				List<JSONObject> newList = new LinkedList<>();
				for (PayOrderDivisionRecord record:records.getRecords()) {
					JSONObject object = (JSONObject) JSONObject.toJSON(record);
					// 所属商户
					if (StringUtils.isNotEmpty(record.getMchNo())) {
						object.put("mchInfo", record.getMchName() + "(" + record.getMchNo() + ")");
					}
					// 所属渠道
					if (StringUtils.isNotEmpty(record.getIfCode())) {
						object.put("ifCode", record.extv().getString("ifName") + "(" + record.getIfCode() + ")");
					}
					// 余额分账的订单金额显示为空
					if (PayOrderDivisionRecord.WAY_BALANCE.equals(record.getDivisionWay())) {
						object.put("payOrderAmount", "");
					} else {
						object.put("payOrderAmount", AmountUtil.convertCent2Dollar(record.getPayOrderAmount())); // 订单金额
					}
					object.put("calDivisionAmount", AmountUtil.convertCent2Dollar(record.getCalDivisionAmount())); // 分账金额（首次）
					object.put("payOrderDivisionAmount", AmountUtil.convertCent2Dollar(record.getPayOrderDivisionAmount())); // 分账基数(首次)
					object.put("refundAmount", AmountUtil.convertCent2Dollar(record.getRefundAmount())); // 回退金额
					object.put("calRealAmount", AmountUtil.convertCent2Dollar(record.getCalDivisionAmount() - record.getRefundAmount())); // 实际入账金额
					object.put("divisionProfit", AmountUtil.convertPercentage(record.getDivisionProfit())); // 分账比例
					newList.add(object);
				}
				linkedList = JSONArray.parseArray(JSONArray.toJSONString(newList), MchDivisionRecordExportExcel.class);
			}

			// excel输出
			ExcelUtil.exportExcel(linkedList, "分账记录", "分账记录", MchDivisionRecordExportExcel.class, "分账记录", response);
		}catch (Exception e) {
			logger.error("导出excel失败", e);
			throw new BizException("导出分账记录失败！");
		}
	}
}
