param([Parameter(Mandatory=$true)][ValidateSet('tags','materials','particle-models','audio-media','audio-nodes')][string]$Action,
 [Parameter(Mandatory=$true)][string]$TagList,[Parameter(Mandatory=$true)][string]$OutputDirectory,
 [string]$SourceLock=(Join-Path $PSScriptRoot '../../../art/abilities/d2_skills_245048_20261010/source_lock_extended.json'))
$ErrorActionPreference='Stop'
$frozen=Get-Content -LiteralPath $SourceLock -Raw|ConvertFrom-Json
function Assert-SourceFrozen {
 $exe=Join-Path $frozen.game_path 'destiny2.exe'
 if((Get-Item -LiteralPath $exe).VersionInfo.FileVersion -ne $frozen.exe_version -or
    (Get-FileHash -LiteralPath $exe -Algorithm SHA256).Hash.ToLowerInvariant() -ne $frozen.exe_sha256 -or
    (Get-FileHash -LiteralPath $frozen.tiger_path -Algorithm SHA256).Hash.ToLowerInvariant() -ne $frozen.tiger_sha256){throw 'Game/Tiger differ from current skill source lock'}
 foreach($p in $frozen.package_files){
  if((Get-Item -LiteralPath $p.path).Length -ne $p.bytes){throw "Frozen package length differs: $($p.path)"}
  $h=[byte[]]::new(0x130);$s=[IO.File]::OpenRead($p.path)
  try{if($s.Read($h,0,$h.Length)-ne $h.Length){throw 'Short frozen package'}}finally{$s.Dispose()}
  if([Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($h)).ToLowerInvariant()-ne $p.header_sha256){throw "Frozen package header differs: $($p.path)"}
 }
}
Assert-SourceFrozen
$TagList=[IO.Path]::GetFullPath($TagList);$OutputDirectory=[IO.Path]::GetFullPath($OutputDirectory)
$arguments=@{Action=$Action;TagList=$TagList;OutputDirectory=$OutputDirectory;GameDirectory=$frozen.game_path;CharmDirectory=(Split-Path $frozen.tiger_path);SharedTextureDirectory=(Join-Path $OutputDirectory 'textures')}
if($Action -in @('audio-media','audio-nodes')){$arguments.PackagePattern='.*'}
& (Join-Path $PSScriptRoot '../../weapon_pipeline/charm_bridge.ps1') @arguments
Assert-SourceFrozen
@{schema=1;action=$Action;source_version=$frozen.exe_version;game_exe_sha256=$frozen.exe_sha256;tiger_sha256=$frozen.tiger_sha256;
 source_lock=[IO.Path]::GetFullPath($SourceLock);source_lock_sha256=(Get-FileHash -LiteralPath $SourceLock -Algorithm SHA256).Hash.ToLowerInvariant();
 package_fingerprint_kind=$frozen.package_fingerprint_kind;before_after_frozen=$true;tag_list=$TagList;tag_list_sha256=(Get-FileHash -LiteralPath $TagList -Algorithm SHA256).Hash.ToLowerInvariant();
 tool_sha256=(Get-FileHash -LiteralPath $PSCommandPath -Algorithm SHA256).Hash.ToLowerInvariant()}|ConvertTo-Json -Depth 5|
 Set-Content -LiteralPath (Join-Path $OutputDirectory ('source_freeze_'+$Action+'.json')) -Encoding utf8
