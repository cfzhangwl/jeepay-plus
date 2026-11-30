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
package com.jeequan.jeepay.pay.ctrl.channel;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.ctrls.AbstractCtrl;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.paychannel.IYsApplymentApiService;
import com.jeequan.jeepay.core.model.applyment.PaywayFee;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.ChannelRequestHistory;
import com.jeequan.jeepay.service.impl.ChannelRequestHistoryService;
import com.jeequan.jeepay.service.impl.MchApplymentService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * 渠道响应回调通知接收
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2024/9/27 8:42
 */
@Slf4j
@Controller
@RequestMapping("/api/channelbiz")
public class ChannelNotifyBizController extends AbstractCtrl {

    @Autowired private ChannelRequestHistoryService channelRequestHistoryService;
    @Autowired private IConfigContextQueryService configContextQueryService;
    @Autowired private MchApplymentService mchApplymentService;

    /** 修改费率通知地址 **/
    @RequestMapping("/modifyRateNotify/{ifCode}/{channelReqNo}")
    public ResponseEntity modifyRateNotify(@PathVariable("ifCode") String ifCode, @PathVariable("channelReqNo") String channelReqNo) throws Exception {

        String logPrefix = "接收渠道："+ifCode+"费率修改通知";
        HttpHeaders httpHeaders = new HttpHeaders();
        httpHeaders.setContentType(MediaType.TEXT_HTML);

        try {
            log.info("{}, 申请单号：{}, 通知参数：{}", logPrefix, channelReqNo, getReqParamJSON());
            // 参数有误
            if(StringUtils.isEmpty(ifCode)){
                return new ResponseEntity("success", httpHeaders, HttpStatus.OK);
            }

            // 查询渠道接口是否存在
            IYsApplymentApiService apiService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "ApplymentApiService", IYsApplymentApiService.class);

            // 通道接口实现不存在
            if(apiService == null){
                log.error("{}, interface not exists ", logPrefix);
                return new ResponseEntity("success", httpHeaders, HttpStatus.OK);
            }

            Object params = null;
            if (StringUtils.isEmpty(channelReqNo)) {
                MutablePair<String, Object> mutablePair = apiService.channelNotifyParseParams(request, getReqParamJSON(), ifCode);
                channelReqNo = mutablePair.left;
                params = mutablePair.right;
            }else {
                params = getReqParamJSON();
            }

            // 状态：处理中/处理失败
            ChannelRequestHistory requestHistory = channelRequestHistoryService.getOne(
                    ChannelRequestHistory.gw()
                            .eq(ChannelRequestHistory::getChannelReqNo, channelReqNo)
                    .in(ChannelRequestHistory::getState, ChannelRequestHistory.STATE_ING, ChannelRequestHistory.STATE_FAIL)
            );

            if (requestHistory == null) {
                log.error("{}, 发起记录不存在", logPrefix);
                return new ResponseEntity("success", httpHeaders, HttpStatus.OK);
            }

            //查询出商户应用的配置信息
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(requestHistory.getMchNo(), requestHistory.getAppId());

            // 同步修改费率配置
            ChannelRetMsg notifyResult = apiService.channelDoNotify(request, params, requestHistory, mchAppConfigContext);
            // 返回null 表明出现异常， 无需处理通知下游等操作。
            if(notifyResult == null || notifyResult.getChannelState() == null || notifyResult.getResponseEntity() == null){
                log.error("{}, 处理回调事件异常  notifyResult data error, notifyResult ={} ",logPrefix, notifyResult);
                throw new BizException("处理回调事件异常！");
            }

            // 更新请求记录 存储回调数据
            if (StringUtils.isNotEmpty(notifyResult.getChannelOriginResponse())) {
                ChannelRequestHistory updateHistory = new ChannelRequestHistory();
                updateHistory.setChannelReqNo(channelReqNo);
                // 更新记录状态
                if(notifyResult.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS) {
                    updateHistory.setState(ChannelRequestHistory.STATE_SUCCESS);
                }else if(notifyResult.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_FAIL) {
                    updateHistory.setState(ChannelRequestHistory.STATE_FAIL);
                }
                updateHistory.setChannelNotifyRespData(notifyResult.getChannelOriginResponse());
                boolean update = channelRequestHistoryService.updateById(updateHistory);

                // 同步更新商户应用支付方式费率
                if (notifyResult.getChannelState() == ChannelRetMsg.ChannelState.CONFIRM_SUCCESS && update) {

                    // paywayFeeList1字符串转List<PaywayFee>
                    List<PaywayFee> paywayFeeList = JSONObject.parseArray(requestHistory.getExtData(), PaywayFee.class);
                    // 支付方式配置费率
                    mchApplymentService.updateMchAppRateConfig(logPrefix, paywayFeeList, requestHistory.getAppId(), ifCode);
                }
            }
            // 响应通知结果
            return notifyResult.getResponseEntity();

        } catch (Exception e) {
            log.error("{}", logPrefix, e);
            return new ResponseEntity("fail", httpHeaders, HttpStatus.OK);
        }
    }

}
