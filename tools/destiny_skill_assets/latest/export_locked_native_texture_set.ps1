param(
 [Parameter(Mandatory=$true)][string]$TagList,
 [Parameter(Mandatory=$true)][string]$OutputDirectory,
 [string]$SourceLock=(Join-Path $PSScriptRoot '../../../art/abilities/d2_skills_245048_20261010/source_lock_extended.json')
)
# Preserve original texture headers and full native mip/array payload bytes.
# This does not decode pixels, generate mips, compile shaders or create a GPU.
$ErrorActionPreference='Stop'
$TagList=[IO.Path]::GetFullPath($TagList);$OutputDirectory=[IO.Path]::GetFullPath($OutputDirectory)
if(Test-Path -LiteralPath $OutputDirectory){throw 'Fresh complete native texture source directory required'}
$frozen=Get-Content -LiteralPath $SourceLock -Raw|ConvertFrom-Json
function Assert-FrozenTextures {
 $exe=Join-Path $frozen.game_path 'destiny2.exe'
 if((Get-Item -LiteralPath $exe).VersionInfo.FileVersion -ne $frozen.exe_version -or
   (Get-FileHash -LiteralPath $exe -Algorithm SHA256).Hash.ToLowerInvariant() -ne $frozen.exe_sha256 -or
   (Get-FileHash -LiteralPath $frozen.tiger_path -Algorithm SHA256).Hash.ToLowerInvariant() -ne $frozen.tiger_sha256){throw 'Texture source executable/Tiger drift'}
 foreach($packageFile in $frozen.package_files){
  if((Get-Item -LiteralPath $packageFile.path).Length -ne $packageFile.bytes){throw 'Texture package length drift'}
  $headerBytes=[byte[]]::new(0x130);$stream=[IO.File]::OpenRead($packageFile.path)
  try{if($stream.Read($headerBytes,0,$headerBytes.Length) -ne $headerBytes.Length){throw 'Short texture package header'}}finally{$stream.Dispose()}
  if([Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($headerBytes)).ToLowerInvariant() -ne $packageFile.header_sha256){throw 'Texture package header drift'}
 }
}
function Pin-TextureFile([string]$Path){$i=Get-Item -LiteralPath $Path;return @{path=$i.FullName;bytes=$i.Length;sha256=(Get-FileHash -LiteralPath $Path -Algorithm SHA256).Hash.ToLowerInvariant()}}
Assert-FrozenTextures
$bridge=Join-Path $PSScriptRoot '../../weapon_pipeline/charm_bridge.ps1'
. $bridge -Action tags -TagList $TagList -OutputDirectory $OutputDirectory -GameDirectory $frozen.game_path -CharmDirectory (Split-Path $frozen.tiger_path)
$nativeDirectory=Join-Path $OutputDirectory 'native';$null=New-Item -ItemType Directory -Path $nativeDirectory
$rows=@();$failures=@()
foreach($tag in Get-Content -LiteralPath $TagList){
 try{
  if($tag -notmatch '^[0-9A-F]{8}$'){throw 'Explicit native texture ID required'}
  $hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
  $texture=$a.GetType('Tiger.Schema.Texture').GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@($hash))
  $header=$texture.TagData;[byte[]]$bytes=$texture.GetRawBytes($true)
  if($bytes.Length -ne $header.DataSize){throw 'Full native texture extent differs from actual header DataSize'}
  $destination=Join-Path $nativeDirectory ($tag+'.native');[IO.File]::WriteAllBytes($destination,$bytes)
  $rows+=@{tag=$tag;source_header=(Pin-TextureFile (Join-Path $OutputDirectory ('raw/'+$tag+'.bin')));native_payload=(Pin-TextureFile $destination);
   width=[int]$header.Width;height=[int]$header.Height;depth=[int]$header.Depth;array_size=[int]$header.ArraySize;
   native_mip_count=[int]$header.MipCount;data_size=[long]$header.DataSize;DXGI_format=[int]$header.GetFormat();
   original_DXGI_format_name=[string]$header.GetFormat();public_original_header=$header;
   source_view_dimension_and_srgb_are_preserved_in_each_original_material_record=$true;
   all_original_native_mips_arrays_and_compression_bytes_preserved=$true;pixels_decoded=$false;generated_mips=$false}
 }catch{$failures+=@{tag=$tag;error=$_.Exception.ToString()}}
}
Assert-FrozenTextures
@{schema=1;source_version=$frozen.exe_version;tool=(Pin-TextureFile $PSCommandPath);source_lock=(Pin-TextureFile $SourceLock);
 source_game_exe_sha256=$frozen.exe_sha256;source_tiger_sha256=$frozen.tiger_sha256;before_after_source_lock_verified=$true;
 source_package_fingerprint_kind=$frozen.package_fingerprint_kind;tag_list=(Pin-TextureFile $TagList);rows=@($rows);failures=@($failures);
 requested=@(Get-Content -LiteralPath $TagList).Count;converted=$rows.Count;passed=($failures.Count -eq 0);
 source_only=$true;pixels_decoded=$false;GPU_executed=$false;VM_executed=$false;MC_executed=$false;shader_compiled=$false;
 production_modified=$false;runtime_admitted=$false;whole_skill_test_allowed=$false;complete_skill=$false}|ConvertTo-Json -Depth 15|
 Set-Content -LiteralPath (Join-Path $OutputDirectory 'receipt.json') -Encoding utf8
Write-Output "Native original textures preserved: $($rows.Count); unresolved: $($failures.Count)"
