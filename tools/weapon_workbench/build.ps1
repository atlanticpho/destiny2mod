param([Parameter(Mandatory=$true)][string]$Repo)
$ErrorActionPreference='Stop'
Set-Location -LiteralPath $Repo
& (Join-Path $Repo 'scripts/build-windows.ps1') -Tasks @('runMountaintopGameTest','-PgameTests','build')
exit $LASTEXITCODE
