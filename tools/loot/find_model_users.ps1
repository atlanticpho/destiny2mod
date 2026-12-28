param([string]$OutputDirectory='E:/A1/loot/model-parents',[string]$PackagePattern='sr_gear|sr_npcs|sr_fx|sr_sandbox',[string[]]$References=@('80A5B709'))
$ErrorActionPreference='Stop'
$CharmDirectory='D:/download/Charm_Latest';$Strategy='DESTINY2_LATEST';$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2'
$script=Get-Content -Raw "$PSScriptRoot/find_source.ps1"
Invoke-Expression $script.Substring($script.IndexOf('Add-Type'),$script.IndexOf('$null=New-Item')-$script.IndexOf('Add-Type'))
Add-Type -TypeDefinition @'
using System;using System.Collections.Generic;
public static class LootRefs {
 static Dictionary<uint,string> words=new Dictionary<uint,string>();
 static LootRefs(){words[0x80A5B709]="loot_shared_model";}
 public static string[] Match(byte[] b){var result=new List<string>();for(int o=0;o+4<=b.Length;o+=4)if(words.TryGetValue(BitConverter.ToUInt32(b,o),out var w))result.Add(o+":"+w);return result.ToArray();}
 public static void Replace(string[] values){words.Clear();foreach(var v in values)words[Convert.ToUInt32(v,16)]=v;}
}
'@
[LootRefs]::Replace($References)
$null=New-Item -ItemType Directory -Force -Path "$OutputDirectory/raw"
$pt=$a.GetType('Tiger.PackageResourcer');$getter=$pt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$reader=$getter.Invoke($null,@());$rows=[Collections.Generic.List[object]]::new();$checked=0
foreach($entry in $reader.PackagePathsCache.GetAllPackagesMap().GetEnumerator()){
 if($entry.Value -notmatch $PackagePattern -or $entry.Value -match '_[a-z]{2}_[0-9a-f]{4}_'){continue}
 $package=$reader.GetPackage([uint16]$entry.Key)
 foreach($meta in $package.GetAllFileMetadata()){
  if($meta.Reference.Hash32 -ne 0x80809AD8L){continue}
  $bytes=$package.GetFileBytes($meta.Hash);$checked++
  $strings=@([LootRefs]::Match($bytes));if(!$strings){continue}
  [IO.File]::WriteAllBytes("$OutputDirectory/raw/$($meta.Hash).bin",$bytes)
  $rows.Add(@{hash=[string]$meta.Hash;reference=('{0:X8}' -f $meta.Reference.Hash32);size=$bytes.Length;package=$entry.Value;strings=$strings})
 }
 ConvertTo-Json -InputObject $rows.ToArray() -Depth 5|Set-Content "$OutputDirectory/matches.json" -Encoding utf8
 Write-Output "SCANNED $($entry.Value) checked=$checked matches=$($rows.Count)"
}
