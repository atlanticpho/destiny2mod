"""Merge staged native mesh bindings while preserving independently wired views.

Checks installed body/mesh/texture/socket fingerprints and records the exact
registry before and after the merge. This is resource admission, not game QA.
"""
import argparse
import copy
import hashlib
import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
ASSETS = ROOT / 'src/main/resources/assets'


def read(path):
    return json.loads(path.read_bytes())


def ref(path):
    data = path.read_bytes()
    return dict(path=str(path.resolve()), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def write(path, data):
    with path.open('x', encoding='utf8') as stream:
        json.dump(data, stream, ensure_ascii=False, indent=2, allow_nan=False)
        stream.write('\n')


def resource(identifier):
    namespace, relative = identifier.split(':', 1)
    path = (ASSETS / namespace / relative).resolve()
    if not path.is_relative_to(ASSETS.resolve()):
        raise ValueError('Resource escapes assets: ' + identifier)
    return path


def identity(row):
    return (row['view'], row['body_clip'], row.get('action', -1), row['hand'], row['mesh'])


def admitted(row):
    checked = []
    pairs = [('destiny2mod:guardian_animations/' + row['body_clip'] + '.json', 'body_sha256'),
             (row['mesh'], 'mesh_sha256'), (row['texture'], 'texture_sha256'),
             (row['socket_curve'], 'socket_sha256')]
    if row.get('emission'):
        pairs.append((row['emission'], 'emission_sha256'))
    for identifier, key in pairs:
        evidence = ref(resource(identifier))
        if evidence['sha256'] != row[key]:
            raise ValueError('Installed resource fingerprint differs: ' + identifier)
        checked.append(evidence)
    socket = read(resource(row['socket_curve']))
    if any(socket[key] != row[target] for key, target in
           [('body_clip', 'body_clip'), ('target_view', 'view'), ('hand', 'hand'), ('locator', 'locator')]):
        raise ValueError('Socket ownership differs: ' + row['body_clip'])
    return checked


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--additions', type=Path, required=True)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    registry = ASSETS / 'destiny2mod/guardian_skill_meshes.json'
    before_bytes = registry.read_bytes()
    before, staged = read(registry), read(args.additions)
    for key in ('schema', 'policy', 'source_version'):
        if before[key] != staged[key]:
            raise ValueError('Registry contract differs: ' + key)
    identities = {identity(row) for row in before['bindings']}
    if len(identities) != len(before['bindings']):
        raise ValueError('Existing registry has duplicate bindings')
    checked = []
    for row in staged['bindings']:
        key = identity(row)
        if key in identities:
            raise ValueError('Binding already present: ' + str(key))
        identities.add(key)
        checked.append(dict(identity=key, resources=admitted(row)))
    combined = copy.deepcopy(before)
    combined['bindings'].extend(copy.deepcopy(staged['bindings']))
    # Existing FP bindings and all source evidence remain byte-for-value intact.
    if combined['bindings'][:len(before['bindings'])] != before['bindings']:
        raise ValueError('Existing bindings changed')
    output = args.out.resolve()
    output.mkdir(parents=True, exist_ok=False)
    (output / 'previous_registry.json').write_bytes(before_bytes)
    write(output / 'merged_registry.json', combined)
    if registry.read_bytes() != before_bytes:
        raise ValueError('Concurrent registry mutation; no publication performed')
    registry.write_bytes((output / 'merged_registry.json').read_bytes())
    views = {view: sum(row['view'] == view for row in combined['bindings']) for view in ('tp', 'fp')}
    write(output / 'merge_receipt.json', dict(schema=1, source_version=before['source_version'],
          previous=ref(output / 'previous_registry.json'), additions=ref(args.additions),
          registry=ref(registry), original_bindings_preserved=len(before['bindings']),
          new_bindings=len(staged['bindings']), binding_count=len(combined['bindings']), views=views,
          distinct_mesh_resources=len({row['mesh'] for row in combined['bindings']}),
          admission=checked, game_verified=False, multiplayer_verified=False))
    print(json.dumps(dict(bindings=len(combined['bindings']), views=views,
                         mesh_resources=len({row['mesh'] for row in combined['bindings']}))))


if __name__ == '__main__':
    main()
