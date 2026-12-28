# Search shared UI/global structured resources independently of weapon overrides.
# Labels locate candidates only; they do not establish a weapon/state binding.
$getter=$a.GetType('Tiger.PackageResourcer').GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$reader=$getter.Invoke($null,@());$rows=@();$checked=0;$scannedBytes=0L
$raw=Join-Path $OutputDirectory 'raw';$null=New-Item -ItemType Directory -Force -Path $raw
foreach($entry in $reader.PackagePathsCache.GetAllPackagesMap().GetEnumerator()){
 if($entry.Value -notmatch 'w64_(sr_ui|ui_|global)'){continue}
 $package=$reader.GetPackage([uint16]$entry.Key)
 foreach($meta in $package.GetAllFileMetadata()){
  if($meta.Type -notin @(8,16) -or $meta.Size -lt 16 -or $meta.Size -gt 2097152){continue}
  $bytes=$package.GetFileBytes($meta.Hash);$checked++;$scannedBytes+=$bytes.Length
  $text=[Text.Encoding]::UTF8.GetString($bytes)
  $matches=[regex]::Matches($text,('(?i)[\x20-\x7e]{0,100}(?:'+$HudLabelPattern+')[\x20-\x7e]{0,100}'))
  if(!$matches.Count){continue}
  $tag=$meta.Hash.ToString();$path=Join-Path $raw ($tag+'.bin');[IO.File]::WriteAllBytes($path,$bytes)
  $rows+=@{tag=$tag;reference=('{0:X8}' -f $meta.Reference.Hash32);package=$entry.Value;size=$bytes.Length;sha256=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash.ToLowerInvariant();labels=@($matches|ForEach-Object {$_.Value}|Select-Object -Unique)}
 }
}
@{schema=1;strategy='DESTINY2_LATEST';files_checked=$checked;bytes_checked=$scannedBytes;candidates=@($rows);state_binding_verified=$false;texture_binding_verified=$false;method='Shared UI/global typed data label search; candidate evidence only'}|ConvertTo-Json -Depth 8|Set-Content (Join-Path $OutputDirectory 'shared_hud_candidates.json') -Encoding utf8
Write-Output "SHARED_HUD scanned=$checked candidates=$($rows.Count) bytes=$scannedBytes"
