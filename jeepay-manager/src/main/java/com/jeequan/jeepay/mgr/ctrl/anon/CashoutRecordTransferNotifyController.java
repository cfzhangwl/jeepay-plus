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
package com.jeequan.jeepay.mgr.ctrl.anon;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.db.entity.CashoutRecord;
import com.jeequan.jeepay.db.entity.MchApp;
import com.jeequan.jeepay.db.entity.OrderProfitSettRecord;
import com.jeequan.jeepay.db.entity.TransferOrder;
import com.jeequan.jeepay.mgr.ctrl.CommonCtrl;
import com.jeequan.jeepay.service.impl.CashoutRecordService;
import com.jeequan.jeepay.service.impl.MchAppService;
import com.jeequan.jeepay.service.impl.OrderProfitSettRecordService;
import com.jeequan.jeepay.service.impl.TransferOrderService;
import com.jeequan.jeepay.util.JeepayKit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/***
* 选择转账通道：  异步回调接口的实现
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2023/9/25 10:58
*/
@RestController
@RequestMapping("/api/anon/cashoutRecordTransferNotify")
public class CashoutRecordTransferNotifyController extends CommonCtrl {

    @Autowired private MchAppService mchAppService;
    @Autowired private CashoutRecordService cashoutRecordService;
    @Autowired private OrderProfitSettRecordService orderProfitSettRecordService;
    @Autowired private TransferOrderService transferOrderService;

    @RequestMapping("/callback")
    public void cashoutRecordTransferNotifyCallback() throws Exception {

        response.setContentType("text/xml;charset=UTF-8");

        //请求参数
        JSONObject params = getReqParamJSON();

        String mchNo = params.getString("mchNo");
        String appId = params.getString("appId");
        String sign = params.getString("sign");
        MchApp mchApp = mchAppService.getById(appId);
        if(mchApp == null || !mchApp.getMchNo().equals(mchNo)){
            response.getWriter().print("app is not exists");
            return;
        }

        params.remove("sign");
        if(!JeepayKit.getSign(params, mchApp.getAppSecret()).equalsIgnoreCase(sign)){
            response.getWriter().print("sign fail");
            return;
        }


        // 转账订单号
        String transferId = params.getString("transferId");

        // 提现单号
        Long rid = JSON.parseObject(params.getString("extParam")).getLong("rid");


        CashoutRecord dbRecord = cashoutRecordService.getById(rid);
        if(dbRecord == null){
            response.getWriter().print("提现订单不存在");
            return;
        }

        // 已经成功 or 失败
        if(dbRecord.getState() == CashoutRecord.CASHOUT_STATE_SETT_SUCCESS || dbRecord.getState() == CashoutRecord.CASHOUT_STATE_SETT_FAIL){
            response.getWriter().print("SUCCESS");
            return ;
        }

        if(dbRecord.getState() != CashoutRecord.CASHOUT_STATE_SETT_ING){
            response.getWriter().print("结算单状态不是结算中");
            return ;
        }

        // 出现该情况： 比如转账业务没有完成， 异步订单先过来的时候。
        if(!transferId.equals(dbRecord.getTransferOrderId())){
            response.getWriter().print("转账订单号不存在等稍后重试");
            return ;
        }

        // 转账成功
        if(params.getByte("state") == TransferOrder.STATE_SUCCESS){
            cashoutRecordService.audit(rid, CashoutRecord.CASHOUT_STATE_SETT_SUCCESS, null, null);
        }

        // 转账失败
        if(params.getByte("state") == TransferOrder.STATE_FAIL){
            cashoutRecordService.audit(rid, CashoutRecord.CASHOUT_STATE_SETT_FAIL, "转账失败：" +params.getString("errMsg"), null);
        }

        // 计算平台实际成本
        TransferOrder transferOrder = transferOrderService.getById(transferId);

        // 查询商户的费率费用 ( 不查询分润表数据， 此处查询订单表， 考虑普通商户不存在数据 )
        Long mchFee = transferOrder.getMchOrderFeeAmount().longValue();

        // 查询平台的佣金收益
        OrderProfitSettRecord orderProfitSettRecordByPlatForm = orderProfitSettRecordService.getOne(OrderProfitSettRecord.gw()
                        .eq(OrderProfitSettRecord::getPayOrderId, transferId)
                        .eq(OrderProfitSettRecord::getInfoId, CS.INFO_ID_ENUM.PLATFORM_PROFIT).eq(OrderProfitSettRecord::getInfoType, CS.SYS_ROLE_TYPE.PLATFORM)
                        .eq(OrderProfitSettRecord::getCalType, OrderProfitSettRecord.CAL_TYPE_TRANS_ORDER)
                , false
        );

        if(mchFee != null){

            CashoutRecord cashoutRecord = new CashoutRecord();
            cashoutRecord.setRid(rid);

            //  平台真实成本费用（ 来自转账订单数据 = 自营商户费率费用 - 平台利润 ）
            if(orderProfitSettRecordByPlatForm != null){
                cashoutRecord.setTransferPlatformCostAmount(AmountUtil.minZero(mchFee - orderProfitSettRecordByPlatForm.getCalProfitAmount().longValue()));
            }

            // 商户费率费用
            cashoutRecord.setTransferPlatformMchfeeAmount(mchFee);
            cashoutRecordService.updateById(cashoutRecord);
        }

        response.getWriter().print("SUCCESS");
    }
}
