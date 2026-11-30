/*
 * Copyright (c) 2021-2031, 河北计全科技有限公司 (https://www.jeequan.com & jeequan@126.com).
 * <p>
 * Licensed under the GNU LESSER GENERAL PUBLIC LICENSE 3.0;
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * <p>
 * http://www.gnu.org/licenses/lgpl.html
 * <p>
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.jeequan.jeepay.mch.ctrl.merchant;

import cn.hutool.core.codec.Base64;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.DBDefaultConfig;
import com.jeequan.jeepay.db.entity.MchConfig;
import com.jeequan.jeepay.db.entity.MchInfo;
import com.jeequan.jeepay.db.entity.SysUser;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.MchConfigService;
import com.jeequan.jeepay.service.impl.MchInfoService;
import com.jeequan.jeepay.service.impl.SysUserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商户配置管理类
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2021-06-16 09:15
 */
@RestController
@RequestMapping("/api/mchConfig")
public class MchConfigController extends CommonCtrl {

    @Autowired private MchConfigService mchConfigService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private SysUserService sysUserService;

    /**
     * @Author: zx
     * @Description: 查询商户配置
     * @Date: 9:59 2021/6/16
    */
    @GetMapping
    public ApiRes list() {

        String groupKey = getValString("groupKey");

        LambdaQueryWrapper<MchConfig> queryWrapper = MchConfig.gw()
                .eq(MchConfig::getMchNo, getCurrentMchNo())
                .eq(StringUtils.isNotBlank(groupKey), MchConfig::getGroupKey, groupKey);

        List<MchConfig> list = mchConfigService.list(queryWrapper);
        return ApiRes.ok(list);
    }

    /**
     * @Author: zx
     * @Description: 根据configKey查询商户配置
     * @Date: 9:59 2021/6/16
     */
    @GetMapping("/{configKey}")
    public ApiRes get(@PathVariable("configKey") String configKey) {

        MchConfig mchConfig = mchConfigService.getOne(MchConfig.gw().eq(MchConfig::getMchNo, getCurrentMchNo()).eq(MchConfig::getConfigKey, configKey));
        return ApiRes.ok(mchConfig);
    }

    /**
     * @Author: zx
     * @Description: 根据configKey更新商户配置信息
     * @Date: 10:11 2021/6/16
    */
    @PreAuthorize("hasAuthority('ENT_MCH_CONFIG_EDIT')")
    @MethodLog(remark = "更新商户配置")
    @PutMapping("/updateById/{configKey}")
    public ApiRes updateByConfigKey(@PathVariable("configKey") String configKey) {
        MchConfig mchConfig = getObject(MchConfig.class);
        mchConfig.setConfigKey(configKey);
        mchConfig.setMchNo(getCurrentMchNo());

        if (MchConfig.NOT_ALLOW_MCH_EDIT.contains(configKey)) {
            return ApiRes.fail(ApiCodeEnum.SYS_PERMISSION_ERROR);
        }

        int count = mchConfigService.saveOrUpdateConfig(mchConfig);
        if(count <= 0) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
        }
        return ApiRes.ok();
    }

    /**
     * @author: zx
     * @Description: 批量更新商户配置信息
     * @Date: 10:11 2021/6/16
     */
    @PreAuthorize("hasAuthority('ENT_MCH_CONFIG_EDIT')")
    @MethodLog(remark = "批量更新商户配置信息")
    @PutMapping("/{groupKey}")
    public ApiRes updateBatch(@PathVariable("groupKey") String groupKey) {

        String params = getValStringRequired("configData");

        List<MchConfig> mchConfigList = JSONArray.parseArray(params, MchConfig.class);

        mchConfigList.removeIf(mchConfig -> MchConfig.NOT_ALLOW_MCH_EDIT.contains(mchConfig.getConfigKey()));

        int update = mchConfigService.updateBatch(mchConfigList, getCurrentMchNo(), groupKey);
        if(update <= 0) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
        }

        return ApiRes.ok();
    }


    @MethodLog(remark = "更改商户级别")
    @PutMapping("/mchLevel")
    public ApiRes updateMchLevel() {

        String mchLevel = getValStringRequired("mchLevel");

        MchInfo mchInfo = new MchInfo();
        mchInfo.setMchNo(getCurrentMchNo());
        mchInfo.setMchLevel(mchLevel);

        mchInfoService.updateById(mchInfo);
        return ApiRes.ok();
    }

    @MethodLog(remark = "更改支付密码")
    @PreAuthorize("hasAuthority('ENT_MODIFY_PAYPWD')")
    @PutMapping("/mchSipw")
    public ApiRes updateMchSipw() {

        String confirmPwd = Base64.decodeStr(getValStringRequired("confirmPwd"));
        String originalPwd = null;

        // 设置了旧密码
        if(sysUserService.hasSipwValidate(getCurrentUser().getSysUserId())){

            originalPwd = getValString("originalPwd");
            if(StringUtils.isEmpty(originalPwd)){
                throw new BizException("请输入旧密码");
            }
            originalPwd = Base64.decodeStr(originalPwd);
        }

        sysUserService.updateUserSipw(getCurrentUser().getSysUserId(), confirmPwd, originalPwd);
        return ApiRes.ok();
    }

    @MethodLog(remark = "重置支付密码")
    @PutMapping("/restUserSipw")
    public ApiRes restUserSipw() {

        Long userId = getValLongRequired("userId");

        // 重置支付密码
        SysUser sysUser = new SysUser();
        sysUser.setSipw("");
        sysUserService.update(sysUser, SysUser.gw().eq(SysUser::getSysUserId, userId).eq(com.jeequan.jeepay.core.entity.SysUser::getBelongInfoId, getCurrentMchNo()));
        return ApiRes.ok();
    }



    /** 是否设置了支付密码 **/
    @GetMapping("/hasSipwValidate")
    public ApiRes hasSipwValidate() {
        return ApiRes.ok(sysUserService.hasSipwValidate(getCurrentUser().getSysUserId()));
    }

    /** 验证支付密码是否正确 **/
    @PostMapping("/mchSipwValidate")
    public ApiRes mchSipwValidate() {
        return ApiRes.ok(sysUserService.userSipwValidate(getCurrentUser().getSysUserId(), getValStringRequired("originalPwd"), false));
    }

    /** 会员最大储值余额 **/
    @GetMapping("/mbrMaxBalance")
    public ApiRes getMbrMaxBalance() {

        MchConfig mbrMaxBalanceConfig = mchConfigService.getByMchNoAndConfigKey(getCurrentMchNo(), MchConfig.SELF_MEMBER_MAX_BALANCE);
        if (mbrMaxBalanceConfig != null && StringUtils.isNotBlank(mbrMaxBalanceConfig.getConfigVal()) && !MchConfig.NO.equals(mbrMaxBalanceConfig.getConfigVal())) {
            return ApiRes.ok(mbrMaxBalanceConfig.getConfigVal());
        }

        DBDefaultConfig defaultConfig = sysConfigService.getDBDefaultConfig();
        if (defaultConfig != null && defaultConfig.getMchMbrMaxBalance() != null && defaultConfig.getMchMbrMaxBalance() != 0L) {
            return ApiRes.ok(defaultConfig.getMchMbrMaxBalance());
        }

        return ApiRes.ok(CS.NO);
    }


}
