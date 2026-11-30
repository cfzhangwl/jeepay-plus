package com.jeequan.jeepay.core.model.params.flmpay;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.jeequan.jeepay.core.model.params.IsvsubMchParams;
import lombok.Data;


/**
 * 付临门支付
 */
@Data
public class FlmpayIsvsubMchParams extends IsvsubMchParams {

    /** 银联商户号 */
    private String mchtCd;

    /** 微支商户号 */
    private String wzMchtCd;

    /** 码牌终端号 */
    private String termId;

    public String deSenData() {
        FlmpayIsvsubMchParams flmpayIsvsubMchParams = this;
        return ((JSONObject) JSON.toJSON(flmpayIsvsubMchParams)).toJSONString();
    }
}
