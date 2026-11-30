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

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeequan.jeepay.JeepayClient;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.MchInfo;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.paychannel.IDivisionService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.division.CustomerDivisionReceiver;
import com.jeequan.jeepay.core.model.division.DivisionAccountBalanceQueryRes;
import com.jeequan.jeepay.core.model.division.DivisionParams;
import com.jeequan.jeepay.core.model.mchconfig.MchDivisionConfig;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SeqKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.exception.JeepayException;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.model.BalanceDivisionExecReqModel;
import com.jeequan.jeepay.request.BalanceDivisionExecRequest;
import com.jeequan.jeepay.response.BalanceDivisionExecResponse;
import com.jeequan.jeepay.service.impl.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/***
* 余额分账管理类
*
* @author zx
* @site https://www.jeequan.com
* @date 2025/1/6 16:45
*/
@RestController
@RequestMapping("/api/division/account")
@Slf4j
public class DivisionAccountController extends CommonCtrl {

    @Autowired private IConfigContextQueryService configContextQueryService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private MchConfigService mchConfigService;
    @Autowired private DivisionReceiverService divisionReceiverService;
    @Autowired private PayOrderDivisionRecordService payOrderDivisionRecordService;

    /**
     * 余额分账账户列表
     */
    @PreAuthorize("hasAuthority('ENT_DIVISION_BALANCE_ACCOUNT_LIST')")
    @GetMapping
    public ApiRes list() {
        String mchNo = getValString("mchNo");
        String appId = getValString("appId");
        String ifCode = getValString("ifCode");

        // 查询条件：支付接口为 启用状态 && 支持余额分账 && 开启余额分账
        List<PayInterfaceDefine> ifDefines = payInterfaceDefineService.list(PayInterfaceDefine.gw()
                .select(PayInterfaceDefine::getIfCode)
                .eq(StringUtils.isNotBlank(ifCode), PayInterfaceDefine::getIfCode, ifCode)
                .eq(PayInterfaceDefine::getState, CS.YES)
                .eq(PayInterfaceDefine::getIsSupportBalanceDivision, CS.YES)
                .eq(PayInterfaceDefine::getIsOpenBalanceDivision, CS.YES)
        );
        if (CollUtil.isEmpty(ifDefines)) {
            return ApiRes.page(new Page(getPageIndex(), getPageSize(), 0));
        }
        Set<String> ifCodeSet = ifDefines.stream().map(PayInterfaceDefine::getIfCode).collect(Collectors.toSet());

        // 筛选：服务商开启余额分账
        List<PayInterfaceConfig> isvPayInterfaceConfigList = payInterfaceConfigService.list(PayInterfaceConfig.gw()
                .select(PayInterfaceConfig::getId, PayInterfaceConfig::getIfCode, PayInterfaceConfig::getInfoId, PayInterfaceConfig::getDivisionParams)
                .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
                .eq(PayInterfaceConfig::getState, CS.YES)
                .isNotNull(PayInterfaceConfig::getIfParams)
                .isNotNull(PayInterfaceConfig::getDivisionParams)
                .ne(PayInterfaceConfig::getDivisionParams, "")
                .in(PayInterfaceConfig::getIfCode, ifCodeSet)
        );
        if (CollUtil.isEmpty(isvPayInterfaceConfigList)) {
            return ApiRes.page(new Page(getPageIndex(), getPageSize(), 0));
        }

        // 已开启 余额分账的服务商号支付参数配置ID集合
        Set<Long> payConfigIdSet = new HashSet<>();
        Set<String> isvNoSet = new HashSet<>();
        for (PayInterfaceConfig isvConfig : isvPayInterfaceConfigList) {
            DivisionParams divisionParams = JSONObject.parseObject(isvConfig.getDivisionParams(), DivisionParams.class);
            if (divisionParams != null && divisionParams.getIsOpenIsvBalanceDivision() != null && divisionParams.getIsOpenIsvBalanceDivision() == CS.YES) {
                payConfigIdSet.add(isvConfig.getId());
                isvNoSet.add(isvConfig.getInfoId());
            }
        }
        if (CollUtil.isEmpty(payConfigIdSet)) {
            return ApiRes.page(new Page(getPageIndex(), getPageSize(), 0));
        }

        // 过滤开启余额分账配置的商户
        Set<String> mchNoSet = mchInfoService.list(com.jeequan.jeepay.db.entity.MchInfo.gw()
                .select(MchInfo::getMchNo)
                .in(MchInfo::getIsvNo, isvNoSet)
                .eq(MchInfo::getState, CS.YES)
                .eq(StringUtils.isNotBlank(mchNo), MchInfo::getMchNo, mchNo)
        ).stream().map(MchInfo::getMchNo).collect(Collectors.toSet());
        if (CollUtil.isEmpty(mchNoSet)) {
            return ApiRes.page(new Page(getPageIndex(), getPageSize(), 0));
        }

        List<MchConfig> divisionConfigList = mchConfigService.list(MchConfig.gw()
                .eq(MchConfig::getConfigKey, "divisionConfig")
                .in(MchConfig::getMchNo, mchNoSet)
        );
        if (CollUtil.isEmpty(divisionConfigList)) {
            return ApiRes.page(new Page(getPageIndex(), getPageSize(), 0));
        }

        // 重置为开启余额分账的商户号集合
        mchNoSet = new HashSet<>();
        for (MchConfig mchConfig : divisionConfigList) {
            if(mchConfig != null && StringUtils.isNotBlank(mchConfig.getConfigVal())){
                MchDivisionConfig mchDivisionConfig = JSON.parseObject(mchConfig.getConfigVal(), MchDivisionConfig.class);
                if (mchDivisionConfig != null && mchDivisionConfig.getMchDivisionEntFlag() != null && mchDivisionConfig.getMchDivisionEntFlag() == CS.YES
                        && mchDivisionConfig.getMchBalanceDivisionEntFlag() != null && mchDivisionConfig.getMchBalanceDivisionEntFlag() == CS.YES) {
                    mchNoSet.add(mchConfig.getMchNo());
                }
            }
        }
        if (CollUtil.isEmpty(mchNoSet)) {
            return ApiRes.page(new Page(getPageIndex(), getPageSize(), 0));
        }

        appId = StringUtils.isBlank(appId) ? null : appId;
        IPage<PayInterfaceConfig> payInterfaceConfigIPage = payInterfaceConfigService.queryPage(getIPage(), payConfigIdSet, appId, mchNoSet);
        if (CollUtil.isEmpty(payInterfaceConfigIPage.getRecords())) {
            return ApiRes.page(payInterfaceConfigIPage);
        }

        for (PayInterfaceConfig payInterfaceConfig : payInterfaceConfigIPage.getRecords()) {
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(payInterfaceConfig.getInfoId());
            payInterfaceConfig.addExt("appId", mchAppConfigContext.getMchApp().getAppId());
            payInterfaceConfig.addExt("appName", mchAppConfigContext.getMchApp().getAppName());
            payInterfaceConfig.addExt("mchNo", mchAppConfigContext.getMchNo());
            payInterfaceConfig.addExt("mchName", mchAppConfigContext.getMchInfo().getMchName());

            try {
                // 查询结算接口是否存在
                IDivisionService divisionService =
                        SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(payInterfaceConfig.getIfCode()) + "DivisionService", IDivisionService.class);
                // 提现接口实现不存在
                if(divisionService == null){
                    throw new BizException(payInterfaceConfig.getIfCode() + "不支持分账");
                }

                com.jeequan.jeepay.core.entity.MchDivisionReceiver mchDivisionReceiver = new com.jeequan.jeepay.core.entity.MchDivisionReceiver();
                mchDivisionReceiver.setIfCode(payInterfaceConfig.getIfCode());

                if (JeepayKit.getIfCodeOrigin(payInterfaceConfig.getIfCode()).equals(CS.IF_CODE.YEEPAY)){
                    mchDivisionReceiver.setChannelAccnoScene("BALANCE");
                }

                DivisionAccountBalanceQueryRes queryRes = divisionService.queryBalanceAmount(mchDivisionReceiver, mchAppConfigContext);
                payInterfaceConfig.addExt("channelMchId", queryRes.getChannelMchNo());
                payInterfaceConfig.addExt("currentBalance", queryRes.getBalanceAmount());
            }catch (Exception e) {
                log.error("查询分账账户余额失败，ifCode={}，mchNo={}，appId={}", payInterfaceConfig.getIfCode(), mchAppConfigContext.getMchNo(), payInterfaceConfig.getInfoId());
            }
        }

        setIfName(payInterfaceConfigIPage.getRecords());
        return ApiRes.page(payInterfaceConfigIPage);
    }

    /**  余额分账 分账预览 */
    @PreAuthorize("hasAnyAuthority( 'ENT_DIVISION_BALANCE_CALL' )")
    @PostMapping("/preview")
    public ApiRes preview() {

        String receivers = getValStringRequired("receivers");
        String channelMchNo = getValStringRequired("channelMchNo");
        String ifCode = getValStringRequired("ifCode");
        String appId = getValStringRequired("appId");

        // 验证账号是否合法
        List<CustomerDivisionReceiver> receiverList = divisionReceiverService.checkReceivers(appId, ifCode, null,
                receivers, getValString("remark"), channelMchNo);
        if (CollUtil.isEmpty(receiverList)) {
            throw new BizException("分账接收方账号列表不能为空");
        }
        Long totalAmount = 0L;
        for (CustomerDivisionReceiver customerDivisionReceiver : receiverList) {
            totalAmount += customerDivisionReceiver.getDivisionAmount();
        }

        // 商户配置信息
        MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(appId);
        if(mchAppConfigContext == null){
            throw new BizException("获取商户应用信息失败");
        }

        // 查询&过滤 所有的分账接收对象
        List<DivisionReceiver> allReceiver = divisionReceiverService.buildBalanceDivisionReceivers(receiverList, ifCode, mchAppConfigContext.getMchNo());
        // 全部可用的接收方 与 用户传入的接收方 数量不一致
        if (CollUtil.isEmpty(allReceiver) || allReceiver.size() != receiverList.size()) {
            throw new BizException("receivers包含不可用的接收方账号");
        }

        // 所有的分账列表
        List<PayOrderDivisionRecord> recordList = new ArrayList<>();

        // 生成分账记录
        String batchOrderId = SeqKit.genDivisionBatchId();
        String mchDivisionNo = IdUtil.fastSimpleUUID();
        for (DivisionReceiver receiver : allReceiver) {
            PayOrderDivisionRecord record = payOrderDivisionRecordService.genRecord4BalanceDivision(batchOrderId, mchAppConfigContext, receiver,
                    ifCode, totalAmount, mchDivisionNo);
            recordList.add(record);
        }

        // 总订单金额
        long totalOrderAmount = 0;
        // 总基数金额
        long totalBaseAmount = 0;

        JSONObject result = new JSONObject();
        result.put("totalAmount", totalAmount);
        result.put("totalOrderAmount", totalOrderAmount);
        result.put("totalBaseAmount", totalBaseAmount);
        result.put("records", recordList);

        return ApiRes.ok(result);
    }

    /** 发起余额分账 **/
    @PreAuthorize("hasAuthority('ENT_DIVISION_BALANCE_CALL')")
    @PostMapping("/exec")
    public ApiRes division() {

        String receivers = getValStringRequired("receivers");
        String channelMchNo = getValStringRequired("channelMchNo");
        String ifCode = getValStringRequired("ifCode");
        String appId = getValStringRequired("appId");

        // 验证账号是否合法
        List<CustomerDivisionReceiver> receiverList = divisionReceiverService.checkReceivers(appId, ifCode, null,
                receivers, getValString("remark"), channelMchNo);
        if (CollUtil.isEmpty(receiverList)) {
            throw new BizException("分账接收方账号列表不能为空");
        }
        Long totalAmount = 0L;
        for (CustomerDivisionReceiver customerDivisionReceiver : receiverList) {
            totalAmount += customerDivisionReceiver.getDivisionAmount();
        }

        // 商户配置信息
        MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(appId);
        if(mchAppConfigContext == null){
            throw new BizException("获取商户应用信息失败");
        }

        BalanceDivisionExecRequest balanceDivisionExecRequest = new BalanceDivisionExecRequest();
        BalanceDivisionExecReqModel model = new BalanceDivisionExecReqModel();
        balanceDivisionExecRequest.setBizModel(model);
        model.setPas(SysConfigService.PLATFORM_API_SECRET);
        model.setAppId(appId);
        model.setMchNo(mchAppConfigContext.getMchNo());
        model.setIfCode(ifCode);
        model.setTotalAmount(totalAmount);
        model.setMchDivisionNo(IdUtil.fastSimpleUUID());
        model.setReceivers(JSONArray.toJSONString(receiverList));

        JeepayClient jeepayClient = new JeepayClient(sysConfigService.getDBApplicationConfig().getPaySiteUrl(), mchAppConfigContext.getMchApp().getAppSecret());

        try {
            BalanceDivisionExecResponse response = jeepayClient.execute(balanceDivisionExecRequest);
            if (response.getCode() != 0) {
                throw new BizException(response.getMsg());
            }
            if (response.get().getState() == 2) {
                throw new BizException(response.get().getErrMsg());
            }
            return ApiRes.ok(response.get());
        } catch (JeepayException e) {
            throw new BizException(e.getMessage());
        }
    }

}
