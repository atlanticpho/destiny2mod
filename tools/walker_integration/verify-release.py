"""Verify the actual delivered JAR, including matching server/client geometry resources."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import sys
import tomllib
import zipfile
from pathlib import Path

root = _project_path(Path(__file__)).resolve().parents[2]
jar = _project_path(Path(sys.argv[1])).resolve()
manifest = json.loads((_project_path(root / 'art/enemies/fallen_walker/combat_geometry_20260921/manifest.json')).read_text())
required = {
    'assets/destiny2mod/geo/fallen_walker.geo.json': 'geo_sha256',
    'assets/destiny2mod/animations/fallen_walker.animation.json': 'animations_sha256',
    'data/destiny2mod/walker/fallen_walker_combat.bin.gz': 'data_sha256',
}
with zipfile.ZipFile(jar) as archive:
    names = set(archive.namelist())
    assert not any('/gametest/' in name.lower() for name in names), 'Test classes leaked into production JAR'
    for name, key in required.items():
        assert hashlib.sha256(archive.read(name)).hexdigest() == manifest[key], f'Geometry mismatch: {name}'
    for name in (
        'assets/destiny2mod/textures/entity/fallen_walker.png',
        'assets/destiny2mod/textures/entity/fallen_walker_emissive.png',
        'assets/destiny2mod/textures/entity/fallen_walker_leg_lights.png',
        'data/destiny2mod/loot_table/rewards/walker/standard.json',
        'data/destiny2mod/loot_table/rewards/walker/elite.json',
    ):
        assert archive.read(name) == (_project_path(root / 'src/main/resources' / name)).read_bytes(), f'Stale asset: {name}'
    for name in ('enemy/walker/WalkerProjectileEntity', 'enemy/walker/WalkerRewards',
                 'client/render/enemy/WalkerLegLightLayer', 'client/render/enemy/WalkerProjectileRenderer',
                 'client/effects/WalkerLandingShake', 'client/effects/WalkerImpactEffects',
                 'network/WalkerImpactPayload', 'enemy/walker/WalkerProjectileImpactEvent',
                 'mixin/common/WalkerProjectileTraceMixin'):
        assert f'com/atlanticpho/destiny2mod/{name}.class' in names, f'Missing implementation: {name}'
    deps = tomllib.loads(archive.read('META-INF/neoforge.mods.toml').decode())['dependencies']['destiny2mod']
    assert any(d['modId'] == 'geckolib' and d['type'] == 'required' for d in deps)
original = _project_path(root / 'art/enemies/fallen_walker/full_20260920/fallen_walker_full.bbmodel')
assert hashlib.sha256(original.read_bytes()).hexdigest() == 'a861a08aa6653d78ddc7a0b0772577593a22fc3572ccdf8e6a21cd6298d0d814'
result = {'jar': str(jar), 'bytes': jar.stat().st_size,
          'sha256': hashlib.sha256(jar.read_bytes()).hexdigest(), 'geometry_consistent': True,
          'current_paint_and_loot': True, 'production_only': True, 'original_bb_unchanged': True}
jar.with_suffix('.verification.json').write_text(json.dumps(result, indent=2), encoding='utf-8')
print(json.dumps(result, indent=2))
