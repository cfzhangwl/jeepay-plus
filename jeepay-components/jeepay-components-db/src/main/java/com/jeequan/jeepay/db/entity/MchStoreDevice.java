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
package com.jeequan.jeepay.db.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 * 商户门店设备配置表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-12-28
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName(value = "t_mch_store_device", autoResultMap = true)
public class MchStoreDevice extends com.jeequan.jeepay.core.entity.MchStoreDevice {
    //gw
    public static final LambdaQueryWrapper<MchStoreDevice> gw(){
        return new LambdaQueryWrapper<>();
    }

    private static final long serialVersionUID=1L;

    public static final byte DEVICE_TYPE_SPEAKER = 1; // 云喇叭
    public static final byte DEVICE_TYPE_PRINTER = 2; // 打印机
    public static final byte DEVICE_TYPE_POS = 3; // 扫码POS
    public static final byte DEVICE_TYPE_AUTO_POS = 4; // 智能POS
    public static final byte DEVICE_TYPE_PLUGIN = 5; // 收银插件
    public static final byte DEVICE_TYPE_FACE_APP = 6; // 刷脸设备
    public static final byte DEVICE_TYPE_RUYI = 7; // 如意Lite
    public static final byte DEVICE_TYPE_QR_CODE = 8; // 收款码

    // 绑定类型
    public static final byte DEVICE_BIND_TYPE_STORE = 0; // 门店
    public static final byte DEVICE_BIND_TYPE_QRC = 1; // 码牌

    // 设备表类型 和 订单表类型转换关系
    public static Object covertDeviceType(Object deviceType) {
        if (deviceType instanceof Byte) {
            switch ((Byte) deviceType) {
                case DEVICE_TYPE_POS: return PayOrder.DEVICE_TYPE_SCAN_POS;
                case DEVICE_TYPE_AUTO_POS: return PayOrder.DEVICE_TYPE_AUTO_POS;
                case DEVICE_TYPE_PLUGIN: return PayOrder.DEVICE_TYPE_CASH_PLUGIN;
                case DEVICE_TYPE_FACE_APP: return PayOrder.DEVICE_TYPE_FACE_APP;
                case DEVICE_TYPE_RUYI: return PayOrder.DEVICE_TYPE_ALIPAY_RUYI_LITE;
                case DEVICE_TYPE_PRINTER: return PayOrder.DEVICE_TYPE_PRINTER;
                case DEVICE_TYPE_QR_CODE: return PayOrder.DEVICE_TYPE_CHANNEL_QR_CODE;
            }
        }else {
            switch ((String) deviceType) {
                case PayOrder.DEVICE_TYPE_SCAN_POS: return DEVICE_TYPE_POS;
                case PayOrder.DEVICE_TYPE_AUTO_POS: return DEVICE_TYPE_AUTO_POS;
                case PayOrder.DEVICE_TYPE_CASH_PLUGIN: return DEVICE_TYPE_PLUGIN;
                case PayOrder.DEVICE_TYPE_FACE_APP: return DEVICE_TYPE_FACE_APP;
                case PayOrder.DEVICE_TYPE_ALIPAY_RUYI_LITE: return DEVICE_TYPE_RUYI;
                case PayOrder.DEVICE_TYPE_PRINTER: return DEVICE_TYPE_PRINTER;
                case PayOrder.DEVICE_TYPE_CHANNEL_QR_CODE: return DEVICE_TYPE_QR_CODE;
            }
        }
        return null;
    }

    // 支付宝如意设备型号
    public static final Map<String, String> ALIPAY_IOT_DEVICE_MAP = new HashMap<>();
    static {
        ALIPAY_IOT_DEVICE_MAP.put("alipayRuYi", "201901111100635561");
        ALIPAY_IOT_DEVICE_MAP.put("alipayRuYiPro", "202109071403204809");
        ALIPAY_IOT_DEVICE_MAP.put("alipayRuYi2", "202008061702346558");
    }

    /**
     * 设备ID
     */
    @TableId(value = "device_id", type = IdType.AUTO)
    private Long deviceId;

    /**
     * 设备名称
     */
    private String deviceName;

    /**
     * 批次号
     */
    private String batchId;

    /**
     * 关联厂商配置ID
     */
    private Long configId;

    /**
     * 设备类型： 1-云喇叭, 2-云打印
     */
    private Byte deviceType;

    /**
     * 设备厂商：参考配置表
     */
    private String provider;

    /**
     * 设备号
     */
    private String deviceNo;

    /**
     * 设备参数，json字符串
     */
    private String deviceParams;

    /**
     * 业务配置参数，json字符串
     */
    private String bizConfigParams;

    /**
     * 绑定码牌ID（批量添加云喇叭设备时绑定的码牌ID，与云喇叭设备一对一关系）
     */
    private Long bindQrcId;

    /**
     * 门店ID
     */
    private Long storeId;

    /**
     * 商户号
     */
    private String mchNo;

    /**
     * 应用appId
     */
    private String appId;

    /**
     * 代理商号
     */
    private String agentNo;

    /**
     * 状态： 0-停用，1-启用
     */
    private Byte state;

    /**
     * 商户绑定状态： 0-未绑定，1-已绑定
     */
    private Byte bindState;

    /**
     * 绑定类型： 0-门店，1-码牌
     */
    private Byte bindType;

    /**
     * 绑定时间
     */
    private Date bindTime;

    /**
     * 解绑时间
     */
    private Date unbindTime;

    /**
     * 蚂蚁店铺Iot设备绑定状态： 0-未绑定，1-已绑定
     */
    private Byte alipayBindState;

    /**
     * 蚂蚁店铺ID
     */
    private String alipayShopId;

    /**
     * 渠道绑定管理 { ifCode:{ ifCode:"", ifCodeName: "", state: 1, errInfo: ""} }
     */
    @TableField(typeHandler = FastjsonTypeHandler.class)
    private JSONObject channelBindInfo;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

}
