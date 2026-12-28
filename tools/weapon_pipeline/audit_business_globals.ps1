param([string]$OutputDirectory='E:/destiny2mod-workspace/research/runs/business-rate-modifier-20261009/globals')
$ErrorActionPreference='Stop'
. (Join-Path $PSScriptRoot 'charm_bridge.ps1') -Action index -PackagePattern 'a^' -OutputDirectory $OutputDirectory
$rows=@()
foreach($owner in @($inv)){
 foreach($field in $owner.GetType().GetFields([Reflection.BindingFlags]'Public,NonPublic,Instance')){
  $v=$field.GetValue($owner);$row=@{owner=$owner.GetType().FullName;field=$field.Name;type=$field.FieldType.FullName;value_type=$(if($v){$v.GetType().FullName}else{$null})}
  if($v -and $v.GetType().GetField('Hash')){$row.hash=[string]$v.Hash}
  $rows+=,$row
 }
}
$gt=$a.GetType('Tiger.Schema.Globals');$getter=$gt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$g=$getter.Invoke($null,@())
foreach($field in $g.GetType().GetFields([Reflection.BindingFlags]'Public,NonPublic,Instance')){
 $v=$field.GetValue($g);$row=@{owner=$g.GetType().FullName;field=$field.Name;type=$field.FieldType.FullName;value_type=$(if($v){$v.GetType().FullName}else{$null})}
 if($v -and $v.PSObject.Properties.Name -contains 'Hash'){$row.hash=[string]$v.Hash}
 if($v -and $v.PSObject.Properties.Name -contains 'TagData'){
  $row.members=@($v.TagData.GetType().GetFields()|ForEach-Object {@{name=$_.Name;type=$_.FieldType.FullName;value=[string]$_.GetValue($v.TagData)}})
 }
 $rows+=,$row
}
ConvertTo-Json -InputObject @($rows) -Depth 8|Set-Content -LiteralPath (Join-Path $OutputDirectory 'reflected-globals.json') -Encoding utf8
$defaults=@($g.GlobalChannelDefaults.GetEnumerator()|ForEach-Object {@{key=('{0:X8}' -f $_.Key.Hash32);value=@($_.Value.X,$_.Value.Y,$_.Value.Z,$_.Value.W)}})
@{strategy='DESTINY2_LATEST';source=[string]$g.RenderGlobals.TagData.GlobalChannelDefaults.Hash;declared_defaults=$defaults}|ConvertTo-Json -Depth 6|Set-Content -LiteralPath (Join-Path $OutputDirectory 'channel-defaults.json') -Encoding utf8
$nativeTables=@()
foreach($fieldName in @('_sandboxPatternAssignmentsTag','_sandboxPatternGlobalTagIdTag')){
 $table=$inv.GetType().GetField($fieldName,[Reflection.BindingFlags]'Public,NonPublic,Instance').GetValue($inv)
 $bytes=$table.GetData($false);[IO.File]::WriteAllBytes((Join-Path $OutputDirectory ($table.Hash.ToString()+'.bin')),$bytes)
 $nativeTables+=@{field=$fieldName;hash=[string]$table.Hash;size=$bytes.Length;fields=@($table.TagData.GetType().GetFields()|ForEach-Object {@{name=$_.Name;type=$_.FieldType.FullName;value=[string]$_.GetValue($table.TagData)}})}
}
$nativeTables|ConvertTo-Json -Depth 6|Set-Content -LiteralPath (Join-Path $OutputDirectory 'pattern-tables.json') -Encoding utf8
$plugPatterns=@()
foreach($plugId in @([uint32]1853177948,[uint32]3755070117)){
 $h=$a.GetType('Tiger.TigerHash').GetConstructor(@([uint32])).Invoke(@($plugId));$item=$inv.GetInventoryItem($h)
 $p=@{inventory_hash=$plugId;inventory_tag=[string]$item.Hash}
 try{$p.pattern_global_id=[string]$inv.GetPatternGlobalTagId($item)}catch{$p.pattern_global_error=$_.Exception.Message}
 try{$entity=$inv.GetPatternEntityFromHash($h);$p.entity=[string]$entity.Hash;if($entity){$p.components=@($entity.Components|ForEach-Object {[string]$_})}}catch{$p.entity_error=$_.Exception.Message}
 $plugPatterns+=,$p
}
$plugPatterns|ConvertTo-Json -Depth 6|Set-Content -LiteralPath (Join-Path $OutputDirectory 'plug-patterns.json') -Encoding utf8
Write-Output ('GLOBAL_FIELDS '+$rows.Count)
