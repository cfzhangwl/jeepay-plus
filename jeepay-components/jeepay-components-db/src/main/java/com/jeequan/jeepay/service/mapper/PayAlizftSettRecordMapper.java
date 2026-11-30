package com.jeequan.jeepay.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jeequan.jeepay.db.entity.PayAlizftSettRecord;

import java.util.Map;

/**
 * <p>
 * 直付通二级商户结算记录表 Mapper 接口
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-12-06
 */
public interface PayAlizftSettRecordMapper extends BaseMapper<PayAlizftSettRecord> {

    int updateWait2StatusAndCountAndMsg(Map paramsMap);
}
