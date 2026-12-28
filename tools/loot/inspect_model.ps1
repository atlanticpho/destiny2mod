param([string]$EntityTag='80C31379',[string]$Component='80A5B709',[string]$OutputDirectory='E:/A1/loot')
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



$fh=$a.GetType('Tiger.FileHash').GetConstructor(@([string])).Invoke(@($EntityTag))
$entity=$a.GetType('Tiger.Schema.Entity.Entity').GetConstructor(@($a.GetType('Tiger.FileHash'),[bool])).Invoke(@($fh,$true))
$model=$entity.Model
$model.TagData|ConvertTo-Json -Depth 5|Set-Content "$OutputDirectory/model-fields.json" -Encoding utf8
$part=@($entity.Load([Enum]::Parse($a.GetType('Tiger.Schema.ExportDetailLevel'),'MostDetailed')))[0]
$part.GetType().GetFields()|ForEach-Object {$_.ToString()}
$part.GetType().GetProperties()|ForEach-Object {$_.ToString()}
$hash=$a.GetType('Tiger.FileHash').GetConstructor(@([string])).Invoke(@($Component))
$ctor=$a.GetType('Tiger.Schema.Entity.EntityComponent').GetConstructors()|Sort-Object {$_.GetParameters().Count}|Select-Object -First 1
$obj=if($ctor.GetParameters().Count -eq 2){$ctor.Invoke(@($hash,$true))}else{$ctor.Invoke(@($hash))}
$obj.GetUnk18().Unk38|ConvertTo-Json -Depth 8|Set-Content "$OutputDirectory/model-groups.json" -Encoding utf8
