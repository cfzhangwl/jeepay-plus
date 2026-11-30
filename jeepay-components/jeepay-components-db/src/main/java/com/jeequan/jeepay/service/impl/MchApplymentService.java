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

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.DesensitizedUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.paychannel.IIsvmchWxConfigService;
import com.jeequan.jeepay.core.model.applyment.ApplymentBasicInfo;
import com.jeequan.jeepay.core.model.applyment.AutoConfigMchAppPayInfoResult;
import com.jeequan.jeepay.core.model.applyment.PaywayFee;
import com.jeequan.jeepay.core.model.oauth2.Oauth2Params;
import com.jeequan.jeepay.core.model.oauth2.WxpayOauth2Params;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.mapper.MchAppMapper;
import com.jeequan.jeepay.service.mapper.MchApplymentMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * <p>
 * 特约商户进件信息表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-12-28
 */
@Slf4j
@Service
public class MchApplymentService extends ServiceImpl<MchApplymentMapper, MchApplyment> {

    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private RateConfigService rateConfigService;
    @Autowired private MchPayPassageService mchPayPassageService;
    @Autowired private SysConfigService sysConfigService;
    @Autowired private MchAppMapper mchAppMapper;

    /**
     * @author: xiaoyu
     * @date: 2022/5/19 17:08
     * @describe: 查询进件信息
     */
    public MchApplyment getInfoById(String recordId) {
        MchApplyment applyment = getById(recordId);
        if (applyment == null) {
            return null;
        }

        /** 对非空的联系人信息脱敏 **/

        // 联系人姓名
        applyment.setContactName(DesensitizedUtil.chineseName(applyment.getContactName()));
        // 联系人电话
        applyment.setContactPhone(DesensitizedUtil.mobilePhone(applyment.getContactPhone()));

        /** 解析进件JSON信息 对关键信息进行脱敏 **/
        JSONObject applymentJson = JSONObject.parseObject(applyment.getApplyDetailInfo());

        /*ApplymentBasicInfo applymentInfo = JSONObject.parseObject(applyment.getApplyDetailInfo(), ApplymentBasicInfo.class);
        DesenKit.desenObject(applymentInfo);*/


        /** 公共进件参数 **/
        // 联系人姓名
        applymentJson.put("contactName", DesensitizedUtil.chineseName(applymentJson.getString("contactName")));
        // 联系人电话
        applymentJson.put("contactPhone", DesensitizedUtil.mobilePhone(applymentJson.getString("contactPhone")));
        // 联系人邮箱
        applymentJson.put("contactEmail", DesensitizedUtil.email(applymentJson.getString("contactEmail")));

        // 身份证姓名
        applymentJson.put("idcardName", DesensitizedUtil.chineseName(applymentJson.getString("idcardName")));

        // 身份证号
        applymentJson.put("idcardNo", DesensitizedUtil.idCardNum(applymentJson.getString("idcardNo"), 3, 4));

        // 结算账号
        applymentJson.put("settAccountNo", DesensitizedUtil.bankCard(applymentJson.getString("settAccountNo")));
        // 结算账号用户名
        applymentJson.put("settAccountName", DesensitizedUtil.chineseName(applymentJson.getString("settAccountName")));

        // 结算非法人身份证号
        applymentJson.put("settAccountIdcardNo", DesensitizedUtil.idCardNum(applymentJson.getString("settAccountIdcardNo"), 3, 4));
        // 结算银行卡账号
        applymentJson.put("companyAccountNo", DesensitizedUtil.bankCard(applymentJson.getString("companyAccountNo")));

        /** 其他单独接口参数 **/

        /** 支付宝 **/
        String accountNo = applymentJson.getString("accountNo");
        // 支付宝账号
        if (!StringUtils.isEmpty(accountNo)) {
            applymentJson.put("accountNo", DesensitizedUtil.bankCard(accountNo));
        }

        /** 通联 **/
        String personTel = applymentJson.getString("persontel");
        // 手机号
        if (!StringUtils.isEmpty(personTel)) {
            applymentJson.put("persontel", DesensitizedUtil.mobilePhone(personTel));
        }
        String servicePhone = applymentJson.getString("servicephone");
        // 客服电话
        if (!StringUtils.isEmpty(servicePhone)) {
            applymentJson.put("servicephone", DesensitizedUtil.mobilePhone(servicePhone));
        }
        String holderName = applymentJson.getString("holdername");
        // 股东姓名
        if (!StringUtils.isEmpty(holderName)) {
            applymentJson.put("holdername", DesensitizedUtil.chineseName(holderName));
        }
        String holderIdNo = applymentJson.getString("holderidno");
        // 股东身份证号
        if (!StringUtils.isEmpty(holderIdNo)) {
            applymentJson.put("holderidno", DesensitizedUtil.idCardNum(holderIdNo, 3, 4));
        }

        applyment.setApplyDetailInfo(applymentJson.toJSONString());
        return applyment;
    }

    /**
     * 进件成功，自动配置应用支付信息
     * 参数：
     * applyId: 进件记录单号
     * appId: 配置应用ID，自动配置时为空(自动配置应用appId取自进件记录)
     * isOverWrite: 一键配置时，是否覆写支付方式已配置的支付通道
     * 规则：
     * 1、支付参数和支付费率将直接配置，若有原有配置也直接覆盖
     * 2、通道配置中，未开启通道的支付方式直接开启当前进件通道；已开启的，isOverWrite为true时，开启当前进件通道，否则忽略
     */
    public AutoConfigMchAppPayInfoResult autoConfigMchAppPayInfo(String applyId, String appId, boolean isOverWrite) {

        String logPrefix = "【进件成功applyId="+applyId+"，配置应用支付信息】";
        log.info(logPrefix);

        boolean isAutoConfig = StringUtils.isBlank(appId); // true-进件成功自动配置
        String mchAppId = appId;

        // 配置结果
        AutoConfigMchAppPayInfoResult result = AutoConfigMchAppPayInfoResult.initAllStateFail();

        try {
            MchApplyment mchApplyment = getById(applyId);
            if (mchApplyment == null || mchApplyment.getState() != MchApplyment.STATE_SUCCESS) {
                throw new BizException("进件记录不存在或状态未成功");
            }

            // 一、进件成功 && 自动配置应用
            if (isAutoConfig && StringUtils.isBlank(mchApplyment.getAutoConfigMchAppId())) {
                throw new BizException("发起进件时未选择自动配置应用");
            }

            // 自动配置的应用AppId
            if (isAutoConfig) {
                mchAppId = mchApplyment.getAutoConfigMchAppId();
            }

            if (StringUtils.isBlank(mchAppId)) {
                throw new BizException("未选择应用");
            }

            MchApp mchApp = mchAppMapper.selectById(mchAppId);
            if (mchApp == null || mchApp.getState() != CS.YES) {
                throw new BizException("应用不存在或已停用");
            }

            result.setAppId(mchAppId);
            result.setMchNo(mchApp.getMchNo());
            String ifCode = mchApplyment.getIfCode();

            // 二、配置应用支付参数
            updateMchAppPayConfig(logPrefix, mchApplyment, mchAppId, ifCode);

            // 应用支付参数配置成功
            result.setParamsState(CS.YES);


            // 获取费率信息
            ApplymentBasicInfo applymentBasicInfo = JSONObject.parseObject(mchApplyment.getApplyDetailInfo(), ApplymentBasicInfo.class);
            // 费率
            List<PaywayFee> paywayFeeList = applymentBasicInfo.getPaywayFeeList();
            if (CollUtil.isEmpty(paywayFeeList)) {
                result.setRateState(CS.NO);
                result.setErrMsg("当前渠道不支持一键配置支付费率、通道配置，请手动配置。");
                return result;
            }

            // 三、配置费率
            updateMchAppRateConfig(logPrefix, paywayFeeList, mchAppId, ifCode);

            // 费率配置成功
            result.setRateState(CS.YES);


            // 四、通道配置，支付方式取自 费率配置
            updateMchAppPayPassage(logPrefix, paywayFeeList, mchApplyment.getMchNo(), mchAppId, ifCode, isOverWrite);

            // 通道配置成功
            result.setPassageState(CS.YES);

            log.info("{}配置成功", logPrefix);


            // 五、进件成功自动配置到应用时，调用渠道配置微信参数接口
            if (isAutoConfig) {
                interfaceWxConfig(mchApplyment, mchAppId);
            }

            result.setState(CS.YES);
            return result;

        }catch (Exception e) {
            log.error("进件单号applyId={}，商户应用appId={}，自动配置支付信息异常：{}", applyId, mchAppId, e.getMessage());

            result.setErrMsg(e.getMessage());
            return result;
        }
    }

    private void interfaceWxConfig(MchApplyment mchApplyment, String mchAppId) {

        try {
            IIsvmchWxConfigService iIsvmchWxConfigService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(mchApplyment.getIfCode()) + "IsvmchWxConfigService", IIsvmchWxConfigService.class);
            if (iIsvmchWxConfigService == null) {
                return;
            }

            String isvNo = mchApplyment.getIsvNo();
            String ifCode = mchApplyment.getIfCode();

            // 配置支付目录
            String paySiteUrl = JeepayKit.configPayUrlConvert(sysConfigService.getDBApplicationConfig().getPaySiteUrl());
            iIsvmchWxConfigService.configPayBaseUrl(paySiteUrl, isvNo, mchApplyment.getMchNo(), mchAppId, ifCode);


            // 查询微信oauth2配置
            String selectOauth2InfoId = payInterfaceConfigService.queryIsvSelectOauth2InfoId(isvNo, ifCode);

            PayInterfaceConfig dbRecord = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.ISV_OAUTH2, StringUtils.defaultIfEmpty(selectOauth2InfoId, isvNo), CS.IF_CODE.WXPAY);
            if (dbRecord == null || StringUtils.isEmpty(dbRecord.getIfParams()) ) {
                return ;
            }
            WxpayOauth2Params wxpayOauth2Params = Oauth2Params.factory(CS.IF_CODE.WXPAY, dbRecord.getIfParams(), WxpayOauth2Params.class);

            // 配置公众号appId
            if (wxpayOauth2Params != null) {
                String appId = wxpayOauth2Params.getAppId();
                iIsvmchWxConfigService.configBindAppId(appId, isvNo, mchApplyment.getMchNo(), mchAppId, ifCode);
            }

        }catch (Exception e) {
            log.error("自动配置微信配置项失败", e);
        }
    }

    // 更新应用支付参数
    private void updateMchAppPayConfig(String logPrefix, MchApplyment mchApplyment, String mchAppId, String ifCode) {

        if (StringUtils.isEmpty(mchApplyment.getSuccResParameter())) {
            throw new BizException("不存在进件支付参数，请手动配置");
        }
        PayInterfaceConfig updateRecord = new PayInterfaceConfig();
        updateRecord.setIfParams(mchApplyment.getSuccResParameter());

        PayInterfaceConfig payInterfaceConfig = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.MCH_APP, mchAppId, ifCode);
        if (payInterfaceConfig != null) {
            updateRecord.setId(payInterfaceConfig.getId());
            payInterfaceConfigService.updateById(updateRecord);
            log.info("{}，配置应用appId={}支付参数：{}", logPrefix, mchAppId, updateRecord.getIfParams());
        } else {

            updateRecord.setInfoType(CS.SYS_ROLE_TYPE.MCH_APP);
            updateRecord.setInfoId(mchAppId);
            updateRecord.setIfCode(ifCode);
            payInterfaceConfigService.save(updateRecord);
            log.info("{}，配置应用appId={}支付参数：{}", logPrefix, mchAppId, updateRecord.getIfParams());
        }

    }

    // 更新应用费率配置
    public void updateMchAppRateConfig(String logPrefix, List<PaywayFee> paywayFeeList, String mchAppId, String ifCode) {

        RateConfig mainRateConfig = new RateConfig();
        mainRateConfig.setInfoId(mchAppId);
        mainRateConfig.setInfoType(CS.SYS_ROLE_TYPE.MCH_APP);
        mainRateConfig.setIfCode(ifCode);
        mainRateConfig.addExt("MCHRATE", JSONArray.toJSONString(paywayFeeList));
        mainRateConfig.addExt("configMode", "mgrMch");

        List<RateConfig> list = new ArrayList<>();
        paywayFeeList.forEach(paywayFee -> {
            list.add(genMchAppRateConfig(mainRateConfig, RateConfig.MCHRATE, paywayFee));
        });

        LambdaQueryWrapper<RateConfig> delWrapper = RateConfig.gw();
        delWrapper.eq(RateConfig::getIfCode, mainRateConfig.getIfCode());
        delWrapper.eq(RateConfig::getInfoType, mainRateConfig.getInfoType());
        delWrapper.in(RateConfig::getInfoId, Arrays.asList((mainRateConfig.getInfoId() + "_" + RateConfig.MCHRATE)));
        rateConfigService.resetRate(list, delWrapper, mainRateConfig, false, new ArrayList<>(), null);
        log.info("{}，费率配置成功，应用appId={}", logPrefix, mchAppId);

    }

    // 更新商户应用通道配置
    @Transactional
    public void updateMchAppPayPassage(String logPrefix, List<PaywayFee> paywayFeeList, String mchNo, String mchAppId, String ifCode, boolean isOverWrite) {

        // 获取费率配置的支付方式列表
        List<String> wayCodeList = new ArrayList<>();
        paywayFeeList.forEach(paywayFee -> {
            wayCodeList.add(paywayFee.getWayCode());
        });

        // 获取支付方式列表内  已存在通道配置的
        List<MchPayPassage> payPassages = mchPayPassageService.list(MchPayPassage.gw()
                .eq(MchPayPassage::getAppId, mchAppId)
                .in(MchPayPassage::getWayCode, wayCodeList));

        // 已存在通道配置的且开启的支付方式Set
        Set<String> existWayCodes = payPassages.stream().filter(i -> i.getState() == CS.YES).map(MchPayPassage::getWayCode).collect(Collectors.toSet());

        if (CollUtil.isNotEmpty(existWayCodes)) {
            // 覆盖原有通道配置，需先关闭原通道
            if (isOverWrite) {
                boolean result = mchPayPassageService.update(new LambdaUpdateWrapper<MchPayPassage>()
                        .set(MchPayPassage::getState, CS.NO)
                        .eq(MchPayPassage::getAppId, mchAppId)
                        .in(MchPayPassage::getWayCode, existWayCodes));
                if (!result) {
                    throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
                }
            }
            else {
                // 不覆盖原有通道配置，忽略已配置的支付方式
                wayCodeList.removeAll(existWayCodes);
            }
        }


        // 筛选相同支付接口的通道配置，转map<wayCode, MchPayPassage>，这些已存在配置执行更新操作
        Map<String, MchPayPassage> wayCodePassageMap = payPassages.stream()
                .filter(i -> i.getIfCode().equals(ifCode))
                .collect(Collectors.toMap(MchPayPassage::getWayCode, o -> o, (l, r) -> r));


        // 支付方式没有开启其他渠道，自动开启当前渠道
        if (CollUtil.isNotEmpty(wayCodeList)) {
            List<MchPayPassage> insertMchPassageList = new LinkedList<>();
            log.info("{}，通道配置{}，将自动开启以下支付方式{}", logPrefix, ifCode, CollUtil.join(wayCodeList, ","));
            for (String wayCode : wayCodeList) {
                MchPayPassage mchPayPassage = new MchPayPassage();

                if (wayCodePassageMap.get(wayCode) != null) {
                    mchPayPassage.setId(wayCodePassageMap.get(wayCode).getId());
                }

                mchPayPassage.setMchNo(mchNo);
                mchPayPassage.setAppId(mchAppId);
                mchPayPassage.setIfCode(ifCode);
                mchPayPassage.setWayCode(wayCode);
                mchPayPassage.setState(CS.YES);
                insertMchPassageList.add(mchPayPassage);
            }
            mchPayPassageService.saveOrUpdateBatch(insertMchPassageList);
        }

    }

    // 商户应用费率配置对象
    private RateConfig genMchAppRateConfig(RateConfig mainRateConfig, String suffix, PaywayFee paywayFee){

        RateConfig result = new RateConfig();
        result.setInfoId(mainRateConfig.getInfoId() + "_" + suffix);
        result.setInfoType(mainRateConfig.getInfoType());
        result.setIfCode(mainRateConfig.getIfCode());
        result.setWayCode(paywayFee.getWayCode());
        result.setFeeType(paywayFee.getFeeType());
        result.setFeeRate(paywayFee.getFeeRate());
        result.setApplymentSupport(paywayFee.getApplymentSupport());
        result.setPaywayFeeDetail((JSONObject) JSONObject.toJSON(paywayFee));

        return result;
    }

}
