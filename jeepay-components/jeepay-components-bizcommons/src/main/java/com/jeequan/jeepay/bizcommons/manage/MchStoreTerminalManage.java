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
package com.jeequan.jeepay.bizcommons.manage;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.paychannel.IIsvmchTerminalService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.model.terminal.TerminalChannelModel;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.MchInfo;
import com.jeequan.jeepay.db.entity.MchStoreTerminal;
import com.jeequan.jeepay.db.entity.PayInterfaceConfig;
import com.jeequan.jeepay.db.entity.PayInterfaceDefine;
import com.jeequan.jeepay.service.impl.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/***
 * 终端设备管理
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2022/4/26 17:34
 */
@Slf4j
@Component
public class MchStoreTerminalManage {

    @Autowired private MchStoreTerminalService mchStoreTerminalService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private MchStoreService mchStoreService;
    @Autowired private AgentInfoService agentInfoService;
    @Autowired private PayInterfaceDefineService payInterfaceDefineService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;


    /** add */
    public ApiRes add(MchStoreTerminal record ) {

        if(mchStoreTerminalService.count(MchStoreTerminal.gw().eq(MchStoreTerminal::getMchNo, record.getMchNo())
                .eq(MchStoreTerminal::getStoreId, record.getStoreId()).eq(MchStoreTerminal::getTrmNo, record.getTrmNo())
                .eq(MchStoreTerminal::getAppId, record.getAppId())
        ) > 0 ){
            throw new BizException("当前设备编号已经存在！");
        }

        MchInfo mchInfo = mchInfoService.getById(record.getMchNo());

        record.setMchName(mchInfo.getMchShortName());
        record.setAgentNo(mchInfo.getAgentNo());
        record.setStoreName(mchStoreService.getById(record.getStoreId()).getStoreName());

        record.setChannelBindInfo(new JSONObject());
        mchStoreTerminalService.save(record);
        return ApiRes.ok();
    }


    /** update */
    public ApiRes update(MchStoreTerminal record) {

        // 不允许更改一下信息
        record.setMchNo(null);
        record.setAppId(null);
        record.setStoreId(null);
        record.setAgentNo(null);
        record.setCreatedAt(null);
        record.setUpdatedAt(null);

        mchStoreTerminalService.updateById(record);
        return ApiRes.ok();
    }


    /** update */
    public ApiRes updateDefault(Long trmId, Byte updateFlag) {

        // 查询DB数据
        MchStoreTerminal dbRecord = mchStoreTerminalService.getById(trmId);

        if(dbRecord == null){
            throw new BizException("数据不存在");
        }

        MchStoreTerminal updateRecord = new MchStoreTerminal();
        updateRecord.setTrmId(dbRecord.getTrmId());
        updateRecord.setDefaultFlag(updateFlag);

        if(updateFlag == CS.NO){
            mchStoreTerminalService.updateById(updateRecord);
        }else{

            //更新所有的为 否
            mchStoreTerminalService.update(new LambdaUpdateWrapper<MchStoreTerminal>()
                    .eq(MchStoreTerminal::getMchNo, dbRecord.getMchNo())
                    .eq(MchStoreTerminal::getAppId, dbRecord.getAppId())
                    .eq(MchStoreTerminal::getStoreId, dbRecord.getStoreId())
                    .set(MchStoreTerminal::getDefaultFlag, CS.NO)
            );

            mchStoreTerminalService.updateById(updateRecord);
        }

        return ApiRes.ok();
    }


    /** 报备列表 */
    public ApiRes getChannelBindInfos(Long recordId) {

        MchStoreTerminal dbRecord = mchStoreTerminalService.getById(recordId);

        // 查询出所有的支持通道集合
        List<String> ifCodeList = new ArrayList<>();
        payInterfaceConfigService.list(PayInterfaceConfig.gw().select(PayInterfaceConfig::getIfCode)
                .eq(PayInterfaceConfig::getInfoType, CS.SYS_ROLE_TYPE.MCH_APP)
                .eq(PayInterfaceConfig::getInfoId, dbRecord.getAppId())
                .eq(PayInterfaceConfig::getState, CS.YES)
        ).stream().forEach(r -> ifCodeList.add(r.getIfCode()));

        if(ifCodeList.isEmpty()){
            return ApiRes.ok(ifCodeList);
        }


        JSONObject channelBindInfo = dbRecord.getChannelBindInfo();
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


    /** 终端报备 */
    public ApiRes channelSendup(Long recordId, String ifCode, Byte state) {

        MchStoreTerminal dbRecord = mchStoreTerminalService.getById(recordId);

        JSONObject channelBindInfo = dbRecord.getChannelBindInfo();
        if(channelBindInfo == null){
            channelBindInfo = new JSONObject();
        }

        // 单独接口的对象
        TerminalChannelModel ifCodeModel = channelBindInfo.getObject(ifCode, TerminalChannelModel.class);
        if(ifCodeModel == null){
            ifCodeModel = new TerminalChannelModel();
        }

        IIsvmchTerminalService isvmchTerminalService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "IsvmchTerminalService", IIsvmchTerminalService.class);
        if(isvmchTerminalService == null){
            ifCodeModel.setState(TerminalChannelModel.STATE_FAIL).setErrInfo(ifCode + "接口不支持报备操作");
        }else{
            MchInfo mchInfo = mchInfoService.getById(dbRecord.getMchNo());
            ChannelRetMsg channelRetMsg = isvmchTerminalService.sendup(dbRecord, mchInfo.getIsvNo(), dbRecord.getMchNo(), dbRecord.getAppId(), ifCode, state == CS.YES);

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
                ifCodeModel.setState(TerminalChannelModel.STATE_FAIL);
                ifCodeModel.setErrInfo(channelRetMsg.getChannelErrMsg());
            }
        }

        channelBindInfo.put(ifCode, ifCodeModel);

        MchStoreTerminal updateRecord = new MchStoreTerminal().setTrmId(recordId).setChannelBindInfo(channelBindInfo);
        mchStoreTerminalService.updateById(updateRecord);

        return ApiRes.ok();
    }


    /** 修改终端报备信息 */
    public ApiRes updChannelBindInfos(Long recordId, String ifCode, String channelTrmNo, Byte state) {


        MchStoreTerminal dbRecord = mchStoreTerminalService.getById(recordId);

        JSONObject channelBindInfo = dbRecord.getChannelBindInfo();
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

        MchStoreTerminal updateRecord = new MchStoreTerminal().setTrmId(recordId).setChannelBindInfo(channelBindInfo);
        mchStoreTerminalService.updateById(updateRecord);

        return ApiRes.ok();
    }


}
