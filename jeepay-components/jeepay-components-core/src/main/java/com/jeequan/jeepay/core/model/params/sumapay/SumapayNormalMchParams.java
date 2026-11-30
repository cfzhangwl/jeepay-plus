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
package com.jeequan.jeepay.core.model.params.sumapay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.annotate.ChannelMchId;
import com.jeequan.jeepay.core.constants.ChannelMchIdTypeEnum;
import com.jeequan.jeepay.core.model.params.NormalMchParams;
import com.jeequan.jeepay.core.utils.StringKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

/*
 * 丰付支付 配置参数
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2022/11/23 18:02
 */
@Data
public class SumapayNormalMchParams extends NormalMchParams {


    /**
     * 环境配置：0-生产环境，1-沙箱环境
     */
    private Byte sandbox;

    /**
     * 商户编号
     */
    @ChannelMchId(type = ChannelMchIdTypeEnum.MCH_NO)
    private String merchantCode;

    /**
     * 业务类型代码
     */
    private String totalBizType;

    /**
     * 密钥
     */
    private String md5Key;

    @Override
    public String deSenData() {
        SumapayNormalMchParams mchParams = this;
        if (StringUtils.isNotBlank(this.md5Key)) {
            mchParams.setMd5Key(StringKit.autoDesensitization(this.md5Key));
        }
        return ((JSONObject) JSON.toJSON(mchParams)).toJSONString();
    }

}
