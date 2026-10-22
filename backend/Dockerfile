# 第一阶段：使用 Maven 镜像编译代码
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
# 拷贝 pom.xml 和源码
COPY pom.xml .
COPY src ./src
# 执行 Maven 编译打包，跳过测试
RUN mvn clean package -DskipTests

# 第二阶段：运行环境
FROM eclipse-temurin:21-jre-alpine
ENV TZ=Asia/Shanghai
ENV LANG=C.UTF-8
WORKDIR /app
# 从第一阶段镜像中拷贝编译好的 jar 包
COPY --from=build /app/target/*.jar app.jar
ENV JAVA_OPTS="-Xms256m -Xmx512m"
EXPOSE 8090
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]