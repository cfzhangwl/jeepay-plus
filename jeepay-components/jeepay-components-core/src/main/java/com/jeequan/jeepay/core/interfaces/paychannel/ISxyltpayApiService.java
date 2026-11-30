package com.jeequan.jeepay.core.interfaces.paychannel;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

/**
 * 首信易互联互通
 *
 * @author yr
 * @site https://www.jeequan.com
 * @date 2024/06/06 14:26
 */
public interface ISxyltpayApiService {

    /** 获取当前渠道sn信息 **/
    Page<JSONObject> queryDevicePage(JSONObject queryParams, String isvNo, String ifCode);

}
