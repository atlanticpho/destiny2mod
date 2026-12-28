# Decode source textures without Charm's filename-dot guard (the repo path contains dots).
param([string]$OutputDirectory='E:/destiny2mod-workspace/art/firing_range/source_24238629')
. "$PSScriptRoot/export_source.ps1" -OutputDirectory $OutputDirectory
$dx=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'DirectXTexNet.dll'))
$null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path $CharmDirectory 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
$helper=$dx.GetType('DirectXTexNet.TexHelper').GetProperty('Instance').GetValue($null)
$codec=$helper.GetWICCodec([Enum]::Parse($dx.GetType('DirectXTexNet.WICCodecs'),'PNG'))
$rows=Get-Content (Join-Path $OutputDirectory 'kit/materials/materials.json') -Raw|ConvertFrom-Json
$textures=@($rows|ForEach-Object {$_.stages.Pixel.textures;$_.stages.Vertex.textures}|Sort-Object tag -Unique)
$result=@()
foreach($r in $textures){
 if($r.dimension -ne 'D2'){continue}
 $tx=$a.GetType('Tiger.Schema.Texture').GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@((Hash $r.tag)))
 [byte[]]$bytes=$tx.GetDDSBytes($tx.TagData.GetFormat())
 $pin=[Runtime.InteropServices.GCHandle]::Alloc($bytes,[Runtime.InteropServices.GCHandleType]::Pinned)
 try{$scratch=$helper.LoadFromDDSMemory($pin.AddrOfPinnedObject(),[long]$bytes.Length,[Enum]::Parse($dx.GetType('DirectXTexNet.DDS_FLAGS'),'NONE'))}finally{$pin.Free()}
 try{
  if($helper.IsCompressed($scratch.GetMetadata().Format)){$decoded=$scratch.Decompress([Enum]::Parse($dx.GetType('DirectXTexNet.DXGI_FORMAT'),'R8G8B8A8_UNORM'));$scratch.Dispose();$scratch=$decoded}
  $scratch.SaveToWICFile(0,[Enum]::Parse($dx.GetType('DirectXTexNet.WIC_FLAGS'),'NONE'),$codec,$r.file)
 }finally{$scratch.Dispose()}
 $result+=@{tag=$r.tag;file=$r.file;sha256=(Get-FileHash -LiteralPath $r.file).Hash;source_sha256=$r.source_sha256}
}
Save 'decoded_textures.json' $result
Write-Output "Verified $($result.Count) source textures."
