#
#   jeepay-task-center 镜像 .Power by terrfly
#

# ------   START   ------

# 基础镜像来自： https://hub.docker.com/ 官方OFFICIAL
FROM openjdk:17.0.1-jdk

MAINTAINER Terrfly

# 对外映射的端口 ( 不明确EXPOSE 也不影响映射  )
EXPOSE 9300

# 挂载目录 "/home/jeepay/app/application.yml 这个文件不能写到VOLUME中， 否则将映射成为了目录导致启动异常。
VOLUME ["/home/jeepay/logs", "/home/jeepay/upload"]

# 使用jeepay用户启动。 ( 需要 RUN adduser等一系列操作 )
# USER jeepay:jeepay

# 创建目录
RUN mkdir /home/jeepay/app -p

# 安装
COPY ./target/jeepay-task-center.jar /home/jeepay/app/jeepay-task-center.jar


WORKDIR /home/jeepay/app

CMD ["java", "-jar", "jeepay-task-center.jar"]

# ------   END   ------


