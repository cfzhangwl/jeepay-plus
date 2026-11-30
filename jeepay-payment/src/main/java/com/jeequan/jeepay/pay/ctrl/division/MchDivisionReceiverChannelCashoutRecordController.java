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

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.division.DivisionReceiverCashoutRecordQueryRQ;
import com.jeequan.jeepay.core.model.rqrs.division.DivisionReceiverCashoutRecordQueryRS;
import com.jeequan.jeepay.db.entity.ChannelAccountCashoutRecord;
import com.jeequan.jeepay.db.entity.DivisionReceiver;
import com.jeequan.jeepay.pay.ctrl.ApiController;
import com.jeequan.jeepay.pay.util.ApiResKit;
import com.jeequan.jeepay.service.impl.ChannelAccountCashoutRecordService;
import com.jeequan.jeepay.service.impl.DivisionReceiverService;
import com.jeequan.jeepay.service.impl.PayInterfaceConfigService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
* 分账账号 提现记录查询
*
* @author yr
* @site https://www.jeequan.com
* @date 2024/11/20 08:46
*/
@Slf4j
@RestController
public class MchDivisionReceiverChannelCashoutRecordController extends ApiController {

    @Autowired private IConfigContextQueryService configContextQueryService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private DivisionReceiverService divisionReceiverService;
    @Autowired private ChannelAccountCashoutRecordService channelAccountCashoutRecordService;

    /**  ctrl **/
    @MethodLog(remark = "查询分账提现记录API")
    @PostMapping("/api/division/receiver/cashoutRecordQuery")
    public ApiRes query(){

        //获取参数 & 验签
        DivisionReceiverCashoutRecordQueryRQ bizRQ = getRQByWithMchSign(DivisionReceiverCashoutRecordQueryRQ.class);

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

            // 提现单创建时间范围：起始时间yyyy-MM-dd HH:mm:ss
            LambdaQueryWrapper<ChannelAccountCashoutRecord> wrapper = ChannelAccountCashoutRecord.gw();
            // 公共查询参数
            wrapper.select(ChannelAccountCashoutRecord::getRid, ChannelAccountCashoutRecord::getAppId, ChannelAccountCashoutRecord::getMchNo, ChannelAccountCashoutRecord::getMchName,
                    ChannelAccountCashoutRecord::getIsvNo, ChannelAccountCashoutRecord::getIfCode, ChannelAccountCashoutRecord::getChannelSubMchId,
                    ChannelAccountCashoutRecord::getMchOrderNo, ChannelAccountCashoutRecord::getPayOrderId, ChannelAccountCashoutRecord::getCashoutAmount,
                    ChannelAccountCashoutRecord::getState, ChannelAccountCashoutRecord::getChannelRid, ChannelAccountCashoutRecord::getErrCode, ChannelAccountCashoutRecord::getErrMsg,
                    ChannelAccountCashoutRecord::getBankAccount, ChannelAccountCashoutRecord::getBankAccountName, ChannelAccountCashoutRecord::getBankName,ChannelAccountCashoutRecord::getRemark,
                    ChannelAccountCashoutRecord::getSuccessTime, ChannelAccountCashoutRecord::getCreatedAt, ChannelAccountCashoutRecord::getUpdatedAt);

            wrapper.eq(StringUtils.isNotEmpty(ifCode), ChannelAccountCashoutRecord::getIfCode, ifCode);                                     // 支付接口
            wrapper.eq(StringUtils.isNotEmpty(bizRQ.getRid()), ChannelAccountCashoutRecord::getRid, bizRQ.getRid());                        // 提现记录单号
            wrapper.eq(ChannelAccountCashoutRecord::getPageLocation, ChannelAccountCashoutRecord.PAGE_LOCATION_DIVISION);                   // 页面位置
            wrapper.eq( StringUtils.isNotEmpty(bizRQ.getAppId()), ChannelAccountCashoutRecord::getAppId, bizRQ.getAppId());                 // 应用ID
            wrapper.eq(StringUtils.isNotEmpty(bizRQ.getMchNo()), ChannelAccountCashoutRecord::getMchNo, bizRQ.getMchNo());                  // 商户号
            wrapper.eq(StringUtils.isNotEmpty(bizRQ.getMchOrderNo()), ChannelAccountCashoutRecord::getMchOrderNo,bizRQ.getMchOrderNo());    // 商户单号
            wrapper.eq(StringUtils.isNotEmpty(divisionReceiver.getChannelAccNo()), ChannelAccountCashoutRecord::getChannelSubMchId, divisionReceiver.getChannelAccNo()); // 渠道子商户号
            // 时间范围条件
            wrapper.ge(StringUtils.isNotBlank(bizRQ.getQueryCreatedAtBegin()), ChannelAccountCashoutRecord::getCreatedAt, bizRQ.getQueryCreatedAtBegin());
            wrapper.le(StringUtils.isNotBlank(bizRQ.getQueryCreatedAtEnd()), ChannelAccountCashoutRecord::getCreatedAt, bizRQ.getQueryCreatedAtEnd());
            wrapper.orderByDesc(ChannelAccountCashoutRecord::getCreatedAt);
            IPage<ChannelAccountCashoutRecord> pages = channelAccountCashoutRecordService.page(getIPage(), wrapper);
            List<JSONObject> records = new ArrayList<>();
            for (ChannelAccountCashoutRecord record : pages.getRecords()) {
                records.add((JSONObject) JSONObject.toJSON(record));
            }
            DivisionReceiverCashoutRecordQueryRS bizRes = new DivisionReceiverCashoutRecordQueryRS();
            bizRes.setReceiverId(bizRQ.getReceiverId());
            bizRes.setRecords(records);
            bizRes.setTotal(pages.getTotal());
            bizRes.setCurrent(pages.getCurrent());
            bizRes.setHasNext(pages.getPages() > pages.getCurrent());
            return ApiResKit.okWithSign(bizRes, mchAppConfigContext.getMchApp(), bizRQ.getSignType(), bizRQ);
        }  catch (BizException e) {
            return ApiRes.customFail(e.getMessage());
        } catch (Exception e) {
            log.error("系统异常：{}", e.getMessage(), e);
            return ApiRes.customFail("系统异常");
        }
    }
}
