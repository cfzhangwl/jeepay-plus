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
package com.jeequan.jeepay.mch.ctrl.payment;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.JeepayClient;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.jwt.JWTPayload;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.DBApplicationConfig;
import com.jeequan.jeepay.core.utils.SeqKit;
import com.jeequan.jeepay.db.entity.MchApp;
import com.jeequan.jeepay.db.entity.MchStoreDevice;
import com.jeequan.jeepay.db.entity.PayOrder;
import com.jeequan.jeepay.exception.JeepayException;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.mch.ctrl.paytest.PaytestController;
import com.jeequan.jeepay.model.DeviceInfo;
import com.jeequan.jeepay.request.PayOrderCreateRequest;
import com.jeequan.jeepay.response.PayOrderCreateResponse;
import com.jeequan.jeepay.service.impl.MchAppService;
import com.jeequan.jeepay.service.impl.MchStoreService;
import com.jeequan.jeepay.service.impl.SysConfigService;
import com.jeequan.jeepay.service.impl.SysUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/*
* 支付测试类
*
* @author zx
* @site https://www.jeequan.com
* @date 2021/6/22 9:43
*/
@RestController
@RequestMapping("/api/pay/app")
public class AppPaymentController extends CommonCtrl {

    @Autowired private MchAppService mchAppService;
    @Autowired private SysConfigService sysConfigService;
    @Autowired private MchStoreService mchStoreService;
    @Autowired private SysUserService sysUserService;

    /** 商户APP、刷脸设备下单接口 **/
    @PostMapping
    public ApiRes doPay() {

        //获取请求参数
        Long amount = getRequiredAmountL("amount");
        String wayCode = getValStringRequired("wayCode");

        // 前端明确了支付参数的类型 payDataType
        String payDataType = getValString("payDataType");
        String authCode = getValString("authCode");

        // 收银员ID
        Long storeUserId = getCurrentUser().getSysUserId();

        PayOrderCreateRequest orderCreateRequest = new PayOrderCreateRequest();
        PaytestController.PayOrderCreateReqModelAddStoreId model = new PaytestController.PayOrderCreateReqModelAddStoreId();
        model.setPas(SysConfigService.PLATFORM_API_SECRET); // 通信秘钥
        orderCreateRequest.setBizModel(model);

        Long storeId = getValLong("storeId");
        String appId = getValString("appId");

        // 刷脸设备，设置其门店、应用、设备信息
        if (JWTPayload.LOGIN_PAGE_TYPE.FACE_APP.equals(getCurrentUser().getLoginType())) {
            MchStoreDevice mchStoreDevice = sysUserService.checkFaceApp(getCurrentUser().getSysUser(), request.getHeader(CS.FACE_DEVICE_NAME));

            DeviceInfo deviceInfo = new DeviceInfo();
            deviceInfo.setDeviceNo(mchStoreDevice.getDeviceNo());
            deviceInfo.setProvider(mchStoreDevice.getProvider());
            deviceInfo.setDeviceType(PayOrder.DEVICE_TYPE_FACE_APP);
            model.setDeviceInfo(deviceInfo); // 设备信息

            storeId = mchStoreDevice.getStoreId(); // 门店
            appId = mchStoreDevice.getAppId(); // 应用
        }

        if (storeId == null) {
            storeId = mchStoreService.queryDefaultStore(getCurrentMchNo()).getStoreId(); // 默认门店
        }

        MchApp mchApp; // 商户应用
        if (StringUtils.isBlank(appId)) {
            // 商户默认应用
            mchApp = mchAppService.getDefaultApp(getCurrentMchNo());
        }else {
            mchApp = mchAppService.getById(appId);
        }
        if(mchApp == null || mchApp.getState() != CS.PUB_USABLE){
            throw new BizException("应用不存在或不可用");
        }

        model.setStoreId(storeId); // 门店ID
        model.setStoreUserId(storeUserId); // 收银员ID
        model.setMchNo(getCurrentMchNo()); // 商户号
        model.setAppId(mchApp.getAppId());
        model.setMchOrderNo(SeqKit.genMhoOrderId());
        model.setWayCode(wayCode);
        model.setAmount(amount);
        model.setCurrency("CNY");
        model.setClientIp(getClientIp());
        model.setSubject("[" + getCurrentMchNo() + "商户APP收银]");
        model.setBody("[" + getCurrentMchNo() + "商户APP收银]");
        model.setSellerRemark(getValString("sellerRemark")); // 卖家备注

        DBApplicationConfig dbApplicationConfig = sysConfigService.getDBApplicationConfig();

        model.setNotifyUrl(dbApplicationConfig.getMchSiteUrl() + "/api/anon/paytestNotify/payOrder"); //回调地址

        //设置扩展参数
        JSONObject extParams = new JSONObject();
        if(StringUtils.isNotEmpty(payDataType)) {
            extParams.put("payDataType", payDataType.trim());
        }
        if(StringUtils.isNotEmpty(authCode)) {
            extParams.put("authCode", authCode.trim());
        }
        model.setChannelExtra(extParams.toString());

        JeepayClient jeepayClient = new JeepayClient(dbApplicationConfig.getPaySiteUrl(), mchApp.getAppSecret());

        try {
            PayOrderCreateResponse response = jeepayClient.execute(orderCreateRequest);
            if(response.getCode() != 0){
                throw new BizException(response.getMsg());
            }
            return ApiRes.ok(response.get());
        } catch (JeepayException e) {
            throw new BizException(e.getMessage());
        }
    }

}
