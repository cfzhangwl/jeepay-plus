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
package com.jeequan.jeepay.mgr.ctrl.order;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jeequan.jeepay.components.mq.model.ZftSettOrderMQ;
import com.jeequan.jeepay.components.mq.vender.IMQSender;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.PayAlizftSettRecord;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.PayAlizftSettRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 直付通 二级商户结算记录
 *
 * @author yr
 * @site https://www.jeequan.com
 * @date 2023-09-04 10:15
 */
@Slf4j
@RestController
@RequestMapping("/api/zftSettRecords")
public class PayAlizftSettRecordController extends CommonCtrl {

    @Autowired private PayAlizftSettRecordService settRecordService;
    @Autowired private IMQSender mqSender;

    /**
     * @author: yr
     * @date: 2023-09-04 10:15
     * @describe: 直付通结算记录列表
     */
    @PreAuthorize("hasAuthority('ENT_ZFT_SETT_RECORD_LIST')")
    @RequestMapping(value="", method = RequestMethod.GET)
    public ApiRes list() {
        PayAlizftSettRecord settRecord = getObject(PayAlizftSettRecord.class);
        IPage<PayAlizftSettRecord> pages = settRecordService.listByPage(getIPage(true), settRecord);
        return ApiRes.page(pages);
    }

    /**
     * @author: yr
     * @date: 2023-09-04 10:15
     * @describe: 直付通结算记录列表
     */
    @PreAuthorize("hasAuthority('ENT_ZFT_SETT_RECORD_VIEW')")
    @RequestMapping(value="/{recordId}", method = RequestMethod.GET)
    public ApiRes detail(@PathVariable("recordId") Long recordId) {
        PayAlizftSettRecord settRecord = settRecordService.getById(recordId);
        if (settRecord == null) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }
        return ApiRes.ok(settRecord);
    }

    /**
     * @author: zx
     * @date: 2023-09-27 10:15
     * @describe: 直付通结算  批量结算
     */
    @PreAuthorize("hasAuthority('ENT_ZFT_SETT_RECORD_LIST')")
    @PostMapping("/batchSett")
    public ApiRes batchSett() {
        PayAlizftSettRecord settRecord = getObject(PayAlizftSettRecord.class);

        int pageSize = 500; //每次查询数量
        int currentPageIndex = 1; //当前页码

        while(true){

            try {
                IPage<PayAlizftSettRecord> pages = settRecordService.listByPage(new Page(currentPageIndex, pageSize), settRecord);
                if(pages == null || pages.getRecords().isEmpty()){
                    break;
                }

                // 筛选结算失败的订单，修改为带重试状态
                List<Long> failIdList = pages.getRecords().stream()
                        .filter(item -> item.getState() == PayAlizftSettRecord.ZFT_SETT_STATUS_FAIL)
                        .map(PayAlizftSettRecord::getId)
                        .collect(Collectors.toList());
                if (CollUtil.isNotEmpty(failIdList)) {
                    settRecordService.update(new LambdaUpdateWrapper<PayAlizftSettRecord>()
                            .set(PayAlizftSettRecord::getState, PayAlizftSettRecord.ZFT_SETT_STATUS_WAIT_RETRY)
                            .in(PayAlizftSettRecord::getId, failIdList)
                    );
                }

                for(PayAlizftSettRecord record: pages.getRecords()){
                    mqSender.send(ZftSettOrderMQ.build(record.getId()));
                }

                // 已经到达页码最大量，无需再次查询
                if(pages.getPages() <= currentPageIndex){
                    break;
                }
                currentPageIndex++;

            } catch (Exception e) { //出现异常，直接退出，避免死循环。
                log.error("error", e);
                break;
            }

        }

        return ApiRes.ok();
    }

}
