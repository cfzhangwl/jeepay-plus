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
package com.jeequan.jeepay.pay.ctrl.division;

import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.paychannel.IDivisionService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.division.DivisionAccountBalanceQueryRes;
import com.jeequan.jeepay.core.model.rqrs.division.DivisionReceiverChannelBalanceQueryRQ;
import com.jeequan.jeepay.core.model.rqrs.division.DivisionReceiverChannelBalanceQueryRS;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.DivisionReceiver;
import com.jeequan.jeepay.pay.ctrl.ApiController;
import com.jeequan.jeepay.pay.util.ApiResKit;
import com.jeequan.jeepay.service.impl.DivisionReceiverService;
import com.jeequan.jeepay.service.impl.PayInterfaceConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

/**
* 分账账号 渠道余额查询
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/05/11 10:46
*/
@Slf4j
@RestController
public class MchDivisionReceiverChannelBalanceQueryController extends ApiController {

    @Autowired private IConfigContextQueryService configContextQueryService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private DivisionReceiverService divisionReceiverService;

    /**  ctrl **/
    @MethodLog(remark = "查询分账用户可用余额API")
    @PostMapping("/api/division/receiver/channelBalanceQuery")
    public ApiRes query(){

        //获取参数 & 验签
        DivisionReceiverChannelBalanceQueryRQ bizRQ = getRQByWithMchSign(DivisionReceiverChannelBalanceQueryRQ.class);

        try {

            DivisionReceiver divisionReceiver = divisionReceiverService.getOne(DivisionReceiver.gw()
                    .eq(DivisionReceiver::getReceiverId, bizRQ.getReceiverId())
                    .eq(DivisionReceiver::getMchNo, bizRQ.getMchNo())
            );

            if(divisionReceiver == null){
                throw new BizException("分账用户不存在");
            }

            //检查商户应用是否存在该接口
            String ifCode = divisionReceiver.getIfCode();


            // 商户配置信息
            MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(bizRQ.getMchNo(), bizRQ.getAppId());
            if(mchAppConfigContext == null){
                throw new BizException("获取商户应用信息失败");
            }

            if(!payInterfaceConfigService.mchAppHasAvailableIfCode(bizRQ.getAppId(), ifCode)){
                throw new BizException("商户应用的支付配置不存在或已关闭");
            }

            //调起上游接口
            IDivisionService divisionService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "DivisionService", IDivisionService.class);
            if(divisionService == null){
                throw new BizException("系统不支持该分账接口");
            }


            DivisionAccountBalanceQueryRes queryRes = divisionService.queryBalanceAmount(divisionReceiver, mchAppConfigContext);
            DivisionReceiverChannelBalanceQueryRS bizRes = new DivisionReceiverChannelBalanceQueryRS();
            bizRes.setReceiverId(bizRQ.getReceiverId());
            bizRes.setBalanceAmount(queryRes.getBalanceAmount());
            bizRes.setUnBalanceAmount(queryRes.getUnBalanceAmount());

            return ApiResKit.okWithSign(bizRes, mchAppConfigContext.getMchApp(), bizRQ.getSignType(), bizRQ);

        }  catch (BizException e) {
            return ApiRes.customFail(e.getMessage());

        } catch (Exception e) {
            log.error("系统异常：{}", e);
            return ApiRes.customFail("系统异常");
        }
    }
}
