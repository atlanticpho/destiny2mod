param([Parameter(Mandatory=$true)][string]$OutputDirectory,
 [string]$ModelTagList,
 [string[]]$ModelTags=@('80D8A117','80D8A366','80C308CB','80C3339B'),
 [string]$SourceLock='E:/destiny2mod-workspace/art/abilities/d2_skills_245048_20261010/source_lock_extended.json')
$ErrorActionPreference='Stop'
if($ModelTagList){$ModelTags=@(Get-Content -LiteralPath $ModelTagList | Where-Object {$_ -match '^[0-9A-Fa-f]{8}$'})}
$repo=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$lockPath=[IO.Path]::GetFullPath($SourceLock)
$frozen=Get-Content -LiteralPath $lockPath -Raw|ConvertFrom-Json
function Assert-SourceFrozen {
 if((Get-FileHash -LiteralPath $frozen.tiger_path -Algorithm SHA256).Hash.ToLowerInvariant()-ne $frozen.tiger_sha256 -or
    (Get-FileHash -LiteralPath (Join-Path $frozen.game_path 'destiny2.exe') -Algorithm SHA256).Hash.ToLowerInvariant()-ne $frozen.exe_sha256){throw 'Source executable/Tiger lock differs'}
 foreach($p in $frozen.package_files){
  if((Get-Item -LiteralPath $p.path).Length-ne $p.bytes){throw "Package length differs: $($p.path)"}
  $h=[byte[]]::new(0x130);$s=[IO.File]::OpenRead($p.path)
  try{if($s.Read($h,0,$h.Length)-ne $h.Length){throw 'Short package'}}finally{$s.Dispose()}
  if([Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($h)).ToLowerInvariant()-ne $p.header_sha256){throw "Package header differs: $($p.path)"}
 }
}
Assert-SourceFrozen
if(Test-Path -LiteralPath $OutputDirectory){throw 'Fresh complete source geometry output required'}
$null=New-Item -ItemType Directory -Path $OutputDirectory
$empty=Join-Path $OutputDirectory 'empty.txt';[IO.File]::WriteAllText($empty,'')
. (Join-Path $repo 'tools/weapon_pipeline/charm_bridge.ps1') -Action tags -TagList $empty -OutputDirectory $OutputDirectory -GameDirectory $frozen.game_path -CharmDirectory (Split-Path -Parent $frozen.tiger_path)
$hashType=$a.GetType('Tiger.FileHash');$rows=@();$buffers=@();$seen=[Collections.Generic.HashSet[string]]::new()
function Save-Buffer($buffer,$role){
 if(!$buffer){return $null}
 $tag=[string]$buffer.Hash
 if($seen.Add($tag)){
  $header=$buffer.GetData();$hp=Join-Path $OutputDirectory ($tag+'_header.bin');[IO.File]::WriteAllBytes($hp,$header)
  $reader=$buffer.GetReferenceReader()
  try{$payload=$reader.ReadBytes([int]$reader.BaseStream.Length)}finally{$reader.Dispose()}
  $pp=Join-Path $OutputDirectory ($tag+'_payload.bin');[IO.File]::WriteAllBytes($pp,$payload)
  $script:buffers+=@{tag=$tag;header=$hp;header_bytes=$header.Length;header_sha256=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($header)).ToLowerInvariant();payload=$pp;payload_bytes=$payload.Length;payload_sha256=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($payload)).ToLowerInvariant();stride=$(if($role-ne 'indices'){$buffer.TagData.Stride}else{$null})}
 }
 return @{tag=$tag;role=$role}
}
foreach($tag in $ModelTags){
 if($tag-notmatch '^[0-9A-F]{8}$'){throw 'Invalid original model tag'}
 $hash=$hashType.GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
 $model=$a.GetType('Tiger.Schema.Entity.EntityModel').GetConstructor(@($hashType)).Invoke(@($hash))
 $header=$model.GetData();$hp=Join-Path $OutputDirectory ($tag+'_model.bin');[IO.File]::WriteAllBytes($hp,$header)
 $reader=$model.GetReader();$meshes=@();$mi=0
 try{foreach($mesh in $model.TagData.Meshes.Enumerate($reader)){
  $roles=@()
  foreach($pair in @(@('Vertices1','vertex0'),@('Vertices2','vertex1'),@('OldWeights','old_weights'),@('Indices','indices'),@('VertexColour','colour'),@('SinglePassSkinningBuffer','single_pass_skinning'))){
   $ref=Save-Buffer $mesh.($pair[0]) $pair[1];if($ref){$roles+=$ref}
  }
  $parts=@();$pi=0
  foreach($part in $mesh.Parts.Enumerate($reader)){
   $stage=$null
   for($s=0;$s-lt 24;$s++){if($pi-ge $mesh.PartRangePerRenderStage[$s]-and $pi-lt $mesh.PartRangePerRenderStage[$s+1]){$stage=$s;break}}
   $parts+=@{part=$pi;material=$(if($part.Material){[string]$part.Material.Hash}else{$null});variant_shader_index=$part.VariantShaderIndex;primitive_type=$part.PrimitiveType;index_offset=$part.IndexOffset;index_count=$part.IndexCount;lod=[string]$part.LodCategory;render_stage=$stage;flags=$part.GetFlags();external_identifier=$part.ExternalIdentifier};$pi++
  }
  $meshes+=@{mesh=$mi;buffers=$roles;parts=$parts;render_stage_part_ranges=@($mesh.PartRangePerRenderStage);input_layout_per_stage=@($mesh.InputLayoutPerRenderStageBL)};$mi++
 }}finally{$reader.Dispose()}
 $rows+=@{model=$tag;original_model=$hp;model_sha256=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($header)).ToLowerInvariant();meshes=$meshes}
}
Assert-SourceFrozen
ConvertTo-Json -Depth 20 -InputObject @{source_version=$frozen.exe_version;source_lock=$lockPath;source_lock_sha256=(Get-FileHash -LiteralPath $lockPath -Algorithm SHA256).Hash.ToLowerInvariant();tool=$PSCommandPath;tool_sha256=(Get-FileHash -LiteralPath $PSCommandPath -Algorithm SHA256).Hash.ToLowerInvariant();models=$rows;buffers=$buffers;source_only=$true;all_source_parts_included=$true;native_code_executed=$false;VM_run=$false;GL_run=$false;MC_run=$false;production_modified=$false}|Set-Content -LiteralPath (Join-Path $OutputDirectory 'complete_model_buffers.json') -Encoding utf8
Write-Output "COMPLETE_MODEL_BUFFERS models=$($rows.Count) buffers=$($buffers.Count) parts=$(($rows|ForEach-Object {$_.meshes|ForEach-Object {$_.parts.Count}}|Measure-Object -Sum).Sum)"
