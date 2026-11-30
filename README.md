# Jeepay Plus S4

[![Java](https://img.shields.io/badge/Java-17-green.svg)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.9-brightgreen.svg)](https://spring.io/projects/spring-boot)

基于 Jeepay 开发的聚合支付解决方案，适用于线上线下多种场景，提供支付、退款、分账、对账、进件等完整的支付能力。

## 核心特性

- **多系统支持**：运营平台、代理商系统、商户系统、会员系统
- **移动端支持**：商户通（商户App/小程序）、展业宝（代理App/小程序）
- **丰富支付方式**：扫码支付、H5支付、小程序支付、APP支付、刷脸支付等
- **支持分账**：灵活的分账规则配置，支持余额分账
- **完整进件**：商户进件、渠道报备自动化
- **智能对账**：自动对账，支持多渠道账单下载
- **多种设备**：支持云喇叭、云打印、扫码POS等外设
- **分布式部署**：支持集群部署，高可用架构

## 系统架构

```
┌─────────────────────────────────────────────────────────────┐
│                        前端应用层                            │
├─────────────┬─────────────┬─────────────┬─────────────────────┤
│  运营平台   │  代理商系统  │  商户系统   │  移动端(App/小程序) │
└─────────────┴─────────────┴─────────────┴─────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                        服务网关层                            │
├─────────────┬─────────────┬─────────────┬─────────────────────┤
│ jeepay-     │ jeepay-     │ jeepay-     │ jeepay-             │
│ manager     │ agent       │ merchant    │ member              │
│  [9217]     │  [9219]     │  [9218]     │  [9221]             │
└─────────────┴─────────────┴─────────────┴─────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                        核心服务层                            │
├─────────────┬─────────────┬─────────────┬─────────────────────┤
│ jeepay-     │ jeepay-     │ jeepay-     │                     │
│ payment     │ bill        │ task-center │                     │
│  [9216]     │  [9200]     │  [9300]     │                     │
└─────────────┴─────────────┴─────────────┴─────────────────────┘
                              │
┌─────────────────────────────────────────────────────────────┐
│                        支付渠道层                            │
├───────┬───────┬───────┬───────┬───────┬─────────────────────┤
│ 微信  │ 支付宝 │ 银联  │ 易宝  │ 斗拱  │ 更多银行/三方渠道... │
└───────┴───────┴───────┴───────┴───────┴─────────────────────┘
```

## 技术栈

| 软件 | 描述 | 版本 |
|------|------|------|
| JDK | Java 环境 | **17** |
| Spring Boot | 开发框架 | **3.3.9** |
| MySQL | 数据库 | 5.7+ / 8.0+ |
| Redis | 分布式缓存 | 3.2.8+ |
| MQ | 消息中间件 | ActiveMQ / RabbitMQ / RocketMQ |
| [Ant Design Vue](https://www.antdv.com/) | 前端框架 | 3.0 |
| [MyBatis-Plus](https://baomidou.com/) | ORM 框架 | 3.5.7 |
| [WxJava](https://github.com/Wechat-Group/WxJava) | 微信 SDK | 4.7.6.B |
| [Hutool](https://hutool.cn/) | 工具类库 | 5.8.26 |
| [XXL-JOB](https://www.xuxueli.com/xxl-job/) | 任务调度 | 3.0.0 |

## 项目结构

```
jeepay-plus
├── conf                            # 部署配置文件
│   ├── manager                     # 运营平台配置
│   ├── agent                       # 代理商系统配置
│   ├── merchant                    # 商户系统配置
│   ├── payment                     # 支付网关配置
│   ├── member                      # 会员系统配置
│   ├── bill                        # 对账系统配置
│   └── task-center                 # 定时任务配置
├── docs                            # 文档目录
│   ├── fonts                       # 码牌字体库
│   ├── script                      # 启动脚本
│   └── sql                         # 数据库脚本
├── jeepay-components               # 公共组件
│   ├── jeepay-components-core      # 核心工具/常量/接口
│   ├── jeepay-components-db        # 数据库实体/DAO
│   ├── jeepay-components-cache     # 缓存组件
│   ├── jeepay-components-mq        # 消息队列组件
│   ├── jeepay-components-oss       # 对象存储组件
│   ├── jeepay-components-bizcommons # 业务公共库
│   └── jeepay-components-3rd       # 三方接口对接
├── jeepay-manager                  # 运营平台 [9217]
├── jeepay-agent                    # 代理商系统 [9219]
├── jeepay-merchant                 # 商户系统 [9218]
├── jeepay-member                   # 会员系统 [9221]
├── jeepay-payment                  # 支付网关 [9216]
├── jeepay-bill                     # 对账服务 [9200]
├── jeepay-task-center              # 定时任务 [9300]
└── libs                            # 本地依赖 (银行SDK等)
```

## 端口说明

| 端口 | 服务 | 说明 |
|------|------|------|
| 9216 | jeepay-payment | 支付网关 |
| 9217 | jeepay-manager | 运营平台 |
| 9218 | jeepay-merchant | 商户系统 |
| 9219 | jeepay-agent | 代理商系统 |
| 9200 | jeepay-bill | 对账服务 |
| 9221 | jeepay-member | 会员系统 |
| 9300 | jeepay-task-center | XXL-JOB 调度中心 |
| 9316 | 任务执行器 | 支付网关执行器 |
| 9320 | 任务执行器 | 对账服务执行器 |
| 9321 | 任务执行器 | 会员系统执行器 |

