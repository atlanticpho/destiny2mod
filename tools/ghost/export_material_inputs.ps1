param([string]$OutputDirectory='E:/A1/ghost/vfx', [string]$CharmDirectory='D:/download/Charm_Latest')
$ErrorActionPreference='Stop'
$tags=@(Get-Content (Join-Path $OutputDirectory 'material_tags.txt')) + @('80CF64DF')
$list=Join-Path $OutputDirectory 'all_material_tags.txt'
$tags | Sort-Object -Unique | Set-Content -LiteralPath $list -Encoding ascii
# The bridge initializes the installed schema and saves unmodified source shader
# bytecode/constants. Its variables remain local to this extraction process.
$previousProcessDirectory=[Environment]::CurrentDirectory
Push-Location $CharmDirectory
[Environment]::CurrentDirectory=$CharmDirectory
try {
    . (Join-Path $PSScriptRoot '../weapon_pipeline/charm_bridge.ps1') -Action materials -TagList $list -OutputDirectory $OutputDirectory -CharmDirectory $CharmDirectory
    $dx=$ctx.LoadFromAssemblyPath((Join-Path $CharmDirectory 'DirectXTexNet.dll'))
    $null=$dx.GetType('DirectXTexNet.TexHelper').GetMethod('LoadInstanceFrom',[Reflection.BindingFlags]'Public,Static').Invoke($null,@([string](Join-Path $CharmDirectory 'runtimes/win-x64/native/DirectXTexNetImpl.dll')))
    $textureDir=Join-Path $OutputDirectory 'textures';$null=New-Item -ItemType Directory -Force $textureDir
    $records=@()
    foreach($tag in ($tags | Sort-Object -Unique)) {
        $hash=$a.GetType('Tiger.FileHash').GetConstructor(@([uint32])).Invoke(@([Convert]::ToUInt32($tag,16)))
        $mat=$a.GetType('Tiger.Schema.Shaders.Material').GetConstructor(@($a.GetType('Tiger.FileHash'))).Invoke(@($hash))
        $stages=@{}
        foreach($stage in @('Pixel','Vertex')) {
            $shader=$mat.$stage;$textures=@();$samplers=@();$slot=1
            foreach($tx in $shader.EnumerateTextures()) {
                if (!$tx.Texture) {continue}
                $path=Join-Path $textureDir $tx.Texture.Hash.ToString()
                $tx.Texture.SavetoFile($path,0)
                $textures+=@{slot=$tx.TextureIndex;tag=[string]$tx.Texture.Hash;png_sha256=(Get-FileHash ($path+'.png') -Algorithm SHA256).Hash}
            }
            foreach($entry in $shader.Samplers) {
                $sampler=$entry.GetSampler()
                if($sampler -and $a.GetType('Tiger.FileHashExtensions').GetMethod('GetFileMetadata').Invoke($null,@($sampler.Hash)).Type -eq 34) {
                    $samplers+=@{slot=$slot;tag=[string]$sampler.Hash;description=[string]$sampler.Sampler}
                }
                $slot++
            }
            $stages[$stage]=@{textures=$textures;samplers=$samplers}
        }
        $records+=@{material=$tag;stages=$stages}
    }
    ConvertTo-Json -InputObject @($records) -Depth 8 | Set-Content (Join-Path $OutputDirectory 'material_inputs.json') -Encoding utf8
} finally { [Environment]::CurrentDirectory=$previousProcessDirectory; Pop-Location }
