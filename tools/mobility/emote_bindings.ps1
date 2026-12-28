param([string]$Pattern='engram|glimmer|loot[_/]|material[_/].*pickup|pickup.*material',[string]$PackagePattern='sandbox|globals',[string]$OutputDirectory='E:/A1/loot/research')
$CharmDirectory='D:/download/Charm_Latest';$Strategy='DESTINY2_LATEST';$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2'
$ErrorActionPreference='Stop'
Add-Type -TypeDefinition @'
using System; using System.IO; using System.Reflection; using System.Runtime.Loader;
public class LootAssetLoader:AssemblyLoadContext {
 private readonly string root;
 public LootAssetLoader(string path):base("LootAssets",false){root=path;}
 protected override Assembly Load(AssemblyName n){var p=Path.Combine(root,n.Name+".dll");return File.Exists(p)?LoadFromAssemblyPath(p):null;}
 protected override IntPtr LoadUnmanagedDll(string n){var p=Path.Combine(root,n);return File.Exists(p)?LoadUnmanagedDllFromPath(p):IntPtr.Zero;}
}
'@
$ctx=[LootAssetLoader]::new($CharmDirectory)
$a=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'Tiger.dll'))
$strategyValue=[Enum]::Parse($a.GetType('Tiger.TigerStrategy'),$Strategy)
$null=$a.GetType('Tiger.Strategy').GetMethod('AddNewStrategy').Invoke($null,@($strategyValue,[string](Join-Path $GameDirectory 'packages'),$true))
foreach($name in @('Tiger.SchemaDeserializer','Tiger.PackageResourcer','Tiger.FileResourcer','Tiger.Schema.Hash64Map','Tiger.GlobalStrings','Tiger.Schema.Globals')){
    $t=$a.GetType($name);$setup=$t.BaseType.GetMethod('Setup');if(!$setup){$setup=$t.BaseType.GetMethod('LazyInit')};$null=$setup.Invoke($null,@())
}



$t=$a.GetType('Tiger.Schema.Investment.Investment');$setup=$t.BaseType.GetMethod('Setup');if(!$setup){$setup=$t.BaseType.GetMethod('LazyInit')};$null=$setup.Invoke($null,@())
$get=$t.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$inv=$get.Invoke($null,@())
$all=@($inv.GetInventoryItems().GetAwaiter().GetResult())

$root='E:/A1/mobility/emotes/source';$null=New-Item -ItemType Directory -Force -Path ($root+'/raw')
$items=@($all|Where-Object {$inv.GetItemName($_) -match '^(Titan Wave|Titan Sit|Hunter Wave|Hunter Sit|Warlock Wave|Warlock Sit|Point|City Dance)$'})
$rows=@()
$map=$inv.GetType().GetField("_sortedArrangementHashmap",[Reflection.BindingFlags]"NonPublic,Instance").GetValue($inv)
$assignments=$inv.GetType().GetField("_entityAssignmentTag",[Reflection.BindingFlags]"NonPublic,Instance").GetValue($inv)
$assignmentBytes=$assignments.GetData()
foreach($item in $items){
 [IO.File]::WriteAllBytes(($root+'/raw/'+$item.Hash+'.bin'),$item.GetData())
 $row=@{name=$inv.GetItemName($item);tag=[string]$item.Hash;inventory_hash=$item.TagData.InventoryItemHash.Hash32;sections=@{}}
 foreach($field in $item.TagData.GetType().GetFields()){
  $v=$field.GetValue($item.TagData)
  if($v -and $v.GetType().Name -eq 'ResourcePointer'){
   try {$section=$v.GetValue($item.GetReader());$d=@{type=$section.GetType().FullName;fields=@{}};foreach($f in $section.GetType().GetFields()){$x=$f.GetValue($section);$d.fields[$f.Name]=@{type=$f.FieldType.FullName;value=[string]$x}};$row.sections[$field.Name]=$d}catch{}
  }
 }
 $art=$inv.GetArtArrangementHash($item).Hash32;$hits=@()
 for($o=0;$o -le $assignmentBytes.Length-32;$o+=4){if([BitConverter]::ToUInt32($assignmentBytes,$o) -eq $art){$hits+=$o}}
 if($hits.Count -eq 1){
  $o=$hits[0];$key=[BitConverter]::ToUInt32($assignmentBytes,$o+8)
  if($map.ContainsKey($key)){
   $parent=$map[$key];$data=$parent.GetData();$target=('{0:X8}' -f [BitConverter]::ToUInt32($data,8))
   $row.binding=@{art_hash=('{0:X8}' -f $art);assignment_table=[string]$assignments.Hash;assignment_offset=$o;assignment_hash=('{0:X8}' -f $key);parent=[string]$parent.Hash;data=$target}
   [IO.File]::WriteAllBytes(($root+'/raw/'+$parent.Hash+'.bin'),$data)
  }
 }
 $rows+=$row
}
ConvertTo-Json -InputObject @($rows) -Depth 8|Set-Content ($root+'/inventory_sections.json') -Encoding utf8
Write-Output 'Emote inventory sections extracted'

$rows|Where-Object {$_.binding}|ForEach-Object {$_.binding.data}|Sort-Object -Unique|Set-Content ($root+"/bound_emote_tags.txt")
