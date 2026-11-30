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
package com.jeequan.jeepay.mgr.ctrl.account;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.db.entity.InfoAccountHistory;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.InfoAccountHistoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 钱包流水
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/3/23 14:20
 */
@RestController
@RequestMapping("/api/accountHistory")
public class InfoAccountHistoryController extends CommonCtrl {

    @Autowired private InfoAccountHistoryService infoAccountHistoryService;

    /**
     * @author: xiaoyu
     * @date: 2022/3/23 14:34
     * @describe: 钱包流水
     */
    @PreAuthorize("hasAuthority('ENT_ACCOUNT_HISTORY_LIST')")
    @GetMapping
    public ApiRes list() {

        InfoAccountHistory history = getObject(InfoAccountHistory.class);
        IPage<InfoAccountHistory> pages = infoAccountHistoryService.listByPage(getIPage(), history);
        return ApiRes.page(pages);
    }

    /**
     * @author: xiaoyu
     * @date: 2022/3/23 14:34
     * @describe: 钱包流水详情
     */
    @PreAuthorize("hasAuthority('ENT_ACCOUNT_HISTORY_VIEW')")
    @GetMapping("/{hid}")
    public ApiRes detail(@PathVariable("hid") String hid) {
        return ApiRes.ok(infoAccountHistoryService.getById(hid));
    }

}
