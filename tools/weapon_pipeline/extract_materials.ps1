# Read-only extraction of material shaders and source constants.
# Keep the owned material bytes beside the shaders for exact source matching.
. (Join-Path $PSScriptRoot 'read_extra_tags.ps1')
$dir=Join-Path $OutputDirectory 'materials';$null=New-Item -ItemType Directory -Force $dir
$rows=@();$absentStages=@()
. (Join-Path $PSScriptRoot 'export_texture_mips.ps1')
if($SharedTextureDirectory){
 $null=New-Item -ItemType Directory -Force -Path $SharedTextureDirectory
}
# IsSrgb also uses this native helper when only binding metadata is requested.
$dx=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'DirectXTexNet.dll'))
$null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path $CharmDirectory 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
foreach($tag in Get-Content -LiteralPath $TagList){
 $hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
 $mat=$a.GetType('Tiger.Schema.Shaders.Material').GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@($hash))
 $stages=@{}
 foreach($stage in @('Pixel','Vertex','Compute')){
  $shader=$mat.$stage
  # The actual material can be pixel-only or Compute-only. Its declared
  # shader determines stage membership; output count does not determine it.
  if($null -eq $shader -or $null -eq $shader.Shader){$absentStages+=@{material=$tag;stage=$stage;reason='native Material stage or Shader is null'};continue}
  $const=@($shader.GetCBuffer0()|ForEach-Object {,@($_.X,$_.Y,$_.Z,$_.W)})
  $tfx=@($shader.TFX_Bytecode_Constants|ForEach-Object {,@($_.Vec.X,$_.Vec.Y,$_.Vec.Z,$_.Vec.W)})
  # Decompile caches by shader identity, so its file-writing side effect is
  # not repeated when another material uses the same program. Export bytes
  # explicitly for every material/stage, independently of that cache.
  [byte[]]$programBytes=$shader.Shader.GetBytecode()
  if($programBytes.Length -lt 4 -or [Text.Encoding]::ASCII.GetString($programBytes,0,4) -ne 'DXBC'){throw "Invalid shader program: $tag/$stage"}
  [IO.File]::WriteAllBytes((Join-Path $dir ($tag+'_'+$stage+'.bin')),$programBytes)
  $code=$shader.Shader.Decompile(($tag+'_'+$stage),$dir)
  [IO.File]::WriteAllText((Join-Path $dir ($tag+'_'+$stage+'.hlsl')),$code)
  $textures=@()
  if(!$SharedTextureDirectory){foreach($tx in $shader.EnumerateTextures()){
   if(!$tx.Texture){continue}
   $textures+=@{slot=$tx.TextureIndex;tag=[string]$tx.Texture.Hash;file=$null;dimension=[string]$tx.Texture.GetDimension();srgb=$tx.Texture.IsSrgb();width=$tx.Texture.Width;height=$tx.Texture.Height;exported_mip_levels=0}
  }}
  if($SharedTextureDirectory){foreach($tx in $shader.EnumerateTextures()){
   if(!$tx.Texture){continue}
   $hasher=[Security.Cryptography.IncrementalHash]::CreateHash([Security.Cryptography.HashAlgorithmName]::SHA256)
   try {$hasher.AppendData([byte[]]$tx.Texture.GetData());$hasher.AppendData([byte[]]$tx.Texture.GetRawBytes());$digest=[Convert]::ToHexString($hasher.GetHashAndReset()).ToLowerInvariant()} finally {$hasher.Dispose()}
   $dimension=[string]$tx.Texture.GetDimension();$file=$null;$faces=@();$dds=$null
   if($dimension -eq 'D2'){
    $destination=Join-Path $SharedTextureDirectory ($tx.Texture.Hash.ToString()+'_'+$digest)
    if(!(Test-Path -LiteralPath ($destination+'.png'))){Save-WeaponTexture $tx.Texture $destination 0}
    $file=$destination+'.png'
   }
   if($dimension -eq 'CUBE'){
    # Export actual DX cube faces, not Charm's rotated preview cross. Preserve
    # the compressed DDS as evidence; this contract explicitly exports mip 0.
    $destination=Join-Path $SharedTextureDirectory ($tx.Texture.Hash.ToString()+'_'+$digest)
    $dds=$destination+'.dds'
    [byte[]]$bytes=$tx.Texture.GetDDSBytes($tx.Texture.TagData.GetFormat())
    if(!(Test-Path -LiteralPath $dds)){[IO.File]::WriteAllBytes($dds,$bytes)}
    $helper=$dx.GetType('DirectXTexNet.TexHelper').GetProperty('Instance').GetValue($null)
    $pin=[Runtime.InteropServices.GCHandle]::Alloc($bytes,[Runtime.InteropServices.GCHandleType]::Pinned)
    try {$scratch=$helper.LoadFromDDSMemory($pin.AddrOfPinnedObject(),[long]$bytes.Length,[Enum]::Parse($dx.GetType('DirectXTexNet.DDS_FLAGS'),'NONE'))} finally {$pin.Free()}
    try {
     if($scratch.GetMetadata().ArraySize -ne 6){throw "Expected six cube faces: $($tx.Texture.Hash)"}
     if($helper.IsCompressed($scratch.GetMetadata().Format)){
      # Match the native mip decoder's colour space. Decompressing an sRGB
      # cube to UNORM changes its bytes, then the runtime applies sRGB again.
      $decoded=$scratch.Decompress([Enum]::Parse($dx.GetType('DirectXTexNet.DXGI_FORMAT'),$(if($tx.Texture.IsSrgb()){'R8G8B8A8_UNORM_SRGB'}else{'R8G8B8A8_UNORM'})))
      $scratch.Dispose();$scratch=$decoded
     }
     $codec=$helper.GetWICCodec([Enum]::Parse($dx.GetType('DirectXTexNet.WICCodecs'),'PNG'))
     $names=@('px','nx','py','ny','pz','nz')
     for($face=0;$face -lt 6;$face++){
      $path=$destination+'_face2_'+$names[$face]+'.png'
      if(!(Test-Path -LiteralPath $path)){$scratch.SaveToWICFile($face,[Enum]::Parse($dx.GetType('DirectXTexNet.WIC_FLAGS'),'NONE'),$codec,$path)}
      $faces+=@{face=$names[$face];file=$path}
     }
    }finally{$scratch.Dispose()}
   }
   $nativeMips=$null;$mipError=$null
   if($dimension -in @('D2','CUBE')){try{$nativeMips=Export-WeaponNativeMips $tx.Texture $SharedTextureDirectory $dx}catch{$mipError=$_.Exception.Message}}
   $textures+=@{slot=$tx.TextureIndex;tag=[string]$tx.Texture.Hash;source_sha256=$digest;file=$file;dimension=$dimension;srgb=$tx.Texture.IsSrgb();width=$tx.Texture.Width;height=$tx.Texture.Height;faces=$faces;dds=$dds;exported_mip_levels=1;native_mips=$nativeMips;native_mips_error=$mipError}
  }}
  $tileInputs=@{};$samplerIndex=0;$samplerStates=@()
  foreach($sampler in $shader.EnumerateSamplers()){
   if($sampler){
    try{$desc=$sampler.Sampler;$samplerStates+=@{index=$samplerIndex;tag=[string]$sampler.Hash;filter=[int]$desc.Filter;max_anisotropy=[int]$desc.MaxAnisotropy;address_u=[int]$desc.AddressU;address_v=[int]$desc.AddressV;address_w=[int]$desc.AddressW;border_color=@($desc.BorderColor);mip_bias=$desc.MipLODBias;min_lod=$desc.MinLOD;max_lod=$desc.MaxLOD}}
    catch{$samplerStates+=@{index=$samplerIndex;error=$_.Exception.Message}}
   }
   # Some TFX operands reference texture headers via the sampler table. Ordinary
   # sampler-state records are not texture headers and must not be fabricated.
   try{
    $texture=$a.GetType('Tiger.Schema.Texture').GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@($sampler.Hash))
    $header=$texture.TagData
    if($header.CAFE -eq 0xCAFE -and $header.Width -gt 0 -and $header.Height -gt 0){
     $tileInputs[[string]$samplerIndex]=@{tag=[string]$sampler.Hash;scale_offset=@($header.TilingScaleOffset.X,$header.TilingScaleOffset.Y,$header.TilingScaleOffset.Z,$header.TilingScaleOffset.W);tile_count=$header.TileCount;array_size=$header.ArraySize}
    }
   }catch{}
   $samplerIndex++
  }
  $stages[$stage]=@{shader=[string]$shader.Shader.Hash;cbuffer=$const;tfx_constants=$tfx;buffer_slot=$shader.BufferSlot;bytecode=@($shader.TFX_Bytecode|ForEach-Object {$_.Value});textures=$textures;tile_inputs=$tileInputs;samplers=$samplerStates}
 }
 if($stages.Count -eq 0){throw "Material has no declared shader stage: $tag"}
 $rows+=@{material=$tag;stages=$stages;externs=@($mat.GetExterns()|ForEach-Object {[string]$_});render_states=@{raw=$mat.RenderStates.Raw();blend_index=$mat.RenderStates.BlendState();blend=$mat.RenderStates.Blend;blend_enabled=if($null -ne $mat.RenderStates.Blend){[bool]::Parse($mat.RenderStates.Blend.BlendDesc[0].IsBlendEnabled.ToString())}else{$null}}};Write-Output "MATERIAL $tag"
}
ConvertTo-Json -InputObject @($rows) -Depth 10|Set-Content (Join-Path $dir 'materials.json') -Encoding utf8
ConvertTo-Json -InputObject @($absentStages) -Depth 5|Set-Content -LiteralPath (Join-Path $OutputDirectory 'native_absent_stages.json') -Encoding utf8
