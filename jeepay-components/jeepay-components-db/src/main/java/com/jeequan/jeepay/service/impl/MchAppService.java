package com.jeequan.jeepay.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.utils.StringKit;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.mapper.MchAppMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <p>
 * 商户应用表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-06-15
 */
@Service
public class MchAppService extends ServiceImpl<MchAppMapper, MchApp> {

    @Autowired private PayOrderService payOrderService;
    @Autowired private MchPayPassageService mchPayPassageService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private MchAppMapper mchAppMapper;
    @Autowired private TransferOrderService transferOrderService;

    @Transactional(rollbackFor = Exception.class)
    public void removeByAppId(String appId) {

        // 1.查看当前应用是否存在交易数据
        long payCount = payOrderService.count(PayOrder.gw().eq(PayOrder::getAppId, appId));
        if (payCount > 0) {
            throw new BizException("该应用已存在交易数据，不可删除");
        }

        // 1.1是否存在转账交易
        long transferCount = transferOrderService.count(TransferOrder.gw().eq(TransferOrder::getAppId, appId));
        if (transferCount > 0) {
            throw new BizException("该应用已存在转账数据，不可删除");
        }

        // 2.删除应用关联的支付通道
        mchPayPassageService.remove(MchPayPassage.gw().eq(MchPayPassage::getAppId, appId));

        // 3.删除应用配置的支付参数
        payInterfaceConfigService.remove(PayInterfaceConfig.gw()
                .eq(PayInterfaceConfig::getInfoId, appId)
                .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.MCH_APP)
        );

        // 4.删除当前应用
        if (!removeById(appId)) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_DELETE);
        }
    }

    public MchApp selectById(String appId) {
        MchApp mchApp = this.getById(appId);
        if (mchApp == null) {
            return null;
        }
        mchApp.setAppSecret(StringKit.str2Star(mchApp.getAppSecret(), 6, 6, 6));

        return mchApp;
    }

    public IPage<MchApp> selectPage(IPage iPage, MchApp mchApp) {

        LambdaQueryWrapper<MchApp> wrapper = MchApp.gw();
        wrapper.eq(StringUtils.isNotBlank(mchApp.getMchNo()), MchApp::getMchNo, mchApp.getMchNo());
        wrapper.eq(StringUtils.isNotEmpty(mchApp.getAppId()), MchApp::getAppId, mchApp.getAppId());
        wrapper.eq(StringUtils.isNotEmpty(mchApp.getAppName()), MchApp::getAppName, mchApp.getAppName());
        wrapper.eq(StringUtils.isNotEmpty(mchApp.getAgentNo()), MchApp::getAgentNo, mchApp.getAgentNo());
        wrapper.eq(StringUtils.isNotEmpty(mchApp.getTopAgentNo()), MchApp::getTopAgentNo, mchApp.getTopAgentNo());

        wrapper.eq(mchApp.getDefaultFlag() != null, MchApp::getDefaultFlag, mchApp.getDefaultFlag());
        wrapper.eq(mchApp.getState() != null, MchApp::getState, mchApp.getState());

        if (mchApp.getExt() != null) {
            String unionSearchId = mchApp.getExt().getString("unionSearchId");
            if (StringUtils.isNotBlank(unionSearchId)) {

                List<String> mchNoList = new ArrayList<>();
                List<MchInfo> list = mchInfoService.list(MchInfo.gw().like(MchInfo::getMchName, unionSearchId));
                if (CollUtil.isNotEmpty(list)) {
                    mchNoList = list.stream().map(MchInfo::getMchNo).collect(Collectors.toList());
                }

                List<String> finalMchNoList = mchNoList;
                wrapper.and(i -> {
                    i.like(MchApp::getAppId, unionSearchId)
                    .or().like(MchApp::getAppName, unionSearchId)
                    .or().like(MchApp::getMchNo, unionSearchId)
                    .or().in(CollUtil.isNotEmpty(finalMchNoList), MchApp::getMchNo, finalMchNoList);
                });
            }

            // 扩展员仅查询自己的数据
            wrapper.in(mchApp.extv().getLong("queryEpUserMchList") != null, MchApp::getMchNo, mchInfoService.queryEpUserMchList(mchApp.extv().getLong("queryEpUserMchList")));

        }
        wrapper.orderByDesc(MchApp::getCreatedAt);

        IPage<MchApp> pages = this.page(iPage, wrapper);

        pages.getRecords().stream().forEach(item -> item.setAppSecret(StringKit.str2Star(item.getAppSecret(), 6, 6, 6)));

        return pages;
    }

    public MchApp getOneByMch(String mchNo, String appId){
        return getOne(MchApp.gw().eq(MchApp::getMchNo, mchNo).eq(MchApp::getAppId, appId));
    }

    public MchApp getDefaultApp(String mchNo) {
        List<MchApp> list = list(MchApp.gw().eq(MchApp::getDefaultFlag, CS.YES).eq(MchApp::getMchNo, mchNo));
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    public List<MchApp> selectAllIsvsubMchApp() {
        return this.selectAllMchApp((byte) 2);
    }

    public List<MchApp> selectAllNormalMchApp() {
        return this.selectAllMchApp((byte) 1);
    }

    public List<MchApp> selectAllMchApp(Byte type) {
        Map<String, Object> params = new HashMap<>();
        params.put("type", type);

        return mchAppMapper.selectMchAppList(params);
    }

}
