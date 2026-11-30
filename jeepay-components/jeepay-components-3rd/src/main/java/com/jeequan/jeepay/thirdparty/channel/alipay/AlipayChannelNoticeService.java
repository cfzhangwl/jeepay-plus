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
package com.jeequan.jeepay.thirdparty.channel.alipay;

import com.alibaba.fastjson.JSONObject;
import com.alipay.api.domain.AlipayTradePayModel;
import com.alipay.api.internal.util.AlipaySignature;
import com.alipay.api.request.AlipayFundAuthOrderUnfreezeRequest;
import com.alipay.api.request.AlipayTradePayRequest;
import com.alipay.api.response.AlipayFundAuthOrderUnfreezeResponse;
import com.alipay.api.response.AlipayTradePayResponse;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.PayOrder;
import com.jeequan.jeepay.core.exception.ResponseException;
import com.jeequan.jeepay.core.model.params.alipay.AlipayConfig;
import com.jeequan.jeepay.core.model.params.alipay.AlipayIsvParams;
import com.jeequan.jeepay.core.model.params.alipay.AlipayNormalMchParams;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.core.utils.SeqKit;
import com.jeequan.jeepay.thirdparty.channel.AbstractChannelNoticeService;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.Map;

/*
* 支付宝 回调接口实现类
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/6/8 17:20
*/
@Service
@Slf4j
public class AlipayChannelNoticeService extends AbstractChannelNoticeService {


    @Override
    public String getIfCode() {
        return CS.IF_CODE.ALIPAY;
    }

    @Override
    public MutablePair<String, Object> parseParams(HttpServletRequest request, String urlOrderId, NoticeTypeEnum noticeTypeEnum, String ifCode) {

        try {

            JSONObject params = getReqParamJSON();
            String payOrderId = params.getString("out_trade_no");
            if (StringUtils.isEmpty(payOrderId)) {
                payOrderId = params.getString("out_order_no");
            }
            return MutablePair.of(payOrderId, params);

        } catch (Exception e) {
            log.error("error", e);
            throw ResponseException.buildText("ERROR");
        }
    }



    @Override
    public ChannelRetMsg doNotice(HttpServletRequest request, Object params, PayOrder payOrder, MchAppConfigContext mchAppConfigContext, NoticeTypeEnum noticeTypeEnum) {
        try {

            //配置参数获取
            Byte useCert = null;
            String alipaySignType, alipayPublicCert, alipayPublicKey = null;
            if(mchAppConfigContext.isIsvsubMch()){

                // 获取支付参数
                AlipayIsvParams alipayParams = (AlipayIsvParams)configContextQueryService.queryIsvParams(mchAppConfigContext.getMchInfo().getIsvNo(), payOrder.getIfCode());
                useCert = alipayParams.getUseCert();
                alipaySignType = alipayParams.getSignType();
                alipayPublicCert = alipayParams.getAlipayPublicCert();
                alipayPublicKey = alipayParams.getAlipayPublicKey();

            }else{

                // 获取支付参数
                AlipayNormalMchParams alipayParams = (AlipayNormalMchParams)configContextQueryService.queryNormalMchParams(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId(), payOrder.getIfCode());

                useCert = alipayParams.getUseCert();
                alipaySignType = alipayParams.getSignType();
                alipayPublicCert = alipayParams.getAlipayPublicCert();
                alipayPublicKey = alipayParams.getAlipayPublicKey();
            }

            // 获取请求参数
            JSONObject jsonParams = (JSONObject) params;

            boolean verifyResult;
            if(useCert != null && useCert == CS.YES){  //证书方式

                verifyResult = AlipaySignature.rsaCertCheckV1(jsonParams.toJavaObject(Map.class), getCertFilePath(alipayPublicCert),
                        AlipayConfig.CHARSET, alipaySignType);

            }else{
                verifyResult = AlipaySignature.rsaCheckV1(jsonParams.toJavaObject(Map.class), alipayPublicKey, AlipayConfig.CHARSET, alipaySignType);
            }

            //验签失败
            if(!verifyResult){
                throw ResponseException.buildText("ERROR");
            }

            // 预授权类型订单进入预授权校验
            if (CS.PAY_WAY_CODE.ALI_PREJSAPI.equals(payOrder.getWayCode())
                    || CS.PAY_WAY_CODE.ALI_PREBAR.equals(payOrder.getWayCode())
                    || CS.PAY_WAY_CODE.ALI_PREQR.equals(payOrder.getWayCode())
            ) {
                return aliPrePay(payOrder, mchAppConfigContext, jsonParams);
            }

            //验签成功后判断上游订单状态
            ResponseEntity okResponse = textResp("SUCCESS");

            ChannelRetMsg result = new ChannelRetMsg();
            result.setChannelOrderId(jsonParams.getString("trade_no")); //渠道订单号
            result.setPlatformOrderNo(jsonParams.getString("trade_no"));
            result.setPlatformMchOrderNo(payOrder.getPayOrderId());
            result.setChannelUserId(jsonParams.getString("buyer_id")); //支付用户ID
            result.setResponseEntity(okResponse); //响应数据

            result.setChannelState(ChannelRetMsg.ChannelState.WAITING); // 默认支付中

            if("TRADE_SUCCESS".equals(jsonParams.getString("trade_status"))){
                result.setChannelState(ChannelRetMsg.ChannelState.CONFIRM_SUCCESS);

                // 支付宝用户实付金额
                if(StringUtils.isNotEmpty(jsonParams.getString("invoice_amount"))){
                    result.setUserpayAmount(AmountUtil.convertDollar2CentLong(jsonParams.getString("invoice_amount")));
                }

            }else if("TRADE_CLOSED".equals(jsonParams.getString("trade_status"))){
                result.setChannelState(ChannelRetMsg.ChannelState.CONFIRM_FAIL);

            }

            return result;
        } catch (Exception e) {
            log.error("error", e);
            throw ResponseException.buildText("ERROR");
        }
    }

    /** 支付宝预授权调起支付 **/
    public ChannelRetMsg aliPrePay(PayOrder payOrder, MchAppConfigContext mchAppConfigContext, JSONObject noticeJson) {
        ChannelRetMsg result = new ChannelRetMsg();
        result.setChannelState(ChannelRetMsg.ChannelState.WAITING); // 默认支付中
        //验签成功后判断上游订单状态
        result.setResponseEntity(textResp("FAIL")); //响应数据
        try {
            // 校验是否为预授权通知类型且操作成功
            if (!"fund_auth_freeze".equals(noticeJson.getString("notify_type")) || !"SUCCESS".equals(noticeJson.getString("status"))) {
                return result;
            }

            // 校验授权资金订单号
            String authNo = noticeJson.getString("auth_no");
            if (StringUtils.isEmpty(authNo)) {
                log.error("支付宝预授权订单通知，auth_no资金预授权订单号为空");
                return result;
            }

            AlipayTradePayRequest req = new AlipayTradePayRequest();
            AlipayTradePayModel model = new AlipayTradePayModel ();
            // 商户订单号
            model.setOutTradeNo(payOrder.getPayOrderId());
            // 订单总金额
            model.setTotalAmount(AmountUtil.convertCent2Dollar(payOrder.getAmount().toString()));
            // 订单标题
            model.setSubject(payOrder.getSubject());
            // 商家和支付宝签约的产品码，固定传PREAUTH_PAY
            model.setProductCode("PREAUTH_PAY");
            // 资金预授权单号
            model.setAuthNo(authNo);
            // 预授权确认模式 COMPLETE：转交易完成后解冻剩余冻结金额； NOT_COMPLETE：转交易完成后不解冻剩余冻结金额；
//            model.setAuthConfirmMode("COMPLETE");

            req.setBizModel(model);

            //统一放置 isv接口必传信息
            AlipayKit.putApiIsvInfo(mchAppConfigContext, req, model, payOrder.getIfCode());

            //调起支付宝 （如果异常， 将直接跑出   ChannelException ）
            AlipayTradePayResponse alipayResp = configContextQueryService.getAlipayClientWrapper(mchAppConfigContext, payOrder.getIfCode()).execute(req);

            if (alipayResp.isSuccess()) {

                result.setChannelOrderId(alipayResp.getTradeNo()); //渠道订单号
                result.setPlatformOrderNo(alipayResp.getTradeNo());
                result.setPlatformMchOrderNo(payOrder.getPayOrderId());
                result.setChannelUserId(alipayResp.getBuyerUserId()); //支付用户ID
                result.setResponseEntity(textResp("SUCCESS")); //响应数据

                result.setChannelState(ChannelRetMsg.ChannelState.CONFIRM_SUCCESS);
            }else {
                // 支付失败 金额解冻，返回订单支付失败
                boolean resultUnfreeze = aliPreUnfreeze(authNo, payOrder, mchAppConfigContext);
                // 解冻结果
                if (resultUnfreeze) {
                    // 解冻成功，返回订单支付失败
                    result.setChannelState(ChannelRetMsg.ChannelState.CONFIRM_FAIL);
                    result.setChannelErrCode(alipayResp.getSubCode());
                    result.setChannelErrMsg(alipayResp.getSubMsg());
                }else {
                    // 解冻失败则不返回订单失败，等待继续执行解冻
                }
            }

            return result;
        }catch (Exception e) {
            log.error("支付宝预授权交易接口异常：", e);
        }
        return result;
    }

    /** 支付宝预授权调起解冻 **/
    public boolean aliPreUnfreeze(String authNo, PayOrder payOrder, MchAppConfigContext mchAppConfigContext) {
        try {

            AlipayFundAuthOrderUnfreezeRequest req = new AlipayFundAuthOrderUnfreezeRequest();
            JSONObject bizContent = new JSONObject();

            // 资金预授权单号
            bizContent.put("auth_no", authNo);
            // 解冻请求流水号
            bizContent.put("out_request_no", SeqKit.genPayOrderId());
            // 本次操作解冻的金额，单位为：元（人民币），精确到小数点后两位。
            bizContent.put("amount", AmountUtil.convertCent2Dollar(payOrder.getAmount().toString()));
            // 备注
            bizContent.put("remark", "扣款失败，订单金额解冻");

            req.setBizContent(bizContent.toString());

            //调起支付宝 （如果异常， 将直接跑出   ChannelException ）
            AlipayFundAuthOrderUnfreezeResponse alipayResp = configContextQueryService.getAlipayClientWrapper(mchAppConfigContext, payOrder.getIfCode()).execute(req);

            // 支付成功返回成功参数
            if (alipayResp.isSuccess()) {
                log.info("支付宝订单：{}，预授权金额解冻成功", payOrder.getPayOrderId());
                return true;
            }else {
                log.info("支付宝订单：{}，预授权金额解冻失败", payOrder.getPayOrderId());
                return false;
            }

        }catch (Exception e) {
            log.error("支付宝预授权解冻接口异常：", e);
        }
        return false;
    }
}
