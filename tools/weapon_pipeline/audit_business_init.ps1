param([string]$OutputDirectory='E:/destiny2mod-workspace/research/runs/business-rate-modifier-20261009/init-attached-review')
$ErrorActionPreference='Stop'
. (Join-Path $PSScriptRoot 'charm_bridge.ps1') -Action index -PackagePattern 'a^' -OutputDirectory $OutputDirectory
$pt=$a.GetType('Tiger.PackageResourcer');$getter=$pt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$reader=$getter.Invoke($null,@());$results=[Collections.Generic.List[object]]::new();$seen=0;$parsed=0;$nonBkhd=0;$chunkCounts=@{};$packages=[Collections.Generic.List[object]]::new()
foreach($entry in $reader.PackagePathsCache.GetAllPackagesMap().GetEnumerator()){
 $package=$reader.GetPackage([uint16]$entry.Key);$count=0
 foreach($meta in $package.GetAllFileMetadata()){
  if($meta.Type -ne 26 -or $meta.SubType -ne 6){continue}
  $count++;$seen++;$bytes=$package.GetFileBytes($meta.Hash)
  if($bytes.Length -lt 8 -or [Text.Encoding]::ASCII.GetString($bytes,0,4) -ne 'BKHD'){$nonBkhd++;continue};$parsed++
  $chunks=@();$hasStmg=$false
  for($at=0;$at+8 -le $bytes.Length;){
   $kind=[Text.Encoding]::ASCII.GetString($bytes,$at,4);$size=[BitConverter]::ToUInt32($bytes,$at+4)
   if([long]$at+8+$size -gt $bytes.Length){throw "Invalid original bank $($meta.Hash) at $at"}
   $chunks+=@{id=$kind;offset=$at;size=$size};$chunkCounts[$kind]++;if($kind -eq 'STMG'){$hasStmg=$true};$at+=8+$size
  }
  if($hasStmg){
   $path=Join-Path $OutputDirectory ($meta.Hash.ToString()+'.bnk');[IO.File]::WriteAllBytes($path,$bytes)
   $results.Add(@{tag=[string]$meta.Hash;package=$entry.Value;reference=('{0:X8}' -f $meta.Reference.Hash32);sha256=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash;chunks=$chunks})
   Write-Output "STMG $($meta.Hash) $($bytes.Length) $($entry.Value)"
  }
 }
 if($count){$packages.Add(@{package=$entry.Value;bank_count=$count})}
}
@{strategy='DESTINY2_LATEST';checked_banks=$seen;parsed_bkhd_banks=$parsed;non_bkhd_entries=$nonBkhd;chunk_counts=$chunkCounts;packages=$packages.ToArray();stmg_banks=$results.ToArray()}|ConvertTo-Json -Depth 8|Set-Content -LiteralPath (Join-Path $OutputDirectory 'init-stmg-discovery.json') -Encoding utf8
Write-Output "BANKS $seen PARSED $parsed NON_BKHD $nonBkhd STMG $($results.Count)"
