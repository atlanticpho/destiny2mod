"""Migrate the current fourteen owned weapon packages from 16 to 38 pixels.

Keep source metres, rotations, UVs, clocks and the MC body skeleton unchanged.
Snapshot every changed file before writing; reject repeat/mixed migrations.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, copy, hashlib, json, sys
from pathlib import Path
sys.path.insert(0, str(_project_path(Path(__file__).resolve().parents[2]/'build/weapon-tools/python')))
import numpy as np
from source_camera import focus_reference_matrix

REPO = _project_path(Path(__file__)).resolve().parents[2]
ROOT = _project_path(Path('E:/A1/weapons/renegades_20261018'))
ASSETS = _project_path(REPO/'src/main/resources/assets/destiny2_gunpack')
IDS = '3146657388 3146657389 3984776322 1419158093 2819552809 3210792817 1863583117 2873508409 71057630 4062069077 954563454 1685137410 3049715579 4284533075'.split()
FACTOR = 38/16
HANDS = {'lefthand', 'righthand', 'lefthand_pos', 'righthand_pos'}

def read(p): return json.loads(p.read_text(encoding='utf-8-sig'))
def sha(b): return hashlib.sha256(b).hexdigest()
def vector(v): return [float(x)*FACTOR for x in v]

def geometry(d):
    for geo in d['minecraft:geometry']:
        for b in geo['bones']:
            if b['name'] in HANDS: continue  # Fixed 4 x 12 x 4 MC arm proxies.
            if 'pivot' in b: b['pivot'] = vector(b['pivot'])
            if 'poly_mesh' in b: b['poly_mesh']['positions'] = [vector(v) for v in b['poly_mesh']['positions']]
            for cube in b.get('cubes', []):
                for key in ('origin', 'size', 'pivot'):
                    if key in cube: cube[key] = vector(cube[key])
        desc = geo['description']
        for key in ('visible_bounds_width', 'visible_bounds_height'):
            if key in desc: desc[key] *= FACTOR
        if 'visible_bounds_offset' in desc: desc['visible_bounds_offset'] = vector(desc['visible_bounds_offset'])
    return d

def channel(value, fn):
    if isinstance(value, list): return fn(value)
    if isinstance(value, dict):
        return {k: channel(v, fn) if k != 'lerp_mode' else v for k, v in value.items()}
    raise ValueError('Non-numeric native pose channel')

def animations(d, rig):
    for animation in d['animations'].values():
        for name, b in animation.get('bones', {}).items():
            hand = rig.get('hands', {}).get(name)
            if hand:
                rest = hand['rest_pivot_pixels']
                assert rest == hand['wrist_point_pixels'], 'General wrist offset needs source re-export'
                # p = contact * units - rest. Do not scale the fixed MC pivot.
                if 'position' in b:
                    b['position'] = channel(b['position'], lambda v: [(v[i]+rest[i])*FACTOR-rest[i] for i in range(3)])
                if hand.get('mc_forearm_length_adapter') and 'scale' in b:
                    b['scale'] = channel(b['scale'], vector)
            elif 'position' in b: b['position'] = channel(b['position'], vector)
    return d

def camera(d, rig):
    if not d: return
    d['model_units_per_metre'] = 38.0
    if 'focus_binding' in d:
        focus = d['focus_binding']
        focus['point_blocks'] = vector(focus['point_blocks'])
        # The renderer's fixed Y=24 root is not a source-space translation.
        focus['reference_matrix'] = focus_reference_matrix(rig)

def gun_data(d):
    muzzle = d.get('projectile_muzzle')
    if muzzle:
        for k in ('hip', 'ads'):
            if k in muzzle: muzzle[k] = vector(muzzle[k])
    grenade = d.get('grenade', {})
    for k in ('muzzle_hip', 'muzzle_ads'):
        if k in grenade: grenade[k] = vector(grenade[k])
    sword = d.get('source_sword')
    if sword:
        sword['model_units_per_metre'] = 38.0
        sword['world_units_per_metre'] = 38.0
        for action in sword['actions'].values():
            for contact in action.get('contacts', []):
                sweep = contact['sweep']
                for start, end in ((0, 1), (2, 3)):
                    sweep[end] = [sweep[start][i]+FACTOR*(sweep[end][i]-sweep[start][i]) for i in range(3)]
    return d

def migrate(output):
    output = _project_path(Path(output))
    if output.exists(): raise ValueError('Choose a fresh immutable migration receipt directory')
    changes = {}; rows = []
    def stage(p, d):
        old = p.read_bytes()
        new = (json.dumps(d, ensure_ascii=False, separators=(',', ':'))+'\n').encode('utf8')
        if old != new: changes[p.resolve()] = (old, new)
    for ident in IDS:
        slug = 'weapon_'+ident; folder = _project_path(ROOT/ident/'converted'); runtime = folder/'current_runtime'
        rig = read(runtime/'rig.json'); assert rig['units_per_metre'] == 16, ident
        newrig = copy.deepcopy(rig); newrig.update(units_per_metre=38.0, world_units_per_metre=38.0)
        oldgeo = read(ASSETS/'geo_models/gun'/f'{slug}_geo.json')
        before = np.concatenate([b['poly_mesh']['positions'] for b in oldgeo['minecraft:geometry'][0]['bones'] if 'poly_mesh' in b])
        newgeo = geometry(copy.deepcopy(oldgeo))
        after = np.concatenate([b['poly_mesh']['positions'] for b in newgeo['minecraft:geometry'][0]['bones'] if 'poly_mesh' in b])
        assert np.allclose(after, before*FACTOR, atol=1e-10, rtol=0)
        for p in folder.glob('**/rig.json'):
            # Owned generated rigs only; raw source skeletons are in source/.
            d = read(p); assert d['units_per_metre'] == 16, p
            d.update(units_per_metre=38.0, world_units_per_metre=38.0); stage(p, d)
        for p in folder.glob('**/geo_models/gun/'+slug+'_geo.json'):
            stage(p, geometry(read(p)))
        stage(ASSETS/'geo_models/gun'/f'{slug}_geo.json', newgeo)
        for p in [runtime/'animations'/f'{slug}.animation.json', ASSETS/'animations'/f'{slug}.animation.json']:
            stage(p, animations(read(p), rig))
        # These resource contracts are present in both the package and live sources.
        for base in (runtime, ASSETS):
            p = base/'display/guns'/f'{slug}_display.json'; d = read(p)
            d['transform']['scale']['thirdperson'] = [1, 1, 1]
            camera(d.get('native_hand_fov', {}).get('dolly'), newrig)
            stage(p, d)
            p = base/'data/guns'/f'{slug}_data.json'; stage(p, gun_data(read(p)))
            for suffix in ('mounts', 'camera', 'thermal_parts', 'weapon_layers'):
                p = base/'native'/f'{slug}_{suffix}.json'
                if not p.exists(): continue
                d = read(p)
                if suffix == 'mounts':
                    d.update(schema=1,weapon=slug)
                    for mount in d['mounts'].values():
                        if 'pivot' in mount: mount['pivot'] = vector(mount['pivot'])
                    for k in ('hip', 'ads'):
                        if k in d.get('projectile_muzzle', {}): d['projectile_muzzle'][k] = vector(d['projectile_muzzle'][k])
                    d['thirdperson_scale'] = 1.0
                    d['model_units_per_metre'] = 38.0; d['world_units_per_metre'] = 38.0
                elif suffix == 'camera': camera(d.get('dolly_runtime'), newrig)
                elif suffix == 'thermal_parts':
                    for part in d['parts']: part['translation'] = vector(part['translation'])
                else:
                    d['mapping']['weapon_rig'].update(units_per_metre=38.0, world_units_per_metre=38.0)
                    d['provenance']['weapon_binding']['rig'].update(units_per_metre=38.0)
                stage(p, d)
        p = _project_path(REPO/'src/main/resources/data/destiny2_gunpack/data/guns'/f'{slug}_data.json')
        stage(p, gun_data(read(p)))
        if ident == '3049715579':
            for base in (runtime, ASSETS):
                p = base/'native'/f'{slug}_energy.json'; d = read(p)
                d['length'] *= FACTOR; d['width'] *= FACTOR; d['anchor'] = vector(d['anchor']); stage(p, d)
                p = base/'native'/f'{slug}_secondary_energy.json'
                if p.exists():
                    d = read(p)
                    for layer in d['layers']: layer['sizes'] = [vector(v) for v in layer['sizes']]
                    stage(p, d)
        rows.append(dict(weapon=slug,from_units=16,to_units=38,ratio=FACTOR,thirdperson_display_scale=1,
                         before_extent=(before.max(0)-before.min(0)).tolist(),after_extent=(after.max(0)-after.min(0)).tolist()))
    output.mkdir(parents=True)
    records=[]
    for index, (path, (old, new)) in enumerate(changes.items()):
        backup=output/'before'/f'{index:04d}-{path.name}'; backup.parent.mkdir(exist_ok=True); backup.write_bytes(old)
        records.append(dict(path=str(path),before_sha256=sha(old),after_sha256=sha(new),backup=str(backup)))
    receipt=dict(schema=1,weapons=rows,files=records,raw_source_unchanged=True,client_verified=False,installed=False)
    (output/'receipt.json').write_text(json.dumps(receipt,indent=2),encoding='utf8')
    for path,(old,new) in changes.items():
        if path.read_bytes()!=old: raise ValueError('Concurrent source edit: '+str(path))
        path.write_bytes(new)
    print(json.dumps(dict(weapons=len(rows),files=len(records),ratio=FACTOR,receipt=str(output/'receipt.json'))))

if __name__ == '__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('output',type=Path);a=p.parse_args();migrate(a.output)
