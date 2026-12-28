param(
 [Parameter(Mandatory=$true)][ValidatePattern('^[0-9A-Fa-f]{8}$')][string]$TextureTag,
 [Parameter(Mandatory=$true)][string]$OutputDirectory,
 [ValidatePattern('^$|^[0-9A-Fa-f]{8}$')][string]$MaterialTag='',
 [ValidateSet('Compute','Vertex','Pixel')][string]$MaterialStage='Compute',
 [string]$SourceLock=(Join-Path $PSScriptRoot '../../../art/abilities/d2_skills_245048_20261010/source_lock_extended.json')
)
# Export only the requested original 3D texture and the requested material's
# sampler descriptors. This is asset extraction, not GPU/MC validation.
$ErrorActionPreference='Stop'
$TextureTag=$TextureTag.ToUpperInvariant();$MaterialTag=$MaterialTag.ToUpperInvariant()
$OutputDirectory=[IO.Path]::GetFullPath($OutputDirectory);$SourceLock=[IO.Path]::GetFullPath($SourceLock)
if(Test-Path -LiteralPath $OutputDirectory){throw 'Fresh output directory required; existing evidence is never overwritten'}
$frozen=Get-Content -LiteralPath $SourceLock -Raw|ConvertFrom-Json
$CharmDirectory=Split-Path -Parent $frozen.tiger_path
$GameDirectory=$frozen.game_path
$null=New-Item -ItemType Directory -Path $OutputDirectory
foreach($dir in @('raw','texture','source','package_headers')){$null=New-Item -ItemType Directory -Path (Join-Path $OutputDirectory $dir)}
function Digest([byte[]]$Bytes){return [Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($Bytes)).ToLowerInvariant()}
function PinFile([string]$Path){$item=Get-Item -LiteralPath $Path;return @{path=$item.FullName;bytes=$item.Length;sha256=(Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash.ToLowerInvariant()}}
function SaveJson([string]$Path,$Value){[IO.File]::WriteAllText($Path,($Value|ConvertTo-Json -Depth 30),[Text.UTF8Encoding]::new($false))}
function AssertFrozen {
 $exe=Join-Path $GameDirectory 'destiny2.exe'
 if((Get-Item -LiteralPath $exe).VersionInfo.FileVersion -ne $frozen.exe_version -or
    (Get-FileHash -LiteralPath $exe -Algorithm SHA256).Hash.ToLowerInvariant() -ne $frozen.exe_sha256 -or
    (Get-FileHash -LiteralPath $frozen.tiger_path -Algorithm SHA256).Hash.ToLowerInvariant() -ne $frozen.tiger_sha256){throw 'Current EXE/Tiger differs from the source lock'}
 foreach($packageFile in $frozen.package_files){
  if((Get-Item -LiteralPath $packageFile.path).Length -ne $packageFile.bytes){throw "Package length drift: $($packageFile.path)"}
  $bytes=[byte[]]::new(0x130);$stream=[IO.File]::OpenRead($packageFile.path)
  try{if($stream.Read($bytes,0,$bytes.Length)-ne $bytes.Length){throw 'Short package header'}}finally{$stream.Dispose()}
  if((Digest $bytes) -ne $packageFile.header_sha256){throw "Package header drift: $($packageFile.path)"}
 }
}
$savedLock=Join-Path $OutputDirectory 'source/source_lock.json';Copy-Item -LiteralPath $SourceLock -Destination $savedLock
$savedTool=Join-Path $OutputDirectory 'source/export_native_volume_texture.ps1';Copy-Item -LiteralPath $PSCommandPath -Destination $savedTool
$started=[DateTime]::UtcNow.ToString('o');$packageIds=[Collections.Generic.HashSet[int]]::new();$rawRecords=[Collections.Generic.List[object]]::new()
$receipt=[ordered]@{schema=1;passed=$false;source_version=$frozen.exe_version;texture_tag=$TextureTag;material=$MaterialTag;stage=$MaterialStage;started_utc=$started;source_lock=(PinFile $savedLock);tool=(PinFile $savedTool);production_modified=$false;GPU_executed=$false;MC_executed=$false}
try{
 AssertFrozen
 Add-Type -TypeDefinition @'
using System; using System.IO; using System.Reflection; using System.Runtime.Loader;
public class NativeVolumeAssetLoader:AssemblyLoadContext {
 private readonly string root;
 public NativeVolumeAssetLoader(string path):base("NativeVolumeAssets",false){root=path;}
 protected override Assembly Load(AssemblyName n){var p=Path.Combine(root,n.Name+".dll");return File.Exists(p)?LoadFromAssemblyPath(p):null;}
 protected override IntPtr LoadUnmanagedDll(string n){var p=Path.Combine(root,n);return File.Exists(p)?LoadUnmanagedDllFromPath(p):IntPtr.Zero;}
}
'@
 $ctx=[NativeVolumeAssetLoader]::new($CharmDirectory)
 $a=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'Tiger.dll'))
 $strategy=[Enum]::Parse($a.GetType('Tiger.TigerStrategy'),'DESTINY2_LATEST')
 $null=$a.GetType('Tiger.Strategy').GetMethod('AddNewStrategy').Invoke($null,@($strategy,[string](Join-Path $GameDirectory 'packages'),$true))
 foreach($typeName in @('Tiger.SchemaDeserializer','Tiger.PackageResourcer','Tiger.FileResourcer','Tiger.Schema.Hash64Map','Tiger.GlobalStrings','Tiger.Schema.Globals')){
  $type=$a.GetType($typeName);$setup=$type.BaseType.GetMethod('Setup');if(!$setup){$setup=$type.BaseType.GetMethod('LazyInit')};$null=$setup.Invoke($null,@())
 }
 $getter=$a.GetType('Tiger.PackageResourcer').GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
 $reader=$getter.Invoke($null,@())
 function MakeHash([string]$Tag){return $a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($Tag,16)))}
 function ExportRaw([string]$Tag,[string]$Role){
  $hash=MakeHash $Tag;$meta=$reader.GetFileMetadata($hash);[byte[]]$bytes=$reader.GetFileData($hash)
  $path=Join-Path $OutputDirectory ('raw/'+$Tag+'.bin');[IO.File]::WriteAllBytes($path,$bytes)
  $null=$packageIds.Add([int]$hash.PackageId)
  $record=@{tag=$Tag;role=$Role;file=(PinFile $path);metadata=$meta}
  SaveJson (Join-Path $OutputDirectory ('raw/'+$Tag+'.json')) $record
  $rawRecords.Add($record);return $record
 }
 $null=ExportRaw $TextureTag 'original_texture_header'
 $dx=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'DirectXTexNet.dll'))
 $null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path $CharmDirectory 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
 $texture=$a.GetType('Tiger.Schema.Texture').GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@((MakeHash $TextureTag)))
 $header=$texture.TagData
 if($header.Depth -le 1 -or $header.ArraySize -ne 1){throw 'Requested source is not a single original volume texture'}
 $headerRecord=@{width=[int]$header.Width;height=[int]$header.Height;depth=[int]$header.Depth;array_size=[int]$header.ArraySize;mip_count=[int]$header.MipCount;data_size=[long]$header.DataSize;format=[int]$header.GetFormat();srgb=[bool]$texture.IsSrgb();dimension=[string]$texture.GetDimension();public_header=$header}
 SaveJson (Join-Path $OutputDirectory 'texture/header.json') $headerRecord
 [byte[]]$sourceRaw=$texture.GetRawBytes($true)
 if($sourceRaw.Length-ne $header.DataSize){throw 'Full native texture bytes differ from header DataSize'}
 $rawPath=Join-Path $OutputDirectory ('texture/'+$TextureTag+'_native.raw');[IO.File]::WriteAllBytes($rawPath,$sourceRaw)
 [byte[]]$dds=$texture.GetDDSBytes($header.GetFormat())
 if($dds.Length-lt128-or [Text.Encoding]::ASCII.GetString($dds,0,4)-ne 'DDS '){throw 'Invalid original DDS export'}
 $ddsPath=Join-Path $OutputDirectory ('texture/'+$TextureTag+'_mip0.dds');[IO.File]::WriteAllBytes($ddsPath,$dds)
 $scratch=$texture.GetScratchImage();$converted=$null
 try{
  $meta=$scratch.GetMetadata()
  if($meta.Width-ne $header.Width-or $meta.Height-ne $header.Height-or $meta.Depth-ne $header.Depth){throw 'Decoded volume extent differs from source header'}
  $converted=$scratch.Convert([Enum]::Parse($dx.GetType('DirectXTexNet.DXGI_FORMAT'),'R8G8B8A8_UNORM'),[Enum]::ToObject($dx.GetType('DirectXTexNet.TEX_FILTER_FLAGS'),0),[float]0)
  $rgbaPath=Join-Path $OutputDirectory ('texture/'+$TextureTag+'_mip0.rgba');$stream=[IO.File]::Create($rgbaPath)
  try{
   for($z=0;$z-lt $meta.Depth;$z++){
    $slice=$converted.GetImage(0,0,$z);$sliceBytes=[byte[]]::new($slice.RowPitch*$slice.Height)
    [Runtime.InteropServices.Marshal]::Copy($slice.Pixels,$sliceBytes,0,$sliceBytes.Length)
    for($y=0;$y-lt $slice.Height;$y++){$stream.Write($sliceBytes,$y*$slice.RowPitch,$slice.Width*4)}
   }
  }finally{$stream.Dispose()}
  if((Get-Item -LiteralPath $rgbaPath).Length-ne [long]$meta.Width*$meta.Height*$meta.Depth*4){throw 'Tight RGBA byte extent mismatch'}
  $receipt.texture=@{header=(PinFile (Join-Path $OutputDirectory 'texture/header.json'));native_raw=(PinFile $rawPath);DDS=(PinFile $ddsPath);rgba_mip0=(PinFile $rgbaPath);decoded_metadata=$meta;width=$meta.Width;height=$meta.Height;depth=$meta.Depth;exported_mips=@(0);original_mip_count=$header.MipCount;packing='z-major slices, then y-major rows, then x-major RGBA8; DirectXTex BGRA/source-format conversion; no X/Y/Z flip or transpose';source_format=[int]$header.GetFormat();output_format='R8G8B8A8_UNORM';native_mips_beyond_zero_exported=$false}
 }finally{if($converted){$converted.Dispose()};$scratch.Dispose()}
 $samplers=@()
 if($MaterialTag){
  $null=ExportRaw $MaterialTag ('original_'+$MaterialStage+'_material')
  $material=$a.GetType('Tiger.Schema.Shaders.Material').GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@((MakeHash $MaterialTag)))
  $stage=$material.$MaterialStage;if(!$stage){throw 'Requested material stage does not exist'}
  $bindings=@($stage.EnumerateTextures()|ForEach-Object {@{slot=[int]$_.TextureIndex;tag=if($_.Texture){[string]$_.Texture.Hash}else{$null}}})
  if(@($bindings|Where-Object {$_.tag-eq $TextureTag}).Count-ne1){throw 'Material does not reference exactly one requested texture'}
  $index=0
  foreach($sampler in $stage.EnumerateSamplers()){
   if($sampler){
    $desc=$sampler.Sampler;$samplerTag=[string]$sampler.Hash;$rawSampler=ExportRaw $samplerTag 'original_sampler_header'
    $samplers+=@{index=$index;tag=$samplerTag;filter=[int]$desc.Filter;max_anisotropy=[int]$desc.MaxAnisotropy;address_u=[int]$desc.AddressU;address_v=[int]$desc.AddressV;address_w=[int]$desc.AddressW;border_color=@($desc.BorderColor);mip_bias=$desc.MipLODBias;min_lod=$desc.MinLOD;max_lod=$desc.MaxLOD;raw_header=$rawSampler}
   };$index++
  }
  $receipt.material_binding=@{material=$MaterialTag;stage=$MaterialStage;shader=[string]$stage.Shader.Hash;textures=$bindings;samplers=$samplers;TFX=@($stage.TFX_Bytecode|ForEach-Object {$_.Value});sampler_slots='TFX encoded sampler target must be matched to enumerated sampler index; no assumption that texture slot equals sampler index'}
 }
 # The source lock checks every package header before and after extraction.
 # Store all locked headers, and full hashes for the directly read tag packages.
 $packageRecords=@()
 foreach($packageFile in $frozen.package_files){
  $bytes=[byte[]]::new(0x130);$stream=[IO.File]::OpenRead($packageFile.path)
  try{if($stream.Read($bytes,0,$bytes.Length)-ne $bytes.Length){throw 'Short package header'}}finally{$stream.Dispose()}
  $path=Join-Path $OutputDirectory ('package_headers/'+[IO.Path]::GetFileName($packageFile.path)+'.header.bin');[IO.File]::WriteAllBytes($path,$bytes)
  $packageRecords+=@{path=$packageFile.path;bytes=$packageFile.bytes;package_id=$packageFile.package_id;patch=$packageFile.patch;header=(PinFile $path);whole_package_sha256=if($packageIds.Contains([int]$packageFile.package_id)){(Get-FileHash -LiteralPath $packageFile.path -Algorithm SHA256).Hash.ToLowerInvariant()}else{$null};scope=if($packageIds.Contains([int]$packageFile.package_id)){'direct_header/material/sampler tag package'}else{'source_lock package header'}}
 }
 $receipt.package_fingerprints=$packageRecords;$receipt.raw_tags=$rawRecords.ToArray()
 AssertFrozen
 $receipt.passed=$true;$receipt.before_after_source_lock_verified=$true
}catch{
 $receipt.error=$_.Exception.ToString();$receipt.script_stack=$_.ScriptStackTrace
 throw
}finally{
 $receipt.finished_utc=[DateTime]::UtcNow.ToString('o')
 SaveJson (Join-Path $OutputDirectory 'receipt.json') $receipt
}
Write-Output ((PinFile (Join-Path $OutputDirectory 'receipt.json'))|ConvertTo-Json -Compress)
