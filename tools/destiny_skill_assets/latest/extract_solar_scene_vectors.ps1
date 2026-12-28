param([Parameter(Mandatory=$true)][string]$OutputDirectory)
# Static resource extraction only. No game, VM, shader, or native code execution.
$ErrorActionPreference='Stop'
$repository=Split-Path (Split-Path (Split-Path $PSScriptRoot -Parent) -Parent) -Parent
$bridge=Join-Path $repository 'tools/weapon_pipeline/charm_bridge.ps1'
if(Test-Path -LiteralPath $OutputDirectory){throw 'Use a fresh evidence directory'}
$null=New-Item -ItemType Directory -Path $OutputDirectory
. $bridge -Action index -PackagePattern 'a^' -OutputDirectory $OutputDirectory
$gt=$a.GetType('Tiger.Schema.Globals')
$getter=$gt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$globals=$getter.Invoke($null,@())
$selectedRoot=$globals.RenderGlobals.Hash.ToString()
# Globals.Get may pick any package copy. Preserve the skill's already locked root.
$tagType=$a.GetType('Tiger.Tag`1').MakeGenericType(@($a.GetType('Tiger.Schema.SRenderGlobals')))
$hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32('80C0D766',16)))
$rootTag=$tagType.GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@($hash))
$defaults=$rootTag.TagData.GlobalChannelDefaults
$rows=@()
foreach($tag in @($rootTag,$defaults)){
 $bytes=[byte[]]$tag.GetData($false)
 $raw=Join-Path $OutputDirectory ($tag.Hash.ToString()+'.bin')
 [IO.File]::WriteAllBytes($raw,$bytes)
 $data=$tag.TagData
 $fields=@($data.GetType().GetFields()|ForEach-Object {
   @{name=$_.Name;type=$_.FieldType.FullName;attributes=@($_.GetCustomAttributesData()|ForEach-Object {$_.ToString()});value=[string]$_.GetValue($data)}
 })
 $rows+=@{tag=$tag.Hash.ToString();raw=$raw;sha256=(Get-FileHash -LiteralPath $raw -Algorithm SHA256).Hash;schema=$data.GetType().FullName;fields=$fields}
}
$named=@($globals.GlobalChannelDefaults.GetEnumerator()|ForEach-Object {@{key=('{0:X8}' -f $_.Key.Hash32);value=@($_.Value.X,$_.Value.Y,$_.Value.Z,$_.Value.W)}})
@{strategy='DESTINY2_LATEST';auto_selected_root=$selectedRoot;explicit_root='80C0D766';tiger_sha256=(Get-FileHash 'D:/download/Charm_Latest/Tiger.dll' -Algorithm SHA256).Hash;resources=$rows;named_defaults=$named;runtime_execution=$false}|ConvertTo-Json -Depth 10|Set-Content -LiteralPath (Join-Path $OutputDirectory 'scene-vectors.json') -Encoding utf8
Write-Output ('SCENE_VECTOR_SOURCES '+$rows.Count+' named='+$named.Count)
