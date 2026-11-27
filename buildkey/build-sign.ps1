
# ==========================================
# Launcher - Auto Build & Sign
# AOSP Platform Test Key
# ==========================================

$ErrorActionPreference = "Stop"

# Auto configure Java from Android Studio
$JDK = "C:\Program Files\Android\Android Studio\jbr"

if (!(Test-Path "$JDK\bin\java.exe")) {
    throw "Không tìm thấy Java tại: $JDK"
}

$env:JAVA_HOME = $JDK
$env:Path = "$env:JAVA_HOME\bin;$env:Path"

Write-Host "Java version:" -ForegroundColor Cyan
java -version

# Android SDK
$SDK = "$env:LOCALAPPDATA\Android\Sdk"
$BUILD_TOOLS = "$SDK\build-tools\35.0.0"

$ZIPALIGN = "$BUILD_TOOLS\zipalign.exe"
$APKSIGNER = "$BUILD_TOOLS\apksigner.bat"

# Project paths
$PROJECT = Split-Path $PSScriptRoot -Parent
$APK = "$PROJECT\app\build\outputs\apk\debug\app-debug.apk"

# Key files
$KEY = "$PROJECT\buildkey\platform.pk8"
$CERT = "$PROJECT\buildkey\platform.x509.pem"
$DECODED_KEY = "$PROJECT\buildkey\platform-decoded.pk8"

# Output
$OUTPUT_DIR = "$PROJECT\app\build\outputs\apk\debug"
$ALIGNED = "$OUTPUT_DIR\app-aligned.apk"
$SIGNED = "$OUTPUT_DIR\Launcher34-platform.apk"

# Expected SHA-256
$EXPECTED_SHA256 = "c8a2e9bccf597c2fb6dc66bee293fc13f2fc47ec77bc6b2b0d52c11f51192ab8"

try {
    Write-Host "`n=== Launcher Build & Sign ===" -ForegroundColor Cyan

    # Check tools
    if (!(Test-Path $ZIPALIGN)) {
        throw "Không tìm thấy zipalign.exe"
    }

    if (!(Test-Path $APKSIGNER)) {
        throw "Không tìm thấy apksigner.bat"
    }

    if (!(Test-Path $APK)) {
        throw "Không tìm thấy app-debug.apk. Hãy Build APK trước."
    }

    if (!(Test-Path $KEY) -or !(Test-Path $CERT)) {
        throw "Không tìm thấy platform.pk8 hoặc platform.x509.pem"
    }

    # Decode PKCS#8 key if needed
    if (!(Test-Path $DECODED_KEY)) {
        Write-Host "`n[1/4] Decode platform key..."

        $raw = Get-Content $KEY -Raw
        $base64 = $raw -replace '\s', ''
        $bytes = [Convert]::FromBase64String($base64)

        [IO.File]::WriteAllBytes($DECODED_KEY, $bytes)
    }

    # Create output folder
    New-Item -ItemType Directory -Force -Path $OUTPUT_DIR | Out-Null

    # Zipalign
    Write-Host "`n[2/4] Zipalign..."

    & $ZIPALIGN -f -p 4 $APK $ALIGNED

    if ($LASTEXITCODE -ne 0) {
        throw "Zipalign thất bại"
    }

    # Sign
    Write-Host "`n[3/4] Sign APK..."

    & $APKSIGNER sign `
        --key $DECODED_KEY `
        --cert $CERT `
        --out $SIGNED `
        $ALIGNED

    if ($LASTEXITCODE -ne 0) {
        throw "Ký APK thất bại"
    }

    # Verify
    Write-Host "`n[4/4] Verify signature..." -ForegroundColor Cyan

$VERIFY = & $APKSIGNER verify --verbose --print-certs $OUTPUT_APK 2>&1
$VERIFY_EXIT = $LASTEXITCODE

$VERIFY | ForEach-Object {
    Write-Host $_
}

if ($VERIFY_EXIT -ne 0) {
    throw "Xac minh chu ky APK that bai!"
}

if ($VERIFY -notmatch "Verifies") {
    throw "Khong tim thay ket qua Verifies!"
}

Write-Host "`nBUILD & SIGN THANH CONG!" -ForegroundColor Green
Write-Host "APK: $OUTPUT_APK" -ForegroundColor Green
}
catch {
    Write-Host "`nERROR: $_" -ForegroundColor Red
    exit 1
}
