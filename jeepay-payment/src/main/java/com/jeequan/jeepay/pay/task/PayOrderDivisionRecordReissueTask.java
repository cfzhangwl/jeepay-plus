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
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.interfaces.paychannel.IDivisionService;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.PayOrder;
import com.jeequan.jeepay.db.entity.PayOrderDivisionRecord;
import com.jeequan.jeepay.pay.service.PayOrderDivisionProcessService;
import com.jeequan.jeepay.service.impl.PayOrderDivisionRecordService;
import com.jeequan.jeepay.service.impl.PayOrderService;
import com.jeequan.jeepay.thirdparty.service.ConfigContextQueryService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/*
* 分账补单定时任务
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2023/3/29 11:35
*/
@Slf4j
@Component
public class PayOrderDivisionRecordReissueTask {

    private static final int QUERY_PAGE_SIZE = 100; //每次查询数量

    @Autowired private PayOrderDivisionRecordService payOrderDivisionRecordService;
    @Autowired private ConfigContextQueryService configContextQueryService;
    @Autowired private PayOrderService payOrderService;
    @Autowired private PayOrderDivisionProcessService payOrderDivisionProcessService;

    @XxlJob("divisionRecordReissueTaskHandler")
    public void start() {

        log.info("处理分账补单任务 开始");

        Date nowDate = new Date();
        // 当前时间 减去2分钟。
        Date offsetDate = DateUtil.offsetMinute(nowDate, -2);
        // 当前时间减去30天
        Date beginDay = DateUtil.offsetDay(DateUtil.beginOfDay(nowDate), -30);

        //查询条件： 分账中的订单 & （ 订单创建时间 + 5分钟 >= 当前时间 ）&& 30天内的分账订单
        LambdaQueryWrapper<PayOrderDivisionRecord> lambdaQueryWrapper = PayOrderDivisionRecord.gw().
                eq(PayOrderDivisionRecord::getState, PayOrderDivisionRecord.STATE_ING)
                .le(PayOrderDivisionRecord::getCreatedAt, nowDate)
                .ge(PayOrderDivisionRecord::getCreatedAt, beginDay);

        int currentPageIndex = 1; //当前页码

        while(true){

            try {
                IPage<PayOrderDivisionRecord> pageRecordList = payOrderDivisionRecordService.getBaseMapper().distinctBatchOrderIdList(new Page(currentPageIndex, QUERY_PAGE_SIZE), lambdaQueryWrapper);

                log.info("处理分账补单任务, 共计{}条", pageRecordList.getTotal());

                //本次查询无结果, 不再继续查询;
                if(pageRecordList.getRecords() == null || pageRecordList.getRecords().isEmpty()){
                    break;
                }

                for(PayOrderDivisionRecord batchRecord: pageRecordList.getRecords()){

                    try {
                        String batchOrderId = batchRecord.getBatchOrderId();

                        // 通过 batchId 查询出列表（ 注意：  需要按照ID 排序！！！！ ）
                        List<PayOrderDivisionRecord> recordList = payOrderDivisionRecordService.list(PayOrderDivisionRecord.gw()
                                .eq(PayOrderDivisionRecord::getState, PayOrderDivisionRecord.STATE_ING)
                                .eq(PayOrderDivisionRecord::getBatchOrderId, batchOrderId)
                                .orderByAsc(PayOrderDivisionRecord::getRecordId)
                        );

                        if(recordList == null || recordList.isEmpty()){
                            continue;
                        }

                        // 查询支付订单信息，余额分账无订单信息
                        PayOrder payOrder = null;
                        if (StringUtils.isNotBlank(batchRecord.getPayOrderId())) {
                            payOrder = payOrderService.getById(batchRecord.getPayOrderId());
                            if (payOrder == null) {
                                log.error("支付订单记录不存在：{}",  batchRecord.getPayOrderId());
                                continue;
                            }
                        }else {

                        }

                        // 查询转账接口是否存在
                        IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(batchRecord.getIfCode()) + "DivisionService", IDivisionService.class);

                        if (divisionService == null) {
                            log.error("查询分账接口不存在：{}",  batchRecord.getIfCode());
                            continue;
                        }
                        MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(batchRecord.getMchNo(), batchRecord.getAppId());
                        // 调用渠道侧的查单接口：   注意：  渠道内需保证：
                        // 1. 返回的条目 必须全部来自recordList， 可以少于recordList但是不得高于 recordList 数量；
                        // 2. recordList 的记录可能与接口返回的数量不一致，  接口实现不要求对条目数量做验证；
                        // 3. 接口查询的记录若recordList 不存在， 忽略即可。  （  例如两条相同的accNo, 则可能仅匹配一条。 那么另外一条将在下一次循环中处理。  ）
                        // 4. 仅明确状态的再返回，若不明确则不需返回；
                        HashMap<Long, ChannelRetMsg> queryDivision = divisionService.queryDivision(payOrder, recordList, mchAppConfigContext);

                        Boolean isUpdateOrder = false; // 是否更新订单分账状态
                        Boolean hasDivisionFailRecord = false; // 是否存在分账失败的分账记录
                        Byte mchSelfDivisionFinishState = null; // 商户自身分账记录 对应的 分账完结状态

                        // 处理查询结果
                        for (PayOrderDivisionRecord record : recordList) {
                            ChannelRetMsg channelRetMsg = queryDivision.get(record.getRecordId());

                            if(channelRetMsg == null){ // 可能存在空的情况， 比如分账中间状态。
                                continue;
                            }

                            // 响应状态为分账成功或失败时，更新该记录状态
                            if (ChannelRetMsg.ChannelState.CONFIRM_SUCCESS == channelRetMsg.getChannelState() ||
                                    ChannelRetMsg.ChannelState.CONFIRM_FAIL == channelRetMsg.getChannelState()) {

                                isUpdateOrder = true;
                                if (ChannelRetMsg.ChannelState.CONFIRM_FAIL == channelRetMsg.getChannelState()) {
                                    hasDivisionFailRecord = true;
                                }

                                Byte state = ChannelRetMsg.ChannelState.CONFIRM_SUCCESS == channelRetMsg.getChannelState() ? PayOrderDivisionRecord.STATE_SUCCESS : PayOrderDivisionRecord.STATE_FAIL;

                                // 更新记录状态
                                payOrderDivisionRecordService.updateRecordSuccessOrFailBySingleItem(record.getRecordId(), state, channelRetMsg.getChannelDetailOrderId(), channelRetMsg.getChannelErrMsg());

                                // 商户自身分账成功/失败时，记录完结状态
                                if (PayOrderDivisionRecord.RELATION_TYPE_MCH_SELF.equals(record.getRelationType())) {
                                    if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS) {
                                        mchSelfDivisionFinishState = PayOrder.DIVISION_FINISH_SUCCESS;

                                    }else if(channelRetMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_FAIL){ // 已分账完结失败
                                        mchSelfDivisionFinishState = PayOrder.DIVISION_FINISH_FAIL;

                                    }else{  // 其他状态都认为分账完结中。
                                        mchSelfDivisionFinishState = PayOrder.DIVISION_FINISH_ING;
                                    }
                                }
                            }
                        }


                        //更新 支付订单主表状态  分账中、已分账、已分账完结失败 -> 已分账，多次分账时，已分账状态不变。
                        // 分账处理中时， 此时订单的分账状态：仍然是： 分账处理中 ing状态
                        if(isUpdateOrder && payOrder != null){
                            LambdaUpdateWrapper<PayOrder> updateWrapper = new LambdaUpdateWrapper<PayOrder>()
                                    .set(PayOrder::getDivisionState, PayOrder.DIVISION_HAPPENED)
                                    .set(PayOrder::getDivisionLastTime, new Date())
                                    .eq(PayOrder::getPayOrderId, payOrder.getPayOrderId())
                                    .in(PayOrder::getDivisionState, Arrays.asList(PayOrder.DIVISION_ING, PayOrder.DIVISION_HAPPENED, PayOrder.DIVISION_FINISH_FAIL));

                            // 存在分账失败的记录，将 自动分账改为自动转手动
                            if (hasDivisionFailRecord && payOrder.getDivisionMode() == PayOrder.DIVISION_MODE_AUTO) {
                                updateWrapper.set(PayOrder::getDivisionMode, PayOrder.DIVISION_MODE_AUTO_TO_MANUAL);
                            }

                            payOrderService.update(updateWrapper);


                            // 商户自身分账，更新完结状态
                            if (mchSelfDivisionFinishState != null) {
                                // 更新分账完结状态，完结失败时，订单改为自动转手动
                                payOrderService.updateDivisionFinishState(payOrder, mchSelfDivisionFinishState);

                            }else if (recordList.get(0).getAutoFinish() != null && recordList.get(0).getAutoFinish() == CS.YES) {
                                // 自动分账完结
                                payOrderDivisionProcessService.divisionFinish(payOrder.getPayOrderId(), mchAppConfigContext);
                            }
                        }

                    } catch (Exception e1) {
                        log.error("处理补单任务单条[{}]异常",  batchRecord.getBatchOrderId(), e1);
                    }
                }

                //已经到达页码最大量，无需再次查询
                if(pageRecordList.getPages() <= currentPageIndex){
                    break;
                }
                currentPageIndex++;


            } catch (Exception e) { //出现异常，直接退出，避免死循环。
                log.error("处理分账补单任务, error", e);
                break;
            }

        }
    }

}
