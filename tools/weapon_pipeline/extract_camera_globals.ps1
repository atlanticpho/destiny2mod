# Resolve the current named startup map, then its typed camera_globals entry.
# This preserves resource provenance, not unknown native member semantics.
$pt=$a.GetType('Tiger.PackageResourcer')
$getter=$pt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$reader=$getter.Invoke($null,@())
$named=$pt.GetField('_activityNames',[Reflection.BindingFlags]'NonPublic,Instance').GetValue($reader)
$roots=@($named.GetEnumerator()|Where-Object {$_.Value -eq 'client_startup_globals'})
if($roots.Count -ne 1){throw 'No unique current named client_startup_globals'}
[uint64]$key=2166136261
foreach($byte in [Text.Encoding]::UTF8.GetBytes('camera_globals')){$key=(($key*16777619) -band 4294967295) -bxor $byte}
$rootHash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([uint32]$roots[0].Key))
$rootMeta=$reader.GetFileMetadata($rootHash)
if(('{0:X8}' -f $rootMeta.Reference.Hash32) -ne '8080978C'){throw 'Unknown native startup assignment map schema'}
$generic=$a.GetType('Tiger.Tag`1').MakeGenericType(@($a.GetType('Tiger.Schema.Investment.S8080978C')))
$rootTag=$generic.GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@($rootHash))
$assignments=@($rootTag.TagData.AssignmentBSL.Enumerate($rootTag.GetReader())|Where-Object {$_.ApiHash.Hash32 -eq [uint32]$key})
if($assignments.Count -ne 1 -or !$assignments[0].EntityRelationHash.IsValid()){throw 'No unique non-null camera_globals startup binding'}
$target=$assignments[0].EntityRelationHash
$raw=Join-Path $OutputDirectory 'raw';$null=New-Item -ItemType Directory -Force $raw
$resources=@()
foreach($hash in @($rootHash,$target)){
 $meta=$reader.GetFileMetadata($hash)
 if($meta.Size -gt 16777216){throw 'Camera global resource exceeds 16 MiB'}
 $path=Join-Path $raw ($hash.ToString()+'.bin');[IO.File]::WriteAllBytes($path,[byte[]]$reader.GetFileData($hash))
 $digest=(Get-FileHash $path -Algorithm SHA256).Hash
 @{hash=[string]$hash;sha256=$digest;metadata=$meta}|ConvertTo-Json -Depth 6|Set-Content ([IO.Path]::ChangeExtension($path,'.json')) -Encoding utf8
 $resources+=@{tag=[string]$hash;schema=('{0:X8}' -f $meta.Reference.Hash32);bytes=$meta.Size;sha256=$digest}
}
@{schema=1;strategy='DESTINY2_LATEST';named_root='client_startup_globals';root=[string]$rootHash;assignment_schema='8080870F';key_name='camera_globals';key=('{0:X8}' -f $key);target=[string]$target;resources=$resources}|ConvertTo-Json -Depth 6|Set-Content (Join-Path $OutputDirectory 'camera_globals_binding.json') -Encoding utf8
Write-Output "CAMERA_GLOBALS $rootHash -> $target; member decoding not asserted"
