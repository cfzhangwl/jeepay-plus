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
package com.jeequan.jeepay.core.model.params.hxbankpay;

import com.jeequan.jeepay.core.model.params.IsvsubMchParams;
import lombok.Data;

/*
 * 华夏银行 特约商户配置信息
 *
 * @author system
 * @site https://www.jeequan.com
 * @date 2025/03/20
 */
@Data
public class HxbankpayIsvsubMchParams extends IsvsubMchParams {

    /** 是否沙箱环境: 1-是, 0-否 */
    private Byte sandbox;

    /** 商户号 (提供给合作方的商户唯一标识) */
    private String merchantNo;

    /** 开发者ID (P10文件签发之后分配) */
    private String appId;

    /** 商户私钥文件路径 (jks文件，数据库存储路径，使用时通过ChannelCertConfigKitBean转换为本地路径) */
    private String privateKeyPath;

    /** 商户私钥密码 (jks文件密码) */
    private String privateKeyPassword;

    /** 银行公钥证书文件路径 (cer文件，数据库存储路径，使用时通过ChannelCertConfigKitBean转换为本地路径) */
    private String publicKeyPath;

    /** CA根证书文件路径 (cer文件，数据库存储路径，使用时通过ChannelCertConfigKitBean转换为本地路径) */
    private String caCertPath;

    /** 服务商机构编码 (若该商户归属于某服务商, 则为必输项) */
    private String merchantId;

    /** 终端类型 (10-条码支付受理终端, 11-条码支付辅助受理终端) */
    private String terminalType;

    /** 终端编号 (条码支付-被扫必填, 8位) */
    private String terminalId;

    /** 终端序列号 (当终端类型为10时必填) */
    private String serialNum;

}
