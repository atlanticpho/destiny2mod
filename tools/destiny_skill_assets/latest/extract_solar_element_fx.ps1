param(
 [Parameter(Mandatory=$true)][string]$OutputDirectory,
 [Parameter(Mandatory=$true)][string]$ScratchDirectory,
 [string]$Python='C:/Users/Administrator/AppData/Local/Programs/Python/Python312/python.exe',
 [string]$SourceLock=(Join-Path $PSScriptRoot '../../../art/abilities/d2_skills_245048_20261010/source_lock_extended.json')
)
# Replays the complete direct item-owned Solar source batch. The short scratch
# directory avoids DirectXTex/WIC long-path failures. It is kept as evidence.
# Neither source extraction nor this receipt admits a skill effect to runtime.
$ErrorActionPreference='Stop'
if($PSVersionTable.PSVersion.Major -lt 7){throw 'PowerShell 7 is required'}
$out=[IO.Path]::GetFullPath($OutputDirectory)
$scratch=[IO.Path]::GetFullPath($ScratchDirectory)
if((Test-Path -LiteralPath $out) -or (Test-Path -LiteralPath $scratch)){throw 'Both output and scratch must be fresh; existing evidence is never overwritten'}
if($scratch.Length -gt 90){throw 'Use a short scratch path for the original texture exporter'}
$null=New-Item -ItemType Directory -Path $scratch
$shell=Join-Path $PSHOME 'pwsh.exe'
$collector=Join-Path $PSScriptRoot 'collect_solar_owned_fx.py'
$extractor=Join-Path $PSScriptRoot 'extract_locked_skill_effects.ps1'
$computeExtractor=Join-Path $PSScriptRoot 'extract_skill_compute_batch.ps1'
$started=[DateTime]::UtcNow.ToString('o')
$phase='plan';$success=$false
function Collect([string]$Mode,[hashtable]$Options){
 $arguments=@('-X','utf8','-B',$collector,$Mode,'--out',$out)
 foreach($key in $Options.Keys){$arguments+=@('--'+$key,$Options[$key])}
 & $Python @arguments
 if($LASTEXITCODE -ne 0){throw "Solar source $Mode failed"}
}
function Extract([string]$Action,[string]$TagFile,[string]$Folder){
 & $shell -NoProfile -File $extractor -Action $Action -TagList $TagFile -OutputDirectory $Folder -SourceLock $SourceLock *> (Join-Path $scratch ($phase+'.log'))
 if($LASTEXITCODE -ne 0){throw "Locked $phase extraction failed; original log retained"}
}
try{
 Collect 'plan' @{}
 $phase='owners';$owners=Join-Path $scratch 'owners'
 Extract 'tags' (Join-Path $out 'owner_tags.txt') $owners
 $phase='inventory';Collect 'inventory' @{owners=$owners}
 $phase='particles';$particles=Join-Path $scratch 'particles'
 Extract 'tags' (Join-Path $out 'particle_tags.txt') $particles
 $phase='derive';Collect 'derive' @{particles=$particles}
 $phase='direct_inputs';$inputs=Join-Path $scratch 'direct_inputs'
 Extract 'tags' (Join-Path $out 'program_material_tags.txt') $inputs
 $phase='raster_materials';$materials=Join-Path $scratch 'raster_materials'
 Extract 'materials' (Join-Path $out 'raster_material_tags.txt') $materials
 $phase='compute_materials';$compute=Join-Path $scratch 'compute_materials'
 & $shell -NoProfile -File $computeExtractor -TagList (Join-Path $out 'compute_material_tags.txt') -OutputDirectory $compute -SourceLock $SourceLock *> (Join-Path $scratch ($phase+'.log'))
 if($LASTEXITCODE -ne 0){throw 'Locked Compute extraction failed; partial direct records retained'}
 $computeReceipt=Get-Content -LiteralPath (Join-Path $compute 'source_freeze_compute.json') -Raw|ConvertFrom-Json
 if($computeReceipt.failure_count -gt 0){throw 'Some direct Compute shaders remain unresolved; failures.json retained'}
 $phase='finished';$success=$true
}finally{
 if(!(Test-Path -LiteralPath $out)){$null=New-Item -ItemType Directory -Path $out}
 @{schema=1;started_utc=$started;finished_utc=[DateTime]::UtcNow.ToString('o');success=$success;last_phase=$phase;
  source_lock=[IO.Path]::GetFullPath($SourceLock);source_lock_sha256=(Get-FileHash -LiteralPath $SourceLock -Algorithm SHA256).Hash.ToLowerInvariant();
  collector_sha256=(Get-FileHash -LiteralPath $collector -Algorithm SHA256).Hash.ToLowerInvariant();
  batch_tool_sha256=(Get-FileHash -LiteralPath $PSCommandPath -Algorithm SHA256).Hash.ToLowerInvariant();
  scratch_directory=$scratch;output_directory=$out;production_modified=$false;runtime_admitted=$false;
  scope='Solar base inventory -> selected conditional wrapper declarations -> direct typed sequence components -> typed particle -> CPU/Compute/raster inputs';
  boundary='Configured ownership, not live phase/branch selection, view, emission count, or a complete effect'
 }|ConvertTo-Json -Depth 5|Set-Content -LiteralPath (Join-Path $out 'batch_receipt.json') -Encoding utf8
}
