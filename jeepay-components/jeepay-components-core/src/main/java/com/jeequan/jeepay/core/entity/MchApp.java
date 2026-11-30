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
package com.jeequan.jeepay.core.entity;

import com.jeequan.jeepay.core.model.BaseModel;
import lombok.Data;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <p>
 * 商户应用表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2021-06-15
 */
@Data
@Accessors(chain = true)
public class MchApp extends BaseModel {

    public static final String SIGN_TYPE_MD5 = "MD5";
    public static final String SIGN_TYPE_RSA2 = "RSA2";

    private static final long serialVersionUID=1L;

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 应用名称
     */
    private String appName;

    /**
     * 商户号
     */
    private String mchNo;

    /**
     * 代理商号
     */
    private String agentNo;

    /**
     * 顶级代理商号
     */
    private String topAgentNo;

    /**
     * 服务商号
     */
    private String isvNo;

    /**
     * 是否默认: 0-否、 1-是（api接口未显式指定应用则使用默认应用）
     */
    private Byte defaultFlag;

    /**
     * 应用状态: 0-停用, 1-正常
     */
    private Byte state;

    /**
     * 用户扫聚合码支付是否可自选渠道: 0-否, 1-是
     */
    private Byte chooseIfCodeFlag;

    /**
     * 支持的加签方式: MD5、 RSA2（若使用系统测试或者app必须支持MD5）
     */
    private String appSignType;

    /**
     * 应用公钥（RSA2）
     */
    private String appRsa2PublicKey;

    /**
     * 应用私钥(MD5)
     */
    private String appSecret;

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
     * 更新时间
     */
    private Date updatedAt;


}
