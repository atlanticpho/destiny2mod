param([string]$OutputDirectory='E:/A1/loot')
$ErrorActionPreference='Stop'
$CharmDirectory='D:/download/Charm_Latest';$Strategy='DESTINY2_LATEST';$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2'
$script=Get-Content -Raw "$PSScriptRoot/find_source.ps1"
Invoke-Expression $script.Substring($script.IndexOf('Add-Type'),$script.IndexOf('$null=New-Item')-$script.IndexOf('Add-Type'))
$rows=@()
foreach($tag in Get-Content "$OutputDirectory/material_tags.txt"){
 $hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
 $mat=$a.GetType('Tiger.Schema.Shaders.Material').GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@($hash));$shader=$mat.Pixel
 $bytecodeType=[Enum]::ToObject($a.GetType('TfxBytecodeOp').GetMethod('ParseAll').GetParameters()[1].ParameterType,0)
 $ops=$a.GetType('TfxBytecodeOp').GetMethod('ParseAll').Invoke($null,@($shader.TFX_Bytecode,$bytecodeType))
 $vm=$a.GetType('TfxBytecodeInterpreterHLSL').GetConstructors()[0].Invoke([object[]](,$ops))
 $out=$vm.Evaluate($shader.TFX_Bytecode_Constants,$false,$mat);$outputs=@{}
 foreach($entry in $out.GetEnumerator()){$outputs[[string]$entry.Key]=$entry.Value}
 $rows+=@{material=$tag;bytecode_type=[string]$bytecodeType;outputs=$outputs;ops=@($ops|ForEach-Object {$a.GetType('TfxBytecodeOp').GetMethod('TfxToString').Invoke($null,@($_.PSObject.BaseObject,$shader.TFX_Bytecode_Constants,$mat))})}
}
ConvertTo-Json -InputObject @($rows) -Depth 8|Set-Content "$OutputDirectory/tfx.json" -Encoding utf8

