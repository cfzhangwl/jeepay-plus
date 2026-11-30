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
package com.jeequan.jeepay.pay.ctrl.applyment;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.components.mq.model.ResetIsvMchAppInfoConfigMQ;
import com.jeequan.jeepay.components.mq.vender.IMQSender;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.ctrls.AbstractCtrl;
import com.jeequan.jeepay.core.entity.MchApplyment;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.exception.ResponseException;
import com.jeequan.jeepay.core.interfaces.paychannel.IIsvmchApplymentNotifyService;
import com.jeequan.jeepay.core.model.applyment.AutoConfigMchAppPayInfoResult;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.service.impl.MchApplymentService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

/**
* 进件接口渠道侧的通知入口Controller
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/1/8 15:26
*/
@Slf4j
@Controller
public class MchApplymentChannelNotifyController extends AbstractCtrl {

    @Autowired private IMQSender mqSender;
    @Autowired private MchApplymentService mchApplymentService;

    /** 异步回调入口 **/
    @ResponseBody
    @RequestMapping(value= {"/api/mchApplyment/notify/{ifCode}",
            "/api/mchApplyment/notify/{ifCode}/{applyId}",
            "/api/mchApplyment/notify/{ifCode}/{applyId}/{diyNotifyId}",
            "/api/mchApplyment/byIsvNo/notify/{ifCode}/{isvNo}"})
    public Object doNotify(HttpServletRequest request, @PathVariable("ifCode") String ifCode, @PathVariable(value = "applyId", required = false) String urlApplyId,
                           @PathVariable(value = "diyNotifyId", required = false) String diyNotifyId, @PathVariable(value = "isvNo", required = false) String isvNo){

        String applyId = null;
        String logPrefix = "进入[" +ifCode+ "]进件回调：urlApplyId：["+ StringUtils.defaultIfEmpty(urlApplyId, "") + "] ";
        log.info("===== {} =====" , logPrefix);

        try {

            // 参数有误
            if(StringUtils.isEmpty(ifCode)){
                return ResponseEntity.badRequest().body("ifCode is empty");
            }

            //查询支付接口是否存在
            IIsvmchApplymentNotifyService notifyService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(ifCode) + "IsvmchApplymentNotifyService", IIsvmchApplymentNotifyService.class);

            // 支付通道接口实现不存在
            if(notifyService == null){
                log.error("{}, interface not exists ", logPrefix);
                return ResponseEntity.badRequest().body("[" + ifCode + "] interface not exists");
            }

            // 解析申请单号 和 请求参数
            MutablePair<String, Object> mutablePair = notifyService.parseParams(request, urlApplyId, isvNo, ifCode);
            if(mutablePair == null){ // 解析数据失败， 响应已处理
                log.error("{}, mutablePair is null ", logPrefix);
                throw new BizException("解析数据异常！"); //需要实现类自行抛出ResponseException, 不应该在这抛此异常。
            }

            //解析到订单号
            applyId = mutablePair.left;
            log.info("{}, 解析数据为：applyId:{}, params:{}", logPrefix, applyId, mutablePair.getRight());

            // 申请单号不为空时的校验
            if(StringUtils.isNotEmpty(urlApplyId) && !urlApplyId.equals(applyId)){
                log.error("{}, 订单号不匹配. urlApplyId={}, applyId={} ", logPrefix, urlApplyId, applyId);
                throw new BizException("申请单号不匹配！");
            }

            //获取进件数据 和 订单数据
            MchApplyment dbMchApplyment ;
            //如果渠道是泸州银行，需要根据申请单号反查进件信息
            if (CS.IF_CODE.LZCCBPAY.equals(ifCode)) {
                LambdaQueryWrapper<com.jeequan.jeepay.db.entity.MchApplyment> wrapper = com.jeequan.jeepay.db.entity.MchApplyment.gw()
                        .eq(MchApplyment::getChannelApplyNo, applyId)
                        .eq(MchApplyment::getIsvNo, isvNo)
                        .eq(MchApplyment::getIfCode, ifCode);
                dbMchApplyment = mchApplymentService.getOne(wrapper);
            } else {
                dbMchApplyment = mchApplymentService.getById(applyId);
            }

            // 订单不存在
            if(dbMchApplyment == null){
                log.error("{}, 进件数据不存在. applyId={} ", logPrefix, applyId);
                throw new BizException("进件数据不存在！");
            }

            // 状态不是待审核
            if(dbMchApplyment.getState() != MchApplyment.STATE_AUDITING){
                log.error("{}, 进件状态不是审核中. applyId={}, state={}", logPrefix, applyId, dbMchApplyment.getState());
                throw new BizException("进件状态不是审核中！");
            }

            // 上送单号与回调单号不一致
            if (StringUtils.isNotBlank(diyNotifyId) && !dbMchApplyment.getChannelDiyMchNo().equals(diyNotifyId)) {
                log.error("{}, 上送单号与回调单号不一致，进件申请单初始单号applyId={}, 上送的申请单号diyNotifyId={}, 回调的申请单号channelNotifyId={}", logPrefix, applyId, dbMchApplyment.getChannelDiyMchNo(), diyNotifyId);
                throw new BizException("上送单号与回调单号不一致!");
            }

            //调起接口的回调判断
            MutablePair<MchApplyment, ResponseEntity> notifyResult = notifyService.doNotify(request, mutablePair.getRight(), dbMchApplyment);

            com.jeequan.jeepay.db.entity.MchApplyment result = new com.jeequan.jeepay.db.entity.MchApplyment();
            BeanUtils.copyProperties(notifyResult.left, result);
            result.setApplyId(dbMchApplyment.getApplyId());
            mchApplymentService.updateById(result);

            // 自动配置商户应用参数，进件成功 && 自动配置应用不为空
            if (result.getState() == com.jeequan.jeepay.db.entity.MchApplyment.STATE_SUCCESS && StringUtils.isNotBlank(dbMchApplyment.getAutoConfigMchAppId())) {
                AutoConfigMchAppPayInfoResult configResult = mchApplymentService.autoConfigMchAppPayInfo(applyId, null, false);

                // 参数配置成功，mq更新参数
                if (configResult.getParamsState() == CS.YES) {
                    mqSender.send(ResetIsvMchAppInfoConfigMQ.build(ResetIsvMchAppInfoConfigMQ.RESET_TYPE_MCH_APP, null, configResult.getMchNo(), configResult.getAppId()));
                }
            }

            log.info("===== {}, 进件通知完成。 applyId={}, parseState = {} =====", logPrefix, applyId, result.getState());
            return notifyResult.right;

        } catch (BizException e) {
            log.error("{}, applyId={}, BizException", logPrefix, applyId, e);
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (ResponseException e) {
            log.error("{}, applyId={}, ResponseException", logPrefix, applyId, e);
            return e.getResponseEntity();

        } catch (Exception e) {
            log.error("{}, applyId={}, 系统异常", logPrefix, applyId, e);
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
