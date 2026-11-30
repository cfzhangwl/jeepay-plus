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
package com.jeequan.jeepay.mgr.ctrl.order;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.MchInfo;
import com.jeequan.jeepay.core.entity.SysUser;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.paychannel.IChannelAccountService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.cashout.CashoutParams;
import com.jeequan.jeepay.core.model.cashout.CashoutRetMsg;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SeqKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.ChannelAccountCashoutRecord;
import com.jeequan.jeepay.db.entity.PayInterfaceConfig;
import com.jeequan.jeepay.db.entity.PayInterfaceDefine;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.ChannelAccountCashoutRecordService;
import com.jeequan.jeepay.service.impl.PayInterfaceConfigService;
import cn.hutool.core.lang.Pair;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/***
* 渠道提现记录管理类
*
* @author zx
* @site https://www.jeequan.com
* @date 2022/3/23 16:45
*/
@RestController
@RequestMapping("/api/channel/cashouts")
@Slf4j
public class ChannelCashoutRecordController extends CommonCtrl {

    @Autowired private ChannelAccountCashoutRecordService channelAccountCashoutRecordService;
    @Autowired private IConfigContextQueryService configContextQueryService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;

    @PreAuthorize("hasAuthority('ENT_MCH_CHANNEL_ACCOUNT')")
    @RequestMapping(value="", method = RequestMethod.GET)
    public ApiRes list() {

        String appId = getValStringRequired("appId");
        String ifCode = getValString("ifCode");
        String channelMchId = getValString("channelMchId");

        // 查询条件：启用状态 && 支持提现 && 开启提现
        List<PayInterfaceDefine> ifDefines = payInterfaceDefineService.list(PayInterfaceDefine.gw()
                .eq(PayInterfaceDefine::getState, CS.YES)
                .eq(PayInterfaceDefine::getIsSupportCashout, CS.YES)
                .eq(PayInterfaceDefine::getIsOpenCashout, CS.YES)
        );
        if (CollUtil.isEmpty(ifDefines)) {
            return ApiRes.page(new Page(getPageIndex(), getPageSize(), 0));
        }
        List<String> ifCodeList = ifDefines.stream().map(PayInterfaceDefine::getIfCode).collect(Collectors.toList());

        IPage<PayInterfaceConfig> payInterfaceConfigIPage = payInterfaceConfigService.page(getIPage(), PayInterfaceConfig.gw()
                .eq(PayInterfaceConfig::getInfoId, appId)
                .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.MCH_APP)
                .eq(StringUtils.isNotBlank(ifCode), PayInterfaceConfig::getIfCode, ifCode)
                .eq(PayInterfaceConfig::getState, CS.YES)
                .isNotNull(PayInterfaceConfig::getIfParams)
                .in(PayInterfaceConfig::getIfCode, ifCodeList)
        );
        if (CollUtil.isEmpty(payInterfaceConfigIPage.getRecords())) {
            return ApiRes.page(payInterfaceConfigIPage);
        }

        MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(appId);

        Long id = null;
        Pair<String, Long> pair = null;
        for (PayInterfaceConfig payInterfaceConfig : payInterfaceConfigIPage.getRecords()) {
            // 查询结算接口是否存在
            IChannelAccountService channelAccountService =
                    SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(payInterfaceConfig.getIfCode()) + "ChannelAccountService", IChannelAccountService.class);

            // 提现接口实现不存在
            if(channelAccountService == null){
                throw new BizException(payInterfaceConfig.getIfCode() + "不支持提现");
            }

            try {
                pair = channelAccountService.queryBalanceAmount(mchAppConfigContext, payInterfaceConfig.getIfCode(), getValString("channelExtra"));
                if (StringUtils.equals(channelMchId, pair.getKey())) {
                    id = payInterfaceConfig.getId();
                }
                payInterfaceConfig.addExt("currentBalance", pair.getValue());
                payInterfaceConfig.addExt("channelMchId", pair.getKey());
            }catch (Exception e) {
                log.error("查询三方账户余额失败，ifCode={}，mchNo={}，appId={}", payInterfaceConfig.getIfCode(), mchAppConfigContext.getMchNo(), appId);
            }
        }

        if (StringUtils.isNotBlank(channelMchId) && id == null) {
            return ApiRes.page(new Page(getPageIndex(), getPageSize(), 0));
        }

        // 根据渠道子商户号搜索的情况
        if (id != null) {
            PayInterfaceConfig config = payInterfaceConfigService.getById(id);
            if (pair != null) {
                config.addExt("currentBalance", pair.getValue());
                config.addExt("channelMchId", pair.getKey());
            }
            Page page = new Page(getPageIndex(), getPageSize(), 1);
            page.setRecords(Collections.singletonList(config));
            return ApiRes.page(page);
        }

        setIfName(payInterfaceConfigIPage.getRecords());

        return ApiRes.page(payInterfaceConfigIPage);
    }

    @PreAuthorize("hasAuthority('ENT_CHANNEL_CASHOUT_LIST')")
    @RequestMapping(value="/records", method = RequestMethod.GET)
    public ApiRes records() {
        ChannelAccountCashoutRecord queryRecord = getObject(ChannelAccountCashoutRecord.class);
        IPage<ChannelAccountCashoutRecord> pages = channelAccountCashoutRecordService.cashoutListByPage(getIPage(), queryRecord);

        setIfName(pages.getRecords());
        return ApiRes.page(pages);
    }


    @PreAuthorize("hasAuthority('ENT_CHANNEL_CASHOUT_RECORD_VIEW')")
    @RequestMapping(value="/{rid}", method = RequestMethod.GET)
    public ApiRes detail(@PathVariable("rid") String rid) {
        return ApiRes.ok(channelAccountCashoutRecordService.getById(rid));
    }

    /** 发起提现 **/
    @PreAuthorize("hasAuthority('ENT_MCH_CHANNEL_CASHOUT')")
    @PostMapping
    public ApiRes cashout() {

        String ifCode = getValStringRequired("ifCode");
        String appId = getValStringRequired("appId");
        Long amount = getRequiredAmountL("amount");
        if (amount <= 0) {
            throw new BizException("提现金额应大于0");
        }
        String channelExtra = getValString("channelExtra");
        String remark = getValString("remark");// 银行附言
        // 查询结算接口是否存在
        IChannelAccountService channelAccountService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "ChannelAccountService", IChannelAccountService.class);
        // 提现接口实现不存在
        if(channelAccountService == null){
            throw new BizException("当前支付接口不支持提现");
        }

        MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(appId);
        MchInfo mchInfo = mchAppConfigContext.getMchInfo();

        // 校验提现权限
        if (!checkCashoutJudge(ifCode, mchInfo.getIsvNo())) {
            throw new BizException("暂不支持发起提现，请检查是否开启提现");
        }

        Pair<String, Long> pair = channelAccountService.queryBalanceAmount(mchAppConfigContext, ifCode, getValString("channelExtra"));
        Long currentBalance = pair.getValue();
        if(currentBalance < amount){
            throw new BizException("商户可用余额不足");
        }

        // 提现记录入库
        SysUser sysUser = getCurrentUser().getSysUser();
        ChannelAccountCashoutRecord cashoutRecord = channelAccountCashoutRecordService.initRecord(SeqKit.genCashoutRecordId(), amount, currentBalance, mchAppConfigContext.getMchNo(), mchAppConfigContext.getMchInfo().getMchName(),
                mchAppConfigContext.getAppId(), mchAppConfigContext.getMchInfo().getAgentNo(), mchAppConfigContext.getMchInfo().getIsvNo(), ifCode, pair.getKey(), null, sysUser.getSysUserId(), sysUser.getRealname(), channelExtra, remark);

        // 提现
        CashoutRetMsg cashoutRS = channelAccountService.cashout(cashoutRecord, mchAppConfigContext, ifCode);
        channelAccountCashoutRecordService.processChannelMsg(cashoutRS, cashoutRecord.getRid());

        return ApiRes.ok(channelAccountCashoutRecordService.getById(cashoutRecord.getRid()));
    }

    // 校验提现权限
    public boolean checkCashoutJudge(String ifCode, String isvNo) {

        // 支付接口应支持且开启提现
        PayInterfaceDefine ifDefine = payInterfaceDefineService.getOne(PayInterfaceDefine.gw()
                .eq(PayInterfaceDefine::getIfCode, ifCode)
                .eq(PayInterfaceDefine::getIsSupportCashout, CS.YES)
                .eq(PayInterfaceDefine::getIsOpenCashout, CS.YES)
        );
        if (ifDefine == null) {
            log.info("支付接口：{}，未开启提现", ifCode);
            return false;
        }

        // 服务商提现配置
        if (StringUtils.isNotBlank(isvNo)) {
            PayInterfaceConfig isvIfConfig = payInterfaceConfigService.getOne(PayInterfaceConfig.gw()
                    .eq(PayInterfaceConfig::getIfCode, ifCode)
                    .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
                    .eq(PayInterfaceConfig::getInfoId, isvNo)
            );
            if (isvIfConfig == null || StringUtils.isBlank(isvIfConfig.getCashoutParams())) {
                log.info("服务商：{}，未开启提现", isvNo);
                return false;
            }

            // 服务商需开启提现
            CashoutParams isvCashoutParams = JSON.parseObject(isvIfConfig.getCashoutParams(), CashoutParams.class);
            if (isvCashoutParams == null || isvCashoutParams.getIsOpenIsvCashout() == null || isvCashoutParams.getIsOpenIsvCashout() != CS.YES) {
                log.info("服务商：{}，未开启提现", isvNo);
                return false;
            }
        }

        return true;
    }

}
