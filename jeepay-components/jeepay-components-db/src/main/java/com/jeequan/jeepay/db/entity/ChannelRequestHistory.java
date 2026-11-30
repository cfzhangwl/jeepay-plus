package com.jeequan.jeepay.db.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.util.Date;

/**
 * <p>
 * 渠道请求记录表
 * </p>
 *
 * @author [mybatis plus generator]
 * @since 2024-02-29
 */
@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("t_channel_request_history")
public class ChannelRequestHistory extends com.jeequan.jeepay.core.entity.ChannelRequestHistory {

    public static final LambdaQueryWrapper<ChannelRequestHistory> gw(){
        return new LambdaQueryWrapper<>();
    }

    private static final long serialVersionUID=1L;

    public static final Byte STATE_ING = 1;         // 处理中
    public static final Byte STATE_SUCCESS = 2;     // 处理成功
    public static final Byte STATE_FAIL = 3;        // 处理失败

    /**
     * 请求流水号
     */
    @TableId
    private String channelReqNo;

    /**
     * 请求类型（产品补开、费率修改等渠道业务类型参数）
     */
    private String channelReqType;

    /**
     * 业务ID: mchNo_ifCode_appId
     */
    private String bizInfoId;

    /**
     * 服务商号
     */
    private String isvNo;

    /**
     * 商户号
     */
    private String mchNo;

    /**
     * 应用ID
     */
    private String appId;

    /**
     * 接口代码
     */
    private String ifCode;

    /**
     * 渠道子商户号
     */
    private String subMchId;

    /**
     * 状态 1-处理中 2-处理成功 3-处理失败
     */
    private Byte state;

    /**
     * 扩展存储参数
     */
    private String extData;

    /**
     * 请求数据
     */
    private String channelReqData;

    /**
     * 上游响应数据
     */
    private String channelRespData;

    /**
     * 查询上游响应数据
     */
    private String channelQueryRespData;

    /**
     * 上游回调数据
     */
    private String channelNotifyRespData;

    /**
     * 创建时间
     */
    private Date createdAt;

    /**
     * 更新时间
     */
    private Date updatedAt;


}
