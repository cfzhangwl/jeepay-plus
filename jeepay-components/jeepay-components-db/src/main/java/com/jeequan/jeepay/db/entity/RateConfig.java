package com.jeequan.jeepay.db.entity;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.handlers.FastjsonTypeHandler;
import com.jeequan.jeepay.core.model.BaseModel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.util.Date;

/**
 * <p>
 * 费率配置表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2022-03-12
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName(value = "t_rate_config", autoResultMap = true)
public class RateConfig extends BaseModel {

    public static final LambdaQueryWrapper<RateConfig> gw(){
        return new LambdaQueryWrapper<>();
    }

    /** infoId 的后缀  ( 也是 map的分类key ) **/
    public static final String AGENTRATE = "AGENTRATE";
    public static final String MCHRATE = "MCHRATE";
    public static final String ISVCOST = "ISVCOST";
    public static final String AGENTDEF = "AGENTDEF";
    public static final String MCHAPPLYDEF = "MCHAPPLYDEF";

    public static final String buildInfoId(String infoId, String suffix){
        return infoId + "_" + suffix;
    }

    // 以下两个用于页面显示使用。 （DB不会用到）
    public static final String READONLYISVCOST = "READONLYISVCOST";
    public static final String READONLYPARENTAGENT = "READONLYPARENTAGENT";
    public static final String READONLYPARENTDEFRATE = "READONLYPARENTDEFRATE"; // 读取上级配置的默认费率


    public static String getRealInfoId(String infoId){
        return infoId.replace( "_" + AGENTRATE, "").replace("_" +MCHRATE, "").replace("_" +ISVCOST, "")
                .replace("_" +AGENTDEF, "").replace("_" +MCHAPPLYDEF, "");
    }

    public static String appendInfoByAgent(String agentNo){
        return agentNo + "_" + AGENTRATE;
    }

    public static String appendInfoByMchApp(String mchAppId){
        return mchAppId + "_" + MCHRATE;
    }

    public static String appendInfoByIsvCost(String isvNo){
        return isvNo + "_" + ISVCOST;
    }

    public static String appendInfoByAgentDef(String infoId){
        return infoId + "_" + AGENTDEF;
    }

    public static String appendInfoByMchDef(String infoId){
        return infoId + "_" + MCHAPPLYDEF;
    }



    /**
     *
     * ( mgrIsv ) 运营平台对服务商的配置：  查询【服务商所有支持的支付方式】
     * 支付产品 、 [配置]服务商底价、  [配置]代理商默认费率、  [配置]商户默认费率。
     *
     * ( mgrAgent ) 运营平台对代理商的费率配置： 查询： 【代理的所属服务商 、 所属上级代理商的所有开通的支付产品】
     * 支付产品、 [显示]服务商底价， [显示]上级代理商费率、  [配置]代理商的费率、  [配置]下级代理商的默认费率、  [配置]商户默认费率。
     *
     * ( mgrMch ) 运营平台对商户：  查询【商户的所属服务商 、 所属上级代理商的所有开通的支付产品】
     * 支付产品、 [显示]服务商底价， [显示]上级代理商费率、  [配置]商户的费率。
     *
     * ( agentSelf ) 代理商 对自己：   查询【当前代理商已经开通的产品】
     * 支付产品、 [显示]当前代理商的费率、  [配置]下级代理商的默认费率、  [配置]商户默认费率。
     *
     * ( agentSubagent ) 代理商对下级代理商：  查询【当前代理商已经开通的产品】
     * 支付产品、 [显示]当前代理商的费率、  [配置]下级代理商的费率
     *
     * ( agentMch ) 代理商对商户： 查询【当前代理商已经开通的产品】
     * 支付产品、 [显示]上级代理商费率、  [配置]商户的费率。
     *
     *
     *  * ( mchSelfApp1 ) 商户： 配置自己应用的配置 （普通商户）
     *
     *  * ( mchSelfApp2 ) 商户： 配置自己应用的配置 （特约商户）
     *
    */
    public static final String CONFIG_MODE_MGRISV = "mgrIsv";
    public static final String CONFIG_MODE_MGRAGENT = "mgrAgent";
    public static final String CONFIG_MODE_MGRMCH = "mgrMch";
    public static final String CONFIG_MODE_AGENTSELF = "agentSelf";
    public static final String CONFIG_MODE_AGENTSUBAGENT = "agentSubagent";
    public static final String CONFIG_MODE_AGENTEMCH = "agentMch";

    public static final String CONFIG_MODE_MGRAPPLYMENT = "mgrApplyment";
    public static final String CONFIG_MODE_AGENTAPPLYMENT = "agentApplyment";
    public static final String CONFIG_MODE_MCHAPPLYMENT = "mchApplyment";

    public static final String CONFIG_MODE_MCHSELFAPP1 = "mchSelfApp1"; // 普通
    public static final String CONFIG_MODE_MCHSELFAPP2 = "mchSelfApp2"; //特约

    private static final long serialVersionUID=1L;

    /**
     * 服务商/代理商/商户应用ID
     */
    private String infoId;

    /**
     * 系统类型： 参考：SYS_TYPE
     */
    private String infoType;

    /**
     * 支付接口代码
     */
    private String ifCode;

    /**
     * 支付方式代码
     */
    private String wayCode;

    /**
     * 进件是否显示（仅服务商配置）
     */
    private Byte applymentSupport;

    /**
     * 冗余字段： 费率方式： SINGLE  LEVEL
     */
    private String feeType;

    /**
     * 冗余字段：单笔费率
     */
    private BigDecimal feeRate;

    /**
     * 费率配置 (参考： ApplymentBasicInfo.paywayFeeList)
     */
    @TableField(typeHandler = FastjsonTypeHandler.class)
    private JSONObject paywayFeeDetail;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;

}
