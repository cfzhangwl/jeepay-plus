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
import com.jeequan.jeepay.core.model.params.aliaqfpay.AliaqfpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.alipay.AlipayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.allinpay.AllinpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.bankczpay.BankczpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.bcmpay.BcmpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.cloudpay.CloudpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.cmbpay.CmbpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.demomockpay.DemomockpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.dgpay.DgpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.easypay.EasypayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.epspay.EpspayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.fbpay.FbpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.flmpay.FlmpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.fuioupay.FuioupayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.hkpay.HkpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.hmpay.HmpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.hnapay.HnapayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.hxbankpay.HxbankpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.icbcpay.IcbcpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.jlpay.JlpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.kdbpay.KdbpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.leshuapay.LeshuapayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.lklpay.LklpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.lklspay.LklspayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.lzccbpay.LzccbpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.mbpay.MbpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.pfpay.PfpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.pmpay.PmpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.ruipay.RuipayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.sftpay.SftpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.shengpay.ShengpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.sqbpay.SqbpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.sxyltpay.SxyltpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.sxypay.SxypayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.terpay.TerpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.umhspay.UmhspayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.umpay.UmpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.utmpay.UtmpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.vbillpay.VbillpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.wlkpay.WlkpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.wxpay.WxpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.yeepay.YeepayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.ysf.YsfpayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.yspay.YspayIsvsubMchParams;
import com.jeequan.jeepay.core.model.params.zftpay.ZftpayIsvsubMchParams;
import com.jeequan.jeepay.core.utils.JeepayKit;

/*
 * 抽象类 特约商户参数定义
 *
 * @author terrfly
 * @site https://www.jeequan.com
 * @date 2021/6/8 16:33
 */
public abstract class IsvsubMchParams {

    public static IsvsubMchParams factory(String ifCode, String paramsStr){

        ifCode = JeepayKit.getIfCodeOrigin(ifCode);

        if(CS.IF_CODE.WXPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, WxpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.ALIPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, AlipayIsvsubMchParams.class);
        }else if(CS.IF_CODE.YSFPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, YsfpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.SHENGPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, ShengpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.ZFTPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, ZftpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.SFTPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, SftpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.HMPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, HmpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.FUIOUPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, FuioupayIsvsubMchParams.class);
        }else if(CS.IF_CODE.LKLPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, LklpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.LKLSPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, LklspayIsvsubMchParams.class);
        }else if(CS.IF_CODE.FBPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, FbpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.DGPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, DgpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.PFPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, PfpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.UTMPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, UtmpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.SQBPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, SqbpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.YSPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, YspayIsvsubMchParams.class);
        }else if(CS.IF_CODE.RUIPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, RuipayIsvsubMchParams.class);
        }else if(CS.IF_CODE.ALLINPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, AllinpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.MBPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, MbpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.TERPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, TerpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.PMPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, PmpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.UMPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, UmpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.CLOUDPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, CloudpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.HKPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, HkpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.HNAPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, HnapayIsvsubMchParams.class);
        }else if(CS.IF_CODE.BCMPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, BcmpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.ICBCPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, IcbcpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.EASYPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, EasypayIsvsubMchParams.class);
        }else if(CS.IF_CODE.LESHUAPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, LeshuapayIsvsubMchParams.class);
        }else if(CS.IF_CODE.ALIAQFPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, AliaqfpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.VBILLPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, VbillpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.EPSPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, EpspayIsvsubMchParams.class);
        }else if(CS.IF_CODE.DEMOMOCKPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, DemomockpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.UMHSPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, UmhspayIsvsubMchParams.class);
        }else if(CS.IF_CODE.KDBPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, KdbpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.JLPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, JlpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.WLKPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, WlkpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.BANKCZPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, BankczpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.SXYPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, SxypayIsvsubMchParams.class);
        }else if(CS.IF_CODE.SXYLTPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, SxyltpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.YEEPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, YeepayIsvsubMchParams.class);
        }else if(CS.IF_CODE.CMBPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, CmbpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.FLMPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, FlmpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.LZCCBPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, LzccbpayIsvsubMchParams.class);
        }else if(CS.IF_CODE.HXBANKPAY.equals(ifCode)){
            return JSONObject.parseObject(paramsStr, HxbankpayIsvsubMchParams.class);
        }
        return null;
    }

    /**
     *  用于对账单下载，根据支付参数配置  获取渠道唯一 子商户号
     *  渠道是通过服务商下属子商户下载对账单时，需添加对应渠道商户号的获取
     */
    public static String getChannelMchNo(String ifCode, IsvsubMchParams isvsubMchParams){

        ifCode = JeepayKit.getIfCodeOrigin(ifCode);

        if (isvsubMchParams == null) {
            return null;
        }else if(CS.IF_CODE.ALIPAY.equals(ifCode)){
            return ((AlipayIsvsubMchParams) isvsubMchParams).getAppAuthToken();
        }
        return null;
    }
}
