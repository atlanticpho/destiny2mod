param([Parameter(Mandatory=$true)][string]$ModsDirectory)
$ErrorActionPreference = 'Stop'
$projectDirectory = Split-Path $PSScriptRoot -Parent
$modsDirectoryResolved = (Resolve-Path -LiteralPath $ModsDirectory).Path
$manifest = Get-Content -LiteralPath (Join-Path $projectDirectory 'docs/menu/backpack-versions-2026-10-01.json') -Raw | ConvertFrom-Json
$outputDirectory = Join-Path $projectDirectory 'build/backpack-compat'
New-Item -ItemType Directory -Path $outputDirectory -Force | Out-Null
foreach ($entry in $manifest) {
    $candidates = @(Get-ChildItem -LiteralPath $modsDirectoryResolved -File -Filter '*.jar' | Where-Object { $_.Name.EndsWith($entry.file) })
    if ($candidates.Count -ne 1) { throw "Expected exactly one installed JAR ending in $($entry.file)." }
    $candidate = $candidates[0]
    if ((Get-FileHash -LiteralPath $candidate.FullName -Algorithm SHA256).Hash.ToLowerInvariant() -ne $entry.sha256) {
        throw "Unverified file/version: $($candidate.Name). Review the compatibility manifest before testing another build."
    }
    Copy-Item -LiteralPath $candidate.FullName -Destination (Join-Path $outputDirectory $entry.file)
    Write-Output "Prepared $($entry.file)"
}
