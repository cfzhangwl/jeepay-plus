package com.jeequan.jeepay.core.model.applyment;

import lombok.Data;

@Data
public class LzccbpayApplymentInfo extends ApplymentBasicInfo{

    /** 商户法人电话号码 **/
    private String legalPhone;
    /** 客户经理账号 **/
    private String customManager;
    /** 结算账户预留手机号 **/
    private String phone;
    /** 清算行号 **/
    private String cnapsClearBankCode;
    /** 卡等级 **/
    private String acctLevel;
    /** 门店名称 **/
    private String storeName;
    /** 门店简称 **/
    private String storeBrief;
    /** 经营地址 **/
    private String storeAddress;
    /** 门店联系方式 **/
    private String storePhone;
    /** 省区域码 **/
    private String provinceCode;
    /** 城市码 **/
    private String cityCode;
    /** 区码 **/
    private String storeAreaCode;
    /** 纬度 **/
    private String latitude;
    /** 经度 **/
    private String longtude;
    /** 门店经营类型  OFFLINE--线下门店 ONLINE--线上门店 MINI -- 线上线下门店**/
    private String mccType;
    /** 营业执照名称 **/
    private String licenseName;
    /** 细节照 **/
    private String detailPic;
    /** 客户经理巡检照 **/
    private String inspectionPic;
    /** 结算账户正面照 **/
    private String settAccountImg;
    /** 合同签署文件照 **/
    private String documentSignImg;
    /** 开户行号 **/
    private String cnapsOpenBankCode;
    /** 网络平台名称 **/
    private String netPlatformName;
    /** 网络平台url **/
    private String netPlatformUrl;
    /** icp备案号 **/
    private String icpNo;
    /** ip信息 **/
    private String netIp;
    /** 网络平台类型 **/
    private String netType;






}
