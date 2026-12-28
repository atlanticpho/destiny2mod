# Original entity-owned plate transforms and constituent texture mip chains.
# This does not synthesize mip levels for a composed/resized texture plate.
. (Join-Path $PSScriptRoot 'export_texture_mips.ps1')
$dx=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'DirectXTexNet.dll'))
$null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path $CharmDirectory 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
$ft=$a.GetType('Tiger.FileHash');$et=$a.GetType('Tiger.Schema.Entity.Entity');$entities=@()
foreach($tag in Get-Content -LiteralPath $TagList) {
 if($tag -notmatch '^[0-9A-F]{8}$'){throw "Invalid plate entity: $tag"}
 $hash=$ft.GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
 $entity=$et.GetConstructor(@($ft,[bool])).Invoke(@($hash,$true))
 if(!$entity.ModelParent){throw "Missing model parent for plate entity: $tag"}
 $reader=$entity.ModelParent.GetReader()
 try{$body=$entity.ModelParent.TagData.Unk18.GetValue($reader)}finally{$reader.Dispose()}
 $plates=$body.TexturePlates;$rows=@()
 if($plates){foreach($key in @('AlbedoPlate','NormalPlate','GStackPlate','DyemapPlate')) {
  $plate=$plates.TagData.$key;if(!$plate){continue}
  $dimensions=$plate.GetPlateDimensions();$reader=$plate.GetReader();$transforms=@()
  try {foreach($row in $plate.TagData.PlateTransforms.Enumerate($reader)) {
   $texture=$row.Texture;$mips=Export-WeaponNativeMips $texture $OutputDirectory $dx
   $transforms+=@{texture=[string]$texture.Hash;translation=@($row.Translation.X,$row.Translation.Y);scale=@($row.Scale.X,$row.Scale.Y);width=[int]$texture.TagData.Width;height=[int]$texture.TagData.Height;format=[string]$texture.TagData.GetFormat();srgb=$texture.IsSrgb();native_mips=$mips}
  }}finally{$reader.Dispose()}
  $rows+=@{kind=$key;plate=[string]$plate.Hash;width=$dimensions.X;height=$dimensions.Y;transforms=$transforms}
 }}
 $entities+=@{entity=$tag;model=[string]$entity.Model.Hash;model_parent=[string]$entity.ModelParent.Hash;model_parent_sha256=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($entity.ModelParent.GetData())).ToLowerInvariant();texture_plates=$(if($plates){[string]$plates.Hash}else{$null});rows=$rows}
 Write-Output "SOURCE_PLATE_MIPS $tag plates=$($rows.Count)"
}
@{schema=1;strategy='DESTINY2_LATEST';entities=$entities}|ConvertTo-Json -Depth 20 | Set-Content -LiteralPath (Join-Path $OutputDirectory 'source-plate-mips.json') -Encoding utf8
