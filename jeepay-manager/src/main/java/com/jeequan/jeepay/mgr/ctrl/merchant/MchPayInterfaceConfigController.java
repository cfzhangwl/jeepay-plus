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
package com.jeequan.jeepay.mgr.ctrl.merchant;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.paychannel.aliaqfpaybiz.IAliaqfpayApiService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.DBApplicationConfig;
import com.jeequan.jeepay.core.model.params.aliaqfpay.AliaqfpayIsvParams;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.MchApp;
import com.jeequan.jeepay.db.entity.MchInfo;
import com.jeequan.jeepay.db.entity.PayInterfaceConfig;
import com.jeequan.jeepay.db.entity.PayInterfaceDefine;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * 商户支付接口管理类
 *
 * @author zhuxiao
 * @site https://www.jeequan.com
 * @date 2021-04-27 15:50
 */
@RestController
@RequestMapping("/api/mch/payConfigs")
public class MchPayInterfaceConfigController extends CommonCtrl {

    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private PayInterfaceDefineService payInterfaceDefineService;
    @Autowired private MchAppService mchAppService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private SysConfigService sysConfigService;
    @Autowired private IConfigContextQueryService configContextQueryService;


    /** 查询支付宝商户授权URL **/
    @GetMapping("/alipayIsvsubMchAuthUrls/{mchAppId}")
    public ApiRes queryAlipayIsvsubMchAuthUrl(@PathVariable String mchAppId) {

        MchApp mchApp = mchAppService.getById(mchAppId);
        MchInfo mchInfo = mchInfoService.getById(mchApp.getMchNo());
        DBApplicationConfig dbApplicationConfig = sysConfigService.getDBApplicationConfig();
        String authUrl = dbApplicationConfig.genAlipayIsvsubMchAuthUrl(mchInfo.getIsvNo(), mchAppId);
        String authQrImgUrl = dbApplicationConfig.genScanImgUrl(authUrl);

        JSONObject result = new JSONObject();
        result.put("authUrl", authUrl);
        result.put("authQrImgUrl", authQrImgUrl);
        return ApiRes.ok(result);
    }

    /** 查询当前应用支持的支付接口
     *  使用功能：  新增分账用户
     * */
    @PreAuthorize("hasAuthority( 'ENT_DIVISION_RECEIVER_ADD' )")
    @RequestMapping(value="ifCodes/{appId}", method = RequestMethod.GET)
    public ApiRes getIfCodeByAppId(@PathVariable("appId") String appId) {

        if(mchAppService.count(MchApp.gw().eq(MchApp::getAppId, appId)) <= 0){
            throw new BizException("商户应用不存在");
        }

        Set<String> result = new HashSet<>();

        payInterfaceConfigService.list(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode)
                .eq(PayInterfaceConfig::getState, CS.PUB_USABLE)
                .eq(PayInterfaceConfig::getInfoId, appId)
                .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.MCH_APP)
        ).stream().forEach(r -> result.add(r.getIfCode()));

        if(result.isEmpty()){
            return ApiRes.ok(new ArrayList<>());
        }

        return ApiRes.ok(payInterfaceDefineService.list(PayInterfaceDefine.gw()
                .select(PayInterfaceDefine::getIfCode, PayInterfaceDefine::getIfName, PayInterfaceDefine::getIcon, PayInterfaceDefine::getBgColor)
                .in(PayInterfaceDefine::getIfCode, result))
        );
    }

    /** 支付宝安全发签约页面 **/
    @GetMapping("/alipayAgreementPageSign/{mchAppId}")
    public ApiRes alipayAgreementPageSign(@PathVariable String mchAppId) {

        MchApp mchApp = mchAppService.getById(mchAppId);
        AliaqfpayIsvParams aliaqfpayIsvParams = applyCheck(mchApp.getMchNo());

        IAliaqfpayApiService aliaqfpayApiService = SpringBeansUtil.getBean(CS.IF_CODE.ALIAQFPAY + "ApiService", IAliaqfpayApiService.class);

        if (aliaqfpayApiService == null) {
            throw new BizException("无支付宝安全发接口");
        }

        // 1.获取签约页面
        String jumpUrl = aliaqfpayApiService.userAgreementPageSign(aliaqfpayIsvParams, mchAppId);

        return ApiRes.ok(jumpUrl);
    }

    /** 查询支付宝安全发签约结果 **/
    @GetMapping("/queryUserAgreementPageSign/{mchAppId}")
    public ApiRes queryUserAgreementPageSign(@PathVariable String mchAppId) {

        MchApp mchApp = mchAppService.getById(mchAppId);
        AliaqfpayIsvParams aliaqfpayIsvParams = applyCheck(mchApp.getMchNo());

        IAliaqfpayApiService aliaqfpayApiService = SpringBeansUtil.getBean(CS.IF_CODE.ALIAQFPAY + "ApiService", IAliaqfpayApiService.class);

        if (aliaqfpayApiService == null) {
            throw new BizException("无支付宝安全发接口");
        }

        // 1.查询签约结果
        String agreementNo = aliaqfpayApiService.queryUserAgreementPageSign(aliaqfpayIsvParams, mchAppId);

        String accountBookId = "";
        if (StringUtils.isNotEmpty(agreementNo)) {
            // 2.资金记账本开通
            accountBookId = aliaqfpayApiService.fundAccountbookCreate(aliaqfpayIsvParams, mchAppId, mchApp.getMchNo(), agreementNo);
        }

        JSONObject result = new JSONObject();
        result.put("agreementNo", agreementNo);
        result.put("accountBookId", accountBookId);

        return ApiRes.ok(result);
    }

    private AliaqfpayIsvParams applyCheck(String mchNo) {
        MchInfo mchInfo = mchInfoService.getById(mchNo);
        if (MchInfo.TYPE_ISVSUB != mchInfo.getType()) {
            throw new BizException("仅支持特约商户");
        }

        AliaqfpayIsvParams isvParams = (AliaqfpayIsvParams) configContextQueryService.queryIsvParams(mchInfo.getIsvNo(), CS.IF_CODE.ALIAQFPAY);
        if (isvParams == null) {
            throw new BizException("服务商未配置参数，请联系平台处理！");
        }
        return isvParams;
    }
}
