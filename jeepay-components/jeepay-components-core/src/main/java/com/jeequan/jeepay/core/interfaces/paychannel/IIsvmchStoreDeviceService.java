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
package com.jeequan.jeepay.core.interfaces.paychannel;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.entity.MchStoreTerminal;
import com.jeequan.jeepay.core.model.rqrs.msg.ChannelRetMsg;

/***
* 特约商户 设备报备 or 注销
 * http://www.gov.cn/zhengce/zhengceku/2022-02/25/content_5675558.htm
 * 2021年10月13日，中国人民银行发布了《中国人民银行关于加强支付受理终端及相关业务管理的通知》（银发〔2021〕259号，以下简称《通知》），自2022年3月1日起施行。
 * 2.条码支付辅助受理终端管理。对于仅具备条码读取或展示功能、不参与发起支付指令的条码支付扫码设备、显码设备和静态条码展示介质等条码支付辅助受理终端，收单机构应当建立特约商户编码与下述4要素信息的关联对应关系，并确保该关联对应关系在支付全流程中的一致性和不可篡改性：
 * （1）收单机构代码；
 * （2）特约商户统一社会信用代码；
 * （3）特约商户收单结算账户；
 * （4）条码支付辅助受理终端布放地理位置。
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/04/29 14:52
*/
public interface IIsvmchStoreDeviceService {

    /** 设备的报备 **/
    ChannelRetMsg sendup(MchStoreTerminal mchStoreTerminal, String isvNo, String mchNo, String mchAppId, String ifCode, JSONObject params);


}
