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
package com.jeequan.jeepay.mgr.ctrl.merchant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.params.shengpay.ShengpayIsvsubMchParams;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.ChannelRequestHistory;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.ChannelRequestHistoryService;
import com.jeequan.jeepay.thirdparty.service.ConfigContextQueryService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

/** 
 * 渠道请求记录
 * 
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2024/2/29 16:38
 */
@RestController
@RequestMapping("/api/channelRequest")
public class ChannelRequestHistoryController extends CommonCtrl {

    @Autowired private ChannelRequestHistoryService channelRequestHistoryService;

    /**
     * @author: xiaoyu
     * @date: 2024/2/29 16:39
     * @describe: 请求记录列表
     */
    @RequestMapping(value="", method = RequestMethod.GET)
    public ApiRes list() {
        ChannelRequestHistory history = getObject(ChannelRequestHistory.class);

        LambdaQueryWrapper<ChannelRequestHistory> wrapper = ChannelRequestHistory.gw();
        wrapper.eq(history.getState() != null, ChannelRequestHistory::getState, history.getState());
        wrapper.eq(StringUtils.isNotEmpty(history.getAppId()), ChannelRequestHistory::getAppId, history.getAppId());
        wrapper.eq(StringUtils.isNotEmpty(history.getMchNo()), ChannelRequestHistory::getMchNo, history.getMchNo());
        wrapper.eq(StringUtils.isNotEmpty(history.getChannelReqNo()), ChannelRequestHistory::getChannelReqNo, history.getChannelReqNo());
        wrapper.eq(StringUtils.isNotEmpty(history.getChannelReqType()), ChannelRequestHistory::getChannelReqType, history.getChannelReqType());
        wrapper.orderByDesc(ChannelRequestHistory::getCreatedAt);

        // 通道参数查询
        queryChannelParams(history, wrapper);

        IPage<ChannelRequestHistory> pages = channelRequestHistoryService.page(getIPage(true), wrapper);

        return ApiRes.page(pages);
    }


    /**
     * @author: xiaoyu
     * @date: 2024/2/29 16:45
     * @describe: 查看详情
     */
    @RequestMapping(value="/{channelReqNo}", method = RequestMethod.GET)
    public ApiRes detail(@PathVariable("channelReqNo") String channelReqNo) {

        ChannelRequestHistory history = channelRequestHistoryService.getById(channelReqNo);
        if (history == null) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }

        return ApiRes.ok(history);
    }


    /** 渠道特定参数查询 **/
    public void queryChannelParams(ChannelRequestHistory history, LambdaQueryWrapper<ChannelRequestHistory> wrapper) {

        // 如果ifcode、appid不为空且为盛付通，则将子商户号条件赋值
        if (StringUtils.isNotEmpty(history.getIfCode()) && StringUtils.isNotEmpty(history.getAppId()) && StringUtils.isNotEmpty(history.getMchNo())
                && CS.IF_CODE.SHENGPAY.equals(JeepayKit.getIfCodeOrigin(history.getIfCode()))) {

            ConfigContextQueryService configContextQueryService = SpringBeansUtil.getBean(ConfigContextQueryService.class);
            ShengpayIsvsubMchParams mchParams = (ShengpayIsvsubMchParams)configContextQueryService.queryIsvsubMchParams(history.getMchNo(), history.getAppId(), history.getIfCode());
            if (mchParams != null){
                wrapper.eq(ChannelRequestHistory::getSubMchId, mchParams.getSubMchId());
            }
        }

    }
}
