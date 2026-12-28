if(!$TagList){throw 'tags requires TagList'}
$pm=$a.GetType('Tiger.PackageResourcer').GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$pr=$pm.Invoke($null,@());$raw=Join-Path $OutputDirectory 'raw';$null=New-Item -ItemType Directory -Force $raw
$sourceExecutable=Join-Path $GameDirectory 'destiny2.exe'
$sourceVersion=(Get-Item -LiteralPath $sourceExecutable).VersionInfo.FileVersion
$sourceExecutableSha=(Get-FileHash -LiteralPath $sourceExecutable -Algorithm SHA256).Hash.ToLowerInvariant()
function Write-ExtractedFile([string]$path,[byte[]]$bytes){
 $temporary=$path+'.extract-'+[Guid]::NewGuid().ToString('N')
 try{[IO.File]::WriteAllBytes($temporary,$bytes);[IO.File]::Move($temporary,$path,$true)}
 finally{if([IO.File]::Exists($temporary)){[IO.File]::Delete($temporary)}}
}
$report=@()
foreach($tag in (Get-Content -LiteralPath $TagList|Select-Object -Unique)){
 if($tag -notmatch '^[0-9A-F]{8}$'){throw "Invalid tag $tag"}
 try{
  $hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)));$meta=$pr.GetFileMetadata($hash)
  if($meta.Size -gt 16777216){throw 'Candidate exceeds 16 MiB limit'}
  $bytes=$pr.GetFileData($hash);$path=Join-Path $raw ($tag+'.bin');Write-ExtractedFile $path $bytes
  $record=@{hash=$tag;sha256=(Get-FileHash $path -Algorithm SHA256).Hash;metadata=$meta;source_version=$sourceVersion;source_executable_sha256=$sourceExecutableSha;source_reader='current_charm_package_read'}
  Write-ExtractedFile (Join-Path $raw ($tag+'.json')) ([Text.Encoding]::UTF8.GetBytes(($record|ConvertTo-Json -Depth 6)))
  $report+=@{hash=$tag;status='extracted';class=('{0:X8}' -f $meta.Reference.Hash32);bytes=$bytes.Length;sha256=$record.sha256.ToLowerInvariant();source_version=$sourceVersion;source_executable_sha256=$sourceExecutableSha}
 }catch{$report+=@{hash=$tag;status='unresolved';error=$_.Exception.Message}}
}
$report|ConvertTo-Json -Depth 6|Set-Content (Join-Path $OutputDirectory 'extra_tags.json') -Encoding utf8
Write-Output ($report|ConvertTo-Json -Depth 6)
