$ErrorActionPreference='Stop'
$CharmDirectory='D:/download/Charm_Latest';$Strategy='DESTINY2_LATEST';$GameDirectory='E:/SteamLibrary/steamapps/common/Destiny 2'
$script=Get-Content -Raw "$PSScriptRoot/find_source.ps1"
Invoke-Expression $script.Substring($script.IndexOf('Add-Type'),$script.IndexOf('$null=New-Item')-$script.IndexOf('Add-Type'))
$dx=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'DirectXTexNet.dll'))
$null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path $CharmDirectory 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
$rows=@()
foreach($tag in @('80C3A566','80C3A569','80C3A6E0','80C3A56B','80A68426','80A6832F','80C3A564','80A683BC','80A6841E')){
 $hash=$a.GetType('Tiger.FileHash').GetConstructor(@([string])).Invoke(@($tag))
 $tex=$a.GetTypes().Where({$_.Name -eq 'Texture'})[0].GetConstructors()[0].Invoke([object[]](,$hash))
 $scratch=$tex.GetScratchImage();$meta=$scratch.GetMetadata()
 $rows+=@{tag=$tag;format=[string]$meta.Format;width=$meta.Width;height=$meta.Height;array=$meta.ArraySize;mips=$meta.MipLevels;misc=[string]$meta.MiscFlags}
 if($tag -eq '80C3A6E0'){
  $rgba=$scratch
  $stream=[IO.File]::Create('E:/A1/loot/cubemap.rgba')
  try {for($face=0;$face -lt 6;$face++){
   $slice=$rgba.GetImage(0,$face,0);$bytes=New-Object byte[] ($slice.RowPitch*$slice.Height)
   [Runtime.InteropServices.Marshal]::Copy($slice.Pixels,$bytes,0,$bytes.Length)
   for($row=0;$row -lt $slice.Height;$row++){$stream.Write($bytes,$row*$slice.RowPitch,$slice.Width*4)}
  }} finally {$stream.Dispose()}
 }
 $scratch.Dispose()
}
$rows|ConvertTo-Json|Set-Content E:/A1/loot/texture_formats.json -Encoding utf8
$rows|Format-Table
