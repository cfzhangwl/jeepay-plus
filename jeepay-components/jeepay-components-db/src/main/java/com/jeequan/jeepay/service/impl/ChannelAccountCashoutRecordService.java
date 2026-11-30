package com.jeequan.jeepay.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.paychannel.IDivisionService;
import com.jeequan.jeepay.core.model.cashout.CashoutRetMsg;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.ChannelAccountCashoutRecord;
import com.jeequan.jeepay.service.mapper.ChannelAccountCashoutRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;

/**
 * <p>
 * 提现结算记录表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-11-09
 */
@Slf4j
@Service
public class ChannelAccountCashoutRecordService extends ServiceImpl<ChannelAccountCashoutRecordMapper, ChannelAccountCashoutRecord> {

    @Autowired private IConfigContextQueryService configContextQueryService;

    /** 初始化提现记录（页面位置默认提现账户）*/
    public ChannelAccountCashoutRecord initRecord(String recordId, Long amount, Long queryBalanceAmount, String mchNo, String mchName, String appId, String agentNo, String isvNo,
                                                  String ifCode, String subMchId, String payOrderId, Long createUid, String createBy, String channelExtra, String remark) {

        return initRecord(recordId, amount, queryBalanceAmount, mchNo, mchName, appId, agentNo, isvNo, ifCode, subMchId, payOrderId, createUid, createBy,
                IdUtil.fastSimpleUUID(), channelExtra, null, remark, ChannelAccountCashoutRecord.PAGE_LOCATION_CASHOUT);
    }

    /** 初始化提现记录 */
    public ChannelAccountCashoutRecord initRecord(String recordId, Long amount, Long queryBalanceAmount, String mchNo, String mchName, String appId, String agentNo, String isvNo,
                                                  String ifCode, String subMchId, String payOrderId, Long createUid, String createBy, String mchOrderNo, String channelExtra, String notifyUrl, String remark, String pageLocation) {

        if (StringUtils.isNotBlank(payOrderId) && count(ChannelAccountCashoutRecord.gw().eq(ChannelAccountCashoutRecord::getPayOrderId, payOrderId)) > 0) {
            return null;
        }

        ChannelAccountCashoutRecord cashoutRecord = new ChannelAccountCashoutRecord();
        cashoutRecord.setRid(recordId).setCashoutAmount(amount).setCurrentBalance(queryBalanceAmount).setAppId(appId).setMchNo(mchNo).setMchName(mchName).setAgentNo(agentNo).setIsvNo(isvNo)
                .setIfCode(ifCode).setChannelSubMchId(subMchId).setPayOrderId(payOrderId).setCreatedUid(createUid).setCreatedBy(createBy)
                .setMchOrderNo(mchOrderNo).setChannelExtra(channelExtra).setNotifyUrl(notifyUrl).setRemark(remark).setPageLocation(pageLocation);

        cashoutRecord.setState(ChannelAccountCashoutRecord.CASHOUT_STATE_CREATE); // 初始状态为  创建提现单

        boolean result = save(cashoutRecord);
        if (!result) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
        }
        return cashoutRecord;
    }

    /** 处理返回的渠道信息，并更新状态 仅状态+渠道提现单号 **/
    public void processChannelOrderId(ChannelRetMsg channelRetMsg, String recordId){
        // 对象为空 || 上游返回状态为空， 则无需操作
        if(channelRetMsg == null || channelRetMsg.getChannelState() == null){
            throw new BizException("上游返回状态为空");
        }
        if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS) {
            updateStatusInit2Other(recordId, ChannelAccountCashoutRecord.CASHOUT_STATE_SUCCESS, channelRetMsg.getChannelOrderId(), null, null,null, null, null);
        }else if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_FAIL) {
            //更新为失败状态
            updateStatusInit2Other(recordId, ChannelAccountCashoutRecord.CASHOUT_STATE_FAIL, null, null, null, null, channelRetMsg.getChannelErrCode(), channelRetMsg.getChannelErrMsg());
        }else {
            updateStatusInit2Other(recordId, ChannelAccountCashoutRecord.CASHOUT_STATE_ING, channelRetMsg.getChannelOrderId(), null, null, null, null, null);

        }
    }

    /** 处理返回的渠道信息，并更新状态 **/
    public void processChannelMsg(CashoutRetMsg cashoutRetMsg, String recordId){

        //对象为空 || 上游返回状态为空， 则无需操作
        if(cashoutRetMsg == null || cashoutRetMsg.getChannelState() == null){
            throw new BizException("上游返回状态为空");
        }

        if(cashoutRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS) {
            updateStatusInit2Other(recordId, ChannelAccountCashoutRecord.CASHOUT_STATE_SUCCESS, cashoutRetMsg.getChannelOrderId(), cashoutRetMsg.getBankName(), cashoutRetMsg.getBankAccount(), cashoutRetMsg.getBankAccountName(), null, null);

        }else if(cashoutRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_FAIL) {

            //更新为失败状态
            updateStatusInit2Other(recordId, ChannelAccountCashoutRecord.CASHOUT_STATE_FAIL, null, null, null, null, cashoutRetMsg.getChannelErrCode(), cashoutRetMsg.getChannelErrMsg());

        }else {
            updateStatusInit2Other(recordId, ChannelAccountCashoutRecord.CASHOUT_STATE_ING, cashoutRetMsg.getChannelOrderId(), null, null, null, null, null);

        }
    }

    private void updateStatusInit2Other(String recordId, byte state, String channelRid, String bankName, String bankAccount, String bankAccountName, String channelErrCode, String channelErrMsg) {

        boolean isSuccess = this.updateInit2Ing(recordId, channelRid);
        if(!isSuccess){
            throw new BizException("更新提现单异常!");
        }

        if(state == ChannelAccountCashoutRecord.CASHOUT_STATE_SUCCESS){
            isSuccess = this.updateIng2Success(recordId, channelRid, bankName, bankAccount, bankAccountName);
            if(!isSuccess){
                throw new BizException("更新提现单异常!");
            }
        }else if(state == ChannelAccountCashoutRecord.CASHOUT_STATE_FAIL){
            isSuccess = this.updateIng2Fail(recordId, channelErrCode, channelErrMsg);
            if(!isSuccess){
                throw new BizException("更新提现单异常!");
            }
        }
    }

    /** 更新提现状态  创建 -> 提现中 */
    public boolean updateInit2Ing(String recordId, String channelRid) {
        ChannelAccountCashoutRecord updateRecord = new ChannelAccountCashoutRecord();
        updateRecord.setState(ChannelAccountCashoutRecord.CASHOUT_STATE_ING);
        updateRecord.setChannelRid(channelRid);

        return update(updateRecord, new LambdaUpdateWrapper<ChannelAccountCashoutRecord>()
                .eq(ChannelAccountCashoutRecord::getRid, recordId).eq(ChannelAccountCashoutRecord::getState, ChannelAccountCashoutRecord.CASHOUT_STATE_CREATE));
    }

    /** 更新提现状态  提现中 -> 提现成功 */
    public boolean updateIng2Success(String recordId, String channelRid, String bankName, String bankAccount, String bankAccountName) {
        ChannelAccountCashoutRecord updateRecord = new ChannelAccountCashoutRecord();
        updateRecord.setState(ChannelAccountCashoutRecord.CASHOUT_STATE_SUCCESS);
        updateRecord.setChannelRid(channelRid);
        updateRecord.setBankName(bankName);
        updateRecord.setBankAccount(bankAccount);
        updateRecord.setBankAccountName(bankAccountName);
        updateRecord.setSuccessTime(new Date());

        return update(updateRecord, new LambdaUpdateWrapper<ChannelAccountCashoutRecord>()
                .eq(ChannelAccountCashoutRecord::getRid, recordId).eq(ChannelAccountCashoutRecord::getState, ChannelAccountCashoutRecord.CASHOUT_STATE_ING));
    }

    /** 更新提现状态  提现失败 -> 提现成功 */
    public boolean updateFail2Success(String recordId, String channelRid, String bankName, String bankAccount, String bankAccountName) {
        ChannelAccountCashoutRecord updateRecord = new ChannelAccountCashoutRecord();
        updateRecord.setState(ChannelAccountCashoutRecord.CASHOUT_STATE_SUCCESS);
        updateRecord.setChannelRid(channelRid);
        updateRecord.setBankName(bankName);
        updateRecord.setBankAccount(bankAccount);
        updateRecord.setBankAccountName(bankAccountName);

        updateRecord.setSuccessTime(new Date());
        updateRecord.setErrCode("");
        updateRecord.setErrMsg("");

        return update(updateRecord, new LambdaUpdateWrapper<ChannelAccountCashoutRecord>()
                .eq(ChannelAccountCashoutRecord::getRid, recordId).eq(ChannelAccountCashoutRecord::getState, ChannelAccountCashoutRecord.CASHOUT_STATE_FAIL));
    }

    /** 更新提现状态  提现中 -> 提现失败 */
    public boolean updateIng2Fail(String recordId, String channelErrCode, String channelErrMsg) {
        ChannelAccountCashoutRecord updateRecord = new ChannelAccountCashoutRecord();
        updateRecord.setState(ChannelAccountCashoutRecord.CASHOUT_STATE_FAIL);
        updateRecord.setErrCode(channelErrCode);
        updateRecord.setErrMsg(channelErrMsg);

        return update(updateRecord, new LambdaUpdateWrapper<ChannelAccountCashoutRecord>()
                .eq(ChannelAccountCashoutRecord::getRid, recordId).eq(ChannelAccountCashoutRecord::getState, ChannelAccountCashoutRecord.CASHOUT_STATE_ING));
    }

    public ChannelAccountCashoutRecord queryMchOrder(String mchNo, String cashoutOrderId, String mchOrderNo) {
        if(StringUtils.isNotEmpty(cashoutOrderId)){
            return getOne(ChannelAccountCashoutRecord.gw()
                    .eq(ChannelAccountCashoutRecord::getMchNo, mchNo)
                    .eq(StringUtils.isNotBlank(cashoutOrderId), ChannelAccountCashoutRecord::getRid, cashoutOrderId));

        }else if(StringUtils.isNotEmpty(mchOrderNo)){
            return getOne(ChannelAccountCashoutRecord.gw()
                    .eq(ChannelAccountCashoutRecord::getMchNo, mchNo)
                    .eq(StringUtils.isNotBlank(mchOrderNo), ChannelAccountCashoutRecord::getMchOrderNo, mchOrderNo));
        }else{
            return null;
        }
    }


    /** 放入公共查询条件 **/
    private void setPubWrapper(LambdaQueryWrapper<ChannelAccountCashoutRecord> wrapper, ChannelAccountCashoutRecord queryRecord) {
        // 提现记录ID
        wrapper.eq(StringUtils.isNotEmpty(queryRecord.getRid()), ChannelAccountCashoutRecord::getRid, queryRecord.getRid());
        // 商户单号
        wrapper.eq(StringUtils.isNotEmpty(queryRecord.getMchOrderNo()), ChannelAccountCashoutRecord::getMchOrderNo, queryRecord.getMchOrderNo());
        // 应用ID
        wrapper.eq( StringUtils.isNotEmpty(queryRecord.getAppId() ), ChannelAccountCashoutRecord::getAppId, queryRecord.getAppId());
        // 状态查询
        wrapper.eq(queryRecord.getState() != null, ChannelAccountCashoutRecord::getState, queryRecord.getState());
        // 商户号
        wrapper.eq(StringUtils.isNotEmpty(queryRecord.getMchNo()), ChannelAccountCashoutRecord::getMchNo, queryRecord.getMchNo());
        // 代理商号
        wrapper.eq(StringUtils.isNotEmpty(queryRecord.getAgentNo()), ChannelAccountCashoutRecord::getAgentNo, queryRecord.getAgentNo());
        // 支付接口
        wrapper.eq(StringUtils.isNotEmpty(queryRecord.getIfCode()), ChannelAccountCashoutRecord::getIfCode, queryRecord.getIfCode());
        // 渠道子商户号
        wrapper.eq(StringUtils.isNotEmpty(queryRecord.getChannelSubMchId()), ChannelAccountCashoutRecord::getChannelSubMchId, queryRecord.getChannelSubMchId());
        // 时间范围条件
        Date[] dateRange = queryRecord.buildQueryDateRange();
        wrapper.ge(dateRange[0] != null, ChannelAccountCashoutRecord::getCreatedAt, dateRange[0]);
        wrapper.le(dateRange[1] != null, ChannelAccountCashoutRecord::getCreatedAt, dateRange[1]);
    }

    /** （分账接收方）提现记录列表（select项sdk在使用，不要随意改动） **/
    public IPage<ChannelAccountCashoutRecord> listByPage(IPage iPage, ChannelAccountCashoutRecord queryRecord) {
        LambdaQueryWrapper<ChannelAccountCashoutRecord> wrapper = ChannelAccountCashoutRecord.gw();
        // 公共查询参数
        wrapper.select(ChannelAccountCashoutRecord::getRid, ChannelAccountCashoutRecord::getAppId, ChannelAccountCashoutRecord::getMchNo, ChannelAccountCashoutRecord::getMchName,
                ChannelAccountCashoutRecord::getIsvNo, ChannelAccountCashoutRecord::getIfCode, ChannelAccountCashoutRecord::getChannelSubMchId,
                ChannelAccountCashoutRecord::getMchOrderNo, ChannelAccountCashoutRecord::getPayOrderId, ChannelAccountCashoutRecord::getCashoutAmount,
                ChannelAccountCashoutRecord::getState, ChannelAccountCashoutRecord::getChannelRid, ChannelAccountCashoutRecord::getErrCode, ChannelAccountCashoutRecord::getErrMsg,
                ChannelAccountCashoutRecord::getBankAccount, ChannelAccountCashoutRecord::getBankAccountName, ChannelAccountCashoutRecord::getBankName,ChannelAccountCashoutRecord::getRemark,
                ChannelAccountCashoutRecord::getSuccessTime, ChannelAccountCashoutRecord::getCreatedAt, ChannelAccountCashoutRecord::getUpdatedAt);
        // 页面位置
        wrapper.eq(ChannelAccountCashoutRecord::getPageLocation, ChannelAccountCashoutRecord.PAGE_LOCATION_DIVISION);
        // 放入公共查询条件
        setPubWrapper(wrapper, queryRecord);
        // 排序
        wrapper.orderByDesc(ChannelAccountCashoutRecord::getCreatedAt);
        return page(iPage, wrapper);
    }

    /** （提现管理——提现记录）提现记录列表（来自账户提现） **/
    public IPage<ChannelAccountCashoutRecord> cashoutListByPage(IPage iPage, ChannelAccountCashoutRecord queryRecord) {
        LambdaQueryWrapper<ChannelAccountCashoutRecord> wrapper = ChannelAccountCashoutRecord.gw();
        // 页面位置
        wrapper.eq(ChannelAccountCashoutRecord::getPageLocation, ChannelAccountCashoutRecord.PAGE_LOCATION_CASHOUT);
        // 放入公共查询条件
        setPubWrapper(wrapper, queryRecord);
        // 排序
        wrapper.orderByDesc(ChannelAccountCashoutRecord::getCreatedAt);
        return page(iPage, wrapper);
    }

    /**
     * 分账接收方提现结果查询
     * throwBizExp 对外抛出业务异常
     * throwSysExp 对外抛出系统异常
     **/
    public void queryDivisionCashoutResult(ChannelAccountCashoutRecord cashoutRecord, boolean throwBizExp, boolean throwSysExp) {
        try {
            // 提现查询接口是否存在
            IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(cashoutRecord.getIfCode()) + "DivisionService", IDivisionService.class);
            // 提现查询接口实现不存在
            if (divisionService == null) {
                throw new BizException(cashoutRecord.getIfCode() + "提现查询接口实现不存在");
            }

            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(cashoutRecord.getMchNo(), cashoutRecord.getAppId());

            // 提现查询
            CashoutRetMsg cashoutRetMsg = divisionService.cashoutQuery(cashoutRecord, mchAppConfigContext, cashoutRecord.getIfCode());
            //对象为空 || 上游返回状态为空， 则无需操作
            if (cashoutRetMsg == null || cashoutRetMsg.getChannelState() == null) {
                throw new BizException("上游返回状态为空");
            }

            boolean updateOrderSuccess = true; //默认更新成功
            // 提现单是 【提现中状态】
            if (cashoutRecord.getState() == ChannelAccountCashoutRecord.CASHOUT_STATE_FAIL) {
                // 渠道提现单号
                cashoutRecord.setChannelRid(cashoutRetMsg.getChannelOrderId());
                // 明确成功
                if (ChannelRetMsg.ChannelState.CONFIRM_SUCCESS == cashoutRetMsg.getChannelState()) {
                    updateOrderSuccess = this.updateFail2Success(cashoutRecord.getRid(), cashoutRetMsg.getChannelOrderId(),
                            cashoutRetMsg.getBankName(), cashoutRetMsg.getBankAccount(), cashoutRetMsg.getBankAccountName());
                }
                if (!updateOrderSuccess) {
                    throw new BizException("更新提现状态失败");
                }
            }
            log.info("\n更新提现失败补单：处理完的记录ID：{}，ifCode：{}，应用appId，{}，提现任务",cashoutRecord.getRid(), cashoutRecord.getIfCode(), cashoutRecord.getAppId());
        } catch (BizException e) {
            log.error("\n更新提现失败补单[业务异常]：记录ID：{}，支付接口：{}, 应用appId：{}，提现异常：{}", cashoutRecord.getRid(), cashoutRecord.getIfCode(), cashoutRecord.getAppId(), e.getMessage()); // 内存异常，打印错误，继续执行
            if (throwBizExp) {
                throw new BizException(e.getMessage());
            }
        } catch (Exception e) {
            log.error("\n更新提现失败补单[系统异常]：记录ID：{}，支付接口：{}, 应用appId：{}，提现异常：{}", cashoutRecord.getRid(), cashoutRecord.getIfCode(), cashoutRecord.getAppId(), e.getMessage()); // 内存异常，打印错误，继续执行
            if (throwSysExp) {
                throw new BizException(e.getMessage());
            }
        }
    }
}
