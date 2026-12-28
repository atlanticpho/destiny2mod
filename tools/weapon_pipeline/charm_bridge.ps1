param(
 [ValidateSet('catalog','extract','tags','links','resolve64','index','dyes','shader-dyes','render-globals','camera-globals','findrefs','materials','reticles','particle-models','entity-models','entity-plate-mips','detail-uv','hud-shared','hud-textures','hud-fonts','part-metadata','skin-audit','gameplay-plugs','gameplay-patterns','gameplay-components','effect-owners','audio-nodes','audio-media')][string]$Action='catalog',
 [string]$PackagePattern='sandbox_anims',
 [switch]$DumpFiles,
 [string]$TagList,
 [string]$SharedTextureDirectory,
 [string]$HudLabelPattern='reticle|crosshair|hip_fire|hipfire|sprint',
 [string]$Name='The Mountaintop',
 [uint32]$InventoryHash=0,
 [switch]$DyeChannelsFromInventory,
 [string]$CollectionActor,
 [string]$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2',
 [string]$CharmDirectory='D:/download/Charm_Latest',
 [string]$OutputDirectory='E:/A1/weapons/mountaintop/source'
)
$ErrorActionPreference='Stop'
. (Join-Path $PSScriptRoot 'export_texture_paths.ps1')
$null=New-Item -ItemType Directory -Force -Path $OutputDirectory
Add-Type -TypeDefinition @'
using System; using System.Reflection; using System.Runtime.Loader; using System.IO;
public class WeaponAssetLoader:AssemblyLoadContext {
 private readonly string root;
 public WeaponAssetLoader(string path):base("WeaponAssets",false){root=path;}
 protected override Assembly Load(AssemblyName n){var p=Path.Combine(root,n.Name+".dll");return File.Exists(p)?LoadFromAssemblyPath(p):null;}
 protected override IntPtr LoadUnmanagedDll(string n){var p=Path.Combine(root,n);return File.Exists(p)?LoadUnmanagedDllFromPath(p):IntPtr.Zero;}
}
public static class WeaponReferenceSearch {
 public static int[] Find(byte[] data,uint[] targets,System.Collections.Generic.IDictionary<ulong,uint> map){
  var wanted=new System.Collections.Generic.HashSet<uint>(targets);
  var result=new System.Collections.Generic.List<int>();
  for(int o=0;o+4<=data.Length;o+=4) {
   if(wanted.Contains(BitConverter.ToUInt32(data,o)))result.Add(o);
   else if(o+8<=data.Length && map.TryGetValue(BitConverter.ToUInt64(data,o),out uint target) && wanted.Contains(target))result.Add(o);
  }
  return result.ToArray();
 }
}
'@
$ctx=[WeaponAssetLoader]::new($CharmDirectory)
$a=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'Tiger.dll'))
$strategy=[Enum]::Parse($a.GetType('Tiger.TigerStrategy'),'DESTINY2_LATEST')
$null=$a.GetType('Tiger.Strategy').GetMethod('AddNewStrategy').Invoke($null,@($strategy,[string](Join-Path $GameDirectory 'packages'),$true))
foreach($nameType in @('Tiger.SchemaDeserializer','Tiger.PackageResourcer','Tiger.FileResourcer','Tiger.Schema.Hash64Map','Tiger.GlobalStrings','Tiger.Schema.Globals','Tiger.Schema.Investment.Investment')){
 $t=$a.GetType($nameType);if(!$t){throw "Missing Tiger type $nameType"}
 $setup=$t.BaseType.GetMethod('Setup');if(!$setup){$setup=$t.BaseType.GetMethod('LazyInit')}
 $null=$setup.Invoke($null,@())
 Write-Output "SETUP $nameType"
}
$get=$a.GetType('Tiger.Schema.Investment.Investment').GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$inv=$get.Invoke($null,@())
function Export-WeaponMaterialPrograms([string]$MaterialTagList){
 # Both full extraction and an explicit refresh use the same declared-stage
 # exporter. Charm resolves its shader decompiler relative to the process cwd.
 $OutputDirectory=[IO.Path]::GetFullPath($OutputDirectory)
 $TagList=[IO.Path]::GetFullPath($MaterialTagList)
 if($SharedTextureDirectory){$SharedTextureDirectory=[IO.Path]::GetFullPath($SharedTextureDirectory)}
 $previousDirectory=[Environment]::CurrentDirectory
 Push-Location -LiteralPath $CharmDirectory
 try {[Environment]::CurrentDirectory=(Get-Location).Path;. (Join-Path $PSScriptRoot 'extract_materials.ps1')}
 finally {[Environment]::CurrentDirectory=$previousDirectory;Pop-Location}
}
if($Action -eq 'camera-globals'){. (Join-Path $PSScriptRoot 'extract_camera_globals.ps1');return}
if($Action -eq 'render-globals'){. (Join-Path $PSScriptRoot 'extract_render_globals.ps1');return}
if($Action -eq 'gameplay-components'){. (Join-Path $PSScriptRoot 'extract_gameplay_components.ps1');return}
if($Action -eq 'gameplay-plugs'){. (Join-Path $PSScriptRoot 'extract_gameplay_plugs.ps1');return}
if($Action -eq 'gameplay-patterns'){. (Join-Path $PSScriptRoot 'extract_gameplay_patterns.ps1');return}
if($Action -eq 'part-metadata'){. (Join-Path $PSScriptRoot 'extract_part_metadata.ps1');return}
if($Action -eq 'detail-uv'){. (Join-Path $PSScriptRoot 'source_detail_uv.ps1');return}
if($Action -eq 'skin-audit'){. (Join-Path $PSScriptRoot 'audit_source_skin.ps1');return}
if($Action -eq 'particle-models'){. (Join-Path $PSScriptRoot 'extract_particle_models.ps1');return}
if($Action -eq 'entity-models'){. (Join-Path $PSScriptRoot 'extract_entity_models.ps1');return}
if($Action -eq 'entity-plate-mips'){. (Join-Path $PSScriptRoot 'extract_entity_plate_mips.ps1');return}
if($Action -eq 'hud-shared'){. (Join-Path $PSScriptRoot 'extract_shared_hud.ps1');return}
if($Action -eq 'hud-textures'){. (Join-Path $PSScriptRoot 'extract_hud_textures.ps1');return}
if($Action -eq 'hud-fonts'){. (Join-Path $PSScriptRoot 'extract_hud_fonts.ps1');return}
if($Action -in @('audio-nodes','audio-media')){. (Join-Path $PSScriptRoot 'extract_audio_dependencies.ps1');return}
if($Action -eq 'materials'){
 Export-WeaponMaterialPrograms $TagList
 return
}
if($Action -eq 'findrefs'){
 $pt=$a.GetType('Tiger.PackageResourcer');$getter=$pt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
 $reader=$getter.Invoke($null,@());$referenceMatches=[Collections.Generic.List[object]]::new();$checked=0
 $mt=$a.GetType('Tiger.Schema.Hash64Map');$mg=$mt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
 $hashMap=$mt.GetField('_map',[Reflection.BindingFlags]'NonPublic,Instance').GetValue($mg.Invoke($null,@()))
 [uint32[]]$targets=@(Get-Content -LiteralPath $TagList|ForEach-Object {[Convert]::ToUInt32($_,16)})
 foreach($entry in $reader.PackagePathsCache.GetAllPackagesMap().GetEnumerator()){
  if($entry.Value -notmatch $PackagePattern){continue}
  $package=$reader.GetPackage([uint16]$entry.Key)
  foreach($meta in $package.GetAllFileMetadata()){
   if($meta.Type -notin @(8,16) -or $meta.Size -lt 32 -or $meta.Size -gt 2097152){continue}
   $bytes=$package.GetFileBytes($meta.Hash);$checked++;$offsets=[WeaponReferenceSearch]::Find($bytes,$targets,$hashMap)
   if(!$offsets.Count){continue}
   $record=@{hash=[string]$meta.Hash;reference=('{0:X8}' -f $meta.Reference.Hash32);type=$meta.Type;size=$meta.Size;package=$entry.Value;links=@($offsets|ForEach-Object {$v=[BitConverter]::ToUInt32($bytes,$_);$width=4;if($targets -notcontains $v){$v=$hashMap[[BitConverter]::ToUInt64($bytes,$_)];$width=8};@{offset=$_;width=$width;target=('{0:X8}' -f $v)}})}
   $referenceMatches.Add($record);Write-Output "MATCH $($meta.Hash) hits=$($offsets.Count)"
   $dir=Join-Path $OutputDirectory 'raw';$null=New-Item -ItemType Directory -Force -Path $dir
   [IO.File]::WriteAllBytes((Join-Path $dir ($meta.Hash.ToString()+'.bin')),$bytes)
  }
 }
  @{checked=$checked;matches=$referenceMatches.ToArray()}|ConvertTo-Json -Depth 8|Set-Content (Join-Path $OutputDirectory 'reference_search.json') -Encoding utf8
 Write-Output "SEARCHED $checked tags; matches=$($referenceMatches.Count)";return
}
if($Action -eq 'index'){
 $pt=$a.GetType('Tiger.PackageResourcer');$getter=$pt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
 $reader=$getter.Invoke($null,@());$rows=[Collections.Generic.List[object]]::new()
 foreach($entry in $reader.PackagePathsCache.GetAllPackagesMap().GetEnumerator()){
  if($entry.Value -notmatch $PackagePattern){continue}
  $package=$reader.GetPackage([uint16]$entry.Key)
  foreach($meta in $package.GetAllFileMetadata()){
   $rows.Add(@{hash=[string]$meta.Hash;reference=('{0:X8}' -f $meta.Reference.Hash32);size=$meta.Size;type=$meta.Type;subtype=$meta.SubType;package=$entry.Value})
   if($DumpFiles){$dir=Join-Path $OutputDirectory 'raw';$null=New-Item -ItemType Directory -Force -Path $dir;$path=Join-Path $dir ($meta.Hash.ToString()+'.bin');if(!(Test-Path $path)){[IO.File]::WriteAllBytes($path,$package.GetFileBytes($meta.Hash))}}
  }
 }
 ConvertTo-Json -InputObject $rows.ToArray() -Depth 4 -Compress|Set-Content (Join-Path $OutputDirectory 'package_index.json') -Encoding utf8
 Write-Output "INDEXED $($rows.Count) files";return
}
if($Action -eq 'tags'){. (Join-Path $PSScriptRoot 'read_extra_tags.ps1');return}
if($Action -eq 'resolve64'){
 $mapType=$a.GetType('Tiger.Schema.Hash64Map');$getter=$mapType.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
 $map=$mapType.GetField('_map',[Reflection.BindingFlags]'NonPublic,Instance').GetValue($getter.Invoke($null,@()))
 $resolved=@();$targets=@()
 foreach($key in Get-Content -LiteralPath $TagList){
  if($key -notmatch '^[0-9A-F]{16}$'){throw "Invalid hash64 $key"}
  $value=[Convert]::ToUInt64($key,16)
  if(!$map.ContainsKey($value)){throw "Unresolved hash64 $key"}
  $target=('{0:X8}' -f $map[$value]);$targets+=$target;$resolved+=@{hash64=$key;target=$target}
 }
 ConvertTo-Json -InputObject @($resolved) -Depth 5|Set-Content (Join-Path $OutputDirectory 'resolved64.json') -Encoding utf8
 $TagList=Join-Path $OutputDirectory 'resolved64_targets.txt';$targets|Sort-Object -Unique|Set-Content $TagList
 . (Join-Path $PSScriptRoot 'read_extra_tags.ps1');return
}
if($Action -eq 'links'){
 $mapType=$a.GetType('Tiger.Schema.Hash64Map');$getter=$mapType.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
 $map=$mapType.GetField('_map',[Reflection.BindingFlags]'NonPublic,Instance').GetValue($getter.Invoke($null,@()))
 $links=@();$requested=[Collections.Generic.HashSet[string]]::new()
 foreach($tag in Get-Content -LiteralPath $TagList){
  $b=[IO.File]::ReadAllBytes((Join-Path $OutputDirectory ('raw/'+$tag+'.bin')))
  for($o=0;$o -le $b.Length-8;$o+=4){$v=[BitConverter]::ToUInt64($b,$o);if($map.ContainsKey($v)){
   $dest=('{0:X8}' -f $map[$v]);$links+=@{source=$tag;offset=$o;hash64=('{0:X16}' -f $v);target=$dest};$null=$requested.Add($dest)
  }}
 }
 ConvertTo-Json -InputObject @($links) -Depth 5|Set-Content (Join-Path $OutputDirectory 'hash64_links.json') -Encoding utf8
 $TagList=Join-Path $OutputDirectory 'hash64_requested.txt';Set-Content -LiteralPath $TagList -Value @($requested|Sort-Object) -Encoding ascii
 if(!$requested.Count){'[]'|Set-Content (Join-Path $OutputDirectory 'extra_tags.json') -Encoding utf8;Write-Output 'LINKS 0 hash64 targets';return}
 . (Join-Path $PSScriptRoot 'read_extra_tags.ps1');return
}
if($InventoryHash){
 $hash=$a.GetType('Tiger.TigerHash').GetConstructor(@([uint32])).Invoke(@($InventoryHash))
 $items=@($inv.GetInventoryItem($hash))
}else{
 $all=$inv.GetInventoryItems().GetAwaiter().GetResult()
 $items=@($all | Where-Object { $inv.GetItemName($_) -eq $Name })
}
. (Join-Path $PSScriptRoot 'extract_art_regions.ps1')
if($Action -eq 'shader-dyes'){
 if(!$InventoryHash -or $items.Count -ne 1 -or !$items[0]){throw 'Shader dye extraction requires one explicit InventoryHash'}
 $item=$items[0]
 . (Join-Path $PSScriptRoot 'extract_dyes.ps1')
 return
}
$rows=@()
foreach($item in $items){
 $hash=$item.TagData.InventoryItemHash
 $em=$inv.GetType().GetMethods()|Where-Object {$_.Name -eq 'GetEntitiesFromHash'}|Select-Object -First 1
 $entities=if($em.GetParameters()[0].ParameterType.Name -eq 'InventoryItem'){$inv.GetEntitiesFromHash($item)}else{$inv.GetEntitiesFromHash($hash)}
 $pattern=$inv.GetPatternEntityFromHash($hash)
 $collectionRig=$false
 if(!$pattern -and $DyeChannelsFromInventory){
  $owners=@($entities | Where-Object {$_.Skeleton})
  if($CollectionActor){
   if($CollectionActor -notmatch '^[0-9A-F]{8}$'){throw 'Invalid explicit collection actor'}
   $ft=$a.GetType('Tiger.FileHash');$et=$a.GetType('Tiger.Schema.Entity.Entity')
   $actorHash=$ft.GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($CollectionActor,16)))
   $actor=$et.GetConstructor(@($ft,[bool])).Invoke(@($actorHash,$true))
   if(!$actor.Skeleton){throw 'Configured MC collection actor has no native skeleton'}
   $owners=@($actor)
  }
  $rigs=@($owners | ForEach-Object {[string]$_.Skeleton.Hash} | Sort-Object -Unique)
  if($rigs.Count -ne 1){throw "Collection $($hash.Hash32) requires an unambiguous source-owned skeleton; found $($rigs.Count)"}
  $pattern=$owners[0];$collectionRig=$true
 }
 if(!$pattern){Write-Output "SKIP non-weapon item $($hash.Hash32)";continue}
 $allEntities=@($entities|ForEach-Object {[string]$_.Hash})
 $art=Read-WeaponArtRegions $inv $item
 if($art){$entities=$art.entities}
 Write-Output "ITEM $($hash.Hash32) pattern=$($pattern.Hash)"
 $rows+=@{collection_entity_rig=$collectionRig;art_regions=$(if($art){$art.metadata}else{$null});all_entities=$allEntities;name=$inv.GetItemName($item);inventory_hash=$hash.Hash32;inventory_tag=[string]$item.Hash;pattern=[string]$pattern.Hash;content_group=$(if($collectionRig){$null}else{[string]$inv.GetWeaponContentGroupHash($item)});entities=@($entities|ForEach-Object {[string]$_.Hash});skeleton=[string]$pattern.Skeleton.Hash;control=[string]$pattern.ControlRig.Hash;resources=@($pattern.Components|ForEach-Object {$_.ToString()})}
}
@{strategy='DESTINY2_LATEST';game=$GameDirectory;items=$rows}|ConvertTo-Json -Depth 12|Set-Content -LiteralPath (Join-Path $OutputDirectory 'catalog.json') -Encoding utf8
Write-Output ($rows|ConvertTo-Json -Depth 6)
if($Action -eq 'dyes'){
 if(!$InventoryHash -or $rows.Count -ne 1){throw 'Dye extraction requires one explicit InventoryHash'}
 . (Join-Path $PSScriptRoot 'extract_dyes.ps1')
}
if($Action -eq 'reticles'){
 if(!$InventoryHash -or $rows.Count -ne 1){throw 'Reticle extraction requires one inventory hash'}
 . (Join-Path $PSScriptRoot 'extract_reticles.ps1')
}
if($Action -eq 'extract'){
 if(!$InventoryHash -or $rows.Count -ne 1){throw 'Extraction requires one explicit playable InventoryHash from catalog'}
 . (Join-Path $PSScriptRoot 'extract_assets.ps1')
 . (Join-Path $PSScriptRoot 'extract_dyes.ps1')
}

if($Action -eq 'effect-owners'){
 if(!$InventoryHash -or $rows.Count -ne 1){throw 'Effect ownership requires one inventory hash'}
 . (Join-Path $PSScriptRoot 'extract_effect_owners.ps1')
}
