param([string]$OutputDirectory='E:/destiny2mod-workspace/research/runs/divinity-world-cage-20261008/selected-pattern-fields',
 [string]$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2',
 [string]$CharmDirectory='D:/download/Charm_Latest')
# Read-only, exact inventory/content-group selection. Do not turn a field,
# resource owner or matching original label into a verified target-FX dispatch.
$ErrorActionPreference='Stop'
$OutputDirectory=[IO.Path]::GetFullPath($OutputDirectory)
. (Join-Path $PSScriptRoot 'charm_bridge.ps1') -Action catalog -InventoryHash 4103414242 -OutputDirectory $OutputDirectory -GameDirectory $GameDirectory -CharmDirectory $CharmDirectory
$group=$inv.GetWeaponContentGroupHash($item)
$unnamed=$pattern.PatternAudioUnnamed.GetUnk18()
$matching=@($unnamed.PatternAudioGroups|Where-Object {$_.WeaponContentGroupHash.Equals($group)})
if($matching.Count -ne 1){throw 'Divinity selected content-group row is not unique'}
function Inspect-Fields($obj,$reader){
 $result=@()
 foreach($field in $obj.GetType().GetFields([Reflection.BindingFlags]'Public,NonPublic,Instance')){
  $v=$field.GetValue($obj);$row=@{name=$field.Name;type=$field.FieldType.FullName;attributes=@($field.GetCustomAttributesData()|ForEach-Object {$_.ToString()})}
  if($null -ne $v){
   if($v.PSObject.Properties['Hash']){$row.hash=$v.Hash.ToString()}
   elseif($v.PSObject.Properties['Hash32']){$row.hash32=('{0:X8}' -f $v.Hash32)}
   elseif($v -is [ValueType] -or $v -is [string]){$row.value=[string]$v}
   if($v.GetType().FullName -eq 'Tiger.ResourcePointer'){
    $child=$v.GetValue($reader)
    if($child){$row.pointed_type=$child.GetType().FullName;$row.pointed_fields=Inspect-Fields $child $reader}
   }
  }
  $result+=$row
 }
 return $result
}
$fields=Inspect-Fields $matching[0] $pattern.PatternAudioUnnamed.Reader
@{inventory_hash=4103414242;pattern=[string]$pattern.Hash;content_group=[string]$group;selected_row_type=$matching[0].GetType().FullName;fields=@($fields);target_cage_dispatch_verified=$false;runtime_modified=$false}|ConvertTo-Json -Depth 18|Set-Content -LiteralPath (Join-Path $OutputDirectory 'selected-pattern-fields.json') -Encoding utf8
Write-Output "SELECTED_DIVINITY_FIELDS $($fields.Count)"
