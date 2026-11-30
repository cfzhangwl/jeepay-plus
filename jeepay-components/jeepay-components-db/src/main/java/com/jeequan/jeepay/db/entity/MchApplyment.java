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

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.db.typehandler.EncryptTypeHandler;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * <p>
 * 特约商户进件信息表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-12-28
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName(value = "t_mch_applyment", autoResultMap = true)
public class MchApplyment extends com.jeequan.jeepay.core.entity.MchApplyment {

    // gw
    public static final LambdaQueryWrapper<MchApplyment> gw(){
        return new LambdaQueryWrapper<>();
    }

    /**
     * 系统申请单号
     */
    @TableId
    private String applyId;

    /**
     * 联系人电话
     */
    @TableField(typeHandler = EncryptTypeHandler.class)
    private String contactPhone;

    /**
     * 商户进件详细消息（JSON类型）
     */
    @TableField(typeHandler = EncryptTypeHandler.class)
    private String applyDetailInfo;

}
