# Called only for texture tags reached through typed graphics image containers.
if(!$TagList){throw 'hud-textures requires TagList'}
$dx=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'DirectXTexNet.dll'))
$null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path $CharmDirectory 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
$directory=Join-Path $OutputDirectory 'textures';$null=New-Item -ItemType Directory -Force -Path $directory
$rows=@()
foreach($tag in (Get-Content -LiteralPath $TagList|Select-Object -Unique)){
 if($tag -notmatch '^[0-9A-F]{8}$'){throw "Invalid HUD texture tag $tag"}
 $hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
 $texture=$a.GetType('Tiger.Schema.Texture').GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@($hash))
 $destination=Join-Path $directory $tag
 Save-WeaponTexture $texture $destination 0
 if(!(Test-Path -LiteralPath ($destination+'.png'))){throw "HUD texture $tag did not produce PNG"}
 $hasher=[Security.Cryptography.IncrementalHash]::CreateHash([Security.Cryptography.HashAlgorithmName]::SHA256)
 try {$hasher.AppendData([byte[]]$texture.GetData());$hasher.AppendData([byte[]]$texture.GetRawBytes());$digest=[Convert]::ToHexString($hasher.GetHashAndReset()).ToLowerInvariant()} finally {$hasher.Dispose()}
 $rows+=@{tag=$tag;source_sha256=$digest;width=$texture.Width;height=$texture.Height;file=($destination+'.png')}
}
ConvertTo-Json -InputObject @($rows) -Depth 4|Set-Content -LiteralPath (Join-Path $OutputDirectory 'hud_texture_sources.json') -Encoding utf8
Write-Output "HUD_TEXTURES $($rows.Count)"
