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
package com.jeequan.jeepay.mgr.ctrl.merchant;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.components.mq.model.ResetIsvMchAppInfoConfigMQ;
import com.jeequan.jeepay.components.mq.vender.IMQSender;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.MchApp;
import com.jeequan.jeepay.db.entity.MchInfo;
import com.jeequan.jeepay.mgr.config.SystemYmlConfig;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.MchAppService;
import com.jeequan.jeepay.service.impl.MchInfoService;
import com.jeequan.jeepay.service.impl.SysUserAuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 商户应用管理类
 *
 * @author zhuxiao
 * @site https://www.jeequan.com
 * @date 2021-06-16 09:15
 */
@RestController
@RequestMapping("/api/mchApps")
public class MchAppController extends CommonCtrl {

    @Autowired private MchInfoService mchInfoService;
    @Autowired private MchAppService mchAppService;
    @Autowired private SystemYmlConfig systemYmlConfig;
    @Autowired private SysUserAuthService sysUserAuthService;
    @Autowired private IMQSender mqSender;

    /**
     * @Author: ZhuXiao
     * @Description: 应用列表
     * @Date: 9:59 2021/6/16
    */
    @PreAuthorize("hasAuthority('ENT_MCH_APP_LIST')")
    @GetMapping
    public ApiRes list() {
        MchApp mchApp = getObject(MchApp.class);

        // 扩展员仅查询自己的数据
        if(getCurrentUser().isEpUser()){
            mchApp.addExt("queryEpUserMchList", getCurrentUser().getSysUserId());
        }

        IPage<MchApp> pages = mchAppService.selectPage(getIPage(true), mchApp);

        Map<String, Byte> mchTypeMap = new HashMap<>();
        pages.getRecords().stream().forEach(r-> mchTypeMap.put(r.getMchNo(), null));

        if(!mchTypeMap.isEmpty()){
            mchInfoService.list(MchInfo.gw().select(MchInfo::getMchNo, MchInfo::getType).in(MchInfo::getMchNo, mchTypeMap.keySet())).stream().forEach(r -> {
                mchTypeMap.put(r.getMchNo(), r.getType());
            });
        }

        pages.getRecords().stream().forEach(r-> r.addExt("mchType", mchTypeMap.get(r.getMchNo())));

        return ApiRes.ok(pages);
    }

    /**
     * @Author: ZhuXiao
     * @Description: 新建应用
     * @Date: 10:05 2021/6/16
    */
    @PreAuthorize("hasAuthority('ENT_MCH_APP_ADD')")
    @MethodLog(remark = "新建应用")
    @PostMapping
    public ApiRes add() {
        MchApp mchApp = getObject(MchApp.class);
        mchApp.setAppId(IdUtil.objectId());
        MchInfo mchInfo = mchInfoService.getById(mchApp.getMchNo());
        if(mchInfo == null) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }
        mchApp.setAgentNo(mchInfo.getAgentNo());
        mchApp.setTopAgentNo(mchInfo.getTopAgentNo());
        mchApp.setIsvNo(mchInfo.getIsvNo());

        // 如果当前为默认
        if (mchApp.getDefaultFlag() == CS.YES) {
            mchAppService.update(new LambdaUpdateWrapper<MchApp>()
                    .set(MchApp::getDefaultFlag, CS.NO)
                    .eq(MchApp::getMchNo, mchApp.getMchNo())
            );
        }

        boolean result = mchAppService.save(mchApp);
        if (!result) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
        }
        return ApiRes.ok();
    }

    /**
     * @Author: ZhuXiao
     * @Description: 应用详情
     * @Date: 10:13 2021/6/16
     */
    @PreAuthorize("hasAnyAuthority('ENT_MCH_APP_VIEW', 'ENT_MCH_APP_EDIT')")
    @GetMapping("/{appId}")
    public ApiRes detail(@PathVariable("appId") String appId) {
        MchApp mchApp = mchAppService.selectById(appId);
        if (mchApp == null) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }
        return ApiRes.ok(mchApp);
    }

    /**
     * @Author: ZhuXiao
     * @Description: 更新应用信息
     * @Date: 10:11 2021/6/16
    */
    @PreAuthorize("hasAuthority('ENT_MCH_APP_EDIT')")
    @MethodLog(remark = "更新应用信息")
    @PutMapping("/{appId}")
    public ApiRes update(@PathVariable("appId") String appId) {
        MchApp mchApp = getObject(MchApp.class);
        mchApp.setAppId(appId);

        MchApp dbMchApp = mchAppService.getById(appId);
        if (!dbMchApp.getDefaultFlag().equals(mchApp.getDefaultFlag())) {
            // 如果修改当前为默认
            if (mchApp.getDefaultFlag() == CS.YES) {
                mchAppService.update(new LambdaUpdateWrapper<MchApp>()
                        .set(MchApp::getDefaultFlag, CS.NO)
                        .eq(MchApp::getMchNo, dbMchApp.getMchNo())
                );
            }else {
                throw new BizException("应用不可修改为非默认！");
            }
        }

        boolean result = mchAppService.updateById(mchApp);
        if (!result) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
        }
        // 推送修改应用消息
        mqSender.send(ResetIsvMchAppInfoConfigMQ.build(ResetIsvMchAppInfoConfigMQ.RESET_TYPE_MCH_APP, null, mchApp.getMchNo(), appId));
        return ApiRes.ok();
    }

    /**
     * @Author: ZhuXiao
     * @Description: 删除应用
     * @Date: 10:14 2021/6/16
     */
    @PreAuthorize("hasAuthority('ENT_MCH_APP_DEL')")
    @MethodLog(remark = "删除应用")
    @DeleteMapping("/{appId}")
    public ApiRes delete(@PathVariable("appId") String appId) {

        MchApp mchApp = mchAppService.getById(appId);
        mchAppService.removeByAppId(appId);

        // 推送mq到目前节点进行更新数据
        mqSender.send(ResetIsvMchAppInfoConfigMQ.build(ResetIsvMchAppInfoConfigMQ.RESET_TYPE_MCH_APP, null, mchApp.getMchNo(), appId));
        return ApiRes.ok();
    }


    /** 功能描述: 查询系统公钥 */
    @PreAuthorize("hasAnyAuthority('ENT_MCH_APP_ADD', 'ENT_MCH_APP_EDIT')")
    @GetMapping("/sysRSA2PublicKey")
    public ApiRes sysRSA2PublicKey() {
        return ApiRes.ok(systemYmlConfig.getSysRSA2PublicKey());
    }

    /**
     * @author: xiaoyu
     * @date: 2022/8/30 14:54
     * @describe: 查看应用私钥
     */
    @PreAuthorize("hasAuthority('ENT_MCH_APP_SIGN')")
    @PostMapping("/secret")
    public ApiRes viewSecret() {
        // 应用ID
        String appId = getValStringRequired("appId");
        // 商户号
        String mchNo = getValStringRequired("mchNo");
        // 验证超管密码
        String userPassword = Base64.decodeStr(getValStringRequired("userPassword"));

        //验证当前密码是否正确
        if(!sysUserAuthService.validateUserPwd(getCurrentUser().getSysUserId(), userPassword)){
            throw new BizException("密码验证失败！");
        }

        MchApp mchApp = mchAppService.getOneByMch(mchNo, appId);

        if (mchApp == null) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }

        return ApiRes.ok(mchApp.getAppSecret());
    }

}
