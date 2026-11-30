package com.jeequan.jeepay.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jeequan.jeepay.db.entity.StatsPayWay;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 支付方式数据统计表 Mapper 接口
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-12-20
 */
public interface StatsPayWayMapper extends BaseMapper<StatsPayWay> {

    List<StatsPayWay> selectPayWayStats(@Param("param") Map<String, Object> params);

    List<Map> payTypeCount(@Param("param") Map<String, Object> param);

    // 支付方式
    Long selectTodayTradeStatsCount(@Param("param") Map<String, Object> params);

    List<Map> selectTodayTradeStatsList(@Param("param") Map<String, Object> params);

    List<Map> selectStatsList(@Param("param") Map<String, Object> params);

    Map<String, Object> selectTodayStats4WayCode(@Param("param") Map<String, Object> params);

    Map<String, Object> selectStats4WayCode(@Param("param") Map<String, Object> params);

    // 支付方式类型
    Long selectWayCodeTypeTodayTradeStatsCount(@Param("param") Map<String, Object> params);

    List<Map> selectWayCodeTypeTodayTradeStatsList(@Param("param") Map<String, Object> params);

    List<Map> selectWayCodeTypeStatsList(@Param("param") Map<String, Object> params);

    Map<String, Object> selectTodayStats4WayCodeType(@Param("param") Map<String, Object> params);

    Map<String, Object> selectStats4WayCodeType(@Param("param") Map<String, Object> params);

}
