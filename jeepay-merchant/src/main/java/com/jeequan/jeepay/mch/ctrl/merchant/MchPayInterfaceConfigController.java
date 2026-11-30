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
package com.jeequan.jeepay.mch.ctrl.merchant;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.components.mq.model.ResetIsvMchAppInfoConfigMQ;
import com.jeequan.jeepay.components.mq.vender.IMQSender;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.paychannel.aliaqfpaybiz.IAliaqfpayApiService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.DBApplicationConfig;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.params.aliaqfpay.AliaqfpayIsvParams;
import com.jeequan.jeepay.core.model.params.aliaqfpay.AliaqfpayIsvsubMchParams;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.MchApp;
import com.jeequan.jeepay.db.entity.MchInfo;
import com.jeequan.jeepay.db.entity.PayInterfaceConfig;
import com.jeequan.jeepay.db.entity.PayInterfaceDefine;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 商户支付接口配置类
 *
 * @author zhuxiao
 * @site https://www.jeequan.com
 * @date 2021-04-27 15:50
 */
@Slf4j
@RestController
@RequestMapping("/api/mch/payConfigs")
public class MchPayInterfaceConfigController extends CommonCtrl {

    @Autowired private PayInterfaceDefineService payInterfaceDefineService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private MchAppService mchAppService;
    @Autowired private SysConfigService sysConfigService;
    @Autowired private IMQSender mqSender;
    @Autowired private IConfigContextQueryService configContextQueryService;

    /**
     * @Author: ZhuXiao
     * @Description: 查询商户支付接口配置列表
     * @Date: 10:51 2021/5/13
    */
    @GetMapping
    public ApiRes list() {
        MchInfo mchInfo = mchInfoService.getById(getCurrentUser().getSysUser().getBelongInfoId());
        List<PayInterfaceDefine> list = payInterfaceConfigService.selectAllPayIfConfigListByAppId(getValStringRequired("appId"));

        for (PayInterfaceDefine define : list) {
            define.addExt("mchParams", mchInfo.getType() == CS.MCH_TYPE_NORMAL ? define.getNormalMchParams() : define.getIsvsubMchParams());
            define.setNormalMchParams(null);
            define.setIsvsubMchParams(null);
        }
        return ApiRes.ok(list);
    }


    /** 查询支付宝商户授权URL **/
    @GetMapping("/alipayIsvsubMchAuthUrls/{mchAppId}")
    public ApiRes queryAlipayIsvsubMchAuthUrl(@PathVariable String mchAppId) {

        MchApp mchApp = mchAppService.getById(mchAppId);

        if (mchApp == null || !mchApp.getMchNo().equals(getCurrentMchNo())) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }

        MchInfo mchInfo = mchInfoService.getById(mchApp.getMchNo());
        DBApplicationConfig dbApplicationConfig = sysConfigService.getDBApplicationConfig();
        String authUrl = dbApplicationConfig.genAlipayIsvsubMchAuthUrl(mchInfo.getIsvNo(), mchAppId);
        String authQrImgUrl = dbApplicationConfig.genScanImgUrl(authUrl);

        JSONObject result = new JSONObject();
        result.put("authUrl", authUrl);
        result.put("authQrImgUrl", authQrImgUrl);
        return ApiRes.ok(result);
    }


    /** 查询当前应用支持的支付接口 */
    @PreAuthorize("hasAuthority( 'ENT_DIVISION_RECEIVER_ADD' )")
    @RequestMapping(value="ifCodes/{appId}", method = RequestMethod.GET)
    public ApiRes getIfCodeByAppId(@PathVariable("appId") String appId) {

        if(mchAppService.count(MchApp.gw().eq(MchApp::getAppId, appId).eq(MchApp::getMchNo, getCurrentMchNo())) <= 0){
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
    @PreAuthorize("hasAuthority( 'AGREEMENT_PAGE_SIGN' )")
    @GetMapping("/alipayAgreementPageSign/{mchAppId}")
    public ApiRes alipayAgreementPageSign(@PathVariable String mchAppId) {

        MchApp mchApp = mchAppService.getById(mchAppId);
        // 权限判断
        if (!mchApp.getMchNo().equals(getCurrentMchNo())) {
            return ApiRes.fail(ApiCodeEnum.SYS_PERMISSION_ERROR);
        }

        AliaqfpayIsvParams aliaqfpayIsvParams = getIsvParams(mchApp.getMchNo());

        IAliaqfpayApiService aliaqfpayApiService = SpringBeansUtil.getBean(CS.IF_CODE.ALIAQFPAY + "ApiService", IAliaqfpayApiService.class);

        if (aliaqfpayApiService == null) {
            throw new BizException("支付宝安全发接口缺失");
        }

        // 获取签约页面
        String jumpUrl = aliaqfpayApiService.userAgreementPageSign(aliaqfpayIsvParams, mchAppId);

        return ApiRes.ok(jumpUrl);
    }

    /** 查询支付宝安全发签约结果 **/
    @PreAuthorize("hasAnyAuthority( 'USER_AGREEMENT_PAGE_SIGN', 'AGREEMENT_PAGE_SIGN' )")
    @GetMapping("/queryUserAgreementPageSign/{mchAppId}")
    public ApiRes queryUserAgreementPageSign(@PathVariable String mchAppId) {
        return updateAliaqfMch(mchAppId);
    }

    /** 记账本信息查询 **/
    @PreAuthorize("hasAnyAuthority( 'FUND_ACCOUNTBOOK_QUERY', 'AGREEMENT_PAGE_SIGN' )")
    @GetMapping("/fundAccountbookQuery/{mchAppId}")
    public ApiRes fundAccountbookQuery(@PathVariable String mchAppId) {

        MchApp mchApp = mchAppService.getById(mchAppId);
        // 权限判断
        if (!mchApp.getMchNo().equals(getCurrentMchNo())) {
            return ApiRes.fail(ApiCodeEnum.SYS_PERMISSION_ERROR);
        }

        IAliaqfpayApiService aliaqfpayApiService = SpringBeansUtil.getBean(CS.IF_CODE.ALIAQFPAY + "ApiService", IAliaqfpayApiService.class);
        if (aliaqfpayApiService == null) {
            throw new BizException("无支付宝安全发接口");
        }

        updateAliaqfMch(mchAppId);

        MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(mchApp.getMchNo(), mchApp.getAppId());

        // 查询记账本详情
        JSONObject accountBookInfo = aliaqfpayApiService.fundAccountbookQuery(mchAppConfigContext);
        return ApiRes.ok(accountBookInfo);
    }

    /** 资金转账页面 **/
    @PreAuthorize("hasAnyAuthority( 'FUND_TRANS_PAGE', 'AGREEMENT_PAGE_SIGN' )")
    @PostMapping("/fundTransPage/{mchAppId}")
    public ApiRes fundTransPage(@PathVariable String mchAppId) {

        MchApp mchApp = mchAppService.getById(mchAppId);

        // 充值金额
        Long transAmount = getAmountL("transAmount");

        // 权限判断
        if (!mchApp.getMchNo().equals(getCurrentMchNo())) {
            return ApiRes.fail(ApiCodeEnum.SYS_PERMISSION_ERROR);
        }

        AliaqfpayIsvParams aliaqfpayIsvParams = getIsvParams(mchApp.getMchNo());

        IAliaqfpayApiService aliaqfpayApiService = SpringBeansUtil.getBean(CS.IF_CODE.ALIAQFPAY + "ApiService", IAliaqfpayApiService.class);

        if (aliaqfpayApiService == null) {
            throw new BizException("无支付宝安全发接口");
        }

        // 资金转账页面
        String transPage = aliaqfpayApiService.fundTransPage(aliaqfpayIsvParams, mchAppId, getCurrentMchNo(), transAmount);
        return ApiRes.ok(transPage);
    }

    /**
     * @author: xiaoyu
     * @date: 2023/4/5 11:34
     * @describe: 获取支付宝安全发服务商参数
     */
    private AliaqfpayIsvParams getIsvParams(String mchNo) {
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

    private ApiRes updateAliaqfMch(String mchAppId) {
        MchApp mchApp = mchAppService.getById(mchAppId);
        // 权限判断
        if (!mchApp.getMchNo().equals(getCurrentMchNo())) {
            return ApiRes.fail(ApiCodeEnum.SYS_PERMISSION_ERROR);
        }

        MchInfo mchInfo = mchInfoService.getById(getCurrentMchNo());
        if (MchInfo.TYPE_ISVSUB != mchInfo.getType()) {
            throw new BizException("仅支持特约商户");
        }

        AliaqfpayIsvParams aliaqfpayIsvParams = (AliaqfpayIsvParams) configContextQueryService.queryIsvParams(mchInfo.getIsvNo(), CS.IF_CODE.ALIAQFPAY);
        if (aliaqfpayIsvParams == null) {
            JSONObject isvReturnJson = new JSONObject();
            isvReturnJson.put("isvConfigIsOpen", "hide");
            log.info("{}当前代理商未配置安全发参数", mchInfo.getIsvNo());
            return ApiRes.ok(isvReturnJson);
        }

        // 商户应用配置是否开启；如果当前应用配置
        PayInterfaceConfig infoIdAndIfCode = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.MCH_APP, mchApp.getAppId(), CS.IF_CODE.ALIAQFPAY);
        if (infoIdAndIfCode == null || infoIdAndIfCode.getState() != CS.YES) {
            JSONObject buttonJson = new JSONObject();
            buttonJson.put("isShowButton", "hide");
            log.info("{}当前商户应用未开启安全发配置", mchApp.getAppId());
            return ApiRes.ok(buttonJson);
        }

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

        // 更新保存该应用配置
        AliaqfpayIsvsubMchParams mchParams = new AliaqfpayIsvsubMchParams();
        mchParams.setAgreementNo(agreementNo);
        mchParams.setAccountBookId(accountBookId);

        // 配置信息为空时，不操作保存更新
        if (StringUtils.isNotEmpty(agreementNo) || StringUtils.isNotEmpty(accountBookId)) {
            PayInterfaceConfig config = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.MCH_APP, mchAppId, CS.IF_CODE.ALIAQFPAY);
            if (config != null) {

                // 配置参数不为空不做更新处理
                AliaqfpayIsvsubMchParams dbMchParams = JSONObject.parseObject(config.getIfParams(), AliaqfpayIsvsubMchParams.class);
                // 签约码、记账本ID不为空时直接返回数据
                if (dbMchParams != null && StringUtils.isNotEmpty(dbMchParams.getAgreementNo()) && StringUtils.isNotEmpty(dbMchParams.getAccountBookId())) {
                    return ApiRes.ok(dbMchParams);
                }

                config.setIfParams(JSONObject.toJSONString(mchParams));

            }else {
                config = new PayInterfaceConfig();
                // 账号类型 商户应用类型
                config.setInfoType(CS.SYS_ROLE_TYPE.MCH_APP);
                // 商户appId
                config.setInfoId(mchAppId);
                // 支付接口代码
                config.setIfCode(CS.IF_CODE.ALIAQFPAY);
                // 接口配置参数
                config.setIfParams(JSONObject.toJSONString(mchParams));
            }
            boolean result = payInterfaceConfigService.saveOrUpdate(config);
            if (!result) {
                return ApiRes.fail(ApiCodeEnum.SYSTEM_ERROR, "请联系开发人员");
            }

            // 推送修改应用消息
            mqSender.send(ResetIsvMchAppInfoConfigMQ.build(ResetIsvMchAppInfoConfigMQ.RESET_TYPE_MCH_APP, null, mchApp.getMchNo(), mchAppId));
        }
        return ApiRes.ok(mchParams);

    }

}
