package com.jeequan.jeepay.core.task;

import lombok.Data;

@Data
public class XxlJobExecutorProp {

    private String adminAddress;
    private String accessToken;
    private String appname;
    private Integer port;
    private String logPath;
    private Integer logretentiondays;
}
