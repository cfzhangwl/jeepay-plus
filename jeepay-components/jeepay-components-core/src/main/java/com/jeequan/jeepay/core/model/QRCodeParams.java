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
package com.jeequan.jeepay.core.model;

import lombok.Data;

@Data
public class QRCodeParams {

    // 二维码扫码类型： 1 - 统一下单的聚合二维码,  2 - 码牌二维码
    public static final byte TYPE_PAY_ORDER = 1;
    public static final byte TYPE_QRC = 2;
    // 应用小程序跳转类型，跳转渠道小程序支付方式
    public static final byte OAUTH_JUMP_TYPE_CHANNEL = 2;


    /** 应用类型： 微信/ 支付宝  **/
    public static final String PAGE_TYPE_WECHAT_H5 = "wechatH5";
    public static final String PAGE_TYPE_ALIPAY_H5 = "alipayH5";
    public static final String PAGE_TYPE_WECHAT_LITE = "wechatLite";
    public static final String PAGE_TYPE_ALIPAY_LITE = "alipayLite";
    public static final String PAGE_TYPE_YSFPAY_H5 = "ysfpayH5";
    public static final String PAGE_TYPE_SXYPAY_H5 = "sxypayH5";


    /** 入口 **/
    public static final String ENTRY_PAGE_DEFAULT = "default";
    public static final String ENTRY_PAGE_H5 = "h5";
    public static final String ENTRY_PAGE_LITE = "lite";

    /** 进入小程序支付入口 **/
    public static final String ENTRY_LITE_WXAPP = "wxapp";
    public static final String ENTRY_LITE_ALIAPP = "aliapp";
    public static final String ENTRY_LITE_WXH5 = "wxh5";
    public static final String ENTRY_LITE_ALIH5 = "alih5";
    public static final String ENTRY_LITE_ALIJSAPIH5 = "aliJsapih5"; /** 服务窗方式 **/

    /** 托管支付-支付方式 wx-微信 zfb-支付宝 **/
    public static final String TGPAY_USER_PAY_TYPE_WX = "wx";
    public static final String TGPAY_USER_PAY_TYPE_ZFB = "zfb";

    /** 调起方式 **/
    public static final String TGPAY_INVOKE_TYPE_APP2LITE = "app2lite"; // sdk小程序
    public static final String TGPAY_INVOKE_TYPE_H52LITE = "h52lite"; // H5跳小程序收银台
    public static final String TGPAY_INVOKE_TYPE_H52JSAPI = "h52jsapi"; // H5跳支付宝内浏览器打开网页收银台支付
    public static final String TGPAY_INVOKE_TYPE_H52QR = "h52qr"; // H5跳支付宝当面付
    public static final String TGPAY_INVOKE_TYPE_LITE2LITE = "lite2lite"; // 用户小程序跳转服务商/渠道小程序支付


    // 指定支付宝的支付方式, 比如wap支付则为： ALI_WAP   -- 参考码牌  , 但是名称做了简化(避免token太长)，  alipayWayCode
    public static final byte ALIWC_ALI_JSAPI = 1;
    public static final byte ALIWC_ALI_WAP = 2;

    private String id;

    private Byte type;

    private String pageType;

    /**
     * 指定支付宝的支付方式, 比如wap支付则为： ALI_WAP   -- 参考码牌  , 但是名称做了简化(避免token太长)，  alipayWayCode
     */
    private Byte aliwc;

}
