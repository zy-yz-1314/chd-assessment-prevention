# JDK 17 安装和配置脚本
# 使用方法：以管理员身份运行 PowerShell，然后执行：.\setup-java17.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "JDK 17 安装和配置助手" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查是否已安装 JDK 17
$jdk17Paths = @(
    "C:\Program Files\Java\jdk-17*",
    "C:\Program Files\Eclipse Adoptium\jdk-17*",
    "C:\Program Files\Microsoft\jdk-17*"
)

$jdk17Found = $null
foreach ($path in $jdk17Paths) {
    $found = Get-ChildItem $path -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($found) {
        $jdk17Found = $found.FullName
        break
    }
}

if ($jdk17Found) {
    Write-Host "✓ 找到已安装的 JDK 17: $jdk17Found" -ForegroundColor Green
    $jdkPath = $jdk17Found
} else {
    Write-Host "✗ 未找到 JDK 17" -ForegroundColor Red
    Write-Host ""
    Write-Host "请选择安装方式：" -ForegroundColor Yellow
    Write-Host "1. 手动下载安装（推荐）" -ForegroundColor Yellow
    Write-Host "   - 访问: https://adoptium.net/temurin/releases/?version=17" -ForegroundColor Cyan
    Write-Host "   - 下载 Windows x64 JDK 17" -ForegroundColor Cyan
    Write-Host "   - 安装到默认位置: C:\Program Files\Eclipse Adoptium\jdk-17.x.x.x-hotspot" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "2. 使用 Chocolatey 安装（需要管理员权限）" -ForegroundColor Yellow
    Write-Host "   choco install temurin17 -y" -ForegroundColor Cyan
    Write-Host ""
    Write-Host "3. 使用 winget 安装" -ForegroundColor Yellow
    Write-Host "   winget install EclipseAdoptium.Temurin.17.JDK" -ForegroundColor Cyan
    Write-Host ""
    
    $choice = Read-Host "是否已安装 JDK 17？(y/n)"
    if ($choice -eq 'y' -or $choice -eq 'Y') {
        $customPath = Read-Host "请输入 JDK 17 的安装路径（例如: C:\Program Files\Eclipse Adoptium\jdk-17.0.10+7-hotspot）"
        if (Test-Path $customPath) {
            $jdkPath = $customPath
        } else {
            Write-Host "路径不存在，请重新运行脚本" -ForegroundColor Red
            exit 1
        }
    } else {
        Write-Host "请先安装 JDK 17，然后重新运行此脚本" -ForegroundColor Yellow
        exit 0
    }
}

# 设置 JAVA_HOME
Write-Host ""
Write-Host "正在配置环境变量..." -ForegroundColor Yellow

# 设置用户级 JAVA_HOME
[Environment]::SetEnvironmentVariable("JAVA_HOME", $jdkPath, "User")
$env:JAVA_HOME = $jdkPath

# 更新 PATH
$javaBin = Join-Path $jdkPath "bin"
$currentPath = [Environment]::GetEnvironmentVariable("Path", "User")
if ($currentPath -notlike "*$javaBin*") {
    [Environment]::SetEnvironmentVariable("Path", "$currentPath;$javaBin", "User")
    $env:Path = "$env:Path;$javaBin"
}

Write-Host "✓ JAVA_HOME 已设置为: $jdkPath" -ForegroundColor Green
Write-Host "✓ PATH 已更新" -ForegroundColor Green

# 验证配置
Write-Host ""
Write-Host "验证 Java 版本..." -ForegroundColor Yellow
$javaVersion = & "$javaBin\java.exe" -version 2>&1 | Select-Object -First 1
Write-Host "当前 Java 版本: $javaVersion" -ForegroundColor Cyan

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "配置完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "注意：请关闭并重新打开 PowerShell 窗口，使环境变量生效" -ForegroundColor Yellow
Write-Host "然后运行: mvn clean compile" -ForegroundColor Yellow

