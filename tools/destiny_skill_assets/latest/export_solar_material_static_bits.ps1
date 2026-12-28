param([Parameter(Mandatory=$true)][string]$TagList,[Parameter(Mandatory=$true)][string]$OutputDirectory,
 [string]$SourceLock=(Join-Path $PSScriptRoot '../../../art/abilities/d2_skills_245048_20261010/source_lock_extended.json'))
# Static native asset decoding only; no shader/device/effect execution.
$ErrorActionPreference='Stop'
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
if(Test-Path -LiteralPath $OutputDirectory){throw 'Fresh original material bits directory required'}
. (Join-Path $PSScriptRoot '../../weapon_pipeline/charm_bridge.ps1') -Action tags -TagList $TagList -OutputDirectory $OutputDirectory -GameDirectory $frozen.game_path -CharmDirectory (Split-Path $frozen.tiger_path)
$rows=@();$external=[Collections.Generic.HashSet[string]]::new()
foreach($tag in Get-Content -LiteralPath $TagList){
 $hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
 $mat=$a.GetType('Tiger.Schema.Shaders.Material').GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@($hash))
 foreach($stage in @('Vertex','Pixel','Compute')){
  $shader=$mat.$stage
  if($null-eq $shader -or $null-eq $shader.Shader){continue}
  $cb=@($shader.GetCBuffer0()|ForEach-Object {,@([BitConverter]::SingleToUInt32Bits($_.X),[BitConverter]::SingleToUInt32Bits($_.Y),[BitConverter]::SingleToUInt32Bits($_.Z),[BitConverter]::SingleToUInt32Bits($_.W))})
  $constants=@($shader.TFX_Bytecode_Constants|ForEach-Object {,@([BitConverter]::SingleToUInt32Bits($_.Vec.X),[BitConverter]::SingleToUInt32Bits($_.Vec.Y),[BitConverter]::SingleToUInt32Bits($_.Vec.Z),[BitConverter]::SingleToUInt32Bits($_.Vec.W))})
  $container=$null;$payload=$null
  if($shader.Vector4Container.IsValid()){
   $container=[string]$shader.Vector4Container
   $payload=[string]$a.GetType('Tiger.FileHashExtensions').GetMethod('GetReferenceHash').Invoke($null,@($shader.Vector4Container))
   $null=$external.Add($container);$null=$external.Add($payload)
  }
  $rows+=@{material=$tag;stage=$stage;shader=[string]$shader.Shader.Hash;original_buffer_slot=$shader.BufferSlot;
   cbuffer_u32=$cb;tfx_constants_u32=$constants;external_vector4_container=$container;external_vector4_payload=$payload;
   native_source_float_bits_retained=$true;expressions_evaluated=$false}
 }
}
ConvertTo-Json -InputObject @($rows) -Depth 10|Set-Content -LiteralPath (Join-Path $OutputDirectory 'original_material_static_bits.json') -Encoding utf8
[IO.File]::WriteAllLines((Join-Path $OutputDirectory 'external_vector4_tags.txt'),[string[]]@($external|Sort-Object))
Assert-Frozen
@{rows=$rows.Count;external_vector4_tags=$external.Count;before_after_frozen=$true;
 source_lock_sha256=(Get-FileHash -LiteralPath $SourceLock -Algorithm SHA256).Hash.ToLowerInvariant();
 tool_sha256=(Get-FileHash -LiteralPath $PSCommandPath -Algorithm SHA256).Hash.ToLowerInvariant();
 source_only=$true;shader_compiled=$false;VM_run=$false;GL_run=$false;MC_run=$false;whole_skill_test_allowed=$false
}|ConvertTo-Json -Depth 5|Set-Content -LiteralPath (Join-Path $OutputDirectory 'receipt.json') -Encoding utf8
Write-Output "Original static float bits: $($rows.Count) stages, $($external.Count) external vector4 tags"
