"""Validate actual target-response references without inventing cage dispatch.

This pass follows the 80803F24 typed child array, not the nearest preceding
sequence node. It checks extracted resources and keeps native BDB5 semantics
unresolved until the current executable supplies a verified type identity.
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

from particle_curves import decode
from source_damage_labels import typed_rows
from source_fire_effects import sequence_nodes
from source_motion import component_body


def read(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def sha(blob):
    return hashlib.sha256(blob).hexdigest()


def original(path):
    blob = path.read_bytes()
    meta = read(path.with_suffix('.json'))
    if sha(blob) != meta['sha256'].lower():
        raise ValueError('Original SHA mismatch: ' + str(path))
    return blob, meta


def terms(node):
    yield node
    if 'arg' in node:
        yield from terms(node['arg'])
    for arg in node.get('args', []):
        yield from terms(arg)


def run(root):
    sequence, _ = original(_project_path(root/'target-response/raw/80CEE25E.bin'))
    node_rows = sequence_nodes(sequence)
    resolved = {r['hash64']: r['target'] for r in read(_project_path(root/'target-response/hash64_links.json'))}
    owned = []
    owned_damage = []
    for node in node_rows:
        if node['schema'] != '80803F24':
            continue
        # Latest array ownership: three concrete nodes share this exact layout.
        rows = typed_rows(sequence, node['offset']+0x160, 96, 0x80803F2A)
        for row in rows:
            pointer = row+88
            at = pointer+struct.unpack_from('<q', sequence, pointer)[0]
            record_schema = struct.unpack_from('<I', sequence, at-4)[0]
            if record_schema == 0x80803F33:
                empty, resource, kind, tail = struct.unpack_from('<QIIQ',sequence,at)
                if (empty, kind, tail)!=(0,1,0):
                    raise ValueError('Unknown original damage reference profile')
                tag=f'{resource:08X}'
                blob, _ = original(_project_path(root/'target-damage/raw'/(tag+'.bin')))
                body, schema = component_body(blob)
                if schema!=0x80803F70:
                    raise ValueError('Target response no longer owns a damage definition')
                owned_damage.append(dict(sequence_node=node['index'],
                    owned_array_field=node['offset']+0x160,typed_row=row,
                    pointer_offset=pointer,component_record=at,component=tag,
                    component_sha256=sha(blob),body_offset=body,body_schema=f'{schema:08X}'))
                continue
            if record_schema != 0x80803F31:
                raise ValueError('Not an original entity reference record')
            empty, null, flags, handle, mode, tail = struct.unpack_from('<QIIQII', sequence, at)
            if (empty, null, flags, mode, tail) != (0, 0xffffffff, 0, 0x91, 0):
                raise ValueError('Unknown entity reference profile')
            key = f'{handle:016X}'
            if key not in resolved:
                raise ValueError('Entity handle not resolved from the original hash64 map')
            owned.append(dict(sequence_node=node['index'], sequence_node_offset=node['offset'],
                owned_array_field=node['offset']+0x160, typed_row=row,
                pointer_offset=pointer, entity_record=at, hash64=key,
                entity=resolved[key], execution_condition_verified=False))

    entities = read(_project_path(root/'target-entities/entity_models.json'))
    components = {}
    for entity in entities:
        entity['original_cage_identity_verified'] = False
        for tag in entity['components']:
            if tag in components:
                continue
            blob, _ = original(_project_path(root/'target-entities/raw'/f'{tag}.bin'))
            body, schema = component_body(blob)
            row = dict(component=tag, bytes=len(blob), sha256=sha(blob),
                       body_offset=body, body_schema=f'{schema:08X}')
            if schema == 0x80808179:
                row['sequence_nodes'] = sequence_nodes(blob)
            components[tag] = row

    materials = {m['material']: m for m in read(_project_path(root/'target-particles/materials/materials.json'))}
    particles = []
    for link in read(_project_path(root/'target-particles/particle-link-rows.json')):
        blob, meta = original(_project_path(root/'target-particles/raw'/(link['particle']+'.bin')))
        if len(blob) != 72 or meta['metadata']['Reference']['Hash32'] != 0x80806920:
            raise ValueError('Particle declaration differs')
        program = f'{struct.unpack_from("<I", blob, 0)[0]:08X}'
        material = f'{struct.unpack_from("<I", blob, 24)[0]:08X}'
        if (program, material) != (link['program'], link['material']):
            raise ValueError('Particle link receipt differs')
        code, _ = original(_project_path(root/'target-particles/raw'/(program+'.bin')))
        decoded = decode(code)
        channels = sorted({t['key'] for stage in decoded['stages'] for write in stage
                           for t in terms(write['expression']) if t['op']=='channel'})
        stages = {}
        for name, stage in materials[material]['stages'].items():
            shader = _project_path(root/'target-particles/materials'/f'{material}_{name}.bin')
            stages[name] = dict(shader_sha256=sha(shader.read_bytes()), textures=[{
                k: t[k] for k in ('slot','tag','width','height','srgb','source_sha256','file')}
                for t in stage['textures']])
        particles.append(dict(**link, particle_sha256=sha(blob), program_sha256=sha(code),
            geometry_mode=decoded['geometry_mode'], channels=channels, stages=stages,
            original_world_cage_dispatch_verified=False))

    native, _ = original(_project_path(root/'target-entities/raw/80CF086C.bin'))
    body, schema = component_body(native)
    if (body, schema) != (0x128, 0x8080BDB6):
        raise ValueError('Native candidate body differs')
    if struct.unpack_from('<IIQ', native, body) != (0x80CF086C,0x8080BDB5,0xC0):
        raise ValueError('Native candidate reciprocal ownership differs')
    if struct.unpack_from('<IIQ', native, 0xC0) != (0x80CF086C,0x8080BDB6,body):
        raise ValueError('Native candidate config backlink differs')
    interfaces = []
    for at, tag, declaration, selector in (
        (0x170,'80CF0869',0x8080BDB8,2), (0x190,'80CF086A',0x808098CD,0)):
        owner = at+struct.unpack_from('<q',native,at)[0]
        if owner != body or f'{struct.unpack_from("<I",native,at+8)[0]:08X}' != tag:
            raise ValueError('Native candidate field/interface ownership differs')
        accessor, _ = original(_project_path(root/'critical-native-interface/raw'/(tag+'.bin')))
        if len(accessor)!=88 or struct.unpack_from('<I',accessor,8)[0]!=declaration:
            raise ValueError('Native accessor declaration differs')
        if struct.unpack_from('<II',accessor,64)!=(0x8080BDB5,selector):
            raise ValueError('Native accessor selector differs')
        interfaces.append(dict(field_offset=at, owner_offset=owner, accessor=tag,
            accessor_sha256=sha(accessor), declaration=f'{declaration:08X}',
            selector=selector, native_function_recovered=False))
    if struct.unpack_from('<IIQ',native,0x1B8)!=(0x80CFD327,1,0):
        raise ValueError('Native configured component reference differs')
    damage, _ = original(_project_path(root/'critical-native-interface/raw/80CFD327.bin'))
    damage_body, damage_schema = component_body(damage)
    if damage_schema != 0x80803F70:
        raise ValueError('Configured component is no longer a damage definition')

    # These are raw protected-PE checks, not metadata/type joins.
    pe = read(_project_path(root/'native-target-interface/current-pe-target-interface-receipt.json'))
    if pe['sha256']!='cc390d9e52a406b6ffd58117eadfa6110a96195d6444616065856c05050c4ff3':
        raise ValueError('Current installed executable receipt differs')
    owner, owner_meta = original(_project_path(root/'target-followup/raw/80CEFC6B.bin'))
    if owner_meta['metadata']['Reference']['Hash32']!=0x80809AD8:
        raise ValueError('Target response owner is no longer an entity')
    owner_refs=typed_rows(owner,8,12,0x80809ACD)
    owner_components=[f'{struct.unpack_from("<I",owner,at)[0]:08X}' for at in owner_refs]
    if '80CEE25E' not in owner_components:
        raise ValueError('Selected response is not actually owned by the original entity')
    caller, _ = original(_project_path(root/'target-owner-references/raw/80CEEBD3.bin'))
    caller_body, caller_schema=component_body(caller)
    if (caller_body,caller_schema)!=(0x9A0,0x80802AA1):
        raise ValueError('Actual incoming native configuration differs')
    reverse=read(_project_path(root/'target-owner-references/reference_search.json'))
    reference=next(row for row in reverse['matches'] if row['hash']=='80CEEBD3')
    if reference['links']!=[dict(width=8,offset=0xBE8,target='80CEFC6B')]:
        raise ValueError('Exact original incoming handle identity differs')
    caller_labels=read(_project_path(root/'target-owner-references/caller-labels.json'))['80CEEBD3']
    label_data=[]
    for row in caller_labels:
        at=int(row['offset'],16)
        if f'{struct.unpack_from("<I",caller,at)[0]:08X}'!=row['hash']:
            raise ValueError('Authored caller label bytes differ')
        label_data.append(row)
    compute=read(_project_path(root/'target-compute-source-review.json'))
    cpu=read(_project_path(root/'emitter-review/emitter-source-review.json'))
    placement_path=_project_path(root/'emitter-review/placement-review.json')
    return dict(schema='destiny2mod.divinity.target-response-fx-closure.v2',
        original_sequence=dict(component='80CEE25E',sha256=sha(sequence),nodes=node_rows,
            actual_typed_entity_references=owned,actual_typed_damage_references=owned_damage,
            judgment_dispatch_verified=False),
        target_response_owner=dict(entity='80CEFC6B',sha256=sha(owner),components=owner_components,
            actual_incoming_configuration=dict(component='80CEEBD3',sha256=sha(caller),
                definition_schema='80802AA1',body_offset=caller_body,hash64_offset=0xBE8,
                hash64=f'{struct.unpack_from("<Q",caller,0xBE8)[0]:016X}',
                resolved_entity='80CEFC6B',authored_labels=label_data,
                judgment_selection_verified=False),
            incoming_search=reverse),
        entities=entities,components=list(components.values()),particles=particles,
        cpu_emitter_review=dict(path='emitter-review/emitter-source-review.json',
            sha256=sha((_project_path(root/'emitter-review/emitter-source-review.json')).read_bytes()),
            scope=cpu['scope'],semantics=cpu['semantics'],
            program_count=len(cpu['programs']),sequence_count=len(cpu['sequences']),
            runtime_modified=cpu['runtime_modified']),
        gpu_emitter_review=compute,
        placement_review=read(placement_path) if placement_path.exists() else None,
        native_candidate=dict(entity='80CF086E',component='80CF086C',
            definition='8080BDB6',instance='8080BDB5',interfaces=interfaces,
            configured_component=dict(field_offset=0x1B8,resource='80CFD327',
                sha256=sha(damage),body_offset=damage_body,schema=f'{damage_schema:08X}',
                hash64_links=read(_project_path(root/'critical-native-interface/hash64_links.json'))),
            semantic_identity='unresolved; not established as the critical-volume producer',
            serialized_cage_fx_handle_verified=False),
        current_native_interface_pe_receipt=pe,
        original_world_cage_chain_closed=False,correct_original_cage_renderer_installed=False,
        runtime_modified=False,combat_or_collision_modified=False,
        remaining_boundary='The exact Judgment critical-volume producer and its FX handle are still unidentified. The selected shared target-response family has original CPU/GPU sphere paths, but no verified Judgment call into this family; root accessor consumer semantics, native emitter/scene bindings and target channels remain unresolved.',
        scope='Only the reverse-referenced overload target-response family and its actual children; excluded gun prism and selected weapon pattern fields were not searched again.')


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--evidence',type=Path,default=_project_path(Path('build/divinity-world-cage-20261008')))
    args=parser.parse_args()
    report=run(args.evidence)
    output=args.evidence/'target-response-fx-closure.json'
    output.write_text(json.dumps(report,ensure_ascii=False,indent=2)+'\n',encoding='utf-8')
    print(dict(output=str(output),typed_entity_references=len(report['original_sequence']['actual_typed_entity_references']),
        entities=len(report['entities']),particles=len(report['particles']),cage_chain_closed=False,
        renderer_modified=False))
