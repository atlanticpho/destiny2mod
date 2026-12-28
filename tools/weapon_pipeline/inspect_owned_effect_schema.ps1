param([Parameter(Mandatory=$true)][string]$OutputDirectory,
 [string]$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2',
 [string]$CharmDirectory='D:/download/Charm_Latest')
# Read-only schema/Investment inventory. Labels are not runtime semantics.
$ErrorActionPreference='Stop'
$null=New-Item -ItemType Directory -Force -Path $OutputDirectory
$empty=Join-Path $OutputDirectory 'empty.txt';Set-Content -LiteralPath $empty -Value '' -NoNewline -Encoding ascii
. (Join-Path $PSScriptRoot 'charm_bridge.ps1') -Action tags -TagList $empty -OutputDirectory $OutputDirectory -GameDirectory $GameDirectory -CharmDirectory $CharmDirectory
$types=@('S808067B9','S808091D9','S808091E3','S80808757','S808076AE','S80807387','S80809AD8')
$types+=@($a.GetTypes()|Where-Object {$_.Name -match '^S808(054|0978|052A)'}|Select-Object -ExpandProperty Name)
$rows=@()
foreach($name in $types){
 foreach($t in $a.GetTypes()|Where-Object {$_.Name -eq $name}){
  $fields=@();foreach($f in $t.GetFields([Reflection.BindingFlags]'Public,NonPublic,Instance')){
   $fields+=@{name=$f.Name;type=$f.FieldType.FullName;attributes=@($f.GetCustomAttributesData()|ForEach-Object {$_.ToString()})}
  }
  $rows+=@{name=$t.FullName;attributes=@($t.GetCustomAttributesData()|ForEach-Object {$_.ToString()});fields=$fields}
 }
}
$globals=@()
foreach($f in $inv.GetType().GetFields([Reflection.BindingFlags]'Public,NonPublic,Instance')|Where-Object {$_.Name -match 'perk|attribute|sandbox'}){
 $v=$f.GetValue($inv)
 $tag=if($v -and $v.PSObject.Properties['Hash']){$v.Hash.ToString()}else{$null}
 if($tag){
  $p=Join-Path $OutputDirectory ('raw/'+$tag+'.bin');[IO.File]::WriteAllBytes($p,$v.GetData($false))
  @{hash=$tag;sha256=(Get-FileHash -LiteralPath $p -Algorithm SHA256).Hash;metadata=$pr.GetFileMetadata($v.Hash)}|ConvertTo-Json -Depth 6|Set-Content -LiteralPath ([IO.Path]::ChangeExtension($p,'.json')) -Encoding utf8
 }
 $globals+=@{name=$f.Name;type=$f.FieldType.FullName;tag=$tag}
}
@{strategy='DESTINY2_LATEST';schemas=$rows;investment_fields=$globals;runtime_semantics_verified=$false}|ConvertTo-Json -Depth 10|Set-Content -LiteralPath (Join-Path $OutputDirectory 'schema-inspection.json') -Encoding utf8
Write-Output "SCHEMA_INSPECTION $($rows.Count) schemas; $($globals.Count) globals"
