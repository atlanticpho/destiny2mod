param([Parameter(Mandatory=$true)][string]$OutDir)
$ErrorActionPreference='Stop'
Set-StrictMode -Version Latest
if(Test-Path -LiteralPath $OutDir){throw 'Refusing to overwrite an existing output directory'}
$root='E:/destiny2mod-template-1.21.10'
$charm=[IO.Path]::GetFullPath('D:/download/Charm_Latest')
$tiger=Join-Path $charm 'Tiger.dll'
if((Get-FileHash -LiteralPath $tiger -Algorithm SHA256).Hash.ToLowerInvariant() -ne 'a3eed5a0497b41721aa8a8df85648ae56781970e8c90003f755b3b0b6b07d77c'){throw 'Tiger binary differs'}
$assembly=[Reflection.Assembly]::LoadFrom($tiger)
$strategy=$assembly.GetType('Tiger.TigerStrategy')
$latest=[Enum]::Parse($strategy,'DESTINY2_LATEST')
$strategyApi=$assembly.GetType('Tiger.Strategy')
$strategyApi.GetMethod('AddNewStrategy').Invoke($null,@($latest,'E:/SteamLibrary/steamapps/common/Destiny 2/packages',$true)) | Out-Null
$deserializerType=$assembly.GetType('Tiger.SchemaDeserializer')
$deserializerType.GetMethod('Setup',[Reflection.BindingFlags]'Public,Static,FlattenHierarchy').Invoke($null,@()) | Out-Null
$deserializer=$deserializerType.GetMethod('Get',[Reflection.BindingFlags]'Public,Static,FlattenHierarchy',$null,[Type[]]@(),$null).Invoke($null,@())
$baseline=[ordered]@{}
foreach($tag in @('80803685','80803653','80809080','808095CB')){
 $queryArgs=[object[]]@([Convert]::ToUInt32($tag,16),$null)
 $found=$deserializerType.GetMethod('TryGetSchemaType').Invoke($deserializer,$queryArgs)
 $baseline[$tag]=[ordered]@{present=[bool]$found;type=$(if($found){$queryArgs[1].FullName}else{$null})}
 if($found){throw "Current source overlay would shadow an existing type: $tag"}
}
$source=Join-Path $PSScriptRoot 'CurrentSkillStructures.cs'
# The installed Tiger targets .NET8, this isolated PowerShell host uses .NET10.
# CS1701 is the compiler's framework-unification warning; record both versions below.
Add-Type -Path $source -ReferencedAssemblies $tiger -CompilerOptions '/nowarn:1701'
# Refresh only Tiger's ordinary managed schema discovery after loading the overlay.
# This is not the Destiny executable's runtime type cache or materialized objects.
$deserializerType.GetMethod('Initialise',[Reflection.BindingFlags]'NonPublic,Instance').Invoke($deserializer,@()) | Out-Null
$sourceRaw='E:/destiny2mod-workspace/research/runs/current-snare-bomb-source-20261011/raw/80C30F9F.bin'
if((Get-FileHash -LiteralPath $sourceRaw -Algorithm SHA256).Hash.ToLowerInvariant() -ne 'df87882c3727b1186b1d019ba29eaca0e0b2a76c644b51512fe68b075725389f'){throw 'Current raw differs'}
$readerType=$assembly.GetType('Tiger.TigerReader')
$reader=$readerType.GetConstructor([Type[]]@([string])).Invoke(@([string]$sourceRaw))
$method=$deserializerType.GetMethods() | Where-Object {$_.Name -eq 'DeserializeSchema' -and -not $_.IsGenericMethod}
$records=[Collections.Generic.List[object]]::new()
foreach($offset in @(10360,11000)){
 $reader.Seek([long]$offset,[IO.SeekOrigin]::Begin) | Out-Null
 $modifier=$method.Invoke($deserializer,@($reader,[CurrentSkillSource.Modifier3685]))
 $behavior=$modifier.Behavior.GetValue($reader)
 if($null -eq $behavior -or $behavior.GetType() -ne [CurrentSkillSource.Behavior3653]){throw 'Current behavior type not resolved'}
 $expressions=[Collections.Generic.List[object]]::new()
 foreach($field in @('Field1AA3E601','FieldA6B0D151')){
  $expression=$behavior.$field.Value.Field45DEE76F.Value
  $code=[byte[]]@($expression.FieldBA6E80F4 | ForEach-Object {$_.Value})
  $values=@($expression.FieldE9DC4A52 | ForEach-Object {,@([float]$_.Vec.X,[float]$_.Vec.Y,[float]$_.Vec.Z,[float]$_.Vec.W)})
  $constantBytes=@($values | ForEach-Object {$v=$_; [byte[]]$raw=@([BitConverter]::GetBytes([single]$v[0])+[BitConverter]::GetBytes([single]$v[1])+[BitConverter]::GetBytes([single]$v[2])+[BitConverter]::GetBytes([single]$v[3])); [Convert]::ToHexString($raw).ToLowerInvariant()})
  $expressions.Add([ordered]@{field=$field;bytecode_count=$expression.FieldBA6E80F4.Count;bytecode_data_offset=$expression.FieldBA6E80F4.Offset.AbsoluteOffset;bytecode_hex=[Convert]::ToHexString($code).ToLowerInvariant();constants_count=$expression.FieldE9DC4A52.Count;constants_data_offset=$expression.FieldE9DC4A52.Offset.AbsoluteOffset;constants_raw16_hex=$constantBytes;constants=$values})
 }
 $records.Add([ordered]@{modifier_offset=$offset;modifier_type='80803685';behavior_offset=$modifier.Behavior.AbsoluteOffset;behavior_class=('{0:X8}' -f $modifier.Behavior.ResourceClassHash);resolved_type=$behavior.GetType().FullName;field30_is_null=($null -eq $behavior.Field0F078870.GetValue($reader));field38_is_null=($null -eq $behavior.Field3B28DB80.GetValue($reader));expressions=@($expressions.ToArray())})
}
$reader.Dispose()
$methodPins=[Collections.Generic.List[object]]::new()
$methodTypes=@($deserializerType,$assembly.GetType('Tiger.ResourcePointer'),$assembly.GetType('Tiger.RelativePointer'),$assembly.GetType('Tiger.DynamicStruct`1').MakeGenericType([CurrentSkillSource.Expression9080]),$assembly.GetType('Tiger.DynamicArray`1').MakeGenericType($assembly.GetType('Tiger.Schema.SUInt8')),$assembly.GetType('Tiger.DynamicArray`1').MakeGenericType($assembly.GetType('Tiger.Schema.Vec4')))
foreach($type in $methodTypes){
 foreach($m in $type.GetMethods([Reflection.BindingFlags]'Public,NonPublic,Instance,DeclaredOnly') | Where-Object {$_.Name -in @('DeserializeSchema','Deserialize','GetValue','ReadElement','GetSchemaTypeSize') -and -not $_.IsGenericMethod}){
  $body=$m.GetMethodBody()
  if($null -ne $body){$il=$body.GetILAsByteArray();$methodPins.Add([ordered]@{declaring_type=$type.FullName;method=$m.ToString();module_mvid=$m.Module.ModuleVersionId.ToString();metadata_token=$m.MetadataToken;il_bytes=$il.Length;il_sha256=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($il)).ToLowerInvariant()})}
 }
}
$loaded=@([AppDomain]::CurrentDomain.GetAssemblies() | Where-Object {$_.Location.StartsWith($charm,[StringComparison]::OrdinalIgnoreCase)} | ForEach-Object {[ordered]@{name=$_.FullName;path=$_.Location;sha256=(Get-FileHash -LiteralPath $_.Location -Algorithm SHA256).Hash.ToLowerInvariant()}})
$result=[ordered]@{backend='Tiger.SchemaDeserializer with explicitly current compiler-derived source structs';runtime=[ordered]@{powershell=$PSVersionTable.PSVersion.ToString();framework=[Runtime.InteropServices.RuntimeInformation]::FrameworkDescription;tiger_assembly=$assembly.FullName;tiger_target_framework=$assembly.GetCustomAttributesData() | Where-Object {$_.AttributeType.FullName -eq 'System.Runtime.Versioning.TargetFrameworkAttribute'} | ForEach-Object {$_.ConstructorArguments[0].Value}};original_backend_type_baseline=$baseline;method_il_pins=@($methodPins.ToArray());loaded_backend_assemblies=$loaded;records=@($records.ToArray())}
New-Item -ItemType Directory -Path $OutDir -Force | Out-Null
$result | ConvertTo-Json -Depth 14 | Set-Content -LiteralPath (Join-Path $OutDir 'tiger_current_skill_decoded.json') -Encoding utf8
Write-Output "Decoded $($records.Count) actual current3685 pointers and four expression containers using Tiger.SchemaDeserializer."
