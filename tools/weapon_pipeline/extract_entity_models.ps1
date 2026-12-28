# Explicit entity references, independent of a held weapon's loading-round rig.
$rows=@();$detail=[Enum]::Parse($a.GetType('Tiger.Schema.ExportDetailLevel'),'MostDetailed')
$type=$a.GetType('Tiger.Schema.Entity.Entity')
foreach($tag in Get-Content -LiteralPath $TagList){
 if($tag -notmatch '^[0-9A-F]{8}$'){throw "Invalid entity hash $tag"}
 $hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
 $ctor=$type.GetConstructors()|Sort-Object {$_.GetParameters().Count}|Select-Object -First 1
 $entity=if($ctor.GetParameters().Count -eq 2){$ctor.Invoke(@($hash,$true))}else{$ctor.Invoke(@($hash))}
 $parts=@()
 if($entity.Model){foreach($part in $entity.Load($detail)){
  $parts+=@{index=$part.Index;stage=[string]$part.RenderStage;material=[string]$part.Material.Hash;
   positions=@($part.VertexPositions|ForEach-Object {,@($_.X,$_.Y,$_.Z)});
   normals=@($part.VertexNormals|ForEach-Object {,@($_.X,$_.Y,$_.Z)});
   # Preserve the actual source colour stream for colour-driven vertex programs.
   # This is immutable geometry data, not a guessed gameplay/material input.
   colours=@($part.VertexColours|ForEach-Object {,@($_.X,$_.Y,$_.Z,$_.W)});
   uv=@($part.VertexTexcoords0|ForEach-Object {,@($_.X,$_.Y)});
   triangles=@($part.Indices|ForEach-Object {,@($_.X,$_.Y,$_.Z)});vertex_indices=@($part.VertexIndices)}
 }}
 $rows+=@{entity=$tag;model=$(if($entity.Model){[string]$entity.Model.Hash}else{$null});
   components=@($entity.Components|ForEach-Object {[string]$_});parts=$parts}
 Write-Output "ENTITY_MODEL $tag parts=$($parts.Count)"
}
ConvertTo-Json -InputObject @($rows) -Depth 15 -Compress|Set-Content (Join-Path $OutputDirectory 'entity_models.json') -Encoding utf8
