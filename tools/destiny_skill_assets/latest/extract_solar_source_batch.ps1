param(
 [Parameter(Mandatory=$true)][string]$OutputDirectory,
 [string]$SourceLock=(Join-Path $PSScriptRoot '../../../art/abilities/d2_skills_245048_20261010/source_lock_extended.json'),
 [string]$Python='C:/Users/Administrator/AppData/Local/Programs/Python/Python312/python.exe'
)
# One bounded batch, three fixed stages: owned declarations -> direct
# program/raster-material bytes -> those raster materials' original inputs.
# Each extraction stage independently checks the SAME current source lock.
# No links/findrefs/global package walk or recursive dependency search is used.
$ErrorActionPreference='Stop'
$out=[IO.Path]::GetFullPath($OutputDirectory)
$inventory=Join-Path $out 'owned_inventory.json'
$owners=Get-Content -LiteralPath $inventory -Raw|ConvertFrom-Json
if($owners.skills.Count -ne 2 -or $owners.unique_particles.Count -ne 26 -or
   @($owners.skills|Where-Object {$_.inventory_hash -notin @(2747500761,2747500760)}).Count){throw 'Unexpected bounded solar source scope'}
$batch=Join-Path $out 'extraction_batch_run1'
if(Test-Path -LiteralPath $batch){throw 'Batch evidence already exists; do not overwrite or automatically rerun'}
$null=New-Item -ItemType Directory -Path $batch
$wrapper=Join-Path $PSScriptRoot 'extract_locked_skill_effects.ps1'
$audit=Join-Path $PSScriptRoot 'audit_solar_source_layers.py'
$shell=(Get-Command pwsh -ErrorAction Stop).Source
$started=[DateTime]::UtcNow.ToString('o')
$success=$false
Start-Transcript -LiteralPath (Join-Path $batch 'batch.log')|Out-Null
try {
 $particles=Join-Path $batch 'particles'
 & $shell -NoProfile -File $wrapper -Action tags -TagList (Join-Path $out 'particle_tags.txt') -OutputDirectory $particles -SourceLock $SourceLock
 if($LASTEXITCODE -ne 0){throw 'Owned particle declaration extraction failed'}
 & $Python -X utf8 -B $audit derive --out $out --particles $particles
 if($LASTEXITCODE -ne 0){throw 'Direct particle input plan failed'}
 $dependencies=Join-Path $batch 'direct_inputs'
 & $shell -NoProfile -File $wrapper -Action tags -TagList (Join-Path $out 'program_material_tags.txt') -OutputDirectory $dependencies -SourceLock $SourceLock
 if($LASTEXITCODE -ne 0){throw 'Direct particle inputs extraction failed'}
 $materials=Join-Path $batch 'raster_materials'
 & $shell -NoProfile -File $wrapper -Action materials -TagList (Join-Path $out 'material_tags.txt') -OutputDirectory $materials -SourceLock $SourceLock
 if($LASTEXITCODE -ne 0){throw 'Raster material source export failed'}
 & $Python -X utf8 -B $audit inspect --out $out --dependencies $dependencies --materials $materials
 if($LASTEXITCODE -ne 0){throw 'Offline source input inspection failed'}
 $success=$true
} finally {
 @{schema=1;started_utc=$started;finished_utc=[DateTime]::UtcNow.ToString('o');success=$success;
   fixed_scope_inventories=@(2747500761,2747500760);fixed_scope_entities=@('80C2FAAB','80C2F2E9');
   owned_particle_count=26;dependency_policy='particle program@0 + raster material@24 only';
   bounded_batch_count=1;production_modified=$false;runtime_ready=$false;
   source_lock_sha256=(Get-FileHash -LiteralPath $SourceLock -Algorithm SHA256).Hash.ToLowerInvariant();
   owned_inventory_sha256=(Get-FileHash -LiteralPath $inventory -Algorithm SHA256).Hash.ToLowerInvariant();
   batch_tool_sha256=(Get-FileHash -LiteralPath $PSCommandPath -Algorithm SHA256).Hash.ToLowerInvariant()
 }|ConvertTo-Json -Depth 5|Set-Content -LiteralPath (Join-Path $batch 'batch_receipt.json') -Encoding utf8
 Stop-Transcript|Out-Null
}
