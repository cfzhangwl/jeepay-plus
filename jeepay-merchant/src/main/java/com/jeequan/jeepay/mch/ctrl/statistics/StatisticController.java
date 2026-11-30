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
package com.jeequan.jeepay.mch.ctrl.statistics;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.PayOrder;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * 统计列表接口
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/5/23 16:52
 */
@Slf4j
@RestController
@RequestMapping("/api/statistic")
public class StatisticController extends CommonCtrl {

    @Autowired private PayOrderService payOrderService;
    @Autowired private StatsTradeService statsTradeService;
    @Autowired private StatsChannelService statsChannelService;
    @Autowired private StatsPayWayService statsPayWayService;
    @Autowired private StatsDeviceService statsDeviceService;

    /**
     * @author: xiaoyu
     * @date: 2022/5/23 17:15
     * @describe: 统计列表
     */
    @PreAuthorize("hasAnyAuthority('ENT_STATISTIC_TRANSACTION', 'ENT_STATISTIC_MCH_STORE', 'ENT_STATISTIC_MCH_WAY', 'ENT_STATISTIC_MCH_TYPE')")
    @RequestMapping(value="", method = RequestMethod.GET)
    public ApiRes list() {
        JSONObject paramJSON = getReqParamJSON();
        PayOrder payOrder = getObject(PayOrder.class);
        String method = getValStringRequired("method");
        String mchNo = getCurrentMchNo();
        payOrder.setMchNo(mchNo);

        // 门店ID条件
        List<Long> storeIdList = getCurrentUser().getStoreIdList();
        paramJSON.put("storeIdList", storeIdList);
        paramJSON.put("mchNo", mchNo);

        Page<Map> mapPage = new Page<>();
        switch (method) {
            case CS.STATISTIC_TYPE.TRANSACTION:
                // 交易报表
                // mapPage = payOrderService.countListByTransaction(payOrder, paramJSON, null);
                mapPage = statsTradeService.selectTransactionStatsList(payOrder, paramJSON, null);
                break;
            case CS.STATISTIC_TYPE.STORE:
                // 门店
                // mapPage = payOrderService.countListByStore(payOrder, paramJSON);
                mapPage = statsTradeService.selectStoreStatsList(paramJSON);
                break;
            case CS.STATISTIC_TYPE.WAY_CODE:
                // 支付方式
                // mapPage = payOrderService.countListByWayCode(payOrder, paramJSON);
                mapPage = statsPayWayService.selectPayWayStatsList(paramJSON);
                break;
            case CS.STATISTIC_TYPE.WAY_CODE_TYPE:
                // 支付类型
                // mapPage = payOrderService.countListByWayCodeType(payOrder, paramJSON);
                mapPage = statsPayWayService.selectWayCodeTypeStatsList(paramJSON);
                break;
            case CS.STATISTIC_TYPE.DEVICE:
                // 设备
                // mapPage = payOrderService.countListByDevice(payOrder, paramJSON, null);
                mapPage = statsDeviceService.selectStatsList(paramJSON, null);
                break;
            default:
                break;
        }


        // 解决hasnext不显示的问题
        mapPage.setCurrent(paramJSON.getIntValue("pageNumber"));
        mapPage.setSize(paramJSON.getIntValue("pageSize"));
        return ApiRes.page(mapPage);
    }
}
