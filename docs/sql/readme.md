### sql说明

1. init_0.sql 必须执行，支付基础模块所有的表结构以及基本的初始化语句（有drop操作，生产环境谨慎执行）
2. init_1_t_sys_entitlement.sql 必须执行，支付基础模块的系统菜单权限初始化语句
4. init_2_xxl_job.sql 必须执行，分布式定时任务初始化语句
6. channel.sql 按需执行，初始化支付渠道接口配置
