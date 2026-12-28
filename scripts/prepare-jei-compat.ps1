param([Parameter(Mandatory=$true)][string]$ModsDirectory)
$ErrorActionPreference='Stop'
$projectRoot=Split-Path $PSScriptRoot -Parent
$files=@(Get-ChildItem -LiteralPath $ModsDirectory -File | Where-Object Name -like '*jei-1.21.1-neoforge-19.38.0.367.jar')
if($files.Count -ne 1){throw 'Expected installed JEI 19.38.0.367 for Minecraft 1.21.1 NeoForge'}
$runtime=Join-Path $projectRoot 'build/jei-compat'
New-Item -ItemType Directory -Path $runtime -Force | Out-Null
Copy-Item -LiteralPath $files[0].FullName -Destination (Join-Path $runtime 'jei-1.21.1-neoforge-19.38.0.367.jar')
# Compile against only JEI's public API. The runtime mod is opt-in and never bundled.
Add-Type -AssemblyName System.IO.Compression.FileSystem
$source=[IO.Compression.ZipFile]::OpenRead($files[0].FullName)
$apiPath=Join-Path $projectRoot 'libs/jei-1.21.1-api-19.38.0.367.jar'
$stream=[IO.File]::Create($apiPath)
$api=[IO.Compression.ZipArchive]::new($stream,[IO.Compression.ZipArchiveMode]::Create)
try{foreach($entry in $source.Entries){if(($entry.FullName.StartsWith('mezz/jei/api/') -and $entry.FullName.EndsWith('.class')) -or $entry.FullName -match '(?i)(^|/)(license|copying)'){
    $copy=$api.CreateEntry($entry.FullName);$copy.LastWriteTime=[DateTimeOffset]::new(2026,1,1,0,0,0,[TimeSpan]::Zero)
    $inputStream=$entry.Open();$outputStream=$copy.Open();try{$inputStream.CopyTo($outputStream)}finally{$inputStream.Dispose();$outputStream.Dispose()}
}}}finally{$api.Dispose();$stream.Dispose();$source.Dispose()}
[ordered]@{version='19.38.0.367';source=$files[0].Name;runtime_sha256=(Get-FileHash -LiteralPath $files[0].FullName).Hash.ToLowerInvariant();api_sha256=(Get-FileHash -LiteralPath $apiPath).Hash.ToLowerInvariant();api_only=$true;bundled=$false}|ConvertTo-Json|Set-Content -LiteralPath (Join-Path $projectRoot 'docs/menu/jei-version-2026-10-01.json') -Encoding utf8
