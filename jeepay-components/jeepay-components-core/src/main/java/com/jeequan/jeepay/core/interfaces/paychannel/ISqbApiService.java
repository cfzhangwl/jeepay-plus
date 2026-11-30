package com.jeequan.jeepay.core.interfaces.paychannel;

import com.alibaba.fastjson.JSONObject;

/**
 * 收钱吧 接口
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/6/9 9:26
 */
public interface ISqbApiService {

    /** 激活终端 **/
    JSONObject activation(JSONObject params);
}
