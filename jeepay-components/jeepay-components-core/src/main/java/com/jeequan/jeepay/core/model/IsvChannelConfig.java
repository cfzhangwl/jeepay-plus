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

/**
 * 服务商渠道配置参数
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2023/8/4 10:35
 */
@Data
public class IsvChannelConfig {

    public static final String OPERATIONAL_TYPE_OFFLINE = "01";
    public static final String OPERATIONAL_TYPE_ONLINE = "02";

    /** 商家类型 01-线下 02-线上 */
    private String operationalType;
}



