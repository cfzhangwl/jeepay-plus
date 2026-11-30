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

import java.io.Serializable;
import java.util.Date;

/**
 * <p>
 * 支付接口配置参数表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-04-27
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_pay_interface_config")
public class PayInterfaceConfig extends BaseModel implements Serializable {

    public static final LambdaQueryWrapper<PayInterfaceConfig> gw(){
        return new LambdaQueryWrapper<>();
    }

    private static final long serialVersionUID=1L;

    /**
     * ID
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 账号类型: 参考： SYS_ROLE_TYPE
     */
    private String infoType;

    /**
     * 服务商号/商户号/应用ID
     */
    private String infoId;

    /**
     * 支付接口代码
     */
    private String ifCode;

    /**
     * 接口配置参数,json字符串
     */
    private String ifParams;

    /**
     * 状态: 0-停用, 1-启用
     */
    private Byte state;

    /**
     * 是否开启进件: 0-关闭, 1-开启
     */
    private Byte isOpenApplyment;

    /**
     * 是否开启对账: 0-关闭, 1-开启
     */
    private Byte isCheckBill;

    /**
     * 对账过滤子商户号
     */
    private String ignoreCheckBillMchNos;

    /**
     * 分账规则配置
     */
    private String divisionRules;

    /**
     * 提现配置，JSON字符串
     */
    private String cashoutParams;

    /**
     * 分账配置，JSON字符串
     */
    private String divisionParams;

    /**
     * 进件特殊参数，JSON字符串
     */
    private String applymentExtParams;

    /**
     * 活动特殊参数，List字符串
     */
    private String activityExtParams;

    /**
     * 其他自定义参数，JSON字符串
     */
    private String otherParams;

    /**
     * 银联PID参数{state: 1, pid: "", rnd: "", tradeScene: ""}
     */
    private String unionpayPidParams;

    /**
     * oauth2的选择， 空表示使用默认配置条目
     */
    private String oauth2InfoId;

    /**
     * 佣金结算周期（仅服务商配置， 用于代理商的佣金提现周期）
     */
    private Integer settHoldDay;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建者用户ID
     */
    private Long createdUid;

    /**
     * 创建者姓名
     */
    private String createdBy;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新者用户ID
     */
    private Long updatedUid;

    /**
     * 更新者姓名
     */
    private String updatedBy;

    /**
     * 更新时间
     */
    private Date updatedAt;


}
