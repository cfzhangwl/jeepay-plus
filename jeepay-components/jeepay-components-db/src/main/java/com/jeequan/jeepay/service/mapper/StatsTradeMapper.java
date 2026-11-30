package com.jeequan.jeepay.service.mapper;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jeequan.jeepay.db.entity.StatsTrade;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 交易数据统计表 Mapper 接口
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-12-20
 */
public interface StatsTradeMapper extends BaseMapper<StatsTrade> {

    List<StatsTrade> selectTradeStats(@Param("param") Map<String, Object> param);

    // 门店
    Long selectStoreTradeStatsCount(@Param("param") Map<String, Object> params);

    List<Map> selectStoreTodayTradeStatsList(@Param("param") Map<String, Object> params);

    List<Map> selectStoreStatsList(@Param("param") Map<String, Object> params);

    Map<String, Object> selectTodayStats4Store(@Param("param") Map<String, Object> params);

    Map<String, Object> selectStats4Store(@Param("param") Map<String, Object> params);

    // 商户
    Long selectMchTodayTradeStatsCount(@Param("param") Map<String, Object> params);

    List<Map> selectMchTodayTradeStatsList(@Param("param") Map<String, Object> params);

    List<Map> selectMchStatsList(@Param("param") Map<String, Object> params);

    Map<String, Object> selectTodayStats4Mch(@Param("param") Map<String, Object> params);

    Map<String, Object> selectStats4Mch(@Param("param") Map<String, Object> params);

    // 代理商
    Long selectAgentTradeStatsCount(@Param("param") Map<String, Object> params);

    List<Map> selectAgentTodayTradeStatsList(@Param("param") Map<String, Object> params);

    List<Map> selectAgentStatsList(@Param("param") Map<String, Object> params);

    Map<String, Object> selectTodayStats4Agent(@Param("param") Map<String, Object> params);

    Map<String, Object> selectStats4Agent(@Param("param") Map<String, Object> params);

    // 服务商
    Long selectIsvTradeStatsCount(@Param("param") Map<String, Object> params);

    List<Map> selectIsvTodayTradeStatsList(@Param("param") Map<String, Object> params);

    List<Map> selectIsvStatsList(@Param("param") Map<String, Object> params);

    Map<String, Object> selectTodayStats4Isv(@Param("param") Map<String, Object> params);

    Map<String, Object> selectStats4Isv(@Param("param") Map<String, Object> params);

    // 日交易统计
    JSONObject selectTodayPayCount(@Param("param") Map<String, Object> params);

    JSONObject selectPayDayCount(@Param("param") Map<String, Object> params);

    // 趋势图
    List<Map> selectOrderCount(@Param("param") Map<String, Object> paramMap);

    // 交易报表
    Long selectTransactionStatsCount(@Param("param") Map<String, Object> params);

    List<Map> selectTransactionStatsList(@Param("param") Map<String, Object> paramMap);

    Map<String, Object> selectTodayStats4Transaction(@Param("param") Map<String, Object> params);

    Map<String, Object> selectStats4Transaction(@Param("param") Map<String, Object> params);

    Map selectSumStats(@Param("param") Map<String, Object> params );
}
