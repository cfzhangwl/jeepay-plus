package com.jeequan.jeepay.core.model.applyment;

import cn.hutool.core.collection.CollUtil;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.utils.AmountUtil;
import lombok.Data;
import org.apache.commons.lang3.tuple.MutablePair;
import org.apache.commons.lang3.tuple.MutableTriple;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/**
 *
 * 支付方式的产品费率定义
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2022/1/6 17:04
 */
@Data
public class PaywayFee implements Comparable{

    /** 单笔固定 、 单笔费率、 单笔阶梯 **/
    public static final String FEE_TYPE_FIX = "FIX";
    public static final String FEE_TYPE_SINGLE = "SINGLE";
    public static final String FEE_TYPE_LEVEL = "LEVEL";
    public static final String FEE_TYPE_FIXANDRATE = "FIXANDRATE"; // 单笔 + 费率（ 目前 仅代理商提现使用该模式 ）
    public static final String FEE_TYPE_TRANSMODE = "TRANSMODE"; // 转账模式：  单笔 + 费率（ 并且可配置最大和保底费用 ）
    public static final String FEE_TYPE_DIVISIONMODE = "DIVISIONMODE"; // 分账模式：  单笔 + 费率（ 并且可配置最大和保底费用 ）

    /** 状态 0-关闭 1-开启 **/
    private Byte state;

    /** 支付方式代码 */
    private String wayCode;

    /**
     * 进件是否显示（仅服务商配置）
     */
    private Byte applymentSupport;

    /** 费率方式 */
    private String feeType;

    /** 免收手续费额度  单位： 分 */
    private Long freeLimit;

    /** 固定费用， 仅FIX生效  单位： 分 */
    private Long fixFee;

    /** 费率（存储的为实际费率值， 如费率为： 0.6% 则存储值为： 0.006） */
    private BigDecimal feeRate;

    /** 费率计算最低收取值 / 阶梯价格1  单位： 分 */
    private Long minFee;

    /** 费率计算最高收取值 / 阶梯价格2  单位： 分 */
    private Long maxFee;

    /** 阶梯定价列表 **/
    List<PaywayFee> levelList;

    /**
     * 主model里保存的是： 借记卡（储蓄卡）的费率设置值
     * creditCardPaywayFee： 贷记卡（信用卡）的费率设置值
     * **/
    private PaywayFee creditCardPaywayFee;

    /** 费率模式 **/
    private String divisionMode;

    /** 是否启用封顶&保底费率 **/
    private Boolean useFeeCeilingAndFloor;

    /** 计算费率值, 精确到0 （分） **/
    public BigDecimal calFee(Long orderAmount){
        return this.calFeeAndSnapshot(orderAmount).right;
    }

    /** 计算费率值, 精确到2 十万分 **/
    public BigDecimal calFeeByScale2(Long orderAmount){
        return this.calFeeAndSnapshot(orderAmount, BigDecimal.ROUND_HALF_UP, 2).right;
    }

    /** 计算费率值 ( 向下取整 ) **/
    public BigDecimal calFeeByRoundFloor(Long orderAmount){
        return this.calFeeAndSnapshot(orderAmount, BigDecimal.ROUND_FLOOR).right;
    }

    /** 计算费率值 ( 参数传递的方式 ) **/
    public BigDecimal calFeeByRoundFloor(Long orderAmount, int roundingMode){
        return this.calFeeAndSnapshot(orderAmount, roundingMode).right;
    }


    /** 转换为： MutableTriple<手续费快照, 商户实际手续费, 本次退还手续费> **/
    public static final MutableTriple<String, Long, Long> convert2MutableTriple(MutablePair<String, Long> mutablePair, Long oldMchFee){
        return MutableTriple.of(mutablePair.getLeft(), mutablePair.getRight(), AmountUtil.minZero(oldMchFee - mutablePair.getRight()));
    }


    /** 转换为： MutableTriple<手续费快照, 商户实际手续费, 本次退还手续费> **/
    public static final MutableTriple<String, BigDecimal, BigDecimal> convert2MutableTriple(MutablePair<String, BigDecimal> mutablePair, BigDecimal oldMchFee){
        return MutableTriple.of(mutablePair.getLeft(), mutablePair.getRight(), AmountUtil.minZero( AmountUtil.bigSubtract(oldMchFee , mutablePair.getRight())));
    }



    /** 计算金额的费率费用 和 快照字符串 (默认按照四舍五入的原则) **/
    public MutablePair<String, BigDecimal> calFeeAndSnapshot(Long orderAmount){
        return calFeeAndSnapshot(orderAmount, BigDecimal.ROUND_HALF_UP);
    }


    /** 计算金额的费率费用 和 快照字符串 **/
    public MutablePair<String, BigDecimal> calFeeAndSnapshot(Long orderAmount, int roundingMode, int scale){

        // 单笔费率
        if(FEE_TYPE_SINGLE.equals(this.feeType)){
            String str = String.format("%s单笔费率：%s", genFreeLimitStr(), AmountUtil.convertPercentage(feeRate, 4));
            return MutablePair.of(str, calFreeLimitAmount(orderAmount, AmountUtil.calPercentageFee(orderAmount, feeRate, roundingMode, scale)));
        }

        // 单笔固定
        if(FEE_TYPE_FIX.equals(this.feeType)){
            String str = String.format("%s单笔固定：%s元", genFreeLimitStr(), AmountUtil.convertCent2Dollar(this.fixFee));
            return MutablePair.of(str, calFreeLimitAmount(orderAmount, new BigDecimal(this.fixFee)));
        }

        // 单笔固定 + 费率
        if(FEE_TYPE_FIXANDRATE.equals(this.feeType)){
            String str = String.format("%s[%s元 + %s]", genFreeLimitStr(),AmountUtil.convertCent2Dollar(this.fixFee), AmountUtil.convertPercentage(feeRate, 4));
            return MutablePair.of(str, calFreeLimitAmount(orderAmount, new BigDecimal(this.fixFee).add(AmountUtil.calPercentageFee(orderAmount, feeRate, roundingMode, scale)) ));
        }

        // 转账模式
        if(FEE_TYPE_TRANSMODE.equals(this.feeType)){
            String str = String.format("单笔[%s元 + %s], 保底%s元, 封顶%s元",
                    AmountUtil.convertCent2Dollar(this.fixFee), AmountUtil.convertPercentage(feeRate, 4),
                    AmountUtil.convertCent2Dollar(this.getMinFee()), AmountUtil.convertCent2Dollar(this.getMaxFee())
            );

            // 订单金额 为 0 ， 不收取任何费用：  20231018讨论决定， 若全额退款， 不收取任何费用。
            if(orderAmount == 0){
                return MutablePair.of(str, BigDecimal.ZERO);
            }

            BigDecimal fee = calFreeLimitAmount(orderAmount, new BigDecimal(this.fixFee).add(AmountUtil.calPercentageFee(orderAmount, feeRate, roundingMode, scale)));

            // 费用超过 最大费率
            if(this.maxFee != null && fee.compareTo(new BigDecimal(this.maxFee)) > 0){
                return MutablePair.of(str, calFreeLimitAmount(orderAmount, new BigDecimal(this.maxFee)));
            }

            // 费用小于 保底费率
            if(this.minFee != null && fee.compareTo(new BigDecimal(this.minFee)) < 0){
                return MutablePair.of(str, calFreeLimitAmount(orderAmount, new BigDecimal(this.minFee)));
            }

            return MutablePair.of(str, fee);
        }

        // 分账模式
        if(FEE_TYPE_DIVISIONMODE.equals(this.feeType)){

            long fixFee = this.fixFee == null? 0L : this.fixFee;
            BigDecimal feeRate = this.feeRate == null? BigDecimal.ZERO : this.feeRate;
            long minFee = this.minFee == null ? 0L : this.minFee;
            long maxFee = this.maxFee == null ? 0L : this.maxFee;

            String str = String.format("单笔[%s元 + %s], 保底%s元, 封顶%s元",
                    AmountUtil.convertCent2Dollar(fixFee), AmountUtil.convertPercentage(feeRate, 4),
                    AmountUtil.convertCent2Dollar(minFee), AmountUtil.convertCent2Dollar(maxFee)
            );

            // 订单金额 为 0 ， 不收取任何费用：
            if(orderAmount == 0){
                return MutablePair.of(str, BigDecimal.ZERO);
            }

            BigDecimal fee = calFreeLimitAmount(orderAmount, new BigDecimal(fixFee).add(AmountUtil.calPercentageFee(orderAmount, feeRate, roundingMode, scale)));

            // 费用超过 最大费率
            if(this.maxFee != null && fee.compareTo(new BigDecimal(maxFee)) > 0){
                return MutablePair.of(str, calFreeLimitAmount(orderAmount, new BigDecimal(maxFee)));
            }

            // 费用小于 保底费率
            if(this.minFee != null && fee.compareTo(new BigDecimal(minFee)) < 0){
                return MutablePair.of(str, calFreeLimitAmount(orderAmount, new BigDecimal(minFee)));
            }

            return MutablePair.of(str, fee);
        }

        // 阶梯费率
        // 0 - 100 区间值：  ( ]   左侧大于， 右侧小于等于。
        // 100 - 200

        for (PaywayFee paywayFeeItem : levelList) {

            // ( ]   左侧大于， 右侧小于等于。
            if(paywayFeeItem.getMinFee() < orderAmount && orderAmount <= paywayFeeItem.getMaxFee() ){

                BigDecimal fee = AmountUtil.calPercentageFee(orderAmount, paywayFeeItem.getFeeRate(), roundingMode, scale);

                String str = String.format("%s(%s元-%s元]阶梯费率: %s, 保底%s元, 封顶%s元",
                        genFreeLimitStr(),
                        AmountUtil.convertCent2Dollar(paywayFeeItem.getMinFee()),
                        AmountUtil.convertCent2Dollar(paywayFeeItem.getMaxFee()),
                        AmountUtil.convertPercentage(paywayFeeItem.getFeeRate(), 4),
                        AmountUtil.convertCent2Dollar(this.getMinFee()),
                        AmountUtil.convertCent2Dollar(this.getMaxFee())
                );


                // 费用超过 最大费率
                if(this.maxFee != null && fee.compareTo(new BigDecimal(this.maxFee))   >  0){
                    return MutablePair.of(str, calFreeLimitAmount(orderAmount, new BigDecimal(this.maxFee)));
                }

                // 费用小于 保底费率
                if(this.minFee != null && fee.compareTo(new BigDecimal(this.minFee))  <  0 ){
                    return MutablePair.of(str, calFreeLimitAmount(orderAmount, new BigDecimal(this.minFee)));
                }

                return MutablePair.of(str, calFreeLimitAmount(orderAmount, fee));
            }

        }

        // 无费用
        return MutablePair.of("未匹配到费率阶梯", BigDecimal.ZERO);
    }

    /** 方法重载, 精确到 0 （分） **/
    public MutablePair<String, BigDecimal> calFeeAndSnapshot(Long orderAmount, int roundingMode){
        return calFeeAndSnapshot(orderAmount, roundingMode, 0);
    }

    /**  按照阶梯费率 排序  **/
    @Override
    public int compareTo(Object o) {
        PaywayFee compareFee = (PaywayFee) o;
        return this.minFee.compareTo(compareFee.minFee);
    }


    /**  比较两个费率的配置 是否满足 传入的 预期值 expect：
     *   单笔比较费率，  阶梯比较每个阶梯的费率值和最大、 最小收费。
     *  如配置错误， 或比较不正确， 直接抛异常。
     * 0 ： 相等
     * 1： 当前 > 传入
     * -1： 当前 < 传入
     * 10： 当前 >= 传入
     * -10： 当前 <= 传入
     * **/

    public void compareByFee(PaywayFee compareFee, int expect, String infoName) {

        // 费率方式不同
        if(!this.feeType.equals(compareFee.getFeeType())){
            throw new BizException(String.format("[%s]的费率计算方式与[%s]的配置不一致", this.wayCode, infoName));
        }

        // 单笔费率
        if(PaywayFee.FEE_TYPE_SINGLE.equals(this.feeType)){

            // 比较费率值即可
            int result = this.feeRate.compareTo(compareFee.getFeeRate());

            if(!judgeResult(expect, result)){ // 不满足规则
                throw new BizException(String.format("[%s]设置费率{%s} 需要【%s】【%s】的当前配置值：{%s}",
                        this.wayCode, AmountUtil.convertPercentage(this.feeRate, 4), expect2Str(expect), infoName, AmountUtil.convertPercentage(compareFee.feeRate, 4)));
            }

            // 满足条件
            return ;
        }

        // 转账模式费率
        if(PaywayFee.FEE_TYPE_TRANSMODE.equals(this.feeType)){

            // 判断 固定金额
            if(!judgeResult(expect, this.fixFee.compareTo(compareFee.fixFee))){
                throw new BizException(String.format("[%s]设置费率固定费用{%s} 需要【%s】【%s】的当前配置值：{%s}",
                        this.wayCode, AmountUtil.convertCent2Dollar(this.fixFee), expect2Str(expect), infoName, AmountUtil.convertCent2Dollar(compareFee.fixFee)));
            }

            int result = this.feeRate.compareTo(compareFee.getFeeRate());

            if(!judgeResult(expect, result)){ // 不满足规则
                throw new BizException(String.format("[%s]设置费率{%s} 需要【%s】【%s】的当前配置值：{%s}",
                        this.wayCode, AmountUtil.convertPercentage(this.feeRate, 4), expect2Str(expect), infoName, AmountUtil.convertPercentage(compareFee.feeRate, 4)));
            }

            // 判断 最大值
            if(!judgeResult(expect, this.maxFee.compareTo(compareFee.maxFee))){
                throw new BizException(String.format("[%s]设置封顶费用{%s} 需要【%s】【%s】的当前配置值：{%s}",
                        this.wayCode, AmountUtil.convertCent2Dollar(this.maxFee), expect2Str(expect), infoName, AmountUtil.convertCent2Dollar(compareFee.maxFee)));
            }

            // 判断 最小值
            if(!judgeResult(expect, this.minFee.compareTo(compareFee.minFee))){
                throw new BizException(String.format("[%s]设置保底费用{%s} 需要【%s】【%s】的当前配置值：{%s}",
                        this.wayCode, AmountUtil.convertCent2Dollar(this.minFee), expect2Str(expect), infoName, AmountUtil.convertCent2Dollar(compareFee.minFee)));
            }

            // 满足条件
            return ;
        }

        // 分账模式费率
        if(PaywayFee.FEE_TYPE_DIVISIONMODE.equals(this.feeType)){

            // 费率模式是否一致，若不一致则抛异常
            if(!this.divisionMode.equals(compareFee.getDivisionMode())){
                throw new BizException(String.format("[%s]的费率计算方式与[%s]的配置不一致", this.wayCode, infoName));
            }

            // 保底封顶配置是否一致，若不一致则抛异常
            if(this.useFeeCeilingAndFloor != null && !this.useFeeCeilingAndFloor.equals(compareFee.useFeeCeilingAndFloor)){
                throw new BizException(String.format("[%s]的费率【封顶配置】与[%s]的配置不一致", this.wayCode, infoName));
            }

            // 如果费率模式为单笔固定金额
            if (PaywayFee.FEE_TYPE_FIX.equals(compareFee.divisionMode)) {
                // 判断 固定金额
                if(!judgeResult(expect, this.fixFee.compareTo(compareFee.fixFee))){
                    throw new BizException(String.format("[%s]设置费率固定费用{%s} 需要【%s】【%s】的当前配置值：{%s}",
                            this.wayCode, AmountUtil.convertCent2Dollar(this.fixFee), expect2Str(expect), infoName, AmountUtil.convertCent2Dollar(compareFee.fixFee)));
                }
            }
            // 如果费率模式为单笔固定费率
            if (PaywayFee.FEE_TYPE_SINGLE.equals(compareFee.divisionMode)) {
                int result = this.feeRate.compareTo(compareFee.getFeeRate());

                if(!judgeResult(expect, result)){ // 不满足规则
                    throw new BizException(String.format("[%s]设置费率{%s} 需要【%s】【%s】的当前配置值：{%s}",
                            this.wayCode, AmountUtil.convertPercentage(this.feeRate, 4), expect2Str(expect), infoName, AmountUtil.convertPercentage(compareFee.feeRate, 4)));
                }
            }
            // 如果费率模式为固定金额+固定费率
            if (PaywayFee.FEE_TYPE_FIXANDRATE.equals(compareFee.divisionMode)) {
                // 判断 固定金额
                if(!judgeResult(expect, this.fixFee.compareTo(compareFee.fixFee))){
                    throw new BizException(String.format("[%s]设置费率固定费用{%s} 需要【%s】【%s】的当前配置值：{%s}",
                            this.wayCode, AmountUtil.convertCent2Dollar(this.fixFee), expect2Str(expect), infoName, AmountUtil.convertCent2Dollar(compareFee.fixFee)));
                }

                int result = this.feeRate.compareTo(compareFee.getFeeRate());

                if(!judgeResult(expect, result)){ // 不满足规则
                    throw new BizException(String.format("[%s]设置费率{%s} 需要【%s】【%s】的当前配置值：{%s}",
                            this.wayCode, AmountUtil.convertPercentage(this.feeRate, 4), expect2Str(expect), infoName, AmountUtil.convertPercentage(compareFee.feeRate, 4)));
                }
            }

            // 若封顶保底配置开启，那么校验封顶保底是否满足条件
            if(this.useFeeCeilingAndFloor){
                // 判断 最大值
                if(!judgeResult(expect, this.maxFee.compareTo(compareFee.maxFee))){
                    throw new BizException(String.format("[%s]设置封顶费用{%s} 需要【%s】【%s】的当前配置值：{%s}",
                            this.wayCode, AmountUtil.convertCent2Dollar(this.maxFee), expect2Str(expect), infoName, AmountUtil.convertCent2Dollar(compareFee.maxFee)));
                }

                // 判断 最小值
                if(!judgeResult(expect, this.minFee.compareTo(compareFee.minFee))){
                    throw new BizException(String.format("[%s]设置保底费用{%s} 需要【%s】【%s】的当前配置值：{%s}",
                            this.wayCode, AmountUtil.convertCent2Dollar(this.minFee), expect2Str(expect), infoName, AmountUtil.convertCent2Dollar(compareFee.minFee)));
                }
            }
            // 满足条件
            return ;
        }

        // 以下为： 阶梯费率

        // 两侧 数量不一致
        if(
                (CollUtil.isEmpty(this.levelList) && !CollUtil.isEmpty(compareFee.getLevelList())) ||
                        (! CollUtil.isEmpty(this.levelList) && CollUtil.isEmpty(compareFee.getLevelList()))
        ){
            throw new BizException(String.format("[%s]的阶梯费率数量与[%s]的配置数量不一致", this.wayCode, infoName));
        }



        // 判断 最大值
        if(!judgeResult(expect, this.maxFee.compareTo(compareFee.maxFee))){
            throw new BizException(String.format("[%s]设置封顶费用{%s} 需要【%s】【%s】的当前配置值：{%s}",
                    this.wayCode, AmountUtil.convertCent2Dollar(this.maxFee), expect2Str(expect), infoName, AmountUtil.convertCent2Dollar(compareFee.maxFee)));
        }

        // 判断 最小值
        if(!judgeResult(expect, this.minFee.compareTo(compareFee.minFee))){
            throw new BizException(String.format("[%s]设置保底费用{%s} 需要【%s】【%s】的当前配置值：{%s}",
                    this.wayCode, AmountUtil.convertCent2Dollar(this.minFee), expect2Str(expect), infoName, AmountUtil.convertCent2Dollar(compareFee.minFee)));
        }


        // 阶梯费率 全部为空的
        if(CollUtil.isEmpty(this.levelList)){
            return;
        }

        // 阶梯费率 数量不一致
        if(this.levelList.size() != compareFee.levelList.size()){
            throw new BizException(String.format("[%s]的阶梯费率数量与[%s]的配置数量不一致", this.wayCode, infoName));
        }

        // 按照阶梯排序
        Collections.sort(this.levelList);
        Collections.sort(compareFee.levelList);


        for (int i = 0; i < this.levelList.size(); i++) {

            PaywayFee c1 = this.levelList.get(i);
            PaywayFee c2 = compareFee.levelList.get(i);

            // 阶梯费率的阶梯金额不一致
            if(c1.minFee.longValue() != c2.minFee.longValue()){
                throw new BizException(String.format("[%s]的第[%s]阶梯起始金额与[%s]的配置不一致", this.wayCode,  (i + 1), infoName));
            }

            // 阶梯费率的阶梯金额不一致
            if(c1.maxFee.longValue() != c2.maxFee.longValue()){
                throw new BizException(String.format("[%s]的第[%s]阶梯结束金额与[%s]的配置不一致", this.wayCode,  (i + 1), infoName));
            }

            // 判断阶梯费率
            if(!judgeResult(expect, c1.feeRate.compareTo(c2.feeRate))) {

                throw new BizException(String.format("[%s]的第[%s]阶梯设置费率{%s} 需要【%s】【%s】的阶梯配置值：{%s}",
                        this.wayCode, (i + 1), AmountUtil.convertPercentage(c1.feeRate, 4), expect2Str(expect), infoName, AmountUtil.convertPercentage(c2.feeRate, 4)));
            }
        }
    }


    /** 判断预期是否满足 */
    private boolean judgeResult(int expect, int result){

        // 相等
        if(expect == result){
            return true;
        }

        // 或者相等
        if( expect == -10 && result <= 0 ){
            return true;
        }

        // 或者相等
        if( expect == 10 && result >= 0 ){
            return true;
        }

        // 不满足
        return false;
    }

    private String expect2Str(int expect){

        if(expect == 0){
            return "等于";
        }else if(expect == 1){
            return "大于";
        }else if(expect == -1){
            return "小于";
        }else if(expect == 10){
            return "大于等于";
        }else if(expect == -10){
            return "小于等于";
        }

        return null;
    }


    /** 获取免费字符串 **/
    private String genFreeLimitStr(){

        if(this.freeLimit == null){
            return "";
        }

        return AmountUtil.convertCent2Dollar(this.freeLimit) + "元内免手续费, ";
    }

    /** 获取是否免费 **/
    private BigDecimal calFreeLimitAmount(Long orderAmount, BigDecimal fee){

        if(this.freeLimit == null){
            return fee;
        }

        if(orderAmount <= this.freeLimit){
            return BigDecimal.ZERO;
        }
        return fee;
    }


}
