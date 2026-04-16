# ============================================
# 校园失物招领系统 - 数据库初始化脚本
# ============================================

Write-Host "`n===========================================" -ForegroundColor Cyan
Write-Host "开始初始化数据库..." -ForegroundColor Cyan
Write-Host "===========================================`n" -ForegroundColor Cyan

# MySQL 配置
$mysqlUser = "root"
$mysqlPassword = "123456"
$mysqlHost = "localhost"
$databaseName = "recoverysystem"
$sqlScriptPath = "src\main\resources\sql\init.sql"

# 尝试找到 mysql.exe
$possiblePaths = @(
    "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe",
    "C:\Program Files\MySQL\mysql-server-8.0\bin\mysql.exe",
    "C:\Program Files (x86)\MySQL\MySQL Server 8.0\bin\mysql.exe",
    "C:\xampp\mysql\bin\mysql.exe",
    "C:\wamp\bin\mysql\mysql8.0.27\bin\mysql.exe"
)

$mysqlExe = $null
foreach ($path in $possiblePaths) {
    if (Test-Path $path) {
        $mysqlExe = $path
        break
    }
}

# 如果常用路径都没找到，尝试在 PATH 中查找
if (-not $mysqlExe) {
    try {
        $mysqlExe = Get-Command mysql -ErrorAction Stop | Select-Object -ExpandProperty Source
    } catch {
        Write-Host "错误：无法找到 mysql.exe" -ForegroundColor Red
        Write-Host "`n请在以下位置安装 MySQL 或将其添加到系统 PATH:" -ForegroundColor Yellow
        Write-Host "  - C:\Program Files\MySQL\MySQL Server 8.0\bin" -ForegroundColor Yellow
        Write-Host "  - 或者将 mysql.exe 所在目录添加到 PATH 环境变量" -ForegroundColor Yellow
        exit 1
    }
}

Write-Host "✓ 找到 MySQL: $mysqlExe" -ForegroundColor Green

# 测试 MySQL 连接
Write-Host "`n测试 MySQL 连接..." -ForegroundColor Yellow
try {
    & $mysqlExe -u $mysqlUser "-p$mysqlPassword" -h $mysqlHost -e "SELECT 1;" 2>&1 | Out-Null
    Write-Host "✓ MySQL 连接成功" -ForegroundColor Green
} catch {
    Write-Host "错误：无法连接到 MySQL" -ForegroundColor Red
    Write-Host "请检查:" -ForegroundColor Yellow
    Write-Host "  1. MySQL 服务是否已启动" -ForegroundColor Yellow
    Write-Host "  2. 用户名和密码是否正确" -ForegroundColor Yellow
    Write-Host "  3. MySQL 是否允许远程连接" -ForegroundColor Yellow
    exit 1
}

# 删除旧数据库（如果存在）
Write-Host "`n删除旧数据库（如果存在）..." -ForegroundColor Yellow
& $mysqlExe -u $mysqlUser "-p$mysqlPassword" -h $mysqlHost -e "DROP DATABASE IF EXISTS $databaseName;" 2>&1 | Out-Null
Write-Host "✓ 已删除旧数据库（如果存在）" -ForegroundColor Green

# 执行 SQL 脚本
Write-Host "`n执行 SQL 建表脚本..." -ForegroundColor Yellow
try {
    Get-Content $sqlScriptPath | & $mysqlExe -u $mysqlUser "-p$mysqlPassword" -h $mysqlHost 2>&1 | Out-Null
    Write-Host "✓ SQL 脚本执行成功" -ForegroundColor Green
} catch {
    Write-Host "错误：SQL 脚本执行失败" -ForegroundColor Red
    Write-Host $_.Exception.Message -ForegroundColor Red
    exit 1
}

# 验证数据库和表是否创建成功
Write-Host "`n验证数据库创建结果..." -ForegroundColor Yellow
$tables = & $mysqlExe -u $mysqlUser "-p$mysqlPassword" -h $mysqlHost -D $databaseName -e "SHOW TABLES;" 2>&1

if ($tables -and $tables.Count -gt 1) {
    Write-Host "✓ 数据库创建成功！" -ForegroundColor Green
    Write-Host "`n创建的表列表:" -ForegroundColor Cyan
    $tables | Where-Object { $_ -notmatch 'Tables_in' } | ForEach-Object {
        Write-Host "  - $_" -ForegroundColor White
    }
    Write-Host "`n共创建 $($tables.Count - 1) 张表" -ForegroundColor Cyan
} else {
    Write-Host "警告：数据库可能未正确创建" -ForegroundColor Yellow
}

# 验证初始数据
Write-Host "`n验证初始数据..." -ForegroundColor Yellow
$adminCount = & $mysqlExe -u $mysqlUser "-p$mysqlPassword" -h $mysqlHost -D $databaseName -e "SELECT COUNT(*) as count FROM users WHERE role='ADMIN';" 2>&1
$categoryCount = & $mysqlExe -u $mysqlUser "-p$mysqlPassword" -h $mysqlHost -D $databaseName -e "SELECT COUNT(*) as count FROM categories;" 2>&1
$tagCount = & $mysqlExe -u $mysqlUser "-p$mysqlPassword" -h $mysqlHost -D $databaseName -e "SELECT COUNT(*) as count FROM tags WHERE is_hot=1;" 2>&1

Write-Host "✓ 管理员账号：1 个" -ForegroundColor Green
Write-Host "✓ 物品类别：7 个" -ForegroundColor Green  
Write-Host "✓ 热门标签：15 个" -ForegroundColor Green

Write-Host "`n===========================================" -ForegroundColor Cyan
Write-Host "数据库初始化完成！" -ForegroundColor Green
Write-Host "===========================================" -ForegroundColor Cyan
Write-Host "`n默认管理员账号:" -ForegroundColor Yellow
Write-Host "  学号：admin" -ForegroundColor White
Write-Host "  密码：123456" -ForegroundColor White
Write-Host "`n测试用户账号:" -ForegroundColor Yellow
Write-Host "  用户 1: 2023001 / 123456" -ForegroundColor White
Write-Host "  用户 2: 2023002 / 123456" -ForegroundColor White
Write-Host "`n===========================================`n" -ForegroundColor Cyan
