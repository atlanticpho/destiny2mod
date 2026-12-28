param([Parameter(Mandatory=$true)][string]$RunDirectory)
Add-Type -AssemblyName System.Drawing
$tex=Join-Path (Get-Location) 'src/main/resources/assets/destiny2mod/textures/entity/npc'
$sets=@{rahool=@('81099FCE','80C3A8E5','81099FCF');zavala=@('80CF282B','80CF282F');saint14=@('80BFD9B5');drifter=@('8108B750');rifle=@('80A86124','80A86128')}
foreach($pair in $sets.GetEnumerator()){
 $name=$pair.Key
 $size=if($name -eq 'rifle'){512}elseif($name -eq 'saint14'){128}else{256}
 $h=if($pair.Value.Count -gt 2){$size*2}else{$size}
 $bm=[Drawing.Bitmap]::new(($size*2),$h)
 $g=[Drawing.Graphics]::FromImage($bm)
 $g.Clear([Drawing.Color]::White)
 if($name -eq 'saint14'){$g.Clear([Drawing.Color]::Transparent)}
 $g.InterpolationMode='HighQualityBicubic'
 for($i=0;$i -lt $pair.Value.Count;$i++){
  $src=[Drawing.Bitmap]::new("$RunDirectory/in/$($pair.Value[$i]).png")
  $g.DrawImage($src,[Drawing.Rectangle]::new(($i%2*$size),([Math]::Floor($i/2)*$size),$size,$size))
  $src.Dispose()
 }
 $g.FillRectangle([Drawing.Brushes]::White,0,0,3,3)
 $bm.Save("$tex/prop_$name.png",[Drawing.Imaging.ImageFormat]::Png)
 $g.Dispose();$bm.Dispose()
}