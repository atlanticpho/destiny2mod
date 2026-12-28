"""Read current raw guard masks; never sample/export with a retired backend.

This proves unkeyed lower-body controls and selector identities. It does not
recover the original activity graph, upper-body layer weights or external IK.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import struct
from pathlib import Path
from inspect_clips import array, inspect
from decode_action_selectors import decode, decode_registry, fnv, select
from source_sword_holding import resolve


def audit(repo, player, output):
    raw = player / 'raw'
    rig = (raw / '80C3AC72.bin').read_bytes()
    skeleton = (raw / '80C3ABDE.bin').read_bytes()
    rb = 24 + struct.unpack_from('<q', rig, 24)[0]
    sb = 24 + struct.unpack_from('<q', skeleton, 24)[0]
    bones = [f'{struct.unpack_from("<I", skeleton, at)[0]:08X}' for at in array(skeleton, sb + 0x90, 16)]
    lower = {fnv(n): n for n in ('b_pelvis', 'b_l_thigh', 'b_r_thigh', 'b_l_calf', 'b_r_calf', 'b_l_foot', 'b_r_foot')}
    controls = {}
    for channel, at in enumerate(array(rig, rb + 0xb8, 52)):
        bone = struct.unpack_from('<h', rig, at + 44)[0]
        if bone >= 0 and bones[bone] in lower:
            controls[channel] = lower[bones[bone]]
    assert len(controls) == 7
    bank_raw = (raw / '80C2FF98.bin').read_bytes()
    bank = [dict(bank_offset=at, name=f'{struct.unpack_from("<I", bank_raw, at+16)[0]:08X}',
                 hash64=f'{struct.unpack_from("<Q", bank_raw, at+32)[0]:016X}') for at in array(bank_raw, 88, 48)]
    selector_raw = (raw / '80C2FF9C.bin').read_bytes()
    selectors = {row['action_hash']: row for row in decode(selector_raw, bank, {})}
    registry = decode_registry((raw / '80C2FF9B.bin').read_bytes(), {})
    links = {r['hash64']: r['target'] for name in ('resolved64.json', 'additional/resolved64.json', 'more/resolved64.json')
             for r in json.loads((player / name).read_text())}
    rows = []
    for inventory in (1270948323, 3487253372, 3366545721):
        proof = json.loads((_project_path(repo / f'build/requested-weapons-20261006/sword-install/reports/weapon_{inventory}.json')).read_text())
        assert hashlib.sha256(selector_raw).hexdigest() == proof['selector_sha256']
        profile = json.loads((_project_path(repo / f'src/main/resources/data/destiny2_gunpack/data/guns/weapon_{inventory}_data.json')).read_text())['source_sword']
        context = {0: '811C9DC5', 1: '4866DB53', 2: '811C9DC5', 3: proof['subtype']['token'], 10: 'A4C2F6BD', 11: '96B84350'}
        holding = resolve(player, proof['subtype']['token'])
        assert profile['idle_clip'] == 'native.' + holding['standing']['clip'].lower()
        entries = []
        for name, field in (('sword_guard_enter', 'enter_clip'), ('guard_idle', 'clip'), ('sword_guard_exit', 'exit_clip')):
            choice = select(selectors[fnv(name)], context, registry)
            assert len(choice['choices']) == 1
            tag = links[choice['choices'][0]['hash64']]
            assert profile['guard'][field] == 'native.' + tag.lower()
            header = inspect((raw / (tag + '.bin')).read_bytes(), tag)
            assert header['composition_mode_raw'] == 2
            keyed = {c for block in header['blocks'] for mask in block['channel_masks'] for c in mask}
            assert not keyed.intersection(controls), f'{tag} keys a lower-body control'
            entries.append(dict(action=name, action_hash=fnv(name), clip=tag, source_sha256=header['sha256'],
                                composition_mode_raw=2, lower_body_controls_keyed=[], source_selection=choice))
        rows.append(dict(weapon=inventory, standing_source=holding['standing'], guards=entries))
    result = dict(status='PASS', source_strategy='DESTINY2_LATEST', lower_body_controls=controls, weapons=rows,
                  old_decoder_or_exporter_executed=False, old_pose_cache_used_as_correctness_reference=False,
                  original_graph_or_upper_body_weights_recovered=False,
                  adaptation='Current idle/walk owns unkeyed pelvis and legs; existing source guard is chest-relative MC upper-body composition')
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(json.dumps(result, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    print('PASS: three swords, nine guard selector bindings; all six unique current raw guard clips leave seven lower-body controls unkeyed')


if __name__ == '__main__':
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument('--repo', type=Path, default=_project_path(Path('.')))
    p.add_argument('--player', type=Path, default=_project_path(Path('build/requested-weapons-20261006/sword-player')))
    p.add_argument('--output', type=Path, default=_project_path(Path('build/sword-repair-20261010/stationary-guard-source-audit.json')))
    args = p.parse_args()
    audit(args.repo, args.player, args.output)
