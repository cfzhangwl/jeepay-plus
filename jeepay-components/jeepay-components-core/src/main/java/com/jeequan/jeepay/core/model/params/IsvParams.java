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
package com.jeequan.jeepay.core.model.params;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.constants.CS;
import com.jeequan.jeepay.core.model.params.aliaqfpay.AliaqfpayIsvParams;
import com.jeequan.jeepay.core.model.params.alipay.AlipayIsvParams;
import com.jeequan.jeepay.core.model.params.allinpay.AllinpayIsvParams;
import com.jeequan.jeepay.core.model.params.bankczpay.BankczpayIsvParams;
import com.jeequan.jeepay.core.model.params.bcmpay.BcmpayIsvParams;
import com.jeequan.jeepay.core.model.params.cloudpay.CloudpayIsvParams;
import com.jeequan.jeepay.core.model.params.cmbpay.CmbpayIsvParams;
import com.jeequan.jeepay.core.model.params.demomockpay.DemomockpayIsvParams;
import com.jeequan.jeepay.core.model.params.dgpay.DgpayIsvParams;
import com.jeequan.jeepay.core.model.params.easypay.EasypayIsvParams;
import com.jeequan.jeepay.core.model.params.epspay.EpspayIsvParams;
import com.jeequan.jeepay.core.model.params.fbpay.FbpayIsvParams;
import com.jeequan.jeepay.core.model.params.flmpay.FlmpayIsvParams;
import com.jeequan.jeepay.core.model.params.fuioupay.FuioupayIsvParams;
import com.jeequan.jeepay.core.model.params.hkpay.HkpayIsvParams;
import com.jeequan.jeepay.core.model.params.hmpay.HmpayIsvParams;
import com.jeequan.jeepay.core.model.params.hnapay.HnapayIsvParams;
import com.jeequan.jeepay.core.model.params.hxbankpay.HxbankpayIsvParams;
import com.jeequan.jeepay.core.model.params.icbcpay.IcbcpayIsvParams;
import com.jeequan.jeepay.core.model.params.jlpay.JlpayIsvParams;
import com.jeequan.jeepay.core.model.params.kdbpay.KdbpayIsvParams;
import com.jeequan.jeepay.core.model.params.leshuapay.LeshuapayIsvParams;
import com.jeequan.jeepay.core.model.params.lklpay.LklpayIsvParams;
import com.jeequan.jeepay.core.model.params.lklspay.LklspayIsvParams;
import com.jeequan.jeepay.core.model.params.lmspay.LmspayIsvParams;
import com.jeequan.jeepay.core.model.params.lzccbpay.LzccbpayIsvParams;
import com.jeequan.jeepay.core.model.params.mbpay.MbpayIsvParams;
import com.jeequan.jeepay.core.model.params.pfpay.PfpayIsvParams;
import com.jeequan.jeepay.core.model.params.pmpay.PmpayIsvParams;
import com.jeequan.jeepay.core.model.params.ruipay.RuipayIsvParams;
import com.jeequan.jeepay.core.model.params.sftpay.SftpayIsvParams;
import com.jeequan.jeepay.core.model.params.shengpay.ShengpayIsvParams;
import com.jeequan.jeepay.core.model.params.sqbpay.SqbpayIsvParams;
import com.jeequan.jeepay.core.model.params.sxyltpay.SxyltpayIsvParams;
import com.jeequan.jeepay.core.model.params.sxypay.SxypayIsvParams;
import com.jeequan.jeepay.core.model.params.terpay.TerpayIsvParams;
import com.jeequan.jeepay.core.model.params.umhspay.UmhspayIsvParams;
import com.jeequan.jeepay.core.model.params.umpay.UmpayIsvParams;
import com.jeequan.jeepay.core.model.params.utmpay.UtmpayIsvParams;
import com.jeequan.jeepay.core.model.params.vbillpay.VbillpayIsvParams;
import com.jeequan.jeepay.core.model.params.wlkpay.WlkpayIsvParams;
import com.jeequan.jeepay.core.model.params.wxpay.WxpayIsvParams;
import com.jeequan.jeepay.core.model.params.yeepay.YeepayIsvParams;
import com.jeequan.jeepay.core.model.params.ysf.YsfpayIsvParams;
import com.jeequan.jeepay.core.model.params.yspay.YspayIsvParams;
import com.jeequan.jeepay.core.model.params.zftpay.ZftpayIsvParams;
import com.jeequan.jeepay.core.utils.JeepayKit;

/**
 * 抽象类 isv参数定义
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2021/6/8 16:33
 * @modify ZhuXiao
 */
public abstract class IsvParams {

    public static IsvParams factory(String ifCode, String paramsStr){

        ifCode = JeepayKit.getIfCodeOrigin(ifCode);

        if(CS.IF_CODE.WXPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, WxpayIsvParams.class);
        }else if(CS.IF_CODE.ALIPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, AlipayIsvParams.class);
        }else if(CS.IF_CODE.YSFPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, YsfpayIsvParams.class);
        }else if(CS.IF_CODE.SHENGPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, ShengpayIsvParams.class);
        }else if(CS.IF_CODE.ZFTPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, ZftpayIsvParams.class);
        }else if(CS.IF_CODE.SFTPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, SftpayIsvParams.class);
        }else if(CS.IF_CODE.HMPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, HmpayIsvParams.class);
        }else if(CS.IF_CODE.FUIOUPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, FuioupayIsvParams.class);
        }else if(CS.IF_CODE.LKLPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, LklpayIsvParams.class);
        }else if(CS.IF_CODE.LKLSPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, LklspayIsvParams.class);
        }else if(CS.IF_CODE.FBPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, FbpayIsvParams.class);
        }else if(CS.IF_CODE.DGPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, DgpayIsvParams.class);
        }else if(CS.IF_CODE.PFPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, PfpayIsvParams.class);
        }else if(CS.IF_CODE.UTMPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, UtmpayIsvParams.class);
        }else if(CS.IF_CODE.SQBPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, SqbpayIsvParams.class);
        }else if(CS.IF_CODE.YSPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, YspayIsvParams.class);
        }else if(CS.IF_CODE.ALLINPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, AllinpayIsvParams.class);
        }else if(CS.IF_CODE.MBPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, MbpayIsvParams.class);
        }else if(CS.IF_CODE.RUIPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, RuipayIsvParams.class);
        }else if(CS.IF_CODE.TERPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, TerpayIsvParams.class);
        }else if(CS.IF_CODE.PMPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, PmpayIsvParams.class);
        }else if(CS.IF_CODE.UMPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, UmpayIsvParams.class);
        }else if(CS.IF_CODE.CLOUDPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, CloudpayIsvParams.class);
        }else if(CS.IF_CODE.HKPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, HkpayIsvParams.class);
        }else if(CS.IF_CODE.HNAPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, HnapayIsvParams.class);
        }else if(CS.IF_CODE.BCMPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, BcmpayIsvParams.class);
        }else if(CS.IF_CODE.ICBCPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, IcbcpayIsvParams.class);
        }else if(CS.IF_CODE.EASYPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, EasypayIsvParams.class);
        }else if(CS.IF_CODE.LMSPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, LmspayIsvParams.class);
        }else if(CS.IF_CODE.LESHUAPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, LeshuapayIsvParams.class);
        }else if(CS.IF_CODE.ALIAQFPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, AliaqfpayIsvParams.class);
        }else if(CS.IF_CODE.VBILLPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, VbillpayIsvParams.class);
        }else if(CS.IF_CODE.EPSPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, EpspayIsvParams.class);
        }else if(CS.IF_CODE.DEMOMOCKPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, DemomockpayIsvParams.class);
        }else if(CS.IF_CODE.UMHSPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, UmhspayIsvParams.class);
        }else if(CS.IF_CODE.KDBPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, KdbpayIsvParams.class);
        }else if(CS.IF_CODE.JLPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, JlpayIsvParams.class);
        }else if(CS.IF_CODE.WLKPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, WlkpayIsvParams.class);
        }else if(CS.IF_CODE.BANKCZPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, BankczpayIsvParams.class);
        }else if(CS.IF_CODE.SXYPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, SxypayIsvParams.class);
        }else if(CS.IF_CODE.SXYLTPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, SxyltpayIsvParams.class);
        }else if(CS.IF_CODE.YEEPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, YeepayIsvParams.class);
        }else if(CS.IF_CODE.CMBPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, CmbpayIsvParams.class);
        }else if(CS.IF_CODE.FLMPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, FlmpayIsvParams.class);
        }else if(CS.IF_CODE.LZCCBPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, LzccbpayIsvParams.class);
        }else if(CS.IF_CODE.HXBANKPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, HxbankpayIsvParams.class);
        }
        return null;
    }

    /**
     *  用于对账单下载，根据支付参数配置  获取渠道唯一服务商号
     *  渠道是通过服务商下载对账单时，需添加对应渠道商户号的获取
     */
    public static String getChannelIsvNo(String ifCode, IsvParams isvParams){

        ifCode = JeepayKit.getIfCodeOrigin(ifCode);

        if (isvParams == null) {
            return null;
        }else if(CS.IF_CODE.WXPAY.equals(ifCode)){
            return ((WxpayIsvParams) isvParams).getMchId();
        }else if(CS.IF_CODE.SHENGPAY.equals(ifCode)){
            return ((ShengpayIsvParams) isvParams).getMchId();
        }else if(CS.IF_CODE.VBILLPAY.equals(ifCode)){
            return ((VbillpayIsvParams) isvParams).getOrgId();
        }else if(CS.IF_CODE.KDBPAY.equals(ifCode)){
            return ((KdbpayIsvParams) isvParams).getAgentNo();
        }
        return null;
    }

    /**
     *  敏感数据脱敏
    */
    public abstract String deSenData();

}
