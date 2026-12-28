# Called inside charm_bridge's read-only Tiger loader. Original named font files.
$getter=$a.GetType('Tiger.PackageResourcer').GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$reader=$getter.Invoke($null,@())
$types=@($a.GetTypes()|Where-Object {$_.GetFields().Name -contains 'FontParents'})
if($types.Count -ne 1){throw "Ambiguous font container type: $($types.Count)"}
$type=$types[0]
$method=$reader.GetType().GetMethods()|Where-Object {$_.Name -eq 'GetAllHashes' -and $_.IsGenericMethod -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$hashes=$method.MakeGenericMethod($type).Invoke($reader,@())
$tagType=$a.GetType('Tiger.Tag`1').MakeGenericType($type)
$rows=@()
foreach($hash in $hashes){
 $container=$tagType.GetConstructor(@($a.GetType('Tiger.FileHash'),[bool])).Invoke(@($hash,$true))
 foreach($font in $container.TagData.FontParents){
  $parent=$font.FontParent;$name=$parent.TagData.FontName.Value
  if($name -notmatch '^destiny_symbols_[a-z0-9_]+\.otf$'){continue}
  $file=$parent.TagData.FontFile;$data=$file.GetData()
  $size=[int]$parent.TagData.FontFileSize
  if($size -le 0 -or $size -gt $data.Length){throw 'Font length outside native file'}
  $path=Join-Path $OutputDirectory $name
  [IO.File]::WriteAllBytes($path,$data[0..($size-1)])
  $rows+=@{container=[string]$hash;parent=[string]$parent.Hash;file=[string]$file.Hash;name=$name;size=$size;sha256=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash.ToLowerInvariant()}
 }
}
if(!$rows.Count){throw 'No original named symbol fonts found'}
@{strategy='DESTINY2_LATEST';game=$GameDirectory;fonts=$rows}|ConvertTo-Json -Depth 6|Set-Content -LiteralPath (Join-Path $OutputDirectory 'font-sources.json') -Encoding utf8
Write-Output "FONTS $($rows.Count)"
