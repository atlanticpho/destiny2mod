# Runs in charm_bridge's isolated Tiger loader. All source package access is read-only.
$raw=Join-Path $OutputDirectory 'raw';$models=Join-Path $OutputDirectory 'models';$audio=Join-Path $OutputDirectory 'audio';$textures=Join-Path $OutputDirectory 'textures'
$pm=$a.GetType('Tiger.PackageResourcer').GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$packageReader=$pm.Invoke($null,@())
foreach($dir in @($raw,$models,$audio,$textures)){$null=New-Item -ItemType Directory -Force -Path $dir}
function New-File($type,$hash){
 if($hash -is [string]){$hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($hash,16)))}
 $t=$a.GetType($type);$ctor=$t.GetConstructors()|Sort-Object {$_.GetParameters().Count}|Select-Object -First 1
 if($ctor.GetParameters().Count -eq 2){return $ctor.Invoke(@($hash,$true))}
 return $ctor.Invoke(@($hash))
}
function Schema-Tag($type,$hash){
 $t=$a.GetType('Tiger.Tag`1').MakeGenericType($a.GetType($type))
 return $t.GetConstructor(@($a.GetType('Tiger.FileHash'),[bool])).Invoke(@($hash,$true))
}
function Save-Tag($obj){
 if(!$obj){return}
 $tag=$obj.Hash.ToString();$path=Join-Path $raw ($tag+'.bin')
 if(!(Test-Path -LiteralPath $path) -or !(Test-Path (Join-Path $raw ($tag+'.json')))){
  [IO.File]::WriteAllBytes($path,$obj.GetData())
  @{hash=$tag;sha256=(Get-FileHash $path -Algorithm SHA256).Hash;metadata=$packageReader.GetFileMetadata($obj.Hash)}|ConvertTo-Json -Depth 5|Set-Content (Join-Path $raw ($tag+'.json')) -Encoding utf8
 }
}
function Vec3($v){return ,@($v.X,$v.Y,$v.Z)}
function Vec4($v){return ,@($v.X,$v.Y,$v.Z,$v.W)}
function Describe($obj){
 $fields=@{}
 if(!$obj){return $fields}
 foreach($f in $obj.GetType().GetFields()){
  $v=$f.GetValue($obj)
  if($null -eq $v){$fields[$f.Name]=$null}
  elseif($v.Hash){$fields[$f.Name]=@{type=$v.GetType().FullName;hash=[string]$v.Hash}}
  elseif($v -is [ValueType] -or $v -is [string]){$fields[$f.Name]=[string]$v}
  else{$fields[$f.Name]=@{type=$v.GetType().FullName;count=$v.Count;value=[string]$v}}
 }
 return $fields
}
Save-Tag $item;Save-Tag $pattern
Save-Tag $pattern.Skeleton;Save-Tag $pattern.ControlRig
$componentRows=@()
foreach($h in $pattern.Components){
 $component=New-File 'Tiger.Schema.Entity.EntityComponent' $h;Save-Tag $component
 $head=$component.GetUnk10($false);$body=$component.GetUnk18()
 $componentRows+=@{hash=[string]$h;head=$(if($head){$head.GetType().FullName}else{'unknown'});body=$(if($body){$body.GetType().FullName}else{'unknown'});fields=(Describe $body)}
}
$componentRows|ConvertTo-Json -Depth 8|Set-Content (Join-Path $OutputDirectory 'components.json') -Encoding utf8
$bones=@($pattern.Skeleton.GetBoneNodes()|ForEach-Object {@{index=$_.Index;parent=$_.ParentNodeIndex;hash=[string]$_.Hash;name=$_.HashString;rotation=(Vec4 $_.DefaultObjectSpaceTransform.QuaternionRotation);position=(Vec3 $_.DefaultObjectSpaceTransform.Translation);scale=$_.DefaultObjectSpaceTransform.Scale}})
$bones|ConvertTo-Json -Depth 7|Set-Content (Join-Path $OutputDirectory 'skeleton.json') -Encoding utf8
$detail=[Enum]::Parse($a.GetType('Tiger.Schema.ExportDetailLevel'),'MostDetailed')
$dx=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'DirectXTexNet.dll'))
$null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path $CharmDirectory 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
$modelRows=@();$partMetadata=@();$modelMaterialTags=[Collections.Generic.HashSet[string]]::new()
. (Join-Path $PSScriptRoot 'extract_part_metadata.ps1')
. (Join-Path $PSScriptRoot 'source_detail_uv.ps1')
foreach($entity in $entities){
 Save-Tag $entity;Save-Tag $entity.Model;Save-Tag $entity.ModelParent
 foreach($componentHash in $entity.Components){Save-Tag (New-File 'Tiger.Schema.Entity.EntityComponent' $componentHash)}
 $entity.Skeleton=$pattern.Skeleton
 Save-WeaponTexturePlates $entity $OutputDirectory
 $nativeParts=Read-SourcePartMetadata $entity;$partMetadata+=$nativeParts
 $parts=@();foreach($part in $entity.Load($detail)){
  $identity=@($nativeParts | Where-Object {$_.part -eq $part.Index -and $_.stage -eq [string]$part.RenderStage -and $_.lod -eq [string]$part.LodCategory -and $_.material -eq [string]$part.Material.Hash})
  if($identity.Count -ne 1){throw "Ambiguous source part identity: $($entity.Hash)/$($part.Index)"}
  $tex=@();foreach($tx in $part.Material.Pixel.EnumerateTextures()){
   if(!$tx.Texture){continue}
   $dest=Join-Path $textures $tx.Texture.Hash.ToString()
   if(!(Test-Path ($dest+'.png'))){Save-WeaponTexture $tx.Texture $dest 0}
   $tex+=@{slot=$tx.TextureIndex;hash=[string]$tx.Texture.Hash;fields=(Describe $tx)}
  }
  Save-Tag $part.Material
  if($part.Indices.Count -gt 0){$null=$modelMaterialTags.Add(([string]$part.Material.Hash).ToUpperInvariant())}
  $parts+=@{index=$part.Index;group=$part.GroupIndex;dye_index=$part.GearDyeChangeColorIndex;alpha_clip=$part.bAlphaClip;render_stage=[string]$part.RenderStage;colours=@($part.VertexColours|ForEach-Object {Vec4 $_});colour_slots=@($part.VertexColourSlots|ForEach-Object {Vec4 $_});uv1=@($part.VertexTexcoords1|ForEach-Object {,@($_.X,$_.Y)});lod=[string]$part.LodCategory;material=[string]$part.Material.Hash;textures=$tex;positions=@($part.VertexPositions|ForEach-Object {Vec3 $_});normals=@($part.VertexNormals|ForEach-Object {Vec3 $_});tangents=@($part.VertexTangents|ForEach-Object {Vec4 $_});uv=@($part.VertexTexcoords0|ForEach-Object {,@($_.X,$_.Y)});triangles=@($part.Indices|ForEach-Object {Vec3 $_});vertex_indices=@($part.VertexIndices);weights=@($part.VertexWeights|ForEach-Object {@{indices=(Vec4 $_.WeightIndices);values=(Vec4 $_.WeightValues)}})}
  $parts[-1].source_part=$identity[0]
  $nativeUv=Get-SourceDetailUv $entity $part $identity[0].mesh
  $parts[-1].uv1=$nativeUv.uv
  $proof=@{};foreach($key in $nativeUv.Keys){if($key -ne 'uv'){$proof[$key]=$nativeUv[$key]}}
  $parts[-1].uv1_provenance=$proof
 }
 ConvertTo-Json -InputObject @($parts) -Depth 12 -Compress|Set-Content (Join-Path $models ($entity.Hash.ToString()+'.json')) -Encoding utf8
 $modelRows+=@{entity=[string]$entity.Hash;parts=$parts.Count;vertices=($parts|ForEach-Object {$_.positions.Count}|Measure-Object -Sum).Sum}
 Write-Output "MODEL $($entity.Hash) parts=$($parts.Count)"
}
ConvertTo-Json -InputObject @($partMetadata) -Depth 6|Set-Content (Join-Path $OutputDirectory 'part_visibility.json') -Encoding utf8
ConvertTo-Json -InputObject @($modelRows) -Depth 5|Set-Content (Join-Path $OutputDirectory 'models.json') -Encoding utf8
# Extract every drawn mesh material before any chart recipe needs it. Decals
# own their Pixel program/constants too, even when an opaque entity plate exists.
$modelMaterialTagList=Join-Path $OutputDirectory 'material_tags.txt'
@($modelMaterialTags|Sort-Object)|Set-Content -LiteralPath $modelMaterialTagList -Encoding ascii
if($modelMaterialTags.Count){Export-WeaponMaterialPrograms $modelMaterialTagList}
if($DyeChannelsFromInventory -and !$pattern.PatternAudio -and !$pattern.PatternAudioUnnamed){
 ConvertTo-Json -InputObject @()|Set-Content (Join-Path $OutputDirectory 'sounds.json') -Encoding utf8
 @{pattern=[string]$pattern.Hash;named_pattern_audio=$null;unnamed_pattern_audio=$null;scope='No weapon pattern audio slots. Collection component audio requires its own consumer.'}|ConvertTo-Json|Set-Content (Join-Path $OutputDirectory 'pattern-audio-boundary.json') -Encoding utf8
 Write-Output "EXTRACTED collection models=$($modelRows.Count) bones=$($bones.Count); no weapon audio slots"
 return
}
$group=$inv.GetWeaponContentGroupHash($item);$named=$pattern.PatternAudio.GetUnk18();$namedParent=$named.FallbackAudioGroup
foreach($row in $named.PatternAudioGroups){if($row.WeaponContentGroup1Hash.Equals($group)){$namedParent=$row.AudioGroup}}
$soundRows=@()
if($namedParent){
 Save-Tag $namedParent
 $namedTag=Schema-Tag 'Tiger.Schema.Entity.S80808C0D' $namedParent.TagData.EntityData;Save-Tag $namedTag
 foreach($event in $namedTag.TagData.Audio){foreach($sound in $event.Sounds){
  if(!$sound.Data -or $sound.Data.Hash32 -eq [uint32]::MaxValue -or $sound.Data.Hash32 -eq 0){continue}
  $s=New-File 'Tiger.Schema.Audio.WwiseSound' $sound.Data;Save-Tag $s
  $wems=@();foreach($wem in $s.TagData.Wems){
   if(!$wem){continue};Save-Tag $wem
   $dest=Join-Path $audio ($wem.Hash.ToString()+'.wem');[IO.File]::WriteAllBytes($dest,$wem.GetData())
   $wems+=$wem.Hash.ToString()
  }
  $soundRows+=@{event=[string]$event.WwiseEventHash;name=$sound.WwiseEventName.Value;sound=[string]$s.Hash;wems=$wems}
 }}
}
$unnamed=$pattern.PatternAudioUnnamed.GetUnk18();$audioEntities=@();$matching=@($unnamed.PatternAudioGroups|Where-Object {$_.WeaponContentGroupHash.Equals($group)})
if(!$matching.Count){$audioEntities+=@($unnamed.FallbackAudio1,$unnamed.FallbackAudio2,$unnamed.FallbackAudio3)|Where-Object {$null -ne $_}}
foreach($entry in $matching){
 $inner=$entry.Unk118.GetValue($pattern.PatternAudioUnnamed.Reader)
 if($inner){foreach($field in @('Unk08','Unk20','Unk38')){if($inner.$field){$audioEntities+=$inner.$field}}}
 foreach($field in @('Unk60','Unk78','Unk90','UnkA8','UnkC0','UnkD8','AudioEntityParent','Unk130','Unk148','Unk1C0','Unk1D8','Unk248')){
  $ref=$entry.$field;if(!$ref){continue};Save-Tag $ref
  $cls=$packageReader.GetFileMetadata($ref.Hash).Reference.Hash32
  if($cls -in @(0x80806FA3L,0x80803463L)){
   $parent=Schema-Tag 'Tiger.Schema.Investment.S80806FA3' $ref.Hash
   $nested=Schema-Tag 'Tiger.Schema.Entity.S80802D09' $parent.TagData.EntityData;Save-Tag $nested
   foreach($child in @('Unk18','Unk30','Unk48','Unk60','Unk78','Unk90','UnkA8','UnkC0')){if($nested.TagData.$child){$audioEntities+=$nested.TagData.$child}}
  }elseif($cls -eq 0x80809AD8L){$audioEntities+=New-File 'Tiger.Schema.Entity.Entity' $ref.Hash}
  elseif($cls -ne 0x8080325AL){throw ('Unsupported weapon audio relation {0:X8}' -f $cls)}
 }
}
$effectOwners=@()
foreach($e in $audioEntities){
 Save-Tag $e
 foreach($h in $e.Components){
  $comp=New-File 'Tiger.Schema.Entity.EntityComponent' $h;Save-Tag $comp;$body=$comp.GetUnk18()
  if(!$body -or $body.GetType().Name -ne 'S80808179'){continue}
  $effectOwners+=@{entity=[string]$e.Hash;component=[string]$h;schema='80808179'}
  foreach($node in @($body.Array1)+@($body.Array2)){
   $event=$node.Unk10.GetValue($comp.GetReader())
   if(!$event -or $event.GetType().Name -ne 'SSequenceAudioEvent' -or !$event.Sound){continue}
   $s=$event.Sound;Save-Tag $s;$wems=@()
   foreach($wem in $s.TagData.Wems){if(!$wem){continue};Save-Tag $wem;[IO.File]::WriteAllBytes((Join-Path $audio ($wem.Hash.ToString()+'.wem')),$wem.GetData());$wems+=$wem.Hash.ToString()}
   $soundRows+=@{entity=[string]$e.Hash;component=[string]$h;name=$s.TagData.GetSoundbank().GetNameFromBank();sound=[string]$s.Hash;wems=$wems;source_kind='unnamed_sequence'}
  }
 }
}
ConvertTo-Json -InputObject @($soundRows) -Depth 6|Set-Content (Join-Path $OutputDirectory 'sounds.json') -Encoding utf8
# Keep the normal production extraction on the same typed ownership path as
# the small refresh action. Audio traversal alone loses source slot identity
# and the non-sequence components which own native interfaces/host inputs.
. (Join-Path $PSScriptRoot 'extract_effect_owners.ps1')
Write-Output "EXTRACTED models=$($modelRows.Count) bones=$($bones.Count) named_events=$($soundRows.Count)"
