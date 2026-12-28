# Small, owned gameplay extraction for source binding research. No mesh/audio bake.
if(!$TagList){throw 'gameplay-components requires decimal inventory hashes'}
$getReader=$a.GetType('Tiger.PackageResourcer').GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$reader=$getReader.Invoke($null,@())
function Save-GameplayTag([string]$tag,[string]$raw){
 $hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
 $meta=$reader.GetFileMetadata($hash)
 if($meta.Size -gt 16777216){throw "Gameplay resource exceeds size limit: $tag"}
 $bytes=$reader.GetFileData($hash);$path=Join-Path $raw ($tag+'.bin')
 [IO.File]::WriteAllBytes($path,$bytes)
 @{hash=$tag;sha256=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash;metadata=$meta}|ConvertTo-Json -Depth 6|Set-Content -LiteralPath (Join-Path $raw ($tag+'.json')) -Encoding utf8
 return ,$bytes
}
$results=@()
foreach($text in (Get-Content -LiteralPath $TagList|Select-Object -Unique)){
 if($text -notmatch '^[1-9][0-9]{0,9}$'){throw 'Invalid weapon inventory hash'}
 $hash=$a.GetType('Tiger.TigerHash').GetConstructor(@([uint32])).Invoke(@([uint32]$text))
 $item=$inv.GetInventoryItem($hash);$pattern=$inv.GetPatternEntityFromHash($hash)
 if(!$item -or !$pattern -or $item.TagData.InventoryItemHash.Hash32 -ne [uint32]$text){throw "Missing owned weapon pattern: $text"}
 $folder=Join-Path $OutputDirectory $text;$raw=Join-Path $folder 'raw'
 $null=New-Item -ItemType Directory -Force -Path $raw
 $null=Save-GameplayTag $item.Hash.ToString() $raw
 $null=Save-GameplayTag $pattern.Hash.ToString() $raw
 $components=@();$definitions=@{}
 foreach($tag in $pattern.Components){
  $bytes=Save-GameplayTag $tag.ToString() $raw
  if($bytes.Length -lt 32 -or [BitConverter]::ToUInt64($bytes,0) -ne $bytes.Length){throw 'Invalid component size'}
  $body=24+[BitConverter]::ToInt64($bytes,24)
  if($body -lt 4 -or $body+8 -gt $bytes.Length){throw 'Invalid component body'}
  $schema=[BitConverter]::ToUInt32($bytes,$body-4);$type='{0:X8}' -f $schema
  $runtimeType=$null
  if(($schema -shr 16) -ne 0x8080){
   if($body+16 -gt $bytes.Length){throw 'Truncated runtime type reference'}
   $owner=[BitConverter]::ToUInt32($bytes,$body);$runtime=[BitConverter]::ToUInt32($bytes,$body+4);$back=[BitConverter]::ToUInt64($bytes,$body+8)
   if($owner -ne $tag.Hash32 -or $runtime -lt 0x80810000L -or $runtime -ge 0x82000000L -or $back+16 -gt $bytes.Length){throw 'Invalid runtime type ownership'}
   if([BitConverter]::ToUInt32($bytes,$back) -ne $owner -or [BitConverter]::ToUInt32($bytes,$back+4) -ne $schema -or [BitConverter]::ToUInt64($bytes,$back+8) -ne $body){throw 'Runtime type backlink mismatch'}
   $runtimeType='{0:X8}' -f $runtime
   foreach($declaration in @($type,$runtimeType)){
    if(!$definitions.ContainsKey($declaration)){$null=Save-GameplayTag $declaration $raw;$definitions[$declaration]=$true}
   }
  }
  $components+=@{hash=$tag.ToString();schema=$type;runtime_schema=$runtimeType;body_offset=$body}
 }
 $record=@{inventory_hash=[uint32]$text;inventory_tag=$item.Hash.ToString();pattern=$pattern.Hash.ToString();content_group=$inv.GetWeaponContentGroupHash($item).ToString();components=$components;strategy='DESTINY2_LATEST'}
 $record|ConvertTo-Json -Depth 8|Set-Content -LiteralPath (Join-Path $folder 'gameplay_components.json') -Encoding utf8
 $results+=@{inventory_hash=[uint32]$text;components=$components.Count;definitions=$definitions.Count}
}
ConvertTo-Json -InputObject @($results) -Depth 4|Set-Content -LiteralPath (Join-Path $OutputDirectory 'gameplay_extraction.json') -Encoding utf8
Write-Output ($results|ConvertTo-Json -Depth 4)
