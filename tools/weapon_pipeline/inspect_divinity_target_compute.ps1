param([string]$OutputDirectory='E:/destiny2mod-workspace/research/runs/divinity-world-cage-20261008/target-compute',
 [string]$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2',
 [string]$CharmDirectory='D:/download/Charm_Latest')
# Actual non-null +08/+0C/+14 particle declaration dependencies only.
# These are compute materials, not Pixel/Vertex materials. No runtime binding.
$ErrorActionPreference='Stop'
$OutputDirectory=[IO.Path]::GetFullPath($OutputDirectory)
$null=New-Item -ItemType Directory -Force -Path $OutputDirectory
$tags=Join-Path $OutputDirectory 'tags.txt'
@('80A5B98D','80A5B98E','80A5B98F','80A5B996','80A5B997','80A5B99A')|Set-Content -LiteralPath $tags -Encoding ascii
. (Join-Path $PSScriptRoot 'charm_bridge.ps1') -Action tags -TagList $tags -OutputDirectory $OutputDirectory -GameDirectory $GameDirectory -CharmDirectory $CharmDirectory
$dir=Join-Path $OutputDirectory 'compute';$null=New-Item -ItemType Directory -Force -Path $dir
$rows=@();$previousDirectory=[Environment]::CurrentDirectory
Push-Location -LiteralPath $CharmDirectory
try {
 [Environment]::CurrentDirectory=(Get-Location).Path
 foreach($tag in Get-Content -LiteralPath $tags){
  $hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
  $mat=$a.GetType('Tiger.Schema.Shaders.Material').GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@($hash))
  $shader=$mat.Compute
  if(!$shader -or !$shader.Shader){throw "Original compute shader missing: $tag"}
  [byte[]]$program=$shader.Shader.GetBytecode()
  if($program.Length -lt 4 -or [Text.Encoding]::ASCII.GetString($program,0,4) -ne 'DXBC'){throw "Invalid compute DXBC: $tag"}
  [IO.File]::WriteAllBytes((Join-Path $dir ($tag+'_Compute.bin')),$program)
  [IO.File]::WriteAllText((Join-Path $dir ($tag+'_Compute.hlsl')),$shader.Shader.Decompile(($tag+'_Compute'),$dir))
  $rows+=@{material=$tag;shader=[string]$shader.Shader.Hash;
   dxbc_sha256=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($program)).ToLowerInvariant();
   cbuffer=@($shader.GetCBuffer0()|ForEach-Object {,@($_.X,$_.Y,$_.Z,$_.W)});
   tfx_constants=@($shader.TFX_Bytecode_Constants|ForEach-Object {,@($_.Vec.X,$_.Vec.Y,$_.Vec.Z,$_.Vec.W)});
   bytecode=@($shader.TFX_Bytecode|ForEach-Object {$_.Value});buffer_slot=$shader.BufferSlot;
   textures=@($shader.EnumerateTextures()|ForEach-Object {@{slot=$_.TextureIndex;tag=if($_.Texture){[string]$_.Texture.Hash}else{$null}}});
   externs=@($mat.GetExterns()|ForEach-Object {[string]$_});
   current_native_cpu_abi_verified=$false;target_attachment_verified=$false;divinity_cage_dispatch_verified=$false}
  Write-Output "COMPUTE $tag"
 }
} finally {[Environment]::CurrentDirectory=$previousDirectory;Pop-Location}
ConvertTo-Json -InputObject @($rows) -Depth 10|Set-Content -LiteralPath (Join-Path $dir 'materials.json') -Encoding utf8
