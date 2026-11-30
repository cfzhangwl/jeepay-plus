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
package com.jeequan.jeepay.core.model.params.cloudpay;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.IsvParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/**
 * @author yangjun
 * @version CloudpayIsvParam.java, v 0.1 2022-09-27 21:13 yangjun
 */
@Data
public class CloudpayIsvParams extends IsvParams {

    /**
     * 是否沙箱环境
     */
    private Byte sandbox;

    /**
     * 云支付分配给开发者的应用ID
     */
    @ChannelMchId(type = ChannelMchIdTypeEnum.ISV_NO)
    private String bAppId;

    /**
     * 云支付应用私钥
     */
    private String priKey;

    /**
     * 云支付平台公钥
     */
    private String pubKey;

    /**
     * 云支付平台公钥(验签)，目前该值默认
     */
    private String verifyPubKey = "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAqbaNm26MXYROduQOdEBB5y1ApNc8iEGg6U/CHYgpW5zzjCZ17z5dgk6SHx5ar/eVcEM4vHMKIf15nLeCj1TNwTnxDqCpUNbyZJ90Kzkv+b5JoCEjIRlUtuantHUJfIkO/vAZ2npQBgx2mktwvv6EHvzf+dgYFeUA/h0/AwhltJ2Rf2G6t1HfKZmaEuqVFPCrNyLb1v2FeQrrDKpAk5eBlRmIb95c7oWEguiwPF9O8vbIldL8//YGSR+OfOCunr10ANvRTdjXx35Sv+sAWP/7uwODMcnuioOqH1zghE/hskp3iPRYVY3PT++5pb1a7YXCdLli6VGQ1LHzdwCTUTE2pwIDAQAB";

    /**
     * 公众号appid
     **/
    private String wxAppid;

    /**
     * 小程序appid
     **/
    private String wxLiteAppid;

    @Override
    public String deSenData() {
        CloudpayIsvParams isvParams = this;
        if (StringUtils.isNotBlank(isvParams.priKey)) {
            isvParams.setPriKey(StringKit.str2Star(isvParams.priKey, 4, 4, 6));
        }
        if (StringUtils.isNotBlank(isvParams.pubKey)) {
            isvParams.setPubKey(StringKit.str2Star(isvParams.pubKey, 6, 6, 6));
        }
        if (StringUtils.isNotBlank(isvParams.verifyPubKey)) {
            isvParams.setVerifyPubKey(StringKit.str2Star(isvParams.verifyPubKey, 6, 6, 6));
        }
        return JSONObject.toJSONString(isvParams);
    }
}