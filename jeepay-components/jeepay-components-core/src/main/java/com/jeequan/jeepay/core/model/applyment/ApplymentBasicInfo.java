package com.jeequan.jeepay.core.model.applyment;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSONArray;
import com.jeequan.jeepay.core.annotate.Desensitized;
import com.jeequan.jeepay.core.constants.DesensitizedTypeEnum;
import com.jeequan.jeepay.core.utils.JeepayKit;
import lombok.Data;
import org.apache.commons.collections4.CollectionUtils;

import java.io.Serializable;
import java.util.List;
import java.util.Map;

/***
* 进件资料的基本信息
*
* @author terrfly
* @site https://www.jeequan.com
* @date 2021/12/30 9:01
*/
@Data
public class ApplymentBasicInfo implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 标识时间长期有效的值 **/
    public static final String DATE_FOREVER_VAL = "长期";

    /**  ↓↓↓-- 所属行业和基础信息 --↓↓↓  **/

    /** 行业 mcc 码 **/
    public String mccCode;

    /** 商户类型：参考 t_mch_applyment **/
    public Byte merchantType;

    /** 登录账号  **/
    public String loginAccount;

    /** 联系人姓名 **/
    @Desensitized(type = DesensitizedTypeEnum.CHINESE_NAME)
    public String contactName;

    /** 联系人电话  **/
    @Desensitized(type = DesensitizedTypeEnum.MOBILE_PHONE)
    public String contactPhone;

    /** 联系人邮箱 **/
    @Desensitized(type = DesensitizedTypeEnum.EMAIL)
    public String contactEmail;

    /** 联系人身份证号码 **/
    @Desensitized(type = DesensitizedTypeEnum.ID_CARD)
    public String contactIdcardNo;

    /** 联系人身份证地址 **/
    @Desensitized(type = DesensitizedTypeEnum.ADDRESS)
    public String contactIdcardAddress;

    /** 联系人身份证有效期起始日期 **/
    public String contactIdcardEffectBegin;

    /** 联系人身份证有效期结束日期 **/
    public String contactIdcardEffectEnd;

    /** 联系人身份证正面照 **/
    public String contactIdcard1Img;

    /** 联系人身份证反面照 **/
    public String contactIdcard2Img;

    /** 非法人作为联系人时 微信业务办理授权函 **/
    public String contactWxAuthImg;

    /**  ↑↑↑-- 选择所属行业和基础信息 --↑↑↑  **/

    /**  ↓↓↓-- 经营信息 --↓↓↓  **/

    /** 商户简称 **/
    public String mchShortName;

    /** 商户全称 **/
    public String mchFullName;

    /** 门头照 **/
    public String storeOuterImg;

    /** 收银台照片 **/
    public String storeCashierImg;

    /** 店内环境照片 **/
    public String storeInnerImg;

    /** 省市县编码 (包含省市县三级编码) **/
    public JSONArray areaCode;

    /** 详细地址 **/
    public String address;

    /**  ↑↑↑-- 经营信息 --↑↑↑  **/

    /**  ↓↓↓-- 经营证件 --↓↓↓  **/

    /** 身份证姓名 **/
    @Desensitized(type = DesensitizedTypeEnum.CHINESE_NAME)
    public String idcardName;

    /** 身份证号 **/
    @Desensitized(type = DesensitizedTypeEnum.ID_CARD)
    public String idcardNo;

    /** 身份证正面人像面 照片 **/
    public String idcard1Img;

    /** 身份证国徽面 照片 **/
    public String idcard2Img;

    /** 身份证地址 **/
    @Desensitized(type = DesensitizedTypeEnum.ADDRESS)
    public String idcardAddress;

    /** 身份证有效期开始时间 **/
    public String idcardEffectBegin;

    /** 身份证有效期截止时间 **/
    public String idcardEffectEnd;

    /** 法人手持身份证照片 **/
    public String idcardInHandImg;

    /** 营业执照编号  **/
    @Desensitized(type = DesensitizedTypeEnum.ID_CARD)
    public String licenseNo;

    /** 营业执照照片 **/
    public String licenseImg;

    /** 营业执照注册地址 **/
    public String licenseAddress;

    /** 营业执照有效期开始时间 **/
    public String licenseEffectBegin;

    /** 营业执照有效期截止时间 **/
    public String licenseEffectEnd;

    /**  ↑↑↑-- 经营证件 --↑↑↑  **/

    /**  ↓↓↓-- 结算账号 --↓↓↓  **/

    /** 结算账号类型 B:对公,C:对私 **/
    public String settAccountType;

    /** 结算账号名称 **/
    @Desensitized(type = DesensitizedTypeEnum.CHINESE_NAME)
    public String settAccountName;

    /** 结算银行卡账号  **/
    @Desensitized(type = DesensitizedTypeEnum.BANK_CARD)
    public String settAccountNo;

    /** 结算银行卡名称 **/
    public String settAccountBankName;

    /**  结算银行开户支行区域编码 **/
    public JSONArray settAccountBankBranchAreaCode;

    /** 结算银行开户银行支行名称 **/
    public String settAccountBankBranchName;

    /** 银行卡照片 **/
    public String settAccountLicenseImg;

    /** （结算到非法人时必填） 结算卡持卡人 身份证号  **/
    @Desensitized(type = DesensitizedTypeEnum.ID_CARD)
    public String settAccountIdcardNo;

    /** （结算到非法人时必填） 结算卡持卡人 身份证正面人像面 照片 **/
    public String settAccountIdcard1Img;

    /** （结算到非法人时必填） 结算卡持卡人 身份证国徽面 照片 **/
    public String settAccountIdcard2Img;

    /** （结算到非法人时必填） 结算卡持卡人 身份证有效期开始时间 **/
    public String settAccountIdcardEffectBegin;

    /** （结算到非法人时必填） 结算卡持卡人 身份证有效期截止时间 **/
    public String settAccountIdcardEffectEnd;

    /** 认证账户类型（部分接口需要验证使用）： B-对公， C-对私  **/
    public String companyAccountType;

    /** 对公（部分接口需要验证使用）： 营业执照相同的对公账户名称  **/
    public String companyAccountName;

    /** 对公（部分接口需要验证使用）：结算银行卡账号  **/
    @Desensitized(type = DesensitizedTypeEnum.BANK_CARD)
    public String companyAccountNo;

    /** 对公（部分接口需要验证使用）：银行卡名称 **/
    public String companyAccountBankName;

    /**  对公（部分接口需要验证使用）：银行开户支行区域编码 **/
    public JSONArray companyAccountBankBranchAreaCode;

    /** 对公（部分接口需要验证使用）：银行开户银行支行名称 **/
    public String companyAccountBankBranchName;

    /** 对公（部分接口需要验证使用）：开户许可证照片 **/
    public String companyAccountLicenseImg;


    /**  ↑↑↑-- 结算账号 --↑↑↑  **/

    /** 是否开通分账 0-否 1-是 */
    private Byte isDivision;

    /** 签约产品费率列表 **/
    public List<PaywayFee> paywayFeeList;

    /** 企业受益人信息列表（企业时必传） **/
    public List<IdcardInfo> companyBeneficiaryList;

    /** 上传图片的缓存map (用作： 修改时， 如果已经上传了该图片则不再重新上传，直接使用缓存中的 mediaId / imgId / photoId) **/
    public Map<String, String> uploadImgCache;


    public static final Class<ApplymentBasicInfo> getImplInfoClass(String ifCode){

        try {

            return (Class<ApplymentBasicInfo>)Class.forName("com.jeequan.jeepay.core.model.applyment."+ StrUtil.upperFirst(JeepayKit.getIfCodeOrigin(ifCode)) +"ApplymentInfo");

        } catch (Exception e) {

           return ApplymentBasicInfo.class;

        }

    }

    /** 进件信息是否存在对应支付方式 **/
    public Boolean payWayIsExist(String payWayType) {
        List<PaywayFee> paywayFeeList = this.paywayFeeList;
        Boolean result = false;

        if (CollectionUtils.isNotEmpty(paywayFeeList)) {
            for (PaywayFee paywayFee : paywayFeeList) {
                // 单笔费率
                if ((paywayFee.getWayCode().startsWith(payWayType) && PaywayFee.FEE_TYPE_SINGLE.equals(paywayFee.getFeeType())) ||
                        (paywayFee.getWayCode().startsWith(payWayType) && PaywayFee.FEE_TYPE_LEVEL.equals(paywayFee.getFeeType()))) {
                    result = true;
                }
            };
        }
        return result;
    }
}
