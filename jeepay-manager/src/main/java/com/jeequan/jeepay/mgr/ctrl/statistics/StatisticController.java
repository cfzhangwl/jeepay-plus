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

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.PayOrder;
import com.jeequan.jeepay.db.entity.StatsTaskRecord;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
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

    @Autowired private StatsTradeService statsTradeService;
    @Autowired private StatsChannelService statsChannelService;
    @Autowired private StatsPayWayService statsPayWayService;
    @Autowired private StatsDeviceService statsDeviceService;
    @Autowired private StatsTaskRecordService statsTaskRecordService;
    @Autowired private PayOrderService payOrderService;

    /**
     * @author: xiaoyu
     * @date: 2022/5/23 17:15
     * @describe: 统计列表
     */
    @PreAuthorize("hasAnyAuthority('ENT_STATISTIC_TRANSACTION', 'ENT_STATISTIC_MCH', 'ENT_STATISTIC_MCH_STORE', 'ENT_STATISTIC_MCH_WAY', 'ENT_STATISTIC_MCH_TYPE', 'ENT_STATISTIC_AGENT', 'ENT_STATISTIC_ISV', 'ENT_STATISTIC_CHANNEL')")
    @RequestMapping(value="", method = RequestMethod.GET)
    public ApiRes list() {
        JSONObject paramJSON = getReqParamJSON();
        PayOrder payOrder = getObject(PayOrder.class);
        String method = getValStringRequired("method");
        String mchNo = null;

        // 扩展员仅查询自己的数据
        if(getCurrentUser().isEpUser()){
            paramJSON.put("epuserUid", getCurrentUser().getSysUserId());
        }

        Page<Map> mapPage = new Page<>();
        switch (method) {
            case CS.STATISTIC_TYPE.MCH:
                // 商户
                // mapPage = payOrderService.countListByMch(payOrder, paramJSON, null);
                mapPage = statsTradeService.selectMchStatsList(paramJSON, null);
                break;
            case CS.STATISTIC_TYPE.AGENT:
                // 代理商
                // mapPage = payOrderService.countListByAgent(payOrder, paramJSON, null);
                mapPage = statsTradeService.selectAgentStatsList(paramJSON, null);
                break;
            case CS.STATISTIC_TYPE.ISV:
                // 服务商
                // mapPage = payOrderService.countListByIsv(payOrder, paramJSON);
                mapPage = statsTradeService.selectIsvStatsList(paramJSON);
                break;
            case CS.STATISTIC_TYPE.CHANNEL:
                // 通道
                // mapPage = payOrderService.countListByChannel(payOrder, paramJSON);
                mapPage = statsChannelService.selectStatsList(paramJSON);
                break;
            case CS.STATISTIC_TYPE.TRANSACTION:
                // 交易报表
                // mapPage = payOrderService.countListByTransaction(payOrder, paramJSON, null);
                mapPage = statsTradeService.selectTransactionStatsList(payOrder, paramJSON, null);
                break;
            case CS.STATISTIC_TYPE.STORE:
                // 门店
                getValStringRequired("mchNo");
                // payOrder.setMchNo(mchNo);
                // mapPage = payOrderService.countListByStore(payOrder, paramJSON);
                mapPage = statsTradeService.selectStoreStatsList(paramJSON);
                break;
            case CS.STATISTIC_TYPE.WAY_CODE:
                // 支付方式
                getValStringRequired("mchNo");
                // payOrder.setMchNo(mchNo);
                // mapPage = payOrderService.countListByWayCode(payOrder, paramJSON);
                mapPage = statsPayWayService.selectPayWayStatsList(paramJSON);
                break;
            case CS.STATISTIC_TYPE.WAY_CODE_TYPE:
                // 支付类型
                getValStringRequired("mchNo");
                // payOrder.setMchNo(mchNo);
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

    /**
     * @author: zx
     * @date: 2022/5/23 17:15
     * @describe: 统计数据修复
     */
    @PreAuthorize("hasAuthority('ENT_STATISTIC_REPAIR')")
    @PostMapping
    public ApiRes repair() {
        String repairDate = getValString("repairDate");
        String mchNo = getValString("mchNo");

        Date beginRepairDate; // 开始日期
        Date endRepairDate; // 结束日期
        if (StringUtils.isBlank(repairDate)) {
            PayOrder payOrder = payOrderService.getOne(PayOrder.gw().orderByAsc(PayOrder::getCreatedAt).last("limit 1"));
            if (payOrder == null) {
                throw new BizException("无可修复订单数据");
            }
            beginRepairDate = DateUtil.beginOfDay(payOrder.getCreatedAt());
            endRepairDate = DateUtil.endOfDay(DateUtil.yesterday());
        }else {
            String[] repairDateSplit = repairDate.split(",");
            beginRepairDate = DateUtil.parseDate(repairDateSplit[0]);
            endRepairDate = DateUtil.parseDate(repairDateSplit[1]);
        }

        // 查询是否存在进行中的数据修复任务
        List<StatsTaskRecord> list = statsTaskRecordService.list(StatsTaskRecord.gw()
                .eq(StatsTaskRecord::getTaskType, StatsTaskRecord.TASK_TYPE_REPAIR)
                .eq(StatsTaskRecord::getState, StatsTaskRecord.TASK_STATE_ING)
        );
        if (CollUtil.isNotEmpty(list)) {
            throw new BizException("请等待上次数据修复任务完成，再执行新任务");
        }

        // 数据修复任务记录 初始化
        Long taskId = statsTaskRecordService.initTask(StatsTaskRecord.TASK_TYPE_REPAIR, beginRepairDate, endRepairDate);

        // 异步执行
        statsTaskRecordService.repairStats(taskId, beginRepairDate, endRepairDate, mchNo);

        return ApiRes.ok();
    }

}
