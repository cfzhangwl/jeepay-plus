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
package com.jeequan.jeepay.mch.ctrl.order;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.JeepayClient;
import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.device.IPrinterService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.DBOSSConfig;
import com.jeequan.jeepay.core.model.device.PayOrderInfo4Device;
import com.jeequan.jeepay.core.model.export.merchant.MchPayOrderExportExcel;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.core.utils.ExcelUtil;
import com.jeequan.jeepay.core.utils.SeqKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.*;
import com.jeequan.jeepay.exception.JeepayException;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.model.RefundOrderCreateReqModel;
import com.jeequan.jeepay.request.RefundOrderCreateRequest;
import com.jeequan.jeepay.response.RefundOrderCreateResponse;
import com.jeequan.jeepay.service.impl.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

/**
 * 支付订单管理类
 *
 * @author zhuxiao
 * @site https://www.jeequan.com
 * @date 2021-04-27 15:50
 */
@RestController
@RequestMapping("/api/payOrder")
public class PayOrderController extends CommonCtrl {

    @Autowired private PayOrderService payOrderService;
    @Autowired private PayWayService payWayService;
    @Autowired private MchAppService mchAppService;
    @Autowired private SysConfigService sysConfigService;
    @Autowired private SysUserAuthService sysUserAuthService;
    @Autowired private MchStoreDeviceService mchStoreDeviceService;
    @Autowired private MchInfoService mchInfoService;
    @Autowired private StatsTradeService statsTradeService;
    @Autowired private SysUserService sysUserService;

    /**
     * @Author: ZhuXiao
     * @Description: 订单信息列表
     * @Date: 10:43 2021/5/13
    */
    @PreAuthorize("hasAuthority('ENT_ORDER_LIST')")
    @GetMapping
    public ApiRes list() {

        PayOrder payOrder = getObject(PayOrder.class);
        JSONObject paramJSON = getReqParamJSON();

        LambdaQueryWrapper<PayOrder> wrapper = PayOrder.gw();
        wrapper.eq(PayOrder::getMchNo, getCurrentMchNo());

        // 门店条件
        List<Long> storeIdList = getCurrentUser().getStoreIdList();
        if (CollectionUtil.isNotEmpty(storeIdList)) {
            wrapper.in(PayOrder::getStoreId, storeIdList);
        }

        IPage<PayOrder> pages = payOrderService.listByPage(getIPage(), payOrder, paramJSON, wrapper);

        // 得到所有支付方式
        Map<String, String> payWayNameMap = new HashMap<>();
        List<PayWay> payWayList = payWayService.list();
        if (!CollectionUtils.isEmpty(payWayList)) {
            for (PayWay payWay:payWayList) {
                payWayNameMap.put(payWay.getWayCode(), payWay.getWayName());
            }
            for (PayOrder order:pages.getRecords()) {
                // 存入支付方式名称
                if (StringUtils.isNotEmpty(payWayNameMap.get(order.getWayCode()))) {
                    order.addExt("wayName", payWayNameMap.get(order.getWayCode()));
                }else {
                    order.addExt("wayName", order.getWayCode());
                }
            }
        }

        return ApiRes.page(pages);
    }

    /**
     * @Author: ZhuXiao
     * @Description: 支付订单信息
     * @Date: 10:43 2021/5/13
    */
    @PreAuthorize("hasAuthority('ENT_PAY_ORDER_VIEW')")
    @GetMapping("/{payOrderId}")
    public ApiRes detail(@PathVariable("payOrderId") String payOrderId) {
        PayOrder payOrder = payOrderService.getById(payOrderId);
        if (payOrder == null) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }
        if (!payOrder.getMchNo().equals(getCurrentMchNo())) {
            return ApiRes.fail(ApiCodeEnum.SYS_PERMISSION_ERROR);
        }
        if (StringUtils.isNotBlank(payOrder.getChannelOrderNo())) {
            DBOSSConfig ossConfig = sysConfigService.getOssConfig();
            payOrder.addExt("channelOrderNoBar", ossConfig.getOssPublicSiteUrl() + "/bar/" + payOrder.getChannelOrderNo());
        }
        if (payOrder.getStoreUserId() != null) {
            SysUser sysUser = sysUserService.getById(payOrder.getStoreUserId());
            payOrder.addExt("storeUserName", sysUser.getRealname());
        }
        return ApiRes.ok(payOrder);
    }

    /**
     * @Author: ZhuXiao
     * @Description: 支付订单信息
     * @Date: 10:43 2021/5/13
     */
    @PreAuthorize("hasAuthority('ENT_PAY_ORDER_VIEW')")
    @GetMapping("/detailByMchOrderNo/{mchOrderNo}")
    public ApiRes detailByMchOrderNo(@PathVariable("mchOrderNo") String mchOrderNo) {
        PayOrder payOrder = payOrderService.queryMchOrder(getCurrentMchNo(), null, mchOrderNo);
        if (payOrder == null) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }
        if (!payOrder.getMchNo().equals(getCurrentMchNo())) {
            return ApiRes.fail(ApiCodeEnum.SYS_PERMISSION_ERROR);
        }
        if (StringUtils.isNotBlank(payOrder.getChannelOrderNo())) {
            DBOSSConfig ossConfig = sysConfigService.getOssConfig();
            payOrder.addExt("channelOrderNoBar", ossConfig.getOssPublicSiteUrl() + "/bar/" + payOrder.getChannelOrderNo());
        }
        if (payOrder.getStoreUserId() != null) {
            SysUser sysUser = sysUserService.getById(payOrder.getStoreUserId());
            payOrder.addExt("storeUserName", sysUser.getRealname());
        }
        return ApiRes.ok(payOrder);
    }

    /**
     * 发起订单退款
     * @author terrfly
     * @site https://www.jeequan.com
     * @date 2021/6/17 16:38
     */
    @MethodLog(remark = "发起订单退款")
    @PreAuthorize("hasAuthority('ENT_PAY_ORDER_REFUND')")
    @PostMapping("/refunds/{payOrderId}")
    public ApiRes refund(@PathVariable("payOrderId") String payOrderId) {

        Long refundAmount = getRequiredAmountL("refundAmount");
        String refundReason = getValStringRequired("refundReason");

        // 验证支付密码
        sysUserService.userSipwValidate(getCurrentUser().getSysUserId(), Base64.decodeStr(getValStringRequired("refundPassword")), true);

        MchInfo mchInfo = mchInfoService.getById(getCurrentMchNo());

        PayOrder payOrder = payOrderService.getById(payOrderId);
        if (payOrder == null || !payOrder.getMchNo().equals(getCurrentMchNo())) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }

        if(payOrder.getState() != PayOrder.STATE_SUCCESS){
            throw new BizException("订单状态不正确");
        }

        if(payOrder.getRefundAmount() + refundAmount > payOrder.getAmount()){
            throw new BizException("退款金额超过订单可退款金额！");
        }

        if (!mchInfo.getRefundMode().contains(MchInfo.REFUND_MODEL_PLAT)) {
            throw new BizException("无退款权限！");
        }

        RefundOrderCreateRequest request = new RefundOrderCreateRequest();
        RefundOrderCreateReqModel model = new RefundOrderCreateReqModel();
        model.setPas(SysConfigService.PLATFORM_API_SECRET); // 通信秘钥
        request.setBizModel(model);

        model.setMchNo(payOrder.getMchNo());     // 商户号
        model.setAppId(payOrder.getAppId());
        model.setPayOrderId(payOrderId);
        model.setMchRefundNo(SeqKit.genMhoOrderId());
        model.setRefundAmount(refundAmount);
        model.setRefundReason(refundReason);
        model.setCurrency("CNY");

        MchApp mchApp = mchAppService.getById(payOrder.getAppId());

        JeepayClient jeepayClient = new JeepayClient(sysConfigService.getDBApplicationConfig().getPaySiteUrl(), mchApp.getAppSecret());

        try {
            RefundOrderCreateResponse response = jeepayClient.execute(request);
            if(response.getCode() != 0){
                throw new BizException(response.getMsg());
            }
            return ApiRes.ok(response.get());
        } catch (JeepayException e) {
            throw new BizException(e.getMessage());
        }
    }

    /**
     * @author: xiaoyu
     * @date: 2022/2/10 17:00
     * @describe: 订单列表统计
     */
    @PreAuthorize("hasAuthority('ENT_ORDER_COUNT')")
    @RequestMapping(value="/count", method = RequestMethod.GET)
    public ApiRes count() {
        PayOrder payOrder = getObject(PayOrder.class);
        payOrder.setMchNo(getCurrentMchNo());
        JSONObject paramJSON = getReqParamJSON();
        paramJSON.put("mchNo", getCurrentMchNo());

        // 门店ID条件
        List<Long> storeIdList = getCurrentUser().getStoreIdList();
        paramJSON.put("storeIdList", storeIdList);
        // JSONObject resMap = payOrderService.orderCount(payOrder, paramJSON, null);

        // 查询支付、退款金额 笔数
        Map resMap = statsTradeService.selectTotalByTransaction(paramJSON, null);

        resMap.put("allPayCount", resMap.get("allCount")); // 总订单数
        resMap.put("mchFeeAmount", resMap.get("fee"));
        resMap.put("failPayAmount", ((BigDecimal) resMap.get("allPayAmount")).subtract(((BigDecimal) resMap.get("allAmount"))));
        resMap.put("failPayCount", ((BigDecimal) resMap.get("allPayCount")).subtract(((BigDecimal) resMap.get("payCount"))));
        resMap.put("allCount", resMap.get("payCount"));

        return ApiRes.ok(resMap);
    }

    /**
     * @author: xiaoyu
     * @date: 2022/1/14 9:45
     * @describe: 订单列表数据导出
     */
    @RequestMapping(value="/exportExcel", method = RequestMethod.GET)
    public void exportExcel() {
        try {

            PayOrder payOrder = getObject(PayOrder.class);
            payOrder.setMchNo(getCurrentMchNo());
            JSONObject paramJSON = getReqParamJSON();
            LambdaQueryWrapper<PayOrder> wrapper = PayOrder.gw();

            IPage<PayOrder> pages = payOrderService.listByPage(getIPage(true), payOrder, paramJSON, wrapper);
            // 得到所有支付方式
            Map<String, String> payWayNameMap = new HashMap<>();
            List<PayWay> payWayList = payWayService.list();
            for (PayWay payWay:payWayList) {
                payWayNameMap.put(payWay.getWayCode(), payWay.getWayName());
            }
            // 设置接口名称
            setIfName(pages.getRecords());
            List<JSONObject> newList = new LinkedList<>();
            for (PayOrder order:pages.getRecords()) {
                JSONObject object = (JSONObject) JSONObject.toJSON(order);
                // 支付方式名称
                if (StringUtils.isNotEmpty(payWayNameMap.get(order.getWayCode()))) {
                    object.put("wayName", payWayNameMap.get(order.getWayCode()));
                }else {
                    object.put("wayName", order.getWayCode());
                }
                if (order.getExt() != null && StringUtils.isNotEmpty(order.getExt().getString("ifName"))) {
                    object.put("ifCodeAndName", order.getExt().getString("ifName") + "(" + order.getIfCode() + ")");
                }else {
                    object.put("ifCodeAndName", order.getIfCode());
                }
                object.put("amount", AmountUtil.convertCent2Dollar(order.getAmount()));
                object.put("refundAmount", AmountUtil.convertCent2Dollar(order.getRefundAmount()));
                object.put("mchFeeAmount", AmountUtil.convertCent2Dollar(order.getMchFeeAmount().longValue()));
                object.put("mchOrderFeeAmount", AmountUtil.convertCent2Dollar(order.getMchOrderFeeAmount().longValue()));
                newList.add(object);
            }

            List<MchPayOrderExportExcel> linkedList = JSONArray.parseArray(JSONArray.toJSONString(newList), MchPayOrderExportExcel.class);
            // excel输出
            ExcelUtil.exportExcel(linkedList, "支付订单", "支付订单", MchPayOrderExportExcel.class, "支付订单", response);
        }catch (Exception e) {
            logger.error("导出excel失败", e);
            throw new BizException("导出订单失败！");
        }

    }

    /**
     * @Author: ZhuXiao
     * @Description: 订单打印
     * @Date: 10:43 2022/01/13
     */
    @PreAuthorize("hasAuthority('ENT_PAY_ORDER_VIEW')")
    @GetMapping("/print/{payOrderId}")
    public ApiRes print(@PathVariable("payOrderId") String payOrderId) {
        PayOrder payOrder = payOrderService.getById(payOrderId);
        if (payOrder == null) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }
        if (!payOrder.getMchNo().equals(getCurrentMchNo())) {
            return ApiRes.fail(ApiCodeEnum.SYS_PERMISSION_ERROR);
        }

        PayOrderInfo4Device printPayOrderInfo = new PayOrderInfo4Device();
        BeanUtil.copyProperties(payOrder, printPayOrderInfo);

        try {
            // 查询打印设备
            List<JSONObject> deviceList = mchStoreDeviceService.selectAvailableDeviceList(payOrder.getMchNo(), payOrder.getStoreId(), Arrays.asList(DeviceProvideConfig.DEVICE_TYPE_PRINTER));
            if (CollectionUtils.isEmpty(deviceList)) {
                return ApiRes.customFail("打印机未配置");
            }

            // 循环调用单个设备播报
            for (JSONObject deviceParams : deviceList) {

                // 设备类型
                String provider = deviceParams.getString("provider");
                IPrinterService printerService = SpringBeansUtil.getBean(provider + "PrinterService", IPrinterService.class);

                printerService.send(deviceParams, printPayOrderInfo);
            }

            return ApiRes.ok();
        } catch (BizException e) {
            throw e;
        }
    }

}
