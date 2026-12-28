param([string]$OutputDirectory='E:/destiny2mod-workspace/art/firing_range/source_24238629/all_color_materials')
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

$TagList='E:/destiny2mod-workspace/art/firing_range/source_24238629/all_materials.txt'
$SharedTextureDirectory='E:/A1/firing_range_colors/textures'
Push-Location $CharmDirectory
try { . 'E:/destiny2mod-template-1.21.10/tools/weapon_pipeline/extract_materials.ps1' } finally { Pop-Location }
