# Weapon sequence particle -> typed ModelContainer -> actual source mesh.
# Particle models are unskinned; Charm applies ModelScale/ModelTranslation in GetAllData.
$modelDir=Join-Path $OutputDirectory 'particle_models'
$null=New-Item -ItemType Directory -Force -Path $modelDir
$detail=[Enum]::Parse($a.GetType('Tiger.Schema.ExportDetailLevel'),'MostDetailed')
$rows=@()
foreach($tag in Get-Content -LiteralPath $TagList){
 if($tag -notmatch '^[0-9A-F]{8}$'){throw "Invalid particle hash $tag"}
 $hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
 $type=$a.GetType('Tiger.Tag`1').MakeGenericType($a.GetType('Tiger.Schema.Entity.SParticleSystem'))
 $particle=$type.GetConstructor(@($a.GetType('Tiger.FileHash'),[bool])).Invoke(@($hash,$true))
 $container=$particle.TagData.ModelContainer
 if(!$container){continue}
 $reader=$container.GetReader()
 try{
  foreach($entry in $container.TagData.Models.Enumerate($reader)){
   $model=$entry.Model;$parts=@()
   foreach($part in $model.Load($detail,$null,$false,$false)){
    $parts+=@{material=[string]$part.Material.Hash;positions=@($part.VertexPositions|ForEach-Object {,@($_.X,$_.Y,$_.Z)});normals=@($part.VertexNormals|ForEach-Object {,@($_.X,$_.Y,$_.Z)});uv=@($part.VertexTexcoords0|ForEach-Object {,@($_.X,$_.Y)});triangles=@($part.Indices|ForEach-Object {,@($_.X,$_.Y,$_.Z)});vertex_indices=@($part.VertexIndices)}
   }
   $rows+=@{particle=$tag;container=[string]$container.Hash;model=[string]$model.Hash;parts=$parts}
   Write-Output "PARTICLE_MODEL $tag $($model.Hash) parts=$($parts.Count)"
  }
 }finally{$reader.Dispose()}
}
ConvertTo-Json -InputObject @($rows) -Depth 15 -Compress|Set-Content (Join-Path $modelDir 'models.json') -Encoding utf8
