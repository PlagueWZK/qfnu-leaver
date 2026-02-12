FROM openjdk:21-jdk-slim

WORKDIR /app

# 将 target 下的 jar 包拷贝进去
COPY target/qfnu-leaver-*.jar qfnu-leaver.jar

# 暴露端口
EXPOSE 8080

# 启动命令：这里指定使用 prod 配置
ENTRYPOINT ["java", "-Xms512m", "-Xmx512m", "-jar", "qfnu-leaver.jar", "--spring.profiles.active=prod"]
