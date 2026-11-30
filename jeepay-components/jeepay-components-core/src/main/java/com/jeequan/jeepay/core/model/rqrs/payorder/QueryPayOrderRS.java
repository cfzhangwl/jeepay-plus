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
package com.jeequan.jeepay.core.model.rqrs.payorder;

import com.jeequan.jeepay.core.entity.PayOrder;
import com.jeequan.jeepay.core.model.rqrs.AbstractRS;
import lombok.Data;
import org.springframework.beans.BeanUtils;

import java.util.HashSet;
import java.util.Set;

/*
*  查询订单 响应参数
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/6/8 17:40
*/
@Data
public class QueryPayOrderRS extends AbstractRS {

    public static final Set<String> EXT_PRAMS = new HashSet<>();
    static{
         EXT_PRAMS.add("storeId"); EXT_PRAMS.add("lng"); EXT_PRAMS.add("lat");
         EXT_PRAMS.add("qrcId"); EXT_PRAMS.add("wayCodeType"); EXT_PRAMS.add("mchFeeRate");
         EXT_PRAMS.add("mchFeeAmount"); EXT_PRAMS.add("channelUser"); EXT_PRAMS.add("divisionMode");
         EXT_PRAMS.add("buyerRemark"); EXT_PRAMS.add("sellerRemark");EXT_PRAMS.add("expiredTime");
         EXT_PRAMS.add("platformOrderNo");EXT_PRAMS.add("platformMchOrderNo");
    }


    /**
     * 支付订单号
     */
    private String payOrderId;

    /**
     * 商户号
     */
    private String mchNo;

    /**
     * 商户应用ID
     */
    private String appId;

    /**
     * 商户订单号
     */
    private String mchOrderNo;

    /**
     * 支付接口代码
     */
    private String ifCode;

    /**
     * 支付方式代码
     */
    private String wayCode;

    /**
     * 支付金额,单位分
     */
    private Long amount;

    /**
     * 三位货币代码,人民币:cny
     */
    private String currency;

    /**
     * 支付状态: 0-订单生成, 1-支付中, 2-支付成功, 3-支付失败, 4-已撤销, 5-已退款, 6-订单关闭
     */
    private Byte state;

    /**
     * 客户端IP
     */
    private String clientIp;

    /**
     * 商品标题
     */
    private String subject;

    /**
     * 商品描述信息
     */
    private String body;

    /**
     * 渠道订单号
     */
    private String channelOrderNo;

    /**
     * 渠道支付错误码
     */
    private String errCode;

    /**
     * 渠道支付错误描述
     */
    private String errMsg;

    /**
     * 商户扩展参数
     */
    private String extParam;

    /**
     * 订单支付成功时间
     */
    private Long successTime;

    /**
     * 创建时间
     */
    private Long createdAt;


    ///////////   以下为扩展参数  ////////////////////////


    /**
     * 商户门店ID
     */
    private Long storeId;

    /**
     * 经度
     */
    private String lng;

    /**
     * 纬度
     */
    private String lat;

    /**
     * 码牌ID
     */
    private Long qrcId;

    /**
     * 支付方式代码分类
     */
    private String wayCodeType;

    /**
     * 商户手续费费率快照
     */
    private String mchFeeRate;

    /**
     * 商户实际手续费,单位分 ( 订单手续费 - 手续费退还金额 )
     */
    private Long mchFeeAmount;

    /**
     * 渠道用户标识,如微信openId,支付宝账号
     */
    private String channelUser;

    /**
     * 订单分账模式：0-该笔订单不允许分账, 1-支付成功按配置自动完成分账, 2-商户手动分账(解冻商户金额)
     */
    private Byte divisionMode;

    /**
     * 买家备注
     */
    private String buyerRemark;

    /**
     * 卖家备注
     */
    private String sellerRemark;

    /**
     * 订单失效时间
     */
    private Long expiredTime;

    /**
     * 支付凭证交易单号
     */
    private String platformOrderNo;

    /**
     * 支付凭证商户单号
     */
    private String platformMchOrderNo;


    public static QueryPayOrderRS buildByPayOrder(PayOrder payOrder){

        if(payOrder == null){
            return null;
        }

        QueryPayOrderRS result = new QueryPayOrderRS();
        BeanUtils.copyProperties(payOrder, result);
        result.setSuccessTime(payOrder.getSuccessTime() == null ? null : payOrder.getSuccessTime().getTime());
        result.setCreatedAt(payOrder.getCreatedAt() == null ? null : payOrder.getCreatedAt().getTime());
        result.setExpiredTime(payOrder.getExpiredTime() == null ? null : payOrder.getExpiredTime().getTime());
        result.setMchFeeAmount(payOrder.getMchFeeAmount() == null ? null : payOrder.getMchFeeAmount().longValue()); //支付订单手续费
        return result;
    }


}
