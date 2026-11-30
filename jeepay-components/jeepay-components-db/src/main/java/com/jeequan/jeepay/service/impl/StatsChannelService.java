package com.jeequan.jeepay.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.utils.DateKit;
import com.jeequan.jeepay.db.config.dynamic.DataSourceSwitch;
import com.jeequan.jeepay.db.config.dynamic.DynamicDataSource;
import com.jeequan.jeepay.db.entity.StatsChannel;
import com.jeequan.jeepay.service.mapper.StatsChannelMapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * <p>
 * 通道数据统计表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-12-20
 */
@Service
public class StatsChannelService extends ServiceImpl<StatsChannelMapper, StatsChannel> {

    @Autowired private StatsTradeService statsTradeService;

    public void handleStats(Date beginDate, Date endDate) {
        handleStats(beginDate, endDate, null);
    }

    public void handleStats(Date beginDate, Date endDate, String mchNo) {
        // 统计beginDate数据
        List<StatsChannel> statsChannels = getStatsData(beginDate, endDate, mchNo);

        // 入库前清空数据，防止重复
        if (CollUtil.isNotEmpty(statsChannels)) {
            delStats(beginDate, mchNo);

            boolean result = this.saveBatch(statsChannels);
            if (!result) {
                throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
            }
        }
    }

    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    private List<StatsChannel> getStatsData(Date beginDate, Date endDate, String mchNo) {

        Map<String, Object> params = new HashMap<>();
        params.put("beginDate", beginDate);
        params.put("endDate", endDate);

        if (StringUtils.isNotBlank(mchNo)) {
            params.put("mchNo", mchNo);
        }

        List<StatsChannel> statsChannels = baseMapper.selectChannelStats(params);
        statsChannels.forEach(i -> {
            i.setState(CS.YES);
            i.setStatsDate(beginDate);
        });

        return statsChannels;
    }

    private void delStats(Date beginDate, String mchNo) {
        LambdaQueryWrapper<StatsChannel> queryWrapper = StatsChannel.gw().eq(StatsChannel::getStatsDate, DateUtil.formatDate(beginDate));
        queryWrapper.eq(StringUtils.isNotBlank(mchNo), StatsChannel::getMchNo, mchNo);

        this.remove(queryWrapper);
    }

    /**
     * 通道统计
     */
    public Page<Map> selectStatsList(JSONObject paramJSON) {
        List<Map> resList = new ArrayList<>();
        Page<Map> page = new Page<>(paramJSON.getIntValue("pageNumber"), paramJSON.getIntValue("pageSize"));

        // 解析日期
        MutablePair<Boolean, Boolean> mutablePair = statsTradeService.parseQueryDate(paramJSON.getString("queryDateRange"));

        Map<String, Object> params = getParamsMap(paramJSON, mutablePair);
        if (params != null && params.get("orderType") != null) {
            String orderType = params.get("orderType") + ", createdAt DESC";
            params.put("orderType", orderType);
        }

        page.setTotal(baseMapper.selectTodayTradeStatsCount(params));

        // 包含今天，查询今天数据
        if (mutablePair.left) {
            DateTime now = DateUtil.date();
            params.put("beginDate", DateUtil.beginOfDay(now));
            params.put("endDate", DateUtil.endOfDay(now));

            resList = baseMapper.selectTodayTradeStatsList(params);
        }

        // 包含除今天外的其他日期
        if (mutablePair.right) {
            // 包含今天，查询数据需去掉分页，加上今天数据中查询的商户号集合
            if (mutablePair.left && CollUtil.isNotEmpty(resList)) {
                params.remove("pageNumber");
                params.remove("pageSize");

                // 查询今天数据为空，那也不会有历史数据，直接返回
                if (CollUtil.isEmpty(resList)) {
                    // 最终数据处理，需求来源：实收金额改为实际入账
                    statsTradeService.processFinalDatas(resList);

                    page.setRecords(resList);
                    return page;
                }

                List<String> ifCodeList = new ArrayList<>();
                resList.forEach(i -> {
                    ifCodeList.add((String) i.get("ifCode"));
                });
                params.put("ifCodeList", ifCodeList);
            }

            List<Map> otherDateList = baseMapper.selectStatsList(params);
            if (mutablePair.left) {
                // 包含今天，合并数据
                resList.forEach(todayData -> {
                    String ifCode = (String) todayData.get("ifCode");

                    otherDateList.forEach(otherData -> {
                        if (otherData.get("ifCode") != null && ifCode.equals(otherData.get("ifCode"))) {
                            statsTradeService.addData(todayData, otherData);
                        }
                    });
                });
            }else {
                resList = otherDateList;
            }
        }

        // 最终数据处理，需求来源：实收金额改为实际入账
        statsTradeService.processFinalDatas(resList);

        page.setRecords(resList);
        return page;
    }

    /**
     * 通道统计页 -- 数据统计
     */
    public Map selectTotalByChannel(JSONObject paramJSON) {
        // 解析日期
        MutablePair<Boolean, Boolean> mutablePair = statsTradeService.parseQueryDate(paramJSON.getString("queryDateRange"));

        Map<String, Object> params = getParamsMap(paramJSON, mutablePair);

        Map<String, Object> todayData = new HashMap<>();

        // 包含今天，查询今天数据
        if (mutablePair.left) {
            DateTime now = DateUtil.date();
            params.put("beginDate", DateUtil.beginOfDay(now));
            params.put("endDate", DateUtil.endOfDay(now));
            todayData = baseMapper.selectTodayStats4Channel(params);
        }

        // 包含除今天外的其他日期
        if (mutablePair.right) {
            Map<String, Object> otherData = baseMapper.selectStats4Channel(params);

            if (mutablePair.left) {
                // 包含今天，合并数据
                return statsTradeService.addTotalStatsData(todayData, otherData);
            }

            return otherData;
        }

        return todayData;
    }

    /**
     * 查询参数map
     */
    public Map<String, Object> getParamsMap(JSONObject paramJSON, MutablePair<Boolean, Boolean> mutablePair) {
        Map<String, Object> paramsMap = new HashMap<>();

        String dateRange = paramJSON.getString("queryDateRange");

        // 获取除今天外的查询日期集合，作为查询数据表的参数
        if (StringUtils.isNotEmpty(dateRange)) {
            // 获取查询时间请求参数  [开始时间,  结束时间]
            Date[] queryDateRangeArray = DateKit.getQueryDateRange(dateRange);

            // 包含今天外的其他日期
            if (mutablePair.right) {
                // 今天数据排除
                if (mutablePair.left) {
                    queryDateRangeArray[1] = DateUtil.endOfDay(DateUtil.yesterday());
                }

                paramsMap.put("createdStart", queryDateRangeArray[0]);
                paramsMap.put("createdEnd", queryDateRangeArray[1]);
            }
        }

        int pageNumber = paramJSON.getIntValue("pageNumber");
        int pageSize = paramJSON.getIntValue("pageSize");
        if (pageNumber != 0) {
            paramsMap.put("pageNumber", (pageNumber - 1) * pageSize);
        }
        if (pageSize != 0) {
            paramsMap.put("pageSize", pageSize);
        }
        // 排序类型
        MutablePair<Boolean, String> sortInfo = statsTradeService.getSortInfo(paramJSON);
        if (sortInfo == null) {
            paramsMap.put("orderType", "round DESC");
        }else {
            paramsMap.put("orderType", sortInfo.right + (sortInfo.left ? " ASC":" DESC"));
        }

        if (StrUtil.isNotBlank(paramJSON.getString("ifCode"))) {
            paramsMap.put("ifCode", paramJSON.getString("ifCode"));
        }
        if (StrUtil.isNotBlank(paramJSON.getString("ifName"))) {
            paramsMap.put("ifName", paramJSON.getString("ifName"));
        }
        return paramsMap;
    }


}
