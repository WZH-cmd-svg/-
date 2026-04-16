@echo off
chcp 65001 >nul
echo ============================================
echo 校园失物招领系统 - 数据库初始化
echo ============================================
echo.

set MYSQL_USER=root
set MYSQL_PASSWORD=123456
set MYSQL_HOST=localhost
set MYSQL_PORT=3306
set DB_NAME=recoverysystem
set SQL_FILE=src\main\resources\sql\init.sql

echo 正在初始化数据库 %DB_NAME%...
echo.

mysql -u%MYSQL_USER% -p%MYSQL_PASSWORD% -h%MYSQL_HOST% -P%MYSQL_PORT% ^< "%SQL_FILE%"

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ============================================
    echo 数据库初始化成功!
    echo ============================================
) else (
    echo.
    echo ============================================
    echo 数据库初始化失败!
    echo 请确保 MySQL 已启动并且路径正确
    echo ============================================
)

echo.
pause
