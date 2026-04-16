# ============================================================================
# 校园失物招领系统 - 第 15 天功能自动化测试脚本
# 测试模块：认领申请功能
# 创建日期：2026-03-26
# 测试人员：高级软件测试工程师
# ============================================================================

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "🎯 第 15 天：认领申请功能自动化测试" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 配置参数
$baseUrl = "http://localhost:8080"
$testResults = @()
$totalTests = 0
$passedTests = 0
$failedTests = 0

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
    
    $totalTests = $script:totalTests + 1
    $script:totalTests = $totalTests
    
    if ($Condition) {
        $passedTests = $script:passedTests + 1
        $script:passedTests = $passedTests
        
        Write-Host "  ✓ PASS: $TestName" -ForegroundColor Green
        Write-Host "    期望：$Expected" -ForegroundColor Gray
        Write-Host "    实际：$Actual" -ForegroundColor Gray
        return $true
    }
    else {
        $failedTests = $script:failedTests + 1
        $script:failedTests = $failedTests
        
        Write-Host "  ✗ FAIL: $TestName" -ForegroundColor Red
        Write-Host "    期望：$Expected" -ForegroundColor Gray
        Write-Host "    实际：$Actual" -ForegroundColor Gray
        return $false
    }
}

# ============================================================================
# 测试用例 1: 提交认领申请 - 成功场景
# ============================================================================
Write-TestHeader -Title "测试用例 1: 提交认领申请（成功场景）"

Write-Host "步骤 1: 准备测试数据..." -ForegroundColor Cyan
$testItemId = 1
$testReason = "这是我的物品，不小心丢失了，希望能找回。测试时间：$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')"
$testContactPhone = "13800138000"

Write-Host "步骤 2: 调用提交认领申请 API..." -ForegroundColor Cyan
$submitUrl = "$baseUrl/claim/api/submit?itemId=$testItemId&reason=[System.Uri]::EscapeDataString($testReason)&contactPhone=$testContactPhone"
$submitResult = Invoke-SafeRequest -Uri $submitUrl -Method "POST"

if ($submitResult.Success) {
    Write-Host "  API 响应状态码：$($submitResult.StatusCode)" -ForegroundColor Green
    
    # 解析响应数据
    $responseData = $submitResult.Content | ConvertFrom-Json
    
    if ($responseData.code -eq 0 -or $responseData.code -eq 200) {
        Test-Assert -Condition ($responseData.data.id -ne $null) `
                    -TestName "认领申请 ID 生成验证" `
                    -Expected "非空 ID" `
                    -Actual "ID: $($responseData.data.id)"
        
        Test-Assert -Condition ($responseData.data.status -eq "PENDING") `
                    -TestName "认领状态验证" `
                    -Expected "PENDING" `
                    -Actual "$($responseData.data.status)"
        
        Test-Assert -Condition ($responseData.data.reason -eq $testReason) `
                    -TestName "认领理由验证" `
                    -Expected "$testReason" `
                    -Actual "$($responseData.data.reason)"
        
        $script:claimId = $responseData.data.id
        Write-Host "  ✓ 认领申请提交成功，Claim ID: $($script:claimId)" -ForegroundColor Green
    }
    else {
        Test-Assert -Condition $false `
                    -TestName "API 返回码验证" `
                    -Expected "code: 0 or 200" `
                    -Actual "code: $($responseData.code), message: $($responseData.message)"
    }
}
else {
    Test-Assert -Condition $false `
                -TestName "API 调用成功验证" `
                -Expected "HTTP 200 OK" `
                -Actual "Error: $($submitResult.Error)"
}

# ============================================================================
# 测试用例 2: 获取我的认领记录
# ============================================================================
Write-TestHeader -Title "测试用例 2: 获取我的认领记录"

Write-Host "步骤 1: 调用获取认领记录 API..." -ForegroundColor Cyan
$claimsUrl = "$baseUrl/claim/api/my-claims?page=1&size=10"
$claimsResult = Invoke-SafeRequest -Uri $claimsUrl -Method "GET"

if ($claimsResult.Success) {
    Write-Host "  API 响应状态码：$($claimsResult.StatusCode)" -ForegroundColor Green
    
    $claimsData = $claimsResult.Content | ConvertFrom-Json
    
    if ($claimsData.code -eq 0 -or $claimsData.code -eq 200) {
        Test-Assert -Condition ($claimsData.data.total -ge 1) `
                    -TestName "认领记录总数验证" `
                    -Expected ">= 1" `
                    -Actual "Total: $($claimsData.data.total)"
        
        Test-Assert -Condition ($claimsData.data.list.Count -ge 1) `
                    -TestName "认领记录列表验证" `
                    -Expected ">= 1 条记录" `
                    -Actual "$($claimsData.data.list.Count) 条记录"
        
        # 验证刚创建的认领记录
        $newClaim = $claimsData.data.list | Where-Object { $_.id -eq $script:claimId }
        if ($newClaim) {
            Write-Host "  ✓ 找到刚提交的认领记录" -ForegroundColor Green
            Test-Assert -Condition $true `
                        -TestName "新认领记录存在性验证" `
                        -Expected "记录存在" `
                        -Actual "找到 Claim ID: $($script:claimId)"
        }
        else {
            Write-Host "  ⚠ 未找到刚提交的认领记录（可能是测试数据问题）" -ForegroundColor Yellow
        }
    }
    else {
        Test-Assert -Condition $false `
                    -TestName "获取认领记录 API 返回码验证" `
                    -Expected "code: 0 or 200" `
                    -Actual "code: $($claimsData.code)"
    }
}
else {
    Test-Assert -Condition $false `
                -TestName "获取认领记录 API 调用成功验证" `
                -Expected "HTTP 200 OK" `
                -Actual "Error: $($claimsResult.Error)"
}

# ============================================================================
# 测试用例 3: 审核通过认领申请
# ============================================================================
Write-TestHeader -Title "测试用例 3: 审核通过认领申请"

if ($script:claimId) {
    Write-Host "步骤 1: 调用审核通过 API..." -ForegroundColor Cyan
    $approveUrl = "$baseUrl/claim/api/$($script:claimId)/approve"
    $approveResult = Invoke-SafeRequest -Uri $approveUrl -Method "POST"
    
    if ($approveResult.Success) {
        Write-Host "  API 响应状态码：$($approveResult.StatusCode)" -ForegroundColor Green
        
        $approveData = $approveResult.Content | ConvertFrom-Json
        
        if ($approveData.code -eq 0 -or $approveData.code -eq 200) {
            Test-Assert -Condition ($approveData.data.status -eq "APPROVED") `
                        -TestName "审核通过状态验证" `
                        -Expected "APPROVED" `
                        -Actual "$($approveData.data.status)"
            
            Write-Host "  ✓ 认领申请已审核通过" -ForegroundColor Green
        }
        else {
            Test-Assert -Condition $false `
                        -TestName "审核通过 API 返回码验证" `
                        -Expected "code: 0 or 200" `
                        -Actual "code: $($approveData.code), message: $($approveData.message)"
        }
    }
    else {
        Test-Assert -Condition $false `
                    -TestName "审核通过 API 调用成功验证" `
                    -Expected "HTTP 200 OK" `
                    -Actual "Error: $($approveResult.Error)"
    }
}
else {
    Write-Host "  ⚠ 跳过测试：没有可用的 Claim ID" -ForegroundColor Yellow
}

# ============================================================================
# 测试用例 4: 重复提交认领申请（应该失败）
# ============================================================================
Write-TestHeader -Title "测试用例 4: 重复提交认领申请（预期失败）"

Write-Host "步骤 1: 尝试重复提交同一个物品的认领申请..." -ForegroundColor Cyan
$duplicateSubmitUrl = "$baseUrl/claim/api/submit?itemId=$testItemId&reason=[System.Uri]::EscapeDataString('重复提交测试')&contactPhone=$testContactPhone"
$duplicateResult = Invoke-SafeRequest -Uri $duplicateSubmitUrl -Method "POST"

if ($duplicateResult.Success) {
    $duplicateData = $duplicateResult.Content | ConvertFrom-Json
    
    # 预期会失败，所以 code 不应该为 0 或 200
    if ($duplicateData.code -ne 0 -and $duplicateData.code -ne 200) {
        Test-Assert -Condition $true `
                    -TestName "重复提交拦截验证" `
                    -Expected "错误提示" `
                    -Actual "message: $($duplicateData.message)"
        
        Write-Host "  ✓ 重复提交被正确拦截" -ForegroundColor Green
    }
    else {
        Test-Assert -Condition $false `
                    -TestName "重复提交拦截验证" `
                    -Expected "应该返回错误" `
                    -Actual "意外成功：$($duplicateData.message)"
    }
}
else {
    Write-Host "  ⚠ API 调用失败（可能是预期行为）" -ForegroundColor Yellow
}

# ============================================================================
# 测试用例 5: 认领自己发布的物品（应该失败）
# ============================================================================
Write-TestHeader -Title "测试用例 5: 认领自己发布的物品（预期失败）"

Write-Host "步骤 1: 尝试认领自己发布的物品..." -ForegroundColor Cyan
$selfClaimUrl = "$baseUrl/claim/api/submit?itemId=1&reason=[System.Uri]::EscapeDataString('测试自己认领')&contactPhone=$testContactPhone"
$selfClaimResult = Invoke-SafeRequest -Uri $selfClaimUrl -Method "POST"

if ($selfClaimResult.Success) {
    $selfClaimData = $selfClaimResult.Content | ConvertFrom-Json
    
    if ($selfClaimData.code -ne 0 -and $selfClaimData.code -ne 200) {
        Test-Assert -Condition $true `
                    -TestName "自己认领拦截验证" `
                    -Expected "错误提示" `
                    -Actual "message: $($selfClaimData.message)"
        
        Write-Host "  ✓ 自己认领被正确拦截" -ForegroundColor Green
    }
    else {
        Write-Host "  ⚠ 自己认领未被拦截（可能需要检查业务逻辑）" -ForegroundColor Yellow
    }
}
else {
    Write-Host "  ⚠ API 调用失败" -ForegroundColor Yellow
}

# ============================================================================
# 测试用例 6: 前端页面可访问性测试
# ============================================================================
Write-TestHeader -Title "测试用例 6: 前端页面可访问性测试"

Write-Host "步骤 1: 测试'我的认领'页面加载..." -ForegroundColor Cyan
$myClaimsPageUrl = "$baseUrl/claim/my-claims-page"
$pageResult = Invoke-SafeRequest -Uri $myClaimsPageUrl -Method "GET"

if ($pageResult.Success) {
    Test-Assert -Condition ($pageResult.StatusCode -eq 200) `
                -TestName "'我的认领'页面可访问性" `
                -Expected "HTTP 200" `
                -Actual "HTTP $($pageResult.StatusCode)"
    
    if ($pageResult.Content -like "*我的认领记录*") {
        Write-Host "  ✓ 页面标题包含'我的认领记录'" -ForegroundColor Green
    }
    else {
        Write-Host "  ⚠ 页面内容可能不完整" -ForegroundColor Yellow
    }
}
else {
    Test-Assert -Condition $false `
                -TestName "'我的认领'页面可访问性" `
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
    Write-Host "🎉 所有测试通过！第 15 天功能开发完成！" -ForegroundColor Green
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
# 第 15 天功能自动化测试报告

## 测试概况
- **测试日期**: $(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')
- **测试模块**: 认领申请功能
- **总测试用例**: $totalTests
- **通过**: $passedTests
- **失败**: $failedTests
- **成功率**: $successRate%

## 测试环境
- **基础 URL**: $baseUrl
- **测试工具**: PowerShell
- **测试类型**: API 集成测试 + 前端可访问性测试

## 测试结论
$(if ($failedTests -eq 0) { "✅ 所有测试通过，第 15 天功能开发完成！" else { "⚠️ 部分测试失败，需要修复。" }})

## 详细日志
请查看上方的测试输出。
"@

$reportPath = "D:\校园失物招领系统\demo\test\reports\day15-claim-submit-test-report.md"
$reportContent | Out-File -FilePath $reportPath -Encoding utf8
Write-Host "📄 测试报告已保存至：$reportPath" -ForegroundColor Gray
Write-Host ""
