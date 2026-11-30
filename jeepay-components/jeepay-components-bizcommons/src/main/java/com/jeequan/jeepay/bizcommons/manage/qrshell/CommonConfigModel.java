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
package com.jeequan.jeepay.bizcommons.manage.qrshell;

import lombok.Data;

import java.util.List;

/**
* 通用配置项
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/3/3 9:54
*/
@Data
public class CommonConfigModel {

    /** 是否显示ID号， 初始化model为false **/
    protected boolean showIdFlag;

    /** 是否显示门店名称 **/
    protected boolean showStoreNameFlag;

    /** 支付方式列表 **/
    protected List<PayType> payTypeList;

    /** 背景颜色 */
    protected String bgColor;

    /** 描述文本 */
    protected String descText;

    /** 二维码中间图片 */
    protected String qrInnerImgUrl;

    /** logo图片 */
    protected String logoImgUrl;

    /** 二维码图片的支付方式  **/
    @Data
    public static class PayType{

        /** 支付方式 name **/
        private String name;

        /** 支付方式名称 自定义 **/
        private String alias;

        /** 图片地址， 若内置类型 为： alipay, wxpay, unionpay , ysfpay 其他为url地址  **/
        private String imgUrl;

    }
}
