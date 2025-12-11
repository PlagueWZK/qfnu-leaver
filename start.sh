#!/bin/bash

# ================= 配置区 =================
APP_NAME="target/qfnu-leaver-0.1.3.jar"
LOG_FILE="app.log"
PID_FILE="app.pid"

# 内存配置
JAVA_OPTS="-Xms512m -Xmx512m -XX:+UseG1GC"

# 数据库与安全配置
DB_HOST="127.0.0.1"
DB_NAME="qfnu_leaver"
DB_USER="qfnu_leaver"
# 敏感信息在这里定义，稍后会通过环境变量隐蔽传递
DB_PASS="ZttSEND3dimPAdiJ"
JWT_SECRET="qfnu-leaver-plaguewzk_super_secret_key_2025"

# ================= 启动逻辑 =================

# 1. 检查是否已经在运行
if [ -f "$PID_FILE" ]; then
    # 检查进程是否真的存在
    if ps -p $(cat $PID_FILE) > /dev/null; then
        echo "警告: $APP_NAME 正在运行 (PID: $(cat $PID_FILE))。"
        echo "请先运行 ./stop.sh 停止服务。"
        exit 1
    else
        echo "检测到 PID 文件但进程不存在，自动清理并启动..."
        rm $PID_FILE
    fi
fi

echo "正在启动 $APP_NAME ..."

# 2. 设置环境变量 (安全核心步骤)
# export 仅对当前脚本及其启动的子进程(Java)有效，不会污染系统环境
# Spring Boot 会自动识别这些全大写变量

export SPRING_DATASOURCE_PASSWORD="$DB_PASS"  # 对应 spring.datasource.password
export QFNU_LEAVER_SECRET="$JWT_SECRET"       # 对应 qfnu-leaver.secret

# 3. 启动命令
# 注意：这里不再包含 password 和 secret 参数，ps -ef 看不到它们
nohup java $JAVA_OPTS -jar $APP_NAME \
  --spring.profiles.active=prod \
  --spring.datasource.url="jdbc:mysql://$DB_HOST:3306/$DB_NAME?useUnicode=true&characterEncoding=utf-8&serverTimezone=Asia/Shanghai" \
  --spring.datasource.username="$DB_USER" \
  > $LOG_FILE 2>&1 &

# 4. 记录 PID 并输出提示
echo $! > $PID_FILE
echo "项目已启动，PID: $(cat $PID_FILE)"
echo "日志文件: $LOG_FILE"
