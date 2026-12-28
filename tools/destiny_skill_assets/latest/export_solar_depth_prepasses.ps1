param([Parameter(Mandatory=$true)][string]$OutputDirectory)
# Actual F6B570/18E7730/18E7980 source dependencies. Extraction only.
$ErrorActionPreference='Stop'
$repo=[IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../../..'))
$lockPath='E:/destiny2mod-workspace/art/abilities/d2_skills_245048_20261010/source_lock_extended.json'
$frozen=Get-Content -LiteralPath $lockPath -Raw|ConvertFrom-Json
function Assert-Frozen {
 if((Get-FileHash -LiteralPath $frozen.tiger_path -Algorithm SHA256).Hash.ToLowerInvariant()-ne $frozen.tiger_sha256 -or
    (Get-FileHash -LiteralPath (Join-Path $frozen.game_path 'destiny2.exe') -Algorithm SHA256).Hash.ToLowerInvariant()-ne $frozen.exe_sha256){throw 'Source executable/Tiger drift'}
 foreach($p in $frozen.package_files){
  if((Get-Item -LiteralPath $p.path).Length-ne $p.bytes){throw 'Frozen package length differs'}
  $h=[byte[]]::new(0x130);$s=[IO.File]::OpenRead($p.path)
  try{if($s.Read($h,0,$h.Length)-ne $h.Length){throw 'Short package'}}finally{$s.Dispose()}
  if([Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($h)).ToLowerInvariant()-ne $p.header_sha256){throw 'Frozen package header differs'}
 }
}
Assert-Frozen
if(Test-Path -LiteralPath $OutputDirectory){throw 'Fresh depth source directory required'}
$null=New-Item -ItemType Directory -Path $OutputDirectory
$computeList=Join-Path $OutputDirectory 'compute_materials.txt'
@('80C0D72D','80C0D733','80C0D739','80C0D73C')|Set-Content -LiteralPath $computeList -Encoding utf8NoBOM
& (Join-Path $PSScriptRoot 'extract_skill_compute_batch.ps1') -TagList $computeList -OutputDirectory (Join-Path $OutputDirectory 'compute_source') -SourceLock $lockPath
$rasterList=Join-Path $OutputDirectory 'raster_materials.txt'
@('80C0D32D','80C0D33F')|Set-Content -LiteralPath $rasterList -Encoding utf8NoBOM
& (Join-Path $repo 'tools/weapon_pipeline/charm_bridge.ps1') -Action materials -TagList $rasterList -OutputDirectory (Join-Path $OutputDirectory 'raster_source') -SharedTextureDirectory (Join-Path $OutputDirectory 'textures') -GameDirectory $frozen.game_path -CharmDirectory (Split-Path -Parent $frozen.tiger_path)
Assert-Frozen
@{schema=1;source_version=$frozen.exe_version;source_lock_sha256=(Get-FileHash -LiteralPath $lockPath -Algorithm SHA256).Hash.ToLowerInvariant();
 executable_sha256=$frozen.exe_sha256;tiger_sha256=$frozen.tiger_sha256;before_after_frozen=$true;tool_sha256=(Get-FileHash -LiteralPath $PSCommandPath -Algorithm SHA256).Hash.ToLowerInvariant();
 original_render_pipeline_indices=@(0xE7,0xED,0x244,0x247,0x24A,0x24B);source_only=$true;shader_compiled=$false;VM_run=$false;GL_run=$false;MC_run=$false;production_modified=$false;runtime_admitted=$false
}|ConvertTo-Json -Depth 4|Set-Content -LiteralPath (Join-Path $OutputDirectory 'source_freeze_depth_prepasses.json') -Encoding utf8
