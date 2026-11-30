package com.jeequan.jeepay.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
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
import com.jeequan.jeepay.core.utils.JsonKit;
import com.jeequan.jeepay.db.config.dynamic.DataSourceSwitch;
import com.jeequan.jeepay.db.config.dynamic.DynamicDataSource;
import com.jeequan.jeepay.db.entity.PayOrder;
import com.jeequan.jeepay.db.entity.StatsTrade;
import com.jeequan.jeepay.service.mapper.StatsTradeMapper;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 交易数据统计表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-12-20
 */
@Service
public class StatsTradeService extends ServiceImpl<StatsTradeMapper, StatsTrade> {

    /**
     * 统计数据入库
     */
    public void handleStats(Date beginDate, Date endDate) {
        handleStats(beginDate, endDate, null);
    }

    /**
     * 统计数据入库
     */
    public void handleStats(Date beginDate, Date endDate, String mchNo) {
        // 统计beginDate数据
        List<StatsTrade> statsTrades = getStatsData(beginDate, endDate, mchNo);
        if (CollUtil.isEmpty(statsTrades)) {
            return;
        }

        // 入库前清空数据，防止重复，  统计条件和删除条件一致
        delStats(beginDate, mchNo);

        boolean result = this.saveBatch(statsTrades);
        if (!result) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
        }
    }

    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    private List<StatsTrade> getStatsData(Date beginDate, Date endDate, String mchNo) {
        Map<String, Object> params = new HashMap<>();
        params.put("beginDate", beginDate);
        params.put("endDate", endDate);

        if (StringUtils.isNotBlank(mchNo)) {
            params.put("mchNo", mchNo);
        }

        // 查询数据集合
        List<StatsTrade> statsTrades = baseMapper.selectTradeStats(params);
        if (CollUtil.isEmpty(statsTrades)) {
            return null;
        }

        statsTrades.forEach(statsTrade -> {
            statsTrade.setState(CS.YES);
            statsTrade.setStatsDate(beginDate);
        });

        return statsTrades;
    }

    private void delStats(Date beginDate, String mchNo) {
        LambdaQueryWrapper<StatsTrade> queryWrapper = StatsTrade.gw().eq(StatsTrade::getStatsDate, DateUtil.formatDate(beginDate));
        queryWrapper.eq(StringUtils.isNotBlank(mchNo), StatsTrade::getMchNo, mchNo);

        this.remove(queryWrapper);
    }

    /**
     * 门店统计页 -- 数据统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map selectTotalByStore(JSONObject paramJSON, List<String> agentSubList) {
        // 解析日期
        MutablePair<Boolean, Boolean> mutablePair = parseQueryDate(paramJSON.getString("queryDateRange"));

        Map<String, Object> params = getParamsMap(paramJSON, mutablePair, agentSubList);

        Map<String, Object> todayData = new HashMap<>();

        // 包含今天，查询今天数据
        if (mutablePair.left) {
            DateTime now = DateUtil.date();
            params.put("beginDate", DateUtil.beginOfDay(now));
            params.put("endDate", DateUtil.endOfDay(now));
            todayData = baseMapper.selectTodayStats4Store(params);
        }

        // 包含除今天外的其他日期
        if (mutablePair.right) {
            Map<String, Object> otherData = baseMapper.selectStats4Store(params);

            if (mutablePair.left) {
                // 包含今天，合并数据
                return addTotalStatsData(todayData, otherData);
            }

            return otherData;
        }

        return todayData;
    }

    /**
     * 门店统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Page<Map> selectStoreStatsList(JSONObject paramJSON) {
        List<Map> resList = new ArrayList<>();
        Page<Map> page = new Page<>(paramJSON.getIntValue("pageNumber"), paramJSON.getIntValue("pageSize"));

        // 解析日期
        MutablePair<Boolean, Boolean> mutablePair = parseQueryDate(paramJSON.getString("queryDateRange"));

        Map<String, Object> params = getParamsMap(paramJSON, mutablePair, null);
        if (params != null && params.get("orderType") != null) {
            String orderType = params.get("orderType") + ", createdAt DESC";
            params.put("orderType", orderType);
        }

        page.setTotal(baseMapper.selectStoreTradeStatsCount(params));

        // 包含今天，查询今天数据
        if (mutablePair.left) {
            DateTime now = DateUtil.date();
            params.put("beginDate", DateUtil.beginOfDay(now));
            params.put("endDate", DateUtil.endOfDay(now));

            resList = baseMapper.selectStoreTodayTradeStatsList(params);
        }

        // 包含除今天外的其他日期
        if (mutablePair.right) {
            // 包含今天，查询数据需去掉分页，加上今天数据中查询的商户号集合
            if (mutablePair.left) {
                params.remove("pageNumber");
                params.remove("pageSize");

                // 查询今天数据为空，那也不会有历史数据，直接返回
                if (CollUtil.isEmpty(resList)) {
                    // 最终数据处理，需求来源：实收金额改为实际入账
                    processFinalDatas(resList);

                    page.setRecords(resList);
                    return page;
                }

                List<Long> storeIdList = new ArrayList<>();
                resList.forEach(i -> {
                    storeIdList.add((Long) i.get("storeId"));
                });
                params.put("storeIdList", storeIdList);
            }

            List<Map> otherDateList = baseMapper.selectStoreStatsList(params);
            if (mutablePair.left) {
                // 包含今天，合并数据
                resList.forEach(todayData -> {
                    Long storeId = (Long) todayData.get("storeId");

                    otherDateList.forEach(otherData -> {
                        if (otherData.get("storeId") != null && storeId.equals(otherData.get("storeId"))) {
                            addData(todayData, otherData);
                        }
                    });
                });
            }else {
                resList = otherDateList;
            }
        }

        // 最终数据处理，需求来源：实收金额改为实际入账
        processFinalDatas(resList);

        page.setRecords(resList);
        return page;
    }

    /**
     * 商户统计页 -- 数据统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map selectTotalByMch(JSONObject paramJSON, List<String> agentSubList) {
        // 解析日期
        MutablePair<Boolean, Boolean> mutablePair = parseQueryDate(paramJSON.getString("queryDateRange"));

        Map<String, Object> params = getParamsMap(paramJSON, mutablePair, agentSubList);

        Map<String, Object> todayData = new HashMap<>();

        // 包含今天，查询今天数据
        if (mutablePair.left) {
            DateTime now = DateUtil.date();
            params.put("beginDate", DateUtil.beginOfDay(now));
            params.put("endDate", DateUtil.endOfDay(now));
            todayData = baseMapper.selectTodayStats4Mch(params);
        }

        // 包含除今天外的其他日期
        if (mutablePair.right) {
            Map<String, Object> otherData = baseMapper.selectStats4Mch(params);

            if (mutablePair.left) {
                // 包含今天，合并数据
                return addTotalStatsData(todayData, otherData);
            }

            return otherData;
        }

        return todayData;
    }


    /**
     * 商户统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Page<Map> selectMchStatsList(JSONObject paramJSON, List<String> agentSubList) {

        List<Map> resList = new ArrayList<>();
        Page<Map> page = new Page<>(paramJSON.getIntValue("pageNumber"), paramJSON.getIntValue("pageSize"));

        // 解析日期
        MutablePair<Boolean, Boolean> mutablePair = parseQueryDate(paramJSON.getString("queryDateRange"));

        Map<String, Object> params = getParamsMap(paramJSON, mutablePair, agentSubList);
        if (params != null && params.get("orderType") != null) {
            String orderType = params.get("orderType") + ", createdAt DESC";
            params.put("orderType", orderType);
        }

        page.setTotal(baseMapper.selectMchTodayTradeStatsCount(params));

        // 包含今天，查询今天数据
        if (mutablePair.left) {
            DateTime now = DateUtil.date();
            params.put("beginDate", DateUtil.beginOfDay(now));
            params.put("endDate", DateUtil.endOfDay(now));

            resList = baseMapper.selectMchTodayTradeStatsList(params);
        }

        // 包含除今天外的其他日期
        if (mutablePair.right) {
            // 包含今天，查询数据需去掉分页，加上今天数据中查询的商户号集合
            if (mutablePair.left) {
                params.remove("pageNumber");
                params.remove("pageSize");

                // 查询今天数据为空，那也不会有历史数据，直接返回
                if (CollUtil.isEmpty(resList)) {
                    // 最终数据处理，需求来源：实收金额改为实际入账
                    processFinalDatas(resList);

                    page.setRecords(resList);
                    return page;
                }

                List<String> mchNoList = new ArrayList<>();
                resList.forEach(i -> {
                    mchNoList.add((String) i.get("mchNo"));
                });
                params.put("mchNoList", mchNoList);
            }

            List<Map> otherDateList = baseMapper.selectMchStatsList(params);
            if (mutablePair.left) {
                // 包含今天，合并数据
                resList.forEach(todayData -> {
                    String mchNo = (String) todayData.get("mchNo");

                    otherDateList.forEach(otherData -> {
                        if (otherData.get("mchNo") != null && mchNo.equals(otherData.get("mchNo"))) {
                            addData(todayData, otherData);
                        }
                    });
                });
            }else {
                resList = otherDateList;
            }
        }

        // 最终数据处理，需求来源：实收金额改为实际入账
        processFinalDatas(resList);

        page.setRecords(resList);
        return page;
    }

    /**
     * 代理商统计页 -- 数据统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map selectTotalByAgent(JSONObject paramJSON, List<String> agentSubList) {
        // 解析日期
        MutablePair<Boolean, Boolean> mutablePair = parseQueryDate(paramJSON.getString("queryDateRange"));

        Map<String, Object> params = getParamsMap(paramJSON, mutablePair, agentSubList);

        Map<String, Object> todayData = new HashMap<>();

        // 包含今天，查询今天数据
        if (mutablePair.left) {
            DateTime now = DateUtil.date();
            params.put("beginDate", DateUtil.beginOfDay(now));
            params.put("endDate", DateUtil.endOfDay(now));
            todayData = baseMapper.selectTodayStats4Agent(params);
        }

        // 包含除今天外的其他日期
        if (mutablePair.right) {
            Map<String, Object> otherData = baseMapper.selectStats4Agent(params);

            if (mutablePair.left) {
                // 包含今天，合并数据
                return addTotalStatsData(todayData, otherData);
            }

            return otherData;
        }

        return todayData;
    }

    /**
     * 代理商统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Page<Map> selectAgentStatsList(JSONObject paramJSON, List<String> agentSubList) {
        List<Map> resList = new ArrayList<>();
        Page<Map> page = new Page<>(paramJSON.getIntValue("pageNumber"), paramJSON.getIntValue("pageSize"));

        // 解析日期
        MutablePair<Boolean, Boolean> mutablePair = parseQueryDate(paramJSON.getString("queryDateRange"));

        Map<String, Object> params = getParamsMap(paramJSON, mutablePair, agentSubList);
        if (params != null && params.get("orderType") != null) {
            String orderType = params.get("orderType") + ", createdAt DESC";
            params.put("orderType", orderType);
        }

        page.setTotal(baseMapper.selectAgentTradeStatsCount(params));

        // 包含今天，查询今天数据
        if (mutablePair.left) {
            DateTime now = DateUtil.date();
            params.put("beginDate", DateUtil.beginOfDay(now));
            params.put("endDate", DateUtil.endOfDay(now));

            resList = baseMapper.selectAgentTodayTradeStatsList(params);
        }

        // 包含除今天外的其他日期
        if (mutablePair.right) {
            // 包含今天，查询数据需去掉分页，加上今天数据中查询的商户号集合
            if (mutablePair.left && CollUtil.isNotEmpty(resList)) {
                params.remove("pageNumber");
                params.remove("pageSize");

                List<String> agentNoList = new ArrayList<>();
                resList.forEach(i -> {
                    agentNoList.add((String) i.get("agentNo"));
                });
                params.put("agentNoList", agentNoList);
            }

            List<Map> otherDateList = baseMapper.selectAgentStatsList(params);
            if (mutablePair.left) {
                // 包含今天，合并数据
                resList.forEach(todayData -> {
                    String agentNo = (String) todayData.get("agentNo");

                    otherDateList.forEach(otherData -> {
                        if (otherData.get("agentNo") != null && agentNo.equals(otherData.get("agentNo"))) {
                            addData(todayData, otherData);
                        }
                    });
                });
            }else {
                resList = otherDateList;
            }
        }

        // 最终数据处理，需求来源：实收金额改为实际入账
        processFinalDatas(resList);

        page.setRecords(resList);
        return page;
    }

    /**
     * 服务商统计页 -- 数据统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map selectTotalByIsv(JSONObject paramJSON) {
        // 解析日期
        MutablePair<Boolean, Boolean> mutablePair = parseQueryDate(paramJSON.getString("queryDateRange"));

        Map<String, Object> params = getParamsMap(paramJSON, mutablePair, null);
        Map<String, Object> todayData = new HashMap<>();

        // 包含今天，查询今天数据
        if (mutablePair.left) {
            DateTime now = DateUtil.date();
            params.put("beginDate", DateUtil.beginOfDay(now));
            params.put("endDate", DateUtil.endOfDay(now));
            todayData = baseMapper.selectTodayStats4Isv(params);
        }

        // 包含除今天外的其他日期
        if (mutablePair.right) {
            Map<String, Object> otherData = baseMapper.selectStats4Isv(params);

            if (mutablePair.left) {
                // 包含今天，合并数据
                return addTotalStatsData(todayData, otherData);
            }

            return otherData;
        }

        return todayData;
    }

    /**
     * 服务商统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Page<Map> selectIsvStatsList(JSONObject paramJSON) {
        List<Map> resList = new ArrayList<>();
        Page<Map> page = new Page<>(paramJSON.getIntValue("pageNumber"), paramJSON.getIntValue("pageSize"));

        // 解析日期
        MutablePair<Boolean, Boolean> mutablePair = parseQueryDate(paramJSON.getString("queryDateRange"));

        Map<String, Object> params = getParamsMap(paramJSON, mutablePair, null);
        if (params != null && params.get("orderType") != null) {
            String orderType = params.get("orderType") + ", createdAt DESC";
            params.put("orderType", orderType);
        }

        page.setTotal(baseMapper.selectIsvTradeStatsCount(params));

        // 包含今天，查询今天数据
        if (mutablePair.left) {
            DateTime now = DateUtil.date();
            params.put("beginDate", DateUtil.beginOfDay(now));
            params.put("endDate", DateUtil.endOfDay(now));

            resList = baseMapper.selectIsvTodayTradeStatsList(params);
        }

        // 包含除今天外的其他日期
        if (mutablePair.right) {
            // 包含今天，查询数据需去掉分页，加上今天数据中查询的商户号集合
            if (mutablePair.left) {
                params.remove("pageNumber");
                params.remove("pageSize");

                // 查询今天数据为空，那也不会有历史数据，直接返回
                if (CollUtil.isEmpty(resList)) {
                    // 最终数据处理，需求来源：实收金额改为实际入账
                    processFinalDatas(resList);

                    page.setRecords(resList);
                    return page;
                }

                List<String> isvNoList = new ArrayList<>();
                resList.forEach(i -> {
                    isvNoList.add((String) i.get("isvNo"));
                });
                params.put("isvNoList", isvNoList);
            }

            List<Map> otherDateList = baseMapper.selectIsvStatsList(params);
            if (mutablePair.left) {
                // 包含今天，合并数据
                resList.forEach(todayData -> {
                    String isvNo = (String) todayData.get("isvNo");

                    otherDateList.forEach(otherData -> {
                        if (otherData.get("isvNo") != null && isvNo.equals(otherData.get("isvNo"))) {
                            addData(todayData, otherData);
                        }
                    });
                });
            }else {
                resList = otherDateList;
            }
        }

        // 最终数据处理，需求来源：实收金额改为实际入账
        processFinalDatas(resList);

        page.setRecords(resList);
        return page;
    }

    /**
     * 首页 -- 交易统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public JSONObject payDayCount(String mchNo, List<String> agentSubList, JSONObject reqParamJSON) {
        String dateRange = reqParamJSON.getString("queryDateRange");
        String isQueryAll = (String) reqParamJSON.getOrDefault("isQueryAll", "");

        String createdStart = null;
        String createdEnd = null;

        if (StringUtils.isEmpty(isQueryAll)) {
            // 获取查询时间请求参数  [开始时间,  结束时间]
            if (StringUtils.isEmpty(dateRange)) {   // 如果未传入参数默认为当天
                // 今日时间范围
                dateRange = "today";
            }
            Date[] queryDateRangeArray = DateKit.getQueryDateRange(dateRange);

            createdStart = DateUtil.formatDateTime(queryDateRangeArray[0]);
            createdEnd = DateUtil.formatDateTime(queryDateRangeArray[1]);
        }

        Map<String, Object> params = new HashMap<>();
        if (createdStart != null) params.put("createdStart", createdStart);
        if (createdEnd != null) params.put("createdEnd", createdEnd);
        if (StrUtil.isNotBlank(mchNo)) {
            params.put("mchNo", mchNo);
        }
        if (CollUtil.isNotEmpty(agentSubList)) {
            params.put("agentSubList", agentSubList);
        }
        if (StrUtil.isNotBlank(reqParamJSON.getString("storeIdList"))) {
            List<Long> storeIdList = JSONObject.parseObject(reqParamJSON.getString("storeIdList"), List.class);
            params.put("storeIdList", storeIdList);
        }

        // 扩展员仅查询自己的数据
        if (reqParamJSON.getLong("epuserUid") != null) {
            params.put("epuserUid", reqParamJSON.getLong("epuserUid"));
        }

        return JsonKit.newJson("dayCount", baseMapper.selectTodayPayCount(params));
//
//        if ("today".equals(dateRange)) {
//            return JsonKit.newJson("dayCount", baseMapper.selectTodayPayCount(params));
//        }
//
//        return JsonKit.newJson("dayCount", baseMapper.selectPayDayCount(params));
    }

    /**
     * 订单页 -- 数据统计，订单创建总笔数和总金额
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map selectSumStats(JSONObject paramJSON, List<String> subAgentList) {
        // 解析日期
        MutablePair<Boolean, Boolean> mutablePair = parseQueryDate(paramJSON.getString("queryDateRange"));

        Map<String, Object> params = getParamsMap(paramJSON, mutablePair, subAgentList);
        Date[] queryDateRangeArray = DateKit.getQueryDateRange(paramJSON.getString("queryDateRange"));
        params.put("createdStart", queryDateRangeArray[0]);
        params.put("createdEnd", queryDateRangeArray[1]);

        return baseMapper.selectSumStats(params);
    }

    /**
     * 交易报表页 -- 数据统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map selectTotalByTransaction(JSONObject paramJSON, List<String> subAgentList) {
        return selectTotalByTransaction(paramJSON, subAgentList, true);
    }

    /**
     * 交易报表页 -- 数据统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map selectTotalByTransaction(JSONObject paramJSON, List<String> subAgentList, boolean containToday) {
        // 解析日期
        MutablePair<Boolean, Boolean> mutablePair = parseQueryDate(paramJSON.getString("queryDateRange"));

        Map<String, Object> params = getParamsMap(paramJSON, mutablePair, subAgentList);

        // 处理默认日期
        setDefaultDate(paramJSON, params);

        // 交易报表  统计  不包含今天的数据，直接返回
        if (!containToday) {
            return baseMapper.selectStats4Transaction(params);
        }

        // 支付订单、退款订单  统计，包含今天数据
        Map<String, Object> todayData = new HashMap<>();
        // 包含今天，查询今天数据
        if (mutablePair.left) {
            DateTime now = DateUtil.date();
            params.put("beginDate", DateUtil.beginOfDay(now));
            params.put("endDate", DateUtil.endOfDay(now));
            todayData = baseMapper.selectTodayStats4Transaction(params);
        }

        // 包含除今天外的其他日期
        if (mutablePair.right) {
            Map<String, Object> otherData = baseMapper.selectStats4Transaction(params);

            if (mutablePair.left) {
                // 包含今天，合并数据
                return addTotalStatsData(todayData, otherData);
            }

            return otherData;
        }

        return todayData;
    }

    /**
     * 交易报表
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Page<Map> selectTransactionStatsList(PayOrder payOrder, JSONObject paramJSON, List<String> agentSubList) {
        Page<Map> page = new Page<>();

        // 解析日期
        MutablePair<Boolean, Boolean> mutablePair = parseQueryDate(paramJSON.getString("queryDateRange"));

        Map<String, Object> params = getParamsMap(paramJSON, mutablePair, agentSubList);

        // 时间范围类型 日 月 年
        String queryDateType = paramJSON.getString("queryDateType");
        String dateFormat = "'%Y-%m-%d'";
        if ("month".equals(queryDateType)) {
            dateFormat = "'%Y-%m'";
        }else if ("year".equals(queryDateType)) {
            dateFormat = "'%Y'";
        }
        // 时间格式
        params.put("dateFormat", dateFormat);

        // 处理默认日期
        setDefaultDate(paramJSON, params);

        Long count = baseMapper.selectTransactionStatsCount(params);
        List<Map> resList = new ArrayList<>();
        if (count != 0) {
            resList = baseMapper.selectTransactionStatsList(params);
        }

        // 最终数据处理，需求来源：实收金额改为实际入账
        processFinalDatas(resList);

        page.setTotal(count);
        page.setRecords(resList);
        return page;
    }

    // 交易报表  设置默认时间（不包含今天），日报默认近30天，月报默认近6个月，年报默认一年
    private void setDefaultDate(JSONObject paramJSON, Map<String, Object> params) {

        // 时间为日报、月报、年报默认对应查30天数据、6个月、一年的数据
        if (StringUtils.isEmpty(paramJSON.getString("queryDateRange"))) {

            // 时间范围类型 日 月 年，day  month  year
            String queryDateType = paramJSON.getString("queryDateType");
            Date yesterday = DateUtil.yesterday();

            if ("day".equals(queryDateType)) {
                params.put("createdStart", DateUtil.format(DateUtil.offsetDay(yesterday, -29), DatePattern.NORM_DATE_PATTERN));
                params.put("createdEnd", DateUtil.format(yesterday, DatePattern.NORM_DATE_PATTERN));

            }else if ("month".equals(queryDateType)) {
                params.put("createdStart", DateUtil.format(DateUtil.offsetMonth(DateUtil.beginOfMonth(yesterday), -5), DatePattern.NORM_DATE_PATTERN));
                params.put("createdEnd", DateUtil.format(DateUtil.endOfMonth(yesterday), DatePattern.NORM_DATE_PATTERN));

            }else if ("year".equals(queryDateType)) {
                params.put("createdStart", DateUtil.format(DateUtil.beginOfYear(yesterday), DatePattern.NORM_DATE_PATTERN));
                params.put("createdEnd", DateUtil.format(DateUtil.endOfYear(yesterday), DatePattern.NORM_DATE_PATTERN));
            }
        }
    }


    /**
     * 查询参数map
     */
    public Map<String, Object> getParamsMap(JSONObject paramJSON, MutablePair<Boolean, Boolean> mutablePair, List<String> agentSubList) {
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
            }else {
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
        MutablePair<Boolean, String> sortInfo = getSortInfo(paramJSON);
        if (sortInfo == null) {
            paramsMap.put("orderType", "round DESC");
        }else {
            paramsMap.put("orderType", sortInfo.right + (sortInfo.left?" ASC":" DESC"));
        }

        if (StrUtil.isNotBlank(paramJSON.getString("mchNo"))) {
            paramsMap.put("mchNo", paramJSON.getString("mchNo"));
        }
        if (StrUtil.isNotBlank(paramJSON.getString("mchName"))) {
            paramsMap.put("mchName", paramJSON.getString("mchName"));
        }
        if (StrUtil.isNotBlank(paramJSON.getString("agentNo"))) {
            paramsMap.put("agentNo", paramJSON.getString("agentNo"));
        }
        if (StrUtil.isNotBlank(paramJSON.getString("agentName"))) {
            paramsMap.put("agentName", paramJSON.getString("agentName"));
        }
        if (StrUtil.isNotBlank(paramJSON.getString("isvNo"))) {
            paramsMap.put("isvNo", paramJSON.getString("isvNo"));
        }
        if (StrUtil.isNotBlank(paramJSON.getString("isvName"))) {
            paramsMap.put("isvName", paramJSON.getString("isvName"));
        }
        if (StrUtil.isNotBlank(paramJSON.getString("storeId"))) {
            paramsMap.put("storeId", paramJSON.getString("storeId"));
        }
        if (StrUtil.isNotBlank(paramJSON.getString("storeName"))) {
            paramsMap.put("storeName", paramJSON.getString("storeName"));
        }
        if (CollUtil.isNotEmpty(agentSubList)) {
            paramsMap.put("agentSubList", agentSubList);
        }
        if (StrUtil.isNotBlank(paramJSON.getString("storeIdList"))) {
            List<Long> storeIdList = JSONObject.parseObject(paramJSON.getString("storeIdList"), List.class);
            paramsMap.put("storeIdList", storeIdList);
        }

        if (paramJSON.getLong("epuserUid") != null) {
            paramsMap.put("epuserUid", paramJSON.getLong("epuserUid"));
        }

        return paramsMap;
    }

    /**
     * 获取排序字段 MutablePair<是否正序， 排序字段>
     */
    public MutablePair<Boolean, String> getSortInfo(JSONObject paramJSON) {

        String sortField = paramJSON.getString("sortField");
        String sortOrderFlag = paramJSON.getString("sortOrder");
        if(StringUtils.isAllEmpty(sortField, sortField)){
            return null;
        }

        return MutablePair.of("ascend".equalsIgnoreCase(sortOrderFlag), sortField);
    }

    /**
     * 解析日期，left: 是否包含今天  right: 是否包含除今天的其他日期
     */
    public MutablePair<Boolean, Boolean> parseQueryDate(String queryDateRange) {
        if (StringUtils.isBlank(queryDateRange)) {
            return MutablePair.of(true, true);
        }

        // 获取查询时间请求参数  [开始时间,  结束时间]
        Date[] queryDateRangeArray = DateKit.getQueryDateRange(queryDateRange);

        DateTime now = DateUtil.date(); // 当前时间

        // 开始时间超过今天，无意义
        if (DateUtil.compare(queryDateRangeArray[0], DateUtil.endOfDay(now)) > 0) {
            throw new BizException("开始时间不应超过今天");
        }
        // 结束时间超过今天，默认为今天结束时间
        if (DateUtil.compare(queryDateRangeArray[1], DateUtil.endOfDay(now)) > 0) {
            queryDateRangeArray[1] = DateUtil.endOfDay(now);
        }

        // 结束时间 >= 今天开始时间，日期中包含今天
        if (DateUtil.compare(queryDateRangeArray[1], DateUtil.beginOfDay(now)) >= 0) {

            // 今天开始时间 <= 开始时间 <= 今天结束时间，只包含今天
            if (DateUtil.compare(queryDateRangeArray[0], DateUtil.endOfDay(now)) <= 0 && DateUtil.compare(queryDateRangeArray[0], DateUtil.beginOfDay(now)) >= 0) {
                return MutablePair.of(true, false);
            }

            return MutablePair.of(true, true);
        }

        return MutablePair.of(false, true);
    }

    /**  处理最终返回数据 */
    public void processFinalDatas(List<Map> resList) {
        if (CollUtil.isEmpty(resList)) {
            return;
        }

        for (Map dataMap : resList) {
            // 实际入账金额 = 收款金额 - 手续费 - 退款金额 + 手续费回退金额
            dataMap.put("payAmount", ((BigDecimal) dataMap.get("payAmount")).subtract((BigDecimal) dataMap.get("refundAmount"))
                    .add(nullToZero(dataMap.get("refundFee"))));
        }
    }

    /**
     * 数据累加
     */
    public void addData(Map todayData, Map otherData) {
        todayData.put("allCount", new BigDecimal((long)todayData.get("allCount")).add((BigDecimal) otherData.get("allCount")));
        todayData.put("allAmount", ((BigDecimal) todayData.get("allAmount")).add((BigDecimal) otherData.get("allAmount")));
        todayData.put("fee", ((BigDecimal) todayData.get("fee")).add((BigDecimal) otherData.get("fee")));
        todayData.put("refundFee", nullToZero(todayData.get("refundFee")).add(nullToZero(otherData.get("refundFee"))));
        todayData.put("payCount", new BigDecimal((long)todayData.get("payCount")).add((BigDecimal) otherData.get("payCount")));
        todayData.put("payAmount", ((BigDecimal) todayData.get("payAmount")).add((BigDecimal) otherData.get("payAmount")));
        todayData.put("refundCount", new BigDecimal((long) todayData.get("refundCount")).add((BigDecimal) otherData.get("refundCount")));
        todayData.put("refundAmount", ((BigDecimal) todayData.get("refundAmount")).add((BigDecimal) otherData.get("refundAmount")));

        if (((BigDecimal) todayData.get("round")).compareTo(BigDecimal.ZERO) == 0) {
            todayData.put("round", otherData.get("round"));
        } else if (((BigDecimal) otherData.get("round")).compareTo(BigDecimal.ZERO) != 0) {
            // todayData.put("round", (((BigDecimal) todayData.get("round")).add((BigDecimal) otherData.get("round"))).divide(new BigDecimal("2"), 2, BigDecimal.ROUND_HALF_UP));

            todayData.put("round", (((BigDecimal) todayData.get("payCount"))).divide(((BigDecimal) todayData.get("allCount")), 4, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal("100")));
        }

        // 代理商佣金
        if (todayData.get("agentProfit") != null && otherData.get("agentProfit") != null) {
            todayData.put("agentProfit", ((BigDecimal) todayData.get("agentProfit")).add((BigDecimal) otherData.get("agentProfit")));
        }
    }

    /**
     * 统计总计  数据累加
     */
    public Map<String, Object> addTotalStatsData(Map<String, Object> todayData, Map<String, Object> otherData) {
        todayData.put("allCount", ((BigDecimal)todayData.get("allCount")).add((BigDecimal) otherData.get("allCount")));
        todayData.put("allAmount", ((BigDecimal) todayData.get("allAmount")).add((BigDecimal) otherData.get("allAmount")));
        todayData.put("fee", ((BigDecimal) todayData.get("fee")).add((BigDecimal) otherData.get("fee")));
        todayData.put("payCount", ((BigDecimal)todayData.get("payCount")).add((BigDecimal) otherData.get("payCount")));
        todayData.put("payAmount", ((BigDecimal) todayData.get("payAmount")).add((BigDecimal) otherData.get("payAmount")));
        todayData.put("refundCount", ((BigDecimal) todayData.get("refundCount")).add((BigDecimal) otherData.get("refundCount")));
        todayData.put("refundAmount", ((BigDecimal) todayData.get("refundAmount")).add((BigDecimal) otherData.get("refundAmount")));
        todayData.put("refundFeeAmount", (nullToZero(todayData.get("refundFeeAmount"))).add(nullToZero(todayData.get("refundFeeAmount"))));

        if (((BigDecimal) todayData.get("round")).compareTo(BigDecimal.ZERO) == 0) {
            todayData.put("round", otherData.get("round"));
        } else if (((BigDecimal) otherData.get("round")).compareTo(BigDecimal.ZERO) != 0) {
            // todayData.put("round", (((BigDecimal) todayData.get("round")).add((BigDecimal) otherData.get("round"))).divide(new BigDecimal("2"), 2, BigDecimal.ROUND_HALF_UP));

            todayData.put("round", (((BigDecimal) todayData.get("payCount"))).divide(((BigDecimal) todayData.get("allCount")), 4, BigDecimal.ROUND_HALF_UP).multiply(new BigDecimal("100")));
        }

        // 今日总订单金额 + 其他日期总订单金额，仅交易报表统计sql中包含此项，其他查询无此项
        BigDecimal todayAllPayAmount = BigDecimal.ZERO;
        BigDecimal otherDayAllPayAmount = BigDecimal.ZERO;
        if (null != todayData.get("allPayAmount")) {
            todayAllPayAmount = (BigDecimal) todayData.get("allPayAmount");
        }
        if (null != otherData.get("allPayAmount")) {
            otherDayAllPayAmount = (BigDecimal) otherData.get("allPayAmount");
        }
        todayData.put("allPayAmount", todayAllPayAmount.add(otherDayAllPayAmount));

        return todayData;
    }

    /**
     * 处理查询数据，null 返回0
     */
    private BigDecimal nullToZero(Object value) {
        if (null == value) {
            return BigDecimal.ZERO;
        }
        try {
            return (BigDecimal) value;
        }catch (Exception e) {
            return BigDecimal.ZERO;
        }
    }

}
