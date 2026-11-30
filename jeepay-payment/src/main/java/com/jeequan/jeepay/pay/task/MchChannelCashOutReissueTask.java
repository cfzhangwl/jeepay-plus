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
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.paychannel.IChannelAccountService;
import com.jeequan.jeepay.core.interfaces.paychannel.IDivisionService;
import com.jeequan.jeepay.core.model.cashout.CashoutRetMsg;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.ChannelAccountCashoutRecord;
import com.jeequan.jeepay.service.impl.ChannelAccountCashoutRecordService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/*
* 提现补单定时任务
*
* @author zx
* @site https://www.jeequan.com
* @date 2021/6/8 17:47
*/
@Slf4j
@Component
public class MchChannelCashOutReissueTask {

    private static final int QUERY_PAGE_SIZE = 100; //每次查询数量

    @Autowired private ChannelAccountCashoutRecordService channelAccountCashoutRecordService;
    @Autowired private IConfigContextQueryService configContextQueryService;

    @XxlJob("mchChannelCashOutReissueTaskHandler")
    public void start() {
        log.info("\n处理提现补单定时任务 开始");

        //当前时间 减去1天。
        Date offsetDate = DateUtil.offsetDay(new Date(), -1);

        // 查询条件： 提现中的订单  &&  一天内的
        LambdaQueryWrapper<ChannelAccountCashoutRecord> lambdaQueryWrapper = ChannelAccountCashoutRecord.gw()
                .eq(ChannelAccountCashoutRecord::getState, ChannelAccountCashoutRecord.CASHOUT_STATE_ING)
                .ge(ChannelAccountCashoutRecord::getCreatedAt, offsetDate);

        int currentPageIndex = 1; //当前页码
        while(true){

            try {
                IPage<ChannelAccountCashoutRecord> payOrderIPage = channelAccountCashoutRecordService.page(new Page(currentPageIndex, QUERY_PAGE_SIZE), lambdaQueryWrapper);
                if(payOrderIPage == null || payOrderIPage.getRecords().isEmpty()){ //本次查询无结果, 不再继续查询;
                    break;
                }
                currentPageIndex++;

                for(ChannelAccountCashoutRecord cashoutRecord: payOrderIPage.getRecords()){
                    if (StringUtils.isNotBlank(cashoutRecord.getPageLocation()) && cashoutRecord.getPageLocation().equals(ChannelAccountCashoutRecord.PAGE_LOCATION_DIVISION)) {
                        // 处理分账接收方的提现记录
                        queryDivisionCashoutResult(cashoutRecord);
                    } else {
                        queryCashoutResult(cashoutRecord);
                    }
                }

                //已经到达页码最大量，无需再次查询
                if(payOrderIPage.getPages() < currentPageIndex){
                    break;
                }
            } catch (Exception e) { //出现异常，直接退出，避免死循环。
                log.error("error", e);
                break;
            }
        }
        log.info("\n处理提现补单定时任务 结束");
    }

    private void queryCashoutResult(ChannelAccountCashoutRecord cashoutRecord) {

        try {
            // 提现查询接口是否存在
            IChannelAccountService channelAccountService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(cashoutRecord.getIfCode()) + "ChannelAccountService", IChannelAccountService.class);
            // 提现查询接口实现不存在
            if(channelAccountService == null){
                throw new BizException(cashoutRecord.getIfCode() + "提现查询接口实现不存在");
            }

            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(cashoutRecord.getMchNo(), cashoutRecord.getAppId());

            // 提现查询
            CashoutRetMsg cashoutRetMsg = channelAccountService.cashoutQuery(cashoutRecord, mchAppConfigContext, cashoutRecord.getIfCode());
            //对象为空 || 上游返回状态为空， 则无需操作
            if(cashoutRetMsg == null || cashoutRetMsg.getChannelState() == null){
                throw new BizException("上游返回状态为空");
            }

            boolean updateOrderSuccess = true; //默认更新成功
            // 提现单是 【提现中状态】
            if(cashoutRecord.getState() == ChannelAccountCashoutRecord.CASHOUT_STATE_ING) {
                // 渠道提现单号
                cashoutRecord.setChannelRid(cashoutRetMsg.getChannelOrderId());
                // 明确成功
                if(ChannelRetMsg.ChannelState.CONFIRM_SUCCESS == cashoutRetMsg.getChannelState()) {

                    updateOrderSuccess = channelAccountCashoutRecordService.updateIng2Success(cashoutRecord.getRid(), cashoutRetMsg.getChannelOrderId(),
                            cashoutRetMsg.getBankName(), cashoutRetMsg.getBankAccount(), cashoutRetMsg.getBankAccountName());

                    //明确失败
                }else if(ChannelRetMsg.ChannelState.CONFIRM_FAIL == cashoutRetMsg.getChannelState()) {
                    updateOrderSuccess = channelAccountCashoutRecordService.updateIng2Fail(cashoutRecord.getRid(), cashoutRetMsg.getChannelErrCode(), cashoutRetMsg.getChannelErrMsg());
                }
                if (!updateOrderSuccess) {
                    throw new BizException("更新提现状态失败");
                }
            }

            log.info("\n完成处理支付接口：{}, 应用appId：{}，提现任务", cashoutRecord.getIfCode(), cashoutRecord.getAppId());
        }catch (BizException e) {
            log.error("支付接口：{}, 应用appId：{}，提现异常：{}", cashoutRecord.getIfCode(), cashoutRecord.getAppId(), e.getMessage()); // 内存异常，打印错误，继续执行
        }

    }

    /** 分账接收方提现定时任务 **/
    private void queryDivisionCashoutResult(ChannelAccountCashoutRecord cashoutRecord) {
        try {
            // 提现查询接口是否存在
            IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(cashoutRecord.getIfCode()) + "DivisionService", IDivisionService.class);
            // 提现查询接口实现不存在
            if(divisionService == null){
                throw new BizException(cashoutRecord.getIfCode() + "提现查询接口实现不存在");
            }

            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(cashoutRecord.getMchNo(), cashoutRecord.getAppId());

            // 提现查询
            CashoutRetMsg cashoutRetMsg = divisionService.cashoutQuery(cashoutRecord, mchAppConfigContext, cashoutRecord.getIfCode());
            //对象为空 || 上游返回状态为空， 则无需操作
            if(cashoutRetMsg == null || cashoutRetMsg.getChannelState() == null){
                throw new BizException("上游返回状态为空");
            }

            boolean updateOrderSuccess = true; //默认更新成功
            // 提现单是 【提现中状态】
            if(cashoutRecord.getState() == ChannelAccountCashoutRecord.CASHOUT_STATE_ING) {
                // 渠道提现单号
                cashoutRecord.setChannelRid(cashoutRetMsg.getChannelOrderId());
                // 明确成功
                if(ChannelRetMsg.ChannelState.CONFIRM_SUCCESS == cashoutRetMsg.getChannelState()) {

                    updateOrderSuccess = channelAccountCashoutRecordService.updateIng2Success(cashoutRecord.getRid(), cashoutRetMsg.getChannelOrderId(),
                            cashoutRetMsg.getBankName(), cashoutRetMsg.getBankAccount(), cashoutRetMsg.getBankAccountName());

                    //明确失败
                }else if(ChannelRetMsg.ChannelState.CONFIRM_FAIL == cashoutRetMsg.getChannelState()) {
                    updateOrderSuccess = channelAccountCashoutRecordService.updateIng2Fail(cashoutRecord.getRid(), cashoutRetMsg.getChannelErrCode(), cashoutRetMsg.getChannelErrMsg());
                }
                if (!updateOrderSuccess) {
                    throw new BizException("更新提现状态失败");
                }
            }

            log.info("\n完成处理支付接口：{}, 应用appId：{}，提现任务", cashoutRecord.getIfCode(), cashoutRecord.getAppId());
        }catch (BizException e) {
            log.error("支付接口：{}, 应用appId：{}，提现异常：{}", cashoutRecord.getIfCode(), cashoutRecord.getAppId(), e.getMessage()); // 内存异常，打印错误，继续执行
        }
    }

}
