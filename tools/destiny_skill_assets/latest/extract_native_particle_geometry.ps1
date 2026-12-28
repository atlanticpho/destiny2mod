param([Parameter(Mandatory=$true)][string]$OutputDirectory,
 [Parameter(Mandatory=$true)][ValidatePattern('^[0-9A-F]{8}$')][string]$ModelTag)
$ErrorActionPreference='Stop'
$repo=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$lockPath='E:/destiny2mod-workspace/art/abilities/d2_skills_245048_20261010/source_lock_extended.json'
$frozen=Get-Content -LiteralPath $lockPath -Raw|ConvertFrom-Json
$toolPath=$PSCommandPath
if(Test-Path -LiteralPath $OutputDirectory){throw 'Fresh native-input output required'}
if((Get-FileHash -LiteralPath $frozen.tiger_path -Algorithm SHA256).Hash.ToLowerInvariant()-ne $frozen.tiger_sha256 -or
   (Get-FileHash -LiteralPath (Join-Path $frozen.game_path 'destiny2.exe') -Algorithm SHA256).Hash.ToLowerInvariant()-ne $frozen.exe_sha256){throw 'Source executable/Tiger lock differs'}
New-Item -ItemType Directory -Path $OutputDirectory|Out-Null
$empty=Join-Path $OutputDirectory 'empty.txt';[IO.File]::WriteAllText($empty,'')
. (Join-Path $repo 'tools/weapon_pipeline/charm_bridge.ps1') -Action tags -TagList $empty -OutputDirectory $OutputDirectory -GameDirectory $frozen.game_path -CharmDirectory (Split-Path -Parent $frozen.tiger_path)
$hashType=$a.GetType('Tiger.FileHash')
$hash=$hashType.GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($ModelTag,16)))
$model=$a.GetType('Tiger.Schema.Entity.EntityModel').GetConstructor(@($hashType)).Invoke(@($hash))
$detail=[Enum]::Parse($a.GetType('Tiger.Schema.ExportDetailLevel'),'MostDetailed')
$parts=@($model.Load($detail,$null,$false,$false))
$get=$a.GetType('Tiger.Schema.Globals').GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$globals=$get.Invoke($null,@())
$bufferRows=@();$partRows=@()
function Save-Buffer($buffer,$role){
 if(!$buffer){return}
 $tag=[string]$buffer.Hash;$header=$buffer.GetData();$hp=Join-Path $OutputDirectory ($tag+'_header.bin');[IO.File]::WriteAllBytes($hp,$header)
 $reader=$buffer.GetReferenceReader()
 try{$payload=$reader.ReadBytes([int]$reader.BaseStream.Length)}finally{$reader.Dispose()}
 $pp=Join-Path $OutputDirectory ($tag+'_payload.bin');[IO.File]::WriteAllBytes($pp,$payload)
 $script:bufferRows+=@{role=$role;header_tag=$tag;header_bytes=$header.Length;header_sha256=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($header)).ToLowerInvariant();payload_bytes=$payload.Length;payload_sha256=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($payload)).ToLowerInvariant();stride=$(if($role -ne 'indices'){$buffer.TagData.Stride}else{$null});header_file=$hp;payload_file=$pp}
}
foreach($part in $parts){
 $untransformed=$part.GetType().GetConstructor(@()).Invoke(@())
 $untransformed.VertexLayoutIndex=$part.VertexLayoutIndex
 $indices=[Collections.Generic.HashSet[uint]]::new()
 foreach($index in $part.VertexIndices){$null=$indices.Add($index)}
 $part.VertexBuffer0.ReadVertexDataFromLayout($untransformed,$indices,0)
 if($part.VertexBuffer1){$part.VertexBuffer1.ReadVertexDataFromLayout($untransformed,$indices,1)}
 $layout=$globals.InputLayouts[$part.VertexLayoutIndex];$elements=@()
 foreach($element in $layout.Elements){
  $fields=@{}
  foreach($field in $element.GetType().GetFields()){$fields[$field.Name]=[string]$field.GetValue($element)}
  foreach($property in $element.GetType().GetProperties()){
   if($property.GetIndexParameters().Count-eq 0){$fields[$property.Name]=[string]$property.GetValue($element)}
  }
  $elements+=@{type=$element.GetType().FullName;fields=$fields}
 }
 Save-Buffer $part.VertexBuffer0 'vertex0';Save-Buffer $part.VertexBuffer1 'vertex1';Save-Buffer $part.IndexBuffer 'indices'
 $partRows+=@{source_model=$ModelTag;source_material=[string]$part.Material.Hash;vertex_layout_index=$part.VertexLayoutIndex;input_layout=$elements;
  source_model_scale=@($model.Scale.X,$model.Scale.Y,$model.Scale.Z,$model.Scale.W);source_model_translation=@($model.Translation.X,$model.Translation.Y,$model.Translation.Z,$model.Translation.W);
  loader_vertex_scale=@($part.VertexScale.X,$part.VertexScale.Y,$part.VertexScale.Z);loader_vertex_offset=@($part.VertexOffset.X,$part.VertexOffset.Y,$part.VertexOffset.Z);
  loader_UV_transform=@($part.UVTransform.X,$part.UVTransform.Y,$part.UVTransform.Z,$part.UVTransform.W);
  positions=@($untransformed.VertexPositions|ForEach-Object {,@($_.X,$_.Y,$_.Z,$_.W)});normals=@($untransformed.VertexNormals|ForEach-Object {,@($_.X,$_.Y,$_.Z,$_.W)});
  UV0=@($untransformed.VertexTexcoords0|ForEach-Object {,@($_.X,$_.Y)});triangles=@($part.Indices|ForEach-Object {,@($_.X,$_.Y,$_.Z)});vertex_indices=@($part.VertexIndices);
  transforms_applied=$false;UV_flipped=$false;source_semantic_contract=@{POSITION0='native decoded source position, before model scale/translation';POSITION1='native decoded source UV, before model UV transform/V flip';POSITION2='native decoded source normal';cb1_rows_4_5_6='source model scale/translation/UV transform retained separately, no double application'}}
}
ConvertTo-Json -Depth 18 -Compress -InputObject @{source_version=$frozen.exe_version;source_lock=$lockPath;source_lock_sha256=(Get-FileHash -LiteralPath $lockPath -Algorithm SHA256).Hash.ToLowerInvariant();tool=$toolPath;tool_sha256=(Get-FileHash -LiteralPath $toolPath -Algorithm SHA256).Hash.ToLowerInvariant();parts=$partRows;buffers=$bufferRows;production_modified=$false;MC_run=$false}|Set-Content -LiteralPath (Join-Path $OutputDirectory 'native_geometry_inputs.json') -Encoding utf8
Write-Output "NATIVE_GEOMETRY parts=$($partRows.Count) buffers=$($bufferRows.Count)"
