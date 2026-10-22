# 第一阶段：使用 Maven 镜像编译代码
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app

# 【修改这里】：加上 cleaning-backend/ 前缀
COPY cleaning-backend/pom.xml .
COPY cleaning-backend/src ./src

RUN mvn clean package -DskipTests

# 第二阶段：运行环境
FROM eclipse-temurin:21-jre-alpine
ENV TZ=Asia/Shanghai
ENV LANG=C.UTF-8
WORKDIR /app

# 【修改这里】：路径对应第一阶段编译出来的 jar
COPY --from=build /app/target/*.jar app.jar

ENV JAVA_OPTS="-Xms256m -Xmx512m"
EXPOSE 8090
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]