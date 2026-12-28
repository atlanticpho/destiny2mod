"""Bind every shipped weapon to the existing native body presentation.

This migrates owned grip/support locators and internal idle transforms only.
It does not convert FP arm tracks to TP, invent ADS/reload clips, or run clients.
"""
import argparse, hashlib, json, math, pathlib, sys
import numpy as np

PROJECT = pathlib.Path(__file__).resolve().parents[2]
sys.path.insert(0, str(PROJECT / 'tools'))
from artifact_store import ArtifactStore, atomic_json, sha


def read(path):
    return json.loads(path.read_bytes())


def first(value):
    return value[min(value, key=float)] if isinstance(value, dict) else value


def rotation(degrees):
    x, y, z = np.radians(degrees)
    cx, cy, cz = np.cos([x, y, z]); sx, sy, sz = np.sin([x, y, z])
    return np.array([[cz*cy, cz*sy*sx-sz*cx, cz*sy*cx+sz*sx],
                     [sz*cy, sz*sy*sx+cz*cx, sz*sy*cx-cz*sx],
                     [-sy, cy*sx, cy*cx]])


def render_point(source, units):
    x, y, z = np.asarray(source, dtype=float)
    return np.array([y, -z, -x]) * units


def internal_world(bones, channels, name, animated):
    """Same pivot, Euler, channel quaternion and scale order as BedrockPart."""
    bone = bones[name]
    if not bone.get('parent', '').startswith('native_'):
        return np.eye(4)  # exclude FP root/camera placement
    parent = bone['parent']
    delta = (np.asarray(bone['pivot']) - np.asarray(bones[parent]['pivot'])) * [1, -1, 1]
    values = channels[name] if animated else {}
    m = np.eye(4)
    m[:3, 3] = delta + np.asarray(first(values.get('position', [0, 0, 0]))) * [1, -1, 1]
    m[:3, :3] = rotation(bone.get('rotation', [0, 0, 0])) @ rotation(first(values.get('rotation', [0, 0, 0]))) @ np.diag(first(values.get('scale', [1, 1, 1])))
    return internal_world(bones, channels, parent, animated) @ m


def owned_point(row, units, bones, channels):
    # Native names contain the little-endian bytes of the source hash.
    name = 'native_' + bytes.fromhex(row['parent_hash'].zfill(8))[::-1].hex()
    if name not in bones:
        raise ValueError('Missing locator owner ' + name)
    point = np.r_[render_point(np.asarray(row['object_matrix'])[:3, 3], units), 1]
    point = internal_world(bones, channels, name, True) @ np.linalg.inv(internal_world(bones, channels, name, False)) @ point
    if not np.isfinite(point).all():
        raise ValueError('Nonfinite owned locator')
    return point[:3].tolist()


def collect():
    assets = PROJECT / 'src/main/resources/assets'
    pack = assets / 'destiny2_gunpack'
    ground = read(assets / 'destiny2mod/guardian_ground_profiles.json')
    contexts = {a for p in ground['profiles'] for a in [p['context']] + p.get('aliases', [])}
    families = dict.fromkeys(['auto_rifle', 'pulse_rifle', 'scout_rifle', 'trace_rifle'], 'rifle')
    families.update(hand_cannon='pistol', sniper='sniper_rifle')
    changes, rows = {}, []
    for index in sorted(pack.glob('index/guns/*.json')):
        slug = index.stem; item = read(index); family = families.get(item['type'], item['type'])
        if family not in contexts or family + '_crouch' not in contexts:
            raise ValueError('Unbound body family: ' + slug)
        data = read(pack / 'data/guns' / (item['data'].split(':')[1] + '.json'))
        if item['type'] == 'sword':
            sword = data['source_sword']
            if not sword.get('third_person') or not sword.get('runtime_enabled'):
                raise ValueError('Inactive owned sword body: ' + slug)
            rows.append(dict(weapon=slug, family=family, binding='source_sword', idle=sword['idle_clip']))
            continue
        display = read(pack / 'display/guns' / (item['display'].split(':')[1] + '.json'))
        model_path = pack / 'geo_models' / (display['model'].split(':')[1] + '.json')
        bones = {b['name']: b for b in read(model_path)['minecraft:geometry'][0]['bones']}
        path = pack / 'native' / (slug + '_mounts.json')
        mount = read(path) if path.exists() else None
        if mount and mount.get('grip_binding') == 'owned_socket_at_mc_palm':
            rows.append(dict(weapon=slug, family=family, binding='owned_native_grip_support', changed=False))
            continue
        if mount:
            locators = {role: [r for r in mount['source']['rows'] if r.get('name') == role] for role in ['grip', 'support']}
            if any(len(v) != 1 for v in locators.values()):
                raise ValueError('Ambiguous owned locators: ' + slug)
            grip = locators['grip'][0]
            source_point = render_point(np.asarray(grip['object_matrix'])[:3, 3], 1)
            pivot = np.asarray(mount['mounts']['thirdperson_hand']['pivot']) * [1, -1, 1]
            units = float(pivot @ source_point / (source_point @ source_point))
            if units <= 0 or not np.allclose(pivot, source_point * units, atol=1e-4, rtol=0):
                raise ValueError('Model/source units disagree: ' + slug)
            runtime = read(pack / 'native' / (slug + '_runtime.json'))
            candidates = runtime['action_evidence']['idle']['candidates']
            animation_path = pack / 'animations' / (slug + '.animation.json')
            animations = read(animation_path)['animations']
            variants = []
            for candidate in candidates:
                channels = animations['native.' + candidate['clip'].lower()]['bones']
                parts = [dict(bone=n, **{k: first(channels[n][k]) for k in ['position', 'rotation', 'scale']})
                         for n, b in bones.items() if n.startswith('native_') and b.get('parent', '').startswith('native_')]
                variants.append((channels, parts))
            # Legacy exports round channels to 0.01; idle choices can land on
            # adjacent quantization bins. Preserve the first actual source sample.
            for _, parts in variants[1:]:
                for original, other in zip(variants[0][1], parts, strict=True):
                    if original['bone'] != other['bone'] or any(not np.allclose(original[k], other[k], atol=.010001, rtol=0) for k in ['position','rotation','scale']):
                        raise ValueError('Idle choices require live internal playback: ' + slug)
            channels, parts = variants[0]
            grip_point = owned_point(grip, units, bones, channels)
            support_point = owned_point(locators['support'][0], units, bones, channels)
            mount.update(grip_binding='owned_socket_at_mc_palm', model_units_per_metre=units,
                         owned_support=dict(policy='owned_idle_internal_hold', name_hash='92F2F49E',
                            parent_hash=locators['support'][0]['parent_hash'], render_pixels=support_point,
                            source_clip=candidates[0]['clip'], source_animation_sha256=sha(animation_path),
                            adapter='Owned source locator transformed by shipped internal idle; MC palm/limb constraint'))
            mount['mounts']['thirdperson_hand']['pivot'] = (np.asarray(grip_point) * [1, -1, 1]).tolist()
            changes[pack / 'native' / (slug + '_held_rest_pose.json')] = dict(schema=1, weapon=slug, parts=parts,
                source_clip=candidates[0]['clip'], source_animation_sha256=sha(animation_path),
                policy='owned internal idle only; exclude FP root/camera/arms', client_verified=False)
            binding = 'owned_native_grip_support'
        else:
            # Older model imports still have their authored hand locator. Preserve
            # it and label its provenance; it is not a recovered D2 named socket.
            locator = bones.get('thirdperson_hand')
            scale = display.get('transform', {}).get('scale', {}).get('thirdperson')
            if not locator or not scale or len(set(scale)) != 1:
                raise ValueError('Missing legacy model hand locator: ' + slug)
            mount = dict(schema=1, weapon=slug, source=dict(schema='mc_model_hand_locator',
                model=display['model'], model_sha256=sha(model_path)), mounts=dict(thirdperson_hand={k: locator[k] for k in ['pivot']}),
                thirdperson_scale=scale[0], grip_binding='owned_socket_at_mc_palm',
                provenance='existing model hand locator; native body tracks, legacy model attachment; no original D2 socket claim')
            binding = 'native_body_legacy_model_locator'
        changes[path] = mount
        rows.append(dict(weapon=slug, family=family, binding=binding, changed=True))
    return changes, rows


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--apply', action='store_true')
    parser.add_argument('--receipt', type=pathlib.Path, required=True)
    args = parser.parse_args()
    changes, rows = collect()
    backup = None
    if args.apply:
        store = ArtifactStore()
        import uuid
        backup = store.root / 'archive/managed/resource-backups' / ('catalog-third-person-' + uuid.uuid4().hex)
        token = store.reserve('resource-backups', [backup]); backup.mkdir(parents=True)
        for path in changes:
            if path.exists():
                store.shared_copy(path, backup / path.relative_to(PROJECT))
        store.complete(token, disposable=True)
        for path, value in changes.items():
            atomic_json(path, value)
    atomic_json(args.receipt, dict(weapons=len(rows), rows=rows, resource_files=len(changes), applied=args.apply,
        backup=str(backup) if backup else None, game_tested=False,
        scope='native standing, locomotion, crouch, airborne body; owned sword actions; grip/support attachment',
        remaining=['Dedicated firearm TP ADS/reload/draw action layers are not recovered by this migration.'],
        files=[dict(path=str(p), sha256=sha(p)) for p in changes] if args.apply else []))
    print(json.dumps(dict(weapons=len(rows), resource_files=len(changes), applied=args.apply, receipt=str(args.receipt))))


if __name__ == '__main__':
    main()
