package com.jeequan.jeepay.service.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jeequan.jeepay.db.entity.MemberRechargeRecord;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * <p>
 * 会员充值记录表 Mapper 接口
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2023-04-12
 */
public interface MemberRechargeRecordMapper extends BaseMapper<MemberRechargeRecord> {

    Map count(@Param("ew") Wrapper<MemberRechargeRecord> wrapper);
}
