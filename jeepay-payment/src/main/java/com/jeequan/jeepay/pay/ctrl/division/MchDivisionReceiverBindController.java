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
package com.jeequan.jeepay.pay.ctrl.division;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.MchInfo;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.paychannel.IDivisionService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.division.DivisionReceiverBindRQ;
import com.jeequan.jeepay.core.model.rqrs.division.DivisionReceiverBindRS;
import com.jeequan.jeepay.core.model.rqrs.division.DivisionReceiverSettleUpdateRQ;
import com.jeequan.jeepay.core.model.rqrs.division.DivisionReceiverSettleUpdateRS;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.core.utils.StringKit;
import com.jeequan.jeepay.db.entity.DivisionReceiver;
import com.jeequan.jeepay.pay.ctrl.ApiController;
import com.jeequan.jeepay.pay.util.ApiResKit;
import com.jeequan.jeepay.service.impl.DivisionReceiverService;
import com.jeequan.jeepay.service.impl.PayInterfaceConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 分账账号绑定
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2021/8/25 9:07
 */
@Slf4j
@RestController
public class MchDivisionReceiverBindController extends ApiController {

    @Autowired private IConfigContextQueryService configContextQueryService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private DivisionReceiverService divisionReceiverService;

    /** 分账账号绑定 **/
    @MethodLog(remark = "绑定分账用户API")
    @PostMapping("/api/division/receiver/bind")
    public ApiRes bind(){

        //获取参数 & 验签
        DivisionReceiverBindRQ bizRQ = getRQByWithMchSign(DivisionReceiverBindRQ.class);

        try {
            //检查商户应用是否存在该接口
            String ifCode = bizRQ.getIfCode();

            // 商户配置信息
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(bizRQ.getMchNo(), bizRQ.getAppId());
            if(mchAppConfigContext == null){
                throw new BizException("获取商户应用信息失败");
            }

            MchInfo mchInfo = mchAppConfigContext.getMchInfo();

            if(!payInterfaceConfigService.mchAppHasAvailableIfCode(bizRQ.getAppId(), ifCode)){
                throw new BizException("商户应用的支付配置不存在或已关闭");
            }

            BigDecimal divisionProfit = new BigDecimal(bizRQ.getDivisionProfit());
            if(divisionProfit.compareTo(BigDecimal.ZERO) <= 0  || divisionProfit.compareTo(BigDecimal.ONE) > 1){
                throw new BizException("账号分账比例有误, 配置值为[0.0001~1.0000]");
            }

            // 商户分账用户ID 唯一性校验
            if (StringUtils.isNotBlank(bizRQ.getMchReceiverId()) &&
                    divisionReceiverService.count(DivisionReceiver.gw()
                            .eq(DivisionReceiver::getMchNo, bizRQ.getMchNo())
                            .eq(DivisionReceiver::getMchReceiverId, bizRQ.getMchReceiverId())) > 0) {
                throw new BizException("商户分账用户ID："+bizRQ.getMchReceiverId()+"已存在");
            }

            //生成数据库对象信息 （数据不完成， 暂时不可入库操作）
            DivisionReceiver receiver = genRecord(bizRQ, mchInfo, divisionProfit, mchAppConfigContext);

            //调起上游接口
            IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "DivisionService", IDivisionService.class);
            if(divisionService == null){
                throw new BizException("系统不支持该分账接口");
            }

            // 同一个分账接收方账号， 不可以在同一个商户的同一个接口绑定多次！  （ 避免出现类似微信：  分账对象重复 ）
            if(divisionReceiverService.count(DivisionReceiver.gw()
                    .eq(DivisionReceiver::getMchNo, bizRQ.getMchNo()).eq(DivisionReceiver::getAppId, bizRQ.getAppId())
                    .eq(DivisionReceiver::getIfCode, bizRQ.getIfCode()).eq(DivisionReceiver::getChannelAccNo, bizRQ.getAccNo())
                    .in(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_SUCCESS, DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING)
                    .eq(DivisionReceiver::getAccType, receiver.getAccType())
            ) > 0 ){
                throw new BizException("分账接收账号["+ bizRQ.getAccNo() +"]已进行绑定操作，无需重复绑定。");
            }


            ChannelRetMsg retMsg = divisionService.bind(receiver, mchAppConfigContext);
            receiver.setApplyNo(retMsg.getChannelOrderId());  // 进件申请单号
            if(retMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS){
                receiver.setState(CS.YES);
                receiver.setBindSuccessTime(new Date());
                receiver.setChannelBindState(DivisionReceiver.CHANNEL_BIND_STATE_SUCCESS);
                receiver.setChannelAccNo(retMsg.getChannelAttach()); // 在channelAttach数据中，写入 渠道用户编号
                if (retMsg.getChannelBizData() != null) {
                    receiver.setChannelBindResult(retMsg.getChannelBizData().toJSONString());   // 渠道业务数据
                }
                divisionReceiverService.save(receiver);
            } else if (retMsg.getChannelState() == ChannelRetMsg.ChannelState.WAITING){
                receiver.setState(CS.NO);
                receiver.setChannelBindState(DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING);
                receiver.setChannelAccNo(retMsg.getChannelAttach()); // 在channelAttach数据中，写入 渠道用户编号
                if (retMsg.getChannelBizData() != null) {
                    receiver.setChannelBindResult(retMsg.getChannelBizData().toJSONString());   // 渠道业务数据
                }
                divisionReceiverService.save(receiver);
            }else{
                receiver.setState(CS.NO);
                receiver.setChannelBindState(DivisionReceiver.CHANNEL_BIND_STATE_FAIL);
                receiver.setErrMsg(retMsg.getChannelErrMsg());
                receiver.setErrCode(retMsg.getChannelErrCode());
            }

            DivisionReceiverBindRS bizRes = DivisionReceiverBindRS.buildByRecord(receiver);

            if(retMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS){
                bizRes.setBindState(CS.YES);
            } else if(retMsg.getChannelState() == ChannelRetMsg.ChannelState.WAITING){
                bizRes.setBindState(DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING);
            }else{
                bizRes.setBindState(CS.NO);
                bizRes.setErrCode(StringUtils.defaultString(retMsg.getChannelErrCode(), "9999"));
                bizRes.setErrMsg(retMsg.getChannelErrMsg());
            }

            return ApiResKit.okWithSign(bizRes, mchAppConfigContext.getMchApp(), bizRQ.getSignType(), bizRQ);

        }  catch (BizException e) {
            return ApiRes.customFail(e.getMessage());

        } catch (Exception e) {
            log.error("系统异常：ifcode:{}, accno:{}", bizRQ.getIfCode(), bizRQ.getAccNo(), e);
            return ApiRes.customFail("系统异常");
        }
    }


    /** 分账接收方，修改结算账户信息 **/
    @MethodLog(remark = "分账用户结算卡变更API")
    @PostMapping("/api/division/receiver/settle/update")
    public ApiRes updateSettle(){
        //获取参数 & 验签
        DivisionReceiverSettleUpdateRQ bizRQ = getRQByWithMchSign(DivisionReceiverSettleUpdateRQ.class);

        try {
            DivisionReceiver divisionReceiver = divisionReceiverService.getById(bizRQ.getReceiverId());
            if (divisionReceiver == null || !StringUtils.equals(divisionReceiver.getAppId(), bizRQ.getAppId())) {
                throw new BizException("分账接收方不存在");
            }

            // 检查商户应用是否存在该接口
            String ifCode = divisionReceiver.getIfCode();

            // 商户配置信息
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(bizRQ.getMchNo(), bizRQ.getAppId());
            if(mchAppConfigContext == null){
                throw new BizException("获取商户应用信息失败");
            }

            if(!payInterfaceConfigService.mchAppHasAvailableIfCode(bizRQ.getAppId(), ifCode)){
                throw new BizException("商户应用的支付配置不存在或已关闭");
            }

            //调起上游接口
            IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "DivisionService", IDivisionService.class);
            if(divisionService == null){
                throw new BizException("系统不支持该分账接口");
            }

            // 调起上游接口
            ChannelRetMsg retMsg = divisionService.settleUpdate(bizRQ, divisionReceiver, mchAppConfigContext);
            if (retMsg == null || retMsg.getChannelState() == null) {
                throw new BizException("系统不支持该分账接口");
            }

            // 原开户信息
            JSONObject applyInfo = JSONObject.parseObject(divisionReceiver.getChannelExtInfo());
            if (applyInfo == null) {
                applyInfo = new JSONObject();
            }

            // 更新结算信息
            DivisionReceiver updateRecord = new DivisionReceiver();
            updateRecord.setReceiverId(bizRQ.getReceiverId());

            if(retMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS){
                applyInfo.put("settAccountNo", bizRQ.getSettAccountNo());
                applyInfo.put("settAccountName", bizRQ.getSettAccountName());
                applyInfo.put("settAccountBankName", bizRQ.getSettAccountBankName());
                applyInfo.put("settAccountBankBranchCode", bizRQ.getSettAccountBankBranchCode());
                applyInfo.put("settAccountBankBranchName", bizRQ.getSettAccountBankBranchName());
                // 渠道额外申请参数
                applyInfo.put("channelApplyParams", bizRQ.getChannelExtInfo());

                updateRecord.setChannelExtInfo(applyInfo.toJSONString());
                divisionReceiverService.updateById(updateRecord);
            }

            if(retMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_FAIL){
                return ApiRes.customFail(retMsg.getChannelErrMsg());
            }

            return ApiResKit.okWithSign(new DivisionReceiverSettleUpdateRS(), mchAppConfigContext.getMchApp(), bizRQ.getSignType(), bizRQ);

        }  catch (BizException e) {
            return ApiRes.customFail(e.getMessage());

        } catch (Exception e) {
            log.error("系统异常：{}", e);
            return ApiRes.customFail("系统异常");
        }
    }


    private DivisionReceiver genRecord(DivisionReceiverBindRQ bizRQ, MchInfo mchInfo, BigDecimal divisionProfit, MchAppConfigContext mchAppConfigContext){

        DivisionReceiver receiver = new DivisionReceiver();

        // 查询渠道子商户号
        String[] channelMchNo = configContextQueryService.queryChannelMchNo(mchAppConfigContext, bizRQ.getIfCode());
        receiver.setChannelMchNo(channelMchNo[1]); // 渠道子商户号

        receiver.setReceiverAlias(StringUtils.defaultIfEmpty(bizRQ.getReceiverAlias(), bizRQ.getAccNo())); //别名
        receiver.setMchNo(bizRQ.getMchNo()); //商户号
        receiver.setAgentNo(mchInfo.getAgentNo()); //代理商号
        receiver.setIsvNo(mchInfo.getIsvNo()); //isvNo
        receiver.setMchReceiverId(bizRQ.getMchReceiverId()); // 商户分账用户ID
        receiver.setAppId(bizRQ.getAppId()); //appId
        receiver.setIfCode(bizRQ.getIfCode()); //接口代码
        receiver.setAccType(bizRQ.getAccType()); //账号类型
        receiver.setAccNo(bizRQ.getAccNo()); //账号
        receiver.setAccName(bizRQ.getAccName()); //账号名称
        receiver.setRelationType(bizRQ.getRelationType()); //关系

        receiver.setRelationTypeName(getRelationTypeName(bizRQ.getRelationType())); //关系名称

        if(receiver.getRelationTypeName() == null){
            receiver.setRelationTypeName(bizRQ.getRelationTypeName());
        }

        receiver.setDivisionProfit(divisionProfit); //分账比例

        receiver.setChannelExtInfo(StringKit.sanitizeStr(bizRQ.getChannelExtInfo())); //渠道信息

        return receiver;
    }

    public String getRelationTypeName(String relationType){

        if("PARTNER".equals(relationType)){
            return "合作伙伴";
        }else if("SERVICE_PROVIDER".equals(relationType)){
            return "服务商";
        }else if("STORE".equals(relationType)){
            return "门店";
        }else if("STAFF".equals(relationType)){
            return "员工";
        }else if("STORE_OWNER".equals(relationType)){
            return "店主";
        }else if("HEADQUARTER".equals(relationType)){
            return "总部";
        }else if("BRAND".equals(relationType)){
            return "品牌方";
        }else if("DISTRIBUTOR".equals(relationType)){
            return "分销商";
        }else if("USER".equals(relationType)){
            return "用户";
        }else if("SUPPLIER".equals(relationType)){
            return "供应商";
        }
        return null;
    }



}
