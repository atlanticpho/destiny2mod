param([Parameter(Mandatory=$true)][string]$OutputDirectory)
# Original screen-pass extraction only; no shader compilation or rendering.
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
if(Test-Path -LiteralPath $OutputDirectory){throw 'Fresh screen source evidence directory required'}
$null=New-Item -ItemType Directory -Path $OutputDirectory
$tags=Join-Path $OutputDirectory 'materials.txt'
@('80C0D497','80C0D49D','80C0D470','80C0D473','80C0D476','80C0D479')|Set-Content -LiteralPath $tags -Encoding utf8NoBOM
& (Join-Path $repo 'tools/weapon_pipeline/charm_bridge.ps1') -Action materials -TagList $tags -OutputDirectory $OutputDirectory -SharedTextureDirectory (Join-Path $OutputDirectory 'textures') -GameDirectory $frozen.game_path -CharmDirectory (Split-Path -Parent $frozen.tiger_path)
Assert-Frozen
@{schema=1;source_version=$frozen.exe_version;source_lock_sha256=(Get-FileHash -LiteralPath $lockPath -Algorithm SHA256).Hash.ToLowerInvariant();
 executable_sha256=$frozen.exe_sha256;tiger_sha256=$frozen.tiger_sha256;before_after_frozen=$true;tool_sha256=(Get-FileHash -LiteralPath $PSCommandPath -Algorithm SHA256).Hash.ToLowerInvariant();
 original_render_pipeline_indices=@(0x165,0x167,0x158,0x159,0x15A,0x15B,0x1D0,0x1D1,0x1D2,0x1D3);source_only=$true;shader_compiled=$false;VM_run=$false;GL_run=$false;MC_run=$false;production_modified=$false;runtime_admitted=$false
}|ConvertTo-Json -Depth 4|Set-Content -LiteralPath (Join-Path $OutputDirectory 'source_freeze_materials.json') -Encoding utf8
