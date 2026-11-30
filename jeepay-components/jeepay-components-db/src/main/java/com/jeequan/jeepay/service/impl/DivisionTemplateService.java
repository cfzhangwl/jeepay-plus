package com.jeequan.jeepay.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.mapper.DivisionTemplateMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * <p>
 * 分账模板表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2024-09-14
 */
@Service
public class DivisionTemplateService extends ServiceImpl<DivisionTemplateMapper, DivisionTemplate> {

    @Autowired private MchInfoService mchInfoService;
    @Autowired private DivisionReceiverService divisionReceiverService;
    @Autowired private DivisionTemplateReceiverRelaService divisionTemplateReceiverRelaService;
    @Autowired private MchDivisionPassageService mchDivisionPassageService;

    /** 列表 */
    public IPage<DivisionTemplate> selectPage(IPage iPage, DivisionTemplate queryObject) {
        LambdaQueryWrapper<DivisionTemplate> condition = DivisionTemplate.gw();
        condition.eq(queryObject.getTemplateId() != null, DivisionTemplate::getTemplateId, queryObject.getTemplateId());
        condition.like(StringUtils.isNotBlank(queryObject.getTemplateName()), DivisionTemplate::getTemplateName, queryObject.getTemplateName());
        condition.eq(StringUtils.isNotBlank(queryObject.getIfCode()), DivisionTemplate::getIfCode, queryObject.getIfCode());
        condition.eq(StringUtils.isNotBlank(queryObject.getChannelMchNo()), DivisionTemplate::getChannelMchNo, queryObject.getChannelMchNo());
        condition.eq(StringUtils.isNotBlank(queryObject.getMchNo()), DivisionTemplate::getMchNo, queryObject.getMchNo());
        condition.eq(StringUtils.isNotBlank(queryObject.getAgentNo()), DivisionTemplate::getAgentNo, queryObject.getAgentNo());

        // 扩展员仅查询自己的数据
        condition.in(queryObject.extv().getLong("queryEpUserMchList") != null, DivisionTemplate::getMchNo, mchInfoService.queryEpUserMchList(queryObject.extv().getLong("queryEpUserMchList")));

        //时间倒序
        condition.orderByDesc(DivisionTemplate::getCreatedAt);
        return page(iPage, condition);
    }

    /** 新增 */
    @Transactional(rollbackFor = Exception.class)
    public void addRecord(DivisionTemplate record, String templateReceiverRelas) {
        if (StringUtils.isEmpty(record.getMchNo())) {
            throw new BizException("商户号不能为空");
        }
        MchInfo mchInfo = mchInfoService.getById(record.getMchNo());
        if (mchInfo == null) {
            throw new BizException("商户不存在");
        }
        if (StringUtils.isBlank(record.getAgentNo())) {
            record.setAgentNo(mchInfo.getAgentNo());
        }

        // 分账接收方关联关系入库
        List<DivisionTemplateReceiverRela> templateReceiverRelaList = JSONArray.parseArray(templateReceiverRelas, DivisionTemplateReceiverRela.class);
        if (CollUtil.isEmpty(templateReceiverRelaList)) {
            throw new BizException("请选择分账接受方");
        }

        // 模板入库
        boolean result = save(record);
        if(!result){
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
        }

        // 分账接收方关联关系入库
        addDivisionTemplateReceiverRelas(record, templateReceiverRelas);
    }

    /** 分账接收方关联关系入库 */
    private void addDivisionTemplateReceiverRelas(DivisionTemplate record, String templateReceiverRelas) {
        // 分账接收方关联关系入库
        List<DivisionTemplateReceiverRela> templateReceiverRelaList = JSONArray.parseArray(templateReceiverRelas, DivisionTemplateReceiverRela.class);
        if (CollUtil.isEmpty(templateReceiverRelaList)) {
            throw new BizException("数据填写错误，请选择分账接受方");
        }

        // 校验 最大比例不能超过100%
        BigDecimal totalProfit = BigDecimal.ZERO;
        for (DivisionTemplateReceiverRela rela : templateReceiverRelaList) {
            if (StringUtils.isBlank(rela.getDivisionProfit())) {
                throw new BizException("数据填写错误，分账比例或金额不可为空");
            }

            if (DivisionTemplateReceiverRela.DIVISION_TYPE_RATE.equals(rela.getDivisionType())) {
                totalProfit = totalProfit.add(new BigDecimal(rela.getDivisionProfit()));
            }
        }
        if (totalProfit.compareTo(new BigDecimal("100")) > 0) {
            throw new BizException("数据填写错误，分账比例总和不可超过100%");
        }

        // 前端接收方参数转Map<receiveId, DivisionTemplateReceiverRela>
        Map<Long, DivisionTemplateReceiverRela> templateReceiverRelaMap = templateReceiverRelaList.stream()
                .collect(Collectors.toMap(DivisionTemplateReceiverRela::getReceiverId, Function.identity(), (r1, r2) -> r2));

        // 筛选分账接收方
        List<DivisionReceiver> divisionReceiverList = divisionReceiverService.list(DivisionReceiver.gw()
                .in(DivisionReceiver::getReceiverId, templateReceiverRelaMap.keySet())
                .eq(DivisionReceiver::getIfCode, record.getIfCode())
                .eq(DivisionReceiver::getMchNo, record.getMchNo())
        );

        // 分账模板&分账接收方 关联关系
        List<DivisionTemplateReceiverRela> relaList = new LinkedList<>();
        for (DivisionReceiver divisionReceiver : divisionReceiverList) {
            DivisionTemplateReceiverRela rela = templateReceiverRelaMap.get(divisionReceiver.getReceiverId());
            if (rela == null) {
                continue;
            }

            DivisionTemplateReceiverRela addRecord = new DivisionTemplateReceiverRela();
            addRecord.setTemplateId(record.getTemplateId()); // 模板ID
            addRecord.setTemplateName(record.getTemplateName()); // 模板名称
            addRecord.setIfCode(record.getIfCode());

            addRecord.setDivisionType(rela.getDivisionType()); // 分账方式：FIX-固定金额，RATE-入账比例
            if (DivisionTemplateReceiverRela.DIVISION_TYPE_RATE.equals(rela.getDivisionType())) {
                addRecord.setDivisionProfit(new BigDecimal(rela.getDivisionProfit()).divide(new BigDecimal(100)).toPlainString());
            }else if (DivisionTemplateReceiverRela.DIVISION_TYPE_FIX.equals(rela.getDivisionType())) {
                addRecord.setDivisionProfit(AmountUtil.convertDollar2Cent(rela.getDivisionProfit()));
            }

            // 接收方信息
            addRecord.setReceiverId(divisionReceiver.getReceiverId());
            addRecord.setReceiverAlias(divisionReceiver.getReceiverAlias());
            addRecord.setAccNo(divisionReceiver.getAccNo());
            addRecord.setAccName(divisionReceiver.getAccName());
            addRecord.setChannelAccNo(divisionReceiver.getChannelAccNo());
            addRecord.setChannelMchNo(divisionReceiver.getChannelMchNo());

            relaList.add(addRecord);
        }

        boolean result = divisionTemplateReceiverRelaService.saveBatch(relaList);
        if (!result) {
            throw new BizException(ApiCodeEnum.SYSTEM_ERROR, "分账接收方配置失败");
        }
    }

    /** 更新 */
    @Transactional(rollbackFor = Exception.class)
    public void updateRecord(DivisionTemplate record, String templateReceiverRelas) {
        if (StringUtils.isEmpty(record.getMchNo())) {
            throw new BizException("商户号不能为空");
        }
        MchInfo mchInfo = mchInfoService.getById(record.getMchNo());
        if (mchInfo == null) {
            throw new BizException("商户不存在");
        }
        record.setAgentNo(mchInfo.getAgentNo());

        boolean result = updateById(record);
        if (!result) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
        }

        // 分账接收方关联关系 删除
        result = divisionTemplateReceiverRelaService.remove(DivisionTemplateReceiverRela.gw()
                .eq(DivisionTemplateReceiverRela::getTemplateId, record.getTemplateId())
        );
        if (!result) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
        }

        // 分账接收方关联关系 入库
        addDivisionTemplateReceiverRelas(record, templateReceiverRelas);
    }

    /** 删除 */
    public void removeRecord(Long recordId, String mchNo, String agentNo) {
        // 应用-通道  已选择模板，不可删除
        if (mchDivisionPassageService.count(MchDivisionPassage.gw()
                .eq(MchDivisionPassage::getTemplateId, recordId)
                .eq(StringUtils.isNotBlank(mchNo), MchDivisionPassage::getMchNo, mchNo)
                .eq(StringUtils.isNotBlank(agentNo), MchDivisionPassage::getAgentNo, agentNo)
        ) > 0) {
            throw new BizException("应用已绑定该模板，不可删除");
        }

        // 同时删除 分账接收方关联关系
        divisionTemplateReceiverRelaService.remove(DivisionTemplateReceiverRela.gw().eq(DivisionTemplateReceiverRela::getTemplateId, recordId));

        removeById(recordId);
    }

}
