package com.github.binarywang.wxpay.bean.result;

import com.thoughtworks.xstream.annotations.XStreamAlias;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import org.w3c.dom.Document;

import java.io.Serializable;

/**
 * <pre>
 *  授权码查询openid接口请求结果类 ( 重写： WxPayAuthcode2OpenidResult  新增返回sub_openid字段 )
 *  要求：
 *  1. 必须在： "me.chanjar.weixin.**", "cn.binarywang.wx.**", "com.github.binarywang.**" 包内。
 *     否则报错：ForbiddenClassException，  详见函数： me.chanjar.weixin.common.util.xml.XStreamInitializer#getInstance()
 *
 *  2. 等wxjava包内支持了可以删除该类。
 *
 * Created by Terrfly on 2024-5-7.
 * </pre>
 */
@Data
@EqualsAndHashCode(callSuper = true)
@NoArgsConstructor
@XStreamAlias("xml")
public class MyWxPayAuthcode2OpenidResult extends BaseWxPayResult implements Serializable {


  /**
   * <pre>
   *   用户标识.
   *   openid
   *   是
   *   String(128)
   *   用户在商户appid下的唯一标识
   * </pre>
   */
  @XStreamAlias("openid")
  private String openid;

  /**
   * <pre>
   *   用户在子商户appid下的唯一标识
   *   openid
   *   是
   *   String(128)
   *   用户在子商户appid下的唯一标识
   * </pre>
   */
  @XStreamAlias("sub_openid")
  private String subOpenid;

  /**
   * 从XML结构中加载额外的熟悉
   *
   * @param d Document
   */
  @Override
  protected void loadXml(Document d) {
    openid = readXmlString(d, "openid");
    subOpenid = readXmlString(d, "sub_openid");
  }

}
