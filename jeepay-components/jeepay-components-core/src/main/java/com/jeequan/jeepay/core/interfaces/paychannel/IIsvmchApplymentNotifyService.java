package com.jeequan.jeepay.core.interfaces.paychannel;

import com.jeequan.jeepay.core.entity.MchApplyment;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.tuple.MutablePair;
import org.springframework.http.ResponseEntity;

/**
* 进件通知接口
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2022/1/6 14:12
*/
public interface IIsvmchApplymentNotifyService {

    /** 解析参数 返回申请单号和参数对象 (与业务无关) */
    MutablePair<String, Object> parseParams(HttpServletRequest request, String urlApplyId, String isvNo, String ifCode);

    /** 返回需要更新的订单状态 和响应数据 （验签等操作） **/
    MutablePair<MchApplyment, ResponseEntity> doNotify(HttpServletRequest request, Object params, MchApplyment mchApplyment);

}
