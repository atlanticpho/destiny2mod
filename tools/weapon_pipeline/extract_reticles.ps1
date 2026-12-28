# Weapon-owned Reticle render ranges; no heuristic assignment of HUD states.
if(!$SharedTextureDirectory){throw 'A shared texture directory is required'}
$SharedTextureDirectory=[IO.Path]::GetFullPath($SharedTextureDirectory)
$null=New-Item -ItemType Directory -Force -Path $SharedTextureDirectory
$gt=$a.GetType('Tiger.Schema.Globals')
$gm=$gt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$globals=$gm.Invoke($null,@());$stages=$globals.GetExportStages();$saved=@($stages)
$dx=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'DirectXTexNet.dll'))
$null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path $CharmDirectory 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
$parts=@();$errors=@()
try {
 $stages.Clear();$stages.Add([Enum]::Parse($a.GetType('Tiger.TfxRenderStage'),'Reticle'))
 $detail=[Enum]::Parse($a.GetType('Tiger.Schema.ExportDetailLevel'),'MostDetailed')
 foreach($entity in $entities){
  $entity.Skeleton=$pattern.Skeleton
  foreach($part in $entity.Load($detail)){
   $textures=@()
   foreach($stage in @('Pixel','Vertex')){
    foreach($tx in $part.Material.$stage.EnumerateTextures()){
     if(!$tx.Texture){continue}
     $tag=[string]$tx.Texture.Hash
     # Shared extraction cache is source-byte keyed as well as tag keyed.
     $hasher=[Security.Cryptography.IncrementalHash]::CreateHash([Security.Cryptography.HashAlgorithmName]::SHA256)
     try {$hasher.AppendData([byte[]]$tx.Texture.GetData());$hasher.AppendData([byte[]]$tx.Texture.GetRawBytes());$digest=[Convert]::ToHexString($hasher.GetHashAndReset()).ToLowerInvariant()} finally {$hasher.Dispose()}
     $destination=Join-Path $SharedTextureDirectory ($tag+'_'+$digest)
     if(!(Test-Path -LiteralPath ($destination+'.png'))){Save-WeaponTexture $tx.Texture $destination 0}
     $textures+=@{stage=$stage;slot=$tx.TextureIndex;tag=$tag;source_sha256=$digest;file=($destination+'.png');
       srgb=$tx.Texture.IsSrgb();dimension=[string]$tx.Texture.GetDimension();width=$tx.Texture.Width;height=$tx.Texture.Height}
    }
   }
   $externs=@($part.Material.GetExterns()|ForEach-Object {[string]$_});$inputs=@{}
   foreach($stage in @('Pixel','Vertex')){
    $shader=$part.Material.$stage
    $samplerStates=@();$samplerIndex=0
    foreach($sampler in $shader.EnumerateSamplers()){
     if($sampler){$desc=$sampler.Sampler;$samplerStates+=@{index=$samplerIndex;tag=[string]$sampler.Hash;filter=[int]$desc.Filter;address_u=[int]$desc.AddressU;address_v=[int]$desc.AddressV;address_w=[int]$desc.AddressW}}
     $samplerIndex++
    }
    $inputs[$stage]=@{shader=[string]$shader.Shader.Hash;shader_sha256=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData([byte[]]$shader.Shader.GetBytecode())).ToLowerInvariant();buffer_slot=$shader.BufferSlot;
     cbuffer=@($shader.GetCBuffer0()|ForEach-Object {,@($_.X,$_.Y,$_.Z,$_.W)});
     tfx_constants=@($shader.TFX_Bytecode_Constants|ForEach-Object {,@($_.Vec.X,$_.Vec.Y,$_.Vec.Z,$_.Vec.W)});
     tfx_bytecode=@($shader.TFX_Bytecode|ForEach-Object {$_.Value});samplers=$samplerStates}
   }
   $parts+=@{entity=[string]$entity.Hash;model=[string]$entity.Model.Hash;part=$part.Index;mesh=$part.MeshIndex;
    geometry_contract='charm_model_dequantized_xyz_uv_flipped_v';
    model_scale=@($part.MeshScale.X,$part.MeshScale.Y,$part.MeshScale.Z,$part.MeshScale.W);
    model_offset=@($part.MeshTransform.X,$part.MeshTransform.Y,$part.MeshTransform.Z,$part.MeshTransform.W);
    material=[string]$part.Material.Hash;material_inputs=$inputs;render_stage=[string]$part.RenderStage;externs=$externs;textures=$textures;
    render_states=@{raw=$part.Material.RenderStates.Raw();blend_index=$part.Material.RenderStates.BlendState();blend=$part.Material.RenderStates.Blend;
     blend_enabled=if($null -ne $part.Material.RenderStates.Blend){[bool]::Parse($part.Material.RenderStates.Blend.BlendDesc[0].IsBlendEnabled.ToString())}else{$null}};
    uv=@($part.VertexTexcoords0|ForEach-Object {,@($_.X,$_.Y)});positions=@($part.VertexPositions|ForEach-Object {,@($_.X,$_.Y,$_.Z)});
    triangles=@($part.Indices|ForEach-Object {,@($_.X,$_.Y,$_.Z)});vertex_indices=@($part.VertexIndices)}
  }
 }
} finally {$stages.Clear();foreach($stage in $saved){$stages.Add($stage)}}
@{schema=1;inventory_hash=$InventoryHash;pattern=[string]$pattern.Hash;strategy='DESTINY2_LATEST';
 ownership='inventory -> entity -> mesh Reticle range -> material stage/texture slot';parts=@($parts);
 hud_state_binding_verified=$false;errors=@($errors)}|ConvertTo-Json -Depth 12|Set-Content -LiteralPath (Join-Path $OutputDirectory 'reticle_surfaces.json') -Encoding utf8
Write-Output "RETICLE_SURFACES $InventoryHash parts=$($parts.Count)"
