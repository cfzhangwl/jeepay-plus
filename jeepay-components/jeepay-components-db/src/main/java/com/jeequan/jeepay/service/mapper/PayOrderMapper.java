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
import com.jeequan.jeepay.db.entity.PayOrder;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * <p>
 * 支付订单表 Mapper 接口
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-04-27
 */
public interface PayOrderMapper extends BaseMapper<PayOrder> {

    Map payCount(@Param("param") Map param, @Param("allAgentNoList") List<String> allAgentNoList);

    Map payOrderCount(@Param("param") Map param, @Param("allAgentNoList") List<String> allAgentNoList);

    List<Map> payTypeCount(Map param);

    List<Map> selectOrderCount(Map param);

    /** 更新订单退款金额和次数 **/
    int updateRefundAmountAndCount(@Param("payOrderId") String payOrderId, @Param("currentRefundAmount") Long currentRefundAmount);

    /** 商户数据统计列表 **/
    List<Map> countListByMch(@Param("param") HashMap<String, Object> param, @Param("allAgentNoList") List<String> allAgentNoList);

    /** 商户数据统计总数 **/
    Long countByMch(@Param("param") HashMap<String, Object> param, @Param("allAgentNoList") List<String> allAgentNoList);

    /** 商户门店数据统计列表 **/
    List<Map> countListByStore(@Param("param") HashMap<String, Object> param);

    /** 商户门店数据统计总数 **/
    Long countByStore(@Param("param") HashMap<String, Object> param);

    /** 商户支付方式数据统计列表 **/
    List<Map> countListByWayCode(@Param("param") HashMap<String, Object> param);

    /** 商户支付方式数据统计总数 **/
    Long countByWayCode(@Param("param") HashMap<String, Object> param);

    /** 商户支付类型数据统计列表 **/
    List<Map> countListByWayCodeType(@Param("param") HashMap<String, Object> param);

    /** 商户支付类型数据统计总数 **/
    Long countByWayCodeType(@Param("param") HashMap<String, Object> param);

    /**交易报表统计列表 **/
    List<Map> countListByTransaction(@Param("param") HashMap<String, Object> param, @Param("allAgentNoList") List<String> allAgentNoList);

    /**交易报表统计总数 **/
    Long countByTransaction(@Param("param") HashMap<String, Object> param, @Param("allAgentNoList") List<String> allAgentNoList);

    /**代理商统计列表 **/
    List<Map> countListByAgent(@Param("param") HashMap<String, Object> param, @Param("allAgentNoList") List<String> allAgentNoList);

    /**代理商统计总数 **/
    Long countByAgent(@Param("param") HashMap<String, Object> param, @Param("allAgentNoList") List<String> allAgentNoList);

    /**服务商统计列表 **/
    List<Map> countListByIsv(@Param("param") HashMap<String, Object> param);

    /**服务商统计总数 **/
    Long countByIsv(@Param("param") HashMap<String, Object> param);

    /**通道统计列表 **/
    List<Map> countListByChannel(@Param("param") HashMap<String, Object> param);

    /**通道统计总数 **/
    Long countByChannel(@Param("param") HashMap<String, Object> param);

    /**设备统计总数 **/
    Long countByDevice(@Param("param") HashMap<String, Object> paramsMap, @Param("allAgentNoList") List<String> agentSubList);

    /**通道统计总数 **/
    List<Map> countListByDevice(@Param("param") HashMap<String, Object> paramsMap, @Param("allAgentNoList") List<String> agentSubList);

    /** 商户数据统计总计 **/
    Map totalByMch(@Param("param") HashMap<String, Object> param, @Param("allAgentNoList") List<String> allAgentNoList);

    /** 商户门店数据统计总计 **/
    Map totalByStore(@Param("param") HashMap<String, Object> param);

    /** 商户支付方式数据统计总计 **/
    Map totalByWayCode(@Param("param") HashMap<String, Object> param);

    /** 商户支付类型数据统计总计 **/
    Map totalByWayCodeType(@Param("param") HashMap<String, Object> param);

    /** 交易报表统计总计 **/
    Map totalByTransaction(@Param("param") HashMap<String, Object> param, @Param("allAgentNoList") List<String> allAgentNoList);

    /** 代理商统计总计 **/
    Map totalByAgent(@Param("param") HashMap<String, Object> param, @Param("allAgentNoList") List<String> allAgentNoList);

    /** 服务商统计总计 **/
    Map totalByIsv(@Param("param") HashMap<String, Object> param);

    /** 通道统计总计 **/
    Map totalByChannel(@Param("param") HashMap<String, Object> param);

    /** 设备统计总计 **/
    Map totalByDevice(@Param("param") HashMap<String, Object> param, @Param("allAgentNoList") List<String> allAgentNoList);

    /** 查询出： 支付成功的订单 && 分润数据不存在的 订单号。 （问题订单待修复）  **/
    List<PayOrder> selectSuccessOrderWithProfitIsNull(@Param("endDate") Date endDate);

    /** 数据统计补充任务 定时任务  查询【日切支付成功的订单】 */
    IPage<String> selectStatsAutoRepairKeys(IPage page, @Param("param") Map<String, Object> paramsMap);

    /** 子商户收款金额统计 **/
    Long countTotalAmountBySubMchId(Map<String, Object> params);
}
