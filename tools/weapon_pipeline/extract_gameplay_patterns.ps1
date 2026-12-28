# Resolve inventory -> native sandbox pattern. Content groups are not stat groups.
if(!$TagList){throw 'gameplay-patterns requires a decimal inventory list'}
$raw=Join-Path $OutputDirectory 'raw';$null=New-Item -ItemType Directory -Force -Path $raw
$table=$inv.GetType().GetField('_sandboxPatternGlobalTagIdTag',[Reflection.BindingFlags]'NonPublic,Instance').GetValue($inv)
$path=Join-Path $raw ($table.Hash.ToString()+'.bin')
[IO.File]::WriteAllBytes($path,$table.GetData($false))
$rows=@()
foreach($text in (Get-Content -LiteralPath $TagList|Select-Object -Unique)){
 if($text -notmatch '^[1-9][0-9]{0,9}$'){throw 'Invalid weapon inventory hash'}
 $hash=$a.GetType('Tiger.TigerHash').GetConstructor(@([uint32])).Invoke(@([uint32]$text))
 $item=$inv.GetInventoryItem($hash)
 if(!$item -or $item.TagData.InventoryItemHash.Hash32 -ne [uint32]$text){throw "Missing native weapon $text"}
 $global=$inv.GetPatternGlobalTagId($item);$content=$inv.GetWeaponContentGroupHash($item)
 if(!$global -or $global.Hash32 -in @(0,[uint32]::MaxValue)){throw "Missing native pattern for $text"}
 $itemPath=Join-Path $raw ($item.Hash.ToString()+'.bin')
 [IO.File]::WriteAllBytes($itemPath,$item.GetData($false))
 $rows+=@{inventory_hash=[uint32]$text;inventory_tag=$item.Hash.ToString();inventory_sha256=(Get-FileHash -LiteralPath $itemPath -Algorithm SHA256).Hash;pattern_global_id=$global.ToString();content_group=$content.ToString()}
}
@{schema=1;strategy='DESTINY2_LATEST';identity_resolver='Charm Investment.GetPatternGlobalTagId';pattern_table=@{tag=$table.Hash.ToString();sha256=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash;row_schema='808052AE'};weapons=@($rows)}|ConvertTo-Json -Depth 8|Set-Content -LiteralPath (Join-Path $OutputDirectory 'manifest.json') -Encoding utf8
Write-Output "NATIVE_GAMEPLAY_PATTERNS $($rows.Count)"
