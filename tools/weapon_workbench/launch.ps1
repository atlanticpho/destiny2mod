param([int]$Port=8774,[switch]$NoBrowser)
$ErrorActionPreference='Stop'
$repo=Split-Path (Split-Path $PSScriptRoot -Parent) -Parent
$python=Join-Path $env:USERPROFILE '.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe'
if(!(Test-Path -LiteralPath $python)){$python=(Get-Command python).Source}
Set-Location -LiteralPath $repo
$url="http://127.0.0.1:$Port"
$running=$null
try {$running=Invoke-RestMethod "$url/api/health" -TimeoutSec 2} catch {}
if($running){
 if($running.repo -ne $repo){throw "端口 $Port 被另一个项目占用，请使用 -Port 指定其它端口。"}
 Write-Host "工作台已运行：$url"
 if(!$NoBrowser){Start-Process $url}
 exit 0
}
Write-Host "武器工作台：http://127.0.0.1:$Port  （关闭此进程停止服务）"
if(!$NoBrowser){Start-Process $url}
& $python -m tools.weapon_workbench.server --port $Port
