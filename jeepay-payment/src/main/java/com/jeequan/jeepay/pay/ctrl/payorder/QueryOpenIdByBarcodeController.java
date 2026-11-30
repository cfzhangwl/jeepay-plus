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
package com.jeequan.jeepay.pay.ctrl.payorder;

import com.jeequan.jeepay.core.aop.MethodLog;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.entity.MchInfo;
import com.jeequan.jeepay.core.exception.BizException;
import com.jeequan.jeepay.core.interfaces.IConfigContextQueryService;
import com.jeequan.jeepay.core.interfaces.paychannel.IQueryOpenIdByBarcodeService;
import com.jeequan.jeepay.core.model.ApiRes;
import com.jeequan.jeepay.core.model.context.MchAppConfigContext;
import com.jeequan.jeepay.core.model.rqrs.payorder.QueryOpenIdByBarcodeRQ;
import com.jeequan.jeepay.core.model.rqrs.payorder.QueryOpenIdByBarcodeRS;
import com.jeequan.jeepay.core.utils.JeepayKit;
import com.jeequan.jeepay.core.utils.SpringBeansUtil;
import com.jeequan.jeepay.db.entity.MchPayPassage;
import com.jeequan.jeepay.pay.ctrl.ApiController;
import com.jeequan.jeepay.pay.util.ApiResKit;
import com.jeequan.jeepay.service.impl.MchPayPassageService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/***
*
* 根据 条码 换取 openid
* @author terrfly
* @site https://www.jeequan.com
* @date 2024/1/23 9:33
*/
@Slf4j
@RestController
public class QueryOpenIdByBarcodeController extends ApiController {

    @Autowired private MchPayPassageService mchPayPassageService;
    @Autowired private IConfigContextQueryService configContextQueryService;

    /**
     * 查询
     * **/
    @MethodLog(remark = "根据条码值换取openid API")
    @RequestMapping("/api/pay/queryOpenIdByBarcode")
    public ApiRes queryOpenIdByBarcode(){

        //获取参数 & 验签
        QueryOpenIdByBarcodeRQ rq = getRQByWithMchSign(QueryOpenIdByBarcodeRQ.class);

        if(StringUtils.isAllEmpty(rq.getBarCode())){
            throw new BizException("barCode不能为空");
        }

        String wayCode = JeepayKit.getPayWayCodeByBarCode(rq.getBarCode());
        if(!CS.PAY_WAY_CODE.WX_BAR.equals(wayCode)){
            throw new BizException("当前仅支持微信条码");
        }

        //获取支付参数 (缓存数据) 和 商户信息
        MchAppConfigContext mchAppConfigContext = configContextQueryService.queryMchInfoAndAppInfo(rq.getMchNo(), rq.getAppId());
        if(mchAppConfigContext == null){
            throw new BizException("获取商户应用信息失败");
        }

        // 根据支付方式， 查询出 该商户 可用的支付接口
        MchPayPassage mchPayPassage = mchPayPassageService.findMchPayPassage(mchAppConfigContext.getMchNo(), mchAppConfigContext.getMchApp(), wayCode);
        if(mchPayPassage == null){
            throw new BizException("商户应用不支持该支付方式");
        }

        //获取接口
        IQueryOpenIdByBarcodeService queryOpenIdByBarcodeService = this.checkMchWayCodeAndGetService(mchAppConfigContext, mchPayPassage);

        QueryOpenIdByBarcodeRS bizRes = queryOpenIdByBarcodeService.query(mchPayPassage.getIfCode(), wayCode, rq, mchAppConfigContext);

        // 报文签名
        return ApiResKit.okWithSign(bizRes, configContextQueryService.queryMchApp(rq.getMchNo(), rq.getAppId()), rq.getSignType());
    }


    /**
     * 校验： 商户的支付方式是否可用
     * 返回： 支付接口
     * **/
    private IQueryOpenIdByBarcodeService checkMchWayCodeAndGetService(MchAppConfigContext mchAppConfigContext, MchPayPassage mchPayPassage){

        // 接口代码
        String ifCode = mchPayPassage.getIfCode();

        IQueryOpenIdByBarcodeService queryOpenIdByBarcodeService = SpringBeansUtil.getBean(JeepayKit.getIfCodeOrigin(mchPayPassage.getIfCode()) + "QueryOpenIdByBarcodeService", IQueryOpenIdByBarcodeService.class);
        if(queryOpenIdByBarcodeService == null){
            throw new BizException("无此支付通道接口");
        }

        if(mchAppConfigContext.getMchType() == MchInfo.TYPE_NORMAL){ //普通商户

            if(configContextQueryService.queryNormalMchParams(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId(), ifCode) == null){
                throw new BizException("商户应用参数未配置");
            }
        }else if(mchAppConfigContext.getMchType() == MchInfo.TYPE_ISVSUB){ //特约商户

            if(configContextQueryService.queryIsvsubMchParams(mchAppConfigContext.getMchNo(), mchAppConfigContext.getAppId(), ifCode) == null){
                throw new BizException("特约商户参数未配置");
            }

            if(configContextQueryService.queryIsvParams(mchAppConfigContext.getMchInfo().getIsvNo(), ifCode) == null){
                throw new BizException("服务商参数未配置");
            }
        }

        return queryOpenIdByBarcodeService;
    }

}
