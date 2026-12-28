param([string]$OutputDirectory='E:/destiny2mod-workspace/art/abilities/d2_skills_245048_20261010/remaining_actions_mesh_20261012/mesh/schema_probe')
$ErrorActionPreference='Stop'
New-Item -ItemType Directory -Force -Path $OutputDirectory | Out-Null
$OutputDirectory=[IO.Path]::GetFullPath($OutputDirectory)
$empty=Join-Path $OutputDirectory 'empty.txt'
[IO.File]::WriteAllText($empty,'')
. (Join-Path $PSScriptRoot '../../weapon_pipeline/charm_bridge.ps1') -Action tags -TagList $empty -OutputDirectory $OutputDirectory
$rows=@()
foreach($type in $a.GetTypes()|Where-Object {$_.CustomAttributes | Where-Object {$_.AttributeType.Name -eq 'SchemaStructAttribute'}}){
 $rows+=@{name=$type.FullName;attributes=@($type.CustomAttributes|ForEach-Object {[string]$_});fields=@($type.GetFields()|ForEach-Object {@{name=$_.Name;type=$_.FieldType.FullName;attributes=@($_.CustomAttributes|ForEach-Object {[string]$_})}})}
}
ConvertTo-Json -InputObject @($rows) -Depth 8|Set-Content (Join-Path $OutputDirectory 'schemas.json') -Encoding utf8
Write-Output "Schemas $($rows.Count)"
