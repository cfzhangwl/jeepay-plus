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

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.mchconfig.MchDivisionConfig;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.core.utils.DateKit;
import com.jeequan.jeepay.db.config.dynamic.DataSourceSwitch;
import com.jeequan.jeepay.db.config.dynamic.DynamicDataSource;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.service.mapper.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * <p>
 * 支付订单表 服务实现类
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-04-27
 */
@Slf4j
@Service
public class PayOrderService extends ServiceImpl<PayOrderMapper, PayOrder> {

    @Autowired private PayOrderMapper payOrderMapper;
    @Autowired private MchInfoMapper mchInfoMapper;
    @Autowired private IsvInfoMapper isvInfoMapper;
    @Autowired private AgentInfoMapper agentInfoMapper;
    @Autowired private PayOrderDivisionRecordMapper payOrderDivisionRecordMapper;
    @Autowired private StatsTradeMapper statsTradeMapper;
    @Autowired private StatsPayWayMapper statsPayWayMapper;
    @Autowired private StatsTradeService statsTradeService;
    @Autowired private PayInterfaceConfigService payInterfaceConfigService;
    @Autowired private MchInfoService mchInfoService;

    /** 更新订单状态  【订单生成】 --》 【支付中】 **/
    public boolean updateInit2Ing(String payOrderId, PayOrder payOrder){

        PayOrder updateRecord = new PayOrder();
        updateRecord.setState(PayOrder.STATE_ING);

        //同时更新， 未确定 --》 已确定的其他信息。  如支付接口的确认、 费率的计算。
        updateRecord.setIfCode(payOrder.getIfCode());
        updateRecord.setWayCode(payOrder.getWayCode());
        updateRecord.setWayCodeType(payOrder.getWayCodeType());
        updateRecord.setMchFeeRate(payOrder.getMchFeeRate());
        updateRecord.setMchFeeAmount(payOrder.getMchFeeAmount());
        updateRecord.setMchOrderFeeAmount(payOrder.getMchOrderFeeAmount());
        updateRecord.setChannelUser(payOrder.getChannelUser());
        updateRecord.setChannelOrderNo(payOrder.getChannelOrderNo());
        updateRecord.setDivisionMode(payOrder.getDivisionMode()); // 分账模式更新。

        // 服务商机构号或子商户号
        updateRecord.setChannelIsvNo(payOrder.getChannelIsvNo());
        updateRecord.setChannelMchNo(payOrder.getChannelMchNo());

        // 目前只有邮储需要这个字段值
        if (payOrder.getChannelBizData() != null ){
            updateRecord.setChannelBizData(payOrder.getChannelBizData());
        }

        return update(updateRecord, new LambdaUpdateWrapper<PayOrder>()
                .eq(PayOrder::getPayOrderId, payOrderId).eq(PayOrder::getState, PayOrder.STATE_INIT));
    }

    /** 更新订单状态  【支付中】 --》 【支付成功】 **/
    public boolean updateIng2Success(String payOrderId, String channelOrderNo, String channelUserId, String platformOrderNo, String platformMchOrderNo){

        PayOrder updateRecord = new PayOrder();
        updateRecord.setState(PayOrder.STATE_SUCCESS);
        updateRecord.setChannelOrderNo(channelOrderNo);
        updateRecord.setChannelUser(channelUserId);
        updateRecord.setSuccessTime(new Date());
        updateRecord.setPlatformOrderNo(StringUtils.isBlank(platformOrderNo) ? channelOrderNo : platformOrderNo); // 支付凭证上交易单号(微信、支付宝等交易单号)
        updateRecord.setPlatformMchOrderNo(StringUtils.isBlank(platformMchOrderNo) ? payOrderId : platformMchOrderNo); // 支付凭证上商户单号(微信、支付宝等商户单号)

        return update(updateRecord, new LambdaUpdateWrapper<PayOrder>()
                .eq(PayOrder::getPayOrderId, payOrderId).eq(PayOrder::getState, PayOrder.STATE_ING));
    }


    /** 更新订单状态  【支付中】 --》 【支付失败】 **/
    public boolean updateIng2Fail(String payOrderId, String channelOrderNo, String channelUserId, String channelErrCode, String channelErrMsg){

        PayOrder updateRecord = new PayOrder();
        updateRecord.setState(PayOrder.STATE_FAIL);
        updateRecord.setErrCode(channelErrCode);
        updateRecord.setErrMsg(StringUtils.substring(channelErrMsg,0, 256));
        updateRecord.setChannelOrderNo(channelOrderNo);
        updateRecord.setChannelUser(channelUserId);

        return update(updateRecord, new LambdaUpdateWrapper<PayOrder>()
                .eq(PayOrder::getPayOrderId, payOrderId).eq(PayOrder::getState, PayOrder.STATE_ING));
    }


    /** 更新订单状态  【支付中】 --》 【支付成功/支付失败】 **/
    public boolean updateIng2SuccessOrFail(String payOrderId, Byte updateState, String channelOrderNo, String channelUserId,
                                           String channelErrCode, String channelErrMsg, String platformOrderNo, String platformMchOrderNo){

        if(updateState == PayOrder.STATE_ING){
            return true;
        }else if(updateState == PayOrder.STATE_SUCCESS){
            return updateIng2Success(payOrderId, channelOrderNo, channelUserId, platformOrderNo, platformMchOrderNo);
        }else if(updateState == PayOrder.STATE_FAIL){
            return updateIng2Fail(payOrderId, channelOrderNo, channelUserId, channelErrCode, channelErrMsg);
        }
        return false;
    }

    /** 更新订单状态  【订单生成】 --》 【订单关闭】 **/
    public boolean updateInit2Close(String payOrderId){

        PayOrder updateRecord = new PayOrder();
        updateRecord.setState(PayOrder.STATE_CLOSED);

        return update(updateRecord, new LambdaUpdateWrapper<PayOrder>()
                .eq(PayOrder::getPayOrderId, payOrderId).eq(PayOrder::getState, PayOrder.STATE_INIT));
    }

    /** 更新订单状态  【支付中】 --》 【订单关闭】 **/
    public boolean updateIng2Close(String payOrderId){

        PayOrder updateRecord = new PayOrder();
        updateRecord.setState(PayOrder.STATE_CLOSED);

        return update(updateRecord, new LambdaUpdateWrapper<PayOrder>()
                .eq(PayOrder::getPayOrderId, payOrderId).eq(PayOrder::getState, PayOrder.STATE_ING));
    }

    /** 更新订单状态  【支付中】 --》 【订单关闭】 **/
    public boolean updateClose2Ing(String payOrderId) {
        PayOrder updateRecord = new PayOrder();
        updateRecord.setState(PayOrder.STATE_ING);

        return update(updateRecord, new LambdaUpdateWrapper<PayOrder>()
                .eq(PayOrder::getPayOrderId, payOrderId).eq(PayOrder::getState, PayOrder.STATE_CLOSED));
    }

    /** 查询商户订单 **/
    public PayOrder queryMchOrder(String mchNo, String payOrderId, String mchOrderNo){

        if(StringUtils.isNotEmpty(payOrderId)){
            return getOne(PayOrder.gw().eq(PayOrder::getMchNo, mchNo).eq(PayOrder::getPayOrderId, payOrderId));
        }else if(StringUtils.isNotEmpty(mchOrderNo)){
            return getOne(PayOrder.gw().eq(PayOrder::getMchNo, mchNo).eq(PayOrder::getMchOrderNo, mchOrderNo));
        }else{
            return null;
        }
    }


    public Map payCount(String mchNo, String agentNo, String topAgentNo, String storeId, Byte state,
                        Byte refundState, String dayStart, String dayEnd, String epUserId, List<Long> storeIdList) {
        return payCount(mchNo, agentNo, topAgentNo, storeId, state, refundState, dayStart, dayEnd, epUserId, storeIdList, null);
    }

    public Map payCount(String mchNo, String agentNo, String topAgentNo, String storeId, Byte state,
                        Byte refundState, String dayStart, String dayEnd, String epUserId, List<Long> storeIdList, List<String> agentSubList) {
        HashMap<String, Object> param = new HashMap();
        if (state != null) {
            param.put("state", state);
        }
        if (refundState != null) {
            param.put("refundState", refundState);
        }
        if (StrUtil.isNotBlank(mchNo)) {
            param.put("mchNo", mchNo);
        }
        if (StrUtil.isNotBlank(agentNo)) {
            param.put("agentNo", agentNo);
        }
        if (StrUtil.isNotBlank(topAgentNo)) {
            param.put("topAgentNo", topAgentNo);
        }
        if (StrUtil.isNotBlank(storeId)) {
            param.put("storeId", storeId);
        }
        if (StrUtil.isNotBlank(epUserId)) {
            param.put("epUserId", epUserId);
        }
        if (StrUtil.isNotBlank(dayStart)) {
            param.put("createTimeStart", dayStart);
        }
        if (StrUtil.isNotBlank(dayEnd)) {
            param.put("createTimeEnd", dayEnd);
        }
        param.put("storeIdList", storeIdList);

        return payOrderMapper.payCount(param, agentSubList);
    }

    public List<Map> payTypeCount(String mchNo, String storeId, List<String> agentSubList,
                                  Byte state, Byte refundState, String dayStart, String dayEnd, List<Long> storeIdList, String dateRange, Long epuserUid) {
        Map param = new HashMap<>();
        if (state != null) {
            param.put("state", state);
        }
        if (refundState != null) {
            param.put("refundState", refundState);
        }
        if (StrUtil.isNotBlank(mchNo)) {
            param.put("mchNo", mchNo);
        }
        if (StrUtil.isNotBlank(storeId)) {
            param.put("storeId", storeId);
        }
        if (CollUtil.isNotEmpty(agentSubList)) {
            param.put("agentSubList", agentSubList);
        }
        if (StrUtil.isNotBlank(dayStart)) {
            param.put("createTimeStart", dayStart);
        }
        if (StrUtil.isNotBlank(dayEnd)) {
            param.put("createTimeEnd", dayEnd);
        }
        param.put("storeIdList", storeIdList);

        // 扩展员仅查询自己的数据
        if (epuserUid != null) {
            param.put("epuserUid", epuserUid);
        }

        List<Map> otherList = new ArrayList<>();
        List<Map> todayList = new ArrayList<>();

        // left-包含今天，right-包含其他日期
        MutablePair<Boolean, Boolean> mutablePair = statsTradeService.parseQueryDate(dateRange);

        DateTime today = DateUtil.date(); // 当前时间

        // 含其他日期
        if (mutablePair.right) {
            otherList = statsPayWayMapper.payTypeCount(param);

            // 含今日
            if (mutablePair.left) {
                param.put("createTimeStart", DateUtil.beginOfDay(today));
                param.put("createTimeEnd", DateUtil.endOfDay(today));
                todayList = payOrderMapper.payTypeCount(param);

                if (CollUtil.isEmpty(otherList)) {
                    return todayList;
                }

                for (Map otherMap : otherList) {
                    Iterator<Map> iterator = todayList.iterator();
                    while (iterator.hasNext()) {
                        Map todayMap = iterator.next();
                        if (todayMap.get("wayType").equals(otherMap.get("wayType"))) {
                            otherMap.put("typeCount", ((BigDecimal)otherMap.get("typeCount")).add(new BigDecimal((long)todayMap.get("typeCount"))));
                            otherMap.put("typeAmount", ((BigDecimal)otherMap.get("typeAmount")).add((BigDecimal)todayMap.get("typeAmount")));

                            iterator.remove();
                        }
                    }
                }
                if (CollUtil.isNotEmpty(todayList)) {
                    otherList.addAll(todayList);
                }
            }
        }
        // 不含其他日期，含今天
        else if (mutablePair.left) {
            param.put("createTimeStart", DateUtil.beginOfDay(today));
            param.put("createTimeEnd", DateUtil.endOfDay(today));
            todayList = payOrderMapper.payTypeCount(param);
            return todayList;
        }

        return otherList;
    }

    /** 更新订单为 超时状态 **/
    public Integer updateOrderExpired(){

        PayOrder payOrder = new PayOrder();
        payOrder.setState(PayOrder.STATE_CLOSED);

        return baseMapper.update(payOrder,
                PayOrder.gw()
                        .in(PayOrder::getState, Arrays.asList(PayOrder.STATE_INIT, PayOrder.STATE_ING))
                        .le(PayOrder::getExpiredTime, new Date())
        );
    }

    /** 更新订单 通知状态 --> 已发送 **/
    public int updateNotifySent(String payOrderId){
        PayOrder payOrder = new PayOrder();
        payOrder.setNotifyState(CS.YES);
        payOrder.setPayOrderId(payOrderId);
        return baseMapper.updateById(payOrder);
    }

    /** 首页支付统计 **/
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public JSONObject mainPagePayCount(String mchNo, List<String> agentSubList, JSONObject paramJSON) {
        String dateRange = paramJSON.getString("queryDateRange");
        String storeId = paramJSON.getString("storeId");
        if (StringUtils.isEmpty(dateRange)) {
            dateRange = "near2now_30";
        }
        // 获取查询时间请求参数  [开始时间,  结束时间]
        Date[] queryDateRangeArray = DateKit.getQueryDateRange(dateRange);
        String createdStart = DateUtil.formatDateTime(queryDateRangeArray[0]);
        String createdEnd = DateUtil.formatDateTime(queryDateRangeArray[1]);

        Map<String, Object> param = new HashMap<>(); // 条件参数
        // 计算两时间间隔天数
        int daySpace = Math.toIntExact(DateUtil.betweenDay(DateUtil.parseDate(createdStart), DateUtil.parseDate(createdEnd), true));

        if (StrUtil.isNotBlank(mchNo)) {
            param.put("mchNo", mchNo);
        }
        if (StrUtil.isNotBlank(storeId)) {
            param.put("storeId", storeId);
        }
        if (CollUtil.isNotEmpty(agentSubList)) {
            param.put("agentSubList", agentSubList);
        }
        param.put("createTimeStart", createdStart);
        param.put("createTimeEnd", createdEnd);
        // 门店ID列表
        List<Long> storeIdList = getStoreIdList(paramJSON);
        param.put("storeIdList", storeIdList);

        // 扩展员仅查询自己的数据
        if (paramJSON.getLong("epuserUid") != null) {
            param.put("epuserUid", paramJSON.getLong("epuserUid"));
        }

        // 查询收款的记录
        List<Map> otherList = new ArrayList<>();
        List<Map> todayList = new ArrayList<>();

        // left-包含今天，right-包含其他日期
        MutablePair<Boolean, Boolean> mutablePair = statsTradeService.parseQueryDate(dateRange);

        DateTime today = DateUtil.date(); // 当前时间

        // 含其他日期
        if (mutablePair.right) {
            otherList = statsTradeMapper.selectOrderCount(param);

            // 含今日
            if (mutablePair.left) {
                param.put("createTimeStart", DateUtil.beginOfDay(today));
                param.put("createTimeEnd", DateUtil.endOfDay(today));
                todayList = payOrderMapper.selectOrderCount(param);

                if (CollUtil.isEmpty(otherList)) {
                    return getPayCountResJson(daySpace, createdEnd, todayList);
                }

                for (Map todayMap : todayList) {
                    if (todayMap.get("groupDate").equals(DateUtil.formatDate(today))) {
                        otherList.add(0, todayMap);
                    }
                }
            }
        }
        // 不含其他日期，含今天
        else if (mutablePair.left) {
            param.put("createTimeStart", DateUtil.beginOfDay(today));
            param.put("createTimeEnd", DateUtil.endOfDay(today));
            todayList = payOrderMapper.selectOrderCount(param);
            return getPayCountResJson(daySpace, createdEnd, todayList);
        }

        // 生成前端返回参数类型
        return getPayCountResJson(daySpace, createdEnd, otherList);
    }

    /** 首页支付类型统计 **/
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public ArrayList mainPagePayTypeCount(String mchNo, List<String> agentSubList, JSONObject paramJSON) {
        String dateRange = paramJSON.getString("queryDateRange");
        String storeId = paramJSON.getString("storeId");
        // 获取查询时间请求参数  [开始时间,  结束时间]
        Date[] queryDateRangeArray = DateKit.getQueryDateRange(dateRange);
        String createdStart = DateUtil.formatDateTime(queryDateRangeArray[0]);
        String createdEnd = DateUtil.formatDateTime(queryDateRangeArray[1]);
        // 返回数据列
        ArrayList array = new ArrayList<>();
        // 门店ID列表
        List<Long> storeIdList = getStoreIdList(paramJSON);

        // 统计列表
        List<Map> payCountMap = payTypeCount(mchNo, storeId, agentSubList, PayOrder.STATE_SUCCESS, null, createdStart, createdEnd, storeIdList, dateRange
                ,paramJSON.getLong("epuserUid"));

        // 支付方式名称标注
        for (Map payCount:payCountMap) {

            payCount.put("typeName", CS.PAY_WAY_CODE_TYPE_MAP.get(payCount.get("wayType").toString()));
        }
        array.add(payCountMap);
        return array;
    }

    /** 生成首页交易统计数据类型 **/
    public JSONObject getPayCountResJson(int daySpace, String createdStart, List<Map> payOrderList) {
        // 返回结果
        JSONObject resJson = new JSONObject();
        ArrayList<String> dayArray = new ArrayList<>();
        ArrayList<String> payAmountArray = new ArrayList<>();
        ArrayList<String> refundAmountArray = new ArrayList<>();
        ArrayList<String> payCountArray = new ArrayList<>();

        List<Map> dayList = new ArrayList<>();
        DateTime endDay = DateUtil.parseDateTime(createdStart);
        // 先判断间隔天数 根据天数设置空的list
        for (int i = 0; i <= daySpace ; i++) {
            Map<String, String> map = new HashMap<>();
            String dateFormat = DateUtil.format(DateUtil.offsetDay(endDay, -i), DatePattern.NORM_DATE_PATTERN);
            map.put("date", dateFormat);
            dayList.add(map);
            dayArray.add(dateFormat);
        }
        // 日期倒序排列
        Collections.reverse(dayList);
        Collections.reverse(dayArray);

        for (Map dayMap:dayList) {
            String payAmount = "";
            String refundAmount = "";
            String payCount = "";
            for (Map payOrderMap:payOrderList) {
                if (dayMap.get("date").equals(payOrderMap.get("groupDate"))) {
                    payAmount = payOrderMap.get("payAmount").toString();
                    refundAmount = payOrderMap.get("refundAmount").toString();
                    payCount = payOrderMap.get("payCount").toString();
                }
            }
            if (StringUtils.isEmpty(payAmount)) {
                payAmount = "0";
                refundAmount = "0";
                payCount = "0";
            }
            payAmountArray.add(payAmount);
            refundAmountArray.add(refundAmount);
            payCountArray.add(payCount);
        }
        resJson.put("resDateArr", dayArray);
        resJson.put("resPayAmountArr", payAmountArray);
        resJson.put("resRefAmountArr", refundAmountArray);
        resJson.put("resPayCountArr", payCountArray);

        return resJson;
    }


    /**
     *  计算支付订单商家入账金额
     * 商家订单入账金额 （支付金额 - 手续费 - 退款金额 - 总分账金额） ( 是否扣减手续费取决于商户的配置 )
     * @author terrfly
     * @site https://www.jeequan.com
     * @date 2021/8/26 16:39
     */
    public Long calMchIncomeAmount(PayOrder dbPayOrder, String calBaseAmountType){

        if(StringUtils.isEmpty(calBaseAmountType)){
            calBaseAmountType = MchDivisionConfig.CAL_BASE_AMOUNT_TYPE_INCOME_AMOUNT;
        }

        // 商家订单入账金额
        Long mchIncomeAmount = 0L;

        if(MchDivisionConfig.CAL_BASE_AMOUNT_TYPE_INCOME_AMOUNT.equals(calBaseAmountType)){
            //商家订单入账金额 （支付金额 - 手续费 - 退款金额 - 总分账金额）
            mchIncomeAmount = dbPayOrder.getAmount() - AmountUtil.longValue(dbPayOrder.getMchFeeAmount()) - dbPayOrder.getRefundAmount();

        }else if(MchDivisionConfig.CAL_BASE_AMOUNT_TYPE_ORDER_AMOUNT.equals(calBaseAmountType)){
            //商家订单入账金额 （支付金额 - 退款金额 - 总分账金额）
            mchIncomeAmount = dbPayOrder.getAmount() - dbPayOrder.getRefundAmount();
        }

        //减去已分账金额
        mchIncomeAmount -= payOrderDivisionRecordMapper.sumSuccessDivisionAmount(dbPayOrder.getPayOrderId());

        return mchIncomeAmount <= 0 ? 0 : mchIncomeAmount;

    }

    /**
     * 通用列表查询条件
     * @param iPage
     * @param payOrder
     * @param paramJSON
     * @param wrapper
     * @return
     */
    public IPage<PayOrder> listByPage(IPage iPage, PayOrder payOrder, JSONObject paramJSON, LambdaQueryWrapper<PayOrder> wrapper) {

        wrapper.eq(StringUtils.isNotEmpty(payOrder.getPayOrderId()), PayOrder::getPayOrderId, payOrder.getPayOrderId());
        wrapper.eq(StringUtils.isNotEmpty(payOrder.getMchNo()), PayOrder::getMchNo, payOrder.getMchNo());
        wrapper.eq(StringUtils.isNotEmpty(payOrder.getIsvNo()), PayOrder::getIsvNo, payOrder.getIsvNo());
        wrapper.eq(StringUtils.isNotEmpty(payOrder.getWayCodeType()), PayOrder::getWayCodeType, payOrder.getWayCodeType());
        wrapper.eq(payOrder.getMchType() != null, PayOrder::getMchType, payOrder.getMchType());
        wrapper.eq(StringUtils.isNotEmpty(payOrder.getWayCode()), PayOrder::getWayCode, payOrder.getWayCode());
        wrapper.eq(StringUtils.isNotEmpty(payOrder.getMchOrderNo()), PayOrder::getMchOrderNo, payOrder.getMchOrderNo());
        wrapper.eq(StringUtils.isNotEmpty(payOrder.getChannelOrderNo()), PayOrder::getChannelOrderNo, payOrder.getChannelOrderNo());
        wrapper.eq(payOrder.getNotifyState() != null, PayOrder::getNotifyState, payOrder.getNotifyState());
        wrapper.eq(StringUtils.isNotEmpty(payOrder.getAppId()), PayOrder::getAppId, payOrder.getAppId());
        wrapper.eq(payOrder.getDivisionState() != null, PayOrder::getDivisionState, payOrder.getDivisionState());
        wrapper.eq(payOrder.getDivisionMode() != null, PayOrder::getDivisionMode, payOrder.getDivisionMode());
        wrapper.eq(payOrder.getStoreId() != null, PayOrder::getStoreId, payOrder.getStoreId());
        wrapper.like(StringUtils.isNotEmpty(payOrder.getStoreName()), PayOrder::getStoreName, payOrder.getStoreName());
        wrapper.eq(StringUtils.isNotEmpty(payOrder.getAgentNo()), PayOrder::getAgentNo, payOrder.getAgentNo());
        wrapper.eq(StringUtils.isNotEmpty(payOrder.getIfCode()), PayOrder::getIfCode, payOrder.getIfCode());
        wrapper.eq(StringUtils.isNotEmpty(payOrder.getPlatformOrderNo()), PayOrder::getPlatformOrderNo, payOrder.getPlatformOrderNo());
        wrapper.eq(StringUtils.isNotEmpty(payOrder.getPlatformMchOrderNo()), PayOrder::getPlatformMchOrderNo, payOrder.getPlatformMchOrderNo());
        wrapper.eq(StringUtils.isNotEmpty(payOrder.getMbrId()), PayOrder::getMbrId, payOrder.getMbrId());
        wrapper.eq(StringUtils.isNotEmpty(payOrder.getMbrTel()), PayOrder::getMbrTel, payOrder.getMbrTel());
        wrapper.eq(StringUtils.isNotEmpty(payOrder.getChannelMchNo()), PayOrder::getChannelMchNo, payOrder.getChannelMchNo());

        if (!StringUtils.isAnyBlank(payOrder.getDeviceNo(), payOrder.getDeviceType())) {
            wrapper.eq(PayOrder::getDeviceNo, payOrder.getDeviceNo());
            wrapper.eq(PayOrder::getDeviceType, payOrder.getDeviceType());
        }
        if (StringUtils.isNotEmpty(payOrder.getTopAgentNo())) {
            wrapper.and(wr -> {
                wr.eq(PayOrder::getAgentNo, payOrder.getTopAgentNo())
                        .or().eq(PayOrder::getTopAgentNo, payOrder.getTopAgentNo());
            });
        }

        // 扩展员仅查询自己的数据
        wrapper.in(payOrder.extv().getLong("queryEpUserMchList") != null, PayOrder::getMchNo, mchInfoService.queryEpUserMchList(payOrder.extv().getLong("queryEpUserMchList")));


        // 时间范围条件
        Date[] dateRange = payOrder.buildQueryDateRange();
        if (dateRange[0] != null) {
            wrapper.ge(PayOrder::getCreatedAt, dateRange[0]);
        }
        if (dateRange[1] != null) {
            wrapper.le(PayOrder::getCreatedAt, dateRange[1]);
        }
        // 三合一订单
        if (paramJSON != null && StringUtils.isNotEmpty(paramJSON.getString("unionOrderId"))) {
            wrapper.and(wr -> {
                wr.eq(PayOrder::getPayOrderId, paramJSON.getString("unionOrderId"))
                        .or().eq(PayOrder::getMchOrderNo, paramJSON.getString("unionOrderId"))
                        .or().eq(PayOrder::getChannelOrderNo, paramJSON.getString("unionOrderId"));
            });
        }
        // 二合一商户/代理号
        if (paramJSON != null && StringUtils.isNotEmpty(paramJSON.getString("unionInfoNo"))) {
            wrapper.and(wr -> {
                wr.eq(PayOrder::getMchNo, paramJSON.getString("unionInfoNo"))
                        .or().eq(PayOrder::getAgentNo, paramJSON.getString("unionInfoNo"));
            });
        }
        // 多状态查询
        if (paramJSON != null && StringUtils.isNotEmpty(paramJSON.getString("unionOrderState"))) {
            String[] stateArr = paramJSON.getString("unionOrderState").split(",");
            List<String> statesList = Arrays.asList(stateArr);

            // 订单状态筛选 包含部分退款
            if (statesList.contains(PayOrder.STATE_SUB_REFUND)) {
                // 删除STATE_SUB_REFUND参数以防参与条件查询
                List<String> statesListNew = new ArrayList<>(Arrays.asList(stateArr));
                statesListNew.remove(PayOrder.STATE_SUB_REFUND);

                wrapper.and(r -> r.in(!statesListNew.isEmpty(), PayOrder::getState, statesListNew).or().eq(PayOrder::getRefundState, PayOrder.REFUND_STATE_SUB));
            }else {
                wrapper.in(PayOrder::getState, statesList);
                wrapper.ne(PayOrder::getRefundState, PayOrder.REFUND_STATE_SUB);
            }
        }
        // 多状态查询
        if (paramJSON != null && StringUtils.isNotEmpty(paramJSON.getString("unionWayCodeType"))) {
            String[] wayCodeTypeArr = paramJSON.getString("unionWayCodeType").split(",");
            List<String> wayCodeTypeList = Arrays.asList(wayCodeTypeArr);
            wrapper.in(PayOrder::getWayCodeType, wayCodeTypeList);
        }

        wrapper.orderByDesc(PayOrder::getCreatedAt);

        return page(iPage, wrapper);
    }

    /**
     * 服务商、商户数量统计
     * @return
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public JSONObject isvAndMchCount(Long epUserId) {
        JSONObject resJson = new JSONObject();
        // 服务商总数
        long isvCount = isvInfoMapper.selectCount(IsvInfo.gw());
        // 代理商总数
        long agentCount = SysConfigService.IS_HAS_AGENT_ENT ? agentInfoMapper.selectCount(AgentInfo.gw()) : 0 ;
        // 商户总数
        long mchCount = mchInfoMapper.selectCount(MchInfo.gw().eq(epUserId != null, MchInfo::getCreatedUid, epUserId));
        // 特约商户&普通商户总数
        long normalMchCount = mchInfoMapper.selectCount(MchInfo.gw().eq(MchInfo::getType, MchInfo.TYPE_NORMAL).eq(epUserId != null, MchInfo::getCreatedUid, epUserId));
        long isvSubMchCount = mchCount - normalMchCount;
        resJson.put("totalMch", mchCount);
        resJson.put("totalAgent", agentCount);
        resJson.put("totalIsv", isvCount);
        resJson.put("normalMchCount", normalMchCount);
        resJson.put("isvSubMchCount", isvSubMchCount);
        return resJson;
    }

    /**
     * 今日、昨日交易统计
     * @param mchNo
     * @return
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public JSONObject payDayCount(String mchNo, String agentNo, String topAgentNo, JSONObject paramJSON) {
        String dateRange = paramJSON.getString("queryDateRange");
        String storeId = paramJSON.getString("storeId");    // 门店ID
        String epUserId = paramJSON.getString("epUserId");
        String isQueryAll = (String) paramJSON.getOrDefault("isQueryAll", "");
        if (StringUtils.isNotEmpty(topAgentNo)) {
            agentNo = null;
        }
        String createdStart = null;
        String createdEnd = null;

        if (StringUtils.isEmpty(isQueryAll)) {
            // 获取查询时间请求参数  [开始时间,  结束时间]
            Date[] queryDateRangeArray = DateKit.getQueryDateRange(dateRange);
            if (StringUtils.isEmpty(dateRange)) {   // 如果未传入参数默认为当天
                // 今日时间范围
                queryDateRangeArray = DateKit.getQueryDateRange("today");
            }
            createdStart = DateUtil.formatDateTime(queryDateRangeArray[0]);
            createdEnd = DateUtil.formatDateTime(queryDateRangeArray[1]);
        }
        // 门店ID列表
        List<Long> storeIdList = getStoreIdList(paramJSON);

        HashMap<String, Object> countMap = new HashMap<>();
        // 成功交易统计
        Map<String, String> payCountMap = payCount(mchNo, agentNo, topAgentNo, storeId, PayOrder.STATE_SUCCESS, null, createdStart, createdEnd, epUserId, storeIdList);
        // 退款交易统计
        Map<String, String> refundCountMap = payCount(mchNo, agentNo, topAgentNo, storeId, null, PayOrder.REFUND_STATE_NONE, createdStart, createdEnd, epUserId, storeIdList);
        // 全部交易统计
        Map<String, String> allCountMap = payCount(mchNo, agentNo, topAgentNo, storeId, null, null, createdStart, createdEnd, epUserId, storeIdList);
        countMap.put("payAmount", payCountMap.get("payAmount"));
        countMap.put("payCount", payCountMap.get("payCount"));
        countMap.put("refundAmount", refundCountMap.get("refundAmount"));
        countMap.put("refundCount", refundCountMap.get("payCount"));
        countMap.put("allCount", allCountMap.get("payCount"));
        // 返回对象
        JSONObject resJson = new JSONObject();
        resJson.put("dayCount", countMap);
        return resJson;
    }

    /**
     * 交易统计
     * @param mchNo
     * @return
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public HashMap<String, String> tradeCount(String mchNo, String agentNo, List<String> agentSubList, JSONObject paramJSON) {
        String dateRange = paramJSON.getString("queryDateRange");
        String storeId = paramJSON.getString("storeId");    // 门店ID
        String epUserId = paramJSON.getString("epUserId");
        String isQueryAll = (String) paramJSON.getOrDefault("isQueryAll", "");

        String createdStart = null;
        String createdEnd = null;

        if (StringUtils.isEmpty(isQueryAll)) {
            // 获取查询时间请求参数  [开始时间,  结束时间]
            Date[] queryDateRangeArray = DateKit.getQueryDateRange(dateRange);
            if (StringUtils.isEmpty(dateRange)) {   // 如果未传入参数默认为当天
                // 今日时间范围
                queryDateRangeArray = DateKit.getQueryDateRange("today");
            }
            createdStart = DateUtil.formatDateTime(queryDateRangeArray[0]);
            createdEnd = DateUtil.formatDateTime(queryDateRangeArray[1]);
        }

        HashMap<String, String> countMap = new HashMap<>();
        // 成功交易统计
        Map<String, String> payCountMap = payCount(mchNo, agentNo, null, storeId, PayOrder.STATE_SUCCESS, null, createdStart, createdEnd, epUserId, null, agentSubList);
        // 退款交易统计
        Map<String, String> refundCountMap = payCount(mchNo, agentNo, null, storeId, null, PayOrder.REFUND_STATE_NONE, createdStart, createdEnd, epUserId, null, agentSubList);
        // 全部交易统计
        Map<String, String> allCountMap = payCount(mchNo, agentNo, null, storeId, null, null, createdStart, createdEnd, epUserId, null, agentSubList);
        countMap.put("payAmount", payCountMap.get("payAmount"));
        countMap.put("payCount", payCountMap.get("payCount"));
        countMap.put("refundAmount", refundCountMap.get("refundAmount"));
        countMap.put("refundCount", refundCountMap.get("payCount"));
        countMap.put("allCount", allCountMap.get("payCount"));

        return countMap;
    }

    /**
     * 交易趋势统计
     * @param paramJSON
     * @param mchNo
     * @return
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public JSONObject payTrendCount(JSONObject paramJSON, String mchNo, List<String> agentSubList) {
        // 返回参数
        ArrayList<String> resAmountList = new ArrayList<>();
        ArrayList<String> resDayList = new ArrayList<>();
        // 门店ID列表
        List<Long> storeIdList = getStoreIdList(paramJSON);

        // 当前日期
        DateTime today = DateUtil.date();
        String timeStar = "";
        String timeEnd = "";
        String queryParamVal = "near2now_30"; // 默认为近30天
        int recentDay = paramJSON.getIntValue("recentDay");
        String storeId = paramJSON.getString("storeId");
        if (recentDay == 7) {   // 近7天
            queryParamVal = "near2now_7";
        }
        Date[] dateRanges = DateKit.getQueryDateRange(queryParamVal);
        timeStar = DateUtil.formatDateTime(dateRanges[0]);
        timeEnd = DateUtil.formatDateTime(dateRanges[1]);

        Map<String, Object> paramMap = new HashMap<>();
        if (StrUtil.isNotBlank(mchNo)) {
            paramMap.put("mchNo", mchNo);
        }
        if (StrUtil.isNotBlank(storeId)) {
            paramMap.put("storeId", storeId);
        }
        if (CollUtil.isNotEmpty(agentSubList)) {
            paramMap.put("agentSubList", agentSubList);
        }
        paramMap.put("createTimeStart", timeStar);
        paramMap.put("createTimeEnd", timeEnd);

        paramMap.put("storeIdList", storeIdList);

        // 扩展员仅查询自己的数据
        if (paramJSON.getLong("epuserUid") != null) {
            paramMap.put("epuserUid", paramJSON.getLong("epuserUid"));
        }

        // 查询收款的记录
        // List<Map> payOrderList = payOrderMapper.selectOrderCount(paramMap);
        List<Map> payOrderList = statsTradeMapper.selectOrderCount(paramMap);
        // 日期listMap
        List<Map> dayList = new ArrayList<>();
        // 先判断间隔天数 根据天数设置空的list
        for (int i = 0; i < recentDay ; i++) {
            Map<String, String> map = new HashMap<>();
            String formatDay = DateUtil.format(DateUtil.offsetDay(today, -i), DatePattern.NORM_DATE_PATTERN);
            String formatDayMd = DateUtil.format(DateUtil.offsetDay(today, -i), "MM-dd");
            map.put("date", formatDay);
            dayList.add(map);
            resDayList.add(formatDayMd);
        }
        // 日期倒序排列
        Collections.reverse(dayList);
        Collections.reverse(resDayList);

        // 查询今日数据
        paramMap.put("createTimeStart", DateUtil.beginOfDay(today));
        paramMap.put("createTimeEnd", DateUtil.endOfDay(today));
        List<Map> todayList = payOrderMapper.selectOrderCount(paramMap);

        for (Map dayMap:dayList) {
            String payAmount = "";
            // 如果金额不为空，获取金额数据
            for (Map payOrderMap:payOrderList) {
                if (dayMap.get("date").equals(payOrderMap.get("groupDate"))) {
                    payAmount = payOrderMap.get("payAmount").toString();
                }
            }

            // 替换今日数据
            if (dayMap.get("date").equals(DateUtil.formatDate(today))) {
                for (Map todayMap : todayList) {
                    if (dayMap.get("date").equals(todayMap.get("groupDate"))) {
                        payAmount = todayMap.get("payAmount").toString();
                    }
                }
            }

            if (StringUtils.isEmpty(payAmount)) {
                payAmount = "0";
            }
            // 存入返回金额数组
            resAmountList.add(payAmount);
        }

        JSONObject resJson = new JSONObject();
        resJson.put("dateList", resDayList);
        resJson.put("payAmountList", resAmountList);
        return resJson;
    }

    /**
     * @author: xiaoyu
     * @date: 2022/2/11 10:06
     * @describe: 支付订单统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public JSONObject orderCount(PayOrder payOrder, JSONObject paramJSON, List<String> allAgentNoList) {
        Map paramsMap = getParamsMap(payOrder, paramJSON);
        Map resMap = payOrderMapper.payOrderCount(paramsMap, allAgentNoList);
        // 返回对象
        return new JSONObject(resMap);
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 商户统计列表
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Page<Map> countListByMch(PayOrder payOrder, JSONObject paramJSON, List<String> agentSubList) {
        Page<Map> page = new Page<>();
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        Long count = payOrderMapper.countByMch(paramsMap, agentSubList);
        if (count != 0) {
            List<Map> resList = payOrderMapper.countListByMch(paramsMap, agentSubList);
            page.setTotal(count);
            page.setRecords(resList);
        }
        return page;
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 商户门店统计列表
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Page<Map> countListByStore(PayOrder payOrder, JSONObject paramJSON) {
        Page<Map> page = new Page<>();
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);

        // 门店ID列表
        List<Long> storeIdList = getStoreIdList(paramJSON);
        paramsMap.put("storeIdList", storeIdList);

        Long count = payOrderMapper.countByStore(paramsMap);
        if (count != 0) {
            List<Map> resList = payOrderMapper.countListByStore(paramsMap);
            page.setTotal(count);
            page.setRecords(resList);
        }
        return page;
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 商户支付方式统计列表
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Page<Map> countListByWayCode(PayOrder payOrder, JSONObject paramJSON) {
        Page<Map> page = new Page<>();
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        // 门店ID列表
        List<Long> storeIdList = getStoreIdList(paramJSON);
        paramsMap.put("storeIdList", storeIdList);

        Long count = payOrderMapper.countByWayCode(paramsMap);
        if (count != 0) {
            List<Map> resList = payOrderMapper.countListByWayCode(paramsMap);
            page.setTotal(count);
            page.setRecords(resList);
        }
        return page;
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 商户支付类型统计列表
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Page<Map> countListByWayCodeType(PayOrder payOrder, JSONObject paramJSON) {
        Page<Map> page = new Page<>();
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        // 门店ID列表
        List<Long> storeIdList = getStoreIdList(paramJSON);
        paramsMap.put("storeIdList", storeIdList);

        Long count = payOrderMapper.countByWayCodeType(paramsMap);
        if (count != 0) {
            List<Map> resList = payOrderMapper.countListByWayCodeType(paramsMap);
            // 写入支付类型名称
            for (Map itemJson : resList) {
                itemJson.put("wayTypeName", CS.PAY_WAY_CODE_TYPE_MAP.get(itemJson.get("wayType").toString()));
            }
            page.setTotal(count);
            page.setRecords(resList);
        }
        return page;
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 交易报表列表
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Page<Map> countListByTransaction(PayOrder payOrder, JSONObject paramJSON, List<String> agentSubList) {
        Page<Map> page = new Page<>();
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        paramsMap.remove("createTimeStart");
        paramsMap.remove("createTimeEnd");

        // 门店ID列表
        List<Long> storeIdList = getStoreIdList(paramJSON);
        paramsMap.put("storeIdList", storeIdList);

        // 时间范围
        String dateRange = paramJSON.getString("queryDateRange");
        // 时间范围类型 日 月 年
        String queryDateType = paramJSON.getString("queryDateType");
        if (StringUtils.isNotEmpty(dateRange)) {
            Date[] queryDateRangeArray = DateKit.getQueryDateRange(dateRange);

            String createdStart = DateUtil.format(queryDateRangeArray[0], DatePattern.NORM_DATE_PATTERN);
            String createdEnd = DateUtil.format(queryDateRangeArray[1], DatePattern.NORM_DATE_PATTERN);

            if (StrUtil.isNotBlank(createdStart)) {
                paramsMap.put("startDayTime", createdStart);
            }
            if (StrUtil.isNotBlank(createdEnd)) {
                paramsMap.put("endDayTime", createdEnd);
            }
        }else {
            Date today = new Date();
            DateTime dateTime = DateUtil.offsetDay(today, -30);
            String endDayTime = DateUtil.format(today, DatePattern.NORM_DATE_PATTERN);
            String startDayTime = DateUtil.format(dateTime, DatePattern.NORM_DATE_PATTERN);
            paramsMap.put("startDayTime", startDayTime);
            paramsMap.put("endDayTime", endDayTime);
        }

        String dateFormat = "'%Y-%m-%d'";
        if ("month".equals(queryDateType)) {
            dateFormat = "'%Y-%m'";
        }else if ("year".equals(queryDateType)) {
            dateFormat = "'%Y'";
        }
        // 时间格式
        paramsMap.put("dateFormat", dateFormat);
        Long count = payOrderMapper.countByTransaction(paramsMap, agentSubList);
        if (count != 0) {
            List<Map> resList = payOrderMapper.countListByTransaction(paramsMap, agentSubList);
            page.setTotal(count);
            page.setRecords(resList);
        }
        return page;
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 代理商统计列表
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Page<Map> countListByAgent(PayOrder payOrder, JSONObject paramJSON, List<String> agentSubList) {
        Page<Map> page = new Page<>();
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        Long count = payOrderMapper.countByAgent(paramsMap, null);
        if (count != 0) {
            List<Map> resList = payOrderMapper.countListByAgent(paramsMap, agentSubList);
            page.setTotal(count);
            page.setRecords(resList);
        }
        return page;
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 服务商统计列表
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Page<Map> countListByIsv(PayOrder payOrder, JSONObject paramJSON) {
        Page<Map> page = new Page<>();
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        Long count = payOrderMapper.countByIsv(paramsMap);
        if (count != 0) {
            List<Map> resList = payOrderMapper.countListByIsv(paramsMap);
            page.setTotal(count);
            page.setRecords(resList);
        }
        return page;
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 通道列表
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Page<Map> countListByChannel(PayOrder payOrder, JSONObject paramJSON) {
        Page<Map> page = new Page<>();
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        Long count = payOrderMapper.countByChannel(paramsMap);
        if (count != 0) {
            List<Map> resList = payOrderMapper.countListByChannel(paramsMap);
            page.setTotal(count);
            page.setRecords(resList);
        }
        return page;
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 设备统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Page<Map> countListByDevice(PayOrder payOrder, JSONObject paramJSON, List<String> agentSubList) {
        Page<Map> page = new Page<>();
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);

        // 门店ID列表
        List<Long> storeIdList = getStoreIdList(paramJSON);
        paramsMap.put("storeIdList", storeIdList);

        Long count = payOrderMapper.countByDevice(paramsMap, agentSubList);
        if (count != 0) {
            List<Map> resList = payOrderMapper.countListByDevice(paramsMap, agentSubList);
            page.setTotal(count);
            page.setRecords(resList);
        }
        return page;
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 商户统计总计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map totalByMch(PayOrder payOrder, JSONObject paramJSON, List<String> agentSubList) {
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        return payOrderMapper.totalByMch(paramsMap, agentSubList);
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 商户门店统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map totalByStore(PayOrder payOrder, JSONObject paramJSON) {
        // 门店ID列表
        List<Long> storeIdList = getStoreIdList(paramJSON);
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        paramsMap.put("storeIdList", storeIdList);
        return payOrderMapper.totalByStore(paramsMap);
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 商户支付方式统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map totalByWayCode(PayOrder payOrder, JSONObject paramJSON) {
        // 门店ID列表
        List<Long> storeIdList = getStoreIdList(paramJSON);
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        paramsMap.put("storeIdList", storeIdList);

        return payOrderMapper.totalByWayCode(paramsMap);
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 商户支付类型统计
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map totalByWayCodeType(PayOrder payOrder, JSONObject paramJSON) {
        // 门店ID列表
        List<Long> storeIdList = getStoreIdList(paramJSON);
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        paramsMap.put("storeIdList", storeIdList);
        return payOrderMapper.totalByWayCodeType(paramsMap);
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 报表
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map totalByTransaction(PayOrder payOrder, JSONObject paramJSON, List<String> agentSubList) {
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        paramsMap.remove("createTimeStart");
        paramsMap.remove("createTimeEnd");

        // 门店ID列表
        List<Long> storeIdList = getStoreIdList(paramJSON);
        paramsMap.put("storeIdList", storeIdList);
        // 时间范围
        String dateRange = paramJSON.getString("queryDateRange");
        // 时间范围类型 日 月 年
        String queryDateType = paramJSON.getString("queryDateType");
        if (StringUtils.isNotEmpty(dateRange)) {
            Date[] queryDateRangeArray = DateKit.getQueryDateRange(dateRange);

            String createdStart = DateUtil.format(queryDateRangeArray[0], DatePattern.NORM_DATE_PATTERN);
            String createdEnd = DateUtil.format(queryDateRangeArray[1], DatePattern.NORM_DATE_PATTERN);

            if (StrUtil.isNotBlank(createdStart)) {
                paramsMap.put("startDayTime", createdStart);
            }
            if (StrUtil.isNotBlank(createdEnd)) {
                paramsMap.put("endDayTime", createdEnd);
            }
        }else {
            Date today = new Date();
            DateTime dateTime = DateUtil.offsetDay(today, -30);
            String endDayTime = DateUtil.format(today, DatePattern.NORM_DATE_PATTERN);
            String startDayTime = DateUtil.format(dateTime, DatePattern.NORM_DATE_PATTERN);
            paramsMap.put("startDayTime", startDayTime);
            paramsMap.put("endDayTime", endDayTime);
        }

        String dateFormat = "'%Y-%m-%d'";
        if ("month".equals(queryDateType)) {
            dateFormat = "'%Y-%m'";
        }else if ("year".equals(queryDateType)) {
            dateFormat = "'%Y'";
        }
        // 时间格式
        paramsMap.put("dateFormat", dateFormat);
        return payOrderMapper.totalByTransaction(paramsMap, agentSubList);
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 代理商
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map totalByAgent(PayOrder payOrder, JSONObject paramJSON, List<String> agentSubList) {
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        return payOrderMapper.totalByAgent(paramsMap, agentSubList);
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 服务商
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map totalByIsv(PayOrder payOrder, JSONObject paramJSON) {
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        return payOrderMapper.totalByIsv(paramsMap);
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 通道
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map totalByChannel(PayOrder payOrder, JSONObject paramJSON) {
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        return payOrderMapper.totalByChannel(paramsMap);
    }

    /**
     * @author: xiaoyu
     * @date: 2022/5/24 9:31
     * @describe: 设备
     */
    @DataSourceSwitch(DynamicDataSource.DataSourceTypeEnum.SLAVE)
    public Map totalByDevice(PayOrder payOrder, JSONObject paramJSON, List<String> agentSubList) {
        HashMap<String, Object> paramsMap = (HashMap<String, Object>) getParamsMap(payOrder, paramJSON);
        return payOrderMapper.totalByDevice(paramsMap, agentSubList);
    }


    /**
     * @author: xiaoyu
     * @date: 2022/2/10 17:41
     * @describe: 查询参数map
     */
    public Map getParamsMap(PayOrder payOrder, JSONObject paramJSON) {
        HashMap<String, Object> paramsMap = new HashMap<>();

        String dateRange = paramJSON.getString("queryDateRange");

        if (!StringUtils.isEmpty(dateRange)) {
            // 获取查询时间请求参数  [开始时间,  结束时间]
            Date[] queryDateRangeArray = DateKit.getQueryDateRange(dateRange);

            String createdStart = DateUtil.formatDateTime(queryDateRangeArray[0]);
            String createdEnd = DateUtil.formatDateTime(queryDateRangeArray[1]);

            if (StrUtil.isNotBlank(createdStart)) {
                paramsMap.put("createTimeStart", createdStart);
            }
            if (StrUtil.isNotBlank(createdEnd)) {
                paramsMap.put("createTimeEnd", createdEnd);
            }
        }
        int pageNumber = paramJSON.getIntValue("pageNumber");
        int pageSize = paramJSON.getIntValue("pageSize");
        if (pageNumber != 0) {
            paramsMap.put("pageNumber", (pageNumber - 1) * pageSize);
        }
        if (pageSize != 0) {
            paramsMap.put("pageSize", pageSize);
        }
        // 排序类型
        MutablePair<Boolean, String> sortInfo = getSortInfo(paramJSON);
        if (sortInfo == null) {
            paramsMap.put("orderType", "round DESC");
        }else {
            paramsMap.put("orderType", sortInfo.right + (sortInfo.left?" ASC":" DESC"));
        }

        // 三合一订单
        if (paramJSON != null && StringUtils.isNotEmpty(paramJSON.getString("unionOrderId"))) {
            paramsMap.put("unionOrderId", paramJSON.getString("unionOrderId"));
        }
        if (payOrder.getState() != null) {
            paramsMap.put("state", payOrder.getState());
        }
        if (payOrder.getRefundState() != null) {
            paramsMap.put("refundState", payOrder.getRefundState());
        }
        if (StrUtil.isNotBlank(payOrder.getPayOrderId())) {
            paramsMap.put("payOrderId", payOrder.getPayOrderId());
        }
        if (StrUtil.isNotBlank(payOrder.getMchNo())) {
            paramsMap.put("mchNo", payOrder.getMchNo());
        }
        if (StrUtil.isNotBlank(payOrder.getMchName())) {
            paramsMap.put("mchName", payOrder.getMchName());
        }
        if (StrUtil.isNotBlank(payOrder.getAgentNo())) {
            paramsMap.put("agentNo", payOrder.getAgentNo());
        }
        if (StrUtil.isNotBlank(paramJSON.getString("agentName"))) {
            paramsMap.put("agentName", paramJSON.getString("agentName"));
        }
        if (StrUtil.isNotBlank(payOrder.getTopAgentNo())) {
            paramsMap.put("topAgentNo", payOrder.getTopAgentNo());
        }
        if (StrUtil.isNotBlank(payOrder.getIsvNo())) {
            paramsMap.put("isvNo", payOrder.getIsvNo());
        }
        if (StrUtil.isNotBlank(payOrder.getAppId())) {
            paramsMap.put("appId", payOrder.getAppId());
        }
        if (StrUtil.isNotBlank(payOrder.getWayCode())) {
            paramsMap.put("wayCode", payOrder.getWayCode());
        }
        if (StrUtil.isNotBlank(payOrder.getWayCodeType())) {
            paramsMap.put("wayCodeType", payOrder.getWayCodeType());
        }
        if (payOrder.getNotifyState() != null) {
            paramsMap.put("notifyState", payOrder.getNotifyState());
        }
        if (payOrder.getDivisionState() != null) {
            paramsMap.put("divisionState", payOrder.getDivisionState());
        }
        if (payOrder.getStoreId() != null) {
            paramsMap.put("storeId", payOrder.getStoreId());
        }
        if (StrUtil.isNotBlank(payOrder.getStoreName())) {
            paramsMap.put("storeName", payOrder.getStoreName());
        }
        if (StrUtil.isNotBlank(payOrder.getMbrTel())) {
            paramsMap.put("mbrTel", payOrder.getMbrTel());
        }
        if (StrUtil.isNotBlank(payOrder.getIfCode())) {
            paramsMap.put("ifCode", payOrder.getIfCode());
        }
        if (StrUtil.isNotBlank(paramJSON.getString("ifName"))) {
            paramsMap.put("ifName", paramJSON.getString("ifName"));
        }
        if (StrUtil.isNotBlank(paramJSON.getString("wayType"))) {
            paramsMap.put("wayType", paramJSON.getString("wayType"));
        }
        if (StrUtil.isNotBlank(paramJSON.getString("deviceType"))) {
            paramsMap.put("deviceType", paramJSON.getString("deviceType"));
        }
        if (StrUtil.isNotBlank(paramJSON.getString("deviceNo"))) {
            paramsMap.put("deviceNo", paramJSON.getString("deviceNo"));
        }
        if (StrUtil.isNotBlank(paramJSON.getString("channelMchNo"))) {
            paramsMap.put("channelMchNo", paramJSON.getString("channelMchNo"));
        }
        if (paramJSON.get("allAgentNoList") != null) {
            paramsMap.put("agentSubList", paramJSON.get("allAgentNoList"));
        }
        if (paramJSON.get("storeIdList") != null) {
            paramsMap.put("storeIdList", paramJSON.get("storeIdList"));
        }

        // 扩展员仅查询自己的数据
        if(payOrder.extv().getLong("queryEpUserMchList") != null){
            paramsMap.put("mchNoList", mchInfoService.queryEpUserMchList(payOrder.extv().getLong("queryEpUserMchList")));
        }

        return paramsMap;
    }

    public BigDecimal totalAmount(String agentNo, Long sysUserId, String createdStart, String createdEnd) {

        QueryWrapper<PayOrder> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(StringUtils.isNotBlank(agentNo), PayOrder::getAgentNo, agentNo); // 代理商号
        wrapper.lambda().eq(sysUserId != null, PayOrder::getEpUserId, sysUserId);
        wrapper.lambda().ge(StringUtils.isNotBlank(createdStart), PayOrder::getCreatedAt, createdStart); // 开始时间
        wrapper.lambda().le(StringUtils.isNotBlank(createdEnd), PayOrder::getCreatedAt, createdEnd); // 结束时间

        wrapper.select("ifnull(sum(amount), 0) as totalAmount");
        Map<String, Object> map = this.getMap(wrapper);

        return (BigDecimal) map.get("totalAmount");
    }

    /** 获取排序字段 MutablePair<是否正序， 排序字段> **/
    protected MutablePair<Boolean, String> getSortInfo(JSONObject paramJSON) {

        String sortField = paramJSON.getString("sortField");
        String sortOrderFlag = paramJSON.getString("sortOrder");
        if(StringUtils.isAllEmpty(sortField, sortField)){
            return null;
        }

        return MutablePair.of("ascend".equalsIgnoreCase(sortOrderFlag), sortField);
    }

    public PayOrder getOneByChannelOrderId(String ifCode, String channelOrderId) {
        List<PayOrder> list = list(PayOrder.gw()
                .eq(PayOrder::getChannelOrderNo, channelOrderId)
                .eq(PayOrder::getIfCode, ifCode)
        );
        if (CollUtil.isEmpty(list)) {
            return null;
        }
        return list.get(0);
    }

    private List<Long> getStoreIdList(JSONObject paramJSON) {
        List<Long> storeIdList = null;
        String string = paramJSON.getString("storeIdList");
        if (StringUtils.isNotEmpty(string)) {
            storeIdList = JSONObject.parseObject(string, List.class);
        }
       return storeIdList;
    }

    public PayOrder selectOneByPlatformMchOrderNo(String platformMchOrderNo) {
        List<PayOrder> payOrderList = this.list(PayOrder.gw().eq(PayOrder::getPlatformMchOrderNo, platformMchOrderNo));
        if (CollUtil.isEmpty(payOrderList)) {
            throw new BizException("订单不存在");
        }
        if (payOrderList.size() > 1) {
            throw new BizException("订单多于两条");
        }
        return payOrderList.get(0);
    }


    /***
     *
     * 支付中 --》 支付成功或者失败
     * **/
    @Transactional
    public void updateIngAndSuccessOrFailByCreatebyOrder(PayOrder payOrder, ChannelRetMsg channelRetMsg){

        boolean isSuccess = this.updateInit2Ing(payOrder.getPayOrderId(), payOrder);
        if(!isSuccess){
            log.error("updateInit2Ing更新异常 payOrderId={}", payOrder.getPayOrderId());
            throw new BizException("更新订单异常!");
        }

        isSuccess = this.updateIng2SuccessOrFail(payOrder.getPayOrderId(), payOrder.getState(),
                channelRetMsg.getChannelOrderId(), channelRetMsg.getChannelUserId(), channelRetMsg.getChannelErrCode(), channelRetMsg.getChannelErrMsg(),
                channelRetMsg.getPlatformOrderNo(), channelRetMsg.getPlatformMchOrderNo());
        if(!isSuccess){
            log.error("updateIng2SuccessOrFail更新异常 payOrderId={}", payOrder.getPayOrderId());
            throw new BizException("更新订单异常!");
        }
    }

    /**
     * 更新支付订单完结状态，完结失败时，自动模式需改为自动转手动
     */
    public void updateDivisionFinishState(PayOrder payOrder, Byte divisionState) {
        boolean updateResult = this.update(new LambdaUpdateWrapper<PayOrder>()
                .set(PayOrder::getDivisionState, divisionState)
                .set(divisionState == PayOrder.DIVISION_FINISH_FAIL && payOrder.getDivisionMode() == PayOrder.DIVISION_MODE_AUTO,
                        PayOrder::getDivisionMode, PayOrder.DIVISION_MODE_AUTO_TO_MANUAL)
                .eq(PayOrder::getPayOrderId, payOrder.getPayOrderId())
                .in(PayOrder::getDivisionState, Arrays.asList(PayOrder.DIVISION_UNHAPPEN, PayOrder.DIVISION_WAIT, PayOrder.DIVISION_FINISH_ING,
                        PayOrder.DIVISION_HAPPENED, PayOrder.DIVISION_FINISH_FAIL))
        );
        if (!updateResult) {
            throw new BizException("更新支付订单分账完结状态失败");
        }
    }

}
