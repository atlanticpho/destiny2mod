# Export native initial-plug references without treating UI perk rows as effects.
if(!$TagList){throw 'gameplay-plugs requires a decimal inventory list'}
$raw=Join-Path $OutputDirectory 'raw';$null=New-Item -ItemType Directory -Force -Path $raw
$statsPerksSchema=[Convert]::ToUInt32('80807381',16)
$map=$inv.GetType().GetField('_sandboxPerkMap2',[Reflection.BindingFlags]'NonPublic,Instance').GetValue($inv)
$mapPath=Join-Path $raw ($map.Hash.ToString()+'.bin')
[IO.File]::WriteAllBytes($mapPath,$map.GetData($false))
$rows=@()
foreach($text in (Get-Content -LiteralPath $TagList|Select-Object -Unique)){
 if($text -notmatch '^[1-9][0-9]{0,9}$'){throw 'Invalid plug inventory hash'}
 $hash=$a.GetType('Tiger.TigerHash').GetConstructor(@([uint32])).Invoke(@([uint32]$text))
 $plug=$inv.GetInventoryItem($hash)
 if(!$plug -or $plug.TagData.InventoryItemHash.Hash32 -ne [uint32]$text){throw "Missing native plug $text"}
 $pointers=@($plug.TagData.GetType().GetFields()|Where-Object {$_.FieldType.FullName -eq 'Tiger.ResourcePointer'}|ForEach-Object {$_.GetValue($plug.TagData)}|Where-Object {$_.ResourceClassHash -eq $statsPerksSchema})
 if($pointers.Count -gt 1){throw "Ambiguous native stats/perk owner for $text"}
 $pointer=if($pointers.Count){$pointers[0]}else{$null}
 $path=Join-Path $raw ($plug.Hash.ToString()+'.bin');[IO.File]::WriteAllBytes($path,$plug.GetData($false))
 $hasStats=$null -ne $pointer
 $rows+=@{inventory_hash=[uint32]$text;tag=$plug.Hash.ToString();sha256=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash;stats_perks_offset=$(if($hasStats){$pointer.AbsoluteOffset}else{$null});stats_perks_schema=$(if($hasStats){'80807381'}else{$null})}
}
@{schema=1;strategy='DESTINY2_LATEST';sandbox_perk_map=@{tag=$map.Hash.ToString();sha256=(Get-FileHash -LiteralPath $mapPath -Algorithm SHA256).Hash};plugs=@($rows)}|ConvertTo-Json -Depth 8|Set-Content -LiteralPath (Join-Path $OutputDirectory 'manifest.json') -Encoding utf8
Write-Output "NATIVE_GAMEPLAY_PLUGS $($rows.Count)"
