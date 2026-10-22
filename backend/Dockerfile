# 使用 JDK 21 作为基础镜像（你本地是25，但21在服务器上更稳）
FROM eclipse-temurin:21-jre-alpine

# 设置时区和编码
ENV TZ=Asia/Shanghai
ENV LANG=C.UTF-8

# 工作目录
WORKDIR /app

# 拷贝 Maven 打包生成的 jar 包
COPY target/cleaning-backend-0.0.1-SNAPSHOT.jar app.jar

# 限制 JVM 内存（非常重要，防止 2G 服务器撑爆）
ENV JAVA_OPTS="-Xms256m -Xmx512m"

# 暴露端口
EXPOSE 8090

# 启动命令
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]