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
package com.jeequan.jeepay.thirdparty.service;

import cn.hutool.core.bean.BeanUtil;
import com.jeequan.jeepay.core.entity.PayOrder;
import com.jeequan.jeepay.core.entity.PayOrderDivisionRefundRecord;
import com.jeequan.jeepay.core.entity.RefundOrder;
import com.jeequan.jeepay.core.interfaces.IBizOrderQueryService;
import com.jeequan.jeepay.db.entity.PayOrderDivisionRecord;
import com.jeequan.jeepay.service.impl.PayOrderDivisionRecordService;
import com.jeequan.jeepay.service.impl.PayOrderDivisionRefundRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;


@Slf4j
@Service
public class BizOrderQueryService implements IBizOrderQueryService {

    @Autowired private PayOrderDivisionRecordService payOrderDivisionRecordService;
    @Autowired private PayOrderDivisionRefundRecordService payOrderDivisionRefundRecordService;


    @Override
    public List<PayOrderDivisionRefundRecord> queryPayOrderRefundDivisionRefundRecordList(RefundOrder refundOrder, PayOrder payOrder) {

        List<PayOrderDivisionRefundRecord> result = new ArrayList<>();


        // 查询订单是否包含分账成功的账号
        List<PayOrderDivisionRecord> recordList = payOrderDivisionRecordService.list(PayOrderDivisionRecord.gw()
                .eq(PayOrderDivisionRecord::getPayOrderId, refundOrder.getPayOrderId())
                .eq(PayOrderDivisionRecord::getState, PayOrderDivisionRecord.STATE_SUCCESS)
        );

        // 不包含分账订单
        if(recordList.isEmpty()){
            return result;
        }

        // 遍历分账记录
        for (PayOrderDivisionRecord record : recordList) {

            com.jeequan.jeepay.db.entity.RefundOrder refundOrderByDB = new com.jeequan.jeepay.db.entity.RefundOrder();
            BeanUtil.copyProperties(refundOrder, refundOrderByDB);

            com.jeequan.jeepay.db.entity.PayOrder payOrderByDB = new com.jeequan.jeepay.db.entity.PayOrder();
            BeanUtil.copyProperties(payOrder, payOrderByDB);

            result.add(payOrderDivisionRefundRecordService.genRecord(record, refundOrderByDB, payOrderByDB));
        }

        return result;
    }
}
