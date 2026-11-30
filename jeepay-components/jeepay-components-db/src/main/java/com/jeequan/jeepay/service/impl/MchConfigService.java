package com.jeequan.jeepay.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.CashierConfig;
import com.jeequan.jeepay.core.model.DBDefaultConfig;
import com.jeequan.jeepay.core.model.mchconfig.ChannelCashoutConfig;
import com.jeequan.jeepay.core.model.mchconfig.MchApplymentConfig;
import com.jeequan.jeepay.core.model.mchconfig.MchDivisionConfig;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.mapper.MchConfigMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * <p>
 * 商户配置表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-02-09
 */
@Service
public class MchConfigService extends ServiceImpl<MchConfigMapper, MchConfig> {

    @Autowired private SysConfigService configService;
    @Autowired private MchDivisionPassageService mchDivisionPassageService;
    @Autowired private DivisionTemplateService divisionTemplateService;
    @Autowired private DivisionTemplateReceiverRelaService divisionTemplateReceiverRelaService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private PayInterfaceDefineService payInterfaceDefineService;
    @Autowired private DivisionReceiverService divisionReceiverService;
    @Autowired private AgentConfigService agentConfigService;

    @Autowired
    private MchAppService mchAppService;

    public MchConfig getByMchNoAndConfigKey(String mchNo, String configKey) {
        return baseMapper.selectOne(MchConfig.gw()
                .eq(MchConfig::getMchNo, mchNo)
                .eq(MchConfig::getConfigKey, configKey)
        );
    }

    public int saveOrUpdateConfig(MchConfig mchConfig) {

        MchConfig dbMchConfig = this.getByMchNoAndConfigKey(mchConfig.getMchNo(), mchConfig.getConfigKey());

        int count;
        if(dbMchConfig != null) {
            count = baseMapper.update(mchConfig,
                    new LambdaUpdateWrapper<MchConfig>().eq(MchConfig::getConfigKey, mchConfig.getConfigKey()).eq(MchConfig::getMchNo, mchConfig.getMchNo()));
        }else {
            count = baseMapper.insert(mchConfig);
        }

        return count;
    }

    public int updateBatch(List<MchConfig> mchConfigList, String mchNo, String groupKey) {

        int count = 0;
        for (MchConfig mchConfig : mchConfigList) {
            mchConfig.setMchNo(mchNo);
            mchConfig.setGroupKey(groupKey);

            count += this.saveOrUpdateConfig(mchConfig);
        }

        return count;
    }

    public void initConfig(String mchNo) {

        List<MchConfig> list = new LinkedList<>();

        for (Map<String, String> map : MchConfig.configList) {
            MchConfig mchConfig = new MchConfig();
            mchConfig.setMchNo(mchNo)
                    .setConfigKey(map.get("configKey"))
                    .setConfigName(map.get("configName"))
                    .setConfigVal(map.get("configVal"))
                    .setGroupKey(map.get("groupKey"))
                    .setType(map.get("type"));

            // 便捷收银台时修改状态
            if (MchConfig.SELF_CASHIER_STATE.equals(mchConfig.getConfigKey())) {
                // 系统配置商户便捷收银台状态是否开启。如果开启便捷收银台配置，更新商户便捷收银台配置为开启
                DBDefaultConfig defaultConfig = configService.getDBDefaultConfig();
                if (defaultConfig != null && defaultConfig.getMchRegisterSelfCashierState() != null
                        && defaultConfig.getMchRegisterSelfCashierState() == CS.YES) {

                    // 开启默认配置
                    mchConfig.setConfigVal(MchConfig.YES);
                }
            }
            // WEB收银台时修改状态
            if (MchConfig.WEB_CASHIER_STATE.equals(mchConfig.getConfigKey())) {
                // 系统配置商户便捷收银台状态是否开启。如果开启便捷收银台配置，更新商户便捷收银台配置为开启
                DBDefaultConfig defaultConfig = configService.getDBDefaultConfig();
                if (defaultConfig != null && defaultConfig.getMchRegisterWebCashierState() != null
                        && defaultConfig.getMchRegisterWebCashierState() == CS.YES) {

                    // 开启默认配置
                    mchConfig.setConfigVal(MchConfig.YES);
                }
            }

            // 会员模块开关
            if (MchConfig.SELF_MEMBER_MODEL_STATE.equals(mchConfig.getConfigKey())) {
                // 系统配置商户便捷收银台状态是否开启。如果开启便捷收银台配置，更新商户便捷收银台配置为开启
                DBDefaultConfig defaultConfig = configService.getDBDefaultConfig();
                if (defaultConfig != null && defaultConfig.getMchRegisterMemberState() != null
                        && defaultConfig.getMchRegisterMemberState() != CS.YES) {

                    // 关闭默认配置
                    mchConfig.setConfigVal(MchConfig.NO);
                }
            }
            // 会员支付开关
//            if (MchConfig.SELF_MEMBER_PAY_STATE.equals(mchConfig.getConfigKey())) {
//                // 系统配置商户便捷收银台状态是否开启。如果开启便捷收银台配置，更新商户便捷收银台配置为开启
//                DBDefaultConfig defaultConfig = configService.getDBDefaultConfig();
//                if (defaultConfig != null && defaultConfig.getMchRegisterMemberState() != null
//                        && defaultConfig.getMchRegisterMemberState() != CS.YES) {
//
//                    // 关闭默认配置
//                    mchConfig.setConfigVal(MchConfig.NO);
//                }
//            }
            // 会员充值自定义金额开关
//            if (MchConfig.SELF_MEMBER_CUSTOM_AMOUNT_STATE.equals(mchConfig.getConfigKey())) {
//                // 系统配置商户便捷收银台状态是否开启。如果开启便捷收银台配置，更新商户便捷收银台配置为开启
//                DBDefaultConfig defaultConfig = configService.getDBDefaultConfig();
//                if (defaultConfig != null && defaultConfig.getMchRegisterMemberState() != null
//                        && defaultConfig.getMchRegisterMemberState() != CS.YES) {
//
//                    // 关闭默认配置
//                    mchConfig.setConfigVal(MchConfig.NO);
//                }
//            }

            list.add(mchConfig);
        }

        this.saveBatch(list);
    }

    /** 查询分账模式，自动分账规则 **/
    public MchDivisionConfig queryDivisionMode(Byte apiRqDivisionMode, String mchNo, String appId, String ifCode, Long storeId, Long amount){

        // 商户高级功能分账配置
        MchDivisionConfig mchDivisionConfig = queryMchDivisionConfigByDefault(mchNo);

        // 分账基数查询
        mchDivisionConfig.setCalBaseAmountType(queryCalBaseAmountType(appId, ifCode));

        if (StringUtils.isAnyBlank(appId, ifCode)) {
            return mchDivisionConfig;
        }

        // 渠道未开启分账
        if (StringUtils.isNotBlank(ifCode)) {
            PayInterfaceDefine payInterfaceDefine = payInterfaceDefineService.getById(ifCode);
            if (payInterfaceDefine == null || ((payInterfaceDefine.getIsSupportDivision() != CS.YES || payInterfaceDefine.getIsOpenDivision() != CS.YES)
                    && (payInterfaceDefine.getIsSupportBalanceDivision() != CS.YES || payInterfaceDefine.getIsOpenBalanceDivision() != CS.YES))) {

                if (apiRqDivisionMode != null && apiRqDivisionMode != PayOrder.DIVISION_MODE_FORBID) {
                    MchApp mchApp = mchAppService.getById(appId);
                    DateTime dateTime = DateUtil.parseDate("2025-04-28 15:00:00");

                    if (mchApp != null && DateUtil.compare(mchApp.getCreatedAt(), dateTime) > 0) {
                        throw new BizException("当前渠道["+ifCode+"]不支持分账");
                    }
                }

                mchDivisionConfig.setDivisionMode(PayOrder.DIVISION_MODE_FORBID);
                return mchDivisionConfig;
            }
        }

        // 应用分账配置
        MchDivisionPassage appConfig = mchDivisionPassageService.selectUseablePassage(appId, ifCode, storeId);

        // !!! 应用配置为空的情况，不分账、配置取自商户高级功能分账配置
        if (appConfig == null) {
            if (apiRqDivisionMode != null && apiRqDivisionMode != PayOrder.DIVISION_MODE_FORBID) {
                MchApp mchApp = mchAppService.getById(appId);
                DateTime dateTime = DateUtil.parseDate("2025-04-28 15:00:00");

                if (mchApp != null && DateUtil.compare(mchApp.getCreatedAt(), dateTime) > 0) {
                    throw new BizException("当前应用下，渠道["+ifCode+"]未配置分账，请前往应用管理-分账配置开启");
                }
            }

            mchDivisionConfig.setDivisionMode(PayOrder.DIVISION_MODE_FORBID);
            return mchDivisionConfig;
        }


        // 以接口指定为准
        if (appConfig.getIsApiFirst() != null && appConfig.getIsApiFirst() == CS.YES && apiRqDivisionMode != null) {
            mchDivisionConfig.setDivisionMode(apiRqDivisionMode);
        }else {
            // 以配置为准
            mchDivisionConfig.setDivisionMode(appConfig.getDivisionMode());
        }

        // 不分账，直接返回
        if (mchDivisionConfig.getDivisionMode() == PayOrder.DIVISION_MODE_FORBID) {
            return mchDivisionConfig;
        }
        // 手动分账时，应用配置最低订单金额，校验金额是否满足
        else if (mchDivisionConfig.getDivisionMode() == PayOrder.DIVISION_MODE_MANUAL) {
            Long amountLimit = mchDivisionConfig.getAutoDivisionRules().getAmountLimit();
            // Long amountLimit = 0L;

            if (StringUtils.isNotBlank(appConfig.getDivisionRules())) {
                JSONObject autoDivisionRule = JSON.parseObject(appConfig.getDivisionRules());
                if (autoDivisionRule != null && autoDivisionRule.get("amountLimit") != null) {
                    amountLimit = AmountUtil.convertDollar2CentLong(autoDivisionRule.getString("amountLimit"));
                }
            }
            // 金额不满足
            if (amount < amountLimit) {
                mchDivisionConfig.setDivisionMode(PayOrder.DIVISION_MODE_FORBID);
            }

            mchDivisionConfig.getAutoDivisionRules().setAmountLimit(amountLimit);
            return mchDivisionConfig;
        }
        // 自动分账参数
        else if (mchDivisionConfig.getDivisionMode() == PayOrder.DIVISION_MODE_AUTO) {
            // 分账模板
            DivisionTemplate divisionTemplate = divisionTemplateService.getById(appConfig.getTemplateId());
            // 无分账模板，无法分账
            if (divisionTemplate == null) {
                mchDivisionConfig.setDivisionMode(PayOrder.DIVISION_MODE_FORBID);
                return mchDivisionConfig;
            }

            // 分账模板无分账接收方 关联关系，禁止分账
            List<DivisionTemplateReceiverRela> relaInfoList = divisionTemplateReceiverRelaService.list(DivisionTemplateReceiverRela.gw().select(DivisionTemplateReceiverRela::getReceiverId)
                    .eq(DivisionTemplateReceiverRela::getTemplateId, appConfig.getTemplateId())
            );
            if (relaInfoList.isEmpty()) {
                mchDivisionConfig.setDivisionMode(PayOrder.DIVISION_MODE_FORBID);
                return mchDivisionConfig;
            }

            List<Long> idList = new ArrayList<>();
            for (DivisionTemplateReceiverRela divisionTemplateReceiverRela : relaInfoList) {
                idList.add(divisionTemplateReceiverRela.getReceiverId());
            }

            // 分账模板实际无分账接收方，禁止分账（易宝渠道需特殊指定订单分账场景）
            long receiverIdCount = divisionReceiverService.count(DivisionReceiver.gw()
                    .in(DivisionReceiver::getReceiverId, idList)
                    .eq(DivisionReceiver::getState, CS.YES)
                    .eq(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_SUCCESS)
                    .eq(CS.IF_CODE.YEEPAY.equals(JeepayKit.getIfCodeOrigin(ifCode)), DivisionReceiver::getChannelAccnoScene, DivisionReceiver.CHANNEL_ACCNO_SCENE_ORDER)
            );
            if (receiverIdCount <= 0) {
                mchDivisionConfig.setDivisionMode(PayOrder.DIVISION_MODE_FORBID);
                return mchDivisionConfig;
            }

            // 自动分账规则，默认为商户分账规则
            MchDivisionConfig.AutoDivisionRule autoDivisionRule = mchDivisionConfig.getAutoDivisionRules();
            if (StringUtils.isNotBlank(divisionTemplate.getAutoDivisionRules())) {
                // 模板配置的分账规则
                MchDivisionConfig.AutoDivisionRule templateRules = JSONObject.parseObject(divisionTemplate.getAutoDivisionRules(), MchDivisionConfig.AutoDivisionRule.class);

                // 自动分账规则，模板自定义
                if (templateRules != null && MchDivisionConfig.USE_TEMPLATE_DIVISION_CONFIG_CUSTOM.equals(templateRules.getUseTemplateDivisionConfig())) {
                    autoDivisionRule = templateRules;
                }
            }
            mchDivisionConfig.setAutoDivisionRules(autoDivisionRule);

            // 金额不满足
            if (amount < mchDivisionConfig.getAutoDivisionRules().getAmountLimit()) {
                mchDivisionConfig.setDivisionMode(PayOrder.DIVISION_MODE_FORBID);
            }
        }

        return mchDivisionConfig;
    }

    /** 查询商户应用的分账规则配置 **/
    public MchDivisionConfig queryMchDivisionConfigByDefault(String mchNo, String appId, String ifCode, Long storeId){

        MchDivisionConfig mchDivisionConfig = queryMchDivisionConfigByDefault(mchNo);

        if (StringUtils.isAnyBlank(appId, ifCode)) {
            return mchDivisionConfig;
        }

        // 应用分账配置
        MchDivisionPassage mchDivisionPassage = mchDivisionPassageService.selectUseablePassage(appId, ifCode, storeId);
        // 应用无分账配置 || 未开启自动分账配置 || 无分账模板，返回商户分账配置
        if (mchDivisionPassage == null || mchDivisionPassage.getDivisionMode() != PayOrder.DIVISION_MODE_AUTO || mchDivisionPassage.getTemplateId() == null) {
            return mchDivisionConfig;
        }

        // 模板自动分账配置
        DivisionTemplate divisionTemplate = divisionTemplateService.getById(mchDivisionPassage.getTemplateId());
        // 无模板 || 无自动分账配置，返回商户分账配置
        if (divisionTemplate == null || StringUtils.isBlank(divisionTemplate.getAutoDivisionRules())) {
            return mchDivisionConfig;
        }

        // 模板的自动分账配置，非自定义，返回商户分账配置
        MchDivisionConfig.AutoDivisionRule autoDivisionRule = JSON.parseObject(divisionTemplate.getAutoDivisionRules(), MchDivisionConfig.AutoDivisionRule.class);
        if (!MchDivisionConfig.USE_TEMPLATE_DIVISION_CONFIG_CUSTOM.equals(autoDivisionRule.getUseTemplateDivisionConfig())) {
            return mchDivisionConfig;
        }

        MchDivisionConfig.AutoDivisionRule defaultConfig = mchDivisionConfig.getAutoDivisionRules();
        if (defaultConfig == null) {
            defaultConfig = new MchDivisionConfig.AutoDivisionRule();
        }

        defaultConfig.setAmountLimit(autoDivisionRule.getAmountLimit());
        defaultConfig.setDelayTime(autoDivisionRule.getDelayTime());
        mchDivisionConfig.setAutoDivisionRules(defaultConfig);

        return mchDivisionConfig;
    }

    /** 查询分账基数 **/
    public String queryCalBaseAmountType(String appId, String ifCode){
        if (StringUtils.isAnyBlank(appId, ifCode)) {
            return MchDivisionConfig.CAL_BASE_AMOUNT_TYPE_INCOME_AMOUNT;
        }

        PayInterfaceConfig payInterfaceConfig = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.MCH_APP, appId, ifCode);
        if (payInterfaceConfig == null || StringUtils.isBlank(payInterfaceConfig.getDivisionRules()) || "{}".equals(payInterfaceConfig.getDivisionRules())) {
            return null;
        }

        String calBaseAmountType = JSONObject.parseObject(payInterfaceConfig.getDivisionRules()).getString("calBaseAmountType");
        return StringUtils.defaultString(calBaseAmountType, MchDivisionConfig.CAL_BASE_AMOUNT_TYPE_INCOME_AMOUNT);
    }

    /** 查询商户的分账规则配置 **/
    public MchDivisionConfig queryMchDivisionConfigByDefault(String mchNo){

        MchConfig mchConfig = getByMchNoAndConfigKey(mchNo, "divisionConfig");

        if(mchConfig != null && StringUtils.isNotBlank(mchConfig.getConfigVal())){
            return JSON.parseObject(mchConfig.getConfigVal(), MchDivisionConfig.class);
        }

        // 默认
        MchDivisionConfig result = new MchDivisionConfig();
        result.setMchDivisionEntFlag(CS.YES); //默认： 商户拥有分账管理权限
        result.setMchBalanceDivisionEntFlag(CS.NO); //默认： 商户拥有分账管理权限

        // 默认分账规则
        MchDivisionConfig.AutoDivisionRule autoDivisionRule = new MchDivisionConfig.AutoDivisionRule();
        autoDivisionRule.setAmountLimit(0L);
        autoDivisionRule.setDelayTime(120);
        result.setAutoDivisionRules(autoDivisionRule);
        return result;

    }

    /** 查询商户通知类型， 默认 POST_BODY **/
    public String queryMchNotifyTypeConfigDefaultPOSTBody(String mchNo){

        MchConfig mchConfig = this.getByMchNoAndConfigKey(mchNo, "mchNotifyPostType");
        if(mchConfig != null &&
                (CS.NOTIFY_POST_TYPE.POST_QUERYSTRING.equals(mchConfig.getConfigVal()) ||
                        CS.NOTIFY_POST_TYPE.POST_BODY.equals(mchConfig.getConfigVal()) ||
                        CS.NOTIFY_POST_TYPE.POST_JSON.equals(mchConfig.getConfigVal()))
        ){
            return mchConfig.getConfigVal();
        }

        return CS.NOTIFY_POST_TYPE.POST_BODY; //默认 POST_BODY
    }


    /** 查询商户通知类型， 默认 POST_BODY
     * 查询商户 or 代理商
     * **/
    public String queryMchNotifyTypeConfigDefaultPOSTBodyOrAgent(String notifyUrlSource, String mchNo, String agentNo){

        String finalResult = null;

        // 代理商
        if(CS.SYS_ROLE_TYPE.AGENT.equals(notifyUrlSource)){
            AgentConfig agentConfig = agentConfigService.getByAgentNoAndConfigKey(agentNo, "agentNotifyPostType");
            if(agentConfig != null &&
                    (CS.NOTIFY_POST_TYPE.POST_QUERYSTRING.equals(agentConfig.getConfigVal()) ||
                            CS.NOTIFY_POST_TYPE.POST_BODY.equals(agentConfig.getConfigVal()) ||
                            CS.NOTIFY_POST_TYPE.POST_JSON.equals(agentConfig.getConfigVal()))
            ){
                finalResult = agentConfig.getConfigVal();
            }
        }else{ // 商户

            MchConfig mchConfig = this.getByMchNoAndConfigKey(mchNo, "mchNotifyPostType");
            if(mchConfig != null &&
                    (CS.NOTIFY_POST_TYPE.POST_QUERYSTRING.equals(mchConfig.getConfigVal()) ||
                            CS.NOTIFY_POST_TYPE.POST_BODY.equals(mchConfig.getConfigVal()) ||
                            CS.NOTIFY_POST_TYPE.POST_JSON.equals(mchConfig.getConfigVal()))
            ){
                finalResult = mchConfig.getConfigVal();
            }
        }

        if(StringUtils.isEmpty(finalResult)){
            return CS.NOTIFY_POST_TYPE.POST_BODY; //默认 POST_BODY
        }

        return finalResult;
    }



    /** 查询商户是否有该接口权限 **/
    public boolean queryMchHasApiEnt(String mchNo, String apiName){

        MchConfig mchConfig = this.getByMchNoAndConfigKey(mchNo, "mchApiEntList");
        if(mchConfig == null || StringUtils.isEmpty(mchConfig.getConfigVal())){
            return false; // 空表示 无权限
        }

        JSONArray array = JSON.parseArray(mchConfig.getConfigVal());
        return array.contains(apiName);
    }


    /** 查询配置：  自定义类型  **/
    public <T> T getConfigValByMchNoAndKey(String mchNo, String configKey, Class<T> cls) {

        MchConfig result = baseMapper.selectOne(MchConfig.gw().select(MchConfig::getConfigVal)
                .eq(MchConfig::getMchNo, mchNo)
                .eq(MchConfig::getConfigKey, configKey)
        );

        return result == null ? null : Convert.convert(cls, result.getConfigVal());
    }

    /** 查询配置：  返回String类型  **/
    public String getConfigValByMchNoAndKey(String mchNo, String configKey) {
        return getConfigValByMchNoAndKey(mchNo, configKey, String.class);
    }


    /** 查询商户收银台配置信息 （ 包括了默认配置项目 ） **/
    public CashierConfig queryMchCashierConfigByDefault(String mchNo, String groupKey){

        CashierConfig result = new CashierConfig();
        result.setState(CS.NO); // 默认关闭
        result.setSiteInfoType(CashierConfig.SELF_CASHIER_SITEINFO_TYPE_DEFAULT);  // 默认使用全局logo
        result.setWxH5PaywayList(Arrays.asList(CS.PAY_WAY_CODE.WX_H5)); // 默认使用微信H5支付方式
        result.setAliwapPaywayList(Arrays.asList(CS.PAY_WAY_CODE.ALI_WAP)); // 默认使用支付宝wap支付方式

        List<MchConfig> list = baseMapper.selectList(MchConfig.gw()
                .select(MchConfig::getConfigKey, MchConfig::getConfigVal)
                .eq(MchConfig::getMchNo, mchNo)
                .eq(MchConfig::getGroupKey, groupKey)
        );

        for (MchConfig mchConfig : list) {

            // 配置为空， 直接用默认值
            if(StringUtils.isEmpty(mchConfig.getConfigVal())){
                continue;
            }

            // 开关
            if(MchConfig.SELF_CASHIER_STATE.equals(mchConfig.getConfigKey()) || MchConfig.WEB_CASHIER_STATE.equals(mchConfig.getConfigKey()) ){
                result.setState(Byte.parseByte(mchConfig.getConfigVal()));
            }

            // logo
            if(MchConfig.SELF_CASHIER_SITEINFO_TYPE.equals(mchConfig.getConfigKey()) || MchConfig.WEB_CASHIER_SITEINFO_TYPE.equals(mchConfig.getConfigKey()) ){
                result.setSiteInfoType(mchConfig.getConfigVal());
            }

            // 微信配置
            if(MchConfig.SELF_CASHIER_WXH5_CONFIG.equals(mchConfig.getConfigKey()) || MchConfig.WEB_CASHIER_WXH5_CONFIG.equals(mchConfig.getConfigKey()) ){
                result.setWxH5PaywayList(JSON.parseArray(mchConfig.getConfigVal(), String.class));
            }

            // 支付宝配置
            if(MchConfig.SELF_CASHIER_ALIWAP_CONFIG.equals(mchConfig.getConfigKey()) || MchConfig.WEB_CASHIER_ALIWAP_CONFIG.equals(mchConfig.getConfigKey()) ){
                result.setAliwapPaywayList(JSON.parseArray(mchConfig.getConfigVal(), String.class));
            }

        }

        return result;
    }

    /** 查询商户的进件配置 **/
    public MchApplymentConfig queryMchApplymentConfigByDefault(String mchNo){
        MchConfig mchConfig = getByMchNoAndConfigKey(mchNo, "applymentConfig");

        if(mchConfig != null && StringUtils.isNotBlank(mchConfig.getConfigVal())){
            return JSON.parseObject(mchConfig.getConfigVal(), MchApplymentConfig.class);
        }

        // 默认配置
        return MchApplymentConfig.init();
    }

    /** 查询商户提现配置 **/
    public ChannelCashoutConfig queryMchCashoutConfigByDefault(String mchNo){
        MchConfig mchConfig = getByMchNoAndConfigKey(mchNo, "cashoutConfig");

        if(mchConfig != null && StringUtils.isNotBlank(mchConfig.getConfigVal())){
            return JSON.parseObject(mchConfig.getConfigVal(), ChannelCashoutConfig.class);
        }

        // 默认配置
        return ChannelCashoutConfig.init();
    }

}
