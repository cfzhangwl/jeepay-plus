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
package com.jeequan.jeepay.mgr.ctrl.cashout;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.JeepayClient;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.paychannel.aliaqfpaybiz.IAliaqfpayApiService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.applyment.PaywayFee;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.export.CashoutRecordExportExcel;
import com.jeequan.jeepay.core.utils.*;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.model.TransferOrderCreateReqModel;
import com.jeequan.jeepay.request.TransferOrderCreateRequest;
import com.jeequan.jeepay.response.TransferOrderCreateResponse;
import com.jeequan.jeepay.service.impl.*;
import com.jeequan.jeepay.thirdparty.service.ConfigContextQueryService;
import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

/***
* 提现记录管理类
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/3/23 16:45
*/
@RestController
@RequestMapping("/api/cashouts")
public class CashoutRecordController extends CommonCtrl {

    @Autowired private CashoutRecordService cashoutRecordService;
    @Autowired private MchAppService mchAppService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private ConfigContextQueryService configContextQueryService;
    @Autowired private RateConfigService rateConfigService;
    @Autowired private OrderProfitSettRecordService orderProfitSettRecordService;

    @PreAuthorize("hasAuthority('ENT_PROFIT_CASHOUT_RECORD_LIST')")
    @RequestMapping(value="", method = RequestMethod.GET)
    public ApiRes list() {
        CashoutRecord queryRecord = getObject(CashoutRecord.class);

        LambdaQueryWrapper<CashoutRecord> wrapper = CashoutRecord.gw();

        // 单号
        wrapper.eq(queryRecord.getRid() != null, CashoutRecord::getRid, queryRecord.getRid());

        // infoId
        wrapper.eq( StringUtils.isNotEmpty(queryRecord.getInfoId() ), CashoutRecord::getInfoId, queryRecord.getInfoId());

        // 状态查询
        wrapper.eq(queryRecord.getState() != null, CashoutRecord::getState, queryRecord.getState());

        // 名称搜索
        wrapper.like(StringUtils.isNotEmpty(queryRecord.getInfoName()), CashoutRecord::getInfoName, queryRecord.getInfoName());

        // 时间范围条件
        Date[] dateRange = queryRecord.buildQueryDateRange();
        if (dateRange[0] != null) {
            wrapper.ge(CashoutRecord::getCreatedAt, dateRange[0]);
        }
        if (dateRange[1] != null) {
            wrapper.le(CashoutRecord::getCreatedAt, dateRange[1]);
        }

        wrapper.orderByDesc(CashoutRecord::getCreatedAt);

        IPage<CashoutRecord> pages = cashoutRecordService.page(getIPage(), wrapper);
        return ApiRes.page(pages);
    }


    @PreAuthorize("hasAuthority('ENT_PROFIT_CASHOUT_RECORD_VIEW')")
    @RequestMapping(value="/{rid}", method = RequestMethod.GET)
    public ApiRes detail(@PathVariable("rid") Long rid) {
        return ApiRes.ok(cashoutRecordService.getById(rid));
    }


    /** 审核
     * 审核只能是待审核状态才可以。 （ 状态包含：  审核成功（结算中） or 审核失败 ）
     * 审核中 --》 结算中 or 审核失败
     * **/
    @MethodLog( remark = "佣金结算审核")
    @PreAuthorize("hasAuthority('ENT_PROFIT_CASHOUT_RECORD_AUDIT')")
    @RequestMapping(value="/audit/{rid}", method = RequestMethod.POST)
    public ApiRes audit(@PathVariable("rid") Long rid) {

        CashoutRecord record = getObject(CashoutRecord.class);

        CashoutRecord dbRecord = cashoutRecordService.getById(rid);

        // 只能是 审核中
        if(dbRecord == null || dbRecord.getState() != CashoutRecord.CASHOUT_STATE_AUDIT_ING){
            throw new BizException("记录不存在或状态不正确");
        }

        // 结算中 or 审核失败
        if(record.getState() != CashoutRecord.CASHOUT_STATE_SETT_ING && record.getState() != CashoutRecord.CASHOUT_STATE_AUDIT_FAIL){
            throw new BizException("参数有误， 结算状态选择不正确");
        }

        // 审核中 --》 下一个状态
        cashoutRecordService.audit(rid, record.getState(), record.getAuditRemark(), record.getTransferCertImg());

        // 结算中 && 包含转账渠道应用， 那么应该调起转账接口
        if(record.getState() == CashoutRecord.CASHOUT_STATE_SETT_ING && StringUtils.isNotEmpty(record.getTransferMchAppId())){

            // 更新 appId 和 ifCode
            CashoutRecord cashoutRecord = new CashoutRecord();
            cashoutRecord.setRid(rid); cashoutRecord.setTransferMchAppId(record.getTransferMchAppId()); cashoutRecord.setTransferIfCode(record.getTransferIfCode());
            cashoutRecordService.updateById(cashoutRecord);

            //调起接口
            try {

                TransferOrderCreateReqModel model = new TransferOrderCreateReqModel();
                MchApp mchApp = mchAppService.getById(record.getTransferMchAppId());
                if(mchApp == null || mchApp.getState() != CS.PUB_USABLE){
                    throw new BizException("自营商户应用不存在或不可用");
                }

                TransferOrderCreateRequest request = new TransferOrderCreateRequest();
                model.setPas(SysConfigService.PLATFORM_API_SECRET); // 通信秘钥
                model.setMchOrderNo(SeqKit.genMhoOrderId()); // 商户订单号
                model.setEntryType(dbRecord.getSettAccountType()); // 入账方式
                model.setTransferDesc("佣金提现"); //描述
                model.setMchNo(mchApp.getMchNo());
                model.setAppId(mchApp.getAppId());
                model.setCurrency("CNY");
                model.setAmount(dbRecord.getSettAmount()); // 转账金额
                model.setAccountNo(dbRecord.getSettAccountNo()); // 转账账号
                model.setAccountName(dbRecord.getSettAccountName()); // 持卡人姓名
                model.setIfCode(record.getTransferIfCode()); // ifCode
                model.setExtParam(JsonKit.newJson("rid", rid).toJSONString()); // 自定义信息
                model.setNotifyUrl(sysConfigService.getDBApplicationConfig().getMgrSiteUrl() + "/api/anon/cashoutRecordTransferNotify/callback"); //回调地址

                request.setBizModel(model);

                JeepayClient jeepayClient = new JeepayClient(sysConfigService.getDBApplicationConfig().getPaySiteUrl(), mchApp.getAppSecret());

                TransferOrderCreateResponse response = jeepayClient.execute(request);
                if(response.getCode() != 0){
                    throw new BizException(response.getMsg());
                }

                // 支付网关返回的转账单号
                String transferId = response.get().getTransferId();

                // 更新转账单号
                if(StringUtils.isNotEmpty(transferId)){
                    CashoutRecord cashoutRecord2 = new CashoutRecord();
                    cashoutRecord2.setRid(rid); cashoutRecord2.setTransferOrderId(transferId);
                    cashoutRecordService.updateById(cashoutRecord2);
                }

                // 只处理转账失败的状态， 成功的状态依赖于： 异步回调接口。
                try {

                    // 转账失败
                    if(response.get().getState() == TransferOrder.STATE_FAIL || response.get().getState() == TransferOrder.STATE_INIT
                    || response.get().getState() == TransferOrder.STATE_CLOSED ){
                        cashoutRecordService.audit(rid, CashoutRecord.CASHOUT_STATE_SETT_FAIL, "转账失败：" + response.get().getErrMsg(), null);
                    }

                } catch (Exception e) { // 更新失败， 不影响主流程（ 有可能回调任务已经更新了 ）
                    logger.error("佣更新佣金结算订单失败,", e);
                    return ApiRes.ok();
                }

                return ApiRes.ok(response.get());

            } catch (Exception e) {
                logger.error("佣金结算自动转账失败,", e);
                cashoutRecordService.audit(rid, CashoutRecord.CASHOUT_STATE_SETT_FAIL, "转账失败：" + e.getMessage(), null);
            }
        }




        return ApiRes.ok();
    }


    /** 人工结算：  此时状态是： 结算中， 改为： 结算成功或失败 **/
    @MethodLog( remark = "佣金结算处理（人工结算）")
    @PreAuthorize("hasAuthority('ENT_PROFIT_CASHOUT_RECORD_AUDIT')")
    @RequestMapping(value="/recordProcess/{rid}", method = RequestMethod.POST)
    public ApiRes recordProcess(@PathVariable("rid") Long rid) {

        CashoutRecord record = getObject(CashoutRecord.class);

        CashoutRecord dbRecord = cashoutRecordService.getById(rid);
        if(dbRecord == null || dbRecord.getState() != CashoutRecord.CASHOUT_STATE_SETT_ING){
            throw new BizException("记录不存在或状态不正确");
        }

        if(StringUtils.isNotEmpty(dbRecord.getTransferMchAppId())){
            throw new BizException("自动结算订单， 无需手动处理");
        }

        // 结算中 or 审核失败
        if(record.getState() != CashoutRecord.CASHOUT_STATE_SETT_SUCCESS && record.getState() != CashoutRecord.CASHOUT_STATE_SETT_FAIL){
            throw new BizException("参数有误， 结算状态选择不正确");
        }

        // 审核
        cashoutRecordService.audit(rid, record.getState(), record.getAuditRemark(), record.getTransferCertImg());
        return ApiRes.ok();
    }




    /** 统计 **/
    @PreAuthorize("hasAuthority('ENT_PROFIT_CASHOUT_RECORD_COUNT')")
    @GetMapping(value="/count")
    public ApiRes count() {

        CashoutRecord record = getObject(CashoutRecord.class);
        Map<String, Object> result = cashoutRecordService.countByCashout(record);

        return ApiRes.ok(result);
    }

    /**
     * @author: yr
     * @date: 2023/08/30 14:45
     * @describe: 代理商提现记录数据导出（佣金提现）
     */
    @RequestMapping(value="/exportExcel", method = RequestMethod.GET)
    public void exportExcel() {
        try {
            CashoutRecord cashoutRecord = getObject(CashoutRecord.class);
            JSONObject paramJSON = getReqParamJSON();
            LambdaQueryWrapper<CashoutRecord> wrapper = CashoutRecord.gw();

            IPage<CashoutRecord> pages = cashoutRecordService.listByPage(getIPage(true), cashoutRecord, paramJSON, wrapper);

            List<JSONObject> newList = new LinkedList<>();
            for (CashoutRecord cashout:pages.getRecords()) {
                JSONObject object = (JSONObject) JSONObject.toJSON(cashout);
                // 申请用户
                if (StringUtils.isNotEmpty(cashout.getInfoId())) {
                    object.put("infoName", cashout.getInfoName() + "(" + cashout.getInfoId() + ")");
                }
                object.put("settAccountType", cashout.getSettAccountType().replaceAll("_", ""));
                object.put("applyAmount", AmountUtil.convertCent2Dollar(cashout.getApplyAmount()));
                object.put("settAmount", AmountUtil.convertCent2Dollar(cashout.getSettAmount()));
                object.put("settFeeAmount", AmountUtil.convertCent2Dollar(cashout.getSettFeeAmount()));
                newList.add(object);
            }

            List<CashoutRecordExportExcel> linkedList = JSONArray.parseArray(JSONArray.toJSONString(newList), CashoutRecordExportExcel.class);
            // excel输出
            ExcelUtil.exportExcel(linkedList, "提现记录", "提现记录", CashoutRecordExportExcel.class, "提现记录", response);
        }catch (Exception e) {
            logger.error("导出excel失败", e);
            throw new BizException("导出订单失败！");
        }

    }


    /** 提现选择 灵活用工渠道时， 查询当前配置的自营商户的应用信息 **/
    @PreAuthorize("hasAuthority('ENT_PROFIT_CASHOUT_RECORD_AUDIT')")
    @GetMapping("/platformSelfMchNoAppInfos")
    public ApiRes platformSelfMchNoAppInfos() {

        // 当前结算信息
        CashoutRecord cashoutRecord = cashoutRecordService.getById(getValLongRequired("rid"));

        // 订单不存在
        if(cashoutRecord == null || cashoutRecord.getState() != CashoutRecord.CASHOUT_STATE_AUDIT_ING){
            throw new BizException("审核订单不存在");
        }

        // 自营商户号
        String platformSelfMchNo = sysConfigService.getDBDefaultConfig().getPlatformSelfMchNo();
        if(StringUtils.isEmpty(platformSelfMchNo)){
            throw new BizException("自营商户未配置， 请前往系统管理进行配置");
        }

        MchInfo mchInfo = mchInfoService.getById(platformSelfMchNo);
        if(mchInfo == null || mchInfo.getState() != CS.YES){
            throw new BizException("自营商户不存在或状态不可用");
        }

        // 查询全部应用信息
        List<MchApp> mchAppList = mchAppService.list(MchApp.gw()
                .select(MchApp::getAppId, MchApp::getAppName)
                .eq(MchApp::getMchNo, platformSelfMchNo).eq(MchApp::getState, CS.YES));

        for (MchApp mchApp : mchAppList) {
            mchApp.addExt("transIfCodeInfoList", this.packageTransIfCodeItem(cashoutRecord, cashoutRecord.getSettAccountType(), platformSelfMchNo, mchInfo.getType(), mchApp.getAppId()));
        }

        return ApiRes.ok(mchAppList);

    }

    // 封装 应用对应的转账渠道列表
    private List<InnerTransIfCode> packageTransIfCodeItem(CashoutRecord cashoutRecord, String settAccountType, String mchNo, Byte mchType, String mchAppId){

        // 支付接口列表
        List<InnerTransIfCode> result = new ArrayList<>();

        // 微信转账（仅支持普通商户）  查询是否开通了对应渠道
        if( TransferOrder.ENTRY_WX_CASH.equals(settAccountType) && mchType == MchInfo.TYPE_NORMAL){

            // 是否已正确配置
            if(payInterfaceConfigService.mchAppHasAvailableIfCode(mchAppId, CS.IF_CODE.WXPAY)){
                result.add(new InnerTransIfCode(CS.IF_CODE.WXPAY, "微信支付", null, null, null));
            }

        }

        // 支付宝转账（仅支持普通商户）  查询是否开通了对应渠道
        if( TransferOrder.ENTRY_ALIPAY_CASH.equals(settAccountType) && mchType == MchInfo.TYPE_NORMAL){

            // 是否已正确配置
            if(payInterfaceConfigService.mchAppHasAvailableIfCode(mchAppId, CS.IF_CODE.ALIPAY)){
                result.add(new InnerTransIfCode(CS.IF_CODE.ALIPAY, "支付宝", null, null, null));
            }

        }

        // 支付宝安全发转账产品（仅支持特约商户）  查询是否开通了对应渠道
        if( TransferOrder.ENTRY_ALIPAY_CASH.equals(settAccountType) && mchType == MchInfo.TYPE_ISVSUB){

            // 是否已正确配置
            if(payInterfaceConfigService.mchAppHasAvailableIfCode(mchAppId, CS.IF_CODE.ALIAQFPAY)){

                try { // 查询余额

                    IAliaqfpayApiService aliaqfpayApiService = SpringBeansUtil.getBean(CS.IF_CODE.ALIAQFPAY + "ApiService", IAliaqfpayApiService.class);
                    MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(mchNo, mchAppId);
                    JSONObject accountBookInfo = aliaqfpayApiService.fundAccountbookQuery(mchAppConfigContext);
                    result.add(new InnerTransIfCode(CS.IF_CODE.ALIAQFPAY, "支付宝安全发",
                            AmountUtil.convertDollar2CentLong(accountBookInfo.getString("available_amount"))
                            , null
                            , null
                            ));

                } catch (BizException e) {
                    // 查询接口异常， 不影响页面显示。
                    result.add(new InnerTransIfCode(CS.IF_CODE.ALIAQFPAY, "支付宝安全发", null, null, null));
                    logger.error("查询支付宝安全发余额异常！", e);
                }
            }
        }

        // 计算手续费
        for (InnerTransIfCode innerTransIfCode : result) {
            innerTransIfCode.setTransferPlatformMchfeeAmount(calTransferPlatformMchfeeAmount(cashoutRecord, innerTransIfCode.ifCode, mchNo, mchType, mchAppId));
            innerTransIfCode.setTransferPlatformCostAmount(calTransferPlatformCostAmount(cashoutRecord, innerTransIfCode.ifCode, mchNo, mchType, mchAppId));
        }

        return result;
    }


    /** 计算： 结算手续费（ 仅商户费率费用 ） **/
    private Long calTransferPlatformMchfeeAmount(CashoutRecord cashoutRecord, String ifCode, String mchNo, Byte mchType, String mchAppId){

        try {
            // 转账手续费，  可以为空。
            PaywayFee paywayFee = rateConfigService.queryTransferCreateOrderPaywayFee(mchNo, mchAppId, ifCode, CS.PAY_WAY_CODE.TRANSFER);

            if(paywayFee != null){
                MutablePair<String, BigDecimal> feeAndSnapshot = paywayFee.calFeeAndSnapshot(cashoutRecord.getSettAmount());
                return feeAndSnapshot.right.longValue();
            }
            return null;

        } catch (Exception e) {
            logger.error("计算手续费异常", e);
            return null;
        }
    }

    /** 计算：实际成本 **/
    private Long calTransferPlatformCostAmount(CashoutRecord cashoutRecord, String ifCode, String mchNo, Byte mchType, String mchAppId){

        // 商户 费率费用
        Long transferPlatformMchfeeAmount = calTransferPlatformMchfeeAmount(cashoutRecord, ifCode, mchNo, mchType, mchAppId);

        try {

            if(transferPlatformMchfeeAmount == null){
                return null;
            }

            // 普通商户， 计算商户的费率费用
            if(mchType == MchInfo.TYPE_NORMAL){
                return transferPlatformMchfeeAmount;
            }

            // 以下为特约商户  ( 参考 转账成功 插入 分润表逻辑 )

            MchInfo mchInfo = mchInfoService.getById(mchNo);

            // 商户配置费率
            PaywayFee paywayFeeByMch = rateConfigService.getPaywayFeeByMch(ifCode, CS.PAY_WAY_CODE.TRANSFER, mchAppId);

            // 平台底价
            PaywayFee paywayFeeByIsv = rateConfigService.getPaywayFeeByIsvCost(ifCode, CS.PAY_WAY_CODE.TRANSFER, mchInfo.getIsvNo());

            // 代理商的底价
            List<MutablePair<String, PaywayFee>> paywayFeeByAgentList = new ArrayList<>();

            // 商户的所属代理商
            if(StringUtils.isNotEmpty(mchInfo.getAgentNo())) {
                // 全部的代理商号  三级 --》 二级 --》 顶级
                List<String> allAgentNo = agentInfoService.queryAllParentAgentNo(mchInfo.getAgentNo());
                Collections.reverse(allAgentNo);

                for (String agentNo : allAgentNo) {
                    PaywayFee paywayFeeByAgent = rateConfigService.getPaywayFeeByAgent(ifCode, CS.PAY_WAY_CODE.TRANSFER, agentNo);
                    paywayFeeByAgentList.add(MutablePair.of(agentNo, paywayFeeByAgent));
                }
            }

            // 计算佣金
            List<OrderProfitSettRecord> result = orderProfitSettRecordService.calAllRoleProfit(mchNo, cashoutRecord.getSettAmount(), paywayFeeByMch, paywayFeeByIsv, paywayFeeByAgentList, false);
            orderProfitSettRecordService.recordListOrderByInfo(result); // 排序


            for (OrderProfitSettRecord orderProfitSettRecord : result) {

                // 得到平台利润
                if(CS.INFO_ID_ENUM.PLATFORM_PROFIT.equals(orderProfitSettRecord.getInfoId()) && CS.SYS_ROLE_TYPE.PLATFORM.equals(orderProfitSettRecord.getInfoType())){
                    return AmountUtil.minZero(transferPlatformMchfeeAmount - orderProfitSettRecord.getCalProfitAmount().longValue());
                }
            }

            return transferPlatformMchfeeAmount;
        } catch (Exception e) {
            logger.error("计算手续费异常：", e);
            return transferPlatformMchfeeAmount;
        }
    }


    @Data
    @AllArgsConstructor
    private static class InnerTransIfCode{

        private String ifCode;
        private String ifCodeName;
        private Long balance;

        /** 商户手续费 **/
        private Long transferPlatformMchfeeAmount;

        /** 实际成本 **/
        private Long transferPlatformCostAmount;

    }

}
