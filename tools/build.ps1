param([string]$Task = "assembleDebug")

$ErrorActionPreference = "Continue"
$root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
. (Join-Path $root ".toolchain\env.ps1") | Out-Null

# 先打包 games-src 下的所有游戏为 assets/*.csgame
$games = Join-Path $root "games-src"
if (Test-Path $games) {
    Get-ChildItem $games -Directory | ForEach-Object {
        python (Join-Path $PSScriptRoot "pack-game.py") $_.Name
    }
}

Push-Location "S:\childhood-save"
try {
    & ".\gradlew.bat" ":app:$Task" --console=plain
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
