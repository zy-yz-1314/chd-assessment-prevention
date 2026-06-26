#!/bin/bash

# 冠心病检测与预防系统后端启动脚本

echo "正在启动冠心病检测与预防系统后端..."

# 检查Java环境
if ! command -v java &> /dev/null; then
    echo "错误: 未找到Java环境，请先安装JDK 17+"
    exit 1
fi

# 检查Maven环境
if ! command -v mvn &> /dev/null; then
    echo "错误: 未找到Maven环境，请先安装Maven 3.6+"
    exit 1
fi

# 编译项目
echo "正在编译项目..."
mvn clean compile -q

if [ $? -ne 0 ]; then
    echo "错误: 项目编译失败"
    exit 1
fi

# 启动应用
echo "正在启动应用..."
echo "API服务地址: http://localhost:8080/api"
echo "按 Ctrl+C 停止服务"
echo ""

mvn spring-boot:run
