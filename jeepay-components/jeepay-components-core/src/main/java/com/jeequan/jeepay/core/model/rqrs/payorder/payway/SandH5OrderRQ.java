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
package com.jeequan.jeepay.core.model.rqrs.payorder.payway;

import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.rqrs.payorder.CommonPayDataRQ;
import lombok.Data;

/*
 * 支付方式： SAND_H5
 *
 * @author jmdhappy
 * @site https://www.jeequan.com
 * @date 2021/12/31 12:34
 */
@Data
public class SandH5OrderRQ extends CommonPayDataRQ {

    /** 产品编码 **/
    private String productCode;

    /** 支付扩展域,参考杉德文档：https://www.yuque.com/docs/share/e098fee0-0830-4555-ba92-56d2ea0bce73#TlPj7 **/
    private String payExtra;

    /** 终端/网站参数,参考杉德文档：https://www.yuque.com/docs/share/e098fee0-0830-4555-ba92-56d2ea0bce73#TlPj7 **/
    private String metaOption;

    /** 构造函数 **/
    public SandH5OrderRQ(){
        this.setWayCode(CS.PAY_WAY_CODE.SAND_H5);
    }

}
