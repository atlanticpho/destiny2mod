param([Parameter(Mandatory=$true)][string]$TagList,[Parameter(Mandatory=$true)][string]$OutputDirectory,
 [string]$SourceLock=(Join-Path $PSScriptRoot '../../../art/abilities/d2_skills_245048_20261010/source_lock_extended.json'))
# Preserve genuinely absent native stages. A null stage is not a dummy shader.
$ErrorActionPreference='Stop'
$repo=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$frozen=Get-Content -LiteralPath $SourceLock -Raw|ConvertFrom-Json
function Assert-Frozen {
 if((Get-FileHash -LiteralPath (Join-Path $frozen.game_path 'destiny2.exe') -Algorithm SHA256).Hash.ToLowerInvariant()-ne $frozen.exe_sha256 -or
    (Get-FileHash -LiteralPath $frozen.tiger_path -Algorithm SHA256).Hash.ToLowerInvariant()-ne $frozen.tiger_sha256){throw 'Source executable/Tiger drift'}
 foreach($p in $frozen.package_files){
  if((Get-Item -LiteralPath $p.path).Length-ne $p.bytes){throw 'Package length drift'}
  $header=[byte[]]::new(0x130);$s=[IO.File]::OpenRead($p.path)
  try{if($s.Read($header,0,$header.Length)-ne $header.Length){throw 'Short package header'}}finally{$s.Dispose()}
  if([Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($header)).ToLowerInvariant()-ne $p.header_sha256){throw 'Package header drift'}
 }
}
Assert-Frozen
$TagList=[IO.Path]::GetFullPath($TagList);$OutputDirectory=[IO.Path]::GetFullPath($OutputDirectory)
if(Test-Path -LiteralPath $OutputDirectory){throw 'Fresh owned material output required'}
$GameDirectory=$frozen.game_path;$CharmDirectory=Split-Path $frozen.tiger_path
. (Join-Path $repo 'tools/weapon_pipeline/charm_bridge.ps1') -Action tags -TagList $TagList -OutputDirectory $OutputDirectory -GameDirectory $GameDirectory -CharmDirectory $CharmDirectory
$SharedTextureDirectory=Join-Path $OutputDirectory 'textures'
$reader=Join-Path $repo 'tools/weapon_pipeline/extract_materials.ps1'
$previous=[Environment]::CurrentDirectory;$absentStages=@()
Push-Location -LiteralPath $CharmDirectory
try{[Environment]::CurrentDirectory=(Get-Location).Path;. $reader}
finally{[Environment]::CurrentDirectory=$previous;Pop-Location}
ConvertTo-Json -InputObject @($absentStages) -Depth 5|Set-Content -LiteralPath (Join-Path $OutputDirectory 'native_absent_stages.json') -Encoding utf8
Assert-Frozen
@{schema=1;source_version=$frozen.exe_version;source_lock_sha256=(Get-FileHash -LiteralPath $SourceLock -Algorithm SHA256).Hash.ToLowerInvariant();
 before_after_frozen=$true;game_exe_sha256=$frozen.exe_sha256;tiger_sha256=$frozen.tiger_sha256;package_fingerprint_kind=$frozen.package_fingerprint_kind;
 tag_list_sha256=(Get-FileHash -LiteralPath $TagList -Algorithm SHA256).Hash.ToLowerInvariant();tool_sha256=(Get-FileHash -LiteralPath $PSCommandPath -Algorithm SHA256).Hash.ToLowerInvariant();
 static_reader_sha256=(Get-FileHash -LiteralPath $reader -Algorithm SHA256).Hash.ToLowerInvariant();native_absent_stages_preserved=$true;
 source_only=$true;shader_compiled=$false;VM_run=$false;GL_run=$false;MC_run=$false;whole_skill_test_allowed=$false
}|ConvertTo-Json -Depth 5|Set-Content -LiteralPath (Join-Path $OutputDirectory 'source_freeze_materials.json') -Encoding utf8
