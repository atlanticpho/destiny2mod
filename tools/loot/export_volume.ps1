$ErrorActionPreference='Stop'
$CharmDirectory='D:/download/Charm_Latest';$Strategy='DESTINY2_LATEST';$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2'
$script=Get-Content -Raw "$PSScriptRoot/find_source.ps1"
Invoke-Expression $script.Substring($script.IndexOf('Add-Type'),$script.IndexOf('$null=New-Item')-$script.IndexOf('Add-Type'))
$dx=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'DirectXTexNet.dll'))
$null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path $CharmDirectory 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
$hash=$a.GetType('Tiger.FileHash').GetConstructor(@([string])).Invoke(@('80D8A478'))
$tex=$a.GetTypes().Where({$_.Name -eq 'Texture'})[0].GetConstructors()[0].Invoke([object[]](,$hash))
$scratch=$tex.GetScratchImage();$meta=$scratch.GetMetadata()
$meta|ConvertTo-Json -Depth 3|Set-Content 'E:/A1/loot/volume.json' -Encoding utf8
$rgba=$scratch.Convert([Enum]::Parse($dx.GetType('DirectXTexNet.DXGI_FORMAT'),'R8G8B8A8_UNORM'),[Enum]::ToObject($dx.GetType('DirectXTexNet.TEX_FILTER_FLAGS'),0),[float]0)
$stream=[IO.File]::Create('E:/A1/loot/volume.rgba')
try {for($z=0;$z -lt $meta.Depth;$z++){
 $slice=$rgba.GetImage(0,0,$z);$bytes=New-Object byte[] ($slice.RowPitch*$slice.Height)
 [Runtime.InteropServices.Marshal]::Copy($slice.Pixels,$bytes,0,$bytes.Length)
 for($row=0;$row -lt $slice.Height;$row++){$stream.Write($bytes,$row*$slice.RowPitch,$slice.Width*4)}
}} finally {$stream.Dispose();$rgba.Dispose();$scratch.Dispose()}

