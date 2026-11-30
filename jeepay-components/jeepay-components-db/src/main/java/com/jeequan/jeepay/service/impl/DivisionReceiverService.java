package com.jeequan.jeepay.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.division.CustomerDivisionReceiver;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.mapper.DivisionReceiverMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 分账接收方表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2024-09-14
 */
@Slf4j
@Service
public class DivisionReceiverService extends ServiceImpl<DivisionReceiverMapper, DivisionReceiver> {

    @Autowired private MchInfoService mchInfoService;
    @Autowired private MchDivisionPassageService divisionPassageService;
    @Autowired private DivisionTemplateService divisionTemplateService;
    @Autowired private DivisionTemplateReceiverRelaService divisionTemplateReceiverRelaService;


    public IPage<DivisionReceiver> listByPage(IPage iPage, DivisionReceiver queryObject) {

        LambdaQueryWrapper<DivisionReceiver> condition = DivisionReceiver.gw();
        condition.eq(StringUtils.isNotEmpty(queryObject.getAppId()), DivisionReceiver::getAppId, queryObject.getAppId());
        condition.eq(StringUtils.isNotEmpty(queryObject.getMchNo()), DivisionReceiver::getMchNo, queryObject.getMchNo());
        condition.eq(StringUtils.isNotEmpty(queryObject.getAgentNo()), DivisionReceiver::getAgentNo, queryObject.getAgentNo());
        condition.eq(StringUtils.isNotEmpty(queryObject.getAccNo()), DivisionReceiver::getAccNo, queryObject.getAccNo());
        condition.like(StringUtils.isNotEmpty(queryObject.getAccName()), DivisionReceiver::getAccName, queryObject.getAccName());

        condition.eq(StringUtils.isNotEmpty(queryObject.getChannelMchNo()), DivisionReceiver::getChannelMchNo, queryObject.getChannelMchNo());
        condition.like(StringUtils.isNotEmpty(queryObject.getChannelAccNo()), DivisionReceiver::getChannelAccNo, queryObject.getChannelAccNo());

        condition.eq(queryObject.getReceiverId() != null, DivisionReceiver::getReceiverId, queryObject.getReceiverId());
        condition.like(StringUtils.isNotEmpty(queryObject.getReceiverAlias()), DivisionReceiver::getReceiverAlias, queryObject.getReceiverAlias());
        condition.eq(queryObject.getState() != null, DivisionReceiver::getState, queryObject.getState());
        condition.eq(queryObject.getChannelBindState() != null, DivisionReceiver::getChannelBindState, queryObject.getChannelBindState());
        condition.eq(StringUtils.isNotEmpty(queryObject.getIfCode()), DivisionReceiver::getIfCode, queryObject.getIfCode());

        // 收分类型（订单分账、余额分账、不限制）
        if (StringUtils.isNotEmpty(queryObject.getChannelAccnoScene())) {
            condition.eq(!DivisionReceiver.CHANNEL_ACCNO_SCENE_NO_LIMIT.equals(queryObject.getChannelAccnoScene()), DivisionReceiver::getChannelAccnoScene, queryObject.getChannelAccnoScene());
            condition.isNull(DivisionReceiver.CHANNEL_ACCNO_SCENE_NO_LIMIT.equals(queryObject.getChannelAccnoScene()), DivisionReceiver::getChannelAccnoScene);
        }

        // 扩展员仅查询自己的数据
        condition.in(queryObject.extv().getLong("queryEpUserMchList") != null, DivisionReceiver::getMchNo, mchInfoService.queryEpUserMchList(queryObject.extv().getLong("queryEpUserMchList")));

        // 时间倒序
        condition.orderByDesc(DivisionReceiver::getCreatedAt);

        return page(iPage, condition);
    }

    public DivisionReceiver selectByMchReceiverId(String mchNo, String mchReceiverId) {
        return getOne(DivisionReceiver.gw()
                .eq(DivisionReceiver::getMchNo, mchNo)
                .eq(DivisionReceiver::getMchReceiverId, mchReceiverId));
    }

    public void updateReceiver(DivisionReceiver reqReceiver) {
        if (StringUtils.isEmpty(reqReceiver.getMchNo())) {
            throw new BizException("商户号不能为空");
        }
        DivisionReceiver record = new DivisionReceiver();
        record.setReceiverAlias(reqReceiver.getReceiverAlias());
        record.setState(reqReceiver.getState());

        // 改为真实比例
        if(reqReceiver.getDivisionProfit() != null){
            record.setDivisionProfit(reqReceiver.getDivisionProfit().divide(new BigDecimal(100)));
        }

        LambdaUpdateWrapper<DivisionReceiver> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(DivisionReceiver::getReceiverId, reqReceiver.getReceiverId());
        updateWrapper.eq(DivisionReceiver::getMchNo, reqReceiver.getMchNo());
        update(record, updateWrapper);
    }


    /** 检验手动分账  账号是否合法 **/
    public List<CustomerDivisionReceiver> checkReceivers(String appId, String ifCode, Long templateId, String receivers, String remark, String channelMchNo){

        if (templateId == null && StringUtils.isBlank(receivers)) {
            throw new BizException("分账模板或分账接收方账号列表必传一项");
        }

        // 分账模板接收方
        List<DivisionTemplateReceiverRela> receiverRelaList = new ArrayList<>();
        if (templateId != null) {
            DivisionTemplate divisionTemplate = divisionTemplateService.getOne(DivisionTemplate.gw()
                    .eq(DivisionTemplate::getTemplateId, templateId)
                    .eq(DivisionTemplate::getChannelMchNo, channelMchNo));
            if (divisionTemplate == null) {
                throw new BizException("模板信息错误");
            }

            // 绑定的接收方列表
            receiverRelaList = divisionTemplateReceiverRelaService.list(DivisionTemplateReceiverRela.gw()
                    .eq(DivisionTemplateReceiverRela::getTemplateId, templateId)
            );
            if (CollUtil.isEmpty(receiverRelaList)) {
                throw new BizException("模板信息错误");
            }

            Set<Long> receiverIdSet = receiverRelaList.stream().map(DivisionTemplateReceiverRela::getReceiverId).collect(Collectors.toSet());
            List<DivisionReceiver> stateOkList = this.list(DivisionReceiver.gw()
                    .in(DivisionReceiver::getReceiverId, receiverIdSet)
                    .eq(DivisionReceiver::getState, CS.YES)
                    .eq(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_SUCCESS)
            );

            Map<Long, DivisionReceiver> stateOkReceiverMap = new HashMap<>();
            for (DivisionReceiver divisionReceiver : stateOkList) {
                stateOkReceiverMap.put(divisionReceiver.getReceiverId(), divisionReceiver);
            }

            receiverRelaList = receiverRelaList.stream().filter(r -> stateOkReceiverMap.get(r.getReceiverId()) != null).collect(Collectors.toList());
        }

        // 分账接收方账号校验
        List<CustomerDivisionReceiver> receiverList = new ArrayList<>();
        if (StringUtils.isNotBlank(receivers)) {
            try {
                receiverList = JSON.parseArray(receivers, CustomerDivisionReceiver.class);
            } catch (Exception e) {
                throw new BizException("receivers参数格式有误");
            }
            if (CollUtil.isEmpty(receiverList)) {
                throw new BizException("接收方账号列表不可为空");
            }

            Set<Long> receiverIdSet = new HashSet<>();

            for (CustomerDivisionReceiver receiver : receiverList) {
                if (StringUtils.isNotBlank(remark)) {
                    receiver.setRemark(remark);
                }

                if(receiver.getReceiverId() == null){
                    throw new BizException("分账接收者账号receiverId必填");
                }
                if((receiver.getDivisionProfit() == null && receiver.getDivisionAmount() == null)){
                    throw new BizException("分账接收者账号分账比例或分账金额必填一项");
                }

                receiverIdSet.add(receiver.getReceiverId());

                if(receiver.getDivisionProfit() != null){

                    if(receiver.getDivisionProfit().compareTo(BigDecimal.ZERO) < 0){
                        throw new BizException("分账用户receiverId=["+ receiver.getReceiverId() + "] 分账比例不得小于0%");
                    }

                    if(receiver.getDivisionProfit().compareTo(BigDecimal.ONE) > 0){
                        throw new BizException("分账用户receiverId=["+ receiver.getReceiverId() + "] 分账比例不得高于100%");
                    }
                }

                if(receiver.getDivisionAmount() != null && receiver.getDivisionAmount() <= 0){
                    throw new BizException("分账用户receiverId=["+ receiver.getReceiverId() + "], 分账金额请大于0");
                }
            }

            if(!receiverIdSet.isEmpty()){
                long receiverCount = this.count(DivisionReceiver.gw()
                        .in(DivisionReceiver::getReceiverId, receiverIdSet)
                        .eq(DivisionReceiver::getChannelMchNo, channelMchNo)
                        .eq(DivisionReceiver::getIfCode, ifCode)
                        .eq(DivisionReceiver::getState, CS.YES)
                        .eq(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_SUCCESS)
                );

                if(receiverCount != receiverIdSet.size()){
                    throw new BizException("分账[用户]中包含不存在或渠道不可用账号，请更改");
                }
            }
        }


        // 分账模板中的接收方  接收方列表
        if (CollUtil.isNotEmpty(receiverRelaList)) {
            for (DivisionTemplateReceiverRela receiverRela : receiverRelaList) {
                CustomerDivisionReceiver receiver = new CustomerDivisionReceiver();
                receiver.setReceiverId(receiverRela.getReceiverId());

                if (DivisionTemplateReceiverRela.DIVISION_TYPE_RATE.equals(receiverRela.getDivisionType())) {
                    receiver.setDivisionProfit(new BigDecimal(receiverRela.getDivisionProfit()));
                }else if (DivisionTemplateReceiverRela.DIVISION_TYPE_FIX.equals(receiverRela.getDivisionType())) {
                    receiver.setDivisionAmount(Long.valueOf(receiverRela.getDivisionProfit()));
                }

                receiverList.add(receiver);
            }
        }

        return receiverList;
    }

    /** 订单分账：分账前/分账预览构造  全部分账接收方 */
    public List<DivisionReceiver> buildDivisionReceivers(PayOrder payOrder, List<CustomerDivisionReceiver> customerDivisionReceiverList){

        // 分账接收方
        List<DivisionReceiver> receiverList = new ArrayList<>();

        // 分账接收方map
        Map<Long, CustomerDivisionReceiver> customMap = new HashMap<>();

        // 自动分账，根据应用、渠道查询自动分账配置
        if (payOrder.getDivisionMode() == PayOrder.DIVISION_MODE_AUTO) {

            MchDivisionPassage mchDivisionPassage = divisionPassageService.selectUseablePassage(payOrder.getAppId(), payOrder.getIfCode(), payOrder.getStoreId());
            if (mchDivisionPassage == null || mchDivisionPassage.getDivisionMode() != PayOrder.DIVISION_MODE_AUTO || mchDivisionPassage.getTemplateId() == null) {
                log.info("订单:{},当前商户配置不支持自动分账.", payOrder.getPayOrderId());
                return receiverList;
            }

            // 绑定的接收方列表
            List<DivisionTemplateReceiverRela> receiverRelaList = divisionTemplateReceiverRelaService.list(DivisionTemplateReceiverRela.gw()
                    .eq(DivisionTemplateReceiverRela::getTemplateId, mchDivisionPassage.getTemplateId())
                    // .eq(DivisionTemplateReceiverRela::getChannelMchNo, payOrder.getChannelMchNo()) // 2025-03-04增加 渠道子商户号条件
            );
            if (CollUtil.isEmpty(receiverRelaList)){
                log.info("订单:{},无分账接收方.", payOrder.getPayOrderId());
                return receiverList;
            }

            for (DivisionTemplateReceiverRela rela : receiverRelaList) {
                CustomerDivisionReceiver customerDivisionReceiver = new CustomerDivisionReceiver();
                customerDivisionReceiver.setReceiverId(rela.getReceiverId());

                // 分账比例
                if(DivisionTemplateReceiverRela.DIVISION_TYPE_RATE.equals(rela.getDivisionType())) {
                    customerDivisionReceiver.setDivisionProfit(new BigDecimal(rela.getDivisionProfit()));
                }

                // 分账金额
                if(DivisionTemplateReceiverRela.DIVISION_TYPE_FIX.equals(rela.getDivisionType())){
                    customerDivisionReceiver.setDivisionAmount(Long.parseLong( rela.getDivisionProfit()));
                }

                customMap.put(rela.getReceiverId(), customerDivisionReceiver);
            }

        }
        // 手动分账 || 自动转手动
        else if (payOrder.getDivisionMode() == PayOrder.DIVISION_MODE_MANUAL || payOrder.getDivisionMode() == PayOrder.DIVISION_MODE_AUTO_TO_MANUAL) {

            for (CustomerDivisionReceiver customerDivisionReceiver : customerDivisionReceiverList) {
                customMap.put(customerDivisionReceiver.getReceiverId(), customerDivisionReceiver);
            }
        }
        if(CollUtil.isEmpty(customMap)){
            log.info("{}customMap is empty.", payOrder.getPayOrderId());
            return receiverList;
        }


        // 查询全部分账列表
        LambdaQueryWrapper<DivisionReceiver> queryWrapper = DivisionReceiver.gw();

        queryWrapper.eq(DivisionReceiver::getMchNo, payOrder.getMchNo()); //mchNo
//        queryWrapper.eq(DivisionReceiver::getAppId, payOrder.getAppId()); //appId  这里不要根据appID查询， 线上问题排查：如果包含该条件 模版中出现不同appID的将会无法分账。
        queryWrapper.eq(DivisionReceiver::getIfCode, payOrder.getIfCode()); //ifCode
        queryWrapper.eq(DivisionReceiver::getState, CS.PUB_USABLE); // 可用状态的账号
        queryWrapper.eq(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_SUCCESS); // 可用状态的账号
        queryWrapper.in(DivisionReceiver::getReceiverId, customMap.keySet()); // 接收方ID
        if (JeepayKit.getIfCodeOrigin(payOrder.getIfCode()).equals(CS.IF_CODE.YEEPAY)) {
            // 订单分账预览，使用订单分账入账方类型
            queryWrapper.eq(DivisionReceiver::getChannelAccnoScene, DivisionReceiver.CHANNEL_ACCNO_SCENE_ORDER);
        }

        // 全部分账账号
        List<DivisionReceiver> allMchReceiver = this.list(queryWrapper);
        if(CollUtil.isEmpty(allMchReceiver)){
            log.info("{}allMchReceiver is empty.", payOrder.getPayOrderId());
            return receiverList;
        }

        // 构造接收方信息
        for (DivisionReceiver divisionReceiver : allMchReceiver) {

            // 自定义接收方信息
            CustomerDivisionReceiver customerDivisionReceiver = customMap.get(divisionReceiver.getReceiverId());

            // 查询匹配相同的项目
            if(customerDivisionReceiver != null){

                // 重新对分账比例赋值
                if(customerDivisionReceiver.getDivisionProfit() != null){
                    divisionReceiver.setDivisionProfit(customerDivisionReceiver.getDivisionProfit());
                }

                // 分账金额
                if(customerDivisionReceiver.getDivisionAmount() != null){
                    divisionReceiver.addExt("divisionAmount", customerDivisionReceiver.getDivisionAmount());
                }

                if (StringUtils.isNotBlank(customerDivisionReceiver.getRemark())) {
                    divisionReceiver.setRemark(customerDivisionReceiver.getRemark());
                }

                receiverList.add(divisionReceiver);
            }
        }

        return receiverList;
    }

    /** 余额分账：分账前/分账预览构造  全部分账接收方 */
    public List<DivisionReceiver> buildBalanceDivisionReceivers(List<CustomerDivisionReceiver> customerDivisionReceiverList, String ifCode, String mchNo) {

        // 请求中的分账接收方map
        Map<Long, CustomerDivisionReceiver> customMap = new HashMap<>();
        for (CustomerDivisionReceiver customerDivisionReceiver : customerDivisionReceiverList) {
            customMap.put(customerDivisionReceiver.getReceiverId(), customerDivisionReceiver);
        }

        // 查询已入库绑定的 全部分账列表
        LambdaQueryWrapper<DivisionReceiver> queryWrapper = DivisionReceiver.gw();

        queryWrapper.eq(DivisionReceiver::getMchNo, mchNo); //mchNo
        queryWrapper.eq(DivisionReceiver::getIfCode, ifCode); //ifCode
        queryWrapper.eq(DivisionReceiver::getState, CS.PUB_USABLE); // 可用状态的账号
        queryWrapper.eq(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_SUCCESS); // 可用状态的账号
        queryWrapper.in(DivisionReceiver::getReceiverId, customMap.keySet()); // 接收方ID
        if (JeepayKit.getIfCodeOrigin(ifCode).equals(CS.IF_CODE.YEEPAY)) {
            // 余额分账预览，使用余额分账入账方类型
            queryWrapper.eq(DivisionReceiver::getChannelAccnoScene, DivisionReceiver.CHANNEL_ACCNO_SCENE_BALANCE);
        }

        // 分账接收方
        List<DivisionReceiver> receiverList = new ArrayList<>();

        // 全部分账账号
        List<DivisionReceiver> allMchReceiver = this.list(queryWrapper);
        if(CollUtil.isEmpty(allMchReceiver)){
            log.info("查询分账接收方allMchReceiver is empty");
            return null;
        }

        // 构造接收方信息
        for (DivisionReceiver divisionReceiver : allMchReceiver) {

            // 自定义接收方信息
            CustomerDivisionReceiver customerDivisionReceiver = customMap.get(divisionReceiver.getReceiverId());

            // 查询匹配相同的项目
            if(customerDivisionReceiver != null){

                // 重新对分账比例赋值
                if(customerDivisionReceiver.getDivisionProfit() != null){
                    divisionReceiver.setDivisionProfit(customerDivisionReceiver.getDivisionProfit());
                }

                // 分账金额
                if(customerDivisionReceiver.getDivisionAmount() != null){
                    divisionReceiver.addExt("divisionAmount", customerDivisionReceiver.getDivisionAmount());
                }

                if (StringUtils.isNotBlank(customerDivisionReceiver.getRemark())) {
                    divisionReceiver.setRemark(customerDivisionReceiver.getRemark());
                }

                receiverList.add(divisionReceiver);
            }
        }

        return receiverList;
    }

    /**
     * 删除接收方
    */
    public void removeReceiver(Long recordId) {
        // 1. 校验分账接收方是否在分账模板中（不在才可删除）
        if (divisionTemplateReceiverRelaService.count(DivisionTemplateReceiverRela.gw().eq(DivisionTemplateReceiverRela::getReceiverId, recordId)) > 0) {
            throw new BizException("删除失败，分账接收方已绑定至分账模板！");
        }
        // 2. 删除分账接收方
        boolean result = this.removeById(recordId);
        if (!result) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_DELETE);
        }
    }


}
