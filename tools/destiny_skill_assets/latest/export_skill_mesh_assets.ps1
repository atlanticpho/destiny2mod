param([Parameter(Mandatory=$true)][string]$TagList,[Parameter(Mandatory=$true)][string]$OutputDirectory,
 [string]$SourceLock=(Join-Path $PSScriptRoot '../../../art/abilities/d2_skills_245048_20261010/source_lock_extended.json'))
$ErrorActionPreference='Stop'
$frozen=Get-Content -LiteralPath $SourceLock -Raw|ConvertFrom-Json
function Assert-SourceFrozen {
 $exe=Join-Path $frozen.game_path 'destiny2.exe'
 if((Get-Item -LiteralPath $exe).VersionInfo.FileVersion -ne $frozen.exe_version -or
    (Get-FileHash -LiteralPath $exe -Algorithm SHA256).Hash.ToLowerInvariant() -ne $frozen.exe_sha256 -or
    (Get-FileHash -LiteralPath $frozen.tiger_path -Algorithm SHA256).Hash.ToLowerInvariant() -ne $frozen.tiger_sha256){throw 'Game/Tiger differ from current skill source lock'}
 foreach($p in $frozen.package_files){
  if((Get-Item -LiteralPath $p.path).Length -ne $p.bytes){throw "Frozen package length differs: $($p.path)"}
  $h=[byte[]]::new(0x130);$s=[IO.File]::OpenRead($p.path)
  try{if($s.Read($h,0,$h.Length)-ne $h.Length){throw 'Short frozen package'}}finally{$s.Dispose()}
  if([Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($h)).ToLowerInvariant()-ne $p.header_sha256){throw "Frozen package header differs: $($p.path)"}
 }
}
Assert-SourceFrozen
$TagList=[IO.Path]::GetFullPath($TagList)
$OutputDirectory=[IO.Path]::GetFullPath($OutputDirectory)
$requested=Get-Content -LiteralPath $TagList
$empty=Join-Path $OutputDirectory 'empty.txt'
New-Item -ItemType Directory -Force -Path $OutputDirectory|Out-Null
[IO.File]::WriteAllText($empty,'')
. (Join-Path $PSScriptRoot '../../weapon_pipeline/charm_bridge.ps1') -Action tags -TagList $empty -OutputDirectory $OutputDirectory -GameDirectory $frozen.game_path -CharmDirectory (Split-Path $frozen.tiger_path)
$raw=Join-Path $OutputDirectory 'raw';$textures=Join-Path $OutputDirectory 'textures'
New-Item -ItemType Directory -Force -Path $textures|Out-Null
$dx=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'DirectXTexNet.dll'))
$null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path $CharmDirectory 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
$ft=$a.GetType('Tiger.FileHash');$et=$a.GetType('Tiger.Schema.Entity.Entity')
$detail=[Enum]::Parse($a.GetType('Tiger.Schema.ExportDetailLevel'),'MostDetailed')
$materials=[Collections.Generic.HashSet[string]]::new();$reports=@();$rawrows=@()
function Save-Raw($obj){
 if(!$obj){return};$tag=[string]$obj.Hash;$bytes=$obj.GetData();$path=Join-Path $raw ($tag+'.bin');[IO.File]::WriteAllBytes($path,$bytes)
 $metadata=$pr.GetFileMetadata($obj.Hash)
 $script:rawrows+=@{hash=$tag;sha256=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes)).ToLowerInvariant();class=('{0:X8}' -f $metadata.Reference.Hash32);bytes=$bytes.Length}
}
foreach($tag in $requested){
 $hash=$ft.GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
 $entity=$et.GetConstructor(@($ft,[bool])).Invoke(@($hash,$true))
 Save-Raw $entity;Save-Raw $entity.Model;Save-Raw $entity.ModelParent;Save-Raw $entity.Skeleton
 $components=@()
 foreach($c in $entity.Components){
  $ctor=$a.GetType('Tiger.Schema.Entity.EntityComponent').GetConstructors()|Sort-Object {$_.GetParameters().Count}|Select-Object -First 1
  $ct=if($ctor.GetParameters().Count -eq 2){$ctor.Invoke(@($c,$true))}else{$ctor.Invoke(@($c))}
  Save-Raw $ct;$h=$ct.GetUnk10($false);$b=$ct.GetUnk18()
  $components+=@{hash=[string]$c;head_type=$(if($h){$h.GetType().FullName}else{$null});body_type=$(if($b){$b.GetType().FullName}else{$null})}
 }
 Save-WeaponTexturePlates $entity $OutputDirectory
 $parts=@()
 foreach($part in $entity.Load($detail)){
  $null=$materials.Add([string]$part.Material.Hash);Save-Raw $part.Material
  $parts+=@{index=$part.Index;lod=[string]$part.LodCategory;stage=[string]$part.RenderStage;material=[string]$part.Material.Hash;
   positions=@($part.VertexPositions|ForEach-Object {,@($_.X,$_.Y,$_.Z)});normals=@($part.VertexNormals|ForEach-Object {,@($_.X,$_.Y,$_.Z)});
   uv=@($part.VertexTexcoords0|ForEach-Object {,@($_.X,$_.Y)});triangles=@($part.Indices|ForEach-Object {,@($_.X,$_.Y,$_.Z)});vertex_indices=@($part.VertexIndices);
   tangents=@($part.VertexTangents|ForEach-Object {,@($_.X,$_.Y,$_.Z,$_.W)});colours=@($part.VertexColours|ForEach-Object {,@($_.X,$_.Y,$_.Z,$_.W)});
   weights=@($part.VertexWeights|ForEach-Object {@{indices=@($_.WeightIndices.X,$_.WeightIndices.Y,$_.WeightIndices.Z,$_.WeightIndices.W);values=@($_.WeightValues.X,$_.WeightValues.Y,$_.WeightValues.Z,$_.WeightValues.W)}})}
 }
 $bones=@()
 if($entity.Skeleton){$bones=@($entity.Skeleton.GetBoneNodes()|ForEach-Object {@{index=$_.Index;parent=$_.ParentNodeIndex;hash=[string]$_.Hash;position=@($_.DefaultObjectSpaceTransform.Translation.X,$_.DefaultObjectSpaceTransform.Translation.Y,$_.DefaultObjectSpaceTransform.Translation.Z);rotation=@($_.DefaultObjectSpaceTransform.QuaternionRotation.X,$_.DefaultObjectSpaceTransform.QuaternionRotation.Y,$_.DefaultObjectSpaceTransform.QuaternionRotation.Z,$_.DefaultObjectSpaceTransform.QuaternionRotation.W);scale=$_.DefaultObjectSpaceTransform.Scale}})}
 $reports+=@{entity=$tag;model=[string]$entity.Model.Hash;model_parent=[string]$entity.ModelParent.Hash;skeleton=$(if($entity.Skeleton){[string]$entity.Skeleton.Hash}else{$null});bones=$bones;components=$components;parts=$parts;
  model_rotation_offset=@($entity.Model.RotationOffset.X,$entity.Model.RotationOffset.Y,$entity.Model.RotationOffset.Z,$entity.Model.RotationOffset.W);
  model_translation_offset=@($entity.Model.TranslationOffset.X,$entity.Model.TranslationOffset.Y,$entity.Model.TranslationOffset.Z,$entity.Model.TranslationOffset.W)}
 Write-Output "SKILL_MESH $tag parts=$($parts.Count) bones=$($bones.Count)"
}
ConvertTo-Json -InputObject @($reports) -Depth 15 -Compress|Set-Content (Join-Path $OutputDirectory 'skill_meshes.json') -Encoding utf8
ConvertTo-Json -InputObject @($rawrows) -Depth 8|Set-Content (Join-Path $OutputDirectory 'raw_receipts.json') -Encoding utf8
$TagList=Join-Path $OutputDirectory 'materials.txt';[IO.File]::WriteAllLines($TagList,@($materials|Sort-Object))
$SharedTextureDirectory=$textures
$previousDirectory=[Environment]::CurrentDirectory
Push-Location -LiteralPath $CharmDirectory
try{[Environment]::CurrentDirectory=(Get-Location).Path;. (Join-Path $PSScriptRoot '../../weapon_pipeline/extract_materials.ps1')}
finally{[Environment]::CurrentDirectory=$previousDirectory;Pop-Location}
Assert-SourceFrozen
ConvertTo-Json -Depth 4 -InputObject @{source_version=$frozen.exe_version;source_lock=[IO.Path]::GetFullPath($SourceLock);
 source_lock_sha256=(Get-FileHash -LiteralPath $SourceLock -Algorithm SHA256).Hash.ToLowerInvariant();
 tiger_sha256=$frozen.tiger_sha256;game_exe_sha256=$frozen.exe_sha256;package_fingerprint_kind=$frozen.package_fingerprint_kind;
 native_lod='MostDetailed';native_stages='Original selected stages; downstream rigid runtime conversion accepts GenerateGbuffer only';
 tool_sha256=(Get-FileHash -LiteralPath $PSCommandPath -Algorithm SHA256).Hash.ToLowerInvariant()}
 |Set-Content -LiteralPath (Join-Path $OutputDirectory 'source_freeze_receipt.json') -Encoding utf8
