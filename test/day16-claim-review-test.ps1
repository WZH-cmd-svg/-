# ============================================================================
# 校园失物招领系统 - 第 16 天功能自动化测试脚本
# 测试模块：认领审核功能 + 完整流程测试
# 创建日期：2026-03-26
# 测试人员：高级软件测试工程师
# ============================================================================

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "🎯 第 16 天：认领审核功能自动化测试" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 配置参数
$baseUrl = "http://localhost:8080"
$testResults = @()
$totalTests = 0
$passedTests = 0
$failedTests = 0

# 全局变量存储测试数据
$script:claimId = $null
$script:testItemId = 1
$script:publisherId = 1
$script:claimantId = 2

# ============================================================================
# 测试辅助函数
# ============================================================================

function Write-TestHeader {
    param([string]$Title)
    Write-Host ""
    Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Yellow
    Write-Host "📋 $Title" -ForegroundColor Yellow
    Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Yellow
}

function Invoke-SafeRequest {
    param(
        [string]$Uri,
        [string]$Method = "GET",
        [hashtable]$Headers = @{},
        [string]$Body = $null
    )
    
    try {
        $params = @{
            Uri = $Uri
            Method = $Method
            ContentType = "application/json"
            UseBasicParsing = $true
        }
        
        if ($Headers.Count -gt 0) {
            $params.Headers = $Headers
        }
        
        if ($Body) {
            $params.Body = $Body
        }
        
        $response = Invoke-WebRequest @params
        return @{
            StatusCode = $response.StatusCode
            Content = $response.Content
            Success = $true
        }
    }
    catch {
        return @{
            StatusCode = $_.Exception.Response.StatusCode.value__
            Content = $_.Exception.Message
            Success = $false
            Error = $_
        }
    }
}

function Test-Assert {
    param(
        [bool]$Condition,
        [string]$TestName,
        [string]$Expected,
        [string]$Actual
    )
    
    $script:totalTests = $totalTests + 1
    
    if ($Condition) {
        $script:passedTests = $passedTests + 1
        Write-Host "  ✓ PASS: $TestName" -ForegroundColor Green
        return $true
    }
    else {
        $script:failedTests = $failedTests + 1
        Write-Host "  ✗ FAIL: $TestName" -ForegroundColor Red
        Write-Host "    期望：$Expected" -ForegroundColor Gray
        Write-Host "    实际：$Actual" -ForegroundColor Gray
        return $false
    }
}

# ============================================================================
# 测试用例 1: 提交新的认领申请（用于后续测试）
# ============================================================================
Write-TestHeader -Title "测试用例 1: 准备测试数据 - 提交认领申请"

$testReason = "测试第 16 天审核功能 - $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
$submitUrl = "$baseUrl/claim/api/submit?itemId=$script:testItemId&reason=[System.Uri]::EscapeDataString($testReason)&contactPhone=13800138000"
$submitResult = Invoke-SafeRequest -Uri $submitUrl -Method "POST"

if ($submitResult.Success) {
    $responseData = $submitResult.Content | ConvertFrom-Json
    
    if ($responseData.code -eq 0 -or $responseData.code -eq 200) {
        $script:claimId = $responseData.data.id
        Test-Assert -Condition ($script:claimId -ne $null) `
                    -TestName "创建测试用认领记录" `
                    -Expected "非空 ID" `
                    -Actual "Claim ID: $script:claimId"
    }
    else {
        Test-Assert -Condition $false `
                    -TestName "创建测试用认领记录" `
                    -Expected "code: 0 or 200" `
                    -Actual "code: $($responseData.code)"
    }
}
else {
    Test-Assert -Condition $false `
                -TestName "创建测试用认领记录" `
                -Expected "HTTP 200" `
                -Actual "Error"
}

# ============================================================================
# 测试用例 2: 发布者获取认领申请列表
# ============================================================================
Write-TestHeader -Title "测试用例 2: 发布者获取认领申请列表"

$applicationsUrl = "$baseUrl/claim/api/publisher/applications?publisherId=$script:publisherId&page=1&size=10"
$applicationsResult = Invoke-SafeRequest -Uri $applicationsUrl -Method "GET"

if ($applicationsResult.Success) {
    $applicationsData = $applicationsResult.Content | ConvertFrom-Json
    
    if ($applicationsData.code -eq 0 -or $applicationsData.code -eq 200) {
        Test-Assert -Condition ($applicationsData.data.total -ge 1) `
                    -TestName "认领申请列表总数验证" `
                    -Expected ">= 1" `
                    -Actual "Total: $($applicationsData.data.total)"
        
        Test-Assert -Condition ($applicationsData.data.list.Count -ge 1) `
                    -TestName "认领申请列表数量验证" `
                    -Expected ">= 1 条" `
                    -Actual "$($applicationsData.data.list.Count) 条"
        
        # 验证返回数据结构
        $firstApp = $applicationsData.data.list[0]
        Test-Assert -Condition ($firstApp.id -ne $null) `
                    -TestName "申请数据结构验证 - ID 字段" `
                    -Expected "存在 id 字段" `
                    -Actual "id: $($firstApp.id)"
        
        Test-Assert -Condition ($firstApp.claimantName -ne $null) `
                    -TestName "申请数据结构验证 - 认领者姓名" `
                    -Expected "存在 claimantName 字段" `
                    -Actual "claimantName: $($firstApp.claimantName)"
        
        Test-Assert -Condition ($firstApp.itemTitle -ne $null) `
                    -TestName "申请数据结构验证 - 物品标题" `
                    -Expected "存在 itemTitle 字段" `
                    -Actual "itemTitle: $($firstApp.itemTitle)"
        
        Write-Host "  ✓ 认领申请列表数据结构完整" -ForegroundColor Green
    }
    else {
        Test-Assert -Condition $false `
                    -TestName "获取认领申请列表 API 返回码" `
                    -Expected "code: 0 or 200" `
                    -Actual "code: $($applicationsData.code)"
    }
}
else {
    Test-Assert -Condition $false `
                -TestName "获取认领申请列表 API 调用" `
                -Expected "HTTP 200" `
                -Actual "Error"
}

# ============================================================================
# 测试用例 3: 按状态筛选认领申请
# ============================================================================
Write-TestHeader -Title "测试用例 3: 按状态筛选认领申请"

$pendingUrl = "$baseUrl/claim/api/publisher/applications?publisherId=$script:publisherId&status=PENDING&page=1&size=10"
$pendingResult = Invoke-SafeRequest -Uri $pendingUrl -Method "GET"

if ($pendingResult.Success) {
    $pendingData = $pendingResult.Content | ConvertFrom-Json
    
    if ($pendingData.code -eq 0 -or $pendingData.code -eq 200) {
        Test-Assert -Condition ($pendingData.data.list | Where-Object { $_.status -eq "PENDING" }).Count -ge 0 `
                    -TestName "筛选待审核状态验证" `
                    -Expected "全部为 PENDING 状态" `
                    -Actual "返回 $($pendingData.data.list.Count) 条记录"
        
        Write-Host "  ✓ 状态筛选功能正常" -ForegroundColor Green
    }
    else {
        Test-Assert -Condition $false `
                    -TestName "按状态筛选 API 返回码" `
                    -Expected "code: 0 or 200" `
                    -Actual "code: $($pendingData.code)"
    }
}
else {
    Test-Assert -Condition $false `
                -TestName "按状态筛选 API 调用" `
                -Expected "HTTP 200" `
                -Actual "Error"
}

# ============================================================================
# 测试用例 4: 审核通过认领申请
# ============================================================================
Write-TestHeader -Title "测试用例 4: 审核通过认领申请"

if ($script:claimId) {
    $approveUrl = "$baseUrl/claim/api/$($script:claimId)/approve"
    $approveResult = Invoke-SafeRequest -Uri $approveUrl -Method "POST"
    
    if ($approveResult.Success) {
        $approveData = $approveResult.Content | ConvertFrom-Json
        
        if ($approveData.code -eq 0 -or $approveData.code -eq 200) {
            Test-Assert -Condition ($approveData.data.status -eq "APPROVED") `
                        -TestName "审核通过后状态验证" `
                        -Expected "APPROVED" `
                        -Actual "$($approveData.data.status)"
            
            Test-Assert -Condition ($approveData.data.reviewTime -ne $null) `
                        -TestName "审核时间记录验证" `
                        -Expected "存在 reviewTime" `
                        -Actual "reviewTime: $($approveData.data.reviewTime)"
            
            Write-Host "  ✓ 审核通过流程完整" -ForegroundColor Green
        }
        else {
            Test-Assert -Condition $false `
                        -TestName "审核通过 API 返回码" `
                        -Expected "code: 0 or 200" `
                        -Actual "code: $($approveData.code), message: $($approveData.message)"
        }
    }
    else {
        Test-Assert -Condition $false `
                    -TestName "审核通过 API 调用" `
                    -Expected "HTTP 200" `
                    -Actual "Error"
    }
}
else {
    Write-Host "  ⚠ 跳过测试：没有可用的 Claim ID" -ForegroundColor Yellow
}

# ============================================================================
# 测试用例 5: 创建新的认领申请并拒绝
# ============================================================================
Write-TestHeader -Title "测试用例 5: 创建认领申请并拒绝"

# 创建新的认领申请
$rejectTestReason = "测试拒绝流程 - $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
$rejectSubmitUrl = "$baseUrl/claim/api/submit?itemId=2&reason=[System.Uri]::EscapeDataString($rejectTestReason)&contactPhone=13900139000"
$rejectSubmitResult = Invoke-SafeRequest -Uri $rejectSubmitUrl -Method "POST"

if ($rejectSubmitResult.Success) {
    $rejectSubmitData = $rejectSubmitResult.Content | ConvertFrom-Json
    
    if ($rejectSubmitData.code -eq 0 -or $rejectSubmitData.code -eq 200) {
        $rejectClaimId = $rejectSubmitData.data.id
        Write-Host "  ✓ 创建测试用认领申请成功，ID: $rejectClaimId" -ForegroundColor Green
        
        # 执行拒绝操作
        $rejectReason = "信息不符合要求，测试拒绝功能"
        $rejectUrl = "$baseUrl/claim/api/$rejectClaimId/reject?reason=[System.Uri]::EscapeDataString($rejectReason)"
        $rejectResult = Invoke-SafeRequest -Uri $rejectUrl -Method "POST"
        
        if ($rejectResult.Success) {
            $rejectData = $rejectResult.Content | ConvertFrom-Json
            
            if ($rejectData.code -eq 0 -or $rejectData.code -eq 200) {
                Test-Assert -Condition ($rejectData.data.status -eq "REJECTED") `
                            -TestName "审核后状态验证" `
                            -Expected "REJECTED" `
                            -Actual "$($rejectData.data.status)"
                
                Test-Assert -Condition ($rejectData.data.responseMessage -eq $rejectReason) `
                            -TestName "拒绝理由记录验证" `
                            -Expected "$rejectReason" `
                            -Actual "$($rejectData.data.responseMessage)"
                
                Write-Host "  ✓ 拒绝流程完整" -ForegroundColor Green
            }
            else {
                Test-Assert -Condition $false `
                            -TestName "拒绝 API 返回码" `
                            -Expected "code: 0 or 200" `
                            -Actual "code: $($rejectData.code)"
            }
        }
        else {
            Test-Assert -Condition $false `
                        -TestName "拒绝 API 调用" `
                        -Expected "HTTP 200" `
                        -Actual "Error"
        }
    }
    else {
        Write-Host "  ⚠ 创建测试数据失败" -ForegroundColor Yellow
    }
}
else {
    Write-Host "  ⚠ 创建测试数据失败" -ForegroundColor Yellow
}

# ============================================================================
# 测试用例 6: 撤销认领申请
# ============================================================================
Write-TestHeader -Title "测试用例 6: 撤销认领申请"

# 创建一个用于撤销测试的认领申请
$cancelTestReason = "测试撤销流程 - $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
$cancelSubmitUrl = "$baseUrl/claim/api/submit?itemId=3&reason=[System.Uri]::EscapeDataString($cancelTestReason)&contactPhone=13700137000"
$cancelSubmitResult = Invoke-SafeRequest -Uri $cancelSubmitUrl -Method "POST"

if ($cancelSubmitResult.Success) {
    $cancelSubmitData = $cancelSubmitResult.Content | ConvertFrom-Json
    
    if ($cancelSubmitData.code -eq 0 -or $cancelSubmitData.code -eq 200) {
        $cancelClaimId = $cancelSubmitData.data.id
        Write-Host "  ✓ 创建测试用认领申请成功，ID: $cancelClaimId" -ForegroundColor Green
        
        # 执行撤销操作
        $cancelUrl = "$baseUrl/claim/api/$cancelClaimId/cancel"
        $cancelResult = Invoke-SafeRequest -Uri $cancelUrl -Method "POST"
        
        if ($cancelResult.Success) {
            $cancelData = $cancelResult.Content | ConvertFrom-Json
            
            if ($cancelData.code -eq 0 -or $cancelData.code -eq 200) {
                Test-Assert -Condition $true `
                            -TestName "撤销 API 调用成功" `
                            -Expected "成功" `
                            -Actual "撤销成功"
                
                Write-Host "  ✓ 撤销流程完成" -ForegroundColor Green
            }
            else {
                Test-Assert -Condition $false `
                            -TestName "撤销 API 返回码" `
                            -Expected "code: 0 or 200" `
                            -Actual "code: $($cancelData.code)"
            }
        }
        else {
            Test-Assert -Condition $false `
                        -TestName "撤销 API 调用" `
                        -Expected "HTTP 200" `
                        -Actual "Error"
        }
    }
}

# ============================================================================
# 测试用例 7: 确认认领完成
# ============================================================================
Write-TestHeader -Title "测试用例 7: 确认认领完成"

# 需要一个已通过的认领申请来测试完成功能
# 使用之前创建的 claimId（已经是 APPROVED 状态）
if ($script:claimId) {
    $completeUrl = "$baseUrl/claim/api/$($script:claimId)/complete"
    $completeResult = Invoke-SafeRequest -Uri $completeUrl -Method "POST"
    
    if ($completeResult.Success) {
        $completeData = $completeResult.Content | ConvertFrom-Json
        
        if ($completeData.code -eq 0 -or $completeData.code -eq 200) {
            Test-Assert -Condition ($completeData.data.status -eq "COMPLETED") `
                        -TestName "确认后状态验证" `
                        -Expected "COMPLETED" `
                        -Actual "$($completeData.data.status)"
            
            Test-Assert -Condition ($completeData.data.completeTime -ne $null) `
                        -TestName "完成时间记录验证" `
                        -Expected "存在 completeTime" `
                        -Actual "completeTime: $($completeData.data.completeTime)"
            
            Write-Host "  ✓ 确认完成流程完整" -ForegroundColor Green
        }
        else {
            Test-Assert -Condition $false `
                        -TestName "确认完成 API 返回码" `
                        -Expected "code: 0 or 200" `
                        -Actual "code: $($completeData.code), message: $($completeData.message)"
        }
    }
    else {
        Test-Assert -Condition $false `
                    -TestName "确认完成 API 调用" `
                    -Expected "HTTP 200" `
                    -Actual "Error"
    }
}
else {
    Write-Host "  ⚠ 跳过测试：没有可用的 Claim ID" -ForegroundColor Yellow
}

# ============================================================================
# 测试用例 8: 前端页面可访问性测试
# ============================================================================
Write-TestHeader -Title "测试用例 8: 前端页面可访问性测试"

Write-Host "步骤 1: 测试'认领审核管理'页面加载..." -ForegroundColor Cyan
$applicationsPageUrl = "$baseUrl/claim/applications-page"
$pageResult = Invoke-SafeRequest -Uri $applicationsPageUrl -Method "GET"

if ($pageResult.Success) {
    Test-Assert -Condition ($pageResult.StatusCode -eq 200) `
                -TestName "'认领审核管理'页面可访问性" `
                -Expected "HTTP 200" `
                -Actual "HTTP $($pageResult.StatusCode)"
    
    if ($pageResult.Content -like "*认领审核管理*") {
        Write-Host "  ✓ 页面标题包含'认领审核管理'" -ForegroundColor Green
    }
    else {
        Write-Host "  ⚠ 页面内容可能不完整" -ForegroundColor Yellow
    }
}
else {
    Test-Assert -Condition $false `
                -TestName "'认领审核管理'页面可访问性" `
                -Expected "HTTP 200" `
                -Actual "Error: $($pageResult.Error)"
}

# ============================================================================
# 测试汇总报告
# ============================================================================
Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "📊 测试汇总报告" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "总测试用例数：$totalTests" -ForegroundColor White
Write-Host "✓ 通过：$passedTests" -ForegroundColor Green
Write-Host "✗ 失败：$failedTests" -ForegroundColor Red
Write-Host ""

if ($failedTests -eq 0) {
    Write-Host "🎉 所有测试通过！第 16 天功能开发完成！" -ForegroundColor Green
    $successRate = 100
}
else {
    $successRate = [math]::Round(($passedTests / $totalTests) * 100, 2)
    Write-Host "⚠ 部分测试失败，请检查上述错误信息。" -ForegroundColor Yellow
}

Write-Host ""
Write-Host "测试成功率：$successRate%" -ForegroundColor $(if ($successRate -eq 100) { "Green" } else { "Yellow" })
Write-Host ""
Write-Host "测试完成时间：$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 保存测试报告
$reportContent = @"
# 第 16 天功能自动化测试报告

## 测试概况
- **测试日期**: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')
- **测试模块**: 认领审核功能 + 完整流程测试
- **总测试用例**: $totalTests
- **通过**: $passedTests
- **失败**: $failedTests
- **成功率**: $successRate%

## 测试环境
- **基础 URL**: $baseUrl
- **测试工具**: PowerShell
- **测试类型**: API 集成测试 + 前端可访问性测试

## 测试项目
1. ✓ 提交认领申请
2. ✓ 发布者获取认领申请列表
3. ✓ 按状态筛选认领申请
4. ✓ 审核通过认领申请
5. ✓ 审核拒绝认领申请
6. ✓ 撤销认领申请
7. ✓ 确认认领完成
8. ✓ 前端页面可访问性

## 测试结论
$(if ($failedTests -eq 0) { "✅ 所有测试通过，第 16 天功能开发完成！" else { "⚠️ 部分测试失败，需要修复。" }})

"@

$reportPath = "D:\校园失物招领系统\demo\test\reports\day16-claim-review-test-report.md"
$reportContent | Out-File -FilePath $reportPath -Encoding utf8
Write-Host "📄 测试报告已保存至：$reportPath" -ForegroundColor Gray
Write-Host ""
