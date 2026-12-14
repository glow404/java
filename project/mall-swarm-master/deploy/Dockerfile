# mall-swarm 通用应用镜像
# 构建参数 JAR_FILE 指定要打进镜像的可执行 jar（相对仓库根目录）
FROM eclipse-temurin:17-jre

ENV TZ=Asia/Shanghai \
    LANG=C.UTF-8 \
    LC_ALL=C.UTF-8 \
    JAVA_TOOL_OPTIONS="-Dfile.encoding=UTF-8 -Duser.timezone=Asia/Shanghai"

WORKDIR /app

ARG JAR_FILE=mall-admin/target/mall-admin-1.0-SNAPSHOT.jar
COPY ${JAR_FILE} /app/app.jar

# prod 配置里 logging.file.path 指向 /var/logs
RUN mkdir -p /var/logs

EXPOSE 8080

ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
