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
package com.jeequan.jeepay.thirdparty.service;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.kits.ChannelMchIdKit;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.entity.MchApp;
import com.jeequan.jeepay.core.entity.MchInfo;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.model.QRCodeParams;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.oauth2.AlipayOauth2Params;
import com.jeequan.jeepay.core.model.oauth2.Oauth2Params;
import com.jeequan.jeepay.core.model.oauth2.WxpayOauth2Params;
import com.jeequan.jeepay.core.model.params.IsvParams;
import com.jeequan.jeepay.core.model.params.IsvsubMchParams;
import com.jeequan.jeepay.core.model.params.NormalMchParams;
import com.jeequan.jeepay.core.model.params.alipay.AlipayIsvParams;
import com.jeequan.jeepay.core.model.params.alipay.AlipayNormalMchParams;
import com.jeequan.jeepay.core.model.params.pppay.PpPayNormalMchParams;
import com.jeequan.jeepay.core.model.params.wxpay.WxpayIsvParams;
import com.jeequan.jeepay.core.model.params.wxpay.WxpayNormalMchParams;
import com.jeequan.jeepay.core.model.params.zftpay.ZftpayIsvParams;
import com.jeequan.jeepay.db.entity.MchPayPassage;
import com.jeequan.jeepay.db.entity.PayInterfaceConfig;
import com.jeequan.jeepay.service.impl.*;
import com.jeequan.jeepay.thirdparty.model.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/*
* 配置信息查询服务 （兼容 缓存 和 直接查询方式）
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/11/18 14:41
*/
@Slf4j
@Service
public class ConfigContextQueryService implements IConfigContextQueryService {

    @Autowired ConfigContextService configContextService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private MchAppService mchAppService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private MchPayPassageService mchPayPassageService;

    private boolean isCache(){
        return SysConfigService.IS_USE_CACHE;
    }

    @Override
    public MchApp queryMchApp(String mchNo, String mchAppId){

        if(isCache()){
            return configContextService.getMchAppConfigContext(mchNo, mchAppId).getMchApp();
        }

        return mchAppService.getOneByMch(mchNo, mchAppId);
    }

    @Override
    public MchAppConfigContext queryMchInfoAndAppInfo(String mchAppId) {
        return queryMchInfoAndAppInfo(mchAppService.getById(mchAppId).getMchNo(), mchAppId);
    }

    @Override
    public MchAppConfigContext queryMchInfoAndAppInfo(String mchNo, String mchAppId){

        if(isCache()){
            return configContextService.getMchAppConfigContext(mchNo, mchAppId);
        }

        MchInfo mchInfo = mchInfoService.getById(mchNo);
        MchApp mchApp = queryMchApp(mchNo, mchAppId);

        if(mchInfo == null || mchApp == null){
            return null;
        }

        MchAppConfigContext result = new MchAppConfigContext();
        result.setMchInfo(mchInfo);
        result.setMchNo(mchNo);
        result.setMchType(mchInfo.getType());

        result.setMchApp(mchApp);
        result.setAppId(mchAppId);

        return result;
    }


    @Override
    public NormalMchParams queryNormalMchParams(String mchNo, String mchAppId, String ifCode){

        if(isCache()){
            return configContextService.getMchAppConfigContext(mchNo, mchAppId).getNormalMchParamsByIfCode(ifCode);
        }

        // 查询商户的所有支持的参数配置
        PayInterfaceConfig payInterfaceConfig = payInterfaceConfigService.getOne(PayInterfaceConfig.gw()
                .select(PayInterfaceConfig::getIfCode, PayInterfaceConfig::getIfParams)
                .eq(PayInterfaceConfig::getState, CS.YES)
                .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.MCH_APP)
                .eq(PayInterfaceConfig::getInfoId, mchAppId)
                .eq(PayInterfaceConfig::getIfCode, ifCode)
        );

        if(payInterfaceConfig == null){
            return null;
        }

        return NormalMchParams.factory(payInterfaceConfig.getIfCode(), payInterfaceConfig.getIfParams());
    }


    @Override
    public IsvsubMchParams queryIsvsubMchParams(String mchNo, String mchAppId, String ifCode){

        if(isCache()){
            return configContextService.getMchAppConfigContext(mchNo, mchAppId).getIsvsubMchParamsByIfCode(ifCode);
        }

        // 查询商户的所有支持的参数配置
        PayInterfaceConfig payInterfaceConfig = payInterfaceConfigService.getOne(PayInterfaceConfig.gw()
                .select(PayInterfaceConfig::getIfCode, PayInterfaceConfig::getIfParams)
                .eq(PayInterfaceConfig::getState, CS.YES)
                .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.MCH_APP)
                .eq(PayInterfaceConfig::getInfoId, mchAppId)
                .eq(PayInterfaceConfig::getIfCode, ifCode)
        );

        if(payInterfaceConfig == null){
            return null;
        }

        return IsvsubMchParams.factory(payInterfaceConfig.getIfCode(), payInterfaceConfig.getIfParams());
    }



    @Override
    public IsvParams queryIsvParams(String isvNo, String ifCode){

        if(isCache()){
            IsvConfigBy3rdContext isvConfigContext = configContextService.getIsvConfigContext(isvNo);
            return isvConfigContext == null ? null : isvConfigContext.getIsvParamsByIfCode(ifCode);
        }

        // 查询商户的所有支持的参数配置
        PayInterfaceConfig payInterfaceConfig = payInterfaceConfigService.getOne(PayInterfaceConfig.gw()
                .select(PayInterfaceConfig::getIfCode, PayInterfaceConfig::getIfParams, PayInterfaceConfig::getOtherParams)
                .eq(PayInterfaceConfig::getState, CS.YES)
                .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.ISV)
                .eq(PayInterfaceConfig::getInfoId, isvNo)
                .eq(PayInterfaceConfig::getIfCode, ifCode)
        );

        if(payInterfaceConfig == null){
            return null;
        }

        return IsvParams.factory(payInterfaceConfig.getIfCode(), payInterfaceConfig.getIfParams());

    }

    @Override
    public Oauth2Params queryIsvOauth2Params(String isvNo, String ifCode) {
        if(isCache()){
            IsvConfigBy3rdContext isvConfigContext = configContextService.getIsvConfigContext(isvNo);
            return isvConfigContext == null ? null : isvConfigContext.getOauth2ParamsByIfCode(ifCode);
        }

        PayInterfaceConfig dbRecord = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.ISV_OAUTH2, isvNo, ifCode);
        if (dbRecord == null || StringUtils.isEmpty(dbRecord.getIfParams()) ) {
            return null;
        }

        return Oauth2Params.factory(ifCode, dbRecord.getIfParams());
    }


    // 查询参数，  自动判断是否根据商户选择的 infoId进行查询
    public Oauth2Params queryIsvOauth2ParamsByAutoSelectOauth2InfoId(String isvNo, String fixedIfCode, String selectOauth2InfoId) {
        if(isCache()){
            IsvConfigBy3rdContext isvConfigContext = configContextService.getIsvConfigContext(isvNo);
            if(isvConfigContext == null){
                return null;
            }

            // 默认oauth2配置：  逻辑无变化,   如果代理商选择的服务商默认（ selectOauth2InfoId = V11111 的格式， 也需要查询服务商默认的oauth ）
            if(StringUtils.isEmpty(selectOauth2InfoId) || selectOauth2InfoId.equals(isvNo)){
                return isvConfigContext.getOauth2ParamsByIfCode(fixedIfCode);
            }

            // 选择的其他条目
            return isvConfigContext.queryOauth2ParamsMapByDiyList(selectOauth2InfoId, fixedIfCode);
        }

        // selectOauth2InfoId or isvNo
        PayInterfaceConfig dbRecord = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.ISV_OAUTH2, StringUtils.defaultIfEmpty(selectOauth2InfoId, isvNo), fixedIfCode);
        if (dbRecord == null || StringUtils.isEmpty(dbRecord.getIfParams()) ) {
            return null;
        }

        return Oauth2Params.factory(fixedIfCode, dbRecord.getIfParams());
    }



    @Override
    public Oauth2Params queryNormalOauth2Params(String mchNo, String mchAppId, String fixedIfCode) {
        if(isCache()){
            MchAppConfigBy3rdContext mchAppConfigBy3rdContext = configContextService.getMchAppConfigContext(mchNo, mchAppId);
            return mchAppConfigBy3rdContext == null ? null : mchAppConfigBy3rdContext.getOauth2ParamsByIfCode(fixedIfCode);
        }

        PayInterfaceConfig dbRecord = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.MCH_APP_OAUTH2, mchAppId, fixedIfCode);
        if (dbRecord == null || StringUtils.isEmpty(dbRecord.getIfParams()) ) {
            return null;
        }

        return Oauth2Params.factory(fixedIfCode, dbRecord.getIfParams());
    }

    @Override
    public <T> T queryOauth2Params(String infoType, String infoId, String ifCode, Class<T> cls) {
        PayInterfaceConfig dbRecord = payInterfaceConfigService.getByInfoIdAndIfCode(infoType, infoId, ifCode);

        if (dbRecord == null || StringUtils.isEmpty(dbRecord.getIfParams()) ) {
            return null;
        }
        return Oauth2Params.factory(ifCode, dbRecord.getIfParams(), cls);
    }

    public AlipayClientWrapper getAlipayClientWrapper(MchAppConfigContext mchAppConfigContext, String cloneIfCode){

        if(isCache()){
            return
                    configContextService.getMchAppConfigContext(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId()).getAlipayClientWrapper(cloneIfCode);
        }

        if(mchAppConfigContext.isIsvsubMch()){

            AlipayIsvParams alipayParams = (AlipayIsvParams)queryIsvParams(mchAppConfigContext.getMchInfo().getIsvNo(), cloneIfCode);
            return AlipayClientWrapper.buildAlipayClientWrapper(
                    alipayParams,
                    this.queryOauth2Params(CS.SYS_ROLE_TYPE.ISV_OAUTH2, mchAppConfigContext.getMchInfo().getIsvNo(), CS.IF_CODE.ALIPAY, AlipayOauth2Params.class)
            );

        }else{

            AlipayNormalMchParams alipayParams = (AlipayNormalMchParams)queryNormalMchParams(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId(), cloneIfCode);
            return AlipayClientWrapper.buildAlipayClientWrapper(
                    alipayParams,
                    this.queryOauth2Params(CS.SYS_ROLE_TYPE.MCH_APP_OAUTH2, mchAppConfigContext.getAppId(), CS.IF_CODE.ALIPAY, AlipayOauth2Params.class)
            );

        }

    }


    // 注意： 此函数只能获取oauth2 相关信息，  自动判断 oauth2的选择。
    public AlipayClientWrapper getAlipayClientWrapperByAutoOauth2(MchAppConfigContext mchAppConfigContext, String cloneIfCode){

        if(isCache()){

            // 普通商户：  原始无变化
            if(!mchAppConfigContext.isIsvsubMch()){
                return configContextService.getMchAppConfigContext(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId()).getAlipayClientWrapper(CS.IF_CODE.ALIPAY); // 仅获取oauth2参数，所以是fixedIfCode
            }

            MchAppConfigBy3rdContext mchAppConfigBy3rdContext = configContextService.getMchAppConfigContext(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId());

            String oauth2SelectInfoId = mchAppConfigBy3rdContext.getIsvConfigContext().getOauth2SelectedInfoId().get(cloneIfCode);

            // 无配置 infoId ：  逻辑无变化
            if(StringUtils.isEmpty(oauth2SelectInfoId)){
                return mchAppConfigBy3rdContext.getAlipayClientWrapper(CS.IF_CODE.ALIPAY);  // 仅获取oauth2参数，所以是fixedIfCode
            }

            // 配置时选择的：服务商默认
            if(StringUtils.isNotEmpty(oauth2SelectInfoId) && oauth2SelectInfoId.equals(mchAppConfigContext.getMchInfo().getIsvNo())){
                return mchAppConfigBy3rdContext.getAlipayClientWrapper(CS.IF_CODE.ALIPAY);  // 仅获取oauth2参数，所以是fixedIfCode
            }

            // 获取服务商的 其他 oauth2 对象
            IsvConfigBy3rdContext isvConfigBy3rdContext = (IsvConfigBy3rdContext)mchAppConfigBy3rdContext.getIsvConfigContext();
            return isvConfigBy3rdContext.getAlipayClientWrapperByOauth2diyMap().get(oauth2SelectInfoId);

        }

        // 以下为： 无缓存

        if(mchAppConfigContext.isIsvsubMch()){

            // 1. 查询出该接口是否使用 默认 oauth2条目。
            String oauth2SelectedInfoId = this.queryAgentOrIsvSelectOauth2InfoId(mchAppConfigContext.getMchInfo(), cloneIfCode);

            // 无配置， 则使用服务商的默认参数， 否则使用配置参数。
            String selectInfoId = StringUtils.isEmpty(oauth2SelectedInfoId) ? mchAppConfigContext.getMchInfo().getIsvNo() : oauth2SelectedInfoId;

            return AlipayClientWrapper.buildAlipayClientWrapper(
                    (AlipayIsvParams) null,
                    this.queryOauth2Params(CS.SYS_ROLE_TYPE.ISV_OAUTH2, selectInfoId, CS.IF_CODE.ALIPAY, AlipayOauth2Params.class)
            );

        }else{  // 普通商户

            AlipayNormalMchParams alipayParams = (AlipayNormalMchParams)queryNormalMchParams(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId(), CS.IF_CODE.ALIPAY);
            return AlipayClientWrapper.buildAlipayClientWrapper(
                    alipayParams,
                    this.queryOauth2Params(CS.SYS_ROLE_TYPE.MCH_APP_OAUTH2, mchAppConfigContext.getAppId(), CS.IF_CODE.ALIPAY, AlipayOauth2Params.class)
            );

        }
    }


    public ZftpayClientWrapper getZftpayClientWrapper(MchAppConfigContext mchAppConfigContext, String ifCode){
        if(isCache()){
            return configContextService.getIsvConfigContext(mchAppConfigContext.getMchInfo().getIsvNo()).getZftpayClientWrapperByPayClientMap().get(ifCode);
        }

        ZftpayIsvParams alipayParams = (ZftpayIsvParams)queryIsvParams(mchAppConfigContext.getMchInfo().getIsvNo(), ifCode);
        return ZftpayClientWrapper.buildZftpayClientWrapper(alipayParams);
    }



    public WxServiceWrapper getWxServiceWrapper(MchAppConfigContext mchAppConfigContext, String cloneIfCode){ // TODO

        if(isCache()){
            return
                    configContextService.getMchAppConfigContext(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId()).getWxServiceWrapper(cloneIfCode);
        }

        if(mchAppConfigContext.isIsvsubMch()){

            WxpayIsvParams wxParams = (WxpayIsvParams)queryIsvParams(mchAppConfigContext.getMchInfo().getIsvNo(), cloneIfCode);
            return WxServiceWrapper.buildWxServiceWrapper(wxParams,
                    this.queryOauth2Params(CS.SYS_ROLE_TYPE.ISV_OAUTH2, mchAppConfigContext.getMchInfo().getIsvNo(), CS.IF_CODE.WXPAY, WxpayOauth2Params.class)
            );

        }else{

            WxpayNormalMchParams wxParams = (WxpayNormalMchParams)queryNormalMchParams(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId(), cloneIfCode);
            return WxServiceWrapper.buildWxServiceWrapper(wxParams,
                    this.queryOauth2Params(CS.SYS_ROLE_TYPE.MCH_APP_OAUTH2, mchAppConfigContext.getAppId(), CS.IF_CODE.WXPAY, WxpayOauth2Params.class)
            );

        }

    }



    // 注意： 此函数只能获取oauth2 相关信息，  自动判断 oauth2的选择。
    public WxServiceWrapper getWxServiceWrapperByAutoOauth2(MchAppConfigContext mchAppConfigContext, String cloneIfCode){

        if(isCache()){

            // 普通商户：  原始无变化
            if(!mchAppConfigContext.isIsvsubMch()){
                return configContextService.getMchAppConfigContext(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId()).getWxServiceWrapper(CS.IF_CODE.WXPAY); // 获取oauth2使用fixedIfCode获取
            }

            MchAppConfigBy3rdContext mchAppConfigBy3rdContext = configContextService.getMchAppConfigContext(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId());

            String oauth2SelectInfoId = mchAppConfigBy3rdContext.getIsvConfigContext().getOauth2SelectedInfoId().get(cloneIfCode); // 获取oauth2使用fixedIfCode获取);

            // 无配置 infoId ：  逻辑无变化
            if(StringUtils.isEmpty(oauth2SelectInfoId)){
                return mchAppConfigBy3rdContext.getWxServiceWrapper(CS.IF_CODE.WXPAY);
            }

            // 配置时选择的：服务商默认
            if(StringUtils.isNotEmpty(oauth2SelectInfoId) && oauth2SelectInfoId.equals(mchAppConfigContext.getMchInfo().getIsvNo())){
                return mchAppConfigBy3rdContext.getWxServiceWrapper(CS.IF_CODE.WXPAY);
            }

            // 获取服务商的 其他 oauth2 对象
            IsvConfigBy3rdContext isvConfigBy3rdContext = (IsvConfigBy3rdContext)mchAppConfigBy3rdContext.getIsvConfigContext();
            return isvConfigBy3rdContext.getWxServiceWrapperByOauth2diyMap().get(oauth2SelectInfoId);

        }

        // 以下为： 无缓存

        // 特约商户
        if(mchAppConfigContext.isIsvsubMch()){

            // 1. 查询出该接口是否使用 默认 oauth2条目。
            String oauth2SelectedInfoId = this.queryAgentOrIsvSelectOauth2InfoId(mchAppConfigContext.getMchInfo(), cloneIfCode);

            // 无配置， 则使用服务商的默认参数， 否则使用配置参数。
            String selectInfoId = StringUtils.isEmpty(oauth2SelectedInfoId) ? mchAppConfigContext.getMchInfo().getIsvNo() : oauth2SelectedInfoId;

            return WxServiceWrapper.buildWxServiceWrapper((WxpayIsvParams) null,
                    this.queryOauth2Params(CS.SYS_ROLE_TYPE.ISV_OAUTH2, selectInfoId, CS.IF_CODE.WXPAY, WxpayOauth2Params.class)
            );

        }else{ // 普通商户

            WxpayNormalMchParams wxParams = (WxpayNormalMchParams)queryNormalMchParams(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId(), CS.IF_CODE.WXPAY);
            return WxServiceWrapper.buildWxServiceWrapper(wxParams,
                    this.queryOauth2Params(CS.SYS_ROLE_TYPE.MCH_APP_OAUTH2, mchAppConfigContext.getAppId(), CS.IF_CODE.WXPAY, WxpayOauth2Params.class)
            );
        }
    }



    public PaypalWrapper getPaypalWrapper(MchAppConfigContext mchAppConfigContext, String ifCode){

        if(isCache()){
            return
                    configContextService.getMchAppConfigContext(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId()).getPaypalWrapper(ifCode);
        }

        PpPayNormalMchParams ppPayNormalMchParams = (PpPayNormalMchParams)queryNormalMchParams(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId(), ifCode);
        return PaypalWrapper.buildPaypalWrapper(ppPayNormalMchParams);

    }

    /** 根据页面， 获取到 wayCode  **/
    public String queryWayCodeByPageType(String currentPageType){

        if(StringUtils.isEmpty(currentPageType)){
            return null;
        }

        String wayCode = "";
        if(currentPageType.equals(QRCodeParams.PAGE_TYPE_ALIPAY_H5) ){

            wayCode = CS.PAY_WAY_CODE.ALI_JSAPI;

        }else if( currentPageType.equals(QRCodeParams.PAGE_TYPE_ALIPAY_LITE)) {
            wayCode = CS.PAY_WAY_CODE.ALI_LITE;

        }else if(currentPageType.equals(QRCodeParams.PAGE_TYPE_WECHAT_H5) ){
            wayCode = CS.PAY_WAY_CODE.WX_JSAPI;

        }else if(currentPageType.equals(QRCodeParams.PAGE_TYPE_WECHAT_LITE) ){
            wayCode = CS.PAY_WAY_CODE.WX_LITE;

        }else if(currentPageType.equals(QRCodeParams.PAGE_TYPE_YSFPAY_H5) ){
            wayCode = CS.PAY_WAY_CODE.YSF_JSAPI;
        }

        return wayCode;
    }

    /** 根据页面， 获取到 ifCode  **/
    public String queryIfCodeByPageType(MchAppConfigContext mchAppConfigContext, String currentPageType){

        if(StringUtils.isEmpty(currentPageType)){
            return null;
        }

        String wayCode = queryWayCodeByPageType(currentPageType);
        if(StringUtils.isEmpty(wayCode)){
            return null;
        }

        MchPayPassage payPassage = mchPayPassageService.findMchPayPassage(mchAppConfigContext.getMchNo(), mchAppConfigContext.getMchApp(), wayCode);
        return payPassage == null ? null : payPassage.getIfCode();
    }


    /***
     *
     * 查询 代理商 or 服务商配置的 auth2记录
     * 如果代理商配置了， 那么选择代理商的，
     * 如果没有配置， 那么使用服务商配置（原逻辑）
     * **/
    public String queryAgentOrIsvSelectOauth2InfoId(String agentNo, String isvNo, String ifCode){

        // 没有代理商 （ 原逻辑 ）
        if(StringUtils.isEmpty(agentNo)){
            return payInterfaceConfigService.queryIsvSelectOauth2InfoId(isvNo, ifCode);
        }

        String result = payInterfaceConfigService.queryAgentSelectOauth2InfoId(agentNo, ifCode);

        // 代理商配置不为空， 说明有配置（ 选择服务商默认也是有值的 ）
        if(StringUtils.isNotEmpty(result)){
            return result;
        }

        // 使用服务商配置
        return payInterfaceConfigService.queryIsvSelectOauth2InfoId(isvNo, ifCode);
    }

    /**
     * 获取服务商机构号和子商户号
     * @return String[]  数组包含两个值：第一个：渠道服务商号 / 代理配置的渠道号    第二个：特约商户渠道子商户号 / 普通商户渠道商户号
     */
    @Override
    public String[] queryChannelMchNo(MchAppConfigContext mchAppConfigContext, String ifCode) {
        final String[] channelMchNoArr = { null, null };
        if (mchAppConfigContext.isIsvsubMch()) {
            IsvParams isvParams = queryIsvParams(mchAppConfigContext.getMchInfo().getIsvNo(), ifCode);
            channelMchNoArr[0] = ChannelMchIdKit.getChannelMchNo(isvParams, ChannelMchIdTypeEnum.ISV_NO);
            IsvsubMchParams isvsubMchParams = queryIsvsubMchParams(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId(), ifCode);
            channelMchNoArr[1] = ChannelMchIdKit.getChannelMchNo(isvsubMchParams, ChannelMchIdTypeEnum.MCH_NO);
        }else {
            NormalMchParams normalMchParams = queryNormalMchParams(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId(), ifCode);
            channelMchNoArr[1] = ChannelMchIdKit.getChannelMchNo(normalMchParams, ChannelMchIdTypeEnum.MCH_NO);
        }
        return channelMchNoArr;
    }

    /***
     * 方法重载
     * **/
    public String queryAgentOrIsvSelectOauth2InfoId(MchInfo mchInfo, String ifCode){
        return queryAgentOrIsvSelectOauth2InfoId(mchInfo.getAgentNo(), mchInfo.getIsvNo(), ifCode);
    }

    /** 查询代理商进件特殊参数 */
    public JSONObject queryAgentApplymentExtParams(String agentNo, String ifCode){

        if(StringUtils.isEmpty(agentNo)){
            return null;
        }

        PayInterfaceConfig payInterfaceConfig = payInterfaceConfigService.getByInfoIdAndIfCode(CS.SYS_ROLE_TYPE.AGENT, agentNo, ifCode);
        if(payInterfaceConfig == null || StringUtils.isEmpty(payInterfaceConfig.getApplymentExtParams())) {
            return null;
        }
        return JSONObject.parseObject(payInterfaceConfig.getApplymentExtParams());
    }

}
