# Resolve an actual referenced Wwise object/media ID. No bank/name similarity.
if(!$TagList){throw 'Audio dependency lookup requires explicit IDs'}
$wanted=[Collections.Generic.HashSet[uint32]]::new()
foreach($line in Get-Content -LiteralPath $TagList){
 if($line -notmatch '^[0-9A-F]{8}$'){throw "Invalid Wwise ID $line"}
 $null=$wanted.Add([Convert]::ToUInt32($line,16))
}
Add-Type -TypeDefinition @'
using System; using System.Collections.Generic;
public static class WeaponWwiseDependencies {
 public static uint[] Find(byte[] data,HashSet<uint> wanted) {
  var result=new List<uint>();
  if(data.Length<8 || System.Text.Encoding.ASCII.GetString(data,0,4)!="BKHD")return result.ToArray();
  for(int at=0;at+8<=data.Length;) {
   uint size=BitConverter.ToUInt32(data,at+4);long end=(long)at+8+size;
   if(end>data.Length)throw new ArgumentException("Truncated bank chunk");
   if(System.Text.Encoding.ASCII.GetString(data,at,4)=="HIRC") {
    if(size<4)throw new ArgumentException("Truncated HIRC");
    uint count=BitConverter.ToUInt32(data,at+8);int cursor=at+12;
    for(uint i=0;i<count;i++) {
     if(cursor+9>end)throw new ArgumentException("Truncated HIRC object");
     uint length=BitConverter.ToUInt32(data,cursor+1),id=BitConverter.ToUInt32(data,cursor+5);
     if(length<4 || (long)cursor+5+length>end)throw new ArgumentException("Invalid HIRC object length");
     if(wanted.Contains(id))result.Add(id);
     cursor=checked(cursor+5+(int)length);
    }
   }
   at=(int)end;
  }
  return result.ToArray();
 }
}
'@
$pt=$a.GetType('Tiger.PackageResourcer')
$getter=$pt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$reader=$getter.Invoke($null,@());$audioMatches=[Collections.Generic.List[object]]::new();$checked=0
$raw=Join-Path $OutputDirectory 'raw';$null=New-Item -ItemType Directory -Force -Path $raw
foreach($entry in $reader.PackagePathsCache.GetAllPackagesMap().GetEnumerator()){
 if($entry.Value -notmatch $PackagePattern){continue}
 $package=$reader.GetPackage([uint16]$entry.Key)
 foreach($meta in $package.GetAllFileMetadata()){
  if($meta.Type -ne 26 -or $meta.SubType -ne $(if($Action -eq 'audio-nodes'){6}else{7})){continue}
  $checked++;$bytes=$null
  if($Action -eq 'audio-nodes'){
   $bytes=$package.GetFileBytes($meta.Hash);$ids=[WeaponWwiseDependencies]::Find($bytes,$wanted)
  }else{$ids=@();if($wanted.Contains($meta.Reference.Hash32)){$ids=@($meta.Reference.Hash32)}}
  if(!$ids.Count){continue}
  if(!$bytes){$bytes=$package.GetFileBytes($meta.Hash)}
  $path=Join-Path $raw ($meta.Hash.ToString()+'.bin');[IO.File]::WriteAllBytes($path,$bytes)
  $record=@{hash=[string]$meta.Hash;metadata=$meta;sha256=(Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash}
  $record|ConvertTo-Json -Depth 6|Set-Content -LiteralPath (Join-Path $raw ($meta.Hash.ToString()+'.json')) -Encoding utf8
  $audioMatches.Add(@{hash=[string]$meta.Hash;ids=@($ids|ForEach-Object {'{0:X8}' -f $_});package=$entry.Value;sha256=$record.sha256})
 }
}
$packageSnapshot=@(Get-ChildItem -LiteralPath (Join-Path $GameDirectory 'packages') -File -Filter '*.pkg' | Sort-Object Name | ForEach-Object { "$($_.Name)|$($_.Length)|$($_.LastWriteTimeUtc.Ticks)" }) -join "`n"
$packageDigest=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData([Text.Encoding]::UTF8.GetBytes($packageSnapshot)))
@{action=$Action;checked=$checked;requested=@($wanted|ForEach-Object {'{0:X8}' -f $_});matches=$audioMatches.ToArray();strategy='DESTINY2_LATEST';package_pattern=$PackagePattern;game_directory=$GameDirectory;package_snapshot_sha256=$packageDigest;lookup_complete=$true}|ConvertTo-Json -Depth 6|Set-Content -LiteralPath (Join-Path $OutputDirectory ($Action+'.json')) -Encoding utf8
Write-Output "AUDIO_LOOKUP $Action checked=$checked matched=$($audioMatches.Count)"
