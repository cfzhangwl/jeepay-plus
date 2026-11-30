package com.jeequan.jeepay.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jeequan.jeepay.db.entity.CheckChannelBill;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * <p>
 * 渠道对账单表 Mapper 接口
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-09-09
 */
public interface CheckChannelBillMapper extends BaseMapper<CheckChannelBill> {

    Map channelBillCount(@Param("param") Map param);
}
