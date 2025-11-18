# ===== Build stage =====
FROM maven:3.9-eclipse-temurin-21 AS build

# 设置工作目录
WORKDIR /workspace

# 复制pom文件
COPY pom.xml .
COPY speromind-common/pom.xml ./speromind-common/
COPY speromind-api/pom.xml ./speromind-api/
COPY speromind-system/pom.xml ./speromind-system/
COPY speromind-auth/pom.xml ./speromind-auth/
COPY speromind-server/pom.xml ./speromind-server/

# 下载依赖（利用Docker缓存层）
RUN mvn dependency:go-offline -B

# 复制源代码
COPY speromind-common/src ./speromind-common/src
COPY speromind-api/src ./speromind-api/src
COPY speromind-system/src ./speromind-system/src
COPY speromind-auth/src ./speromind-auth/src
COPY speromind-server/src ./speromind-server/src

# 构建应用
RUN mvn -q -DskipTests package

# ===== Runtime stage =====
FROM eclipse-temurin:21-jre

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 创建应用目录
WORKDIR /app

# 创建非root用户
RUN groupadd -r speromind && useradd -r -g speromind speromind

# 复制jar文件
COPY --from=build /workspace/speromind-server/target/speromind-server-*.jar /app/app.jar

# 设置文件权限
RUN chown -R speromind:speromind /app

# 切换到非root用户
USER speromind

# 暴露端口
EXPOSE 8080

# 健康检查
HEALTHCHECK --interval=30s --timeout=10s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# 启动应用
ENTRYPOINT ["java", "-jar", "-Dspring.profiles.active=prod", "/app/app.jar"]
