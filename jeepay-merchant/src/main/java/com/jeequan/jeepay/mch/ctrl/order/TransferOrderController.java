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

import cn.hutool.core.util.DesensitizedUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.jeequan.jeepay.core.constants.ApiCodeEnum;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.export.TransferOrderExportExcel;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.core.utils.ExcelUtil;
import com.jeequan.jeepay.db.entity.TransferOrder;
import com.jeequan.jeepay.mch.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.TransferOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;


/**
* 转账订单api
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/8/13 10:52
*/
@RestController
@RequestMapping("/api/transferOrders")
public class TransferOrderController extends CommonCtrl {

    @Autowired private TransferOrderService transferOrderService;

    /** list **/
    @PreAuthorize("hasAuthority('ENT_TRANSFER_ORDER_LIST')")
    @RequestMapping(value="", method = RequestMethod.GET)
    public ApiRes list() {

        TransferOrder transferOrder = getObject(TransferOrder.class);
        JSONObject paramJSON = getReqParamJSON();
        LambdaQueryWrapper<TransferOrder> wrapper = TransferOrder.gw();
        wrapper.eq(TransferOrder::getMchNo, getCurrentMchNo());
        IPage<TransferOrder> pages = transferOrderService.pageList(getIPage(), wrapper, transferOrder, paramJSON);
        pages.getRecords().stream().forEach(item ->{
            /** 数据脱敏 **/
            // 账户名
            item.setAccountName(DesensitizedUtil.chineseName(item.getAccountName()));
            // 账户号
            item.setAccountNo(DesensitizedUtil.bankCard(item.getAccountNo()));
        });
        return ApiRes.page(pages);
    }

    /** detail **/
    @PreAuthorize("hasAuthority('ENT_TRANSFER_ORDER_VIEW')")
    @RequestMapping(value="/{recordId}", method = RequestMethod.GET)
    public ApiRes detail(@PathVariable("recordId") String transferId) {
        TransferOrder refundOrder = transferOrderService.queryMchOrder(getCurrentMchNo(), null, transferId);
        if (refundOrder == null) {
            return ApiRes.fail(ApiCodeEnum.SYS_OPERATION_FAIL_SELETE);
        }
        /** 数据脱敏 **/
        // 账户名
        refundOrder.setAccountName(DesensitizedUtil.chineseName(refundOrder.getAccountName()));
        // 账户号
        refundOrder.setAccountNo(DesensitizedUtil.bankCard(refundOrder.getAccountNo()));

        return ApiRes.ok(refundOrder);
    }

    /**
     * @author: xiaoyu
     * @date: 2022/1/14 9:45
     * @describe: 转账数据导出
     */
    @RequestMapping(value="/exportExcel", method = RequestMethod.GET)
    public void exportExcel() {
        try {
            TransferOrder transferOrder = getObject(TransferOrder.class);
            transferOrder.setMchNo(getCurrentMchNo());

            JSONObject paramJSON = getReqParamJSON();
            LambdaQueryWrapper<TransferOrder> wrapper = TransferOrder.gw();
            IPage<TransferOrder> pages = transferOrderService.pageList(getIPage(true), wrapper, transferOrder, paramJSON);

            List<JSONObject> newList = new LinkedList<>();
            for (TransferOrder order:pages.getRecords()) {
                /** 数据脱敏 **/
                // 账户名
                order.setAccountName(DesensitizedUtil.chineseName(order.getAccountName()));
                // 账户号
                order.setAccountNo(DesensitizedUtil.bankCard(order.getAccountNo()));

                JSONObject object = (JSONObject) JSONObject.toJSON(order);
                object.put("entryType", order.getEntryType().replaceAll("_",""));
                object.put("amount", AmountUtil.convertCent2Dollar(order.getAmount()));
                if (order.getMchOrderFeeAmount() != null) {
                    BigDecimal mchOrderFeeAmount = order.getMchOrderFeeAmount().divide(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP);
                    object.put("mchOrderFeeAmount", mchOrderFeeAmount);
                }else {
                    object.put("mchOrderFeeAmount", "0.00");
                }
                newList.add(object);
            }

            List<TransferOrderExportExcel> linkedList = JSONArray.parseArray(JSONArray.toJSONString(newList), TransferOrderExportExcel.class);
            // excel输出
            ExcelUtil.exportExcel(linkedList, "转账订单", "转账订单", TransferOrderExportExcel.class, "转账订单", response);
        }catch (Exception e) {
            logger.error("导出excel失败", e);
            throw new BizException("导出订单失败！");
        }

    }

    /**
     * @author: xiaoyu
     * @date: 2023/4/26 14:55
     * @describe: 数据统计
     */
    @PreAuthorize("hasAuthority('ENT_TRANSFER_ORDER_COUNT')")
    @RequestMapping(value="/count", method = RequestMethod.GET)
    public ApiRes count() {
        TransferOrder transferOrder = getObject(TransferOrder.class);
        LambdaQueryWrapper<TransferOrder> wrapper = TransferOrder.gw();

        // 商户号
        transferOrder.setMchNo(getCurrentMchNo());

        transferOrder.setState(null);
        // 条件参数
        transferOrderService.selectParams(wrapper, transferOrder);
        Map result = transferOrderService.queryCount(wrapper);

        return ApiRes.ok(result);
    }
}
