# 快速安装 JDK 17 脚本
# 需要管理员权限

Write-Host "正在检查 winget..." -ForegroundColor Yellow

# 检查 winget 是否可用
if (Get-Command winget -ErrorAction SilentlyContinue) {
    Write-Host "✓ 找到 winget" -ForegroundColor Green
    Write-Host "正在安装 Eclipse Temurin JDK 17..." -ForegroundColor Yellow
    
    try {
        winget install EclipseAdoptium.Temurin.17.JDK --accept-package-agreements --accept-source-agreements
        Write-Host "✓ JDK 17 安装完成" -ForegroundColor Green
        Write-Host ""
        Write-Host "请运行 setup-java17.ps1 来配置环境变量" -ForegroundColor Yellow
    } catch {
        Write-Host "✗ 安装失败: $_" -ForegroundColor Red
        Write-Host ""
        Write-Host "请手动安装 JDK 17:" -ForegroundColor Yellow
        Write-Host "1. 访问: https://adoptium.net/temurin/releases/?version=17" -ForegroundColor Cyan
        Write-Host "2. 下载 Windows x64 JDK 17" -ForegroundColor Cyan
        Write-Host "3. 运行安装程序" -ForegroundColor Cyan
    }
} else {
    Write-Host "✗ 未找到 winget" -ForegroundColor Red
    Write-Host ""
    Write-Host "请手动安装 JDK 17:" -ForegroundColor Yellow
    Write-Host "1. 访问: https://adoptium.net/temurin/releases/?version=17" -ForegroundColor Cyan
    Write-Host "2. 下载 Windows x64 JDK 17" -ForegroundColor Cyan
    Write-Host "3. 运行安装程序" -ForegroundColor Cyan
    Write-Host "4. 然后运行 setup-java17.ps1 来配置环境变量" -ForegroundColor Cyan
}

