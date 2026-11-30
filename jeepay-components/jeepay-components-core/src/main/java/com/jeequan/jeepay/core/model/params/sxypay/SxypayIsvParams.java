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
package com.jeequan.jeepay.core.model.params.sxypay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.model.params.IsvParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/*
 * 首信易
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2024/3/29 8:48
 */
@Data
public class SxypayIsvParams extends IsvParams {

    /** 服务商ID */
    private String partnerId;

    /** 套餐入网编码[套餐入网必填] */
    private String productPackage;

    /** 微信渠道号[微信报备-进件必填] */
    private String wxDistributorNo;

    /** 支付宝渠道号[支付宝报备-进件必填] */
    private String aliDistributorNo;

    /** 证书文件 **/
    private String certFpx;

    /** 证书密码 **/
    private String certPassword;

    /** 首信易公钥证书 **/
    private String publicCer;

    /** 首信易sftp连接秘钥 **/
    private String sftpClintPrivate;

    @Override
    public String deSenData() {
        SxypayIsvParams isvParams = this;
        if (StringUtils.isNotBlank(this.certPassword)) {
            isvParams.setCertPassword(StringKit.autoDesensitization(this.certPassword));
        }
        return ((JSONObject) JSON.toJSON(isvParams)).toJSONString();
    }
}
