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
package com.jeequan.jeepay.pay.ctrl.channel.alipay;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.AlipayApiException;
import com.alipay.api.internal.util.AlipaySignature;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.params.alipay.AlipayIsvParams;
import com.jeequan.jeepay.core.model.rqrs.payorder.UnifiedOrderRQ;
import com.jeequan.jeepay.db.entity.MchStoreDevice;
import com.jeequan.jeepay.pay.ctrl.channel.alipay.model.response.AlipaySpiRes;
import com.jeequan.jeepay.pay.ctrl.channel.alipay.model.response.SpiBaseResponse;
import com.jeequan.jeepay.pay.ctrl.channel.alipay.service.AlipaySpiRuyiCashierService;
import com.jeequan.jeepay.pay.ctrl.channel.alipay.service.AlipaySpiRuyiPayOrderService;
import com.jeequan.jeepay.pay.ctrl.channel.alipay.service.AlipaySpiRuyiRefundOrderService;
import com.jeequan.jeepay.pay.ctrl.channel.alipay.util.AlipayNotifyUtil;
import com.jeequan.jeepay.pay.ctrl.payorder.AbstractPayOrderController;
import com.jeequan.jeepay.service.impl.MchStoreDeviceService;
import com.jeequan.jeepay.thirdparty.util.ChannelCertConfigKitBean;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * 支付宝From消息接收ctrl
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2022-03-21 15:50
 */
@Slf4j
@RestController
@RequestMapping("/api/from/alipay/notify")
public class AlipayNotifyController extends AbstractPayOrderController {

	@Autowired private AlipaySpiRuyiCashierService alipaySpiRuyiCashierService;
	@Autowired private AlipaySpiRuyiPayOrderService alipaySpiRuyiPayOrderService;
	@Autowired private AlipaySpiRuyiRefundOrderService alipaySpiRuyiRefundOrderService;
	@Autowired private MchStoreDeviceService mchStoreDeviceService;
	@Autowired private IConfigContextQueryService configContextQueryService;
	@Autowired private ChannelCertConfigKitBean channelCertConfigKitBean;

	/** spi入口  **/
	@PostMapping
	public AlipaySpiRes entry() {
		String logPrefix = "【支付宝异步通知消息】";
		AlipayIsvParams alipayParams = null;

		try {
			JSONObject reqParamJSON = getReqParamJSON();
			String method = getValStringDefault("method", AlipayNotifyUtil.NOTIFY_UNKNOWN);
			log.info("{}请求参数：{}", logPrefix + AlipayNotifyUtil.notifyMap.get(method), reqParamJSON.toJSONString());

			String terminalBindInfo = getValStringRequired("terminal_bind_info"); // 绑定设备传的自定义参数
			UnifiedOrderRQ.DeviceInfo deviceInfo = JSONObject.parseObject(terminalBindInfo, UnifiedOrderRQ.DeviceInfo.class);

			// 查询设备信息
			MchStoreDevice mchStoreDevice = mchStoreDeviceService.getByUniqueKey(deviceInfo.getProvider(), Byte.valueOf(deviceInfo.getDeviceType()), deviceInfo.getDeviceNo());
			if (mchStoreDevice == null || mchStoreDevice.getBindState() != CS.YES) {
				throw new BizException("设备不存在");
			}

			// 验签&&获取服务商参数
			alipayParams = this.alipaySpiCheckSign(reqParamJSON, mchStoreDevice.getMchNo(), mchStoreDevice.getAppId());

			// 分发spi请求
			SpiBaseResponse response;
			switch (method) {
				case AlipayNotifyUtil.NOTIFY_SP_OPERATION_RESULT:
					response = spOperationResult(mchStoreDevice);
					break;
				case AlipayNotifyUtil.NOTIFY_SHOP_SAVE_PASSED:
					response = shopSavePassed(mchStoreDevice);
					break;
				case AlipayNotifyUtil.NOTIFY_SHOP_SAVE_REJECTED:
					response = shopSaveRejected(mchStoreDevice);
					break;
				default:
					throw new BizException("支付宝异步通知消息未接入");
			}

			return AlipaySpiRes.okWithSign(logPrefix, response, alipayParams.getPrivateKey());

		}catch (AlipayApiException e) {
			log.error("{}异常：{}", logPrefix, e.getMessage(), e);
			if (alipayParams == null) {
				return AlipaySpiRes.fail(logPrefix,  "BIZ_ERROR", StringUtils.defaultString(e.getMessage(), "服务商参数未配置"));
			}
			return AlipaySpiRes.failWithSign(logPrefix, alipayParams.getPrivateKey(), StringUtils.defaultString(e.getErrCode(), "SYSTEM_ERROR"),
					StringUtils.defaultString(e.getErrMsg(), "系统繁忙"));
		}catch (BizException e) {
			if (alipayParams == null) {
				return AlipaySpiRes.fail(logPrefix,  "BIZ_ERROR", StringUtils.defaultString(e.getMessage(), "服务商参数未配置"));
			}
			log.error("{}异常：{}", logPrefix, e.getMessage(), e);
			return AlipaySpiRes.failWithSign(logPrefix, alipayParams.getPrivateKey(), "BIZ_ERROR", StringUtils.defaultString(e.getMessage(), "系统繁忙"));
		}catch (Exception e) {
			log.error("{}异常：{}", logPrefix, e.getMessage(), e);
			return AlipaySpiRes.failWithSign(logPrefix, alipayParams.getPrivateKey(), "SYSTEM_ERROR", "系统繁忙");
		}

	}

	private SpiBaseResponse shopSaveRejected(MchStoreDevice mchStoreDevice) {
		return null;
	}

	private SpiBaseResponse shopSavePassed(MchStoreDevice mchStoreDevice) {
		return null;
	}

	private SpiBaseResponse spOperationResult(MchStoreDevice mchStoreDevice) {
		return null;
	}

	/** spi请求参数验签 **/
	public AlipayIsvParams alipaySpiCheckSign(JSONObject reqParamJSON, String mchNo, String appId) throws AlipayApiException {

		//查询出商户应用的配置信息
		MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(mchNo, appId);
		if(!mchAppConfigContext.isIsvsubMch()){
			throw new AlipayApiException("BIZ_ERROR", "仅支持特约商户");
		}

		// 获取支付参数
		AlipayIsvParams alipayParams = (AlipayIsvParams)configContextQueryService.queryIsvParams(mchAppConfigContext.getMchInfo().getIsvNo(), CS.IF_CODE.ALIPAY);
		if (alipayParams == null) {
			throw new AlipayApiException("BIZ_ERROR", "服务商参数未配置");
		}

		boolean verifyResult;
		if(alipayParams.getUseCert() != null && alipayParams.getUseCert() == CS.YES){  //证书方式
			verifyResult = AlipaySignature.rsaCertCheckV1(reqParamJSON.toJavaObject(Map.class), getCertFilePath(alipayParams.getAlipayPublicCert()),
					com.jeequan.jeepay.core.model.params.alipay.AlipayConfig.CHARSET, alipayParams.getSignType());
		}else{
			verifyResult = AlipaySignature.rsaCheckV1(reqParamJSON.toJavaObject(Map.class),
					alipayParams.getAlipayPublicKey(), com.jeequan.jeepay.core.model.params.alipay.AlipayConfig.CHARSET, alipayParams.getSignType());
		}
		//验签失败
		if(!verifyResult){
			throw new AlipayApiException("BIZ_ERROR", "alipay spi请求验签失败");
		}
		return alipayParams;

	}

	/** 获取文件路径 **/
	protected String getCertFilePath(String certFilePath) {
		return channelCertConfigKitBean.getCertFilePath(certFilePath);
	}

}
