package com.jeequan.jeepay.core.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 高德地图配置参数
 *
 * @author xiaoyu
 * @site https://www.jeequan.com
 * @date 2022/2/21 10:05
 */
@Data
public class DBApiMapConfig implements Serializable {

    /** 高德地图商户web端key **/
    private String apiMapWebKey;

    /** 高德地图商户web端secret **/
    private String apiMapWebSecret;

    /** 高德地图商户端web服务key **/
    private String apiMapWebServiceKey;

}
