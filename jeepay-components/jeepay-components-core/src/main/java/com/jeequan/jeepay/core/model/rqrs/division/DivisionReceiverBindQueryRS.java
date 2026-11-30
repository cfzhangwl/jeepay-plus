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
package com.jeequan.jeepay.core.model.rqrs.division;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.MchDivisionReceiver;
import com.jeequan.jeepay.core.model.division.DivisionOpenRes;
import com.jeequan.jeepay.core.model.rqrs.AbstractRS;
import com.jeequan.jeepay.core.utils.JeepayKit;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;

import java.math.BigDecimal;

/**
 * 分账账号绑定结果查询 响应参数
 *
 * @author yr
 * @site https://www.jeequan.com
 * @date 2024/12/10 09:21
 */
@Data
public class DivisionReceiverBindQueryRS extends AbstractRS {

    /**
     * 分账接收者ID
     */
    private Long receiverId;

    /**
     * 接收者账号别名
     */
    private String receiverAlias;

    /**
     * 商户分账用户ID
     */
    private String mchReceiverId;

    /**
     * 商户号
     */
    private String mchNo;

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 支付接口代码
     */
    private String ifCode;

    /**
     * 分账接收账号类型: 0-个人(对私) 1-商户(对公)
     */
    private Byte accType;

    /**
     * 分账接收账号
     */
    private String accNo;

    /**
     * 分账接收账号名称
     */
    private String accName;

    /**
     * 分账关系类型（参考微信）， 如： SERVICE_PROVIDER 服务商等
     */
    private String relationType;

    /**
     * 当选择自定义时，需要录入该字段。 否则为对应的名称
     */
    private String relationTypeName;

    /**
     * 渠道特殊信息
     */
    private String channelExtInfo;

    /**
     * 签约绑定信息
     */
    private String authInfo;

    /**
     * 绑定成功时间
     */
    private Long bindSuccessTime;

    /**
     * 分账比例
     */
    private BigDecimal divisionProfit;

    /**
     * 绑定状态 1-绑定成功, 0-绑定异常, 2-绑定处理中
     */
    private Byte bindState;

    /**
     * 支付渠道错误码
     */
    private String errCode;

    /**
     * 支付渠道错误信息
     */
    private String errMsg;



    public static DivisionReceiverBindQueryRS buildByRecord(MchDivisionReceiver record){

        if(record == null){
            return null;
        }

        DivisionReceiverBindQueryRS result = new DivisionReceiverBindQueryRS();
        BeanUtils.copyProperties(record, result);
        result.setBindSuccessTime(record.getBindSuccessTime() != null ? record.getBindSuccessTime().getTime() : null);

        if (CS.IF_CODE.JLPAY.equals(JeepayKit.getIfCodeOrigin(record.getIfCode()))) {
            DivisionOpenRes divisionOpenRes = JSON.parseObject(record.getChannelAccNo(), DivisionOpenRes.class);
            if (divisionOpenRes != null) {
                JSONObject authInfo = new JSONObject();
                authInfo.put("signUrl", divisionOpenRes.getSignUrl());
                authInfo.put("state", divisionOpenRes.getState());
                if (StringUtils.isNotBlank(divisionOpenRes.getComplementUrl())) {
                    authInfo.put("complementUrl", divisionOpenRes.getComplementUrl());
                }
                result.setAuthInfo(authInfo.toJSONString());
            }
        } else if (CS.IF_CODE.YEEPAY.equals(JeepayKit.getIfCodeOrigin(record.getIfCode())) && StringUtils.isNotBlank(record.getChannelAccnoScene()) && MchDivisionReceiver.CHANNEL_ACCNO_SCENE_BALANCE.equals(record.getChannelAccnoScene())) {
            DivisionOpenRes divisionOpenRes = JSON.parseObject(record.getChannelAccNo(), DivisionOpenRes.class);
            if (divisionOpenRes != null && StringUtils.isNotBlank(divisionOpenRes.getState())) {
                JSONObject authInfo = new JSONObject();
                // 签约状态
                authInfo.put("state", divisionOpenRes.getState());
                if (StringUtils.isNotBlank(divisionOpenRes.getSignUrl())) {
                    JSONObject signInfo = JSONObject.parseObject(divisionOpenRes.getSignUrl());
                    // 入账方签约地址：
                    authInfo.put("receiverSignUrl", signInfo.getString("receiverSignUrl"));
                    // 商户签约地址：
                    authInfo.put("merchantSignUrl", signInfo.getString("merchantSignUrl"));
                }
                result.setAuthInfo(authInfo.toJSONString());
            }
        } else if (CS.IF_CODE.TERPAY.equals(JeepayKit.getIfCodeOrigin(record.getIfCode()))) {
            // 星驿付分账签约链接处理（参照易宝支付最佳实践）
            DivisionOpenRes divisionOpenRes = JSON.parseObject(record.getChannelBindResult(), DivisionOpenRes.class);
            if (divisionOpenRes != null && StringUtils.isNotBlank(divisionOpenRes.getState())) {
                JSONObject authInfo = new JSONObject();
                // 签约状态
                authInfo.put("state", divisionOpenRes.getState());
                if (StringUtils.isNotBlank(divisionOpenRes.getSignUrl())) {
                    JSONObject signInfo = JSONObject.parseObject(divisionOpenRes.getSignUrl());
                    // 入账方小程序签约链接：
                    authInfo.put("liteSignUrl", signInfo.getString("liteSignUrl"));
                    // 入账方H5签约链接：
                    authInfo.put("h5SignUrl", signInfo.getString("h5SignUrl"));
                    // 出款方小程序签约链接：
                    authInfo.put("silentLiteSignUrl", signInfo.getString("silentLiteSignUrl"));
                    // 出款方H5签约链接：
                    authInfo.put("silentH5SignUrl", signInfo.getString("silentH5SignUrl"));
                }
                result.setAuthInfo(authInfo.toJSONString());
            }
        }
        return result;
    }


}
