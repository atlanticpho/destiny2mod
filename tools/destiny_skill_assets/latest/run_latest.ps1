param(
 [string]$OutDir='E:/destiny2mod-workspace/art/abilities/d2_skills_245048_20261010',
 [string]$GamePath='E:/SteamLibrary/steamapps/common/Destiny 2',
 [string]$CharmDir='D:/download/Charm_Latest',
 [string]$Python='C:/Users/Administrator/AppData/Local/Programs/Python/Python312/python.exe',
 [switch]$BuildIndex,
 [switch]$RefreshManifest,
 [switch]$WriteRuntimeCatalog
)
$ErrorActionPreference='Stop'
Set-StrictMode -Version Latest
$scripts=$PSScriptRoot
function Py([string]$name,[string[]]$extra=@()){
 & $Python (Join-Path $scripts $name) --out $OutDir @extra | Out-Host
 if($LASTEXITCODE -ne 0){throw "Stage failed: $name"}
}
function ReadTags([string]$plan,[switch]$AllowPartial){
 & pwsh -NoProfile -File (Join-Path $scripts 'read_tags.ps1') -TagList (Join-Path $OutDir $plan) -SourceLock (Join-Path $OutDir 'source_lock_extended.json') -OutDir (Join-Path $OutDir 'raw') -CharmDir $CharmDir | Out-Host
 if($LASTEXITCODE -ne 0){
  if($AllowPartial){Write-Warning "Optional candidate extraction partly failed: $plan; continuing independent research. See per-tag failure log."}
  else{throw "Required extraction failed: $plan (see per-tag failure log)"}
 }
}
if($BuildIndex){Py 'index.py' -extra @('--game',$GamePath,'--tiger',(Join-Path $CharmDir 'Tiger.dll'))}
$lock=Get-Content -LiteralPath (Join-Path $OutDir 'source_lock.json') -Raw | ConvertFrom-Json
if($lock.exe_version -ne '245048.26.10.05.2202.v500_live.main'){throw 'Current structural seeds are locked to build 245048. Re-establish typed seeds for another build.'}
$log=Join-Path $OutDir ('pipeline_'+[DateTime]::UtcNow.ToString('yyyyMMddTHHmmss')+'.log')
Start-Transcript -LiteralPath $log | Out-Null
try{
 $recipeFiles=@(Get-ChildItem -LiteralPath $scripts -File | Sort-Object Name | ForEach-Object {
  [ordered]@{path=$_.FullName;sha256=(Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash.ToLowerInvariant()}
 })
 foreach($dependency in @('native_codec.py','trace.py','catalog.py','build_guardian_loadout_catalog.py')){
  $dependencyPath=Join-Path (Split-Path $scripts -Parent) $dependency
  $recipeFiles += [ordered]@{path=$dependencyPath;sha256=(Get-FileHash -LiteralPath $dependencyPath -Algorithm SHA256).Hash.ToLowerInvariant()}
 }
 foreach($dependency in @('decode_action_selectors.py','inspect_clips.py','source_export_guards.py','decode_latest.py','divinity_current_native_index.py','current_native_schema_index.py','audit_bow_factory_source_callers_current.py','audit_bow_scalar_writer_dispatch_current.py','source_named_fields.py','audit_current_interface_postload_writer.py','source_motion.py')){
  $dependencyPath=Join-Path (Join-Path (Split-Path (Split-Path $scripts -Parent) -Parent) 'weapon_pipeline') $dependency
  $recipeFiles += [ordered]@{path=$dependencyPath;sha256=(Get-FileHash -LiteralPath $dependencyPath -Algorithm SHA256).Hash.ToLowerInvariant()}
 }
 foreach($dependency in @('jobs.py','server.py')){
  $dependencyPath=Join-Path (Join-Path (Split-Path (Split-Path $scripts -Parent) -Parent) 'weapon_workbench') $dependency
  $recipeFiles += [ordered]@{path=$dependencyPath;sha256=(Get-FileHash -LiteralPath $dependencyPath -Algorithm SHA256).Hash.ToLowerInvariant()}
 }
 [ordered]@{started_utc=[DateTime]::UtcNow.ToString('o');log=$log;source_lock_sha256=(Get-FileHash -LiteralPath (Join-Path $OutDir 'source_lock.json') -Algorithm SHA256).Hash.ToLowerInvariant();
  tools=$recipeFiles;python=$Python;game_path=$GamePath;charm_path=$CharmDir;refresh_manifest=[bool]$RefreshManifest;write_runtime_catalog=[bool]$WriteRuntimeCatalog
 } | ConvertTo-Json -Depth 6 | Set-Content -LiteralPath (Join-Path $OutDir 'pipeline_recipe.json') -Encoding utf8
 Py 'collect_tool_evidence.py'
 Py 'probe_weapon_export_routes.py'
 Py 'probe_exe_reflection.py'
 Py 'index_supplemental.py'
 if($RefreshManifest){Py 'manifest_catalog.py'}else{Py 'manifest_catalog.py' -extra @('--offline')}
 @('80C304B0','80C2FF98','80C2FF9D','80C2FFB7','80C2FFA8','80C0D76F','80A00000','80A00001','80A02004','80A04000') | Set-Content -LiteralPath (Join-Path $OutDir 'pipeline_seeds.txt') -Encoding ascii
 ReadTags 'pipeline_seeds.txt'
 Py 'trace_player.py';ReadTags 'plan_player_components.txt';Py 'trace_player.py'
 Py 'trace_inventory.py' -extra @('--plan');ReadTags 'plan_inventory_map.txt'
 Py 'trace_inventory.py';ReadTags 'plan_inventory_items.txt';Py 'trace_inventory.py'
 Py 'trace_perks.py' -extra @('--plan');ReadTags 'plan_native_perk_tables.txt';Py 'trace_perks.py'
 Py 'trace_subclasses.py' -extra @('--plan');ReadTags 'plan_subclass_roots.txt';Py 'trace_subclasses.py'
 Py 'trace_native_selections.py' -extra @('--plan');ReadTags 'plan_native_plugsets.txt';Py 'trace_native_selections.py'
 Py 'trace_item_properties.py'
 Py 'trace_runtime_schemas.py' -extra @('--plan');ReadTags 'plan_runtime_schemas.txt';Py 'trace_runtime_schemas.py'
 Py 'decode_controls.py' -extra @('--plan');ReadTags 'plan_native_controls.txt';Py 'decode_controls.py'
 Py 'plan_auxiliary.py';ReadTags 'plan_animation_bank_candidates.txt' -AllowPartial
 Py 'index_hash64.py' -extra @('--source-lock',(Join-Path $OutDir 'source_lock_extended.json'))
 Py 'trace_candidates.py'
 for($round=0;$round -lt 4;$round++){
  $pending=@(Get-Content -LiteralPath (Join-Path $OutDir 'plan_reference_candidates.txt') | Where-Object {![string]::IsNullOrWhiteSpace($_)})
  if($pending.Count -eq 0){break}
  if($pending.Count -gt 512){throw 'Reference expansion exceeds this bounded research stage; review the plan before extending scope.'}
  ReadTags 'plan_reference_candidates.txt' -AllowPartial;Py 'trace_candidates.py'
 }
 # A newly extracted component can refer to a shipped dynamic type outside
 # the initial sandbox/startup scope. Follow only its explicit type pointer.
 Py 'trace_runtime_schemas.py' -extra @('--plan');ReadTags 'plan_runtime_schemas.txt';Py 'trace_runtime_schemas.py'
 Py 'probe_current_native_schemas.py'
 Py 'probe_ability_manager.py'
 Py 'probe_current_ability_links.py'
 Py 'probe_current_ability_input.py'
 Py 'probe_current_ability_bind_followup.py'
 Py 'probe_current_ability_provider.py'
 Py 'probe_current_typed_player_record.py'
 Py 'probe_activity_schemas.py' -extra @('--plan');ReadTags 'plan_activity_runtime_schemas.txt' -AllowPartial;Py 'probe_activity_schemas.py'
 Py 'trace_semantic_candidates.py';Py 'trace_control_pool.py';Py 'trace_action_graph.py';Py 'trace_control_rig.py'
 Py 'probe_action_lookup.py'
 Py 'trace_sandbox_configuration.py'
 Py 'inspect_pool_aliases.py';ReadTags 'plan_pool_aliases.txt';Py 'inspect_pool_aliases.py'
 Py 'trace_name_candidates.py' -extra @('--wordlist',(Join-Path $CharmDir 'wordlist.txt.gz'))
 Py 'probe_rig_mapping.py'
 Py 'probe_current_control_rig.py'
 Py 'probe_current_rig_getter.py'
 Py 'probe_current_clip_codec.py'
 Py 'probe_current_failed_rotations.py'
 Py 'probe_current_control_codec.py' -extra @('--native-all-frames')
 Py 'probe_current_starts_type.py'
 Py 'probe_current_default_solver.py'
 Py 'probe_current_native_buffer_chain.py'
 Py 'probe_current_source_groups.py'
 Py 'export_skeleton.py'
 if($WriteRuntimeCatalog){
  Py 'build_coverage.py' -extra @('--runtime')
  & $Python (Join-Path (Split-Path $scripts -Parent) 'build_guardian_loadout_catalog.py') --source $OutDir --output 'src/main/resources/data/destiny2mod/guardian_skill_definitions.json' --evidence (Join-Path $OutDir 'loadout_catalog_evidence.json')
  if($LASTEXITCODE -ne 0){throw 'Shared configuration catalogue generation failed'}
 }else{Py 'build_coverage.py'}
 foreach($file in $recipeFiles){
  if((Get-FileHash -LiteralPath $file.path -Algorithm SHA256).Hash.ToLowerInvariant() -ne $file.sha256){throw "Tool changed during research run: $($file.path). Rerun the completed recipe before accepting its output."}
 }
 Write-Output 'Research pipeline finished. No skill-animation binding, FP/TP retarget, original event timing or end-to-end game acceptance is implied.'
}finally{Stop-Transcript | Out-Null}
