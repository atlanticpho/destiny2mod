param([string]$Pattern='engram|glimmer|loot[_/]|material[_/].*pickup|pickup.*material',[string]$PackagePattern='sandbox|globals',[string]$OutputDirectory='E:/A1/loot/research',[string]$Strategy='DESTINY2_LATEST',[string]$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2')
$CharmDirectory='D:/download/Charm_Latest'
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

$null=New-Item -ItemType Directory -Force -Path "$OutputDirectory/raw"
$pt=$a.GetType('Tiger.PackageResourcer');$getter=$pt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$reader=$getter.Invoke($null,@());$rows=[Collections.Generic.List[object]]::new();$checked=0
foreach($entry in $reader.PackagePathsCache.GetAllPackagesMap().GetEnumerator()){
 if($entry.Value -notmatch $PackagePattern -or $entry.Value -match '_[a-z]{2}_[0-9a-f]{4}_'){continue}
 $package=$reader.GetPackage([uint16]$entry.Key)
 foreach($meta in $package.GetAllFileMetadata()){
  if($meta.Type -ne 8 -or $meta.Size -gt 2097152 -or $meta.Size -lt 12){continue}
  $bytes=$package.GetFileBytes($meta.Hash);$checked++
  $txt=[Text.Encoding]::ASCII.GetString($bytes)
  if($txt -notmatch $Pattern){continue}
  $strings=@([regex]::Matches($txt,'[ -~]{5,}')|ForEach-Object {$_.Value}|Where-Object {$_ -match $Pattern}|Select-Object -Unique)
  if(!$strings){continue}
  [IO.File]::WriteAllBytes("$OutputDirectory/raw/$($meta.Hash).bin",$bytes)
  $rows.Add(@{hash=[string]$meta.Hash;reference=('{0:X8}' -f $meta.Reference.Hash32);size=$bytes.Length;package=$entry.Value;strings=$strings})
 }
 Write-Output "SCANNED $($entry.Value) checked=$checked matches=$($rows.Count)"
}
ConvertTo-Json -InputObject $rows.ToArray() -Depth 5|Set-Content "$OutputDirectory/matches.json" -Encoding utf8
