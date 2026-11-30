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
import com.alipay.api.domain.AlipayFundAuthOperationDetailQueryModel;
import com.alipay.api.domain.AlipayTradePayModel;
import com.alipay.api.domain.AlipayTradeQueryModel;
import com.alipay.api.request.AlipayFundAuthOperationDetailQueryRequest;
import com.alipay.api.request.AlipayFundAuthOrderUnfreezeRequest;
import com.alipay.api.request.AlipayTradePayRequest;
import com.alipay.api.request.AlipayTradeQueryRequest;
import com.alipay.api.response.AlipayFundAuthOperationDetailQueryResponse;
import com.alipay.api.response.AlipayFundAuthOrderUnfreezeResponse;
import com.alipay.api.response.AlipayTradePayResponse;
import com.alipay.api.response.AlipayTradeQueryResponse;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.PayOrder;
import com.jeequan.jeepay.core.interfaces.paychannel.IPayOrderQueryService;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.core.utils.SeqKit;
import com.jeequan.jeepay.thirdparty.service.ConfigContextQueryService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/*
* 支付宝 查单接口实现类
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/6/8 17:20
*/
@Slf4j
@Service
public class AlipayPayOrderQueryService implements IPayOrderQueryService {

    @Autowired private ConfigContextQueryService configContextQueryService;

    @Override
    public ChannelRetMsg query(PayOrder payOrder, MchAppConfigContext mchAppConfigContext){

        // 支付宝预授权支付方式
        if (CS.PAY_WAY_CODE.ALI_PREJSAPI.equals(payOrder.getWayCode())
                || CS.PAY_WAY_CODE.ALI_PREBAR.equals(payOrder.getWayCode())
                || CS.PAY_WAY_CODE.ALI_PREQR.equals(payOrder.getWayCode())
        ) {
            return aliPrePay(payOrder, mchAppConfigContext);
        }

        AlipayTradeQueryRequest req = new AlipayTradeQueryRequest();

        // 商户订单号，商户网站订单系统中唯一订单号，必填
        AlipayTradeQueryModel model = new AlipayTradeQueryModel();
        model.setOutTradeNo(payOrder.getPayOrderId());
        req.setBizModel(model);

        //通用字段
        AlipayKit.putApiIsvInfo(mchAppConfigContext, req, model, payOrder.getIfCode());

        AlipayTradeQueryResponse resp = configContextQueryService.getAlipayClientWrapper(mchAppConfigContext, payOrder.getIfCode()).execute(req);
        String result = resp.getTradeStatus();

        if("TRADE_SUCCESS".equals(result)) {
            return ChannelRetMsg.confirmSuccess(resp.getTradeNo(), resp.getTradeNo(), payOrder.getPayOrderId());  //支付成功
        }else if("WAIT_BUYER_PAY".equals(result)) {
            return ChannelRetMsg.waiting(); //支付中
        }
        return ChannelRetMsg.waiting(); //支付中
    }


    /** 支付宝预授权调起支付 **/
    public ChannelRetMsg aliPrePay(PayOrder payOrder, MchAppConfigContext mchAppConfigContext) {
        try {

            // 获取资金预授权单号
            String authNo = aliPreAuthNoQuery(payOrder, mchAppConfigContext);
            if (StringUtils.isEmpty(authNo)) {
                return ChannelRetMsg.waiting(); //支付中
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

            // 支付成功返回成功参数
            if (alipayResp.isSuccess()) {
                return ChannelRetMsg.confirmSuccess(alipayResp.getTradeNo(), alipayResp.getTradeNo(), payOrder.getPayOrderId());  //支付成功
            }else {
                // 支付失败 金额解冻，返回订单支付失败
                boolean resultUnfreeze = aliPreUnfreeze(authNo, payOrder, mchAppConfigContext);
                // 解冻结果
                if (resultUnfreeze) {
                    // 解冻成功，返回订单支付失败
                    return ChannelRetMsg.confirmFail(alipayResp.getSubCode(), alipayResp.getSubMsg());
                }else {
                    // 解冻失败则不返回订单失败，等待继续执行解冻
                }
            }

        }catch (Exception e) {
            log.error("支付宝预授权交易接口异常：", e);
        }
        return ChannelRetMsg.waiting(); //支付中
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

    /** 支付宝预授权调起支付 **/
    public String aliPreAuthNoQuery(PayOrder payOrder, MchAppConfigContext mchAppConfigContext) {
        String respAuthNo = "";
        try {
            AlipayFundAuthOperationDetailQueryRequest req = new AlipayFundAuthOperationDetailQueryRequest();
            AlipayFundAuthOperationDetailQueryModel model = new AlipayFundAuthOperationDetailQueryModel();
            // 商户订单号
            model.setOutOrderNo(payOrder.getPayOrderId());
            model.setOutRequestNo(payOrder.getPayOrderId());

            req.setBizModel(model);

            //统一放置 isv接口必传信息
            AlipayKit.putApiIsvInfo(mchAppConfigContext, req, model, payOrder.getIfCode());

            //调起支付宝 （如果异常， 将直接跑出   ChannelException ）
            AlipayFundAuthOperationDetailQueryResponse alipayResp = configContextQueryService.getAlipayClientWrapper(mchAppConfigContext, payOrder.getIfCode()).execute(req);

            if (alipayResp.isSuccess()) {
                respAuthNo = alipayResp.getAuthNo();
            }

        }catch (Exception e) {
            log.error("支付宝预授权交易查询预授权订单号接口异常：", e);
        }
        return respAuthNo;
    }

}
