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

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.export.manager.MgrRefundOrderExportExcel;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.core.utils.ExcelUtil;
import com.jeequan.jeepay.db.entity.RefundOrder;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.RefundOrderService;
import com.jeequan.jeepay.service.impl.StatsTradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * 退款订单类
 *
 * @author pangxiaoyu
 * @site https://www.jeequan.com
 * @date 2021-06-07 07:15
 */
@RestController
@RequestMapping("/api/refundOrder")
public class RefundOrderController extends CommonCtrl {

    @Autowired private RefundOrderService refundOrderService;
    @Autowired private StatsTradeService statsTradeService;

    /**
     * @author: pangxiaoyu
     * @date: 2021/6/7 16:15
     * @describe: 退款订单信息列表
     */
    @PreAuthorize("hasAuthority('ENT_REFUND_LIST')")
    @RequestMapping(value="", method = RequestMethod.GET)
    public ApiRes list() {

        RefundOrder refundOrder = getObject(RefundOrder.class);
        JSONObject paramJSON = getReqParamJSON();
        LambdaQueryWrapper<RefundOrder> wrapper = RefundOrder.gw();

        // 扩展员仅查询自己的数据
        if(getCurrentUser().isEpUser()){
            refundOrder.addExt("queryEpUserMchList", getCurrentUser().getSysUserId());
        }

        IPage<RefundOrder> pages = refundOrderService.pageList(getIPage(), wrapper, refundOrder, paramJSON);

        setIfName(pages.getRecords());

        return ApiRes.page(pages);
    }

    /**
     * @author: pangxiaoyu
     * @date: 2021/6/7 16:15
     * @describe: 退款订单信息
     */
    @PreAuthorize("hasAuthority('ENT_REFUND_ORDER_VIEW')")
    @RequestMapping(value="/{refundOrderId}", method = RequestMethod.GET)
    public ApiRes detail(@PathVariable("refundOrderId") String refundOrderId) {
        RefundOrder refundOrder = refundOrderService.getById(refundOrderId);
        if (refundOrder == null) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }
        return ApiRes.ok(refundOrder);
    }


    /**
     * @author: xiaoyu
     * @date: 2022/1/14 9:45
     * @describe: 退款列表数据导出
     */
    @RequestMapping(value="/exportExcel", method = RequestMethod.GET)
    public void exportExcel() {
        try {

            RefundOrder refundOrder = getObject(RefundOrder.class);
            JSONObject paramJSON = getReqParamJSON();
            LambdaQueryWrapper<RefundOrder> wrapper = RefundOrder.gw();

            // 扩展员仅查询自己的数据
            if(getCurrentUser().isEpUser()){
                refundOrder.addExt("queryEpUserMchList", getCurrentUser().getSysUserId());
            }

            IPage<RefundOrder> pages = refundOrderService.pageList(getIPage(true), wrapper, refundOrder, paramJSON);

            List<JSONObject> newList = new LinkedList<>();
            for (RefundOrder order:pages.getRecords()) {
                JSONObject object = (JSONObject) JSONObject.toJSON(order);
                object.put("payAmount", AmountUtil.convertCent2Dollar(order.getPayAmount()));
                object.put("refundAmount", AmountUtil.convertCent2Dollar(order.getRefundAmount()));
                object.put("refundFeeAmount", AmountUtil.convertCent2Dollar(order.getRefundFeeAmount().longValue()));
                newList.add(object);
            }

            List<MgrRefundOrderExportExcel> linkedList = JSONArray.parseArray(JSONArray.toJSONString(newList), MgrRefundOrderExportExcel.class);
            // excel输出
            ExcelUtil.exportExcel(linkedList, "退款订单", "退款订单", MgrRefundOrderExportExcel.class, "退款订单", response);
        }catch (Exception e) {
            logger.error("导出excel失败", e);
            throw new BizException("导出订单失败！");
        }

    }

    /**
     * @author: xiaoyu
     * @date: 2022/2/10 17:00
     * @describe: 退款列表统计
     */
    @PreAuthorize("hasAuthority('ENT_REFUND_ORDER_COUNT')")
    @RequestMapping(value="/count", method = RequestMethod.GET)
    public ApiRes count() {
        JSONObject paramJSON = getReqParamJSON();

        // 扩展员仅查询自己的数据
        if(getCurrentUser().isEpUser()){
            paramJSON.put("epuserUid", getCurrentUser().getSysUserId());
        }

        // 查询支付、退款金额 笔数
        Map resMap = statsTradeService.selectTotalByTransaction(paramJSON, null);

        resMap.put("refundCount", resMap.get("refundCount")); // 总订单数
        resMap.put("refundAmount", resMap.get("refundAmount"));
        resMap.put("refundFeeAmount", resMap.get("refundFeeAmount"));

        return ApiRes.ok(resMap);
    }
}
