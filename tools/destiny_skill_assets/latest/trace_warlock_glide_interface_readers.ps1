param(
 [Parameter(Mandatory=$true)][string]$SourceLock,
 [Parameter(Mandatory=$true)][string]$Requests,
 [Parameter(Mandatory=$true)][string]$OutDir,
 [Parameter(Mandatory=$true)][string]$CharmDir
)
$ErrorActionPreference='Stop'
Set-StrictMode -Version Latest
$lock=Get-Content -LiteralPath $SourceLock -Raw | ConvertFrom-Json
$dll=Join-Path $CharmDir 'Tiger.dll'
if((Get-FileHash -LiteralPath $dll -Algorithm SHA256).Hash.ToLowerInvariant() -ne $lock.tiger_sha256){throw 'Tiger source lock differs'}
if((Get-FileHash -LiteralPath (Join-Path $lock.game_path 'destiny2.exe') -Algorithm SHA256).Hash.ToLowerInvariant() -ne $lock.exe_sha256){throw 'EXE source lock differs'}
Add-Type -TypeDefinition @'
using System; using System.Reflection; using System.Runtime.Loader; using System.IO;
public sealed class GlideReaderLoader:AssemblyLoadContext {
 readonly string root;
 public GlideReaderLoader(string r):base("GlideReader",false){root=r;}
 protected override Assembly Load(AssemblyName n){var p=Path.Combine(root,n.Name+".dll");return File.Exists(p)?LoadFromAssemblyPath(p):null;}
 protected override IntPtr LoadUnmanagedDll(string n){var p=Path.Combine(root,n);return File.Exists(p)?LoadUnmanagedDllFromPath(p):IntPtr.Zero;}
}
'@
$ctx=[GlideReaderLoader]::new($CharmDir)
$assembly=$ctx.LoadFromAssemblyPath($dll)
$type=$assembly.GetType('Tiger.DESTINY2_BEYONDLIGHT_3402.Package',$true)
$packages=@{}
$records=[Collections.Generic.List[object]]::new()
$matches=[Collections.Generic.List[object]]::new()
foreach($request in (Get-Content -LiteralPath $Requests -Raw | ConvertFrom-Json)){
 $hash=[Convert]::ToUInt32($request.tag,16)
 $pidValue=([long]$hash-0x80800000L)-shr 13
 if(!$packages.ContainsKey($pidValue)){
  $candidates=@($lock.package_files | Where-Object {$_.package_id -eq $pidValue})
  if(!$candidates.Count){throw "Package missing from scope: $pidValue"}
  foreach($candidate in $candidates){
   $header=[byte[]]::new(0x130);$stream=[IO.File]::OpenRead($candidate.path)
   try{if($stream.Read($header,0,$header.Length) -ne $header.Length){throw 'Short package header'}}finally{$stream.Dispose()}
   if([Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($header)).ToLowerInvariant() -ne $candidate.header_sha256 -or (Get-Item -LiteralPath $candidate.path).Length -ne $candidate.bytes){throw 'Package source lock differs'}
  }
  $selected=$candidates | Sort-Object patch -Descending | Select-Object -First 1
  $packages[$pidValue]=$type.GetConstructor(@([string])).Invoke(@($selected.path))
 }
 $pkg=$packages[$pidValue];$indexValue=[ushort]($hash-band 0x1fff)
 $metadata=$pkg.GetFileMetadata($indexValue)
 $expectedClass=if($request.PSObject.Properties['expected_class']){[Convert]::ToUInt32($request.expected_class,16)}else{[Convert]::ToUInt32('80809B23',16)}
 if($metadata.Hash.Hash32 -ne $hash -or $metadata.Reference.Hash32 -ne $expectedClass){throw ('Requested source class or identity changed: '+$request.tag+' actual='+$metadata.Hash.Hash32+' class='+$metadata.Reference.Hash32)}
 $bytes=$pkg.GetFileBytes($indexValue)
 $digest=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes)).ToLowerInvariant()
 if($request.PSObject.Properties['expected_sha256'] -and $digest -ne $request.expected_sha256){throw ('Current selected source changed: '+$request.tag)}
 $record=[ordered]@{tag=$request.tag;bytes=$bytes.Length;sha256=$digest}
 $records.Add($record)
 # Retain only actual descriptor rows owned by35F8. Other requested accessors
 # stay in memory and are represented by their identity/hash receipt only.
 $hit=$false
 for($at=0;$metadata.Reference.Hash32 -eq [Convert]::ToUInt32('80809B23',16) -and $at+8 -le $bytes.Length;$at+=8){
  if([BitConverter]::ToUInt32($bytes,$at) -eq [Convert]::ToUInt32('808035F8',16)){$hit=$true;break}
 }
 if($hit){
  [IO.File]::WriteAllBytes((Join-Path $OutDir ($request.tag+'.bin')),$bytes)
  $matches.Add($record)
 }
}
[ordered]@{scope='Explicit source-indexed interface resources or selected glide source hash comparisons; no generic content scan';requested=$records;matches=$matches} | ConvertTo-Json -Depth 10 | Set-Content -LiteralPath (Join-Path $OutDir 'interface-readers.json') -Encoding utf8
Write-Output ('GLIDE_READERS requested='+$records.Count+' matches='+$matches.Count)
