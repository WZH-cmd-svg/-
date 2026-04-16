# 校园失物招领系统 - 第 1-13 天功能全面测试脚本
# 测试范围：基础框架、用户模块、物品模块、搜索功能
# 测试方法：PowerShell 自动化测试 + 手动测试指南

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  校园失物招领系统 - 功能测试脚本" -ForegroundColor Cyan
Write-Host "  测试范围：第 1-13 天全部功能" -ForegroundColor Cyan
Write-Host "  开始时间：$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 基础配置
$baseUrl = "http://localhost:8080"
$testPassed = 0
$testFailed = 0
$totalTests = 0

# 测试函数
function Test-Feature {
    param(
        [string]$FeatureName,
        [scriptblock]$TestBlock
    )
    
    $totalTests++
    Write-Host "`n[测试 $totalTests] $FeatureName" -ForegroundColor Yellow
    
    try {
        & $TestBlock
        Write-Host "  ✓ 通过" -ForegroundColor Green
        $script:testPassed++
    } catch {
        Write-Host "  ✗ 失败：$($_.Exception.Message)" -ForegroundColor Red
        $script:testFailed++
    }
}

# ==================== 第 1-3 天：基础框架测试 ====================
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  第一阶段：基础框架 (第 1-3 天)" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

Test-Feature "应用启动检查" {
    $response = Invoke-WebRequest -Uri $baseUrl -TimeoutSec 10 -UseBasicParsing -ErrorAction Stop
    if ($response.StatusCode -eq 200) {
        Write-Host "  应用正常运行" -ForegroundColor Gray
    } else {
        throw "应用返回状态码：$($response.StatusCode)"
    }
}

Test-Feature "数据库连接检查" {
    # 通过访问需要数据库的接口来验证
    $response = Invoke-WebRequest -Uri "$baseUrl/category/api/all" -TimeoutSec 10 -UseBasicParsing -ErrorAction Stop
    $data = $response.Content | ConvertFrom-Json
    if ($data.code -eq 0 -or $data.code -eq 200) {
        Write-Host "  数据库连接正常，类别数量：$($data.data.Count)" -ForegroundColor Gray
    } else {
        throw "数据库查询失败"
    }
}

# ==================== 第 4-7 天：用户模块测试 ====================
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  第二阶段：用户模块 (第 4-7 天)" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

# 生成随机学号用于测试
$randomId = Get-Random -Minimum 100000 -Maximum 999999
$testStudentId = "test$randomId"
$testPassword = "Test123456"

Write-Host "`n  使用测试账号：$testStudentId / $testPassword" -ForegroundColor Gray

Test-Feature "用户注册功能" {
    $registerData = @{
        studentId = $testStudentId
        name = "测试用户"
        password = $testPassword
        phone = "13800138000"
        email = "test@test.com"
        department = "测试学院"
    } | ConvertTo-Json
    
    $response = Invoke-WebRequest -Uri "$baseUrl/user/api/register" `
        -Method POST `
        -ContentType "application/json" `
        -Body $registerData `
        -TimeoutSec 10 `
        -UseBasicParsing `
        -ErrorAction Stop
    
    $result = $response.Content | ConvertFrom-Json
    if ($result.code -eq 0 -or $result.code -eq 200) {
        Write-Host "  注册成功" -ForegroundColor Gray
    } else {
        throw "注册失败：$($result.message)"
    }
}

Test-Feature "用户登录功能" {
    $loginData = @{
        studentId = $testStudentId
        password = $testPassword
    } | ConvertTo-Json
    
    $session = New-Object Microsoft.PowerShell.Commands.WebRequestSession
    
    $response = Invoke-WebRequest -Uri "$baseUrl/user/api/login" `
        -Method POST `
        -ContentType "application/json" `
        -Body $loginData `
        -WebSession $session `
        -TimeoutSec 10 `
        -UseBasicParsing `
        -ErrorAction Stop
    
    $result = $response.Content | ConvertFrom-Json
    if ($result.code -eq 0 -or $result.code -eq 200) {
        Write-Host "  登录成功，Session 已建立" -ForegroundColor Gray
    } else {
        throw "登录失败：$($result.message)"
    }
}

Test-Feature "获取用户信息" {
    $session = New-Object Microsoft.PowerShell.Commands.WebRequestSession
    
    # 先登录
    $loginData = @{
        studentId = $testStudentId
        password = $testPassword
    } | ConvertTo-Json
    
    Invoke-WebRequest -Uri "$baseUrl/user/api/login" `
        -Method POST `
        -ContentType "application/json" `
        -Body $loginData `
        -WebSession $session `
        -TimeoutSec 10 `
        -UseBasicParsing `
        -ErrorAction Stop | Out-Null
    
    # 获取信息
    $response = Invoke-WebRequest -Uri "$baseUrl/user/api/info" `
        -WebSession $session `
        -TimeoutSec 10 `
        -UseBasicParsing `
        -ErrorAction Stop
    
    $result = $response.Content | ConvertFrom-Json
    if ($result.code -eq 0 -or $result.code -eq 200) {
        Write-Host "  获取信息成功，用户名：$($result.data.username)" -ForegroundColor Gray
    } else {
        throw "获取用户信息失败"
    }
}

# ==================== 第 8-13 天：物品模块测试 ====================
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  第三阶段：物品模块 (第 8-13 天)" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

Test-Feature "获取物品列表" {
    $response = Invoke-WebRequest -Uri "$baseUrl/item/api/list?page=1&size=10" `
        -TimeoutSec 10 `
        -UseBasicParsing `
        -ErrorAction Stop
    
    $result = $response.Content | ConvertFrom-Json
    if ($result.code -eq 0 -or $result.code -eq 200) {
        Write-Host "  获取物品列表成功，总数：$($result.data.total)" -ForegroundColor Gray
    } else {
        throw "获取物品列表失败"
    }
}

Test-Feature "搜索物品功能" {
    $response = Invoke-WebRequest -Uri "$baseUrl/item/api/search?keyword=&page=1&size=10" `
        -TimeoutSec 10 `
        -UseBasicParsing `
        -ErrorAction Stop
    
    $result = $response.Content | ConvertFrom-Json
    if ($result.code -eq 0 -or $result.code -eq 200) {
        Write-Host "  搜索功能正常，结果数：$($result.data.total)" -ForegroundColor Gray
    } else {
        throw "搜索功能失败"
    }
}

Test-Feature "获取物品详情" {
    # 先获取一个物品 ID
    $listResponse = Invoke-WebRequest -Uri "$baseUrl/item/api/list?page=1&size=1" `
        -TimeoutSec 10 `
        -UseBasicParsing `
        -ErrorAction Stop
    
    $listResult = $listResponse.Content | ConvertFrom-Json
    if ($listResult.data.list.Count -gt 0) {
        $itemId = $listResult.data.list[0].id
        
        $detailResponse = Invoke-WebRequest -Uri "$baseUrl/item/api/$itemId" `
            -TimeoutSec 10 `
            -UseBasicParsing `
            -ErrorAction Stop
        
        $detailResult = $detailResponse.Content | ConvertFrom-Json
        if ($detailResult.code -eq 0 -or $detailResult.code -eq 200) {
            Write-Host "  获取物品详情成功，ID: $itemId, 标题：$($detailResult.data.title)" -ForegroundColor Gray
        } else {
            throw "获取物品详情失败"
        }
    } else {
        Write-Host "  跳过：暂无物品数据" -ForegroundColor Gray
    }
}

Test-Feature "获取相关物品推荐" {
    $listResponse = Invoke-WebRequest -Uri "$baseUrl/item/api/list?page=1&size=1" `
        -TimeoutSec 10 `
        -UseBasicParsing `
        -ErrorAction Stop
    
    $listResult = $listResponse.Content | ConvertFrom-Json
    if ($listResult.data.list.Count -gt 0) {
        $itemId = $listResult.data.list[0].id
        
        $relatedResponse = Invoke-WebRequest -Uri "$baseUrl/item/api/$itemId/related?limit=6" `
            -TimeoutSec 10 `
            -UseBasicParsing `
            -ErrorAction Stop
        
        $relatedResult = $relatedResponse.Content | ConvertFrom-Json
        if ($relatedResult.code -eq 0 -or $relatedResult.code -eq 200) {
            Write-Host "  获取相关物品推荐成功，推荐数：$($relatedResult.data.Count)" -ForegroundColor Gray
        } else {
            throw "获取推荐失败"
        }
    } else {
        Write-Host "  跳过：暂无物品数据" -ForegroundColor Gray
    }
}

Test-Feature "获取热门搜索词" {
    $response = Invoke-WebRequest -Uri "$baseUrl/item/api/search/hot?limit=10" `
        -TimeoutSec 10 `
        -UseBasicParsing `
        -ErrorAction Stop
    
    $result = $response.Content | ConvertFrom-Json
    if ($result.code -eq 0 -or $result.code -eq 200) {
        Write-Host "  获取热门搜索词成功，数量：$($result.data.Count)" -ForegroundColor Gray
    } else {
        throw "获取热门词失败"
    }
}

Test-Feature "获取搜索建议" {
    $response = Invoke-WebRequest -Uri "$baseUrl/item/api/search/suggest?keyword=手机&limit=5" `
        -TimeoutSec 10 `
        -UseBasicParsing `
        -ErrorAction Stop
    
    $result = $response.Content | ConvertFrom-Json
    if ($result.code -eq 0 -or $result.code -eq 200) {
        Write-Host "  获取搜索建议成功，建议数：$($result.data.Count)" -ForegroundColor Gray
    } else {
        throw "获取搜索建议失败"
    }
}

# ==================== 页面访问测试 ====================
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  前端页面访问测试" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

$pages = @(
    @{Name="首页"; Url="/"},
    @{Name="登录页"; Url="/login"},
    @{Name="注册页"; Url="/register"},
    @{Name="搜索页"; Url="/search"},
    @{Name="物品列表页"; Url="/item/list"},
    @{Name="发布物品页"; Url="/publish"}
)

foreach ($page in $pages) {
    Test-Feature "访问 $($page.Name)" {
        $response = Invoke-WebRequest -Uri "$baseUrl$($page.Url)" `
            -TimeoutSec 10 `
            -UseBasicParsing `
            -ErrorAction Stop
        
        if ($response.StatusCode -eq 200) {
            Write-Host "  页面加载成功，大小：$($response.Content.Length) 字节" -ForegroundColor Gray
        } else {
            throw "页面返回状态码：$($response.StatusCode)"
        }
    }
}

# ==================== 测试结果汇总 ====================
Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  测试结果汇总" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

$successRate = [math]::Round(($testPassed / $totalTests) * 100, 2)

Write-Host ""
Write-Host "  总测试数：$totalTests" -ForegroundColor White
Write-Host "  ✓ 通过：$testPassed" -ForegroundColor Green
Write-Host "  ✗ 失败：$testFailed" -ForegroundColor Red
Write-Host "  成功率：$successRate%" -ForegroundColor $(if($successRate -ge 90){"Green"}elseif($successRate -ge 70){"Yellow"}else{"Red"})

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host "  测试完成时间：$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan

if ($testFailed -eq 0) {
    Write-Host "`n🎉 所有测试通过！系统运行正常！" -ForegroundColor Green
} else {
    Write-Host "`n⚠️  有 $testFailed 个测试失败，请检查失败项！" -ForegroundColor Yellow
}

Write-Host ""
