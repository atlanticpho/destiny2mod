param(
 [Parameter(Mandatory=$true)][string]$OutputDirectory,
 [switch]$FindOwners,
 [string]$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2',
 [string]$CharmDirectory='E:/destiny2mod-workspace/toolchains/charm/v3.3.8/runtime'
)
# Camera-track metadata only. No texture/model export and no package-content search.
$ErrorActionPreference='Stop'
Add-Type -TypeDefinition @'
using System; using System.Reflection; using System.Runtime.Loader; using System.IO;
public class ThirdPersonCameraLoader:AssemblyLoadContext {
 readonly string root;
 public ThirdPersonCameraLoader(string r):base("ThirdPersonCamera",false){root=r;}
 protected override Assembly Load(AssemblyName n){var p=Path.Combine(root,n.Name+".dll");return File.Exists(p)?LoadFromAssemblyPath(p):null;}
 protected override IntPtr LoadUnmanagedDll(string n){var p=Path.Combine(root,n);return File.Exists(p)?LoadUnmanagedDllFromPath(p):IntPtr.Zero;}
 public static int[] References(byte[] b,System.Collections.Generic.HashSet<uint> targets){
  var found=new System.Collections.Generic.List<int>();
  for(int o=0;o+4<=b.Length;o+=4)if(targets.Contains(BitConverter.ToUInt32(b,o)))found.Add(o);
  return found.ToArray();
 }
}
'@
$out=[IO.Path]::GetFullPath($OutputDirectory)
$null=New-Item -ItemType Directory -Path $out -Force
$ctx=[ThirdPersonCameraLoader]::new($CharmDirectory)
$a=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'Tiger.dll'))
$strategy=[Enum]::Parse($a.GetType('Tiger.TigerStrategy'),'DESTINY2_LATEST')
$null=$a.GetType('Tiger.Strategy').GetMethod('AddNewStrategy').Invoke($null,@($strategy,[string](Join-Path $GameDirectory 'packages'),$true))
foreach($name in @('Tiger.SchemaDeserializer','Tiger.PackageResourcer')){
 $t=$a.GetType($name);$method=$t.BaseType.GetMethod('Setup');if(!$method){$method=$t.BaseType.GetMethod('LazyInit')};$null=$method.Invoke($null,@())
}
$pt=$a.GetType('Tiger.PackageResourcer')
$get=$pt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$reader=$get.Invoke($null,@())
$names=$pt.GetField('_activityNames',[Reflection.BindingFlags]'NonPublic,Instance').GetValue($reader)
$named=@($names.GetEnumerator()|Where-Object {$_.Value -match 'camera|third.person|sword'}|ForEach-Object {@{tag=('{0:X8}' -f $_.Key);name=$_.Value}})
$rows=[Collections.Generic.List[object]]::new()
foreach($entry in $reader.PackagePathsCache.GetAllPackagesMap().GetEnumerator()){
 if($entry.Value -notmatch 'sandbox|global|startup'){continue}
 $pkg=$reader.GetPackage([uint16]$entry.Key)
 foreach($meta in $pkg.GetAllFileMetadata()){
  if($meta.Reference.Hash32 -ne [Convert]::ToUInt32('80806074',16)){continue}
  if($meta.Size -gt 65536){throw 'Camera track exceeds its bounded source size'}
  $bytes=[byte[]]$pkg.GetFileBytes($meta.Hash)
  $dest=Join-Path $out ($meta.Hash.ToString()+'.bin')
  [IO.File]::WriteAllBytes($dest,$bytes)
  $rows.Add(@{tag=[string]$meta.Hash;schema='80806074';bytes=$bytes.Length;sha256=(Get-FileHash -LiteralPath $dest -Algorithm SHA256).Hash;package=$entry.Value})
 }
}
$owners=[Collections.Generic.List[object]]::new()
if($FindOwners){
 # Exact camera asset references in the shared ability/sword packages only.
 # Retain each matched source, rather than claiming ownership from adjacent IDs.
 $wanted=[Collections.Generic.HashSet[uint32]]::new()
 foreach($row in $rows){$null=$wanted.Add([Convert]::ToUInt32($row.tag,16))}
 $ownerDir=Join-Path $out 'owners';$null=New-Item -ItemType Directory -Path $ownerDir -Force
 foreach($entry in $reader.PackagePathsCache.GetAllPackagesMap().GetEnumerator()){
  if($entry.Value -notmatch 'sandbox_(012d|0217)|sandbox_weapons_0136'){continue}
  $pkg=$reader.GetPackage([uint16]$entry.Key)
  foreach($meta in $pkg.GetAllFileMetadata()){
   if($meta.Type -notin @(8,16) -or $meta.Size -lt 32 -or $meta.Size -gt 262144){continue}
   $bytes=[byte[]]$pkg.GetFileBytes($meta.Hash);$links=[Collections.Generic.List[object]]::new()
   foreach($offset in [ThirdPersonCameraLoader]::References($bytes,$wanted)){
    $value=[BitConverter]::ToUInt32($bytes,$offset);$links.Add(@{offset=$offset;track=('{0:X8}' -f $value)})
   }
   if(!$links.Count){continue}
   $dest=Join-Path $ownerDir ($meta.Hash.ToString()+'.bin');[IO.File]::WriteAllBytes($dest,$bytes)
   $owners.Add(@{tag=[string]$meta.Hash;schema=('{0:X8}' -f $meta.Reference.Hash32);bytes=$bytes.Length;
    sha256=(Get-FileHash -LiteralPath $dest -Algorithm SHA256).Hash;package=$entry.Value;links=$links.ToArray()})
  }
 }
}
@{schema=1;source_version=(Get-Item -LiteralPath (Join-Path $GameDirectory 'destiny2.exe')).VersionInfo.FileVersion;
 tiger_sha256=(Get-FileHash -LiteralPath (Join-Path $CharmDirectory 'Tiger.dll') -Algorithm SHA256).Hash;
 metadata_filter='80806074 in sandbox/global/startup packages';named=$named;tracks=$rows.ToArray();owners=$owners.ToArray()}|ConvertTo-Json -Depth 6|Set-Content -LiteralPath (Join-Path $out 'tracks.json') -Encoding utf8
Write-Output "Camera metadata: $($rows.Count) tracks; $($named.Count) named roots; $($owners.Count) bounded owner references"
