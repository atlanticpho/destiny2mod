$ErrorActionPreference = 'Stop'
$perkRoot = Split-Path $PSScriptRoot -Parent
$perkOutput = 'E:/destiny2mod-workspace/research/runs/perk-runtime'
New-Item -ItemType Directory -Path $perkOutput -Force | Out-Null
$perkInit = Join-Path $perkOutput 'tests.gradle'
@'
allprojects {
    afterEvaluate {
        sourceSets.gameTest.java.exclude('**/RangeClientSmoke.java')
        neoForge.runs.gameTestServer {
            gameDirectory = project.file('E:/destiny2mod-workspace/research/runs/perk-runtime/gametest')
            systemProperty 'neoforge.enabledGameTestNamespaces', 'destiny2mod_perks'
        }
    }
}
'@ | Set-Content -LiteralPath $perkInit -Encoding utf8
& (Join-Path $PSScriptRoot 'build-windows.ps1') -Tasks @(
    'runGameTestServer', '-PgameTests', '--no-configuration-cache', '--init-script', $perkInit)
exit $LASTEXITCODE
