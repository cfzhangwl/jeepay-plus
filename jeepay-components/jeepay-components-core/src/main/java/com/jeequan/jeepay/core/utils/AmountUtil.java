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
package com.jeequan.jeepay.core.utils;

import org.apache.commons.lang3.StringUtils;

import java.math.BigDecimal;

/**
 * @Description: 金额工具类
 * @author dingzhiwei jmdhappy@126.com
 * @date 2017-07-05
 * @version V1.0
 * @Copyright: www.xxpay.org
 */
public class AmountUtil {

    /**
     * 将字符串"元"转换成"分"
     * @param str
     * @return
     */
    public static String convertDollar2Cent(String str) {

        return Long.toString(convertDollar2CentLong(str));
        // 以下为 旧模式， 会提示： The program calls a method that parses doubles and can cause the thread to hang. 检测静态漏洞
//        DecimalFormat df = new DecimalFormat("0.00");
//        StringBuffer sb = df.format(Double.parseDouble(str),
//                new StringBuffer(), new FieldPosition(0));
//        int idx = sb.toString().indexOf(".");
//        sb.deleteCharAt(idx);
//        for (; sb.length() != 1;) {
//            if(sb.charAt(0) == '0') {
//                sb.deleteCharAt(0);
//            } else {
//                break;
//            }
//        }
//        return sb.toString();
    }

    /**
     * 将字符串"元"转换成"分"  Long类型 默认返回0
     * @param str
     * @return
     */
    public static Long convertDollar2CentLongDefZero(String str) {
        if (StringUtils.isBlank(str)) {
            return 0L;
        }
        return convertDollar2CentLong(str);
    }

    /**
     * 将字符串"元"转换成"分"  Long类型
     * @param str
     * @return
     */
    public static Long convertDollar2CentLong(String str) {
        return new BigDecimal(str).multiply(new BigDecimal(100)).setScale(0, BigDecimal.ROUND_FLOOR).longValue();
    }

    /**
     * 将Long "分"转换成"元"（长格式），如：100分被转换为1.00元。
     * @param s
     * @return
     */
    public static BigDecimal convertCent2DollarBigDecimal(Long s){
        if(s == null) {
            return null;
        }
        return new BigDecimal(s).divide(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 将字符串"分"转换成"元"（长格式），如：100分被转换为1.00元。
     * @param s
     * @return
     */
    public static String convertCent2Dollar(String s) {
        if("".equals(s) || s ==null){
            return "";
        }
        long l;
        if(s.length() != 0) {
            if(s.charAt(0) == '+') {
                s = s.substring(1);
            }
            l = Long.parseLong(s);
        } else {
            return "";
        }
        boolean negative = false;
        if(l < 0) {
            negative = true;
            l = Math.abs(l);
        }
        s = Long.toString(l);
        if(s.length() == 1) {
            return(negative ? ("-0.0" + s) : ("0.0" + s));
        }
        if(s.length() == 2) {
            return(negative ? ("-0." + s) : ("0." + s));
        } else {
            return(negative ? ("-" + s.substring(0, s.length() - 2) + "." + s
                    .substring(s.length() - 2)) : (s.substring(0,
                    s.length() - 2)
                    + "." + s.substring(s.length() - 2)));
        }
    }



    /**
     * 将Long "分"转换成"元"（长格式），如：100分被转换为1.00元。
     * @param s
     * @return
     */
    public static String convertCent2Dollar(Long s){
        if(s == null) {
            return "";
        }
        return new BigDecimal(s).divide(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP).toString();
    }

    /**
     * 将字符串"分"转换成"元"（短格式），如：100分被转换为1元。
     * @param s
     * @return
     */
    public static String convertCent2DollarShort(String s) {
        String ss = convertCent2Dollar(s);
        ss = "" + Double.parseDouble(ss);
        if(ss.endsWith(".0")) {
            return ss.substring(0, ss.length() - 2);
        }
        if(ss.endsWith(".00")) {
            return ss.substring(0, ss.length() - 3);
        } else {
            return ss;
        }
    }


    /**
     * 计算百分比类型的各种费用值  （订单金额 * 真实费率  结果四舍五入并保留0位小数 ）
     *
     * @author terrfly
     * @site https://www.jeequan.com
     * @date 2021/8/20 14:53
     *  @param amount 订单金额  （保持与数据库的格式一致 ，单位：分）
     * @param rate 费率   （保持与数据库的格式一致 ，真实费率值，如费率为0.55%，则传入 0.0055）
     */
    public static BigDecimal calPercentageFee(Long amount, BigDecimal rate){
        return calPercentageFee(amount, rate, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 计算百分比类型的各种费用值  （订单金额 * 真实费率  结果四舍五入并保留0位小数 ）
     *
     * @author terrfly
     * @site https://www.jeequan.com
     * @date 2021/8/20 14:53
     * @param amount 订单金额  （保持与数据库的格式一致 ，单位：分）
     * @param rate 费率   （保持与数据库的格式一致 ，真实费率值，如费率为0.55%，则传入 0.0055）
     * @param mode 模式 参考：BigDecimal.ROUND_HALF_UP(四舍五入)   BigDecimal.ROUND_FLOOR（向下取整）
     */
    public static BigDecimal calPercentageFee(Long amount, BigDecimal rate, int mode, int scale){
        //费率乘以订单金额   结果四舍五入并保留0位小数
        return new BigDecimal(amount).multiply(rate).setScale(scale, mode);
    }

    /**
     * 方法重载, 精确到0位（分）
     */
    public static BigDecimal calPercentageFee(Long amount, BigDecimal rate, int mode){
        return calPercentageFee(amount, rate, mode, 0);
    }


    /** 最小 0  **/
    public static Long minZero(Long amount){

        if(amount == null){
            return null;
        }

        return amount < 0L ? 0L : amount;
    }

    /** 最小 0  **/
    public static BigDecimal minZero(BigDecimal amount){

        if(amount == null){
            return null;
        }

        return amount.compareTo(BigDecimal.ZERO) < 0L ? BigDecimal.ZERO : amount;
    }

    /** 最大 0  **/
    public static Long maxZero(Long amount){

        if(amount == null){
            return null;
        }

        return amount > 0L ? 0L : amount;
    }

    /** 最大 0  **/
    public static BigDecimal maxZero(BigDecimal amount){

        if(amount == null){
            return null;
        }

        return amount.compareTo(BigDecimal.ZERO) > 0L ? BigDecimal.ZERO : amount;
    }


    /** 美化百分比  **/
    public static String convertPercentage(BigDecimal num){
        return convertPercentage(num, 2);
    }

    /** 美化百分比  **/
    public static String convertPercentage(BigDecimal num, int scale){
        return num.multiply(new BigDecimal("100")).setScale(scale, BigDecimal.ROUND_HALF_UP).toPlainString() + "%";
    }



    /**
     * 整改支持小数点后六位分润数据的新增函数， 避免超位导致保存失败。
     */
    public static BigDecimal bigAdd(BigDecimal a, BigDecimal b){
        return a.add(b).setScale(6, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 整改支持小数点后六位分润数据的新增函数， 避免超位导致保存失败。
     */
    public static BigDecimal bigSubtract(BigDecimal a, BigDecimal b){
        return a.subtract(b).setScale(6, BigDecimal.ROUND_HALF_UP);
    }


    /**
     * 整改支持小数点后六位分润数据的新增函数， 避免超位导致保存失败。
     *  先+  后- 操作。
     */
    public static BigDecimal bigAddAfterSub(BigDecimal a, BigDecimal b, BigDecimal c){
        return bigSubtract(bigAdd(a, b), c);
    }

    /**
     * 整改支持小数点后六位分润数据的新增函数， 避免超位导致保存失败。
     */
    public static BigDecimal bigMultiply(BigDecimal a, BigDecimal b){
        return a.multiply(b).setScale(6, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 整改支持小数点后六位分润数据的新增函数， 避免超位导致保存失败。
     */
    public static BigDecimal bigDivide(BigDecimal a, BigDecimal b){
        return a.divide(b, 6, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 统一处理， 如longvalue报错， 这里统一修改。
     */
    public static Long longValue(BigDecimal a){
        return a.longValue();
    }


}
