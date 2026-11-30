package com.jeequan.jeepay.core.interfaces.paychannel;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

/***
* 活动报名接口（渠道）
*
* @author yr
* @site https://www.jeequan.com
* @date 2023/11/27 11:36
*/
public interface IActivityService {
    /** 商户推荐人查询 **/
    Page<JSONObject> queryMchReferrer(IPage<JSONObject> iPage, JSONObject queryParams, String isvNo, String mchNo, String mchAppId, String ifCode);

    /** 服务商活动查询接口 **/
    IPage<JSONObject> queryActivity(IPage<JSONObject> iPage, JSONObject reqParams, String isvNo, String ifCode);

    /** 服务商活动报名 **/
    JSONObject isvJoinActivity(JSONObject reqParams, String isvNo, String ifCode);

    /** 商户活动报名 **/
    JSONObject mchJoinActivity(JSONObject reqParams, String isvNo, String mchNo, String mchAppId, String ifCode);

    /** 活动报名记录 **/
    List<JSONObject> queryJoinRecord(String infoType, String infoId, String ifCode);

    /** 删除报名记录 **/
    void deleteJoinRecord(JSONObject reqParams, String infoType, String infoId, String ifCode);

    /** 活动代理商参与状态查询接口 **/
    JSONObject queryIsvJoinState(JSONObject reqParams, String isvNo, String ifCode);

    /** 活动商户参与状态查询接口 **/
    JSONObject queryMchJoinState(JSONObject reqParams, String isvNo, String mchNo, String mchAppId, String ifCode);
}
