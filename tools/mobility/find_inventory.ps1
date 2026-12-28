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
$items=@($all|Where-Object {$inv.GetItemType($_) -match 'Vehicle|Sparrow|Emote'})
$rows=@()
foreach($item in $items){$rows+=@{name=$inv.GetItemName($item);type=$inv.GetItemType($item);tag=[string]$item.Hash;inventory_hash=$item.TagData.InventoryItemHash.Hash32}}
$null=New-Item -ItemType Directory -Force -Path 'E:/A1/mobility/research'
ConvertTo-Json -InputObject @($rows) -Depth 6|Set-Content 'E:/A1/mobility/research/types.json' -Encoding utf8
Write-Output "Items $($rows.Count)"
$rows|Select-Object -First 15|ConvertTo-Json -Compress
foreach($item in @($all|Where-Object {$inv.GetItemName($_) -match '^(Point|Salute|City Dance)$'})){
 $hash=$item.TagData.InventoryItemHash
 try{$pattern=$inv.GetPatternEntityFromHash($hash);Write-Output ("PATTERN "+$inv.GetItemName($item)+" hash="+$hash+" pattern="+$pattern.Hash+" global="+$inv.GetPatternGlobalTagId($item))}catch{Write-Output $_.Exception.Message}
}
