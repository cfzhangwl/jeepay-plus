package com.jeequan.jeepay.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.db.entity.SysUserConfig;
import com.jeequan.jeepay.service.mapper.SysUserConfigMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 用户配置表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2024-01-17
 */
@Service
public class SysUserConfigService extends ServiceImpl<SysUserConfigMapper, SysUserConfig> {

    public int saveOrUpdateConfig(SysUserConfig userConfig) {

        SysUserConfig dbConfig = this.getOne(
                SysUserConfig.gw().eq(SysUserConfig::getSysUserId, userConfig.getSysUserId())
                        .eq(SysUserConfig::getConfigKey, userConfig.getConfigKey())
                        .eq(SysUserConfig::getSysType, userConfig.getSysType())
        );

        int count;
        if(dbConfig != null) {
            count = baseMapper.update(userConfig,
                    new LambdaUpdateWrapper<SysUserConfig>()
                            .eq(SysUserConfig::getConfigKey, userConfig.getConfigKey())
                            .eq(SysUserConfig::getSysUserId, userConfig.getSysUserId())
                            .eq(SysUserConfig::getSysType, userConfig.getSysType())
            );
        }else {
            count = baseMapper.insert(userConfig);
        }

        return count;
    }


    // 查询用户配置的标签方式：  默认-多标签
    //configVal:SINGLE  SINGLE-单页面， MULTIPLE-多标签页
    //configKey:userPageUIConfigTabType
    //groupKey:userPageUIConfig
    public String queryUserPageUIConfigTabType(Long sysUserId, String sysType){

        SysUserConfig userConfig = this.getOne(
                SysUserConfig.gw()
                        .eq(SysUserConfig::getSysUserId, sysUserId)
                        .eq(SysUserConfig::getConfigKey, "userPageUIConfigTabType")
                        .eq(SysUserConfig::getSysType, sysType)
        );

        if(userConfig != null && StringUtils.isNotEmpty(userConfig.getConfigVal())){
            return userConfig.getConfigVal();
        }

        return "MULTIPLE";
    }



}
