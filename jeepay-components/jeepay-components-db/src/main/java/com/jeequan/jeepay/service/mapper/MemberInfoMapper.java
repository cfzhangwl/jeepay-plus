package com.jeequan.jeepay.service.mapper;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.jeequan.jeepay.db.entity.MemberInfo;
import org.apache.ibatis.annotations.Param;

import java.util.Map;

/**
 * <p>
 * 会员信息表 Mapper 接口
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2023-04-12
 */
public interface MemberInfoMapper extends BaseMapper<MemberInfo> {

    Map count(@Param("ew") Wrapper<MemberInfo> wrapper);

    Long selectTotalBalance(@Param("ew") Wrapper<MemberInfo> wrapper);

}
