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

import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.jeequan.jeepay.core.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <p>
 * 用户配置表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2024-01-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_sys_user_config")
public class SysUserConfig extends BaseModel {

    //gw
    public static final LambdaQueryWrapper<SysUserConfig> gw(){
        return new LambdaQueryWrapper<>();
    }
    private static final long serialVersionUID=1L;

    public static String CONFIG_KEY_HISTORY_VIEW_LIMIT = "historyViewLimitConfig";

    // 固定响应不处理时间
    public static final String RETURN_QUERY_TIME_NONE = "none";

    /**
     * 用户ID
     */
    private Long sysUserId;

    /**
     * 配置KEY
     */
    private String configKey;

    /**
     * 配置内容项
     */
    private String configVal;

    /**
     * 配置分组
     */
    private String groupKey;

    /**
     * 所属系统： 参考：SYS_ROLE_TYPE
     */
    private String sysType;

    /**
     * 所属商户ID / 0(平台)
     */
    private String belongInfoId;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;


}
