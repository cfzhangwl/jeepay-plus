package com.jeequan.jeepay.core.interfaces.paychannel;

import com.jeequan.jeepay.core.entity.MchApplyment;

/**
 * 乐刷 进件接口
 *
 * @author yr
 * @site https://www.jeequan.com
 * @date 2022/6/9 9:26
 */
public interface ILeshuaApplymentApiService {

    /** 开通业务 **/
    MchApplyment leshuapayConfigOpen(MchApplyment mchApplyment);
}
