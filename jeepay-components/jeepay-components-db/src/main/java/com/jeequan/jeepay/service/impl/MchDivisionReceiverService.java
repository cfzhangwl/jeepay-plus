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
package com.jeequan.jeepay.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.db.entity.MchDivisionReceiver;
import com.jeequan.jeepay.service.mapper.MchDivisionReceiverMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 * 商户分账接收者账号绑定关系表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-08-19
 */
@Service
public class MchDivisionReceiverService extends ServiceImpl<MchDivisionReceiverMapper, MchDivisionReceiver> {

    @Autowired private MchInfoService mchInfoService;

    public IPage<MchDivisionReceiver> listByPage(IPage iPage, MchDivisionReceiver queryObject) {

        LambdaQueryWrapper<MchDivisionReceiver> condition = MchDivisionReceiver.gw();
        if (StringUtils.isNotEmpty(queryObject.getMchNo())) {
            condition.eq(MchDivisionReceiver::getMchNo, queryObject.getMchNo());
        }

        if(queryObject.getReceiverId() != null){
            condition.eq(MchDivisionReceiver::getReceiverId, queryObject.getReceiverId());
        }

        if(StringUtils.isNotEmpty(queryObject.getReceiverAlias())){
            condition.like(MchDivisionReceiver::getReceiverAlias, queryObject.getReceiverAlias());
        }

        if(StringUtils.isNotEmpty(queryObject.getAppId())){
            condition.like(MchDivisionReceiver::getAppId, queryObject.getAppId());
        }

        if(queryObject.getState() != null){
            condition.eq(MchDivisionReceiver::getState, queryObject.getState());
        }

        condition.eq(StringUtils.isNotEmpty(queryObject.getIfCode()), MchDivisionReceiver::getIfCode, queryObject.getIfCode());

        // 扩展员仅查询自己的数据
        condition.in(queryObject.extv().getLong("queryEpUserMchList") != null, MchDivisionReceiver::getMchNo, mchInfoService.queryEpUserMchList(queryObject.extv().getLong("queryEpUserMchList")));

        //时间倒序
        condition.orderByDesc(MchDivisionReceiver::getCreatedAt);

        return page(iPage, condition);
    }
}
