[CmdletBinding()]
param([Parameter(ValueFromRemainingArguments=$true)][string[]]$GradleTasks = @('build','compileGameTestJava'))
$ErrorActionPreference = 'Stop'
$walkerRepo = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '../..'))
$walkerJava = 'C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin/java.exe'
$walkerCli = Join-Path $walkerRepo '.gradle-user/wrapper/dists/gradle-9.2.1-bin/9fgc9dy84duywbml6zqd0l4mo/gradle-9.2.1/lib/gradle-gradle-cli-main-9.2.1.jar'
$walkerTmp = 'E:/destiny2mod-workspace/research/runs/java-tmp'
New-Item -ItemType Directory -Force -Path $walkerTmp | Out-Null
$previousJavaOptions=$env:JAVA_TOOL_OPTIONS
try {
    # Process-local workaround for this machine's JDK Unix-domain NIO pipe error.
    # Propagate to NeoForm and other Gradle child JVMs as well as the launcher.
    $env:JAVA_TOOL_OPTIONS="$previousJavaOptions -Djava.nio.channels.spi.SelectorProvider=sun.nio.ch.WindowsSelectorProvider -Djava.net.preferIPv4Stack=true -Djdk.net.unixdomain.tmpdir=$($walkerTmp.Replace('\','/'))".Trim()
    $walkerJvm=@('-Xmx4096m',"-Djava.io.tmpdir=$walkerTmp",'-Dorg.gradle.internal.instrumentation.agent=false',
        '-Dorg.gradle.jvmargs=-Xmx4096m -Djava.nio.channels.spi.SelectorProvider=sun.nio.ch.WindowsSelectorProvider')
    & $walkerJava @walkerJvm -cp $walkerCli org.gradle.launcher.GradleMain --no-daemon --offline --no-watch-fs --no-configuration-cache --console=plain -g (Join-Path $env:USERPROFILE '.gradle') -p $walkerRepo @GradleTasks
    $walkerExit=$LASTEXITCODE
} finally { $env:JAVA_TOOL_OPTIONS=$previousJavaOptions }
exit $walkerExit
