#!/bin/bash

# ================= 配置区 =================
APP_NAME="target/qfnu-leaver-0.1.4.jar"
PID_FILE="app.pid"

# ================= 停止逻辑 =================

PID=""
# 1. 优先读 PID 文件
if [ -f "$PID_FILE" ]; then
    PID=$(cat "$PID_FILE")
    # 二次确认进程存在，避免误删文件
    if ! ps -p $PID > /dev/null; then
        echo "PID文件存在，但进程 $PID 不存在。清理无效文件。"
        rm "$PID_FILE"
        PID=""
    fi
fi

# 2. 如果 PID 为空，尝试通过 grep 搜索 (作为兜底)
if [ -z "$PID" ]; then
    PID=$(ps -ef | grep "$APP_NAME" | grep -v grep | awk '{print $2}' | head -n 1)
fi

if [ -z "$PID" ]; then
    echo "警告: 未找到运行中的 $APP_NAME，无需停止。"
    exit 0
fi

echo "正在停止进程 $PID ..."
# 发送 SIGTERM 信号，触发 Spring Boot 优雅停机钩子
kill -15 $PID

echo "等待应用关闭..."
for i in {1..20}; do
    if ! ps -p $PID > /dev/null; then
        echo "应用已成功停止。"
        [ -f "$PID_FILE" ] && rm "$PID_FILE"
        exit 0
    fi
    sleep 1
done

echo "应用未在20秒内退出，强制关闭 (kill -9)..."
kill -9 $PID
[ -f "$PID_FILE" ] && rm "$PID_FILE"
echo "应用已强制停止。"
