#requires -Version 5.1
<#
.SYNOPSIS
Offline Java 21 compile check for Minecraft 1.21.1 / NeoForge 21.1.233 / GeckoLib 4.9.2.
.DESCRIPTION
Run from any directory. No Gradle invocation, downloads, source edits, or old project
classes on the classpath. Each run writes only build/walker-integration-checks/<run>.
Main sources are enumerated afresh. -IncludeGameTests also compiles src/gameTest/java
in a separate pass against this run's main classes. -PrepareOnly validates inputs and
writes reproducible javac argument files without compiling project sources.

Dependency pins were recovered from build/moddev/clientSmokeLegacyClasspath.txt,
build/*/javac.args and the declared compileOnly dependencies. The old javac args
contain build tools and conflicting versions; they are NOT reused as a classpath.
This is a source/type check, not Gradle check, packaging, Mixin annotation processing,
resource validation, or a game launch. Annotation processors are disabled explicitly.

Exit codes: 0 success (or preparation only); javac failure code on compile error;
1 preflight failure; 3 source files changed while the compiler was running.
.EXAMPLE
pwsh -NoProfile -File .\tools\walker_integration\compile-check.ps1 -PrepareOnly
.EXAMPLE
pwsh -NoProfile -File .\tools\walker_integration\compile-check.ps1 -IncludeGameTests
#>
[CmdletBinding()]
param(
    [switch]$PrepareOnly,
    [switch]$IncludeGameTests,
    [string]$JdkHome = $env:JAVA_HOME,
    [string[]]$CacheRoot = @(),
    [ValidateRange(512, 16384)][int]$MaxHeapMB = 4096
)

Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
# PowerShell 7 can optionally convert native nonzero exits into exceptions.
if (Test-Path variable:PSNativeCommandUseErrorActionPreference) {
    $PSNativeCommandUseErrorActionPreference = $false
}
$repo = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
$outputBase = 'E:/destiny2mod-workspace/research/runs/walker-integration-checks'
$utf8 = New-Object System.Text.UTF8Encoding($false)

function Write-Utf8([string]$Path, [string[]]$Lines) {
    [IO.File]::WriteAllLines($Path, $Lines, $utf8)
}
function Quote-Javac([string]$Value) {
    if ($Value.Contains('"') -or $Value.Contains("`n") -or $Value.Contains("`r")) {
        throw "Unsupported character in javac argument: $Value"
    }
    '"' + $Value.Replace('\', '/') + '"'
}
function Get-Sources([string]$Root) {
    @(Get-ChildItem -LiteralPath $Root -Recurse -File -Filter '*.java' |
        Sort-Object FullName | ForEach-Object { $_.FullName })
}
function Get-SourceSnapshot([string[]]$Paths) {
    foreach ($path in $Paths) {
        [pscustomobject]@{ path = $path; sha256 = (Get-FileHash -LiteralPath $path -Algorithm SHA256).Hash }
    }
}
function Assert-JarEntry([string]$Path, [string]$Entry) {
    $zip = [IO.Compression.ZipFile]::OpenRead($Path)
    try {
        if ($null -eq $zip.GetEntry($Entry)) { throw "Missing $Entry in $Path" }
    } finally { $zip.Dispose() }
}

try {
    $properties = Get-Content -LiteralPath (Join-Path $repo 'gradle.properties') -Raw
    foreach ($pair in @(@('minecraft_version','1.21.1'), @('neo_version','21.1.233'), @('geckolib_version','4.9.2'))) {
        $pattern = '(?m)^' + [regex]::Escape($pair[0]) + '\s*=\s*' + [regex]::Escape($pair[1]) + '\s*$'
        if ($properties -notmatch $pattern) { throw "Version pin mismatch: expected $($pair[0])=$($pair[1]). Update the dependency lock deliberately." }
    }
    if (-not $JdkHome) {
        $javacCommand = Get-Command javac.exe -ErrorAction Stop
        $JdkHome = Split-Path (Split-Path $javacCommand.Source -Parent) -Parent
    }
    $JdkHome = (Resolve-Path -LiteralPath $JdkHome).Path
    $javac = Join-Path $JdkHome 'bin/javac.exe'
    if (-not (Test-Path -LiteralPath $javac -PathType Leaf)) { throw "JDK javac not found: $javac" }
    $release = Get-Content -LiteralPath (Join-Path $JdkHome 'release') -Raw
    if ($release -notmatch '(?m)^JAVA_VERSION="21(?:\.|"|-)') { throw "A JDK 21 installation is required: $JdkHome" }

    # Only one concrete version/classifier per module. No cache-wide wildcard jars.
    $coordinates = @'
com.electronwill.night-config:core:3.8.3
com.electronwill.night-config:toml:3.8.3
com.github.oshi:oshi-core:6.4.10
com.google.code.findbugs:jsr305:3.0.2
com.google.code.gson:gson:2.10.1
com.google.errorprone:error_prone_annotations:2.18.0
com.google.guava:failureaccess:1.0.1
com.google.guava:guava:32.1.2-jre
com.google.guava:listenablefuture:9999.0-empty-to-avoid-conflict-with-guava
com.google.j2objc:j2objc-annotations:2.8
com.ibm.icu:icu4j:73.2
com.machinezoo.noexception:noexception:1.7.1
com.mojang:authlib:6.0.54
com.mojang:blocklist:1.0.10
com.mojang:brigadier:1.3.10
com.mojang:datafixerupper:8.0.16
com.mojang:logging:1.2.7
com.mojang:patchy:2.2.10
com.mojang:text2speech:1.17.9
commons-codec:commons-codec:1.16.0
commons-io:commons-io:2.15.1
commons-logging:commons-logging:1.2
cpw.mods:bootstraplauncher:2.0.2
cpw.mods:modlauncher:11.0.5
cpw.mods:securejarhandler:3.0.8
io.netty:netty-buffer:4.1.97.Final
io.netty:netty-codec:4.1.97.Final
io.netty:netty-common:4.1.97.Final
io.netty:netty-handler:4.1.97.Final
io.netty:netty-resolver:4.1.97.Final
io.netty:netty-transport-classes-epoll:4.1.97.Final
io.netty:netty-transport-native-unix-common:4.1.97.Final
io.netty:netty-transport:4.1.97.Final
it.unimi.dsi:fastutil:8.5.12
net.fabricmc:sponge-mixin:0.15.2+mixin.0.8.7
net.java.dev.jna:jna-platform:5.14.0
net.java.dev.jna:jna:5.14.0
net.jodah:typetools:0.6.3
net.minecraftforge:srgutils:0.4.15
net.minecrell:terminalconsoleappender:1.3.0
net.neoforged.accesstransformers:at-modlauncher:10.0.1
net.neoforged.fancymodloader:earlydisplay:4.0.42
net.neoforged.fancymodloader:loader:4.0.42
net.neoforged:JarJarFileSystems:0.4.1
net.neoforged:JarJarMetadata:0.4.1
net.neoforged:JarJarSelector:0.4.1
net.neoforged:accesstransformers:10.0.1
net.neoforged:bus:8.0.5
net.neoforged:coremods:7.0.3
net.neoforged:mergetool:2.0.0:api
net.sf.jopt-simple:jopt-simple:5.0.4
org.antlr:antlr4-runtime:4.13.1
org.apache.commons:commons-compress:1.26.0
org.apache.commons:commons-lang3:3.14.0
org.apache.commons:commons-math3:3.6.1
org.apache.httpcomponents:httpclient:4.5.13
org.apache.httpcomponents:httpcore:4.4.16
org.apache.logging.log4j:log4j-api:2.22.1
org.apache.logging.log4j:log4j-core:2.22.1
org.apache.logging.log4j:log4j-slf4j2-impl:2.22.1
org.apache.maven:maven-artifact:3.8.5
org.checkerframework:checker-qual:3.33.0
org.codehaus.plexus:plexus-utils:3.3.0
org.jcraft:jorbis:0.0.17
org.jline:jline-reader:3.20.0
org.jline:jline-terminal:3.20.0
org.joml:joml:1.10.5
org.lwjgl:lwjgl-freetype:3.3.3
org.lwjgl:lwjgl-glfw:3.3.3
org.lwjgl:lwjgl-jemalloc:3.3.3
org.lwjgl:lwjgl-openal:3.3.3
org.lwjgl:lwjgl-opengl:3.3.3
org.lwjgl:lwjgl-stb:3.3.3
org.lwjgl:lwjgl-tinyfd:3.3.3
org.lwjgl:lwjgl:3.3.3
org.lz4:lz4-java:1.8.0
org.openjdk.nashorn:nashorn-core:15.4
org.ow2.asm:asm-analysis:9.8
org.ow2.asm:asm-commons:9.8
org.ow2.asm:asm-tree:9.8
org.ow2.asm:asm-util:9.8
org.ow2.asm:asm:9.8
org.slf4j:slf4j-api:2.0.9
dev.kosmx.player-anim:anim-core:2.0.1+1.21.1
dev.kosmx.player-anim:player-animation-lib-forge:2.0.1+1.21.1
top.theillusivec4.curios:curios-neoforge:9.5.1+1.21.1:api
io.github.kosmx.bendy-lib:bendy-lib-forge:5.1
io.github.llamalad7:mixinextras-neoforge:0.5.3
org.jetbrains:annotations:24.1.0
software.bernie.geckolib:geckolib-neoforge-1.21.1:4.9.2
'@ -split '\r?\n' | Where-Object { $_.Trim() }

    $roots = @((Join-Path $repo '.gradle-user')) + $CacheRoot
    if ($env:GRADLE_USER_HOME) { $roots += $env:GRADLE_USER_HOME }
    $roots += Join-Path ([Environment]::GetFolderPath('UserProfile')) '.gradle'
    $moduleRoots = @($roots | ForEach-Object {
        $full = [IO.Path]::GetFullPath($_)
        if ((Split-Path $full -Leaf) -eq 'files-2.1') { $full }
        else { Join-Path $full 'caches/modules-2/files-2.1' }
    } | Select-Object -Unique)
    $selected = New-Object 'System.Collections.Generic.List[object]'
    $neoJar = Join-Path $repo 'build/moddev/artifacts/neoforge-21.1.233.jar'
    if (-not (Test-Path -LiteralPath $neoJar -PathType Leaf)) { throw "Missing generated Minecraft/NeoForge compile artifact: $neoJar" }
    $selected.Add([pscustomobject]@{ coordinate='generated:neoforge:21.1.233'; path=$neoJar; sha256=(Get-FileHash -LiteralPath $neoJar -Algorithm SHA256).Hash })
    $seenModules = @{}
    foreach ($coordinate in $coordinates) {
        $parts = $coordinate.Trim().Split(':')
        $module = $parts[0] + ':' + $parts[1]
        if ($seenModules.ContainsKey($module)) { throw "Duplicate module in dependency lock: $module" }
        $seenModules[$module] = $true
        $filename = $parts[1] + '-' + $parts[2]
        if ($parts.Length -eq 4) { $filename += '-' + $parts[3] }
        $filename += '.jar'
        $candidates = @()
        foreach ($root in $moduleRoots) {
            $versionDir = Join-Path $root ($parts[0] + '/' + $parts[1] + '/' + $parts[2])
            if (Test-Path -LiteralPath $versionDir -PathType Container) {
                $candidates += @(Get-ChildItem -LiteralPath $versionDir -Recurse -File -Filter $filename |
                    Where-Object Name -eq $filename | Sort-Object FullName)
            }
        }
        if ($candidates.Count -eq 0) { throw "Missing cached dependency $coordinate. Supply -CacheRoot <Gradle-user-home>; this script never downloads dependencies." }
        $hashes = @($candidates | ForEach-Object { (Get-FileHash -LiteralPath $_.FullName -Algorithm SHA256).Hash } | Select-Object -Unique)
        if ($hashes.Count -ne 1) { throw "Different jar contents for $coordinate across caches; resolve cache ambiguity first." }
        $selected.Add([pscustomobject]@{ coordinate=$coordinate; path=$candidates[0].FullName; sha256=$hashes[0] })
    }
    Add-Type -AssemblyName System.IO.Compression.FileSystem
    Assert-JarEntry $neoJar 'net/minecraft/world/entity/Entity.class'
    Assert-JarEntry $neoJar 'net/minecraft/client/Minecraft.class'
    Assert-JarEntry $neoJar 'net/neoforged/neoforge/common/NeoForge.class'
    $gecko = @($selected | Where-Object coordinate -eq 'software.bernie.geckolib:geckolib-neoforge-1.21.1:4.9.2')[0]
    Assert-JarEntry $gecko.path 'software/bernie/geckolib/animatable/GeoEntity.class'

    $mainRoot = Join-Path $repo 'src/main/java'
    $mainSources = @(Get-Sources $mainRoot)
    if ($mainSources.Count -eq 0) { throw "No Java sources in $mainRoot" }
    $gameSources = @()
    if ($IncludeGameTests) {
        $gameSources = @(Get-Sources (Join-Path $repo 'src/gameTest/java'))
        if ($gameSources.Count -eq 0) { throw 'No gameTest Java sources found.' }
    }
    $sourceSnapshot = @(Get-SourceSnapshot ($mainSources + $gameSources))
    $runId = (Get-Date -Format 'yyyyMMdd-HHmmss-fff') + '-' + [guid]::NewGuid().ToString('N').Substring(0,8)
    $runDir = Join-Path $outputBase $runId
    foreach ($directory in @($runDir, "$runDir/classes/main", "$runDir/classes/gameTest", "$runDir/empty-sourcepath", "$runDir/tmp")) {
        New-Item -ItemType Directory -Path $directory -Force | Out-Null
    }
    $classpath = ($selected | ForEach-Object { $_.path }) -join ';'
    Write-Utf8 "$runDir/classpath.txt" @($classpath)
    Write-Utf8 "$runDir/dependencies.json" @((ConvertTo-Json -InputObject @($selected.ToArray()) -Depth 5))
    Write-Utf8 "$runDir/sources.json" @((ConvertTo-Json -InputObject $sourceSnapshot -Depth 5))
    Write-Utf8 "$runDir/sources-main.txt" $mainSources
    $common = @('--release','21','-encoding','UTF-8','-proc:none','-implicit:none','-g','-Xmaxerrs','200',
        '-sourcepath',(Quote-Javac "$runDir/empty-sourcepath"))
    $mainArgs = $common + @('-classpath',(Quote-Javac $classpath),'-d',(Quote-Javac "$runDir/classes/main"))
    $mainArgs += @($mainSources | ForEach-Object { Quote-Javac $_ })
    Write-Utf8 "$runDir/javac-main.args" $mainArgs
    if ($IncludeGameTests) {
        Write-Utf8 "$runDir/sources-gameTest.txt" $gameSources
        $gameArgs = $common + @('-classpath',(Quote-Javac ("$runDir/classes/main;" + $classpath)),
            '-d',(Quote-Javac "$runDir/classes/gameTest"))
        $gameArgs += @($gameSources | ForEach-Object { Quote-Javac $_ })
        Write-Utf8 "$runDir/javac-gameTest.args" $gameArgs
    }
    $result = [ordered]@{
        status='prepared'; startedUtc=[DateTime]::UtcNow.ToString('o'); jdk=$JdkHome
        mainSourceCount=$mainSources.Count; gameTestSourceCount=$gameSources.Count
        dependencyCount=$selected.Count; output=$runDir; annotationProcessing=$false
        exitCode=$null
    }
    Write-Utf8 "$runDir/result.json" @((ConvertTo-Json $result -Depth 5))
    Write-Host "JDK: $JdkHome"
    Write-Host "Sources: main=$($mainSources.Count), gameTest=$($gameSources.Count); jars=$($selected.Count)"
    Write-Host "Output: $runDir"
    if ($PrepareOnly) {
        Write-Host 'PREPARED ONLY: no project compilation was executed. Rerun without -PrepareOnly to compile current sources.'
        exit 0
    }
    $result.status = 'running'
    Write-Utf8 "$runDir/result.json" @((ConvertTo-Json $result -Depth 5))
    $stages = @('main')
    if ($IncludeGameTests) { $stages += 'gameTest' }
    $compilerExit = 0
    Push-Location -LiteralPath $runDir
    try {
        foreach ($stage in $stages) {
            # Working directory also captures javac crash argument dumps within this run.
            $invokeArgs = @("-J-Xmx${MaxHeapMB}m", '-J-Dfile.encoding=UTF-8',
                '-J-Dstdout.encoding=UTF-8', '-J-Dstderr.encoding=UTF-8',
                "-J-Djava.io.tmpdir=$runDir/tmp", "-J-XX:ErrorFile=$runDir/hs_err_pid%p.log", "@javac-$stage.args")
            Write-Utf8 "$runDir/command-$stage.json" @((ConvertTo-Json @{ executable=$javac; arguments=$invokeArgs; workingDirectory=$runDir }))
            # Read both pipes asynchronously so compiler diagnostics cannot deadlock or
            # turn into NativeCommandError exceptions on Windows PowerShell 5.1.
            $startInfo = New-Object System.Diagnostics.ProcessStartInfo
            $startInfo.FileName = $javac
            $startInfo.WorkingDirectory = $runDir
            $startInfo.UseShellExecute = $false
            $startInfo.CreateNoWindow = $true
            $startInfo.RedirectStandardOutput = $true
            $startInfo.RedirectStandardError = $true
            $startInfo.StandardOutputEncoding = $utf8
            $startInfo.StandardErrorEncoding = $utf8
            $startInfo.Arguments = ($invokeArgs | ForEach-Object { '"' + $_ + '"' }) -join ' '
            $compiler = New-Object System.Diagnostics.Process
            $compiler.StartInfo = $startInfo
            try {
                if (-not $compiler.Start()) { throw 'Could not start javac.' }
                $stdout = $compiler.StandardOutput.ReadToEndAsync()
                $stderr = $compiler.StandardError.ReadToEndAsync()
                $compiler.WaitForExit()
                $compilerExit = $compiler.ExitCode
                Write-Utf8 "$runDir/javac-$stage.stdout.log" @($stdout.GetAwaiter().GetResult())
                Write-Utf8 "$runDir/javac-$stage.stderr.log" @($stderr.GetAwaiter().GetResult())
            } finally { $compiler.Dispose() }
            Get-Content -LiteralPath "$runDir/javac-$stage.stdout.log"
            Get-Content -LiteralPath "$runDir/javac-$stage.stderr.log"
            if ($compilerExit -ne 0) { break }
        }
    } finally { Pop-Location }
    $result.exitCode = $compilerExit
    $result.status = if ($compilerExit -eq 0) { 'passed' } else { 'failed' }
    $currentSources = @(Get-Sources $mainRoot)
    if ($IncludeGameTests) { $currentSources += @(Get-Sources (Join-Path $repo 'src/gameTest/java')) }
    $after = @(Get-SourceSnapshot $currentSources)
    $beforeKeys = @($sourceSnapshot | ForEach-Object { $_.path + ':' + $_.sha256 })
    $afterKeys = @($after | ForEach-Object { $_.path + ':' + $_.sha256 })
    if (@(Compare-Object $beforeKeys $afterKeys).Count -gt 0) {
        $result.status = 'sources-changed'
        if ($compilerExit -eq 0) { $compilerExit = 3 }
        Write-Warning 'Sources changed during compilation. Rerun after editing has stopped.'
    }
    $result.finishedUtc = [DateTime]::UtcNow.ToString('o')
    $result.scriptExitCode = $compilerExit
    Write-Utf8 "$runDir/result.json" @((ConvertTo-Json $result -Depth 5))
    Write-Host "Result: $($result.status); exit=$compilerExit; $runDir/result.json"
    exit $compilerExit
} catch {
    $failureMessage = $_.Exception.Message
    if ((Test-Path variable:result) -and (Test-Path variable:runDir)) {
        $result.status = 'error'
        $result.error = $failureMessage
        $result.scriptExitCode = 1
        Write-Utf8 "$runDir/result.json" @((ConvertTo-Json $result -Depth 5))
    }
    [Console]::Error.WriteLine($failureMessage)
    exit 1
}
