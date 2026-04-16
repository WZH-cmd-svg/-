@echo off
chcp 65001 >nul
echo =====================================================
echo 校园失物招领系统 - 数据库初始化脚本
echo =====================================================
echo.

echo [步骤 1/3] 检查 MySQL 连接...
mysql -u root -p123456 -e "SELECT 'MySQL 连接成功！' AS message;" >nul 2>&1
if errorlevel 1 (
    echo ❌ 错误：无法连接到 MySQL，请检查 MySQL 服务是否启动
    pause
    exit /b 1
)
echo ✅ MySQL 连接成功！
echo.

echo [步骤 2/3] 创建并执行表结构脚本...
mysql -u root -p123456 recoverysystem < "src\main\resources\sql\init.sql"
if errorlevel 1 (
    echo ❌ 错误：执行 init.sql 失败
    pause
    exit /b 1
)
echo ✅ 表结构创建成功！
echo.

echo [步骤 3/3] 插入初始数据...
mysql -u root -p123456 recoverysystem < "src\main\resources\sql\init-data.sql"
if errorlevel 1 (
    echo ❌ 错误：执行 init-data.sql 失败
    pause
    exit /b 1
)
echo ✅ 初始数据插入成功！
echo.

echo =====================================================
echo 数据统计
echo =====================================================
mysql -u root -p123456 recoverysystem -e ^
"SELECT 'users' AS table_name, COUNT(*) AS count FROM users ^
UNION ALL SELECT 'categories', COUNT(*) FROM categories ^
UNION ALL SELECT 'tags', COUNT(*) FROM tags ^
UNION ALL SELECT 'items', COUNT(*) FROM items ^
UNION ALL SELECT 'item_tags', COUNT(*) FROM item_tags;"

echo.
echo =====================================================
echo 🎉 数据库初始化完成！
echo =====================================================
echo.
pause
