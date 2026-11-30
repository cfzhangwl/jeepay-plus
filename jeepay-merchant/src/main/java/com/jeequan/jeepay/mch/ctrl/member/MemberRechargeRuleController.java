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
package com.jeequan.jeepay.mch.ctrl.member;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.MemberRechargeRule;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.MchConfigService;
import com.jeequan.jeepay.service.impl.MemberRechargeRuleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

/**
 * 会员充值规则管理
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2023/4/13 17:22
 */
@RestController
@RequestMapping("/api/member/rechargeRule")
public class MemberRechargeRuleController extends CommonCtrl {

    @Autowired private MemberRechargeRuleService memberRechargeRuleService;
    @Autowired private MchConfigService mchConfigService;

    /**
     * @author: xiaoyu
     * @date: 2023/4/13 17:24
     * @describe: 会员充值规则列表
     */
    @PreAuthorize("hasAuthority('ENT_MEMBER_RECHARGE_LIST')")
    @GetMapping
    public ApiRes list() {
        MemberRechargeRule rechargeRule = getObject(MemberRechargeRule.class);

        LambdaQueryWrapper<MemberRechargeRule> wrapper = MemberRechargeRule.gw();
        // 商户号
        wrapper.eq(MemberRechargeRule::getMchNo, getCurrentMchNo());
        // 充值ID
        wrapper.eq(rechargeRule.getRuleId() != null, MemberRechargeRule::getRuleId, rechargeRule.getRuleId());
        // 充值金额
        wrapper.eq(rechargeRule.getRechargeAmount() != null, MemberRechargeRule::getRechargeAmount, rechargeRule.getRechargeAmount());
        // 会员状态
        wrapper.eq(rechargeRule.getState() != null, MemberRechargeRule::getState, rechargeRule.getState());

        // 时间范围条件
        Date[] dateRange = rechargeRule.buildQueryDateRange();
        if (dateRange[0] != null) {
            wrapper.ge(MemberRechargeRule::getCreatedAt, dateRange[0]);
        }
        if (dateRange[1] != null) {
            wrapper.le(MemberRechargeRule::getCreatedAt, dateRange[1]);
        }
        wrapper.orderByAsc(MemberRechargeRule::getSort);
        wrapper.orderByDesc(MemberRechargeRule::getCreatedAt);

        IPage page = memberRechargeRuleService.page(getIPage(true), wrapper);
        return ApiRes.page(page);
    }

    /**
     * @author: xiaoyu
     * @date: 2023/4/13 19:09
     * @describe: 新增会员充值规则
     */
    @PreAuthorize("hasAuthority('ENT_MEMBER_RECHARGE_ADD')")
    @MethodLog(remark = "新增会员充值规则")
    @PostMapping
    public ApiRes add() {
        // 充值金额
        Long rechargeAmount = getRequiredAmountL("rechargeAmount");
        // 赠送金额
        Long giveAmount = getAmountL("giveAmount");
        MemberRechargeRule rechargeRule = getObject(MemberRechargeRule.class);
        // 商户号
        rechargeRule.setMchNo(getCurrentMchNo());
        // 充值金额
        rechargeRule.setRechargeAmount(rechargeAmount);
        // 赠送金额
        rechargeRule.setGiveAmount(giveAmount);

        boolean result = memberRechargeRuleService.save(rechargeRule);
        if (!result) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_CREATE);
        }
        return ApiRes.ok();
    }

    /**
     * @author: xiaoyu
     * @date: 2023/4/13 17:49
     * @describe: 会员充值规则信息
     */
    @PreAuthorize("hasAnyAuthority('ENT_MEMBER_RECHARGE_VIEW', 'ENT_MEMBER_RECHARGE_EDIT')")
    @GetMapping("/{ruleId}")
    public ApiRes detail(@PathVariable("ruleId") String ruleId) {

        MemberRechargeRule rechargeRule = memberRechargeRuleService.getById(ruleId);

        if (rechargeRule == null || !rechargeRule.getMchNo().equals(getCurrentMchNo())) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }

        return ApiRes.ok(rechargeRule);
    }

   /**
    * @author: xiaoyu
    * @date: 2023/4/13 17:51
    * @describe: 更新会员充值规则
    */
    @PreAuthorize("hasAuthority('ENT_MEMBER_RECHARGE_EDIT')")
    @MethodLog(remark = "更新会员充值规则")
    @PutMapping("/{ruleId}")
    public ApiRes update(@PathVariable("ruleId") String ruleId) {
        // 校验当前会员信息
        MemberRechargeRule dbRechargeRule = memberRechargeRuleService.getById(ruleId);
        if (dbRechargeRule == null) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }
        // 充值金额
        Long rechargeAmount = getRequiredAmountL("rechargeAmount");
        // 赠送金额
        Long giveAmount = getAmountL("giveAmount");

        MemberRechargeRule rechargeRule = getObject(MemberRechargeRule.class);
        rechargeRule.setMchNo(null);
        // 充值金额
        rechargeRule.setRechargeAmount(rechargeAmount);
        // 赠送金额
        rechargeRule.setGiveAmount(giveAmount);

        if (!dbRechargeRule.getMchNo().equals(getCurrentMchNo())) {
            return ApiRes.fail(ApiCodeEnum.SYS_PERMISSION_ERROR);
        }

        // 更新信息
        boolean result = memberRechargeRuleService.updateById(rechargeRule);
        if (!result) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_UPDATE);
        }

        return ApiRes.ok();
    }

    /**
     * @author: xiaoyu
     * @date: 2023/4/13 17:58
     * @describe: 删除会员充值规则
     */
    @PreAuthorize("hasAuthority('ENT_MEMBER_RECHARGE_DELETE')")
    @MethodLog(remark = "删除会员充值规则")
    @DeleteMapping("/{ruleId}")
    public ApiRes delete(@PathVariable("ruleId") String ruleId) {
        MemberRechargeRule rechargeRule = memberRechargeRuleService.getById(ruleId);

        if (rechargeRule == null) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }

        if (!rechargeRule.getMchNo().equals(getCurrentMchNo())) {
            throw new BizException("无权操作！");
        }
        memberRechargeRuleService.removeById(ruleId);
        return ApiRes.ok();
    }

}
