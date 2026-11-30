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
package com.jeequan.jeepay.mgr.ctrl.statistics;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.PayOrder;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 总计接口
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/5/23 16:52
 */
@Slf4j
@RestController
@RequestMapping("/api/statistic/total")
public class TotalStatisticController extends CommonCtrl {

    @Autowired private PayOrderService payOrderService;
    @Autowired private StatsTradeService statsTradeService;
    @Autowired private StatsChannelService statsChannelService;
    @Autowired private StatsPayWayService statsPayWayService;
    @Autowired private StatsDeviceService statsDeviceService;


    /**
     * @author: xiaoyu
     * @date: 2022/5/23 17:15
     * @describe: 总计
     */
    @PreAuthorize("hasAnyAuthority('ENT_STATISTIC_TRANSACTION', 'ENT_STATISTIC_MCH', 'ENT_STATISTIC_MCH_STORE', 'ENT_STATISTIC_MCH_WAY', 'ENT_STATISTIC_MCH_TYPE', 'ENT_STATISTIC_AGENT', 'ENT_STATISTIC_ISV', 'ENT_STATISTIC_CHANNEL')")
    @RequestMapping(value="", method = RequestMethod.GET)
    public ApiRes total() {
        JSONObject paramJSON = getReqParamJSON();
        PayOrder payOrder = getObject(PayOrder.class);
        String method = getValStringRequired("method");
        String mchNo = null;

        // 扩展员仅查询自己的数据
        if(getCurrentUser().isEpUser()){
            paramJSON.put("epuserUid", getCurrentUser().getSysUserId());
        }

        Map resMap = new HashMap();
        switch (method) {
            case CS.STATISTIC_TYPE.MCH:
                // 商户统计
                // resMap = payOrderService.totalByMch(payOrder, paramJSON, null);
                resMap = statsTradeService.selectTotalByMch(paramJSON, null);
                break;
            case CS.STATISTIC_TYPE.AGENT:
                // 代理商统计
                // resMap = payOrderService.totalByAgent(payOrder, paramJSON, null);
                resMap = statsTradeService.selectTotalByAgent(paramJSON, null);
                break;
            case CS.STATISTIC_TYPE.ISV:
                // 服务商统计
                // resMap = payOrderService.totalByIsv(payOrder, paramJSON);
                resMap = statsTradeService.selectTotalByIsv(paramJSON);
                break;
            case CS.STATISTIC_TYPE.CHANNEL:
                // 通道统计
                // resMap = payOrderService.totalByChannel(payOrder, paramJSON);
                resMap = statsChannelService.selectTotalByChannel(paramJSON);
                break;
            case CS.STATISTIC_TYPE.TRANSACTION:
                // 交易报表统计
                // resMap = payOrderService.totalByTransaction(payOrder, paramJSON, null);
                resMap = statsTradeService.selectTotalByTransaction(paramJSON, null, false);
                break;
            case CS.STATISTIC_TYPE.STORE:
                // 门店统计
                getValStringRequired("mchNo");
                // payOrder.setMchNo(mchNo);
                // resMap = payOrderService.totalByStore(payOrder, paramJSON);
                resMap = statsTradeService.selectTotalByStore(paramJSON, null);
                break;
            case CS.STATISTIC_TYPE.WAY_CODE:
                // 支付方式统计
                getValStringRequired("mchNo");
                // payOrder.setMchNo(mchNo);
                // resMap = payOrderService.totalByWayCode(payOrder, paramJSON);
                resMap = statsPayWayService.selectTotalByPayWay(paramJSON);
                break;
            case CS.STATISTIC_TYPE.WAY_CODE_TYPE:
                // 支付类型统计
                getValStringRequired("mchNo");
                // payOrder.setMchNo(mchNo);
                // resMap = payOrderService.totalByWayCodeType(payOrder, paramJSON);
                resMap = statsPayWayService.selectTotalByWayCodeType(paramJSON);
                break;
            case CS.STATISTIC_TYPE.DEVICE:
                // 设备统计
                // resMap = payOrderService.totalByDevice(payOrder, paramJSON, null);
                resMap = statsDeviceService.selectTotalByDeviceNo(paramJSON, null);
                break;
            default:
                break;
        }
        return ApiRes.ok(resMap);
    }

    public List<String> getAgentSubList(JSONObject paramJSON, PayOrder payOrder) {
        List<String> allAgentNoList = null;
        if (StringUtils.isNotEmpty(payOrder.getAgentNo())) {
            Boolean onlyOne = paramJSON.getBoolean("onlyOne");
            if (onlyOne) {
                // 仅查询单个代理商
                allAgentNoList = Arrays.asList(payOrder.getAgentNo());
            }else {
                // 查询代理商所有下级
                allAgentNoList = agentInfoService.queryAllSubAgentNo(payOrder.getAgentNo());
            }
        }
        return allAgentNoList;
    }
}
