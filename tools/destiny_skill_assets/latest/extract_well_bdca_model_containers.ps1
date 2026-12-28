param([Parameter(Mandatory=$true)][string]$TagList,
 [Parameter(Mandatory=$true)][string]$OutputDirectory,
 [Parameter(Mandatory=$true)][string]$SourceLock)
# Exact geometry1 Hash64 resolution through the current source's actual map.
# This does not use a historical target, run the game, or change installed data.
$ErrorActionPreference='Stop'
$lockPath=[IO.Path]::GetFullPath($SourceLock)
$frozen=Get-Content -LiteralPath $lockPath -Raw|ConvertFrom-Json
if($frozen.exe_version-ne '245114.26.10.13.2000.v500_live.main'){throw 'Wrong Well source version'}
function Assert-WellSource {
 if((Get-FileHash -LiteralPath (Join-Path $frozen.game_path 'destiny2.exe') -Algorithm SHA256).Hash.ToLowerInvariant()-ne $frozen.exe_sha256 -or
    (Get-FileHash -LiteralPath $frozen.tiger_path -Algorithm SHA256).Hash.ToLowerInvariant()-ne $frozen.tiger_sha256){throw 'Well source executable/Tiger drift'}
 foreach($row in $frozen.package_files){
  if((Get-Item -LiteralPath $row.path).Length-ne $row.bytes){throw 'Well source package length drift'}
  $bytes=[byte[]]::new(0x130);$stream=[IO.File]::OpenRead($row.path)
  try{if($stream.Read($bytes,0,$bytes.Length)-ne $bytes.Length){throw 'Short source header'}}finally{$stream.Dispose()}
  if([Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes)).ToLowerInvariant()-ne $row.header_sha256){throw 'Well source package header drift'}
 }
}
Assert-WellSource
if(Test-Path -LiteralPath $OutputDirectory){throw 'Fresh Well model resolution output required'}
$TagList=[IO.Path]::GetFullPath($TagList)
$OutputDirectory=[IO.Path]::GetFullPath($OutputDirectory)
& (Join-Path $PSScriptRoot '../../weapon_pipeline/charm_bridge.ps1') -Action resolve64 -TagList $TagList -OutputDirectory $OutputDirectory -GameDirectory $frozen.game_path -CharmDirectory (Split-Path $frozen.tiger_path)
Assert-WellSource
@{schema=1;source_version=$frozen.exe_version;source_lock=$lockPath;
 source_lock_sha256=(Get-FileHash -LiteralPath $lockPath -Algorithm SHA256).Hash.ToLowerInvariant();
 tool_sha256=(Get-FileHash -LiteralPath $PSCommandPath -Algorithm SHA256).Hash.ToLowerInvariant();
 current_Hash64_map=$true;historical_target_used=$false;before_after_frozen=$true;
 native_code_executed=$false;MC_run=$false;production_modified=$false}|ConvertTo-Json -Depth 5|
 Set-Content -LiteralPath (Join-Path $OutputDirectory 'receipt.json') -Encoding utf8
