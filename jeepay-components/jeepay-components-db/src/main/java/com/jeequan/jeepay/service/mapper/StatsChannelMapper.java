package com.jeequan.jeepay.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jeequan.jeepay.db.entity.StatsChannel;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 通道数据统计表 Mapper 接口
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-12-20
 */
public interface StatsChannelMapper extends BaseMapper<StatsChannel> {

    List<StatsChannel> selectChannelStats(@Param("param") Map<String, Object> params);

    Long selectTodayTradeStatsCount(@Param("param") Map<String, Object> params);

    List<Map> selectTodayTradeStatsList(@Param("param") Map<String, Object> params);

    List<Map> selectStatsList(@Param("param") Map<String, Object> params);

    Map<String, Object> selectTodayStats4Channel(@Param("param") Map<String, Object> params);

    Map<String, Object> selectStats4Channel(@Param("param") Map<String, Object> params);
}
