package com.jeequan.jeepay.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.mapper.MchStoreMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;

/**
 * <p>
 * 商户门店表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-12-28
 */
@Slf4j
@Service
public class MchStoreService extends ServiceImpl<MchStoreMapper, MchStore> {

    @Autowired private PayOrderService payOrderService;
    @Autowired private MchStoreDeviceService mchStoreDeviceService;
    @Autowired private MchQrcodeCardService mchQrcodeCardService;
    @Autowired private SysUserService userService;
    @Autowired private SysUserMchStoreRelaService mchStoreRelaService;
    @Autowired private MchInfoService mchInfoService;

    /** 获取到默认门店 **/
    public MchStore queryDefaultStore(String mchNo){
        return this.getOne(MchStore.gw().eq(MchStore::getMchNo, mchNo).eq(MchStore::getDefaultFlag, CS.YES), false);
    }

    /** 修改当前商户下所有门店为非默认 **/
    public void updateAllDefaultFlag(String mchNo) {
        MchStore mchStore = new MchStore();
        mchStore.setDefaultFlag(CS.NO);
        baseMapper.update(mchStore, MchStore.gw().eq(MchStore::getMchNo, mchNo));
    }


    /** 删除门店 **/
    @Transactional
    public void deleteStore(Long recordId, boolean isMchDelete) {

        // 校验当前门店
        MchStore mchStore = getById(recordId);
        if (mchStore == null) {
            throw new BizException("门店不存在");
        }
        if (!isMchDelete) {
            if (mchStore.getDefaultFlag() == CS.YES) {
                throw new BizException("默认门店不可删除");
            }
            // 商户门店数不可为空
            long storeCount = count(MchStore.gw().eq(MchStore::getMchNo, mchStore.getMchNo()));
            if (storeCount <= 1) {
                throw new BizException("不可删除商户最后一个门店");
            }
        }

        // 判断门店是否已配置关联
        List<PayOrder> payOrderList = payOrderService.list(PayOrder.gw().eq(PayOrder::getStoreId, recordId));
        if (CollectionUtil.isNotEmpty(payOrderList)) {
            throw new BizException("已存在订单，不可删除");
        }

        // 门店设备配置
        List<MchStoreDevice> storeDeviceList = mchStoreDeviceService.list(MchStoreDevice.gw().eq(MchStoreDevice::getStoreId, recordId));

        // 商户码牌
        List<MchQrcodeCard> qrcodeCardList = mchQrcodeCardService.list(MchQrcodeCard.gw().eq(MchQrcodeCard::getStoreId, recordId));

        if (storeDeviceList.size() > 0) {
            boolean updateDevice = mchStoreDeviceService.update(
                    new LambdaUpdateWrapper<MchStoreDevice>()
                            .eq(MchStoreDevice::getStoreId, recordId)
                            .set(MchStoreDevice::getBindState, CS.NO)
                            .set(MchStoreDevice::getMchNo, "")
            );
            if (!updateDevice) {
                log.info("解绑门店设备配置失败");
                throw new BizException("解绑门店设备配置失败，请联系管理员。");
            }
        }
        if (qrcodeCardList.size() > 0) {
            // 更新门店码牌配置
            boolean updateCard = mchQrcodeCardService.update(new LambdaUpdateWrapper<MchQrcodeCard>()
                    .eq(MchQrcodeCard::getStoreId, recordId)
                    .set(MchQrcodeCard::getBindState, CS.NO)
                    .set(MchQrcodeCard::getMchNo, ""));
            if (!updateCard) {
                log.info("更新门店码牌配置失败");
                throw new BizException("更新门店码牌配置失败，请联系管理员。");
            }
        }

        // 删除门店
        int result = baseMapper.deleteById(recordId);
        if (result == 0) {
            throw new BizException("删除门店信息失败，请联系管理员。");
        }
    }

    public IPage listByPage(IPage iPage, MchStore mchStore, LambdaQueryWrapper<MchStore> wrapper, JSONObject paramJSON) {

        wrapper.eq(StringUtils.isNotEmpty(mchStore.getMchNo()), MchStore::getMchNo, mchStore.getMchNo());

        wrapper.eq(StringUtils.isNotEmpty(mchStore.getTopAgentNo()), MchStore::getTopAgentNo, mchStore.getTopAgentNo());
        wrapper.eq(StringUtils.isNotEmpty(mchStore.getAgentNo()), MchStore::getAgentNo, mchStore.getAgentNo());

        wrapper.eq(StringUtils.isNotEmpty(mchStore.getAlipayShopStatus()), MchStore::getAlipayShopStatus, mchStore.getAlipayShopStatus());

        wrapper.eq(mchStore.getStoreId() != null, MchStore::getStoreId, mchStore.getStoreId());
        wrapper.eq(mchStore.getDefaultFlag() != null, MchStore::getDefaultFlag, mchStore.getDefaultFlag());

        wrapper.like(StringUtils.isNotEmpty(mchStore.getStoreName()), MchStore::getStoreName, mchStore.getStoreName());

        // 扩展员仅查询自己的数据
        wrapper.in(mchStore.extv().getLong("queryEpUserMchList") != null, MchStore::getMchNo, mchInfoService.queryEpUserMchList(mchStore.extv().getLong("queryEpUserMchList")));

        wrapper.orderByDesc(MchStore::getDefaultFlag);

        wrapper.orderByDesc(MchStore::getCreatedAt);

        if (paramJSON != null) {
            String unionStoreInfo = paramJSON.getString("unionStoreInfo");
            if (StringUtils.isNotBlank(unionStoreInfo)) {
                wrapper.and(i -> i.like(MchStore::getStoreId, unionStoreInfo)
                        .or().like(MchStore::getStoreName, unionStoreInfo));
            }
        }

        return page(iPage, wrapper);
    }

    public IPage<MchStore> getBindStoreList(IPage iPage, MchStore mchStore, LambdaQueryWrapper<MchStore> wrapper, JSONObject paramJSON) {

        IPage<MchStore> storeList = listByPage(iPage, mchStore, wrapper, paramJSON);
        // 待绑定门店的用户ID
        String userId = paramJSON.getString("userId");
        HashMap<String, String> userIdMap = new HashMap<>();
        Byte userType = paramJSON.getByte("userType");
        // 店长增加条件
        if (SysUser.UEST_TYPE_DIRECTOR == userType) {
            // 非本用户绑定的店长类型门店
            List<SysUserMchStoreRela> relaList = mchStoreRelaService.list(
                    SysUserMchStoreRela.gw()
                            .ne(StringUtils.isNotEmpty(userId), SysUserMchStoreRela::getSysUserId, userId)
                            .eq(SysUserMchStoreRela::getUserType, SysUser.UEST_TYPE_DIRECTOR)
            );

            if (CollectionUtil.isNotEmpty(relaList)) {
                relaList.stream().forEach(item ->{
                    userIdMap.put(item.getStoreId()+"", item.getStoreId()+"");
                });

                // 门店是否有店长
                storeList.getRecords().stream().forEach(item -> {
                    if (StringUtils.isNotEmpty(userIdMap.get(item.getStoreId()+""))) {
                        item.addExt("hasDirector", true);
                    }else {
                        item.addExt("hasDirector", false);
                    }
                });

                return storeList;
            }

        }

        return storeList;
    }

    /** 修改当前商户下所有门店为非默认,  并且更改当前门面为默认 **/
    @Transactional
    public void updateDefaultFlagByMchNo(String mchNo, Long storeId) {

        MchStore mchStore = new MchStore();
        mchStore.setDefaultFlag(CS.NO);
        baseMapper.update(mchStore, MchStore.gw().eq(MchStore::getMchNo, mchNo));

        mchStore = new MchStore();
        mchStore.setDefaultFlag(CS.YES);
        baseMapper.update(mchStore, MchStore.gw().eq(MchStore::getMchNo, mchNo).eq(MchStore::getStoreId, storeId));

    }

}
