package com.jeequan.jeepay.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jeequan.jeepay.db.entity.CheckBatch;

/**
 * <p>
 * 对账批次表 Mapper 接口
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-09-09
 */
public interface CheckBatchMapper extends BaseMapper<CheckBatch> {

    void updateUnHandleCountAndState(CheckBatch checkBatch);
}
