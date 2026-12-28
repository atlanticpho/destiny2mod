param(
 [ValidateSet('catalog','extract','tags','links','resolve64','index','dyes','findrefs','materials','reticles')][string]$Action='catalog',
 [string]$PackagePattern='sandbox_anims',
 [switch]$DumpFiles,
 [string]$TagList,
 [string]$SharedTextureDirectory,
 [string]$Name='The Mountaintop',
 [uint32]$InventoryHash=0,
 [string]$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2',
 [string]$CharmDirectory='D:/download/Charm_Latest',
 [string]$OutputDirectory='E:/A1/weapons/mountaintop/source'
)
$ErrorActionPreference='Stop'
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
if($Action -eq 'materials'){
 # Charm's shader decompiler resolves ThirdParty relative to the process cwd.
 # Resolve caller paths before entering Charm so this also works from the GUI.
 $OutputDirectory=[IO.Path]::GetFullPath($OutputDirectory)
 $TagList=[IO.Path]::GetFullPath($TagList)
 $previousDirectory=[Environment]::CurrentDirectory
 Push-Location -LiteralPath $CharmDirectory
 try {[Environment]::CurrentDirectory=(Get-Location).Path;. (Join-Path 'E:/destiny2mod-template-1.21.10/tools/weapon_pipeline' 'extract_materials.ps1')}
 finally {[Environment]::CurrentDirectory=$previousDirectory;Pop-Location}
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
   if($meta.Type -notin @(8,16) -or $meta.Size -lt 32 -or $meta.Size -gt 16777216){continue}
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
if($Action -eq 'tags'){. (Join-Path 'E:/destiny2mod-template-1.21.10/tools/weapon_pipeline' 'read_extra_tags.ps1');return}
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
 . (Join-Path 'E:/destiny2mod-template-1.21.10/tools/weapon_pipeline' 'read_extra_tags.ps1');return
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
 . (Join-Path 'E:/destiny2mod-template-1.21.10/tools/weapon_pipeline' 'read_extra_tags.ps1');return
}
if($InventoryHash){
 $hash=$a.GetType('Tiger.TigerHash').GetConstructor(@([uint32])).Invoke(@($InventoryHash))
 $items=@($inv.GetInventoryItem($hash))
}else{
 $all=$inv.GetInventoryItems().GetAwaiter().GetResult()
 $items=@($all | Where-Object { $inv.GetItemName($_) -eq $Name })
}
$rows=@()
foreach($item in $items){
 $hash=$item.TagData.InventoryItemHash
 $em=$inv.GetType().GetMethods()|Where-Object {$_.Name -eq 'GetEntitiesFromHash'}|Select-Object -First 1
 $entities=if($em.GetParameters()[0].ParameterType.Name -eq 'InventoryItem'){$inv.GetEntitiesFromHash($item)}else{$inv.GetEntitiesFromHash($hash)}
 $pattern=$inv.GetPatternEntityFromHash($hash)
 if(!$pattern){Write-Output "SKIP non-weapon item $($hash.Hash32)";continue}
 Write-Output "ITEM $($hash.Hash32) pattern=$($pattern.Hash)"
 $rows+=@{name=$inv.GetItemName($item);inventory_hash=$hash.Hash32;inventory_tag=[string]$item.Hash;pattern=[string]$pattern.Hash;content_group=[string]$inv.GetWeaponContentGroupHash($item);entities=@($entities|ForEach-Object {[string]$_.Hash});skeleton=[string]$pattern.Skeleton.Hash;control=[string]$pattern.ControlRig.Hash;resources=@($pattern.Components|ForEach-Object {$_.ToString()})}
}
@{strategy='DESTINY2_LATEST';game=$GameDirectory;items=$rows}|ConvertTo-Json -Depth 12|Set-Content -LiteralPath (Join-Path $OutputDirectory 'catalog.json') -Encoding utf8
Write-Output ($rows|ConvertTo-Json -Depth 6)
if($Action -eq 'dyes'){
 if(!$InventoryHash -or $rows.Count -ne 1){throw 'Dye extraction requires one explicit InventoryHash'}
 . (Join-Path 'E:/destiny2mod-template-1.21.10/tools/weapon_pipeline' 'extract_dyes.ps1')
}
if($Action -eq 'reticles'){
 if(!$InventoryHash -or $rows.Count -ne 1){throw 'Reticle extraction requires one inventory hash'}
 . (Join-Path 'E:/destiny2mod-template-1.21.10/tools/weapon_pipeline' 'extract_reticles.ps1')
}
if($Action -eq 'extract'){
 if(!$InventoryHash -or $rows.Count -ne 1){throw 'Extraction requires one explicit playable InventoryHash from catalog'}
 . (Join-Path 'E:/destiny2mod-template-1.21.10/tools/weapon_pipeline' 'extract_assets.ps1')
 . (Join-Path 'E:/destiny2mod-template-1.21.10/tools/weapon_pipeline' 'extract_dyes.ps1')
}
