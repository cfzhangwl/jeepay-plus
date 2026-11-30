package com.jeequan.jeepay.core.model.orderfee;

import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.PayOrder;
import com.jeequan.jeepay.core.model.applyment.PaywayFee;
import com.jeequan.jeepay.core.utils.AmountUtil;
import com.jeequan.jeepay.core.utils.JeepayKit;
import org.apache.commons.lang3.tuple.MutableTriple;

import java.math.BigDecimal;

/***
* 计算手续费
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2023/10/24 16:12
*/
public class OrderFeeCalHelper {

    /**
     * 功能描述: 计算退款退还手续费
     *
     * @param currentRefundAmountParams 本次退款金额 ( 必须为整数 )
     * @param beforeRefundFeeTotalParams 之前产生的退款的手续费退还的全部金额（不包含本次） ( 必须为整数 )
     * @param payOrder 传入的是 【退款成功】 后的订单DB数据
     * @param paywayFeeByMch 费率公式
     *
     * @Return: <匹配的费率公式String, 商户实际费率费用, 本次退还手续费金额>
     * @Author: terrfly
     * @Date: 2023/10/25 14:11
     */
    public static MutableTriple<String, BigDecimal, BigDecimal> calRefundFee(Long currentRefundAmountParams, BigDecimal beforeRefundFeeTotalParams, PayOrder payOrder, PaywayFee paywayFeeByMch){

        // 处理金额（必须为正数）
        Long currentRefundAmount = Math.abs(currentRefundAmountParams); // 本次退款金额
        Long beforeRefundFeeTotal = beforeRefundFeeTotalParams.abs().longValue(); // 之前产生的退款手续费之和
        Long orderAmount = payOrder.getAmount(); // 订单收单金额
        Long orderFeeLong = payOrder.getMchOrderFeeAmount().longValue(); // 订单收单手续费（首次）

        boolean isLastCount = payOrder.getRefundAmount() >= orderAmount; //是否最后一次的退费 ：payOrder.getRefundAmount() 包括了本次退款金额。

        // 获取原始ifCode
        String ifCodeReal = JeepayKit.getIfCodeOrigin(payOrder.getIfCode());

        Long resultRefundAmount = 0L; // 计算的退费金额
        String resultMchFeeRateStr = ""; // 手续费费率公式快照
        if(CS.IF_CODE.SHENGPAY.equals(ifCodeReal)){ // 盛付通模式： （退款金额/收单金额）* 收单手续费金额（元）

            resultRefundAmount = ( currentRefundAmount * orderFeeLong / orderAmount );  // 20231024群确认： 阶梯费率也是按照此公式来计算。
            resultMchFeeRateStr = paywayFeeByMch.calFeeAndSnapshot(orderAmount).left; // 如果是阶梯， 盛付通还是按照下单的金额来做执行标准。

        }else if(CS.IF_CODE.ALIPAY.equals(ifCodeReal)){ // 支付宝 ： 退款金额 * 收单费率

            resultRefundAmount = paywayFeeByMch.calFee(currentRefundAmount).longValue();
            resultMchFeeRateStr = paywayFeeByMch.calFeeAndSnapshot(orderAmount).left; // 支付宝单笔


        }else if(CS.IF_CODE.WXPAY.equals(ifCodeReal)){ // 微信： https://kf.qq.com/faq/200311maUZNZ200311f67n2q.html?eqid=f81189ba0002798f00000002646594cf

            // 微信模式费率: 本次退款金额 * （剩余手续费金额） / 剩余退款订单金额（不包含本次）   结果四舍五入
            resultRefundAmount = new BigDecimal(currentRefundAmount)
                    .multiply(new BigDecimal(orderFeeLong - beforeRefundFeeTotal))   // payOrder.getRefundAmount() 包含了本次， 需要减掉
                    .divide(new BigDecimal(orderAmount - (payOrder.getRefundAmount() - currentRefundAmount)), 0, BigDecimal.ROUND_HALF_UP).longValue();

            resultMchFeeRateStr = paywayFeeByMch.calFeeAndSnapshot(orderAmount).left; // 微信单笔


        }else{  // 默认： 按照个税模式，  已扣费 - 最新公式结果 = 本次需退还的金额。

            resultRefundAmount = orderFeeLong - beforeRefundFeeTotal - paywayFeeByMch.calFee(orderAmount - payOrder.getRefundAmount()).longValue();
            resultMchFeeRateStr = paywayFeeByMch.calFeeAndSnapshot(orderAmount - payOrder.getRefundAmount()).left; // 实际的公式。
        }

        // 最后一次（盛付通） || 本次结果超出了全部手续费金额（支付宝）
        if(isLastCount || (resultRefundAmount + beforeRefundFeeTotal > orderFeeLong)){
            resultRefundAmount = (orderFeeLong - beforeRefundFeeTotal);
        }

        // 最小为 0
        resultRefundAmount = AmountUtil.minZero(resultRefundAmount);

        // 返回格式 <匹配的费率公式String, 商户实际费率费用, 本次退还手续费金额>
        return MutableTriple.of(
                resultMchFeeRateStr,
                new BigDecimal(AmountUtil.minZero(orderFeeLong - beforeRefundFeeTotal - resultRefundAmount)),
                new BigDecimal(resultRefundAmount)
        );
    }

}
