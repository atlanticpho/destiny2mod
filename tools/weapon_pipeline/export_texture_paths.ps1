# Charm's TextureExporter rejects a period anywhere in the complete output path.
# Export only the affected images through a private dot-free directory, then move
# the files to the requested destination; package/source identities stay unchanged.
function New-WeaponTextureScratch {
 $base=@([IO.Path]::GetTempPath(),[Environment]::GetFolderPath('CommonApplicationData')) |
  Where-Object {$_ -and !([IO.Path]::GetFullPath($_).Contains('.'))} | Select-Object -First 1
 if(!$base){throw 'Charm texture export requires a dot-free temporary directory'}
 $base=[IO.Path]::GetFullPath($base)
 $path=Join-Path $base ('d2-weapon-texture-'+[Guid]::NewGuid().ToString('N'))
 $null=New-Item -ItemType Directory -Path $path
 return @{root=$base;path=[IO.Path]::GetFullPath($path)}
}
function Remove-WeaponTextureScratch($scratch) {
 $path=[IO.Path]::GetFullPath($scratch.path)
 $parent=[IO.Path]::GetDirectoryName($path)
 if($parent.TrimEnd('\','/') -ne $scratch.root.TrimEnd('\','/') -or
    [IO.Path]::GetFileName($path) -notmatch '^d2-weapon-texture-[0-9a-f]{32}$'){
  throw 'Refusing to remove a texture temporary directory outside its verified root'
 }
 Remove-Item -LiteralPath $path -Recurse -Force
}
function Save-WeaponTexture($Texture,[string]$Destination,[int]$Index=0) {
 $destination=[IO.Path]::GetFullPath($Destination)
 $null=New-Item -ItemType Directory -Force -Path ([IO.Path]::GetDirectoryName($destination))
 if(!$destination.Contains('.')){
  $Texture.SavetoFile($destination,$Index)
 }else{
  $scratch=New-WeaponTextureScratch
  try {
   $safe=Join-Path $scratch.path 'texture'
   $Texture.SavetoFile($safe,$Index)
   if(!(Test-Path -LiteralPath ($safe+'.png'))){throw "Charm did not export texture $($Texture.Hash)"}
   foreach($file in Get-ChildItem -LiteralPath $scratch.path -File){
    if(!$file.Name.StartsWith('texture.','Ordinal') -and !$file.Name.StartsWith('texture_','Ordinal')){continue}
    Move-Item -LiteralPath $file.FullName -Destination ($destination+$file.Name.Substring(7)) -Force
   }
  }finally{Remove-WeaponTextureScratch $scratch}
 }
 if(!(Test-Path -LiteralPath ($destination+'.png'))){throw "Charm did not export texture $($Texture.Hash) to $destination"}
}
function Save-WeaponTexturePlates($Entity,[string]$OutputDirectory) {
 $output=[IO.Path]::GetFullPath($OutputDirectory)
 if(!$output.Contains('.')){$Entity.SaveTexturePlates($output);return}
 $scratch=New-WeaponTextureScratch
 try {
  $Entity.SaveTexturePlates($scratch.path)
  $from=Join-Path $scratch.path 'Textures';$to=Join-Path $output 'textures'
  $null=New-Item -ItemType Directory -Force -Path $to
  if(Test-Path -LiteralPath $from){
   foreach($file in Get-ChildItem -LiteralPath $from -File){
    Move-Item -LiteralPath $file.FullName -Destination (Join-Path $to $file.Name) -Force
   }
  }
 }finally{Remove-WeaponTextureScratch $scratch}
}
