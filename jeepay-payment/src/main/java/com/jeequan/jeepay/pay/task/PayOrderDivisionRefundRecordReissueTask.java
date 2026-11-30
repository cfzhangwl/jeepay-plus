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
import com.jeequan.jeepay.core.interfaces.paychannel.IDivisionService;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.PayOrderDivisionRecord;
import com.jeequan.jeepay.db.entity.PayOrderDivisionRefundRecord;
import com.jeequan.jeepay.service.impl.PayOrderDivisionRecordService;
import com.jeequan.jeepay.service.impl.PayOrderDivisionRefundRecordService;
import com.jeequan.jeepay.thirdparty.service.ConfigContextQueryService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/*
* 分账回退 补单定时任务
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2023/3/29 11:35
*/
@Slf4j
@Component
public class PayOrderDivisionRefundRecordReissueTask {

    private static final int QUERY_PAGE_SIZE = 100; //每次查询数量

    @Autowired private PayOrderDivisionRefundRecordService payOrderDivisionRefundRecordService;
    @Autowired private PayOrderDivisionRecordService payOrderDivisionRecordService;
    @Autowired private ConfigContextQueryService configContextQueryService;

    @XxlJob("divisionRefundRecordReissueTaskHandler")
    public void start() {

        log.info("处理分账回退补单任务 开始");

        Date nowDate = new Date();
        // 当前时间减去7天
        Date beginDay = DateUtil.offsetDay(DateUtil.beginOfDay(nowDate), -7);

        //查询条件： 分账中的订单 && 7天内的分账回退订单
        LambdaQueryWrapper<PayOrderDivisionRefundRecord> lambdaQueryWrapper = PayOrderDivisionRefundRecord.gw().
                eq(PayOrderDivisionRefundRecord::getState, PayOrderDivisionRefundRecord.STATE_ING)
                .le(PayOrderDivisionRefundRecord::getCreatedAt, nowDate)
                .ge(PayOrderDivisionRefundRecord::getCreatedAt, beginDay);

        int currentPageIndex = 1; //当前页码

        while(true){

            try {
                IPage<PayOrderDivisionRefundRecord> pageRecordList = payOrderDivisionRefundRecordService.page(new Page(currentPageIndex, QUERY_PAGE_SIZE), lambdaQueryWrapper);

                log.info("处理分账回退补单任务, 共计{}条", pageRecordList.getTotal());

                //本次查询无结果, 不再继续查询;
                if(pageRecordList.getRecords() == null || pageRecordList.getRecords().isEmpty()){
                    break;
                }

                for(PayOrderDivisionRefundRecord refundRecord : pageRecordList.getRecords()){

                    try {
                        // 原分账记录
                        PayOrderDivisionRecord payOrderDivisionRecord = payOrderDivisionRecordService.getById(refundRecord.getDivisionRecordId());
                        if (payOrderDivisionRecord == null) {
                            log.error("分账记录不存在：{}",  refundRecord.getDivisionRecordId());
                            continue;
                        }

                        // 查询转账接口是否存在
                        IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(refundRecord.getIfCode()) + "DivisionService", IDivisionService.class);
                        if (divisionService == null) {
                            log.error("查询分账回退接口不存在：{}",  refundRecord.getIfCode());
                            continue;
                        }
                        MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(refundRecord.getMchNo(), refundRecord.getAppId());

                        ChannelRetMsg channelRetMsg = divisionService.queryDivisionRefund(payOrderDivisionRecord, refundRecord, mchAppConfigContext);
                        if(channelRetMsg == null || channelRetMsg.getChannelState() == null) {
                            continue;
                        }

                        PayOrderDivisionRefundRecord updateRecord = new PayOrderDivisionRefundRecord();
                        updateRecord.setDivisionRefundId(refundRecord.getDivisionRefundId());

                        if (ChannelRetMsg.ChannelState.CONFIRM_SUCCESS == channelRetMsg.getChannelState()) {
                            updateRecord.setState(PayOrderDivisionRefundRecord.STATE_SUCCESS);
                            updateRecord.setChannelOrderNo(channelRetMsg.getChannelOrderId());

                        }else if (ChannelRetMsg.ChannelState.CONFIRM_FAIL == channelRetMsg.getChannelState()) {
                            updateRecord.setState(PayOrderDivisionRefundRecord.STATE_FAIL);
                            updateRecord.setChannelOrderNo(channelRetMsg.getChannelOrderId());
                            updateRecord.setErrCode(channelRetMsg.getChannelErrCode());
                            updateRecord.setErrMsg(channelRetMsg.getChannelErrMsg());
                        }

                        // 更新记录状态
                        if (PayOrderDivisionRefundRecord.STATE_SUCCESS == updateRecord.getState() || PayOrderDivisionRefundRecord.STATE_FAIL == updateRecord.getState()) {
                            payOrderDivisionRefundRecordService.updateRefundRecordAndDivisionRecord(updateRecord, refundRecord.getDivisionRecordId(), refundRecord.getDivisionRefundAmount());
                        }

                    } catch (Exception e1) {
                        log.error("处理分账回退任务异常，divisionRefundId={}",  refundRecord.getDivisionRefundId(), e1);
                    }
                }

                //已经到达页码最大量，无需再次查询
                if(pageRecordList.getPages() <= currentPageIndex){
                    break;
                }
                currentPageIndex++;

            } catch (Exception e) { //出现异常，直接退出，避免死循环。
                log.error("处理分账回退补单任务, error", e);
                break;
            }

        }
    }

}
