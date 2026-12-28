# Reconstruct the native VS o3.zw, independently of Charm's preview UV1.
# The source VS packs the auxiliary-buffer index in normal.w and reads two
# half floats from that entry. Detail UV remains in the native D3D convention;
# unlike UV0 it must not inherit a modelling preview's V offset or flip.
Add-Type -TypeDefinition @'
using System;
public static class SourceDetailUv {
 public static float Half(byte[] data,int offset) => (float)BitConverter.UInt16BitsToHalf(BitConverter.ToUInt16(data,offset));
 public static int Index(float w) => ((int)(32767.099609375f*w)>>3)&4095;
}
'@
$script:sourceUvMeshes=@{}
function Get-SourceDetailUv($entity,$part,$meshIndex) {
 $key=$entity.Model.Hash.ToString()
 if(!$script:sourceUvMeshes.ContainsKey($key)) {
  $reader=$entity.Model.GetReader();$meshes=@()
  try {foreach($mesh in $entity.Model.TagData.Meshes.Enumerate($reader)) {
   $aux=$mesh.SinglePassSkinningBuffer
   if(!$aux){$meshes+=@{data=$null};continue}
   $ar=$aux.GetReferenceReader()
   try {[byte[]]$bytes=$ar.ReadBytes([int]$ar.BaseStream.Length)}finally{$ar.Dispose()}
   $meshes+=@{data=$bytes;stride=[int]$aux.TagData.Stride;hash=$aux.Hash.ToString();sha256=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($bytes)).ToLowerInvariant()}
  }}finally{$reader.Dispose()}
  $script:sourceUvMeshes[$key]=$meshes
 }
 $source=$script:sourceUvMeshes[$key][$meshIndex]
 if(!$source.data){throw "Missing source auxiliary UV buffer: $key/$meshIndex"}
 $result=@()
 for($i=0;$i -lt $part.VertexTexcoords0.Count;$i++) {
  $uv=$part.VertexTexcoords0[$i];$index=[SourceDetailUv]::Index($part.VertexNormals[$i].W);$offset=$index*$source.stride
  if($offset+4 -gt $source.data.Length){throw "Source auxiliary UV index out of bounds: $key/$index"}
  $sx=[SourceDetailUv]::Half($source.data,$offset);$sy=[SourceDetailUv]::Half($source.data,$offset+2)
  $result+=,@(([double]$uv.X*$sx),((1.0-[double]$uv.Y)*$sy))
 }
 return @{uv=$result;convention='native_d3d';auxiliary=$source.hash;auxiliary_sha256=$source.sha256;stride=$source.stride;formula='native o3.zw = half2(aux[(int(normal.w*32767.099609375)>>3)&4095])*nativeUV0'}
}
if($Action -eq 'detail-uv') {
 . (Join-Path $PSScriptRoot 'extract_part_metadata.ps1')
 $rows=@();$ft=$a.GetType('Tiger.FileHash');$et=$a.GetType('Tiger.Schema.Entity.Entity')
 foreach($tag in Get-Content -LiteralPath $TagList) {
  if($tag -notmatch '^[0-9A-F]{8}$'){throw "Invalid source entity: $tag"}
  $hash=$ft.GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
  $entity=$et.GetConstructor(@($ft,[bool])).Invoke(@($hash,$true));$meta=Read-SourcePartMetadata $entity
  foreach($part in $entity.Load([Enum]::Parse($a.GetType('Tiger.Schema.ExportDetailLevel'),'MostDetailed'))) {
   $identity=@($meta|Where-Object {$_.part -eq $part.Index -and $_.stage -eq [string]$part.RenderStage -and $_.material -eq [string]$part.Material.Hash})
   if($identity.Count -ne 1){throw 'Ambiguous source UV part'}
   $uv=Get-SourceDetailUv $entity $part $identity[0].mesh
   $proof=@{};foreach($key in $uv.Keys){if($key -ne 'uv'){$proof[$key]=$uv[$key]}}
   $rows+=@{entity=$tag;part=$part.Index;stage=[string]$part.RenderStage;material=[string]$part.Material.Hash;vertex_indices=@($part.VertexIndices);uv1=$uv.uv;provenance=$proof}
  }
  Write-Output "SOURCE_DETAIL_UV $tag"
 }
 ConvertTo-Json -InputObject @($rows) -Depth 9 -Compress | Set-Content (Join-Path $OutputDirectory 'source_detail_uv.json') -Encoding utf8
}
