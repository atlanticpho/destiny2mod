param([string]$OutputDirectory='E:/A1/loot/hashed',[string]$PackagePattern='sandbox_(?!anims|weapons)',[string]$WordsFile='',[int[]]$Types=@(8),[switch]$Unaligned)
$ErrorActionPreference='Stop'
$CharmDirectory='D:/download/Charm_Latest';$Strategy='DESTINY2_LATEST';$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2'
$script=Get-Content -Raw "$PSScriptRoot/find_source.ps1"
Invoke-Expression $script.Substring($script.IndexOf('Add-Type'),$script.IndexOf('$null=New-Item')-$script.IndexOf('Add-Type'))
Add-Type -TypeDefinition @'
using System;using System.Collections.Generic;
public static class LootWords {
 static Dictionary<uint,string> words=new Dictionary<uint,string>();
 static LootWords(){foreach(var w in new[]{"engram_consumable","engram_consumable_fx","engram_money","engram_money_trail","engram_exotic","engram_superior","engram_silver","loot_common","loot_basic","loot_superior","loot_tier_exotic","loot_tier_superior","loot_bucket_material","loot_red","engram_pickup","engram_audio_pickup"}){uint h=2166136261;foreach(var b in System.Text.Encoding.UTF8.GetBytes(w))h=unchecked((h*16777619)^b);words[h]=w;}}
 public static string[] Match(byte[] b,bool unaligned){var result=new List<string>();for(int o=0;o+4<=b.Length;o+=unaligned?1:4)if(words.TryGetValue(BitConverter.ToUInt32(b,o),out var w))result.Add(o+":"+w);return result.ToArray();}
 public static void Replace(string[] values){words.Clear();foreach(var w in values){uint h=2166136261;foreach(var b in System.Text.Encoding.UTF8.GetBytes(w))h=unchecked((h*16777619)^b);words[h]=w;}}
}
'@
if($WordsFile){[LootWords]::Replace([string[]](Get-Content -Raw $WordsFile|ConvertFrom-Json))}
$null=New-Item -ItemType Directory -Force -Path "$OutputDirectory/raw"
$pt=$a.GetType('Tiger.PackageResourcer');$getter=$pt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$reader=$getter.Invoke($null,@());$rows=[Collections.Generic.List[object]]::new();$checked=0
foreach($entry in $reader.PackagePathsCache.GetAllPackagesMap().GetEnumerator()){
 if($entry.Value -notmatch $PackagePattern -or $entry.Value -match '_[a-z]{2}_[0-9a-f]{4}_'){continue}
 $package=$reader.GetPackage([uint16]$entry.Key)
 foreach($meta in $package.GetAllFileMetadata()){
  if($meta.Type -notin $Types -or $meta.Size -gt 2097152 -or $meta.Size -lt 12){continue}
  $bytes=$package.GetFileBytes($meta.Hash);$checked++
  $strings=@([LootWords]::Match($bytes,[bool]$Unaligned));if(!$strings){continue}
  [IO.File]::WriteAllBytes("$OutputDirectory/raw/$($meta.Hash).bin",$bytes)
  $rows.Add(@{hash=[string]$meta.Hash;reference=('{0:X8}' -f $meta.Reference.Hash32);size=$bytes.Length;package=$entry.Value;strings=$strings})
 }
 ConvertTo-Json -InputObject $rows.ToArray() -Depth 5|Set-Content "$OutputDirectory/matches.json" -Encoding utf8
 Write-Output "SCANNED $($entry.Value) checked=$checked matches=$($rows.Count)"
}
