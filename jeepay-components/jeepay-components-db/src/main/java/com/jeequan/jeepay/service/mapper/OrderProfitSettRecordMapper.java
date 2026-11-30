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
package com.jeequan.jeepay.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.db.entity.OrderProfitSettRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * <p>
 * 订单分润结算记录 Mapper 接口
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-03-22
 */
public interface OrderProfitSettRecordMapper extends BaseMapper<OrderProfitSettRecord> {

    /** 查询需要结算的 支付订单号列表 */
    IPage<String> queryWaitSettPayOrderIdList(IPage<?> page, @Param("errorOrderIdList") List<String> errorOrderIdList);

    /** 查询分润情况 **/
    List<OrderProfitSettRecord> queryOrderProfitSum(@Param("payOrderId") String payOrderId, @Param("infoId") String infoId, @Param("infoType") String infoType);

    /** 查询代理商分润 **/
    List<Map<String, Object>> selectAgentProfit(@Param("param") Map<String, Object> paramMap);

}
