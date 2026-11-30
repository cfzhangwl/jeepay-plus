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
package com.jeequan.jeepay.core.model.params.cibpay;

import com.jeequan.jeepay.core.model.params.IsvsubMchParams;
import lombok.Data;

/**
 * 兴业银行  特约商户配置
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2023/5/30 10:09
 */
@Data
public class CibpayIsvsubMchParams extends IsvsubMchParams {

    /** 商户号 **/
    private String mchId;

    /** 微信公众号appid **/
    private String wxSubAppid;

    /** 微信小程序appid **/
    private String wxLiteSubAppid;

    /** 商户收款APP终端编号 **/
    private String terminalInfoTerminalId;

}
