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
package com.jeequan.jeepay.pay.task;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.thread.ThreadUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeequan.jeepay.components.mq.model.ResetIsvMchAppInfoConfigMQ;
import com.jeequan.jeepay.components.mq.vender.IMQSender;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.interfaces.paychannel.IDgApplymentApiService;
import com.jeequan.jeepay.core.interfaces.paychannel.IIsvmchApplymentService;
import com.jeequan.jeepay.core.interfaces.paychannel.ISxypayApplymentApiService;
import com.jeequan.jeepay.core.model.applyment.AutoConfigMchAppPayInfoResult;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.MchApplyment;
import com.jeequan.jeepay.service.impl.MchApplymentService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Date;

/**
* 商户进件查询定时任务
*
* @author zx
* @site https://www.jeequan.com
* @date 2022/2/14 10:47
*/
@Slf4j
@Component
public class MchApplymentQueryStateTask {

    private static final int QUERY_PAGE_SIZE = 100; //每次查询数量

    @Autowired private MchApplymentService mchApplymentService;
    @Autowired private IMQSender mqSender;

    @XxlJob("mchApplymentQueryStateTaskHandler")
    public void start() {

        // 当前时间 减去7天
        Date offsetDate = DateUtil.offsetDay(new Date(), -7);

        //查询条件： （审核中、待验证、待签约）& 查询7天内的申请单
        LambdaQueryWrapper<MchApplyment> lambdaQueryWrapper = MchApplyment.gw()
                .in(MchApplyment::getState, Arrays.asList(MchApplyment.STATE_AUDITING, MchApplyment.STATE_WAIT_VERIFY, MchApplyment.STATE_WAIT_SIGN))
                .ge(MchApplyment::getCreatedAt, offsetDate);

        int currentPageIndex = 1; //当前页码
        while(true){

            try {
                IPage<MchApplyment> applyMentIPage = mchApplymentService.page(new Page(currentPageIndex, QUERY_PAGE_SIZE), lambdaQueryWrapper);

                if(applyMentIPage == null || applyMentIPage.getRecords().isEmpty()){ //本次查询无结果, 不再继续查询;
                    break;
                }

                for(MchApplyment mchApplyment: applyMentIPage.getRecords()){
                    this.queryApplyState(mchApplyment);
                }

                //已经到达页码最大量，无需再次查询
                if(applyMentIPage.getPages() <= currentPageIndex){
                    break;
                }
                currentPageIndex++;


            } catch (Exception e) { //出现异常，直接退出，避免死循环。
                log.error("error", e);
                break;
            }

        }
    }



    /** 进件状态查询 **/
    public void queryApplyState(MchApplyment mchApplyment) {

        try {

            IIsvmchApplymentService isvmchApplymentService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(mchApplyment.getIfCode()) + "MchApplymentService", IIsvmchApplymentService.class);
            if (isvmchApplymentService == null) {
                return;
            }

            // 调起进件查询接口
            com.jeequan.jeepay.core.entity.MchApplyment applymentResult = isvmchApplymentService.query(mchApplyment);

            MchApplyment updateRecord = new MchApplyment();
            BeanUtils.copyProperties(applymentResult, updateRecord);

            // 当状态发生了变化时
            if(!mchApplyment.getState().equals(updateRecord.getState())){

                // 更新数据
                updateRecord.setApplyId(mchApplyment.getApplyId());
                updateRecord.setLastApplyAt(new Date());
                mchApplymentService.updateById(updateRecord);

                // 自动配置商户应用参数，进件成功 && 自动配置应用不为空
                if (updateRecord.getState() == MchApplyment.STATE_SUCCESS && StringUtils.isNotBlank(mchApplyment.getAutoConfigMchAppId())) {
                    AutoConfigMchAppPayInfoResult result = mchApplymentService.autoConfigMchAppPayInfo(mchApplyment.getApplyId(), null, false);

                    // 参数配置成功，mq更新参数
                    if (result.getParamsState() == CS.YES) {
                        mqSender.send(ResetIsvMchAppInfoConfigMQ.build(ResetIsvMchAppInfoConfigMQ.RESET_TYPE_MCH_APP, null, result.getMchNo(), result.getAppId()));
                    }

                    // 斗拱渠道执行支付宝、微信实名认证
                    String applyIfCode = JeepayKit.getIfCodeOrigin(mchApplyment.getIfCode());
                    if (CS.IF_CODE.DGPAY.equals(applyIfCode)) {
                        IDgApplymentApiService dgApplymentApiService = SpringBeansUtil.getBean(applyIfCode + "ApplymentApiService", IDgApplymentApiService.class);
                        if (dgApplymentApiService != null) {
                            // 异步调用实名认证
                            ThreadUtil.execAsync(() -> {
                                // 支付宝实名认证
                                dgApplymentApiService.alipayRealName(mchApplyment);
                                // 微信实名认证
                                dgApplymentApiService.wechatRealName(mchApplyment);
                            });
                        }
                    }
                    // 首信易渠道执行支付宝、微信实名认证
                    else if (CS.IF_CODE.SXYPAY.equals(applyIfCode)) {
                        ISxypayApplymentApiService apiService = SpringBeansUtil.getBean(applyIfCode + "ApplymentApiService", ISxypayApplymentApiService.class);
                        if (apiService != null) {
                            // 异步调用实名认证
                            ThreadUtil.execAsync(() -> {
                                // 支付宝&微信实名认证
                                apiService.signRequestAll(mchApplyment);
                            });
                        }
                    }
                }

            }

        } catch (Exception e) {  //继续下一次迭代查询
            log.error("{}进件状态查询error applyId={}", mchApplyment.getIfCode(), mchApplyment.getApplyId(), e);
        }

    }


}
