# 第四阶段完整流程自动化测试脚本
# 测试认领流程的完整功能

$ErrorActionPreference = "Stop"
$testResults = @()
$startTime = Get-Date

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " 第四阶段：认领流程完整测试" -ForegroundColor Cyan
Write-Host " 开始时间：$startTime" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 基础配置
$baseUrl = "http://localhost:8080"
$claimBaseUrl = "$baseUrl/claim/api"

# 测试数据
$testItemId = 1
$claimantId = 2
$publisherId = 1

# 辅助函数
function Write-TestResult {
    param(
        [string]$TestName,
        [bool]$Passed,
        [string]$Message
    )
    $testResults += [PSCustomObject]@{
        TestName = $TestName
        Passed = $Passed
        Message = $Message
        Time = Get-Date -Format "HH:mm:ss"
    }
    
    if ($Passed) {
        Write-Host "✓ " -NoNewline -ForegroundColor Green
    } else {
        Write-Host "✗ " -NoNewline -ForegroundColor Red
    }
    Write-Host "$TestName - $Message"
}

try {
    # ==================== 测试场景 1: 提交认领申请 ====================
    Write-Host "`n【测试场景 1】提交认领申请" -ForegroundColor Yellow
    
    $submitData = @{
        itemId = $testItemId
        reason = "这是我的物品，我有学生证可以证明"
        proofImages = "proof1.jpg,proof2.jpg"
        contactPhone = "13800138000"
    }
    
    try {
        $response = Invoke-RestMethod -Uri "$claimBaseUrl/submit" -Method Post -Body $submitData -ContentType "application/json"
        Write-TestResult "提交认领申请" $true "成功创建认领申请，ID: $($response.data.id)"
        $claimId = $response.data.id
    } catch {
        Write-TestResult "提交认领申请" $false "失败：$($_.Exception.Message)"
        $claimId = $null
    }
    
    # ==================== 测试场景 2: 获取我的认领记录 ====================
    Write-Host "`n【测试场景 2】查询认领记录" -ForegroundColor Yellow
    
    try {
        $response = Invoke-RestMethod -Uri "$claimBaseUrl/my-claims?page=1&size=10" -Method Get
        Write-TestResult "获取我的认领记录" $true "成功获取 $($response.data.total) 条记录"
    } catch {
        Write-TestResult "获取我的认领记录" $false "失败：$($_.Exception.Message)"
    }
    
    # ==================== 测试场景 3: 获取认领详情 ====================
    Write-Host "`n【测试场景 3】查看认领详情" -ForegroundColor Yellow
    
    if ($claimId) {
        try {
            $response = Invoke-RestMethod -Uri "$claimBaseUrl/$claimId" -Method Get
            Write-TestResult "获取认领详情" $true "成功获取认领详情，状态：$($response.data.claim.status)"
        } catch {
            Write-TestResult "获取认领详情" $false "失败：$($_.Exception.Message)"
        }
    } else {
        Write-TestResult "获取认领详情" $false "跳过：无有效的认领 ID"
    }
    
    # ==================== 测试场景 4: 审核通过认领申请 ====================
    Write-Host "`n【测试场景 4】审核认领申请" -ForegroundColor Yellow
    
    if ($claimId) {
        try {
            $response = Invoke-RestMethod -Uri "$claimBaseUrl/$claimId/approve" -Method Post
            Write-TestResult "审核通过认领申请" $true "认领状态已更新为：$($response.data.status)"
        } catch {
            Write-TestResult "审核通过认领申请" $false "失败：$($_.Exception.Message)"
        }
    } else {
        Write-TestResult "审核通过认领申请" $false "跳过：无有效的认领 ID"
    }
    
    # ==================== 测试场景 5: 确认认领完成 ====================
    Write-Host "`n【测试场景 5】确认认领完成" -ForegroundColor Yellow
    
    if ($claimId) {
        try {
            $response = Invoke-RestMethod -Uri "$claimBaseUrl/$claimId/complete" -Method Post
            Write-TestResult "确认认领完成" $true "认领已完成，完成时间：$($response.data.completeTime)"
        } catch {
            Write-TestResult "确认认领完成" $false "失败：$($_.Exception.Message)"
        }
    } else {
        Write-TestResult "确认认领完成" $false "跳过：无有效的认领 ID"
    }
    
    # ==================== 测试场景 6: 提交评价 ====================
    Write-Host "`n【测试场景 6】提交评价" -ForegroundColor Yellow
    
    if ($claimId) {
        try {
            $ratingData = @{
                rating = 5
                comment = "非常好的交易体验！"
            }
            $response = Invoke-RestMethod -Uri "$claimBaseUrl/$claimId/rating" -Method Post -Body $ratingData -ContentType "application/json"
            Write-TestResult "提交评价" $true "成功提交评价，评分：$($response.data.ratingClaimant)"
        } catch {
            Write-TestResult "提交评价" $false "失败：$($_.Exception.Message)"
        }
    } else {
        Write-TestResult "提交评价" $false "跳过：无有效的认领 ID"
    }
    
    # ==================== 测试场景 7: 撤销认领申请（预期失败） ====================
    Write-Host "`n【测试场景 7】边界条件测试 - 撤销已完成的申请" -ForegroundColor Yellow
    
    if ($claimId) {
        try {
            $response = Invoke-RestMethod -Uri "$claimBaseUrl/$claimId/cancel" -Method Post
            Write-TestResult "撤销已完成的申请" $false "不应该成功（应被拦截）"
        } catch {
            Write-TestResult "撤销已完成的申请" $true "正确拦截：$($_.Exception.Message)"
        }
    } else {
        Write-TestResult "撤销已完成的申请" $false "跳过：无有效的认领 ID"
    }
    
    # ==================== 测试场景 8: 前端页面可访问性 ====================
    Write-Host "`n【测试场景 8】前端页面测试" -ForegroundColor Yellow
    
    $pages = @(
        @{Url="$baseUrl/my-claims.html"; Name="我的认领页面"},
        @{Url="$baseUrl/claim-applications.html"; Name="认领审核管理页面"}
    )
    
    foreach ($page in $pages) {
        try {
            $response = Invoke-WebRequest -Uri $page.Url -UseBasicParsing
            $statusCode = $response.StatusCode
            Write-TestResult $page.Name $true "可访问 (HTTP $statusCode)"
        } catch {
            Write-TestResult $page.Name $false "无法访问：$($_.Exception.Message)"
        }
    }
    
} catch {
    Write-Host "`n❌ 测试过程中发生严重错误：$($_.Exception.Message)" -ForegroundColor Red
}

# ==================== 生成测试报告 ====================
$endTime = Get-Date
$duration = New-TimeSpan -Start $startTime -End $endTime

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host " 测试报告" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "结束时间：$endTime" -ForegroundColor Cyan
Write-Host "总耗时：$($duration.Minutes)分$($duration.Seconds)秒" -ForegroundColor Cyan
Write-Host ""

$totalTests = $testResults.Count
$passedTests = ($testResults | Where-Object { $_.Passed }).Count
$failedTests = $totalTests - $passedTests
$successRate = [math]::Round(($passedTests / $totalTests) * 100, 2)

Write-Host "测试总数：$totalTests" -ForegroundColor White
Write-Host "通过：$passedTests" -ForegroundColor Green
Write-Host "失败：$failedTests" -ForegroundColor Red
Write-Host "成功率：$successRate%" -ForegroundColor $(if ($successRate -ge 90) { "Green" } else { "Yellow" })
Write-Host ""

# 显示失败的测试
if ($failedTests -gt 0) {
    Write-Host "失败的测试:" -ForegroundColor Red
    $testResults | Where-Object { -not $_.Passed } | Format-Table -AutoSize TestName, Message
}

# 保存测试报告
$reportPath = "D:\校园失物招领系统\demo\test\reports\day19-full-test-report.md"
$reportContent = @"
# 第四阶段完整流程测试报告

## 测试概况
- **测试日期**: $(Get-Date -Format "yyyy-MM-dd HH:mm:ss")
- **测试范围**: 第四阶段 - 认领流程模块（第 15-19 天）
- **总耗时**: $($duration.Minutes)分$($duration.Seconds)秒

## 测试结果统计
| 项目 | 数量 |
|------|------|
| 测试总数 | $totalTests |
| 通过 | $passedTests |
| 失败 | $failedTests |
| 成功率 | $successRate% |

## 详细测试结果
"@

foreach ($result in $testResults) {
    $icon = if ($result.Passed) { "✅" } else { "❌" }
    $reportContent += "`n- $icon **$($result.TestName)**: $($result.Message) ($($result.Time))"
}

$reportContent += "`n`n---`n**报告生成时间**: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')`n"

$reportContent | Out-File -FilePath $reportPath -Encoding utf8
Write-Host "`n📄 测试报告已保存至：$reportPath" -ForegroundColor Cyan

Write-Host "`n========================================" -ForegroundColor Cyan
Write-Host " 第四阶段测试完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
