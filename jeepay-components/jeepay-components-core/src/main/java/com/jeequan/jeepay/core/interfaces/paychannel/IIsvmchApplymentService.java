package com.jeequan.jeepay.core.interfaces.paychannel;

import com.jeequan.jeepay.core.entity.MchApplyment;
import com.jeequan.jeepay.core.model.applyment.ApplymentSignInfo;

/***
* 商户进件接口
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/12/30 11:36
*/
public interface IIsvmchApplymentService {

    /** 首次发起进件申请 **/
    MchApplyment firstApplyment(MchApplyment mchApplyment);

    /** 驳回后的修改接口 （与补充进件进行区分）
     * 有的渠道比如中付， 只有接口调起成功即会返回merId， 此时不可再次重新发起进件。 如果存在了merId， 那么应该需要调起修改补充进件接口。
     * 如果不需要区分那么直接内部调用firstApplyment 接口。
     * **/
    MchApplyment rejectModify(MchApplyment mchApplyment);


    /** 补充进件资料接口 （此时商户的进件资料应该是已经入驻成功了）
     * 调起补充进件资料的流程是：  进件成功--》 资料修改 --》 调起接口(DB不更新) --》 接口响应成功 --> 更新DB资料
     * **/
    MchApplyment replenishInfo(MchApplyment mchApplyment);


    /** 查询审核结果接口 **/
    MchApplyment query(MchApplyment mchApplyment);

    /** 查询签约合同信息 **/
    ApplymentSignInfo signInfo(MchApplyment mchApplyment);

}
