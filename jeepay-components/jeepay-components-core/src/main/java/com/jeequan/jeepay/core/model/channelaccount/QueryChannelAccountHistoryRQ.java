package com.jeequan.jeepay.core.model.channelaccount;

import com.jeequan.jeepay.core.entity.ChannelAccountHistoryQueryBatch;
import com.jeequan.jeepay.core.model.params.IsvParams;
import com.jeequan.jeepay.core.model.params.IsvsubMchParams;
import com.jeequan.jeepay.core.model.params.NormalMchParams;
import lombok.Data;

import java.util.Date;

/***
 * 渠道对账单请求参数类
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2021/12/30 9:01
 */
@Data
public class QueryChannelAccountHistoryRQ {

    /**
     * 查询批次
     */
    private ChannelAccountHistoryQueryBatch channelAccountHistoryQueryBatch;

    /**
     * 服务商参数
     */
    private IsvParams isvParams;

    /**
     * 特约商户参数
     */
    private IsvsubMchParams isvsubMchParams;

    /**
     * 普通商户参数
     */
    private NormalMchParams normalMchParams;


    public QueryChannelAccountHistoryRQ() {
    }

    public QueryChannelAccountHistoryRQ(ChannelAccountHistoryQueryBatch channelAccountHistoryQueryBatch, IsvParams isvParams) {
        this.channelAccountHistoryQueryBatch = channelAccountHistoryQueryBatch;
        this.isvParams = isvParams;
    }

    public QueryChannelAccountHistoryRQ(ChannelAccountHistoryQueryBatch channelAccountHistoryQueryBatch, IsvParams isvParams, IsvsubMchParams isvsubMchParams) {
        this.channelAccountHistoryQueryBatch = channelAccountHistoryQueryBatch;
        this.isvParams = isvParams;
        this.isvsubMchParams = isvsubMchParams;
    }

    /** 构建服务商维度  下载请求参数 */
    public static QueryChannelAccountHistoryRQ buildIsvQueryChannelAccountHistoryRQ(Date queryDate, String isvNo, String ifCode, IsvParams isvParams) {

        ChannelAccountHistoryQueryBatch queryBatch = new ChannelAccountHistoryQueryBatch();
        queryBatch.setQueryDate(queryDate);
        queryBatch.setIfCode(ifCode);
        queryBatch.setIsvNo(isvNo);

        return new QueryChannelAccountHistoryRQ(queryBatch, isvParams);
    }

    /** 构建服务商子商户维度对账配置参数 */
    public static QueryChannelAccountHistoryRQ buildSubMchQueryChannelAccountHistoryRQ(Date queryDate, String appId, String mchNo, String agentNo, String isvNo,
                                                                                       String ifCode, IsvParams isvParams, IsvsubMchParams isvsubMchParams) {

        ChannelAccountHistoryQueryBatch queryBatch = new ChannelAccountHistoryQueryBatch();
        queryBatch.setQueryDate(queryDate);
        queryBatch.setAppId(appId);
        queryBatch.setMchNo(mchNo);
        queryBatch.setAgentNo(agentNo);
        queryBatch.setIsvNo(isvNo);
        queryBatch.setIfCode(ifCode);
        queryBatch.setIsvNo(isvNo);

        return new QueryChannelAccountHistoryRQ(queryBatch, isvParams, isvsubMchParams);
    }


}
