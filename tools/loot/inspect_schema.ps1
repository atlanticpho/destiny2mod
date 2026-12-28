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


foreach($t in $a.GetTypes()|Where-Object {$_.FullName -match 'Loot|Engram|Pickup|Glimmer|Schema.Globals'}){
 Write-Output ("TYPE "+$t.FullName)
 $t.GetFields()|ForEach-Object {Write-Output $_.ToString()}
 $t.GetMethods([Reflection.BindingFlags]'Public,DeclaredOnly,Static,Instance')|ForEach-Object {Write-Output $_.ToString()}
}
