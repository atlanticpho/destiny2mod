param([string]$TagList='E:/A1/mobility/sparrow/presentation/components.txt',[string]$OutputDirectory='E:/A1/mobility/sparrow/presentation/graph',[int]$Depth=2,[int]$Limit=1500)
# Candidate references, not a recovered dispatch graph. Preserve offsets and types.
$ErrorActionPreference='Stop'
. (Join-Path $PSScriptRoot '../weapon_pipeline/charm_bridge.ps1') -Action tags -TagList $TagList -OutputDirectory $OutputDirectory
$mt=$a.GetType('Tiger.Schema.Hash64Map');$mg=$mt.GetMethods([Reflection.BindingFlags]'Public,Static,FlattenHierarchy')|Where-Object {$_.Name -eq 'Get' -and $_.GetParameters().Count -eq 0}|Select-Object -First 1
$map=$mt.GetField('_map',[Reflection.BindingFlags]'NonPublic,Instance').GetValue($mg.Invoke($null,@()))
$ctor=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32]));$seen=@{};$bad=@{};$queue=[Collections.Generic.Queue[object]]::new();$edges=[Collections.Generic.List[object]]::new();$nodes=[Collections.Generic.List[object]]::new()
foreach($tag in Get-Content $TagList){$queue.Enqueue(@{tag=$tag;depth=0})}
while($queue.Count -and $seen.Count -lt $Limit){
 $work=$queue.Dequeue();$tag=$work.tag;if($seen.ContainsKey($tag)){continue};$seen[$tag]=$true
 try{$hash=$ctor.Invoke(@([Convert]::ToUInt32($tag,16)));$meta=$pr.GetFileMetadata($hash);if($meta.Size -gt 2097152){continue};$bytes=$pr.GetFileData($hash)}catch{continue}
 [IO.File]::WriteAllBytes("$OutputDirectory/raw/$tag.bin",$bytes)
 $class=('{0:X8}' -f $meta.Reference.Hash32)
 $nodes.Add(@{tag=$tag;depth=$work.depth;class=$class;type=$meta.Type;size=$bytes.Length;strings=@([regex]::Matches([Text.Encoding]::ASCII.GetString($bytes),'[ -~]{8,}')|ForEach-Object Value|Where-Object {$_ -match 'content\\|sparrow|vehicle|rider'})})
 if($work.depth -ge $Depth -or $meta.Type -notin @(8,16) -or $class -in @('80808BE0','80800000')){continue}
 for($o=0;$o+4 -le $bytes.Length;$o+=4){
  $v=[BitConverter]::ToUInt32($bytes,$o);$width=4
  if($o+8 -le $bytes.Length -and $map.ContainsKey([BitConverter]::ToUInt64($bytes,$o))){$v=$map[[BitConverter]::ToUInt64($bytes,$o)];$width=8}
  if($v -lt 0x80810000L -or $v -gt 0x81FFFFFFL){continue};$dest=('{0:X8}' -f $v);if($bad.ContainsKey($dest)){continue}
  try{$fh=$ctor.Invoke(@([uint32]$v));$m=$pr.GetFileMetadata($fh);if($m.Type -notin @(8,16) -or $m.Size -gt 2097152){continue}}catch{$bad[$dest]=$true;continue}
  $edges.Add(@{source=$tag;offset=$o;width=$width;target=$dest;class=('{0:X8}' -f $m.Reference.Hash32)})
  if(!$seen.ContainsKey($dest)){$queue.Enqueue(@{tag=$dest;depth=$work.depth+1})}
 }
 Write-Output "TRACE $tag depth=$($work.depth) nodes=$($nodes.Count) pending=$($queue.Count)"
}
@{nodes=$nodes.ToArray();edges=$edges.ToArray();truncated=($queue.Count -gt 0);scope='Aligned candidate references; dispatch semantics require further decoding.'}|ConvertTo-Json -Depth 8|Set-Content "$OutputDirectory/graph.json" -Encoding utf8
