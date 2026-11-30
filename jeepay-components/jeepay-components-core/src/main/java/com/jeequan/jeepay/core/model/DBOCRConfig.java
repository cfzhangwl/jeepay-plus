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

import java.io.Serializable;

/**
 *
 * OCR配置参数
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/1/11 9:54
 */
@Data
public class DBOCRConfig implements Serializable {

    // 阿里云
    public static String OCR_ALI = "ali";
    // 腾讯云
    public static String OCR_TENCENT = "tencent";

    // OCR识别使用类型 1-腾讯OCR 2-阿里OCR
    public static byte OCR_TYPE_TENCENT = 1;
    public static byte OCR_TYPE_ALI = 2;

    // 调用接口类型
    public static String OCR_TYPE_ID_CARD = "idCard";
    public static String OCR_TYPE_BANK_CARD = "bankCard";
    public static String OCR_TYPE_LICENSE = "license";

    /** OCR识别使用状态 0-关闭 1-开启 **/
    private byte ocrState;

    /** OCR识别使用类型 1-腾讯OCR 2-阿里OCR **/
    private byte ocrType;

    /** 腾讯OCR参数 **/
    private String tencentSecretId;
    private String tencentSecretKey;

    /** 阿里OCR参数 **/
    private String aliAccessKeyId;
    private String aliAccessKeySecret;

}
