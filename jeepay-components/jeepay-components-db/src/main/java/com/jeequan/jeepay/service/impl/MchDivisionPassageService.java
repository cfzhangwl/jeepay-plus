package com.jeequan.jeepay.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.db.entity.MchApp;
import com.jeequan.jeepay.db.entity.MchDivisionPassage;
import com.jeequan.jeepay.service.mapper.MchAppMapper;
import com.jeequan.jeepay.service.mapper.MchDivisionPassageMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * <p>
 * 商户分账通道 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2024-09-14
 */
@Service
public class MchDivisionPassageService extends ServiceImpl<MchDivisionPassageMapper, MchDivisionPassage> {

    @Autowired private MchAppMapper mchAppMapper;

    /** 列表 */
    public IPage<MchDivisionPassage> selectPage(IPage iPage, MchDivisionPassage queryObject) {
        LambdaQueryWrapper<MchDivisionPassage> condition = MchDivisionPassage.gw();
        condition.eq(queryObject.getId() != null, MchDivisionPassage::getId, queryObject.getId());
        condition.like(StringUtils.isNotEmpty(queryObject.getAppId()), MchDivisionPassage::getAppId, queryObject.getAppId());
        condition.eq(StringUtils.isNotEmpty(queryObject.getMchNo()), MchDivisionPassage::getMchNo, queryObject.getMchNo());
        condition.eq(StringUtils.isNotEmpty(queryObject.getIfCode()), MchDivisionPassage::getIfCode, queryObject.getIfCode());
        condition.eq(queryObject.getDivisionMode() != null, MchDivisionPassage::getDivisionMode, queryObject.getDivisionMode());
        condition.eq(StringUtils.isNotEmpty(queryObject.getAgentNo()), MchDivisionPassage::getAgentNo, queryObject.getAgentNo());

        //时间倒序
        condition.orderByDesc(MchDivisionPassage::getCreatedAt);
        return page(iPage, condition);
    }

    /** 优先查询门店分账配置，无配置则查询应用默认配置 */
    public MchDivisionPassage selectUseablePassage(String appId, String ifCode, Long storeId) {

        if (storeId != null) {
            MchDivisionPassage mchDivisionPassage = selectOneByUniqueKey(appId, ifCode, storeId);
            if (mchDivisionPassage != null) {
                return mchDivisionPassage;
            }
        }

        return getOne(MchDivisionPassage.gw()
                .eq(MchDivisionPassage::getAppId, appId)
                .eq(MchDivisionPassage::getIfCode, ifCode)
                .isNull(MchDivisionPassage::getStoreId)
        );
    }


    /** 优先查询门店分账配置，无配置则查询应用默认配置,  此处的区别是：  明确传入了storeId 如果查询不到将返回空，  原方法是确保可获取到一个可用的配置信息 */
    public MchDivisionPassage selectUseablePassageByConfigs(String appId, String ifCode, Long storeId) {

        if (storeId != null) {
            return selectOneByUniqueKey(appId, ifCode, storeId);
        }

        return getOne(MchDivisionPassage.gw()
                .eq(MchDivisionPassage::getAppId, appId)
                .eq(MchDivisionPassage::getIfCode, ifCode)
                .isNull(MchDivisionPassage::getStoreId)
        );
    }

    /** 根据应用AppId、IfCode 查询 所有分账通道配置，包含门店配置 */
    public List<MchDivisionPassage> selectPassageList(String appId, String ifCode) {
        return list(MchDivisionPassage.gw()
                .eq(MchDivisionPassage::getAppId, appId)
                .eq(MchDivisionPassage::getIfCode, ifCode)
        );
    }

    /** 根据应用AppId、IfCode、StoreId查询分账通道配置 */
    public MchDivisionPassage selectOneByUniqueKey(String appId, String ifCode, Long storeId) {
        return getOne(MchDivisionPassage.gw()
                .eq(MchDivisionPassage::getAppId, appId)
                .eq(MchDivisionPassage::getIfCode, ifCode)
                .eq(MchDivisionPassage::getStoreId, storeId)
        );
    }

    /** 新增 */
    public void saveRecord(List<MchDivisionPassage> passageList, boolean isRemove) {
        if (CollUtil.isEmpty(passageList)) {
            throw new BizException("暂无配置");
        }

        Set<Long> storeIdSet = new HashSet<>();
        for (MchDivisionPassage mchDivisionPassage : passageList) {
            if (mchDivisionPassage.getStoreId() != null) {
                if (storeIdSet.contains(mchDivisionPassage.getStoreId())) {
                    throw new BizException("门店分账配置重复，请重新选择门店");
                }
                storeIdSet.add(mchDivisionPassage.getStoreId());
            }
            if (StringUtils.isBlank(mchDivisionPassage.getIfCode())) {
                throw new BizException("请选择渠道");
            }
            if (StringUtils.isBlank(mchDivisionPassage.getAppId())) {
                throw new BizException("请选择应用");
            }
            MchApp mchApp = mchAppMapper.selectById(mchDivisionPassage.getAppId());
            if (mchApp == null) {
                throw new BizException("商户应用不存在");
            }

            if(isRemove){ // 保持原逻辑线删除后插入
                remove(MchDivisionPassage.gw()
                        .eq(MchDivisionPassage::getAppId, mchDivisionPassage.getAppId())
                        .eq(MchDivisionPassage::getIfCode, mchDivisionPassage.getIfCode()));
                mchDivisionPassage.setId(null);
            }

            mchDivisionPassage.setMchNo(mchApp.getMchNo());
            mchDivisionPassage.setAgentNo(mchApp.getAgentNo());
        }

        boolean result = saveOrUpdateBatch(passageList);
        if (!result) {
            throw new BizException("操作失败");
        }
    }

}
