param([Parameter(Mandatory=$true)][string]$OutputDirectory)
# Source resource metadata only. No effect, formula, native callback or device.
$ErrorActionPreference='Stop'
$root=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$lockPath='E:/destiny2mod-workspace/art/abilities/d2_skills_245048_20261010/source_lock_extended.json'
$source=Get-Content -LiteralPath $lockPath -Raw|ConvertFrom-Json
$OutputDirectory=[IO.Path]::GetFullPath($OutputDirectory)
if(Test-Path -LiteralPath $OutputDirectory){throw 'Fresh source metadata receipt required'}
function Assert-Source {
 if((Get-FileHash -LiteralPath (Join-Path $source.game_path 'destiny2.exe') -Algorithm SHA256).Hash.ToLowerInvariant() -ne $source.exe_sha256 -or
    (Get-FileHash -LiteralPath $source.tiger_path -Algorithm SHA256).Hash.ToLowerInvariant() -ne $source.tiger_sha256){throw 'Locked source drift'}
}
Assert-Source
$null=New-Item -ItemType Directory -Path $OutputDirectory
$list=Join-Path $OutputDirectory 'tags.txt'
@('80D8A31F','80D8A478')|Set-Content -LiteralPath $list -Encoding ascii
. (Join-Path $root 'tools/weapon_pipeline/charm_bridge.ps1') -Action tags -TagList $list -OutputDirectory $OutputDirectory -GameDirectory $source.game_path -CharmDirectory (Split-Path $source.tiger_path)
$charmRoot=Split-Path $source.tiger_path
$dx=$ctx.LoadFromAssemblyPath((Join-Path $charmRoot 'DirectXTexNet.dll'))
$null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path $charmRoot 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
$rows=@();$previous=[Environment]::CurrentDirectory
Push-Location -LiteralPath (Split-Path $source.tiger_path)
try {
[Environment]::CurrentDirectory=(Get-Location).Path
foreach($tag in @('80D8A31F','80D8A478')){
 $hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
 $texture=$a.GetType('Tiger.Schema.Texture').GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@($hash))
 $header=Join-Path $OutputDirectory ('raw/'+$tag+'.bin')
 $rows+=@{tag=$tag;srgb=[bool]$texture.IsSrgb();dimension=[string]$texture.GetDimension();DXGI_format=[int]$texture.TagData.GetFormat();
  header_sha256=(Get-FileHash -LiteralPath $header -Algorithm SHA256).Hash.ToLowerInvariant();
  source='Same frozen Tiger Texture.IsSrgb/GetDimension used by original raster extraction'}
}
}finally{[Environment]::CurrentDirectory=$previous;Pop-Location}
Assert-Source
@{rows=@($rows);tool_sha256=(Get-FileHash -LiteralPath $PSCommandPath -Algorithm SHA256).Hash.ToLowerInvariant();
 source_lock_sha256=(Get-FileHash -LiteralPath $lockPath -Algorithm SHA256).Hash.ToLowerInvariant();
 source_exe_sha256=$source.exe_sha256;tiger_sha256=$source.tiger_sha256;before_after_locked=$true;
 resource_metadata_only=$true;source_formulas_evaluated=$false;VM_run=$false;GL_run=$false;MC_run=$false;shader_compiled=$false;
 runtime_admitted=$false;whole_skill_test_allowed=$false}|ConvertTo-Json -Depth 8|
 Set-Content -LiteralPath (Join-Path $OutputDirectory 'receipt.json') -Encoding utf8
Write-Output "Original Compute texture view metadata retained: $($rows.Count)"
