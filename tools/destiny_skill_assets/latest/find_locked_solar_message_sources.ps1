param(
 [Parameter(Mandatory=$true)][string]$OutputDirectory,
 [string]$PackagePattern='sr_sandbox|sr_globals',
 [string[]]$SourceValues=@('61F76DE3','7C8F92B8','8080B789','80C2FF3C'),
 [string]$SourceLock=(Join-Path $PSScriptRoot '../../../art/abilities/d2_skills_245048_20261010/source_lock_extended.json')
)
$ErrorActionPreference='Stop'
$frozen=Get-Content -LiteralPath $SourceLock -Raw|ConvertFrom-Json
function Assert-SolarMessageSourceFrozen {
 $exe=Join-Path $frozen.game_path 'destiny2.exe'
 if((Get-Item -LiteralPath $exe).VersionInfo.FileVersion -ne $frozen.exe_version -or
    (Get-FileHash -LiteralPath $exe -Algorithm SHA256).Hash.ToLowerInvariant() -ne $frozen.exe_sha256 -or
    (Get-FileHash -LiteralPath $frozen.tiger_path -Algorithm SHA256).Hash.ToLowerInvariant() -ne $frozen.tiger_sha256){throw 'Game/Tiger differ from source lock'}
 foreach($p in $frozen.package_files){
  if((Get-Item -LiteralPath $p.path).Length -ne $p.bytes){throw "Frozen package length differs: $($p.path)"}
  $header=[byte[]]::new(0x130);$stream=[IO.File]::OpenRead($p.path)
  try{if($stream.Read($header,0,$header.Length)-ne $header.Length){throw 'Short package header'}}finally{$stream.Dispose()}
  if([Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($header)).ToLowerInvariant()-ne $p.header_sha256){throw "Frozen package header differs: $($p.path)"}
 }
}
Assert-SolarMessageSourceFrozen
$OutputDirectory=[IO.Path]::GetFullPath($OutputDirectory)
if(Test-Path -LiteralPath $OutputDirectory){throw 'Use a fresh source evidence directory'}
$null=New-Item -ItemType Directory -Path $OutputDirectory
$list=Join-Path $OutputDirectory 'source_values.txt'
[IO.File]::WriteAllLines($list,$SourceValues,[Text.Encoding]::ASCII)
& (Join-Path $PSScriptRoot '../../weapon_pipeline/charm_bridge.ps1') -Action findrefs -PackagePattern $PackagePattern -TagList $list -OutputDirectory $OutputDirectory -GameDirectory $frozen.game_path -CharmDirectory (Split-Path $frozen.tiger_path)
Assert-SolarMessageSourceFrozen
@{schema=1;source_only=$true;pattern=$PackagePattern;source_values=$SourceValues;source_values_sha256=(Get-FileHash -LiteralPath $list -Algorithm SHA256).Hash.ToLowerInvariant();source_lock_sha256=(Get-FileHash -LiteralPath $SourceLock -Algorithm SHA256).Hash.ToLowerInvariant();game_exe_sha256=$frozen.exe_sha256;tiger_sha256=$frozen.tiger_sha256;before_after_frozen=$true;search_kind='Aligned raw value candidates; matches are not semantic ownership';formulas_executed=$false;VM_run=$false;GL_run=$false;MC_run=$false;whole_skill_test_allowed=$false}|ConvertTo-Json|Set-Content -LiteralPath (Join-Path $OutputDirectory 'source_freeze.json') -Encoding utf8
