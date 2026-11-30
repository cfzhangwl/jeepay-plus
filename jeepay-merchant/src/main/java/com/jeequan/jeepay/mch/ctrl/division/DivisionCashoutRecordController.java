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
package com.jeequan.jeepay.mch.ctrl.division;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.ChannelAccountCashoutRecord;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.ChannelAccountCashoutRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

/***
* 渠道提现记录管理类（分账接收方的提现记录）
*
* @author yr
* @site https://www.jeequan.com
* @date 2024/11/13 16:45
*/
@RestController
@RequestMapping("/api/division/cashouts")
public class DivisionCashoutRecordController extends CommonCtrl {

    @Autowired private ChannelAccountCashoutRecordService channelAccountCashoutRecordService;

    @PreAuthorize("hasAuthority('ENT_DIVISION_CASHOUT_RECORD_LIST')")
    @RequestMapping(value="", method = RequestMethod.GET)
    public ApiRes list() {
        ChannelAccountCashoutRecord queryRecord = getObject(ChannelAccountCashoutRecord.class);
        queryRecord.setMchNo(getCurrentMchNo());
        IPage<ChannelAccountCashoutRecord> pages = channelAccountCashoutRecordService.listByPage(getIPage(), queryRecord);
        setIfName(pages.getRecords());
        return ApiRes.page(pages);
    }


    @PreAuthorize("hasAuthority('ENT_DIVISION_CASHOUT_RECORD_VIEW')")
    @RequestMapping(value="/{rid}", method = RequestMethod.GET)
    public ApiRes detail(@PathVariable("rid") String rid) {
        return ApiRes.ok(channelAccountCashoutRecordService.getById(rid));
    }

    /** 将分账接收方提现列表中，提现状态为失败的记录进行 补单 同步 **/
    @MethodLog(remark = "分账接收方提现失败补单")
    @PreAuthorize("hasAuthority('ENT_DIVISION_CASHOUT_RECORD_REISSUE')")
    @RequestMapping(value="reissue/{rid}", method = RequestMethod.PUT)
    public ApiRes reissue(@PathVariable("rid") String rid) {
        ChannelAccountCashoutRecord cashoutRecord = channelAccountCashoutRecordService.getById(rid);
        if (cashoutRecord == null) {
            throw new BizException(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }
        if (cashoutRecord.getState() != ChannelAccountCashoutRecord.CASHOUT_STATE_FAIL) {
            throw new BizException("请操作提现失败的记录");
        }
        channelAccountCashoutRecordService.queryDivisionCashoutResult(cashoutRecord, true, true);
        return ApiRes.ok();
    }

    /** 将分账接收方提现列表中，提现状态为失败的记录进行 批量补单 异步 **/
    @MethodLog(remark = "分账接收方提现失败批量补单")
    @PreAuthorize("hasAuthority('ENT_DIVISION_CASHOUT_RECORD_REISSUE')")
    @RequestMapping(value="reissue", method = RequestMethod.PUT)
    public ApiRes batchReissue() {
        String selectedIds = getValStringRequired("selectedIds");

        List<String> ridList = Arrays.asList(selectedIds.split(","));
        List<ChannelAccountCashoutRecord> result = channelAccountCashoutRecordService.list(ChannelAccountCashoutRecord.gw().in(ChannelAccountCashoutRecord::getRid, ridList));
        if (result.isEmpty()) {
            return ApiRes.ok();
        }
        SpringBeansUtil.getBean(DivisionCashoutRecordController.class).batchReissueTask(result);
        return ApiRes.ok();
    }

    /** 异步处理批量补单任务 **/
    @Async
    public void batchReissueTask(List<ChannelAccountCashoutRecord> cashoutRecordList) {
        for (ChannelAccountCashoutRecord record : cashoutRecordList) {
            channelAccountCashoutRecordService.queryDivisionCashoutResult(record, false, false);
        }
    }
}
