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
import com.jeequan.jeepay.core.entity.MchDivisionReceiver;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.paychannel.IDivisionService;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.DivisionReceiver;
import com.jeequan.jeepay.service.impl.DivisionReceiverService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 处理分账账号绑定结果查询任务
 *
 * @author yr
 * @site https://www.jeequan.com
 * @date 2024/12/11
 */
@Slf4j
@Component
public class MchDivisionReceiverBindStateQueryTask {

    private static final int QUERY_PAGE_SIZE = 100; //每次查询数量

    @Autowired private DivisionReceiverService divisionReceiverService;
    @Autowired private IConfigContextQueryService configContextQueryService;

    @XxlJob("mchDivisionReceiverBindStateQueryTaskHandler")
    public void start() {
        log.info("\n处理分账账号绑定结果查询任务 开始");
        // 当前时间 减去7天
        Date offsetDate = DateUtil.offsetDay(new Date(), -7);

        //查询条件： （进行中）& 查询7天内的申请单
        LambdaQueryWrapper<DivisionReceiver> lambdaQueryWrapper = DivisionReceiver.gw()
                .eq(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING)
                .ge(DivisionReceiver::getCreatedAt, offsetDate);

        int currentPageIndex = 1; //当前页码
        while(true){

            try {
                IPage<DivisionReceiver> divisionReceiverIPage = divisionReceiverService.page(new Page(currentPageIndex, QUERY_PAGE_SIZE), lambdaQueryWrapper);

                if(divisionReceiverIPage == null || divisionReceiverIPage.getRecords().isEmpty()){ //本次查询无结果, 不再继续查询;
                    break;
                }

                for(DivisionReceiver divisionReceiver: divisionReceiverIPage.getRecords()){
                    this.queryBindState(divisionReceiver);
                }

                //已经到达页码最大量，无需再次查询
                if(divisionReceiverIPage.getPages() <= currentPageIndex){
                    break;
                }
                currentPageIndex++;


            } catch (Exception e) { //出现异常，直接退出，避免死循环。
                log.error("error", e);
                break;
            }
        }
        log.info("\n处理分账账号绑定结果查询任务 结束");
    }



    /** 状态查询 **/
    public void queryBindState(DivisionReceiver divisionReceiver) {

        try {
            IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(divisionReceiver.getIfCode()) + "DivisionService", IDivisionService.class);
            if (divisionService == null) {
                throw new BizException("支付接口：" + divisionReceiver.getIfCode() + "，不支持此功能");
            }

            //查询出商户应用的配置信息
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(divisionReceiver.getMchNo(), divisionReceiver.getAppId());

            // 调起查询接口
            ChannelRetMsg retMsg = divisionService.bindQuery(divisionReceiver, mchAppConfigContext);
            String channelBindResult = retMsg.getChannelBizData() != null ? retMsg.getChannelBizData().toJSONString() : null;
            if(retMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS){
                // 明确成功
                divisionReceiverService.update(new LambdaUpdateWrapper<DivisionReceiver>().set(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_SUCCESS)
                        .set(DivisionReceiver::getState, CS.YES).set(DivisionReceiver::getBindSuccessTime, new Date()).eq(DivisionReceiver::getReceiverId, divisionReceiver.getReceiverId())
                        .set(StringUtils.isNotBlank(retMsg.getChannelAttach()), MchDivisionReceiver::getChannelAccNo, retMsg.getChannelAttach())
                        .set(StringUtils.isNotBlank(channelBindResult), MchDivisionReceiver::getChannelBindResult, channelBindResult)
                        .eq(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING));
            } else if(retMsg.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_FAIL){
                // 明确失败
                divisionReceiverService.update(new LambdaUpdateWrapper<DivisionReceiver>().set(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_FAIL)
                        .set(DivisionReceiver::getErrMsg, retMsg.getChannelErrMsg())
                        .set(DivisionReceiver::getErrCode, retMsg.getChannelErrCode())
                        .set(DivisionReceiver::getState, CS.NO).eq(DivisionReceiver::getReceiverId, divisionReceiver.getReceiverId())
                        .eq(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING));
            }else if(retMsg.getChannelState() == ChannelRetMsg.ChannelState.WAITING){
                // 渠道侧channelAttach/channelBindResult有变更时，更新
                if ((StringUtils.isNotBlank(retMsg.getChannelAttach()) && !StringUtils.equals(divisionReceiver.getChannelAccNo(), retMsg.getChannelAttach()))
                        || (StringUtils.isNotBlank(retMsg.getChannelErrMsg()) && !StringUtils.equals(divisionReceiver.getErrMsg(), retMsg.getChannelErrMsg()))
                        || (StringUtils.isNotBlank(channelBindResult) && !StringUtils.equals(divisionReceiver.getChannelBindResult(), channelBindResult))) {
                    divisionReceiverService.update(new LambdaUpdateWrapper<DivisionReceiver>()
                            .set(StringUtils.isNotBlank(retMsg.getChannelAttach()), MchDivisionReceiver::getChannelAccNo, retMsg.getChannelAttach())
                            .set(StringUtils.isNotBlank(retMsg.getChannelErrMsg()), MchDivisionReceiver::getErrMsg, retMsg.getChannelErrMsg())
                            .set(StringUtils.isNotBlank(retMsg.getChannelErrCode()), MchDivisionReceiver::getErrCode, retMsg.getChannelErrCode())
                            .set(StringUtils.isNotBlank(channelBindResult), MchDivisionReceiver::getChannelBindResult, channelBindResult)
                            .eq(DivisionReceiver::getReceiverId, divisionReceiver.getReceiverId())
                            .eq(DivisionReceiver::getChannelBindState, DivisionReceiver.CHANNEL_BIND_STATE_PROCESSING));
                }
            }
        } catch (Exception e) {  //继续下一次迭代查询
            log.error("error receiverId = {}", divisionReceiver.getReceiverId(), e);
        }
    }
}
