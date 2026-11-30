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

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.core.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <p>
 * 商户码牌表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-12-28
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_mch_qrcode_card")
public class MchQrcodeCard extends BaseModel {

    /** 码牌所属类型: 1-商户自制码牌, 2-运营平台下发码牌 **/
    public static final byte QRC_BELONG_TYPE_MCH = 1;
    public static final byte QRC_BELONG_TYPE_ISV_PRE = 2;

    // gw
    public static final LambdaQueryWrapper<MchQrcodeCard> gw(){
        return new LambdaQueryWrapper<>();
    }

    private static final long serialVersionUID=1L;

    /**
     * 码牌ID
     */
    @TableId(value = "qrc_id", type = IdType.INPUT)
    private Long qrcId;

    /**
     * 批次号
     */
    private String batchId;

    /**
     * 码牌别名
     */
    private String qrcAlias;

    /**
     * 代理商号
     */
    private String agentNo;

    /**
     * 绑定的商户号， 默认为空串
     */
    private String mchNo;

    /**
     * 绑定的应用ID， 默认为空串
     */
    private String appId;

    /**
     * 绑定的商户门店ID， 0-表示空
     */
    private Long storeId;

    /**
     * 码牌绑定状态: 0-未绑定, 1-已绑定（一定存在mchNo、appId 和 storeId）
     */
    private Byte bindState;

    /**
     * 入口页面呈现方式: default-默认(未指定，取决于二维码是否绑定到微信侧), h5-仅H5网页, lite-仅小程序
     */
    private String entryPage;

    /**
     * URL自定义占位符，一般仅绑定多个小程序时需要
     */
    private String urlPlaceholder;

    /**
     * 是否固定支付金额: 1-是, 0-否
     */
    private Byte fixedFlag;

    /**
     * 固定支付金额,单位分
     */
    private Long fixedPayAmount;

    /**
     * 指定支付宝的支付方式, 比如wap支付则为： ALI_WAP
     */
    private String alipayWayCode;

    /**
     * 码牌状态: 0-停用, 1-正常
     */
    private Byte qrcState;

    /**
     * 码牌所属类型: 1-商户自制码牌, 2-运营平台下发码牌
     */
    private Byte qrcBelongType;

    /**
     * 码牌模板ID, 0-表示仅二维码
     */
    private Long qrcShellId;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;


}
