param([string]$Root='E:/destiny2mod-workspace/art/abilities/d2_skills_245048_20261010/remaining_actions_mesh_20261012/mesh')
$ErrorActionPreference='Stop'
$j=Get-Content -LiteralPath (Join-Path $Root 'source_field_contracts.json') -Raw|ConvertFrom-Json
$targets=[Collections.Generic.HashSet[uint32]]::new()
foreach($r in $j.records.PSObject.Properties.Value){$null=$targets.Add([Convert]::ToUInt32($r.name_hash,16));foreach($f in $r.declarations.fields){$null=$targets.Add([Convert]::ToUInt32($f.name_hash,16))}}
Add-Type -TypeDefinition @'
using System;using System.IO;using System.IO.Compression;using System.Collections.Generic;
public static class SkillMeshNames {
 public static Dictionary<string,List<string>> Resolve(string file,HashSet<uint> targets){
  var result=new Dictionary<string,List<string>>();
  using(var stream=new StreamReader(new GZipStream(File.OpenRead(file),CompressionMode.Decompress))){
   string line;while((line=stream.ReadLine())!=null){
    uint v=2166136261;foreach(byte b in System.Text.Encoding.UTF8.GetBytes(line)){unchecked{v=v*16777619^b;}}
    if(targets.Contains(v)){string key=v.ToString("X8");if(!result.ContainsKey(key))result[key]=new List<string>();result[key].Add(line);}
   }
  }return result;
 }
}
'@
$resolved=[SkillMeshNames]::Resolve('D:/download/Charm_Latest/wordlist.txt.gz',$targets)
ConvertTo-Json -InputObject $resolved -Depth 5|Set-Content (Join-Path $Root 'source_field_names.json') -Encoding utf8
Write-Output ($resolved|ConvertTo-Json -Depth 5)
