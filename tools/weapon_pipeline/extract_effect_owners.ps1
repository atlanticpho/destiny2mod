# Typed per-inventory effect owners; no model or texture export.
$raw=Join-Path $OutputDirectory 'raw'
$null=New-Item -ItemType Directory -Force -Path $raw
$pm=$a.GetType('Tiger.PackageResourcer').GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$packageReader=$pm.Invoke($null,@())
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
 # This action is an explicit current-package refresh. Reusing an existing
 # output directory must not silently retain bytes from a previous game build.
 [IO.File]::WriteAllBytes($path,$obj.GetData())
 @{hash=$tag;sha256=(Get-FileHash $path -Algorithm SHA256).Hash;metadata=$packageReader.GetFileMetadata($obj.Hash)}|ConvertTo-Json -Depth 5|Set-Content (Join-Path $raw ($tag+'.json')) -Encoding utf8
}

function Add-EffectEntity($entity,$route){
 if(!$entity){return}
 $entityTag=[string]$entity.Hash
 if(!$entityRoutes.ContainsKey($entityTag)){
  $entityRoutes[$entityTag]=[Collections.Generic.List[object]]::new()
  $entitiesByTag[$entityTag]=$entity
 }
 $entityRoutes[$entityTag].Add($route)
}

$group=$inv.GetWeaponContentGroupHash($item)
$unnamed=$pattern.PatternAudioUnnamed.GetUnk18()
$entityRoutes=@{};$entitiesByTag=@{}
Save-Tag $pattern;Save-Tag $pattern.PatternAudioUnnamed
$matching=@($unnamed.PatternAudioGroups|Where-Object {$_.WeaponContentGroupHash.Equals($group)})
if(!$matching.Count){
 foreach($field in @('FallbackAudio1','FallbackAudio2','FallbackAudio3')){
  Add-EffectEntity $unnamed.$field @{source=[string]$pattern.PatternAudioUnnamed.Hash;field=$field;selection='fallback'}
 }
}
$entryIndex=-1
foreach($entry in $unnamed.PatternAudioGroups){
 $entryIndex++
 if(!$entry.WeaponContentGroupHash.Equals($group)){continue}
 $inner=$entry.Unk118.GetValue($pattern.PatternAudioUnnamed.Reader)
 if($inner){foreach($field in @('Unk08','Unk20','Unk38')){
  Add-EffectEntity $inner.$field @{source=[string]$pattern.PatternAudioUnnamed.Hash;entry_index=$entryIndex;field=('Unk118.'+$field);selection='content_group'}
 }}
 foreach($field in @('Unk60','Unk78','Unk90','UnkA8','UnkC0','UnkD8','AudioEntityParent','Unk130','Unk148','Unk1C0','Unk1D8','Unk248')){
  $ref=$entry.$field;if(!$ref){continue};Save-Tag $ref
  $cls=$packageReader.GetFileMetadata($ref.Hash).Reference.Hash32
  if($cls -in @(0x80806FA3L,0x80803463L)){
   $parent=Schema-Tag 'Tiger.Schema.Investment.S80806FA3' $ref.Hash
   $nested=Schema-Tag 'Tiger.Schema.Entity.S80802D09' $parent.TagData.EntityData;Save-Tag $nested
   foreach($child in @('Unk18','Unk30','Unk48','Unk60','Unk78','Unk90','UnkA8','UnkC0')){
    Add-EffectEntity $nested.TagData.$child @{source=[string]$pattern.PatternAudioUnnamed.Hash;entry_index=$entryIndex;field=$field;selection='content_group';parent=[string]$ref.Hash;parent_schema=('{0:X8}' -f $cls);entity_data=[string]$nested.Hash;entity_field=$child}
   }
  }elseif($cls -eq 0x80809AD8L){
   Add-EffectEntity (New-File 'Tiger.Schema.Entity.Entity' $ref.Hash) @{source=[string]$pattern.PatternAudioUnnamed.Hash;entry_index=$entryIndex;field=$field;selection='content_group'}
  }
  elseif($cls -ne 0x8080325AL){throw ('Unsupported weapon audio relation {0:X8}' -f $cls)}
 }
}

$effectOwners=@();$entityComponents=@()
foreach($entityTag in @($entitiesByTag.Keys|Sort-Object)){
 $e=$entitiesByTag[$entityTag]
 Save-Tag $e
 foreach($h in $e.Components){
  $comp=New-File 'Tiger.Schema.Entity.EntityComponent' $h;$body=$comp.GetUnk18()
  # Non-sequence components may own the trigger, object graph or host input.
  # Preserve them even when Charm does not expose their native body schema.
  Save-Tag $comp
  $entityComponents+=@{entity=$entityTag;component=[string]$h;body_type=$(if($body){$body.GetType().Name}else{$null});ownership_routes=@($entityRoutes[$entityTag].ToArray())}
  if(!$body -or $body.GetType().Name -ne 'S80808179'){continue}
  $effectOwners+=@{entity=$entityTag;component=[string]$h;schema='80808179';ownership_routes=@($entityRoutes[$entityTag].ToArray())}
 }
}
@{schema=2;inventory_hash=$InventoryHash;pattern=[string]$pattern.Hash;pattern_audio_unnamed=[string]$pattern.PatternAudioUnnamed.Hash;content_group=[string]$group;relation='selected PatternAudioUnnamed content-group entity references';owners=@($effectOwners);entity_components=@($entityComponents);event_semantics_verified=$false;host_attachment_verified=$false}|ConvertTo-Json -Depth 12|Set-Content (Join-Path $OutputDirectory 'effect_owners.json') -Encoding utf8
