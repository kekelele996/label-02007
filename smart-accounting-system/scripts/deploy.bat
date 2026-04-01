@echo off
chcp 65001 >nul
REM 智能记账系统部署脚本 (Windows)
REM Usage: deploy.bat [start|stop|restart|status|logs]

cd /d "%~dp0.."

if "%1"=="start" goto start
if "%1"=="stop" goto stop
if "%1"=="restart" goto restart
if "%1"=="status" goto status
if "%1"=="logs" goto logs
goto usage

:start
echo 🚀 启动智能记账系统...
docker-compose up --build -d
echo ✅ 启动完成!
echo    前端: http://localhost:8081
echo    后端: http://localhost:8080
echo    测试账号: test / 123456
goto end

:stop
echo 🛑 停止智能记账系统...
docker-compose down
echo ✅ 已停止
goto end

:restart
echo 🔄 重启智能记账系统...
docker-compose down
docker-compose up --build -d
echo ✅ 重启完成!
goto end

:status
echo 📊 服务状态:
docker-compose ps
goto end

:logs
echo 📜 查看日志 (Ctrl+C 退出):
docker-compose logs -f
goto end

:usage
echo 智能记账系统部署脚本
echo.
echo 用法: %~nx0 {start^|stop^|restart^|status^|logs}
echo.
echo 命令说明:
echo   start   - 构建并启动所有服务
echo   stop    - 停止所有服务
echo   restart - 重启所有服务
echo   status  - 查看服务状态
echo   logs    - 查看服务日志
exit /b 1

:end
