param([Parameter(Mandatory=$true)][string]$OutputDirectory)
# Exact directly owned91CF resource80C36B12 ->+44/+48 texture80C3A779.
# Converts original image/mip bytes only; no effect/VM/GL/MC/compile invocation.
$ErrorActionPreference='Stop'
$repo=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$lockPath='E:/destiny2mod-workspace/art/abilities/d2_skills_245048_20261010/source_lock_extended.json'
$frozen=Get-Content -LiteralPath $lockPath -Raw|ConvertFrom-Json
function Assert-Frozen {
 if((Get-FileHash -LiteralPath $frozen.tiger_path -Algorithm SHA256).Hash.ToLowerInvariant()-ne $frozen.tiger_sha256 -or
    (Get-FileHash -LiteralPath (Join-Path $frozen.game_path 'destiny2.exe') -Algorithm SHA256).Hash.ToLowerInvariant()-ne $frozen.exe_sha256){throw 'Current source executable/Tiger differ'}
 foreach($p in $frozen.package_files){
  if((Get-Item -LiteralPath $p.path).Length-ne $p.bytes){throw 'Frozen package length differs'}
  $h=[byte[]]::new(0x130);$s=[IO.File]::OpenRead($p.path)
  try{if($s.Read($h,0,$h.Length)-ne $h.Length){throw 'Short package'}}finally{$s.Dispose()}
  if([Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($h)).ToLowerInvariant()-ne $p.header_sha256){throw 'Frozen package header differs'}
 }
}
Assert-Frozen
if(Test-Path -LiteralPath $OutputDirectory){throw 'Fresh original LUT output directory required'}
$null=New-Item -ItemType Directory -Path $OutputDirectory
$definition='E:/A2/solar_grenade_nonparticle_20261013_run1/raw/80C36B12.bin'
[byte[]]$body=[IO.File]::ReadAllBytes($definition)
$wantedTexture=[Convert]::ToUInt32('80C3A779',16)
if($body.Length-ne 80 -or [BitConverter]::ToUInt32($body,44)-ne $wantedTexture -or [BitConverter]::ToUInt32($body,48)-ne $wantedTexture){throw 'Exact original typed LUT reference differs'}
$tags=Join-Path $OutputDirectory 'tags.txt';[IO.File]::WriteAllText($tags,"80C3A779`n")
. (Join-Path $repo 'tools/weapon_pipeline/charm_bridge.ps1') -Action tags -TagList $tags -OutputDirectory $OutputDirectory -GameDirectory $frozen.game_path -CharmDirectory (Split-Path -Parent $frozen.tiger_path)
. (Join-Path $repo 'tools/weapon_pipeline/export_texture_mips.ps1')
$hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32('80C3A779',16)))
$texture=$a.GetType('Tiger.Schema.Texture').GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@($hash))
$dx=$ctx.LoadFromAssemblyPath((Join-Path (Split-Path -Parent $frozen.tiger_path) 'DirectXTexNet.dll'))
$null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path (Split-Path -Parent $frozen.tiger_path) 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
$dir=Join-Path $OutputDirectory 'textures';$null=New-Item -ItemType Directory -Path $dir
[byte[]]$raw=$texture.GetRawBytes($true)
if($raw.Length-ne $texture.TagData.DataSize){throw 'Original full native mip byte extent differs'}
$rawPath=Join-Path $dir '80C3A779_native.raw';[IO.File]::WriteAllBytes($rawPath,$raw)
$mips=Export-WeaponNativeMips $texture $dir $dx
Assert-Frozen
@{schema=1;source_version=$frozen.exe_version;source_lock_sha256=(Get-FileHash -LiteralPath $lockPath -Algorithm SHA256).Hash.ToLowerInvariant();
 executable_sha256=$frozen.exe_sha256;tiger_sha256=$frozen.tiger_sha256;before_after_frozen=$true;
 definition=$definition;definition_sha256=(Get-FileHash -LiteralPath $definition -Algorithm SHA256).Hash.ToLowerInvariant();
 texture='80C3A779';dimension=[string]$texture.GetDimension();width=[int]$texture.Width;height=[int]$texture.Height;srgb=[bool]$texture.IsSrgb();format=[int]$texture.TagData.GetFormat();
 original_full_native_bytes=$rawPath;original_full_native_sha256=(Get-FileHash -LiteralPath $rawPath -Algorithm SHA256).Hash.ToLowerInvariant();native_mips=$mips;
 tool_sha256=(Get-FileHash -LiteralPath $PSCommandPath -Algorithm SHA256).Hash.ToLowerInvariant();
 source_only=$true;mips_generated=$false;shader_compiled=$false;VM_run=$false;GL_run=$false;MC_run=$false;production_modified=$false;runtime_admitted=$false
}|ConvertTo-Json -Depth 12|Set-Content -LiteralPath (Join-Path $OutputDirectory 'receipt.json') -Encoding utf8
