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
package com.jeequan.jeepay.pay.service;

import cn.hutool.core.date.DateUtil;
import com.jeequan.jeepay.db.entity.StatsTaskRecord;
import com.jeequan.jeepay.service.impl.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Date;

/***
* 退款处理通用逻辑
*
* @author jmdhappy
* @site https://www.jeequan.com
* @date 2021/9/25 23:50
*/
@Service
@Slf4j
public class StatisticsService {

    @Autowired private StatsTradeService statsTradeService;
    @Autowired private StatsChannelService statsChannelService;
    @Autowired private StatsPayWayService statsPayWayService;
    @Autowired private StatsDeviceService statsDeviceService;
    @Autowired private StatsTaskRecordService statsTaskRecordService;


    /** 处理数据统计任务 **/
    @Async
    public void doStats(Date beginDate, Date endDate) {
        String beginDateStr = DateUtil.formatDate(beginDate);
        log.info("开始处理统计数据，日期：{}", beginDateStr);

        // 数据修复任务记录 初始化
        Long taskId = statsTaskRecordService.initTask(StatsTaskRecord.TASK_TYPE_CRON, beginDate, endDate);

        try {
            statsTradeService.handleStats(beginDate, endDate);

            statsChannelService.handleStats(beginDate, endDate);

            statsPayWayService.handleStats(beginDate, endDate);

            statsDeviceService.handleStats(beginDate, endDate);

            statsTaskRecordService.updateSuccess(taskId, null);

            log.info("完成处理统计数据，日期：{}", beginDateStr);
        }catch (Exception e) {

            statsTaskRecordService.updateFail(taskId, "数据统计定时任务异常：" + e.getMessage());
            log.info("统计数据处理失败，日期：{}", beginDateStr);
        }
    }

}
