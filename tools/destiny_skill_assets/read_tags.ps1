param(
    [Parameter(Mandatory=$true)][string]$TagList,
    [Parameter(Mandatory=$true)][string]$OutputDirectory,
    [string]$GameDirectory='E:/OLDD2/111',
    [string]$CharmDirectory='D:/download/Charm_Latest'
)
$ErrorActionPreference='Stop'
# Reuse the installed, working package library in an isolated loader. No install/config changes.
Add-Type -TypeDefinition @'
using System; using System.Reflection; using System.Runtime.Loader; using System.IO;
public class GuardianAssetLoader:AssemblyLoadContext {
 private readonly string root;
 public GuardianAssetLoader(string path):base("GuardianAssets",false){root=path;}
 protected override Assembly Load(AssemblyName n){var p=Path.Combine(root,n.Name+".dll");return File.Exists(p)?LoadFromAssemblyPath(p):null;}
 protected override IntPtr LoadUnmanagedDll(string n){var p=Path.Combine(root,n);return File.Exists(p)?LoadUnmanagedDllFromPath(p):IntPtr.Zero;}
}
'@
$ctx=[GuardianAssetLoader]::new($CharmDirectory)
$assembly=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'Tiger.dll'))
$strategyType=$assembly.GetType('Tiger.Strategy')
$strategy=[Enum]::Parse($assembly.GetType('Tiger.TigerStrategy'),'DESTINY2_SHADOWKEEP_2999')
$packageDirectory=Join-Path $GameDirectory 'packages'
$null=$strategyType.GetMethod('AddNewStrategy').Invoke($null,@($strategy,[string]$packageDirectory,$true))
$schema=$assembly.GetType('Tiger.SchemaDeserializer')
$null=$schema.BaseType.GetMethod('Setup').Invoke($null,@())
$packageType=$assembly.GetType('Tiger.DESTINY2_SHADOWKEEP_2601.Package')
$null=New-Item -ItemType Directory -Force -Path $OutputDirectory
$packages=@{}; $count=0
$tags = @(Get-Content -LiteralPath $TagList | ForEach-Object { $_.Trim().ToUpperInvariant() } | Where-Object { $_ } | Select-Object -Unique)
# Reject sentinels before writing any output from this batch.
foreach($tag in $tags){
    if($tag -notmatch '^[0-9A-F]{8}$' -or $tag -eq 'FFFFFFFF' -or [Convert]::ToUInt32($tag,16) -lt 0x80800000L){throw "Invalid package tag: $tag"}
}
foreach($tagText in $tags){
    $tag=$tagText.Trim().ToUpperInvariant()
    if(!$tag){continue}
    if($tag -notmatch '^[0-9A-F]{8}$'){throw "Invalid tag: $tag"}
    $hash=[Convert]::ToUInt32($tag,16)
    if($hash -lt 0x80800000L){throw "Not a package tag: $tag"}
    $pidValue=($hash-0x80800000L)-shr 13
    $index=[ushort]($hash-band 0x1fff)
    if(!$packages.ContainsKey($pidValue)){
        $candidates=Get-ChildItem -LiteralPath $packageDirectory -Filter ('*_{0:x4}_*.pkg' -f $pidValue)
        $latest=$candidates | Sort-Object @{Expression={$_.Name -notmatch '_(en|fr|de|es|it|ja|ko|pl|ru|pt|zh|zhs|cht)_'};Descending=$true},@{Expression={$_.Name -match '_en_'};Descending=$true},@{Expression={ [int]($_.BaseName.Split('_')[-1]) };Descending=$true},@{Expression={$_.Name};Descending=$true} | Select-Object -First 1
        if(!$latest){throw "Package missing for $tag"}
        $packages[$pidValue]=@{reader=$packageType.GetConstructor(@([string])).Invoke(@([string]$latest.FullName));path=$latest.FullName}
    }
    $selected=$packages[$pidValue];$reader=$selected.reader
    $meta=$reader.GetFileMetadata($index);$bytes=$reader.GetFileBytes($index)
    [IO.File]::WriteAllBytes((Join-Path $OutputDirectory ($tag+'.bin')),$bytes)
    [ordered]@{hash=$tag;package=$selected.path;bytes=$bytes.Length;metadata=$meta} | ConvertTo-Json -Depth 5 | Set-Content -Encoding utf8 -LiteralPath (Join-Path $OutputDirectory ($tag+'.json'))
    $count++
    if($count%1000 -eq 0){Write-Output "Extracted $count tags"}
}
Write-Output "Extracted $count tags into $OutputDirectory"
