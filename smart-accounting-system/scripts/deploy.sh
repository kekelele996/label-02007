#!/bin/bash
# 智能记账系统部署脚本
# Usage: ./deploy.sh [start|stop|restart|status|logs]

set -e

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

cd "$PROJECT_DIR"

case "$1" in
    start)
        echo "🚀 启动智能记账系统..."
        docker-compose up --build -d
        echo "✅ 启动完成!"
        echo "   前端: http://localhost:8081"
        echo "   后端: http://localhost:8080"
        echo "   测试账号: test / 123456"
        ;;
    stop)
        echo "🛑 停止智能记账系统..."
        docker-compose down
        echo "✅ 已停止"
        ;;
    restart)
        echo "🔄 重启智能记账系统..."
        docker-compose down
        docker-compose up --build -d
        echo "✅ 重启完成!"
        ;;
    status)
        echo "📊 服务状态:"
        docker-compose ps
        ;;
    logs)
        echo "📜 查看日志 (Ctrl+C 退出):"
        docker-compose logs -f
        ;;
    *)
        echo "智能记账系统部署脚本"
        echo ""
        echo "用法: $0 {start|stop|restart|status|logs}"
        echo ""
        echo "命令说明:"
        echo "  start   - 构建并启动所有服务"
        echo "  stop    - 停止所有服务"
        echo "  restart - 重启所有服务"
        echo "  status  - 查看服务状态"
        echo "  logs    - 查看服务日志"
        exit 1
        ;;
esac
