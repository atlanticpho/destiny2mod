param(
 [Parameter(Mandatory=$true)][string]$TagList,
 [Parameter(Mandatory=$true)][string]$SourceLock,
 [Parameter(Mandatory=$true)][string]$OutDir,
 [string]$CharmDir='D:/download/Charm_Latest'
)
$ErrorActionPreference='Stop'
Set-StrictMode -Version Latest
$lock=Get-Content -LiteralPath $SourceLock -Raw | ConvertFrom-Json
$dll=Join-Path $CharmDir 'Tiger.dll'
if((Get-FileHash -LiteralPath $dll -Algorithm SHA256).Hash.ToLowerInvariant() -ne $lock.tiger_sha256){throw 'Tiger.dll differs from source lock'}
if((Get-Item -LiteralPath (Join-Path $lock.game_path 'destiny2.exe')).VersionInfo.FileVersion -ne $lock.exe_version){throw 'Game version differs from source lock'}
if((Get-FileHash -LiteralPath (Join-Path $lock.game_path 'destiny2.exe') -Algorithm SHA256).Hash.ToLowerInvariant() -ne $lock.exe_sha256){throw 'Game executable hash differs from source lock'}
New-Item -ItemType Directory -Path $OutDir -Force | Out-Null
Add-Type -TypeDefinition @'
using System; using System.Reflection; using System.Runtime.Loader; using System.IO;
public class LatestSkillLoader:AssemblyLoadContext {
 readonly string root;
 public LatestSkillLoader(string r):base("LatestSkills",false){root=r;}
 protected override Assembly Load(AssemblyName n){var p=Path.Combine(root,n.Name+".dll");return File.Exists(p)?LoadFromAssemblyPath(p):null;}
 protected override IntPtr LoadUnmanagedDll(string n){var p=Path.Combine(root,n);return File.Exists(p)?LoadUnmanagedDllFromPath(p):IntPtr.Zero;}
}
'@
$ctx=[LatestSkillLoader]::new($CharmDir)
$a=$ctx.LoadFromAssemblyPath($dll)
$pt=$a.GetType('Tiger.DESTINY2_BEYONDLIGHT_3402.Package',$true)
$packages=@{}
$records=[Collections.Generic.List[object]]::new()
$failed=0
foreach($line in (Get-Content -LiteralPath $TagList)){
 if([string]::IsNullOrWhiteSpace($line) -or $line.StartsWith('#')){continue}
 if($line -notmatch '^[0-9A-Fa-f]{8}$'){throw "Invalid tag: $line"}
 $tag=$line.ToUpperInvariant();$hash=[Convert]::ToUInt32($tag,16)
 $packageId=([long]$hash-0x80800000L)-shr 13;$idx=[ushort]($hash-band 0x1fff)
 try{
  if(!$packages.ContainsKey($packageId)){
   $candidates=@($lock.package_files | Where-Object {$_.package_id -eq $packageId})
   $namespaces=@($candidates | Group-Object {($_.path -replace '_\d+\.pkg$','')})
   if($namespaces.Count -ne 1){throw "Package $packageId missing or localization ambiguous; select namespace explicitly"}
   $src=$candidates | Sort-Object patch -Descending | Select-Object -First 1
   # Tiger can read blocks from older patches; validate every frozen patch in
   # this namespace before asking it to resolve an entry.
   foreach($patchSource in $candidates){
    $patchHeader=[byte[]]::new(0x130);$patchStream=[IO.File]::OpenRead($patchSource.path)
    try{if($patchStream.Read($patchHeader,0,$patchHeader.Length) -ne $patchHeader.Length){throw 'Short patch header'}}finally{$patchStream.Dispose()}
    $patchHash=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($patchHeader)).ToLowerInvariant()
    if($patchHash -ne $patchSource.header_sha256 -or (Get-Item -LiteralPath $patchSource.path).Length -ne $patchSource.bytes){throw 'Required patch differs from source lock'}
    if($patchSource.PSObject.Properties['full_sha256'] -and (Get-FileHash -LiteralPath $patchSource.path -Algorithm SHA256).Hash.ToLowerInvariant() -ne $patchSource.full_sha256){throw 'Supplemental package full SHA differs from source lock'}
   }
   $header=[byte[]]::new(0x130);$stream=[IO.File]::OpenRead($src.path)
   try{if($stream.Read($header,0,$header.Length) -ne $header.Length){throw 'Short package header'}}finally{$stream.Dispose()}
   $h=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($header)).ToLowerInvariant()
   if($h -ne $src.header_sha256 -or (Get-Item -LiteralPath $src.path).Length -ne $src.bytes){throw 'Package differs from source lock'}
   $pkg=$pt.GetConstructor(@([string])).Invoke(@($src.path))
   $pm=$pkg.GetPackageMetadata()
   if($pm.Id -ne $packageId -or $pm.FileCount -ne $src.entries -or $pm.PatchId -ne $src.patch){throw 'Tiger metadata/header mismatch'}
   $packages[$packageId]=@{pkg=$pkg;src=$src}
  }
  $entry=$packages[$packageId];$pkg=$entry.pkg;$src=$entry.src
  $metadata=$pkg.GetFileMetadata($idx)
  if($metadata.Hash.Hash32 -ne $hash){throw 'Tiger tag identity mismatch'}
  $bytes=$pkg.GetFileBytes($idx)
  if($bytes.Length -ne $metadata.Size){throw 'Extracted length mismatch'}
  $dest=Join-Path $OutDir ($tag+'.bin')
  $sha=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes)).ToLowerInvariant()
  if((Test-Path -LiteralPath $dest) -and (Get-FileHash -LiteralPath $dest -Algorithm SHA256).Hash.ToLowerInvariant() -ne $sha){throw 'Existing raw file differs; use a new directory'}
  [IO.File]::WriteAllBytes($dest,$bytes)
  $records.Add([ordered]@{hash=$tag;status='extracted';class=('{0:X8}' -f $metadata.Reference.Hash32);type=$metadata.Type;subtype=$metadata.SubType;bytes=$bytes.Length;sha256=$sha;package=$src.path;patch=$src.patch;entry_index=$idx;source_version=$lock.exe_version;file=$dest})
 }catch{
  $failed++;$records.Add([ordered]@{hash=$tag;status='failed';error=$_.Exception.ToString()})
 }
}
$log=Join-Path $OutDir ('extraction_'+[DateTime]::UtcNow.ToString('yyyyMMddTHHmmssfff')+'.json')
ConvertTo-Json -InputObject @($records.ToArray()) -Depth 8 | Set-Content -LiteralPath $log -Encoding utf8
Write-Output "Requested $($records.Count); extracted $($records.Count-$failed); failed $failed; log $log"
if($failed -gt 0){exit 1}
