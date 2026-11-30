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
package com.jeequan.jeepay.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.RandomUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.paychannel.IIsvmchStoreDeviceService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.device.ZwParams;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.model.terminal.TerminalChannelModel;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.mapper.MchStoreDeviceMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 商户门店设备配置表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-12-28
 */
@Service
public class MchStoreDeviceService extends ServiceImpl<MchStoreDeviceMapper, MchStoreDevice> {

    @Autowired MchQrcodeCardService mchQrcodeCardService;
    @Autowired MchQrcDeviceRelaService mchQrcDeviceRelaService;
    @Autowired DeviceProvideConfigService deviceProvideConfigService;
    @Autowired PayInterfaceConfigService payInterfaceConfigService;
    @Autowired PayInterfaceDefineService payInterfaceDefineService;
    @Autowired MchInfoService mchInfoService;
    @Autowired MchStoreService mchStoreService;

    /**
     * 查询可用的播报、打印设备
     */
    public List<JSONObject> selectAvailableDeviceList(String mchNo, Long storeId, List<Byte> deviceTypeList) {

        Map<String, Object> params = new HashMap<>();
        if (StringUtils.isNotBlank(mchNo)) params.put("mchNo", mchNo);
        if (storeId != null) params.put("storeId", storeId);
        if (deviceTypeList != null && deviceTypeList.size() > 0) params.put("deviceTypeList", deviceTypeList);

        return baseMapper.selectAvailableDeviceList(params);

    }

    public IPage<MchStoreDevice> selectPage(IPage iPage, MchStoreDevice mchStoreDevice, LambdaQueryWrapper<MchStoreDevice> gw) {

        gw.orderByDesc(MchStoreDevice::getCreatedAt);

        gw.eq(mchStoreDevice.getDeviceId() != null, MchStoreDevice::getDeviceId, mchStoreDevice.getDeviceId());
        gw.eq(mchStoreDevice.getStoreId() != null, MchStoreDevice::getStoreId, mchStoreDevice.getStoreId());
        gw.eq(StringUtils.isNotBlank(mchStoreDevice.getMchNo()), MchStoreDevice::getMchNo, mchStoreDevice.getMchNo());
        gw.eq(StringUtils.isNotBlank(mchStoreDevice.getAppId()), MchStoreDevice::getAppId, mchStoreDevice.getAppId());
        gw.eq(StringUtils.isNotBlank(mchStoreDevice.getAgentNo()), MchStoreDevice::getAgentNo, mchStoreDevice.getAgentNo());
        gw.eq(StringUtils.isNotBlank(mchStoreDevice.getBatchId()), MchStoreDevice::getBatchId, mchStoreDevice.getBatchId());
        gw.like(StringUtils.isNotBlank(mchStoreDevice.getDeviceName()), MchStoreDevice::getDeviceName, mchStoreDevice.getDeviceName());
        gw.eq(StringUtils.isNotBlank(mchStoreDevice.getProvider()), MchStoreDevice::getProvider, mchStoreDevice.getProvider());
        gw.like(StringUtils.isNotBlank(mchStoreDevice.getDeviceNo()), MchStoreDevice::getDeviceNo, mchStoreDevice.getDeviceNo());
        gw.eq(null != mchStoreDevice.getState(), MchStoreDevice::getState, mchStoreDevice.getState());
        gw.eq(null != mchStoreDevice.getDeviceType(), MchStoreDevice::getDeviceType, mchStoreDevice.getDeviceType());
        gw.eq(null != mchStoreDevice.getBindState(), MchStoreDevice::getBindState, mchStoreDevice.getBindState());
        gw.eq(null != mchStoreDevice.getConfigId(), MchStoreDevice::getConfigId, mchStoreDevice.getConfigId());
        gw.eq(StringUtils.isNotEmpty(mchStoreDevice.getAlipayShopId()), MchStoreDevice::getAlipayShopId, mchStoreDevice.getAlipayShopId());

        JSONArray subAgentNoList = mchStoreDevice.getExt().getJSONArray("subAgentNoList");
        gw.in(CollUtil.isNotEmpty(subAgentNoList), MchStoreDevice::getAgentNo, subAgentNoList);

        if (mchStoreDevice.getExt() != null && StringUtils.isNotEmpty(mchStoreDevice.getExt().getString("unionDeviceType"))) {
            String[] deviceTypeArr = mchStoreDevice.getExt().getString("unionDeviceType").split(",");
            List<String> deviceTypeList = Arrays.asList(deviceTypeArr);
            gw.in(CollUtil.isNotEmpty(deviceTypeList), MchStoreDevice::getDeviceType, deviceTypeList);
        }

        // 融合搜索内容，包括商户号、设备ID、设备名称
        String appSearchData = mchStoreDevice.getExt().getString("appSearchData");
        if (StringUtils.isNotBlank(appSearchData)) {
            gw.and(i -> {
                i.like(MchStoreDevice::getDeviceId, appSearchData);
                i.or().like(MchStoreDevice::getDeviceName, appSearchData);
                i.or().like(MchStoreDevice::getDeviceNo, appSearchData);
                i.or().like(MchStoreDevice::getMchNo, appSearchData);
            });
        }

        // 扩展员仅查询自己的数据
        gw.in(mchStoreDevice.extv().getLong("queryEpUserMchList") != null, MchStoreDevice::getMchNo, mchInfoService.queryEpUserMchList(mchStoreDevice.extv().getLong("queryEpUserMchList")));

        IPage<MchStoreDevice> page = page(iPage, gw);

        // 添加厂商配置信息
        if (CollUtil.isNotEmpty(page.getRecords())) {
            List<Long> configIdList = page.getRecords().stream().map(MchStoreDevice::getConfigId).collect(Collectors.toList());

            List<DeviceProvideConfig> configList = deviceProvideConfigService.list(DeviceProvideConfig.gw()
                    .select(DeviceProvideConfig::getConfigId, DeviceProvideConfig::getConfigDesc).in(DeviceProvideConfig::getConfigId, configIdList));

            for (MchStoreDevice device : page.getRecords()) {
                for (DeviceProvideConfig provideConfig : configList) {
                    if (provideConfig.getConfigId().equals(device.getConfigId())) {
                        device.addExt("configDesc", provideConfig.getConfigDesc());
                    }
                }
            }
        }

        return page;
    }

    /**
     * 解绑设备
     */
    @Transactional
    public void unbind(MchStoreDevice dbRecord) {

        // 解绑设备
        boolean result = unbindByIds(Collections.singletonList(dbRecord.getDeviceId()));
        if(!result) {
            throw new BizException("解绑失败");
        }

        // 解绑初始绑定的码牌
        if (dbRecord.getDeviceType() != MchStoreDevice.DEVICE_TYPE_SPEAKER || dbRecord.getBindQrcId() == null) {
            return;
        }
        result = mchQrcodeCardService.unbindByIds(Collections.singletonList(dbRecord.getBindQrcId()));
        if(!result) {
            throw new BizException("解绑失败");
        }

        // 删除该云喇叭全部关联关系
        if (dbRecord.getDeviceType() == MchStoreDevice.DEVICE_TYPE_SPEAKER) {
            result = mchQrcDeviceRelaService.removeByDeviceId(dbRecord.getDeviceId());
            if(!result) {
                throw new BizException("解绑失败");
            }
        }
    }

    /**
     * 解绑设备
     */
    public boolean unbindByIds(List<Long> deviceIdList) {
        LambdaUpdateWrapper<MchStoreDevice> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.set(MchStoreDevice::getMchNo, "")
                .set(MchStoreDevice::getStoreId, 0L)
                .set(MchStoreDevice::getAppId, "")
                .set(MchStoreDevice::getBindState, CS.NO)
                .set(MchStoreDevice::getUnbindTime, new Date())
                .in(MchStoreDevice::getDeviceId, deviceIdList);

        return this.update(updateWrapper);
    }

    /**
     * 划拨设备
     */
    @Transactional
    public boolean allotDevice(Boolean isAllotQrcSync, String agentNo, List<Long> deviceIdList, List<String> mchNoList, List<String> subAgentNoList) {

        // 筛选已绑定的设备
        // 商户属于要划拨的代理商，可划拨；反之不可划拨
        List<MchStoreDevice> bindList = this.list(MchStoreDevice.gw()
                .in(MchStoreDevice::getDeviceId, deviceIdList)
                .eq(MchStoreDevice::getBindState, CS.YES)
        );

        // 选择的设备存在已绑定设备
        if (CollUtil.isNotEmpty(bindList)) {

            if (CollUtil.isEmpty(mchNoList)) {
                throw new BizException("设备已绑定商户，且绑定的商户不属于要划拨的代理商，请重新选择");
            }

            for (MchStoreDevice mchStoreDevice : bindList) {
                if (!mchNoList.contains(mchStoreDevice.getMchNo())) {
                    throw new BizException("设备号【" + mchStoreDevice.getDeviceNo() + "】已绑定商户，且绑定的商户不属于要划拨的代理商，请重新选择");
                }
            }
        }

        boolean result;

        // 1、同步划拨绑定的码牌
        if (isAllotQrcSync) {
            // 要同步划拨码牌的 设备集合
            List<MchStoreDevice> deviceList = this.list(MchStoreDevice.gw()
                    .in(MchStoreDevice::getDeviceId, deviceIdList)
                    .isNotNull(MchStoreDevice::getBindQrcId)
                    .ne(MchStoreDevice::getBindQrcId, 0)
            );

            if (CollUtil.isNotEmpty(deviceList)) {
                // 要同步划拨的码牌ID集合
                List<Long> qrcIdList = deviceList.stream().map(MchStoreDevice::getBindQrcId).collect(Collectors.toList());

                result = mchQrcodeCardService.allotQrc(false, agentNo, qrcIdList, mchNoList, subAgentNoList);
                if (!result) {
                    throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
                }
            }
        }


        // 2、划拨设备
        result = this.update(new LambdaUpdateWrapper<MchStoreDevice>()
                .set(MchStoreDevice::getAgentNo, agentNo)
                .in(MchStoreDevice::getDeviceId, deviceIdList)
                .and(i ->{
                    i.in(CollUtil.isNotEmpty(subAgentNoList), MchStoreDevice::getAgentNo, subAgentNoList)
                        .or().isNull(MchStoreDevice::getAgentNo)
                        .or().eq(MchStoreDevice::getAgentNo, "");
                })

        );
        if (!result) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
        }

        return true;
    }

    /**
     * 收回设备
     * @param isRecoverQrcSync 是否同步收回码牌
     * @param deviceIdList 收回的设备ID集合
     * @param subAgentNoList 可执行操作的子代理商号集合，代理商只能操作自己的下级代理
     * @param recoverAgentNo 收回到某个代理商下
     */
    @Transactional
    public boolean recoverDevice(Boolean isRecoverQrcSync, List<Long> deviceIdList, List<String> subAgentNoList, String recoverAgentNo) {

        boolean result;

        // 1、同步收回绑定的码牌
        if (isRecoverQrcSync) {
            // 要同步收回码牌的 设备集合
            List<MchStoreDevice> deviceList = this.list(MchStoreDevice.gw().in(MchStoreDevice::getDeviceId, deviceIdList));

            // 要同步收回的码牌ID集合
            List<Long> qrcIdList = new LinkedList<>();
            deviceList.forEach(item -> {
                if (item.getBindQrcId() != null) {
                    qrcIdList.add(item.getBindQrcId());
                }
            });

            if (CollUtil.isNotEmpty(qrcIdList)) {
                result = mchQrcodeCardService.recoverQrc(false, qrcIdList, subAgentNoList, recoverAgentNo);
                if (!result) {
                    throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
                }
            }
        }

        // issue=I96Z00 设备绑定无法回收
        if(this.count(MchStoreDevice.gw().in(MchStoreDevice::getDeviceId, deviceIdList).eq(MchStoreDevice::getBindState, CS.YES)) > 0){
            throw new BizException("设备已绑定商户, 无法收回。");
        }

        // 2、收回设备
        result = this.update(new LambdaUpdateWrapper<MchStoreDevice>()
                .set(MchStoreDevice::getAgentNo, StringUtils.isBlank(recoverAgentNo) ? "" : recoverAgentNo)
                .in(MchStoreDevice::getDeviceId, deviceIdList)
                .in(CollUtil.isNotEmpty(subAgentNoList), MchStoreDevice::getAgentNo, subAgentNoList)
        );
        if (!result) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
        }

        return true;
    }

    /**
     * 绑定云喇叭
     */
    @Transactional
    public boolean bindSpeakerDevice(MchStoreDevice mchStoreDevice, Long bindQrcId, List<Long> qrcList) {

        boolean result;

        // 1、修改 && 绑定云喇叭
        result = updateById(mchStoreDevice);
        if (!result) {
            throw new BizException("绑定失败");
        }

        // 2、初始配置的码牌  同步绑定到设备的商户及门店下
        if (bindQrcId != null) {

            // 添加初始绑定码牌ID
            if (!qrcList.contains(bindQrcId)) {
                qrcList.add(bindQrcId);
            }

            result = mchQrcodeCardService.bindByIds(qrcList, mchStoreDevice.getMchNo(), mchStoreDevice.getStoreId(), mchStoreDevice.getAppId(), mchStoreDevice.getAgentNo());
            if (!result) {
                throw new BizException("绑定失败");
            }
        }

        // 3、云喇叭绑定码牌
        if (null != mchStoreDevice.getBindType() && mchStoreDevice.getBindType() == MchStoreDevice.DEVICE_BIND_TYPE_QRC) {

            if (CollectionUtils.isEmpty(qrcList)) {
                throw new BizException("请选择要绑定的码牌！");
            }

            // 检查码牌ID和设备ID是否重复
            // int count = mchQrcDeviceRelaService.count(MchQrcDeviceRela.gw()
            //         .eq(MchQrcDeviceRela::getDeviceId, mchStoreDevice.getDeviceId())
            //         .in(MchQrcDeviceRela::getQrcId, qrcList)
            // );
            // if (count > 0) {
            //     throw new BizException("码牌已绑定至其他设备！");
            // }

            mchQrcDeviceRelaService.remove(MchQrcDeviceRela.gw().eq(MchQrcDeviceRela::getDeviceId, mchStoreDevice.getDeviceId()));

            List<MchQrcDeviceRela> updateList = new LinkedList<>();

            qrcList.forEach(qrcId -> {
                MchQrcDeviceRela mchQrcDeviceRela = new MchQrcDeviceRela();
                mchQrcDeviceRela.setDeviceId(mchStoreDevice.getDeviceId()).setQrcId(qrcId);

                updateList.add(mchQrcDeviceRela);
            });

            result = mchQrcDeviceRelaService.saveBatch(updateList);
            if (!result) {
                throw new BizException("绑定失败");
            }
        }

        return true;
    }

    /** 根据初始绑定码牌ID获取 云喇叭设备信息 */
    public MchStoreDevice getByBindQrcId(Long qrcId) {
        List<MchStoreDevice> deviceList = this.list(MchStoreDevice.gw().eq(MchStoreDevice::getBindQrcId, qrcId));
        if (CollectionUtils.isEmpty(deviceList)) {
            return null;
        }

        return deviceList.get(0);
    }

    public MchStoreDevice getByUniqueKey(String provider, Byte deviceType, String deviceNo) {
        List<MchStoreDevice> list = this.list(MchStoreDevice.gw()
                .eq(MchStoreDevice::getProvider, provider)
                .eq(MchStoreDevice::getDeviceType, deviceType)
                .eq(MchStoreDevice::getDeviceNo, deviceNo)
        );
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    /** 批量新增设备 */
    public ApiRes addDeviceBatch(MchStoreDevice mchStoreDevice, String[] deviceNoArr) {
        // 设备号去重
        List<String> deviceNoList = Arrays.stream(deviceNoArr).distinct().collect(Collectors.toList());
        // 同厂商  同设备类型   设备号唯一
        List<MchStoreDevice> dbDeviceList = this.list(MchStoreDevice.gw()
                .eq(MchStoreDevice::getProvider, mchStoreDevice.getProvider())
                .eq(MchStoreDevice::getDeviceType, mchStoreDevice.getDeviceType())
                .in(CollUtil.isNotEmpty(deviceNoList), MchStoreDevice::getDeviceNo, deviceNoList));
        if (CollUtil.isNotEmpty(dbDeviceList)) {
            throw new BizException("设备号【"+CollUtil.join(dbDeviceList.stream().map(MchStoreDevice::getDeviceNo).collect(Collectors.toList()), ", ")+"】重复，请检查！");
        }

        List<MchStoreDevice> list = new LinkedList<>();
        for (String deviceNo : deviceNoList) {
            MchStoreDevice newRecord = new MchStoreDevice();
            BeanUtil.copyProperties(mchStoreDevice, newRecord);
            newRecord.setDeviceName(RandomUtil.randomString(4));

            JSONObject deviceJSON = new JSONObject();
            deviceJSON.put("deviceNo", deviceNo);
            newRecord.setDeviceParams(deviceJSON.toJSONString());
            newRecord.setDeviceNo(deviceNo);

            list.add(newRecord);
        }

        if (this.saveBatch(list)) {
            return ApiRes.ok();
        }
        return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
    }

    /** 新增智网打印设备 **/
    public ApiRes addDeviceByZw(MchStoreDevice mchStoreDevice, String[] deviceNoArr) {

        List<String> deviceList = Arrays.asList(deviceNoArr);

        ZwParams.DeviceParams deviceParams = JSONObject.parseObject(mchStoreDevice.getDeviceParams(), ZwParams.DeviceParams.class);

        // 同厂商  同设备类型   设备号唯一
        List<MchStoreDevice> dbDeviceList = this.list(MchStoreDevice.gw()
                .eq(MchStoreDevice::getProvider, mchStoreDevice.getProvider())
                .eq(MchStoreDevice::getDeviceType, mchStoreDevice.getDeviceType())
                .in(MchStoreDevice::getDeviceNo, deviceList));
        if (CollUtil.isNotEmpty(dbDeviceList)) {
            throw new BizException("设备号【"+CollUtil.join(dbDeviceList.stream().map(MchStoreDevice::getDeviceNo).collect(Collectors.toList()), ", ")+"】重复，请检查！");
        }

        List<MchStoreDevice> saveList = new ArrayList<>();

        deviceList.forEach(item ->{
            MchStoreDevice newRecord = new MchStoreDevice();
            BeanUtil.copyProperties(mchStoreDevice, newRecord);
            newRecord.setDeviceName(RandomUtil.randomString(4));
            newRecord.setDeviceNo(item);
            deviceParams.setDeviceNo(item);
            newRecord.setDeviceParams(JSON.toJSONString(deviceParams));

            saveList.add(newRecord);
        });

        if (this.saveBatch(saveList)) {
            return ApiRes.ok();
        }
        return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
    }

    /** 可绑定设备 **/
    public ApiRes getChannelBindInfos(Long deviceId, String ifCode) {
        // 查询设备信息
        MchStoreDevice storeDevice = SpringBeansUtil.getBean(MchStoreDeviceService.class).getById(deviceId);

        // 查询出所有的支持通道集合
        List<String> ifCodeList = new ArrayList<>();
        payInterfaceConfigService.list(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode)
                .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.MCH_APP)
                .eq(PayInterfaceConfig::getInfoId, storeDevice.getAppId())
                .eq(PayInterfaceConfig::getIfCode, ifCode)
                .eq(PayInterfaceConfig::getState, CS.YES)
        ).stream().forEach(r -> ifCodeList.add(r.getIfCode()));

        if(ifCodeList.isEmpty()){
            return ApiRes.ok(ifCodeList);
        }


        JSONObject channelBindInfo = storeDevice.getChannelBindInfo();
        if(channelBindInfo == null){
            channelBindInfo = new JSONObject();
        }

        // 查询出所有的应用集合
        List<PayInterfaceDefine> result = payInterfaceDefineService.list(PayInterfaceDefine.gw().in(PayInterfaceDefine::getIfCode, ifCodeList));
        for (PayInterfaceDefine payInterfaceDefine : result) {

            TerminalChannelModel model = channelBindInfo.getObject(payInterfaceDefine.getIfCode(), TerminalChannelModel.class);

            // 判断是否为空
            if(model == null || model.getState() == null){
                model = new TerminalChannelModel().setState(TerminalChannelModel.STATE_NOT_BIND);
            }

            payInterfaceDefine.addExt("channelBindInfo", model);
        }

        return ApiRes.ok(result);
    }

    /** 终端报备 **/
    public ApiRes channelSendup(Long deviceId, String ifCode, Byte state, JSONObject reqParamJSON) {

        MchStoreDevice storeDevice = getById(deviceId);

        JSONObject channelBindInfo = storeDevice.getChannelBindInfo();
        if(channelBindInfo == null){
            channelBindInfo = new JSONObject();
        }

        if (storeDevice.getStoreId() == null) {
            throw new BizException("请先绑定设备");
        }

        // 单独接口的对象
        TerminalChannelModel ifCodeModel = channelBindInfo.getObject(ifCode, TerminalChannelModel.class);
        if(ifCodeModel == null){
            ifCodeModel = new TerminalChannelModel();
        }

        IIsvmchStoreDeviceService deviceService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "IsvmchStoreDeviceService", IIsvmchStoreDeviceService.class);
        if(deviceService == null){
            ifCodeModel.setState(TerminalChannelModel.STATE_FAIL).setErrInfo(ifCode + "接口不支持的操作类型");
        }else{
            // 商户信息
            MchInfo mchInfo = mchInfoService.getById(storeDevice.getMchNo());
            // 门店信息
            MchStore mchStore = mchStoreService.getById(storeDevice.getStoreId());

            if (StringUtils.isAnyEmpty(mchStore.getLat(), mchStore.getLng())) {
                throw new BizException("请先设置门店位置信息及经纬度信息");
            }

            String reqType = reqParamJSON.getString("reqType");
            if (StringUtils.isEmpty(reqType)) {
                throw new BizException("[reqType]请求类型不可为空");
            }

            MchStoreTerminal terminal = new MchStoreTerminal();
            // 设备号
            terminal.setTrmNo(storeDevice.getDeviceNo());
            // 绑定信息
            terminal.setChannelBindInfo(storeDevice.getChannelBindInfo());
            // 终端名称
            terminal.setTrmName(storeDevice.getDeviceName());
            terminal.setMchNo(mchInfo.getMchNo());
            terminal.setMchName(mchInfo.getMchName());
            terminal.setStoreId(storeDevice.getStoreId());
            terminal.setAppId(storeDevice.getAppId());
            terminal.setAreacode(mchStore.getAreaCode().toJSONString());
            terminal.setDetailAddress(mchStore.getAddress());
            terminal.setLng(mchStore.getLng());
            terminal.setLat(mchStore.getLat());

            ChannelRetMsg channelRetMsg = deviceService.sendup(terminal, mchInfo.getIsvNo(), storeDevice.getMchNo(), storeDevice.getAppId(), ifCode, reqParamJSON);

            // 报备请求不修改当前已绑定的状态
            if ("2".equals(reqType) || "3".equals(reqType)) {
                return ApiRes.ok(channelRetMsg);
            }
            // 操作成功
            if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS){

                ifCodeModel.setErrInfo(null);

                if(state == CS.YES){ // 报备
                    ifCodeModel.setChannelTrmNo(channelRetMsg.getChannelOrderId());
                }else{ // 取消报备
                    ifCodeModel.setChannelTrmNo(null);
                }

                ifCodeModel.setState(state);

            }else{ //操作失败
//                ifCodeModel.setState(TerminalChannelModel.STATE_FAIL);
//                ifCodeModel.setErrInfo(channelRetMsg.getChannelErrMsg());
                return ApiRes.ok(channelRetMsg);
            }
        }

        channelBindInfo.put(ifCode, ifCodeModel);

        MchStoreDevice updateRecord = new MchStoreDevice().setDeviceId(deviceId).setChannelBindInfo(channelBindInfo);
        updateById(updateRecord);

        return ApiRes.ok();
    }


    /** 修改终端报备信息 */
    public ApiRes updChannelBindInfos(Long deviceId, String ifCode, String channelTrmNo, Byte state) {


        MchStoreDevice storeDevice = getById(deviceId);

        JSONObject channelBindInfo = storeDevice.getChannelBindInfo();
        if(channelBindInfo == null){
            channelBindInfo = new JSONObject();
        }

        // 单独接口的对象
        TerminalChannelModel ifCodeModel = channelBindInfo.getObject(ifCode, TerminalChannelModel.class);
        if(ifCodeModel == null){
            ifCodeModel = new TerminalChannelModel();
        }

        ifCodeModel.setChannelTrmNo(channelTrmNo);
        ifCodeModel.setState(state);
        channelBindInfo.put(ifCode, ifCodeModel);

        MchStoreDevice updateRecord = new MchStoreDevice().setDeviceId(deviceId).setChannelBindInfo(channelBindInfo);
        updateById(updateRecord);

        return ApiRes.ok();
    }
}
