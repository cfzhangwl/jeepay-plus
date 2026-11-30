package com.jeequan.jeepay.core.interfaces.paychannel;

import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.entity.MchApplyment;

/**
 * 进件  非通用业务接口聚合
 *
 * @author zx
 * @site https://www.jeequan.com
 * @date 2023/6/9 9:26
 */
public interface IApplymentApiService {

    MchApplyment entry(String method, MchApplyment mchApplyment, JSONObject params);

}
