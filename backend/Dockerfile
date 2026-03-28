# 多阶段构建 - 编译阶段
FROM --platform=$BUILDPLATFORM maven:3.8-eclipse-temurin-11 AS builder

WORKDIR /app

# 复制pom.xml先下载依赖，利用Docker缓存
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源码并编译
COPY src ./src
RUN mvn clean package -DskipTests -B

# 运行阶段 - 使用跨平台镜像
FROM eclipse-temurin:11-jre

WORKDIR /app

# 从编译阶段复制jar文件
COPY --from=builder /app/target/*.jar app.jar

# 暴露端口
EXPOSE 8080

# 启动命令
ENTRYPOINT ["java", "-jar", "app.jar"]
