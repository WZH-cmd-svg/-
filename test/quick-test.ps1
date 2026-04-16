# 校园失物招领系统 - 简化测试脚本
# 测试前 13 天核心功能

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  校园失物招领系统测试 (第 1-13 天)" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$baseUrl = "http://localhost:8080"
$passCount = 0
$failCount = 0

function Run-Test {
    param([string]$Name, [string]$Url)
    
    Write-Host "测试：$Name" -NoNewline -ForegroundColor Yellow
    try {
        $response = Invoke-WebRequest -Uri $Url -TimeoutSec 5 -UseBasicParsing -ErrorAction Stop
        if ($response.StatusCode -eq 200) {
            Write-Host " ... ✓ 通过" -ForegroundColor Green
            $script:passCount++
        } else {
            Write-Host " ... ✗ 失败 (状态码：$($response.StatusCode))" -ForegroundColor Red
            $script:failCount++
        }
    } catch {
        Write-Host " ... ✗ 失败 ($($_.Exception.Message))" -ForegroundColor Red
        $script:failCount++
    }
}

# 基础页面测试
Write-Host "`n【页面访问测试】" -ForegroundColor Cyan
Run-Test "首页" "$baseUrl/"
Run-Test "登录页" "$baseUrl/login"
Run-Test "注册页" "$baseUrl/register"
Run-Test "搜索页" "$baseUrl/search"
Run-Test "物品列表页" "$baseUrl/item/list"
Run-Test "发布物品页" "$baseUrl/publish"

# API 接口测试
Write-Host "`n【API 接口测试】" -ForegroundColor Cyan
Run-Test "获取类别" "$baseUrl/category/api/all"
Run-Test "物品列表" "$baseUrl/item/api/list?page=1&size=10"
Run-Test "搜索物品" "$baseUrl/item/api/search?keyword=test&page=1&size=10"
Run-Test "热门关键词" "$baseUrl/item/api/search/hot?limit=10"

# 结果汇总
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  测试结果：" -ForegroundColor White
Write-Host "  ✓ 通过：$passCount" -ForegroundColor Green
Write-Host "  ✗ 失败：$failCount" -ForegroundColor Red
Write-Host "========================================" -ForegroundColor Cyan

if ($failCount -eq 0) {
    Write-Host "`n🎉 所有测试通过！" -ForegroundColor Green
} else {
    Write-Host "`n⚠️  有 $failCount 个测试失败" -ForegroundColor Yellow
}

Write-Host ""
