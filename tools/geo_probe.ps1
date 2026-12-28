param([string]$GeoPath)

$j = (Get-Content $GeoPath -Raw) | ConvertFrom-Json
$bones = @{}
foreach ($b in $j.'minecraft:geometry'[0].bones) { $bones[$b.name] = $b }

$originCache = @{}

function Get-Origin([string]$n) {
    if ($originCache.ContainsKey($n)) { return $originCache[$n] }
    $b = $bones[$n]
    $p = $b.parent
    $pv = @($b.pivot)
    if ([string]::IsNullOrEmpty($p)) {
        $o = @([double]$pv[0], 24.0 - [double]$pv[1], [double]$pv[2])
    } else {
        $po = Get-Origin $p
        $pp = @($bones[$p].pivot)
        $o = @(
            $po[0] + ([double]$pv[0] - [double]$pp[0]),
            $po[1] + ([double]$pp[1] - [double]$pv[1]),
            $po[2] + ([double]$pv[2] - [double]$pp[2])
        )
    }
    $originCache[$n] = $o
    return $o
}

foreach ($n in @($bones.Keys)) { if ($bones[$n].pivot) { [void](Get-Origin $n) } }

function Fmt([double[]]$v, [double]$s = 1) {
    return '(' + (($v | ForEach-Object { [math]::Round($_ / $s, 4) }) -join ', ') + ')'
}

Write-Output '== key bones (model space, blocks) =='
foreach ($n in @('views','idle_view','iron_view','camera','root','gun','body','main_body','constraint','sight_illuminated','barrel_rotate','muzzle_flash')) {
    if ($originCache.ContainsKey($n)) { Write-Output (('{0,-20} {1}' -f $n, (Fmt $originCache[$n] 16))) }
}

Write-Output ''
Write-Output '== whole gun AABB (model space, blocks; rotations ignored) =='
$minX = 1e9; $minY = 1e9; $minZ = 1e9; $maxX = -1e9; $maxY = -1e9; $maxZ = -1e9
foreach ($n in @($bones.Keys)) {
    $b = $bones[$n]
    if (-not $b.pivot) { continue }
    if (-not $b.cubes) { continue }
    $o = $originCache[$n]
    $pv = @($b.pivot)
    foreach ($c in $b.cubes) {
        if (-not $c.origin) { continue }
        if (-not $c.size) { continue }
        $co = @($c.origin); $cs = @($c.size)
        if ($co.Count -lt 3) { continue }
        if ($cs.Count -lt 3) { continue }
        $mn = @(
            $o[0] + ([double]$co[0] - [double]$pv[0]),
            $o[1] + ([double]$pv[1] - [double]$co[1] - [double]$cs[1]),
            $o[2] + ([double]$co[2] - [double]$pv[2])
        )
        $mx = @($mn[0] + [double]$cs[0], $mn[1] + [double]$cs[1], $mn[2] + [double]$cs[2])
        if ($mn[0] -lt $minX) { $minX = $mn[0] }
        if ($mn[1] -lt $minY) { $minY = $mn[1] }
        if ($mn[2] -lt $minZ) { $minZ = $mn[2] }
        if ($mx[0] -gt $maxX) { $maxX = $mx[0] }
        if ($mx[1] -gt $maxY) { $maxY = $mx[1] }
        if ($mx[2] -gt $maxZ) { $maxZ = $mx[2] }
    }
}
Write-Output ('min=' + (Fmt @($minX, $minY, $minZ) 16) + '  max=' + (Fmt @($maxX, $maxY, $maxZ) 16))

$iv = $originCache['iron_view']
Write-Output ''
Write-Output ('iron_view = ' + (Fmt $iv 16))
Write-Output ('inside? x=' + ($iv[0] -ge $minX -and $iv[0] -le $maxX) + ' y=' + ($iv[1] -ge $minY -and $iv[1] -le $maxY) + ' z=' + ($iv[2] -ge $minZ -and $iv[2] -le $maxZ))
Write-Output ('offset from gun center = ' + (Fmt @($iv[0] - ($minX + $maxX) / 2, $iv[1] - ($minY + $maxY) / 2, $iv[2] - ($minZ + $maxZ) / 2) 16))
