package com.jeequan.jeepay.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.db.entity.SysDict;
import com.jeequan.jeepay.service.mapper.SysDictMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * <p>
 * 系统字典表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2023-11-30
 */
@Service
public class SysDictService extends ServiceImpl<SysDictMapper, SysDict> {

    @Transactional
    public void updateDict(SysDict sysDict) {

        SysDict dbRecord = getById(sysDict.getDictId());
        // 修改字典类型，同时更新子数据的类型
        if (StringUtils.isNotBlank(sysDict.getDictType()) && !dbRecord.getDictType().equals(sysDict.getDictType())) {

            LambdaUpdateWrapper<SysDict> updateWrapper = new LambdaUpdateWrapper<>();
            updateWrapper.set(SysDict::getDictType, sysDict.getDictType());
            updateWrapper.eq(SysDict::getDictType, dbRecord.getDictType());

            boolean result = update(updateWrapper);
            if (!result) {
                throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
            }
        }

        boolean result = this.updateById(sysDict);
        if (!result) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
        }

    }

    @Transactional
    public void removeDict(String recordId) {

        SysDict sysDict = this.getById(recordId);
        if (sysDict == null) {
            return;
        }

        boolean result = this.removeById(recordId);
        if (!result) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_DELETE);
        }

        // 删除字典类型时，同时删除下属字典值
        if (StringUtils.isBlank(sysDict.getDictValue())) {
            remove(SysDict.gw().eq(SysDict::getDictType, sysDict.getDictType()));
        }

    }


}
