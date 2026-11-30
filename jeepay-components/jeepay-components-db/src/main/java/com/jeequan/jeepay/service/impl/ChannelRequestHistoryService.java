package com.jeequan.jeepay.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.db.entity.ChannelRequestHistory;
import com.jeequan.jeepay.service.mapper.ChannelRequestHistoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * 渠道请求记录表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2024-02-29
 */
@Service
public class ChannelRequestHistoryService extends ServiceImpl<ChannelRequestHistoryMapper, ChannelRequestHistory> {


    @Transactional
    public void saveHistory(String channelReqNo, Byte state, String channelReqType, String isvNo, String mchNo, String mchAppId,
                            String ifCode, String subMchId, String reqStr, String respStr, String extData) {
        ChannelRequestHistory history = new ChannelRequestHistory();
        history.setChannelReqNo(channelReqNo);
        history.setChannelReqType(channelReqType);
        history.setBizInfoId(mchNo+"_" + ifCode + "_" + mchAppId);
        history.setIsvNo(isvNo);
        history.setMchNo(mchNo);
        history.setAppId(mchAppId);
        history.setIfCode(ifCode);
        history.setSubMchId(subMchId);
        history.setChannelReqData(reqStr);
        history.setChannelRespData(respStr);
        history.setExtData(extData);
        if (state == null) {
            history.setState(ChannelRequestHistory.STATE_ING);
        }else {
            history.setState(state);
        }
        boolean save = save(history);
        if (!save) {
            throw new BizException(channelReqType + "记录存储异常");
        }
    }

    /** 更新记录状态 **/
    public void stateUpdate(String channelReqNo, Byte changeState) {
        stateUpdate(channelReqNo, changeState, null, null);
    }

    /** 更新记录状态 **/
    public void stateUpdate(String channelReqNo, Byte changeState, String queryInfo, String notifyInfo) {
        ChannelRequestHistory history = new ChannelRequestHistory();
        history.setState(changeState);
        history.setChannelReqNo(channelReqNo);
        history.setChannelQueryRespData(queryInfo);
        history.setChannelNotifyRespData(notifyInfo);
        updateById(history);
    }
}
