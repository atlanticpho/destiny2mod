param([string[]]$Tags=@('80C31378','80C3A71A','80C3A7B9','80C3A7BA','80C3A7BB','80C3A7BC','80C3A7BD','80BFC873'),[string]$OutputDirectory='E:/A1/loot/tags')
$ErrorActionPreference='Stop'
$CharmDirectory='D:/download/Charm_Latest';$Strategy='DESTINY2_LATEST';$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2'
$script=Get-Content -Raw "$PSScriptRoot/find_source.ps1"
Invoke-Expression $script.Substring($script.IndexOf('Add-Type'),$script.IndexOf('$null=New-Item')-$script.IndexOf('Add-Type'))
$null=New-Item -ItemType Directory -Force -Path "$OutputDirectory/raw"
$pt=$a.GetType('Tiger.PackageResourcer');$getter=$pt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$reader=$getter.Invoke($null,@());$records=@()
$mt=$a.GetType('Tiger.Schema.Hash64Map');$mg=$mt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$map=$mt.GetField('_map',[Reflection.BindingFlags]'NonPublic,Instance').GetValue($mg.Invoke($null,@()))
foreach($tag in $Tags){
 $fh=$a.GetType('Tiger.FileHash').GetConstructor(@([string])).Invoke(@($tag));$meta=$reader.GetFileMetadata($fh);$b=$reader.GetFileData($fh)
 [IO.File]::WriteAllBytes("$OutputDirectory/raw/$tag.bin",$b)
 $links=@();for($o=0;$o -le $b.Length-4;$o+=4){
  $v=[BitConverter]::ToUInt32($b,$o);$kind='32'
  if($o -le $b.Length-8 -and $map.ContainsKey([BitConverter]::ToUInt64($b,$o))){$v=$map[[BitConverter]::ToUInt64($b,$o)];$kind='64'}
  if($v -lt 0x80900000L -or $v -gt 0x83ffffffL){continue}
  try{$h=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@($v));$m=$reader.GetFileMetadata($h);$links+=@{offset=$o;target=[string]$h;kind=$kind;class=('{0:X8}' -f $m.Reference.Hash32);size=$m.Size}}catch{}
 }
 $records+=@{hash=$tag;class=('{0:X8}' -f $meta.Reference.Hash32);size=$b.Length;links=$links}
}
ConvertTo-Json -InputObject $records -Depth 6|Set-Content "$OutputDirectory/tags.json" -Encoding utf8
$records|ConvertTo-Json -Depth 6
