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
$pt=$a.GetType('Tiger.PackageResourcer');$getter=$pt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$reader=$getter.Invoke($null,@());$rows=@();$checked=0
foreach($entry in $reader.PackagePathsCache.GetAllPackagesMap().GetEnumerator()){
 if($entry.Value -notmatch 'sandbox|globals'){continue};$package=$reader.GetPackage([uint16]$entry.Key)
 foreach($meta in $package.GetAllFileMetadata()){
  if($meta.Type -ne 8 -or $meta.Reference.Hash32 -ne 2155911942 -or $meta.Size -lt 512 -or $meta.Size -gt 20000){continue}
  $b=$package.GetFileBytes($meta.Hash);$checked++;$offset=24+[BitConverter]::ToInt64($b,24)
  if($offset -lt 4 -or $offset+200 -gt $b.Length){continue}
  $kind=[BitConverter]::ToUInt32($b,$offset-4);$count=0
  if($kind -eq 2155905502){$count=[BitConverter]::ToInt32($b,$offset+144)}
  if($kind -eq 2155907935){$count=[BitConverter]::ToInt32($b,$offset+184)}
  if($count -ne 72){continue}
  $dir=Join-Path $OutputDirectory 'raw';$null=New-Item -ItemType Directory -Force -Path $dir
  [IO.File]::WriteAllBytes((Join-Path $dir ($meta.Hash.ToString()+'.bin')),$b)
  $rows+=@{tag=[string]$meta.Hash;kind=('{0:X8}' -f $kind);size=$meta.Size};Write-Output ($meta.Hash.ToString()+" kind="+('{0:X8}' -f $kind))
 }
}
@{checked=$checked;matches=@($rows)}|ConvertTo-Json -Depth 4|Set-Content (Join-Path $OutputDirectory 'rig_candidates.json') -Encoding utf8
