# Destiny stores all faces of each mip together; Charm GetDDSBytes writes a
# one-mip header and GetRawBytes() omits the small-mip reference buffer.
function Export-WeaponNativeMips($texture,$directory,$dx) {
 $header=$texture.TagData
 if($header.Depth -ne 1 -or $header.ArraySize -notin @(1,6)){throw 'Unsupported native mip dimension'}
 [byte[]]$raw=$texture.GetRawBytes($true)
 $digest=[Convert]::ToHexString([Security.Cryptography.SHA256]::HashData($raw)).ToLowerInvariant()
 $prefix=Join-Path $directory ($texture.Hash.ToString()+'_'+$digest+'_native2')
 $format=[int]$header.GetFormat()
 $block=if($format -in @(70,71,72,79,80,81)){8}elseif($format -in @(73,74,75,76,77,78,82,83,84,94,95,96,97,98,99)){16}else{0}
 $bpp=if($format -in @(27,28,29,87,88,90,91,92,93)){4}elseif($format -in @(60,61,62,63,64)){1}elseif($format -in @(48,49,50,51,52)){2}else{0}
 if(!$block -and !$bpp){throw "Unverified native mip format $format"}
 $sizes=@();[long]$expected=0
 for($m=0;$m -lt $header.MipCount;$m++) {
  $w=[Math]::Max(1,[int]$header.Width -shr $m);$h=[Math]::Max(1,[int]$header.Height -shr $m)
  $pitch=if($block){[Math]::Max(1,[Math]::Ceiling($w/4))*[Math]::Max(1,[Math]::Ceiling($h/4))*$block}else{$w*$h*$bpp}
  $sizes+=@{width=$w;height=$h;pitch=[int]$pitch};$expected+=$pitch*$header.ArraySize
 }
 if($expected -ne $raw.Length -or $raw.Length -ne $header.DataSize){throw "Native mip byte extent $expected != $($raw.Length) != $($header.DataSize)"}
 [byte[]]$base=$texture.GetDDSBytes($header.GetFormat())
 $headerLength=if([Text.Encoding]::ASCII.GetString($base,84,4) -eq 'DX10'){148}else{128}
 $helper=$dx.GetType('DirectXTexNet.TexHelper').GetProperty('Instance').GetValue($null)
 $none=[Enum]::Parse($dx.GetType('DirectXTexNet.DDS_FLAGS'),'NONE')
 $wic=[Enum]::Parse($dx.GetType('DirectXTexNet.WIC_FLAGS'),'NONE')
 $codec=$helper.GetWICCodec([Enum]::Parse($dx.GetType('DirectXTexNet.WICCodecs'),'PNG'))
 $rgba=[Enum]::Parse($dx.GetType('DirectXTexNet.DXGI_FORMAT'),$(if($texture.IsSrgb()){'R8G8B8A8_UNORM_SRGB'}else{'R8G8B8A8_UNORM'}))
 $rows=@();$offset=0;$names=@('px','nx','py','ny','pz','nz')
 for($m=0;$m -lt $sizes.Count;$m++) {
  $size=$sizes[$m];$length=$size.pitch*$header.ArraySize
  [byte[]]$bytes=[byte[]]::new($headerLength+$length);[Array]::Copy($base,0,$bytes,0,$headerLength)
  [Array]::Copy([BitConverter]::GetBytes([uint32]$size.height),0,$bytes,12,4)
  [Array]::Copy([BitConverter]::GetBytes([uint32]$size.width),0,$bytes,16,4)
  [Array]::Copy([BitConverter]::GetBytes([uint32]$(if($block){$size.pitch}else{$size.width*$bpp})),0,$bytes,20,4)
  [Array]::Copy($raw,$offset,$bytes,$headerLength,$length);$offset+=$length
  $pin=[Runtime.InteropServices.GCHandle]::Alloc($bytes,[Runtime.InteropServices.GCHandleType]::Pinned)
  try{$scratch=$helper.LoadFromDDSMemory($pin.AddrOfPinnedObject(),[long]$bytes.Length,$none)}finally{$pin.Free()}
  try {
   if($helper.IsCompressed($scratch.GetMetadata().Format)){$decoded=$scratch.Decompress($rgba);$scratch.Dispose();$scratch=$decoded}
   $faces=@();$file=$null
   for($face=0;$face -lt $header.ArraySize;$face++) {
    $path=$prefix+'_m'+$m+$(if($header.ArraySize -eq 6){'_'+$names[$face]}else{''})+'.png'
    if(!(Test-Path -LiteralPath $path)){
     # WIC receives a native Win32 filename, including for deeply nested study outputs.
     $nativePath=[IO.Path]::GetFullPath($path)
     if(!$nativePath.StartsWith('\\?\')){
      $nativePath=if($nativePath.StartsWith('\\')){'\\?\UNC\'+$nativePath.Substring(2)}else{'\\?\'+$nativePath}
     }
     $scratch.SaveToWICFile($face,$wic,$codec,$nativePath)
    }
    if($header.ArraySize -eq 6){$faces+=@{face=$names[$face];file=$path}}else{$file=$path}
   }
   $rows+=@{mip=$m;width=$size.width;height=$size.height;file=$file;faces=$faces}
  }finally{$scratch.Dispose()}
 }
 return @{levels=$rows;source_sha256=$digest;native_bytes=$raw.Length;native_mip_count=[int]$header.MipCount;layout='mip-major, face-contiguous; exact header DataSize and full small-mip buffer'}
}
