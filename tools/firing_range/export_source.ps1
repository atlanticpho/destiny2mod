param([string]$OutputDirectory='E:/destiny2mod-workspace/art/firing_range/source_24238629',[switch]$Geometry)
# Read-only source audit. Uses the installed latest-game decoder; never edits game packages.
$ErrorActionPreference='Stop'
$CharmDirectory='D:/download/Charm_Latest'
$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2'
$null=New-Item -ItemType Directory -Force $OutputDirectory
Add-Type -TypeDefinition @'
using System; using System.IO; using System.Reflection; using System.Runtime.Loader;
public class RangeAssetLoader:AssemblyLoadContext {
 readonly string root;
 public RangeAssetLoader(string path):base("RangeAssets",false){root=path;}
 protected override Assembly Load(AssemblyName n){var p=Path.Combine(root,n.Name+".dll");return File.Exists(p)?LoadFromAssemblyPath(p):null;}
 protected override IntPtr LoadUnmanagedDll(string n){var p=Path.Combine(root,n);return File.Exists(p)?LoadUnmanagedDllFromPath(p):IntPtr.Zero;}
}
'@
$ctx=[RangeAssetLoader]::new($CharmDirectory)
$a=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'Tiger.dll'))
$strategy=[Enum]::Parse($a.GetType('Tiger.TigerStrategy'),'DESTINY2_LATEST')
$null=$a.GetType('Tiger.Strategy').GetMethod('AddNewStrategy').Invoke($null,@($strategy,[string](Join-Path $GameDirectory 'packages'),$true))
foreach($name in @('Tiger.SchemaDeserializer','Tiger.PackageResourcer','Tiger.FileResourcer','Tiger.Schema.Hash64Map','Tiger.GlobalStrings','Tiger.Schema.Globals')){
 $t=$a.GetType($name);$setup=$t.BaseType.GetMethod('Setup');if(!$setup){$setup=$t.BaseType.GetMethod('LazyInit')};$null=$setup.Invoke($null,@())
}
function Hash($text){$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($text,16)))}
function Tag($schema,$text){$t=$a.GetType('Tiger.Tag`1').MakeGenericType($a.GetType('Tiger.Schema.'+$schema));$t.GetConstructor(@($a.GetType('Tiger.FileHash'),[bool])).Invoke(@((Hash $text),$true))}
function Singleton($name){$m=$a.GetType($name).GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1;$m.Invoke($null,@())}
function Save($name,$value){ConvertTo-Json -InputObject $value -Depth 24 -Compress|Set-Content (Join-Path $OutputDirectory $name) -Encoding utf8}
function Vec($v){,@([double]$v.X,[double]$v.Y,[double]$v.Z)}
function Quat($v){,@([double]$v.X,[double]$v.Y,[double]$v.Z,[double]$v.W)}
$pr=Singleton 'Tiger.PackageResourcer'
$index=Get-Content (Join-Path $OutputDirectory 'package_index.json') -Raw|ConvertFrom-Json
$activities=@()
foreach($p in ($index.package|Sort-Object -Unique)){
 $packageId=[Convert]::ToUInt16(($p -split '_')[-2],16)
 foreach($entry in $pr.GetPackage($packageId).GetAllActivities()){$activities+=@{hash=[string]$entry.TagHash;name=$entry.Name;class=[string]$entry.TagClassHash}}
}
Save 'activities.json' $activities
$schemaReport=@()
foreach($typeName in @('Tiger.Schema.MapTransform','Tiger.Schema.SMapDataEntry','Tiger.Schema.SStaticMeshInstanceTransform','Tiger.Schema.Activity.DESTINY2_BEYONDLIGHT_3402.Activity')){
 $t=$a.GetType($typeName)
 if($t){$schemaReport+=@{type=$typeName;fields=@($t.GetFields()|ForEach-Object {$_.ToString()});methods=@($t.GetMethods([Reflection.BindingFlags]'Public,Instance,DeclaredOnly')|ForEach-Object {$_.ToString()})}}
}
Save 'decoder_schema.json' $schemaReport
try {
 $fr=Singleton 'Tiger.FileResourcer'
 Save 'file_reader_methods.json' @($fr.GetType().GetMethods()|Where-Object {$_.Name -match 'GetFile|Schema|Interface'}|ForEach-Object {$_.ToString()})
 Save 'activity_types.json' @($a.GetTypes()|Where-Object {$_.FullName -match 'Activity' -and $_.Name -eq 'Activity'}|ForEach-Object {@{type=$_.FullName;constructors=@($_.GetConstructors()|ForEach-Object {$_.ToString()})}})
 $method=$fr.GetType().GetMethods()|Where-Object {$_.Name -eq 'GetFileInterface' -and $_.GetParameters()[0].ParameterType -eq $a.GetType('Tiger.FileHash')}|Select-Object -First 1
 $activity=$method.MakeGenericMethod($a.GetType('Tiger.Schema.Activity.IActivity')).Invoke($fr,@((Hash '80B03CF2'),$true,$false))
 Save 'activity_bubbles.json' @($activity.EnumerateBubbles()|ForEach-Object {@{name=$_.Name;bubble=[string]$_.ChildMapReference.Hash}})
}catch{Save 'activity_decode_error.json' @{error=$_.Exception.ToString()}}
$bubbles=@()
foreach($r in $index|Where-Object reference -eq '80808701'){
 $tag=Tag 'SBubbleDefinition' $r.hash
 $maps=@()
 foreach($resource in $tag.TagData.MapResources){$map=$resource.MapContainer;$maps+=@{hash=[string]$map.Hash;tables=@($map.TagData.MapDataTables|ForEach-Object {[string]$_.MapDataTable.Hash})}}
 $bubbles+=@{hash=$r.hash;maps=$maps}
}
Save 'bubbles.json' $bubbles
$tables=@()
foreach($r in $index|Where-Object reference -eq '80809883'){
 $t=Tag 'SMapDataTable' $r.hash;$entries=@();$reader=$t.GetReader()
 try{foreach($e in $t.TagData.DataEntries){
  $resource=$e.DataResource.GetValue($reader)
  $transform=$e.Transfrom
  $entries+=@{entity=if($e.Entity){[string]$e.Entity.Hash}else{$null};transform=$transform;world_id=('{0:X16}' -f $e.WorldID);resource_type=if($resource){$resource.GetType().FullName}else{$null};static_parent=if($resource -and $resource.PSObject.Properties['StaticMapParent']){[string]$resource.StaticMapParent.Hash}else{$null}}
 }}finally{$reader.Dispose()}
 $tables+=@{hash=$r.hash;entries=$entries}
}
Save 'map_tables.json' $tables
$detail=[Enum]::Parse($a.GetType('Tiger.Schema.ExportDetailLevel'),'MostDetailed')
$maps=@();$meshes=@{};$failures=@()
foreach($r in $index|Where-Object reference -eq '808093AD'){
 $m=$a.GetType('Tiger.Schema.StaticMapData').GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@((Hash $r.hash)))
 $data=$m.TagData;$instances=@()
 foreach($count in $data.InstanceCounts){
  $mesh=$data.Statics[$count.StaticIndex].Static;$id=[string]$mesh.Hash
  for($i=$count.InstanceOffset;$i -lt $count.InstanceOffset+$count.InstanceCount;$i++){$v=$data.Instances[$i];$instances+=@{mesh=$id;index=$i;position=(Vec $v.Position);rotation=(Quat $v.Rotation);scale=[double]$v.Scale.X}}
  if($Geometry -and !$meshes.ContainsKey($id)){
   $path=Join-Path $OutputDirectory ('meshes/'+$id+'.json')
   if(Test-Path $path){$meshes[$id]=@{cached=$true};continue}
   try{
    $parts=@()
    foreach($part in $mesh.Load($detail)){
     $parts+=@{material=[string]$part.Material.Hash;lod=[string]$part.LodCategory;positions=@($part.VertexPositions|ForEach-Object {,(Vec $_)});uv=@($part.VertexTexcoords0|ForEach-Object {,@($_.X,$_.Y)});triangles=@($part.Indices|ForEach-Object {,@($_.X,$_.Y,$_.Z)});vertex_indices=@($part.VertexIndices)}
    }
    $null=New-Item -ItemType Directory -Force (Split-Path $path)
    Save ('meshes/'+$id+'.json') @{hash=$id;parts=$parts}
    $meshes[$id]=@{parts=$parts.Count};Write-Output "MESH $id parts=$($parts.Count)"
   }catch{$failures+=@{mesh=$id;error=$_.Exception.ToString()};Write-Output "FAILED $id $($_.Exception.Message)"}
  }
 }
 $maps+=@{hash=$r.hash;instances=$instances;mesh_count=$data.Statics.Count}
}
Save 'static_instances.json' $maps
if($Geometry){Save 'extraction_failures.json' $failures}
Write-Output "bubbles=$($bubbles.Count) tables=$($tables.Count) maps=$($maps.Count) meshes=$($meshes.Count) failures=$($failures.Count)"

