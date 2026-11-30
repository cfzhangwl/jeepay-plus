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
package com.jeequan.jeepay.thirdparty.channel.wxpay;

import com.github.binarywang.wxpay.bean.request.WxPayAuthcode2OpenidRequest;
import com.github.binarywang.wxpay.bean.result.BaseWxPayResult;
import com.github.binarywang.wxpay.bean.result.MyWxPayAuthcode2OpenidResult;
import com.github.binarywang.wxpay.exception.WxPayException;
import com.github.binarywang.wxpay.service.WxPayService;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.paychannel.IQueryOpenIdByBarcodeService;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.payorder.QueryOpenIdByBarcodeRQ;
import com.jeequan.jeepay.core.model.rqrs.payorder.QueryOpenIdByBarcodeRS;
import com.jeequan.jeepay.thirdparty.channel.wxpay.kits.WxpayKit;
import com.jeequan.jeepay.thirdparty.model.WxServiceWrapper;
import com.jeequan.jeepay.thirdparty.service.ConfigContextQueryService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/***
 * 微信条码换取 openId
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2024/1/23 15:47
 */
@Slf4j
@Service
public class WxpayQueryOpenIdByBarcodeService implements IQueryOpenIdByBarcodeService {

    @Autowired private ConfigContextQueryService configContextQueryService;

    @Override
    public QueryOpenIdByBarcodeRS query(String cloneIfCode, String wayCode, QueryOpenIdByBarcodeRQ queryOpenidByBarCodeRQ, MchAppConfigContext mchAppConfigContext) {

        try {

            WxServiceWrapper wxServiceWrapper = configContextQueryService.getWxServiceWrapper(mchAppConfigContext, cloneIfCode);

            WxPayAuthcode2OpenidRequest req = new WxPayAuthcode2OpenidRequest();

            //放置isv信息
            WxpayKit.putApiIsvInfo(mchAppConfigContext, req, cloneIfCode);

            req.setAuthCode(queryOpenidByBarCodeRQ.getBarCode());

            if(StringUtils.isNotEmpty(queryOpenidByBarCodeRQ.getSubAppId())){
                req.setSubAppId(queryOpenidByBarCodeRQ.getSubAppId());
            }

            // 重写wxjava方法
            WxPayService wxPayService = wxServiceWrapper.getWxPayService();
            req.checkAndSign(wxPayService.getConfig());
            String responseContent = wxPayService.post(wxPayService.getPayBaseUrl() + "/tools/authcodetoopenid", req.toXML(), false);
            MyWxPayAuthcode2OpenidResult resultByWx = BaseWxPayResult.fromXML(responseContent, MyWxPayAuthcode2OpenidResult.class);
            resultByWx.checkResult(wxPayService, req.getSignType(), true);

            QueryOpenIdByBarcodeRS result = new QueryOpenIdByBarcodeRS();
            result.setOpenId(resultByWx.getOpenid());
            result.setSubOpenId(resultByWx.getSubOpenid());
            return result;

        } catch (WxPayException e) {
            throw new BizException(StringUtils.defaultIfEmpty(e.getReturnMsg(), e.getErrCodeDes()));
        } catch (Exception e) {
            log.error("异常", e);
            throw new BizException("系统异常");
        }
    }

}
