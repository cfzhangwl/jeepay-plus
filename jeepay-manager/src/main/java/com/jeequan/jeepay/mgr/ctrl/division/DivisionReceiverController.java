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

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.JeepayClient;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.paychannel.IDivisionService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SeqKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.DivisionReceiver;
import com.jeequan.jeepay.db.entity.MchApp;
import com.jeequan.jeepay.db.entity.PayInterfaceDefine;
import com.jeequan.jeepay.exception.JeepayException;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.model.DivisionReceiverBindReqModel;
import com.jeequan.jeepay.model.DivisionReceiverChannelBalanceCashoutReqModel;
import com.jeequan.jeepay.model.DivisionReceiverChannelBalanceQueryReqModel;
import com.jeequan.jeepay.model.DivisionReceiverSettleUpdateReqModel;
import com.jeequan.jeepay.request.DivisionReceiverBindRequest;
import com.jeequan.jeepay.request.DivisionReceiverChannelBalanceCashoutRequest;
import com.jeequan.jeepay.request.DivisionReceiverChannelBalanceQueryRequest;
import com.jeequan.jeepay.request.DivisionReceiverSettleUpdateRequest;
import com.jeequan.jeepay.response.DivisionReceiverBindResponse;
import com.jeequan.jeepay.response.DivisionReceiverChannelBalanceCashoutResponse;
import com.jeequan.jeepay.response.DivisionReceiverChannelBalanceQueryResponse;
import com.jeequan.jeepay.response.DivisionReceiverSettleUpdateResponse;
import com.jeequan.jeepay.service.impl.DivisionReceiverService;
import com.jeequan.jeepay.service.impl.MchAppService;
import com.jeequan.jeepay.service.impl.SysConfigService;
import com.jeequan.jeepay.thirdparty.service.ConfigContextQueryService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * 商户分账接收者账号关系维护
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2021-08-23 11:50
 */
@Slf4j
@RestController
@RequestMapping("api/divisionReceivers")
public class DivisionReceiverController extends CommonCtrl {

	@Autowired private DivisionReceiverService divisionReceiverService;
	@Autowired private MchAppService mchAppService;
	@Autowired private SysConfigService sysConfigService;

	/**
	 * list
	 */
	@PreAuthorize("hasAnyAuthority( 'ENT_DIVISION_RECEIVER_LIST' )")
	@RequestMapping(value = "", method = RequestMethod.GET)
	public ApiRes list() {

		DivisionReceiver queryObject = getObject(DivisionReceiver.class);

		// 扩展员仅查询自己的数据
		if(getCurrentUser().isEpUser()){
			queryObject.addExt("queryEpUserMchList", getCurrentUser().getSysUserId());
		}

		IPage<DivisionReceiver> records = divisionReceiverService.listByPage(getIPage(true), queryObject);
		// 商户名称存入
		setMchName(records.getRecords());
		// 渠道名称存入
		setIfName(records.getRecords());
		// 查询分账接收方对应的渠道是否支持“修改结算账户”
		for (DivisionReceiver record : records.getRecords()) {
			try  {
				// 查询结算接口是否存在
				IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(record.getIfCode()) + "DivisionService", IDivisionService.class);
				// 提现接口实现不存在
				if(divisionService == null){
					record.addExt("supportSettleUpdate", false);
					continue;
				}
				ChannelRetMsg retMsg = divisionService.settleUpdate(null, null, null);
				if (retMsg == null || retMsg.getChannelState() == null) {
					record.addExt("supportSettleUpdate", false);
					continue;
				}
				record.addExt("supportSettleUpdate", true);
			} catch (Exception e) {
				record.addExt("supportSettleUpdate", false);
			}
		}
		return ApiRes.page(records);
	}


	/**
	 * detail
	 */
	@PreAuthorize("hasAuthority( 'ENT_DIVISION_RECEIVER_VIEW' )")
	@RequestMapping(value = "/{recordId}", method = RequestMethod.GET)
	public ApiRes detail(@PathVariable("recordId") Long recordId) {
		DivisionReceiver record = divisionReceiverService.getById(recordId);
		if (record == null) {
			throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
		}
		PayInterfaceDefine payInterfaceDefine = payInterfaceDefineService.getById(record.getIfCode());
		record.addExt("ifName", payInterfaceDefine.getIfName());
		return ApiRes.ok(record);
	}

	/**
	 * add
	 */
	@PreAuthorize("hasAuthority( 'ENT_DIVISION_RECEIVER_ADD' )")
	@RequestMapping(value = "", method = RequestMethod.POST)
	@MethodLog(remark = "新增分账接收账号")
	public ApiRes add() {

		DivisionReceiverBindReqModel model = getObject(DivisionReceiverBindReqModel.class);
		model.setPas(SysConfigService.PLATFORM_API_SECRET); // 通信秘钥
		if (StringUtils.isEmpty(model.getMchNo())) {
			throw new BizException("商户号不能为空");
		}

		MchApp mchApp = mchAppService.getById(model.getAppId());
		if (mchApp == null || mchApp.getState() != CS.PUB_USABLE || !mchApp.getMchNo().equals(model.getMchNo())) {
			throw new BizException("商户应用不存在或不可用");
		}

		DivisionReceiverBindRequest request = new DivisionReceiverBindRequest();
		request.setBizModel(model);
		model.setMchNo(model.getMchNo());
		model.setAppId(mchApp.getAppId());
		model.setDivisionProfit(new BigDecimal(model.getDivisionProfit()).divide(new BigDecimal(100)).toPlainString());

		JeepayClient jeepayClient = new JeepayClient(sysConfigService.getDBApplicationConfig().getPaySiteUrl(), mchApp.getAppSecret());

		try {
			DivisionReceiverBindResponse response = jeepayClient.execute(request);
			if (response.getCode() != 0) {
				throw new BizException(response.getMsg());
			}
			return ApiRes.ok(response.get());
		} catch (JeepayException e) {
			throw new BizException(e.getMessage());
		}
	}

	/**
	 * update
	 */
	@PreAuthorize("hasAuthority( 'ENT_DIVISION_RECEIVER_EDIT' )")
	@RequestMapping(value = "/{recordId}", method = RequestMethod.PUT)
	@MethodLog(remark = "更新分账接收账号")
	public ApiRes update(@PathVariable("recordId") Long recordId) {

		// 请求参数
		DivisionReceiver reqReceiver = getObject(DivisionReceiver.class);
		reqReceiver.setReceiverId(recordId);
		divisionReceiverService.updateReceiver(reqReceiver);

		return ApiRes.ok();
	}

	/**
	 * delete
	 */
	@PreAuthorize("hasAuthority('ENT_DIVISION_RECEIVER_DEL')")
	@RequestMapping(value = "/{recordId}", method = RequestMethod.DELETE)
	@MethodLog(remark = "删除分账接收账号")
	public ApiRes del(@PathVariable("recordId") Long recordId) {
		divisionReceiverService.removeReceiver(recordId);
		return ApiRes.ok();
	}


	/**
	 * 查询账户余额
	 */
	@PreAuthorize("hasAuthority('ENT_DIVISION_RECEIVER_EDIT')")
	@RequestMapping(value = "/channelBalances/{recordId}", method = RequestMethod.GET)
	public ApiRes channelBalances(@PathVariable("recordId") Long recordId) {
		DivisionReceiver record = divisionReceiverService.getById(recordId);
		if (record == null) {
			throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
		}

		MchApp mchApp = mchAppService.getById(record.getAppId());
		if (mchApp == null || mchApp.getState() != CS.PUB_USABLE || !mchApp.getMchNo().equals(record.getMchNo())) {
			throw new BizException("商户应用不存在或不可用");
		}

		DivisionReceiverChannelBalanceQueryRequest request = new DivisionReceiverChannelBalanceQueryRequest();
		DivisionReceiverChannelBalanceQueryReqModel model = new DivisionReceiverChannelBalanceQueryReqModel();
		model.setPas(SysConfigService.PLATFORM_API_SECRET); // 通信秘钥
		model.setReceiverId(recordId);
		model.setMchNo(record.getMchNo());
		model.setAppId(mchApp.getAppId());
		request.setBizModel(model);

		JeepayClient jeepayClient = new JeepayClient(sysConfigService.getDBApplicationConfig().getPaySiteUrl(), mchApp.getAppSecret());

		try {

			DivisionReceiverChannelBalanceQueryResponse response = jeepayClient.execute(request);
			if (response.getCode() != 0) {
				throw new BizException(response.getMsg());
			}
			return ApiRes.ok(response.get());
		} catch (JeepayException e) {
			throw new BizException(e.getMessage());
		}
	}


	/**
	 * 发起提现
	 */
	@PreAuthorize("hasAuthority('ENT_DIVISION_RECEIVER_EDIT')")
	@RequestMapping(value = "/channelCashout/{recordId}", method = RequestMethod.POST)
	@MethodLog(remark = "分账账户发起提现")
	public ApiRes channelCashout(@PathVariable("recordId") Long recordId) {

		DivisionReceiver record = divisionReceiverService.getById(recordId);
		if (record == null) {
			throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
		}

		MchApp mchApp = mchAppService.getById(record.getAppId());
		if (mchApp == null || mchApp.getState() != CS.PUB_USABLE || !mchApp.getMchNo().equals(record.getMchNo())) {
			throw new BizException("商户应用不存在或不可用");
		}

		DivisionReceiverChannelBalanceCashoutRequest request = new DivisionReceiverChannelBalanceCashoutRequest();
		DivisionReceiverChannelBalanceCashoutReqModel model = new DivisionReceiverChannelBalanceCashoutReqModel();
		model.setPas(SysConfigService.PLATFORM_API_SECRET); // 通信秘钥
		model.setReceiverId(recordId);
		model.setCashoutAmount(getRequiredAmountL("cashoutAmount"));
		model.setMchNo(record.getMchNo());
		model.setAppId(mchApp.getAppId());
		model.setMchOrderNo(SeqKit.genMhoOrderId()); // 商户提现单号
		model.setRemark(getValString("remark"));
		request.setBizModel(model);

		JeepayClient jeepayClient = new JeepayClient(sysConfigService.getDBApplicationConfig().getPaySiteUrl(), mchApp.getAppSecret());

		try {

			DivisionReceiverChannelBalanceCashoutResponse response = jeepayClient.execute(request);
			if (response.getCode() != 0) {
				throw new BizException(response.getMsg());
			}
			return ApiRes.ok(response.get());
		} catch (JeepayException e) {
			throw new BizException(e.getMessage());
		}
	}

	/**
	 * 分账接收方  修改结算信息
	 */
	@PreAuthorize("hasAuthority('ENT_DIVISION_RECEIVER_SETTLE_EDIT')")
	@RequestMapping(value = "/updateSettleInfo/{recordId}", method = RequestMethod.POST)
	public ApiRes updateSettleInfo(@PathVariable("recordId") Long recordId) {
		DivisionReceiver record = divisionReceiverService.getById(recordId);
		if (record == null) {
			throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
		}

		JSONObject reqParams = getReqParamJSON();

		DivisionReceiverSettleUpdateRequest request = new DivisionReceiverSettleUpdateRequest();
		DivisionReceiverSettleUpdateReqModel model = new DivisionReceiverSettleUpdateReqModel();
		request.setBizModel(model);

		model.setPas(SysConfigService.PLATFORM_API_SECRET);
		model.setMchNo(record.getMchNo());
		model.setAppId(record.getAppId());
		model.setReceiverId(recordId);
		model.setSettAccountNo(reqParams.getString("settAccountNo"));
		model.setSettAccountName(reqParams.getString("settAccountName"));
		model.setSettAccountBankName(reqParams.getString("settAccountBankName"));
		model.setSettAccountBankBranchCode(reqParams.getString("settAccountBankBranchCode"));
		model.setSettAccountBankBranchName(reqParams.getString("settAccountBankBranchName"));
		model.setChannelExtInfo(reqParams.getString("channelExtInfo"));

		MchApp mchApp = mchAppService.getById(record.getAppId());
		JeepayClient jeepayClient = new JeepayClient(sysConfigService.getDBApplicationConfig().getPaySiteUrl(), mchApp.getAppSecret());

		try {
			DivisionReceiverSettleUpdateResponse response = jeepayClient.execute(request);
			if (!response.isSuccess(mchApp.getAppSecret())) {
				throw new BizException(response.getMsg());
			}
			return ApiRes.ok();
		} catch (JeepayException e) {
			throw new BizException(e.getMessage());
		}
	}

	/**
	 * 分账接收方账户操作
	 */
	@PreAuthorize("hasAuthority('ENT_DIVISION_RECEIVER_EDIT')")
	@RequestMapping(value = "/operate/{method}/{recordId}", method = RequestMethod.POST)
	public ApiRes operate(@PathVariable("method") String method, @PathVariable("recordId") Long recordId) {

		DivisionReceiver record = divisionReceiverService.getById(recordId);
		if (record == null) {
			throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
		}

		ConfigContextQueryService configContextQueryService = SpringBeansUtil.getBean(ConfigContextQueryService.class);
		MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(record.getMchNo(), record.getAppId());
		if (mchAppConfigContext == null) {
			throw new BizException("商户信息错误");
		}

		// 查询接口是否存在
		IDivisionService divisionService =
				SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(record.getIfCode()) + "DivisionService", IDivisionService.class);
		if (divisionService == null) {
			throw new BizException("分账接口不存在");
		}

		// 请求参数
		JSONObject reqParams = getReqParamJSON();

		Object object = divisionService.receiverOperate(method, record, mchAppConfigContext, reqParams);
		record.addExt("operateResult", object);

		// 更新绑定结果
		DivisionReceiver updateRecord = new DivisionReceiver();
		updateRecord.setReceiverId(recordId);

		// 绑定应用配置的子商户号，绑定成功时，更新当前接收方的渠道子商户号
		if ("bind".equals(method)) {
			JSONObject resJSON = (JSONObject) object;
			updateRecord.setChannelMchNo(resJSON.getString("channelMchNo"));
			updateRecord.setChannelBindState(DivisionReceiver.CHANNEL_BIND_STATE_SUCCESS);
			divisionReceiverService.updateById(updateRecord);
		}else if ("unbind".equals(method)) {
			updateRecord.setChannelBindState(DivisionReceiver.CHANNEL_BIND_STATE_UNBIND);
			divisionReceiverService.updateById(updateRecord);
		}

		return ApiRes.ok(record);
	}

	/**
	 * 查询分账接收方结算记录
	 */
	@PreAuthorize("hasAuthority('ENT_DIVISION_RECEIVER_SETTLE_BILL_QUERY')")
	@GetMapping(value = "/settleBillQuery/{recordId}")
	public ApiRes settleBillQuery(@PathVariable("recordId") Long recordId) {
		DivisionReceiver record = divisionReceiverService.getById(recordId);
		if (record == null) {
			throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
		}

		// 请求参数
		JSONObject reqParams = getReqParamJSON();

		// 商户信息
		ConfigContextQueryService configContextQueryService = SpringBeansUtil.getBean(ConfigContextQueryService.class);
		MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(record.getMchNo(), record.getAppId());
		if (mchAppConfigContext == null) {
			throw new BizException("商户信息错误");
		}

		// 查询接口是否存在
		IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(record.getIfCode()) + "DivisionService", IDivisionService.class);
		if (divisionService == null) {
			throw new BizException("分账接口不存在");
		}
		return divisionService.settleBillQuery(record, mchAppConfigContext, reqParams);
	}

	/**
	 * 查询分账接收方结算账户信息
	 */
	@PreAuthorize("hasAuthority('ENT_DIVISION_RECEIVER_BANK_CARD_QUERY')")
	@GetMapping(value = "/bankCardsInfo/{recordId}")
	public ApiRes queryBankCardsInfo(@PathVariable("recordId") Long recordId) {
		DivisionReceiver record = divisionReceiverService.getById(recordId);
		if (record == null) {
			throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
		}

		// 商户信息
		ConfigContextQueryService configContextQueryService = SpringBeansUtil.getBean(ConfigContextQueryService.class);
		MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(record.getMchNo(), record.getAppId());
		if (mchAppConfigContext == null) {
			throw new BizException("商户信息错误");
		}

		// 查询接口是否存在
		IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(record.getIfCode()) + "DivisionService", IDivisionService.class);
		if (divisionService == null) {
			throw new BizException("分账接口不存在");
		}

		// 直接返回 Service 层的结果（各渠道自定义返回格式）
		return divisionService.queryBankCardsInfo(record, mchAppConfigContext);
	}
}
