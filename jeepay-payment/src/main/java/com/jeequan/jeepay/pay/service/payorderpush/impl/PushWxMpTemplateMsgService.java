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
package com.jeequan.jeepay.pay.service.payorderpush.impl;

import cn.hutool.core.date.DateUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.core.entity.MchWxmpUser;
import com.jeequan.jeepay.core.interfaces.wxmp.IWxMpTemplateMsgService;
import com.jeequan.jeepay.core.model.DBWxMpConfig;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.db.entity.PayOrder;
import com.jeequan.jeepay.db.entity.PayWay;
import com.jeequan.jeepay.pay.service.payorderpush.AbstractPushService;
import com.jeequan.jeepay.service.impl.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/*
* 支付成功 发送微信公众号消息 service
*
* @author zx
* @site https://www.jeequan.com
* @date 2021/6/8 17:43
*/
@Slf4j
@Service
public class PushWxMpTemplateMsgService extends AbstractPushService {

    @Autowired private SysConfigService sysConfigService;
    @Autowired private MchWxmpUserService mchWxmpUserService;
    @Autowired private PayWayService payWayService;
    @Autowired private IWxMpTemplateMsgService wxMpMessageService;
    @Autowired private PayOrderService payOrderService;
    @Autowired private SysUserMchStoreRelaService sysUserMchStoreRelaService;

    public void send(String payOrderId){

        // 查询订单、订单状态
        PayOrder payOrder = payOrderService.getById(payOrderId);

        if (!preCheck(payOrder)) {
            return;
        }

        try {
            // 查询微信公众号配置
            DBWxMpConfig wxMpConfig = sysConfigService.getDBWxMpConfig();
            if (wxMpConfig == null) {
                log.warn("公众号未配置，请前往运营平台 -> 系统管理 进行配置");
                return;
            }

            // 查询订单  商户超过和门店下的店长、店员  sysUserId
            Set<Long> sysUserIdSet = sysUserMchStoreRelaService.selectSysUserIdsByStoreId(payOrder.getMchNo(), payOrder.getStoreId());

            // 查询用于接收的用户列表
            List<MchWxmpUser> userList = new ArrayList<>();

            LambdaQueryWrapper<com.jeequan.jeepay.db.entity.MchWxmpUser> queryWrapper = com.jeequan.jeepay.db.entity.MchWxmpUser.gw();
            queryWrapper.eq(com.jeequan.jeepay.db.entity.MchWxmpUser::getMchNo, payOrder.getMchNo());
            queryWrapper.eq(com.jeequan.jeepay.db.entity.MchWxmpUser::getWxAppId, wxMpConfig.getWxAppId());
            queryWrapper.eq(com.jeequan.jeepay.db.entity.MchWxmpUser::getSendStatus, com.jeequan.jeepay.db.entity.MchWxmpUser.SEND_STATE_OPEN);
            queryWrapper.in(com.jeequan.jeepay.db.entity.MchWxmpUser::getSysUserId, sysUserIdSet);
            List<com.jeequan.jeepay.db.entity.MchWxmpUser> list = mchWxmpUserService.list(queryWrapper);

            userList.addAll(list);

            if(userList.isEmpty()){
                log.warn("无可推送用户，请先授权接收人");
                return;
            }

            PayWay payWay = payWayService.getById(payOrder.getWayCode());
            String wayName = payWay == null ? " " : payWay.getWayName();
            String remark = StringUtils.defaultIfEmpty(wxMpConfig.getPaySuccMsgTemplateContentRemark(), StringUtils.defaultIfEmpty(payOrder.getSubject(), " "));
            remark = StringUtils.substring(remark, 0, 20); // 最大20个字符

            String templateMessage = wxMpConfig.getPaySuccMsgTemplateContent()
                    .replace("{{orderAmount}}", ("￥" + AmountUtil.convertCent2Dollar(payOrder.getAmount())))
                    .replace("{{payOrderId}}", payOrder.getPayOrderId())
                    .replace("{{payProductName}}", wayName)
                    .replace("{{paySuccTime}}", DateUtil.formatDateTime(payOrder.getSuccessTime()))
                    .replace("{{remark}}", remark);

            // 发送模板消息
            wxMpMessageService.sendTemplateMessage(userList, templateMessage, wxMpConfig);

        } catch (Exception e) {
            log.error("error", e);
        }
    }

}
