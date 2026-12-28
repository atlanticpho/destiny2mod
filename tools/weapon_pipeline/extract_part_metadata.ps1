# Raw part identities and per-view flags. Used by extraction and cache migration.
function Read-SourcePartMetadata($entity) {
 $rows=@();$model=$entity.Model
 if(!$model){return ,$rows}
 $reader=$model.GetReader();$meshIndex=0
 try {
  foreach($mesh in $model.TagData.Meshes.Enumerate($reader)){
   $parts=@($mesh.Parts.Enumerate($reader));$ranges=$mesh.PartRangePerRenderStage
   for($stage=0;$stage -lt ($ranges.Count-1);$stage++){
    for($i=[int]$ranges[$stage];$i -lt [int]$ranges[$stage+1];$i++){
     $p=$parts[$i]
     $rows+=@{entity=[string]$entity.Hash;model=[string]$model.Hash;mesh=$meshIndex;part=$i;
      material=[string]$p.Material.Hash;stage=[string][Enum]::ToObject($a.GetType('Tiger.TfxRenderStage'),$stage);
      lod=[string]$p.LodCategory;flags=[int]$p.GetFlags();visibility_index=([int]$p.Unk16 -bor ([int]$p.Unk17 -shl 8))}
    }
   }
   $meshIndex++
  }
 } finally {$reader.Dispose()}
 return ,$rows
}
if($Action -eq 'part-metadata'){
 $rows=@()
 foreach($tag in (Get-Content -LiteralPath $TagList | Sort-Object -Unique)){
  if($tag -notmatch '^[0-9A-Fa-f]{8}$'){throw "Invalid entity hash: $tag"}
  $h=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
  $entity=$a.GetType('Tiger.Schema.Entity.Entity').GetConstructor(@($a.GetType('Tiger.FileHash'),[bool])).Invoke(@($h,$true))
  $rows+=Read-SourcePartMetadata $entity
 }
 ConvertTo-Json -InputObject @($rows) -Depth 6 | Set-Content (Join-Path $OutputDirectory 'part_visibility.json') -Encoding utf8
 Write-Output "PART_METADATA entities=$((Get-Content -LiteralPath $TagList | Sort-Object -Unique).Count) records=$($rows.Count)"
}
