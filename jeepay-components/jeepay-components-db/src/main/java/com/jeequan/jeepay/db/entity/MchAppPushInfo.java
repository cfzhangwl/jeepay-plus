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
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;

/**
 * <p>
 * 商户app推送设备表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-02-17
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_mch_app_push_info")
public class MchAppPushInfo implements Serializable {

    private static final long serialVersionUID=1L;

    // 设备cid类型：app端：app_plus，小程序端：mp_weixin
    public static String PUSH_CID_TYPE_APP = "app_plus";
    public static String PUSH_CID_TYPE_WX = "mp_weixin";

    // uniPush版本，1-1.0版本，2-2.0版本
    public static byte UNI_PUSH_VERSION_1 = 1;
    public static byte UNI_PUSH_VERSION_2 = 2;

    // gw
    public static final LambdaQueryWrapper<MchAppPushInfo> gw(){
        return new LambdaQueryWrapper<>();
    }

    /**
     * 设备号CID
     */
    private String cid;

    /**
     * 设备cid类型：app端：app_plus，小程序端：mp_weixin
     */
    private String cidType;

    /**
     * uniPush版本，1-1.0版本，2-2.0版本
     */
    private Byte uniPushVersion;

    /**
     * 商户号
     */
    private String mchNo;

    /**
     * 系统用户ID
     */
    private Long sysUserId;

    /**
     * 设备信息
     */
    private String deviceInfo;


}
