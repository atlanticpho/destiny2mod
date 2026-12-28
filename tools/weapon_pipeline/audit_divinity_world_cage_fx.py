"""Bounded, source-only audit for Divinity's target-attached cage FX.

This deliberately does not export a Minecraft cage material: the selected
weapon's gun prism and impact particles do not establish the target-cage
dispatch. Run inspect_divinity_world_fx.ps1 and the saved Charm findrefs
requests before this report. Original SHA checks and exact reference offsets
are retained so another recovery pass can start at the remaining boundary.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import struct

from particle_curves import decode as decode_particle
from source_fire_effects import sequence_nodes


def read(path):
    return json.loads(_project_path(Path(path)).read_text(encoding='utf-8-sig'))


def digest(data):
    return hashlib.sha256(data).hexdigest()


def original(path):
    data = path.read_bytes()
    metadata = read(path.with_suffix('.json'))
    if digest(data) != metadata['sha256'].lower():
        raise ValueError('Original SHA mismatch: ' + str(path))
    return data, metadata


def terms(node):
    yield node
    if 'arg' in node:
        yield from terms(node['arg'])
    for child in node.get('args', []):
        yield from terms(child)


def particle(root, tag, materials):
    path = _project_path(root/'source/fire_effects/raw'/f'{tag}.bin')
    blob, metadata = original(path)
    if len(blob) != 72 or metadata['metadata']['Reference']['Hash32'] != 0x80806920:
        raise ValueError('Unexpected original particle declaration: ' + tag)
    program = f'{struct.unpack_from("<I", blob, 0)[0]:08X}'
    material = f'{struct.unpack_from("<I", blob, 24)[0]:08X}'
    pb, _ = original(path.with_name(program + '.bin'))
    decoded = decode_particle(pb)
    leaves = [term for stage in decoded['stages'] for write in stage for term in terms(write['expression'])]
    mat = materials[material]
    stages = {}
    for stage, descriptor in mat['stages'].items():
        shader = _project_path(root/'source/fire_effects/materials'/f'{material}_{stage}.bin')
        stages[stage] = dict(shader_sha256=digest(shader.read_bytes()), textures=[dict(
            slot=t['slot'], tag=t['tag'], width=t['width'], height=t['height'],
            srgb=t['srgb'], source_sha256=t['source_sha256'], original_export=t['file'])
            for t in descriptor['textures']])
    return dict(particle=tag, particle_sha256=digest(blob), program=program,
        program_sha256=digest(pb), material=material, stages=stages,
        geometry_mode=decoded['geometry_mode'],
        channels=sorted({t['key'] for t in leaves if t['op']=='channel'}),
        host_scalar_indices=sorted({t['index'] for t in leaves if t['op']=='host_scalar'}),
        target_cage_dispatch_verified=False)


def audit(root, evidence):
    catalog = read(_project_path(root/'source/catalog.json'))['items'][0]
    if catalog['inventory_hash'] != 4103414242 or catalog['pattern'] != '80CED382':
        raise ValueError('Not the selected latest Divinity root')
    selected = read(evidence/'selected-pattern-fields/selected-pattern-fields.json')
    if selected['content_group'] != catalog['content_group'] or len(selected['fields']) != 18:
        raise ValueError('Selected pattern field inventory differs')
    components = []
    for tag in catalog['resources']:
        blob, metadata = original(_project_path(root/'source/raw'/f'{tag}.bin'))
        body = 24 + struct.unpack_from('<q', blob, 24)[0]
        components.append(dict(component=tag, sha256=digest(blob), bytes=len(blob),
            body_offset=body, body_schema=f'{struct.unpack_from("<I",blob,body-4)[0]:08X}',
            metadata_class=f"{metadata['metadata']['Reference']['Hash32']:08X}"))
    owners = read(_project_path(root/'source/effect_owners.json'))
    seq_path = _project_path(root/'source/raw/80CF8685.bin')
    seq_blob, _ = original(seq_path)
    nodes = sequence_nodes(seq_blob)
    materials = {m['material']:m for m in read(_project_path(root/'source/fire_effects/materials/materials.json'))}
    relevant = []
    groups = {n['index']:n for n in nodes if n['group']=='group'}
    for node in nodes:
        if node['group']!='work' or node['index'] not in (8,9,41,42,43,44):
            continue
        ancestors=[]; parent=node['parent']
        while parent>=0:
            row=groups[parent];ancestors.append(dict(index=parent,name_hash=row['name_hash'],schema=row['schema']));parent=row['parent']
        relevant.append(dict(node=node['index'], parent_chain=ancestors,
            particles=[particle(root,t,materials) for t in node['particles']],
            admitted_as_target_cage=False))
    candidate_entities = read(evidence/'entities/entity_models.json')
    candidate_components=[]
    labels=read(evidence/'entity-component-labels.json')
    for tag in ('80CEFF6D','80CEE26D','80CF0810','80CEBF5F'):
        blob, metadata=original(evidence/'entities/raw'/f'{tag}.bin')
        body=24+struct.unpack_from('<q',blob,24)[0]
        candidate_components.append(dict(component=tag,sha256=digest(blob),
            body_schema=f'{struct.unpack_from("<I",blob,body-4)[0]:08X}',
            original_matching_dictionary_labels=labels[tag]))
    searches=[]
    for folder,request,scope in (
        ('judgment-dispatch-references','judgment-sandbox-keys.txt','sandbox'),
        ('cage-label-references-owned-package','world-cage-label-keys.txt','_027[6-9ab]_'),
        ('cage-dispatch-references','world-cage-dispatch-keys.txt','sandbox'),
        ('cage-owner-references','owner-reference-keys.txt','sandbox_weapons')):
        path=evidence/folder/'reference_search.json';record=read(path)
        searches.append(dict(receipt=str(path),sha256=digest(path.read_bytes()),
            package_pattern=scope,requested_keys=(evidence/request).read_text().split(),
            checked_tags=record['checked'],matches=record['matches']))
    return dict(schema='destiny2mod.divinity.target-cage-fx-audit.v1',
        source_root=str(root),inventory_hash=4103414242,pattern=catalog['pattern'],
        content_group=catalog['content_group'],strategy='DESTINY2_LATEST',
        selected_pattern_fields_receipt=str(evidence/'selected-pattern-fields/selected-pattern-fields.json'),
        selected_pattern_fields_count=18,pattern_components=components,
        selected_weapon_fx_owners=owners,
        selected_sequence=dict(component='80CF8685',sha256=digest(seq_blob),
            original_nodes=nodes,rejected_prism_substitutions=relevant),
        overload_name_candidate=dict(
            original_matching_label='siphon_gun_overload',label_hash='71801682',
            component='80CF0810',original_offset=0x90c,
            owner_entities=candidate_entities,components=candidate_components,
            sequence=dict(component='80CEBF5F',particles=['80CEACE1','80CEACED','80CEACFC']),
            binding_to_judgment_target_cage_verified=False,
            exclusion_reason='The actual resources include weaken_target/strength/time_remaining and void_damage_bonus_to_weakened. This is a shared weaken-state candidate chain. The overload label is not proof of the cage FX producer; possible participation in Divinity response is not excluded.'),
        bounded_reference_searches=searches,
        current_renderer=dict(source='src/main/java/com/atlanticpho/destiny2mod/client/render/DivinityCageRenderer.java',
            procedural_mc_sphere=True,texture='destiny2mod:textures/effigy/white.png',
            original_cage_texture=False,original_cage_mesh=False,original_cage_shader=False,
            original_cage_emitter=False),
        original_world_cage_chain_closed=False,correct_original_cage_renderer_installed=False,
        runtime_modified_by_this_audit=False,combat_or_collision_modified=False,
        missing_boundary='Judgment target critical-volume creation -> original world-FX entity/sequence dispatch, including its target attachment and state inputs.',
        next_step='Recover the current executable/native action or status dispatch for the target critical volume, then follow the resulting actual resource references. Do not turn a matching word, weakener, gun prism or beam impact into that dispatch.',
        limitations=['A bounded package miss does not prove that the effect is absent or permanently unrecoverable.',
            'Native 9F03B41A/C891C6DD inputs of the selected prism particles are still unbound.',
            'No vanilla/Photon visual acceptance is claimed for a changed cage: this audit has not changed rendering.'])


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--root',type=Path,default=_project_path(Path('E:/A1/weapons/workbench/4103414242/runs/latest_20261007_4103414242')))
    parser.add_argument('--evidence',type=Path,default=_project_path(Path('build/divinity-world-cage-20261008')))
    args=parser.parse_args(); report=audit(args.root,args.evidence)
    output=args.evidence/'world-cage-source-audit.json'
    output.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(dict(output=str(output),world_cage_chain_closed=False,renderer_modified=False,
        selected_fields=report['selected_pattern_fields_count'],search_counts=[r['checked_tags'] for r in report['bounded_reference_searches']]))
