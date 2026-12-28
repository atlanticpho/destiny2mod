"""Compile a verified independent weapon-owner rotation layer, not player clips.

The extracted owner/rig/codec proof is required. No weapon name, axis, turn rate
or replacement keys occur in the runtime contract. Only the currently verified
constant-weight additive / parameter-speed clock family is admitted.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
from pathlib import Path


def read(path):
    return json.loads(_project_path(Path(path)).read_text(encoding='utf-8-sig'))


def validate(profile):
    if profile.get('schema') != 1 or profile.get('kind') != 'weapon_owned_additive_rotation':
        raise ValueError('Unsupported owned weapon layer')
    clip = profile['clip']
    layer = profile['layer']
    if (clip['source_header']['composition_mode_raw'] != 1 or
            layer['clock']['mode'] != 3 or not layer['clock']['clock_executable'] or
            layer['weight_mode'] != 1 or layer['literal_weight'] != 1 or layer['conditions']):
        raise ValueError('Unproved original composition/clock/selection')
    count = clip['source_header']['channels']
    if count != len(profile['base_controls']) or count != len(profile['mapping']['source_rig']['descriptors']):
        raise ValueError('Independent source rig control count mismatch')
    rows = profile['parameters']['parameters']
    output = rows[layer['clock']['parameter']]
    if output['interpolation']['mode'] != 7 or not output['interpolation']['execution_recovered']:
        raise ValueError('Unproved source filter')
    if profile['firing_property'] != '59E4FF8D' or not profile['rotation_bones']:
        raise ValueError('Missing source binding')
    proof=profile['provenance']['sampling']
    if (proof['status']!='native_codec_verified' or
            proof['source_sha256']!=clip['source_header']['sha256'] or
            proof['max_errors']['rotation_degrees']>proof['limits']['rotation_degrees']):
        raise ValueError('Unverified or mismatched original codec samples')
    return profile


def build(evidence: Path, root: Path, slug: str):
    contract = read(evidence / 'binding-contract.json')
    if contract['weapon'] != slug:
        raise ValueError('Owner belongs to another weapon')
    for name,record in contract['resources'].items():
        if hashlib.sha256((evidence/name).read_bytes()).hexdigest()!=record['sha256']:
            raise ValueError('Changed original source evidence: '+name)
    layer = contract['layer']['groups'][0]['nodes'][0]
    tag = layer['clip']
    curve = read(evidence / f'{tag}.controls.json')
    proof = read(evidence / f'{tag}.sampling.json')
    base_tag = read(evidence / 'barrel-original-composition.json')['base_clip']
    base = read(evidence / f'{base_tag}.base-controls.json')
    # Retain exact source FK/mapping rather than baking a guessed Z spin.
    mapping = read(evidence / 'weapon-mapper-bundle.json')
    profile = dict(schema=1, kind='weapon_owned_additive_rotation',
        source_strategy='DESTINY2_LATEST', layer=layer, clip=curve,
        base_controls=base['controls'], mapping=mapping,
        parameters=read(evidence / 'weapon-parameters.json'),
        firing_property='59E4FF8D', rotation_bones=[contract['rig']['target_mc_bone']],
        provenance={'owner': read(evidence / 'weapon-parameters.json')['owner'],
                    'base_source_sha256': base['source_sha256'],
                    'sampling': proof,
                    'composition': read(evidence / 'barrel-original-composition.json')['provenance'],
                    'dispatch': read(evidence / 'weapon-routes.json')},
        mc_adapter={'weapon_firing': 'confirmed successful shot through actual cadence interval plus one 20Hz network tick; local release/empty/reload sets input zero, original half-life remains active',
                    'lifetime': 'per holder, held instance and slot; reset on switch/world/resource reload',
                    'selection': 'admitted unconditional fixed-weight owner layer; extra spring layer not reconstructed'})
    validate(profile)
    path = _project_path(root / 'converted/first_person/native' / f'{slug}_weapon_layers.json')
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(profile, ensure_ascii=False, separators=(',', ':'))+'\n', encoding='utf8')
    return path


def install(profile_path: Path, destinations: list[Path], namespace='destiny2_gunpack'):
    validate(read(profile_path))
    payload = profile_path.read_bytes()
    outputs = []
    for destination in destinations:
        target = destination / 'assets' / namespace / 'native' / profile_path.name
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(payload)
        outputs.append(str(target))
    return {'source': str(profile_path), 'sha256': hashlib.sha256(payload).hexdigest(), 'installed': outputs}
