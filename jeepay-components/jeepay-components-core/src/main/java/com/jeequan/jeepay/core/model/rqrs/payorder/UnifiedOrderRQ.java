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

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.bean.copier.CopyOptions;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.annotation.JSONField;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.model.rqrs.AbstractMchAppRQ;
import com.jeequan.jeepay.core.model.rqrs.payorder.payway.*;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.validator.constraints.Length;
import org.hibernate.validator.constraints.Range;
import org.springframework.beans.BeanUtils;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/*
* 创建订单请求参数对象
* 聚合支付接口（统一下单）
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/6/8 17:33
*/
@Slf4j
@Data
public class UnifiedOrderRQ extends AbstractMchAppRQ {

    /** 商户订单号 **/
    @NotBlank(message="商户订单号不能为空")
    @Length(max=64, message="商户订单号字段长度超限【64】")
    private String mchOrderNo;

    /** 支付方式  如： wxpay_jsapi,alipay_wap等   **/
    @NotBlank(message="支付方式不能为空")
    @Length(max=20, message="支付方式字段长度超限【20】")
    private String wayCode;

    /** 支付金额， 单位：分 **/
    @NotNull(message="支付金额不能为空")
    @Min(value = 1, message = "支付金额不能为空")
    private Long amount;

    /** 货币代码 **/
    @NotBlank(message="货币代码不能为空")
    @Length(max=3, message="货币代码字段长度超限【3】")
    private String currency;

    /** 客户端IP地址 **/
    @Length(max=128, message="客户端IP地址字段长度超限【128】")
    private String clientIp;

    /** 商品标题 **/
    @NotBlank(message="商品标题不能为空")
    @Length(max=128, message="商品标题字段长度超限【128】")
    private String subject;

    /** 商品描述信息 **/
    @NotBlank(message="商品描述信息不能为空")
    @Length(max=256, message="商品描述字段长度超限【256】")
    private String body;

    /** 商户的门店ID **/
    private Long storeId;

    /** 门店收银员ID **/
    private Long storeUserId;

    /** 设备信息 **/
    @Length(max=256, message="终端设备信息字段长度超限【256】")
    private String deviceInfo;

    /** 商户的码牌ID **/
    private Long qrcId;

    /** 异步通知地址 **/
    @Length(max=256, message="异步通知地址字段长度超限【256】")
    private String notifyUrl;

    /** 跳转通知地址 **/
    @Length(max=256, message="跳转通知地址字段长度超限【256】")
    private String returnUrl;

    /** 卖家备注 **/
    private String sellerRemark;

    /** 买家备注 **/
    private String buyerRemark;

    /** 订单失效时间, 单位：秒 **/
    private Integer expiredTime;

    /** 终端编号（商户自行录入的 trmNo 字段 ） **/
    private String mchTrmNo;

    /** 特定渠道发起额外参数 **/
    @Length(max=512, message="渠道参数字段长度超限【512】")
    private String channelExtra;

    /** 商户扩展参数 **/
    @Length(max=512, message="商户扩展参数字段长度超限【512】")
    private String extParam;

    /** 分账模式： 0-该笔订单不允许分账, 1-支付成功按配置自动完成分账, 2-商户手动分账(解冻商户金额) **/
    @Range(min = 0, max = 2, message = "分账模式设置值有误")
    private Byte divisionMode;

    /** 渠道特殊业务数据 **/
    private String channelBizData;

    /** 会员ID **/
    private String mbrId;

    /** 会员手机号 **/
    private String mbrTel;

    /** 自选支付渠道开启时，用户选择的渠道 **/
    private String ifCode;


    /** 返回真实的bizRQ **/
    public UnifiedOrderRQ buildBizRQ(){

        try {
            if(CS.PAY_WAY_CODE.ALI_BAR.equals(wayCode)){
                AliBarOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), AliBarOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.ALI_JSAPI.equals(wayCode)){
                AliJsapiOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), AliJsapiOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.ALI_LITE.equals(wayCode)){
                AliLiteOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), AliLiteOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.QR_CASHIER.equals(wayCode)){
                QrCashierOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), QrCashierOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.WEB_CASHIER.equals(wayCode)){
                WebCashierOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), WebCashierOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.WX_JSAPI.equals(wayCode)){
                WxJsapiOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), WxJsapiOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.WX_APP.equals(wayCode)){
                WxAppOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), WxAppOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.WX_LITE.equals(wayCode)){
                WxLiteOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), WxLiteOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.WX_BAR.equals(wayCode)){
                WxBarOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), WxBarOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.WX_NATIVE.equals(wayCode)){
                WxNativeOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), WxNativeOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.WX_H5.equals(wayCode)){
                WxH5OrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), WxH5OrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.YSF_BAR.equals(wayCode)){
                YsfBarOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), YsfBarOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.YSF_JSAPI.equals(wayCode)){
                YsfJsapiOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), YsfJsapiOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.AUTO_BAR.equals(wayCode)){
                AutoBarOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), AutoBarOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.ALI_APP.equals(wayCode)){
                AliAppOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), AliAppOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.ALI_WAP.equals(wayCode)){
                AliWapOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), AliWapOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.ALI_PC.equals(wayCode)){
                AliPcOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), AliPcOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.ALI_QR.equals(wayCode)){
                AliQrOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), AliQrOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.ALI_PREJSAPI.equals(wayCode)){
                AliPreJsapiOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), AliPreJsapiOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.ALI_PREBAR.equals(wayCode)){
                AliPreBarOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), AliPreBarOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.ALI_PREQR.equals(wayCode)){
                AliPreQrOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), AliPreQrOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.UP_APP.equals(wayCode)){
                UpAppOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), UpAppOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.UP_WAP.equals(wayCode)){
                UpWapOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), UpWapOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.UP_QR.equals(wayCode)){
                UpQrOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), UpQrOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.UP_BAR.equals(wayCode)){
                UpBarOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), UpBarOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.UP_B2B.equals(wayCode)){
                UpB2bOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), UpB2bOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.UP_PC.equals(wayCode)){
                UpPcOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), UpPcOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if (CS.PAY_WAY_CODE.PP_PC.equals(wayCode)){
                PPPcOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), PPPcOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.SAND_H5.equals(wayCode)){
                SandH5OrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), SandH5OrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.AUTO_POS.equals(wayCode)){
                AutoPosOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelBizData, "{}"), AutoPosOrderRQ.class);

                AutoPosOrderRQ autoPosOrderRQ = AutoPosOrderRQ.getDefaultAutoPosOrderRQ();
                BeanUtil.copyProperties(bizRQ, autoPosOrderRQ, CopyOptions.create().setIgnoreNullValue(true));

                BeanUtils.copyProperties(this, autoPosOrderRQ);
                return autoPosOrderRQ;
            }else if(CS.PAY_WAY_CODE.CHANNEL_CASHIER.equals(wayCode)){
                ChannelCashierOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), ChannelCashierOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.BANK_QUICK.equals(wayCode)){
                BankQuickOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), BankQuickOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.BANK_B2C.equals(wayCode)){
                BankB2cOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), BankB2cOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.BANK_B2B.equals(wayCode)){
                BankB2bOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), BankB2bOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.DCEP_BAR.equals(wayCode)){
                DcepBarOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), DcepBarOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }else if(CS.PAY_WAY_CODE.DCEP_QR.equals(wayCode)){
                DcepQrOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), DcepQrOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            } else if (CS.PAY_WAY_CODE.ALI_OC.equals((wayCode))) {
                AliOcOrderRQ bizRQ = JSONObject.parseObject(StringUtils.defaultIfEmpty(this.channelExtra, "{}"), AliOcOrderRQ.class);
                BeanUtils.copyProperties(this, bizRQ);
                return bizRQ;
            }
        } catch (Exception e) {
            log.error("转换异常", e);
            throw new BizException("channelExtra或其他参数格式有误");
        }

        return this;
    }

    /** 获取渠道用户ID **/
    @JSONField(serialize = false)
    public String getChannelUserId(){
        return null;
    }


    @Data
    public static class DeviceInfo {

        /** 设备类型：qr_code-码牌，scan_pos-扫码POS，auto_pos-智能POS，other-其他 **/
        private String deviceType;

        /** 设备号 **/
        private String deviceNo;

        /** 设备厂商 （智能POS厂商即为 ifCode，扫码POS仅商户系统调用，已通过cahnnelBizData传值） **/
        private String provider;

    }


    @Override
    public String apiName() {
        return CS.MCH_APP_API_ENUM.API_PAY_ORDER;
    }

}
