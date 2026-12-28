param(
 [Parameter(Mandatory=$true)][string]$TagList,
 [Parameter(Mandatory=$true)][string]$OutputDirectory,
 [string]$SourceLock=(Join-Path $PSScriptRoot '../../../art/abilities/d2_skills_245048_20261010/source_lock_extended.json')
)
# Export only explicitly referenced Compute materials. No recursive hash walk.
$ErrorActionPreference='Stop'
$TagList=[IO.Path]::GetFullPath($TagList)
$OutputDirectory=[IO.Path]::GetFullPath($OutputDirectory)
if(Test-Path -LiteralPath $OutputDirectory){throw 'Choose a fresh Compute output directory'}
$frozen=Get-Content -LiteralPath $SourceLock -Raw|ConvertFrom-Json
function Assert-Frozen {
 $exe=Join-Path $frozen.game_path 'destiny2.exe'
 if((Get-Item -LiteralPath $exe).VersionInfo.FileVersion -ne $frozen.exe_version -or
  (Get-FileHash -LiteralPath $exe -Algorithm SHA256).Hash.ToLowerInvariant() -ne $frozen.exe_sha256 -or
  (Get-FileHash -LiteralPath $frozen.tiger_path -Algorithm SHA256).Hash.ToLowerInvariant() -ne $frozen.tiger_sha256){throw 'Current game/Tiger source drift'}
 foreach($p in $frozen.package_files){
  if((Get-Item -LiteralPath $p.path).Length -ne $p.bytes){throw 'Package length drift'}
  $h=[byte[]]::new(0x130);$s=[IO.File]::OpenRead($p.path)
  try{if($s.Read($h,0,$h.Length)-ne $h.Length){throw 'Short package header'}}finally{$s.Dispose()}
  if([Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($h)).ToLowerInvariant() -ne $p.header_sha256){throw 'Package header drift'}
 }
}
Assert-Frozen
$GameDirectory=$frozen.game_path
$CharmDirectory=Split-Path $frozen.tiger_path
$bridge=Join-Path $PSScriptRoot '../../weapon_pipeline/charm_bridge.ps1'
. $bridge -Action tags -TagList $TagList -OutputDirectory $OutputDirectory -GameDirectory $GameDirectory -CharmDirectory $CharmDirectory
$typed=Get-Content -LiteralPath (Join-Path $OutputDirectory 'extra_tags.json') -Raw|ConvertFrom-Json
if(@($typed|Where-Object {$_.class -ne '80806DAA' -or $_.status -ne 'extracted'}).Count){throw 'Direct Compute material type/extraction differs'}
$dir=Join-Path $OutputDirectory 'compute'
$null=New-Item -ItemType Directory -Path $dir
$rows=@();$failures=@();$previous=[Environment]::CurrentDirectory
Push-Location -LiteralPath $CharmDirectory
try{
 [Environment]::CurrentDirectory=(Get-Location).Path
 foreach($tag in Get-Content -LiteralPath $TagList){
  try{
   $hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
   $mat=$a.GetType('Tiger.Schema.Shaders.Material').GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@($hash))
   $shader=$mat.Compute
   if(!$shader -or !$shader.Shader){throw 'Direct material lacks Compute shader'}
   [byte[]]$program=$shader.Shader.GetBytecode()
   if($program.Length -lt 4 -or [Text.Encoding]::ASCII.GetString($program,0,4) -ne 'DXBC'){throw 'Invalid Compute DXBC'}
   [IO.File]::WriteAllBytes((Join-Path $dir ($tag+'_Compute.bin')),$program)
   [IO.File]::WriteAllText((Join-Path $dir ($tag+'_Compute.hlsl')),$shader.Shader.Decompile(($tag+'_Compute'),$dir))
   $samplers=@();$samplerIndex=0
   foreach($sampler in $shader.EnumerateSamplers()){
    if($sampler){
     $desc=$sampler.Sampler
     $samplers+=@{index=$samplerIndex;tag=[string]$sampler.Hash;filter=[int]$desc.Filter;max_anisotropy=[int]$desc.MaxAnisotropy;
      address_u=[int]$desc.AddressU;address_v=[int]$desc.AddressV;address_w=[int]$desc.AddressW;border_color=@($desc.BorderColor);
      mip_bias=$desc.MipLODBias;min_lod=$desc.MinLOD;max_lod=$desc.MaxLOD}
    }
    $samplerIndex++
   }
   $rows+=@{material=$tag;shader=[string]$shader.Shader.Hash;samplers=$samplers;
    dxbc_sha256=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($program)).ToLowerInvariant();
    cbuffer=@($shader.GetCBuffer0()|ForEach-Object {,@($_.X,$_.Y,$_.Z,$_.W)});
    tfx_constants=@($shader.TFX_Bytecode_Constants|ForEach-Object {,@($_.Vec.X,$_.Vec.Y,$_.Vec.Z,$_.Vec.W)});
    bytecode=@($shader.TFX_Bytecode|ForEach-Object {$_.Value});buffer_slot=$shader.BufferSlot;
    textures=@($shader.EnumerateTextures()|ForEach-Object {@{slot=$_.TextureIndex;tag=if($_.Texture){[string]$_.Texture.Hash}else{$null};resource_extracted=$false}});
    externs=@($mat.GetExterns()|ForEach-Object {[string]$_});
    status='original_DXBC_HLSL_TFX_extracted';executed=$false}
  }catch{
   $failures+=@{material=$tag;error=$_.Exception.ToString();stack=$_.ScriptStackTrace;status='not_extracted'}
  }
 }
}finally{[Environment]::CurrentDirectory=$previous;Pop-Location}
ConvertTo-Json -InputObject @($rows) -Depth 12|Set-Content -LiteralPath (Join-Path $dir 'materials.json') -Encoding utf8
ConvertTo-Json -InputObject @($failures) -Depth 8|Set-Content -LiteralPath (Join-Path $dir 'failures.json') -Encoding utf8
Assert-Frozen
@{schema=1;source_version=$frozen.exe_version;source_lock_sha256=(Get-FileHash -LiteralPath $SourceLock -Algorithm SHA256).Hash.ToLowerInvariant();
 game_exe_sha256=$frozen.exe_sha256;tiger_sha256=$frozen.tiger_sha256;before_after_frozen=$true;
 package_fingerprint_kind=$frozen.package_fingerprint_kind;tag_list_sha256=(Get-FileHash -LiteralPath $TagList -Algorithm SHA256).Hash.ToLowerInvariant();
 tool_sha256=(Get-FileHash -LiteralPath $PSCommandPath -Algorithm SHA256).Hash.ToLowerInvariant();
 success_count=$rows.Count;failure_count=$failures.Count;executed=$false;production_modified=$false;
 textures_status='Direct texture tags retained; no NULL/zero texture is claimed as an original texture'
}|ConvertTo-Json -Depth 5|Set-Content -LiteralPath (Join-Path $OutputDirectory 'source_freeze_compute.json') -Encoding utf8
Write-Output "Compute source export: $($rows.Count) extracted, $($failures.Count) unresolved"
