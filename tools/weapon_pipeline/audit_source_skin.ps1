# Read-only extraction audit across each exposed source LOD policy.
if(!$InventoryHash -or !$TagList){throw 'skin-audit requires inventory skeleton and explicit entity list'}
$itemHash=$a.GetType('Tiger.TigerHash').GetConstructor(@([uint32])).Invoke(@($InventoryHash))
$ownedPattern=$inv.GetPatternEntityFromHash($itemHash)
if(!$ownedPattern){throw 'No owned pattern'}
$details=[Enum]::GetNames($a.GetType('Tiger.Schema.ExportDetailLevel'));$rows=@()
foreach($tag in (Get-Content -LiteralPath $TagList | Sort-Object -Unique)){
 if($tag -notmatch '^[0-9A-Fa-f]{8}$'){throw 'Invalid entity hash'}
 $h=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
 foreach($detailName in $details){
  $entity=$a.GetType('Tiger.Schema.Entity.Entity').GetConstructor(@($a.GetType('Tiger.FileHash'),[bool])).Invoke(@($h,$true))
  $entity.Skeleton=$ownedPattern.Skeleton;$detail=[Enum]::Parse($a.GetType('Tiger.Schema.ExportDetailLevel'),$detailName)
  $parts=@()
  foreach($part in $entity.Load($detail)){
   $bindings=@{};$positionW=@{}
   foreach($w in $part.VertexWeights){
    foreach($axis in @('X','Y','Z','W')){
     if($w.WeightValues.$axis -gt 0){$key=[string][int]$w.WeightIndices.$axis;$bindings[$key]=1+[int]$bindings[$key]}
    }
   }
   foreach($v in $part.VertexPositions){$key=[string][Math]::Round($v.W*32767);$positionW[$key]=1+[int]$positionW[$key]}
   $parts+=@{part=$part.Index;group=$part.GroupIndex;lod=[string]$part.LodCategory;stage=[string]$part.RenderStage;vertices=$part.VertexPositions.Count;bone_weights=$bindings;position_w=$positionW;material=[string]$part.Material.Hash}
  }
  $rows+=@{entity=$tag;model=[string]$entity.Model.Hash;parent=[string]$entity.ModelParent.Hash;components=@($entity.Components|ForEach-Object {[string]$_});detail=$detailName;parts=$parts}
 }
}
@{inventory_hash=$InventoryHash;pattern=[string]$ownedPattern.Hash;skeleton=[string]$ownedPattern.Skeleton.Hash;entity_ownership_verified=$false;rows=$rows}|ConvertTo-Json -Depth 12|Set-Content -LiteralPath (Join-Path $OutputDirectory 'skin-audit.json') -Encoding utf8
Write-Output "SKIN_AUDIT detail_policies=$($details -join ',') rows=$($rows.Count)"
