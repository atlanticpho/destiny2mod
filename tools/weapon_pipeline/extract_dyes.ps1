# Preserve latest dye parameters and use the installed Charm material template.
$dx=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'DirectXTexNet.dll'))
$null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path $CharmDirectory 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
$section=$item.TagData.Unk90.GetValue($item.GetReader())
$dyeReferenceTag=$inv.GetType().GetField('_artDyeReferenceTag',[Reflection.BindingFlags]'NonPublic,Instance').GetValue($inv)
$dyes=@{};$dyeBindings=@();$selectedDyeBindings=@{}
$groups=if($Action -eq 'shader-dyes'){@('DefaultDyes','CustomDyes','LockedDyes')}else{@('DefaultDyes','LockedDyes')}
foreach($group in $groups){foreach($entry in @($section.$group)){
 $dye=$inv.GetDyeFromIndex($entry.GetDyeIndex());if(!$dye){continue}
 $channel=$inv.GetChannelHashFromIndex($entry.GetChannelIndex())
 $label=$a.GetType('Tiger.Schema.Dye').GetMethod('GetChannelName').Invoke($null,@($channel))
 $dyes[$label]=$dye
 $reference=$dyeReferenceTag.TagData.ArtDyeReferences.ElementAt($dyeReferenceTag.GetReader(),[int]$entry.GetDyeIndex())
 $binding=@{group=$group;channel=$label;channel_hash=[uint32]$channel.Hash32;channel_index=[int]$entry.GetChannelIndex();dye_index=[int]$entry.GetDyeIndex();art_dye_hash=[uint32]$reference.ArtDyeHash.Hash32;dye_manifest_hash=[uint32]$reference.DyeManifestHash.Hash32;dye_tag=[string]$dye.Hash}
 $dyeBindings+=,$binding;$selectedDyeBindings[$label]=$binding
}}
$template=Get-Content -LiteralPath (Join-Path $CharmDirectory 'Exporters/blender_api_template.py') -Raw
$dyeRows=@();$ordinal=0
$labels=@('Weapon1','Weapon2','Weapon3')
if($DyeChannelsFromInventory -and $Action -eq 'shader-dyes'){
 $labels=@($selectedDyeBindings.Values|Where-Object {$_.channel -match '^(Sparrow|Ship|Ghost)'}|Sort-Object channel_index|ForEach-Object {$_.channel})
 if($labels.Count -ne 9){throw "Expected nine collection channels, found $labels"}
}elseif($DyeChannelsFromInventory){
 $labels=@($selectedDyeBindings.Values|Sort-Object channel_index|ForEach-Object {$_.channel})
 if($labels.Count -ne 3){throw 'Collection material requires exactly three ordered native dye channels'}
}
if(!$DyeChannelsFromInventory -and $Action -eq 'shader-dyes' -and $dyes.ContainsKey('ArmorPlate')){$labels+=@('ArmorPlate','ArmorSuit','ArmorCloth')}
foreach($label in $labels){
 $ordinal++;$dye=$dyes[$label]
 if(!$dye){throw "Source dye channel missing: $label"}
 $info=$dye.GetDyeInfo();$fields=@{}
 foreach($field in $info.GetType().GetFields()){
  $v=$field.GetValue($info);$fields[$field.Name]=@($v.X,$v.Y,$v.Z,$v.W)
  $attribute=@($field.CustomAttributes)[0];if(!$attribute){continue}
  $placeholder=[string]$attribute.ConstructorArguments[0].Value
  foreach($axis in @('X','Y','Z','W')){$template=$template.Replace("$placeholder$ordinal.$axis",$v.$axis.ToString('R',[Globalization.CultureInfo]::InvariantCulture))}
 }
 $textures=@($dye.TagData.Pixel.Value.EnumerateTextures())
 foreach($t in $textures){$dest=Join-Path $OutputDirectory ('textures/'+$t.Texture.Hash);if(!(Test-Path ($dest+'.png'))){Save-WeaponTexture $t.Texture $dest 0}}
 $template=$template.Replace("DiffMap$ordinal",$textures[0].Texture.Hash.ToString()+'.png').Replace("NormMap$ordinal",$textures[1].Texture.Hash.ToString()+'.png')
 $textureRows=@($textures|ForEach-Object { $path=Join-Path $OutputDirectory ('textures/'+$_.Texture.Hash+'.png');@{tag=[string]$_.Texture.Hash;file=('textures/'+$_.Texture.Hash+'.png');sha256=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash;srgb=$_.Texture.IsSrgb();format=[string]$_.Texture.TagData.GetFormat();width=$_.Texture.Width;height=$_.Texture.Height;dimension=[string]$_.Texture.GetDimension()}})
 $stages=@{}
 foreach($stageName in @('Pixel','Vertex')){
  $stage=$dye.TagData.$stageName.Value
  $samplers=@();$samplerIndex=0
  foreach($sampler in $stage.EnumerateSamplers()){
   if($sampler){$desc=$sampler.Sampler;$samplers+=@{index=$samplerIndex;tag=[string]$sampler.Hash;filter=[int]$desc.Filter;address_u=[int]$desc.AddressU;address_v=[int]$desc.AddressV;address_w=[int]$desc.AddressW;mip_bias=$desc.MipLODBias;min_lod=$desc.MinLOD;max_lod=$desc.MaxLOD}}
   $samplerIndex++
  }
  $stages[$stageName]=@{cbuffer=@($stage.GetCBuffer()|ForEach-Object {,@($_.X,$_.Y,$_.Z,$_.W)});buffer_slot=$stage.CBufferSlot;bytecode=@($stage.TFX_Bytecode|ForEach-Object {$_.Value});tfx_constants=@($stage.TFX_Bytecode_Constants|ForEach-Object {,@($_.Vec.X,$_.Vec.Y,$_.Vec.Z,$_.Vec.W)});samplers=$samplers;vector4_container=[string]$stage.Vector4Container;textures=@($stage.EnumerateTextures()|ForEach-Object {@{slot=$_.TextureIndex;tag=[string]$_.Texture.Hash}})}
 }
 $dyeRows+=@{channel=$label;hash=[string]$dye.Hash;locked=($selectedDyeBindings[$label].group -eq 'LockedDyes');source_binding=$selectedDyeBindings[$label];fields=$fields;textures=@($textures|ForEach-Object {[string]$_.Texture.Hash});texture_sources=$textureRows;stages=$stages}
}
$template=$template.Replace('OUTPUTPATH','Textures').Replace('SHADERNAMEENUM','mountaintop_native')
Set-Content -LiteralPath (Join-Path $OutputDirectory 'native_shader.py') -Value $template -Encoding utf8
ConvertTo-Json -InputObject $dyeRows -Depth 8|Set-Content -LiteralPath (Join-Path $OutputDirectory 'dyes.json') -Encoding utf8
@{schema=1;strategy='DESTINY2_LATEST';game=$GameDirectory;inventory_hash=$InventoryHash;inventory_tag=[string]$item.Hash;name=$inv.GetItemName($item);mode=$Action;all_bindings=$dyeBindings;weapon_dyes=$dyeRows}|ConvertTo-Json -Depth 12|Set-Content -LiteralPath (Join-Path $OutputDirectory 'dye_source.json') -Encoding utf8
Write-Output "DYES $($dyeRows.Count)"
