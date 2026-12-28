param([string]$OutputDirectory='E:/destiny2mod-workspace/research/runs/effigy-native-20261008/source/named-roots', [switch]$ScanClassNames)
$ErrorActionPreference='Stop'
$null=New-Item -ItemType Directory -Force -Path $OutputDirectory
$bootstrap=Join-Path $OutputDirectory 'bootstrap.txt'
Set-Content -LiteralPath $bootstrap -Value '80DE0CBD' -Encoding ascii
. (Join-Path $PSScriptRoot 'charm_bridge.ps1') -Action tags -TagList $bootstrap -OutputDirectory $OutputDirectory
$pt=$a.GetType('Tiger.PackageResourcer')
$getter=$pt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$reader=$getter.Invoke($null,@())
$named=$pt.GetField('_activityNames',[Reflection.BindingFlags]'NonPublic,Instance').GetValue($reader)
$matches=@($named.GetEnumerator()|Where-Object {$_.Value -match 'cradle|effigy|transmutation'})
$records=@()
foreach($entry in $matches){
 $hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([uint32]$entry.Key))
 $meta=$reader.GetFileMetadata($hash)
 $records+=@{name=$entry.Value;hash=$hash.ToString();schema=('{0:X8}' -f $meta.Reference.Hash32);size=$meta.Size}
 if($meta.Size -gt 16777216){continue}
 $path=Join-Path $OutputDirectory ('raw/'+$hash.ToString()+'.bin')
 [IO.File]::WriteAllBytes($path,[byte[]]$reader.GetFileData($hash))
 @{hash=$hash.ToString();name=$entry.Value;sha256=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash;metadata=$meta}|ConvertTo-Json -Depth 6|Set-Content ([IO.Path]::ChangeExtension($path,'.json')) -Encoding utf8
}
@{schema=1;strategy='DESTINY2_LATEST';name_regex='cradle|effigy|transmutation';total_named=$named.Count;matches=$records}|ConvertTo-Json -Depth 8|Set-Content (Join-Path $OutputDirectory 'named-roots.json') -Encoding utf8
Write-Output ($records|ConvertTo-Json -Depth 6)
if($ScanClassNames){
 $classes=@();$checked=0
 foreach($entry in $reader.PackagePathsCache.GetAllPackagesMap().GetEnumerator()){
  if($entry.Value -notmatch 'sandbox|globals'){continue}
  $package=$reader.GetPackage([uint16]$entry.Key)
  foreach($meta in $package.GetAllFileMetadata()){
   if($meta.Type -ne 8 -or $meta.Reference.Hash32 -ne 2155872256L -or $meta.Size -gt 2097152){continue}
   $checked++;$bytes=$package.GetFileBytes($meta.Hash);$plain=[Text.Encoding]::ASCII.GetString($bytes)
   if($plain -notmatch 'cradle|effigy|transmutation'){continue}
   $tag=$meta.Hash.ToString();$path=Join-Path $OutputDirectory ('raw/'+$tag+'.bin')
   [IO.File]::WriteAllBytes($path,$bytes)
   $digest=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash
   @{hash=$tag;sha256=$digest;metadata=$meta}|ConvertTo-Json -Depth 6|Set-Content ([IO.Path]::ChangeExtension($path,'.json')) -Encoding utf8
   $classes+=@{hash=$tag;size=$meta.Size;sha256=$digest;package=$entry.Value}
   Write-Output "CLASS $tag size=$($meta.Size)"
  }
 }
 @{schema=1;strategy='DESTINY2_LATEST';class_reference='80800000';package_pattern='sandbox|globals';string_regex='cradle|effigy|transmutation';checked=$checked;matches=$classes}|ConvertTo-Json -Depth 8|Set-Content (Join-Path $OutputDirectory 'class-name-roots.json') -Encoding utf8
 Write-Output "CLASSES searched=$checked matches=$($classes.Count)"
}
