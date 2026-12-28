# Preserve named latest rendering consumers and their owned scope inputs.
$gt=$a.GetType('Tiger.Schema.Globals')
$getGlobals=$gt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$globals=$getGlobals.Invoke($null,@());$tag=$globals.RenderGlobals
$dx=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'DirectXTexNet.dll'))
$null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path $CharmDirectory 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
$globalTextureTag=$tag.TagData.Textures;$globalTextures=@()
foreach($field in $globalTextureTag.TagData.GetType().GetFields()){
 $texture=$field.GetValue($globalTextureTag.TagData)
 if($null -eq $texture -or !$texture.GetType().GetMethod('GetDimension')){continue}
 $row=@{name=$field.Name;tag=[string]$texture.Hash;width=$texture.Width;height=$texture.Height;srgb=$texture.IsSrgb();format=[string]$texture.TagData.GetFormat();dimension=[string]$texture.GetDimension()}
 if($row.dimension -eq 'D2'){
  $directory=Join-Path $OutputDirectory 'global_textures';$null=New-Item -ItemType Directory -Force $directory
  $destination=Join-Path $directory ([string]$texture.Hash)
  Save-WeaponTexture $texture $destination 0
  [IO.File]::WriteAllBytes(($destination+'.header.bin'),[byte[]]$texture.GetData())
  [IO.File]::WriteAllBytes(($destination+'.pixels.bin'),[byte[]]$texture.GetRawBytes($true))
  $row.file=$destination+'.png';$row.header_sha256=(Get-FileHash ($destination+'.header.bin')).Hash;$row.pixels_sha256=(Get-FileHash ($destination+'.pixels.bin')).Hash
 }
 $globalTextures+=,$row
}
$pipelines=@($tag.TagData.Pipelines.Enumerate($tag.GetReader())|ForEach-Object {@{name=$_.Name.Value;material=[string]$_.Technique}})
$scopeType=$a.GetType('Tiger.Tag`1').MakeGenericType(@($a.GetType('Tiger.Schema.SScope')))
$scopes=@()
foreach($entry in $tag.TagData.Scopes.Enumerate($tag.GetReader())){
 $row=@{name=$entry.Name.Value;tag=[string]$entry.Technique};$stages=@{}
 try{
  $scope=$scopeType.GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@($entry.Technique))
  foreach($stageName in @('Pixel','Vertex')){
   $stage=$scope.TagData.$stageName.Value
   $stages[$stageName]=@{buffer_slot=$stage.CBufferSlot;cbuffer=@($stage.GetCBuffer()|ForEach-Object {,@($_.X,$_.Y,$_.Z,$_.W)});bytecode=@($stage.TFX_Bytecode|ForEach-Object {$_.Value});tfx_constants=@($stage.TFX_Bytecode_Constants|ForEach-Object {,@($_.Vec.X,$_.Vec.Y,$_.Vec.Z,$_.Vec.W)});textures=@($stage.EnumerateTextures()|ForEach-Object {@{slot=$_.TextureIndex;tag=[string]$_.Texture.Hash;width=$_.Texture.Width;height=$_.Texture.Height;srgb=$_.Texture.IsSrgb();format=[string]$_.Texture.TagData.GetFormat()}})}
  }
  $row.stages=$stages
 }catch{$row.error=$_.Exception.Message}
 $scopes+=,$row
}
@{schema=1;strategy='DESTINY2_LATEST';render_globals=[string]$tag.Hash;global_texture_tag=[string]$globalTextureTag.Hash;global_textures=$globalTextures;pipelines=$pipelines;scopes=$scopes}|ConvertTo-Json -Depth 12|Set-Content (Join-Path $OutputDirectory 'render_globals.json') -Encoding utf8
Write-Output "RENDER_GLOBALS pipelines=$($pipelines.Count) scopes=$($scopes.Count)"
