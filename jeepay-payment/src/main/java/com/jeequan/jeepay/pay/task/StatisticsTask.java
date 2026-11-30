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

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.jeequan.jeepay.pay.service.StatisticsService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;

/***
* 数据统计 定时任务
*
* @author zx
* @site https://www.jeequan.com
* @date 2022/12/19 14:12
*/
@Slf4j
@Component
public class StatisticsTask {

    @Autowired private StatisticsService statisticsService;

    @XxlJob("statisticsTaskHandler")
    public void start() {
        log.info("开始【处理数据统计任务】");

        // 当前时间
        DateTime now = DateUtil.date();
        DateTime yesterday = DateUtil.offsetDay(now, -1);

        Date beginDate = DateUtil.beginOfDay(yesterday);
        Date endDate = DateUtil.endOfDay(yesterday);
        log.info("【处理数据统计任务】统计日期: {}", DateUtil.formatDate(beginDate));

        statisticsService.doStats(beginDate, endDate);
    }

}
