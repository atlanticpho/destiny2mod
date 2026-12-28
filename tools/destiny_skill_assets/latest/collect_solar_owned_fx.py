"""Collect current Solar item-owned FX through typed, direct component arrays.

Inventory items -> recorded conditional wrapper -> component -> sequence work ->
particle. This does not infer live selection, a view, emission or event names.
All 41 unique base choices are retained; shared class/movement definitions are
not silently removed. The separate extraction wrapper checks the source lock.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import sqlite3
import struct
import sys

ROOT = _project_path(Path(__file__)).resolve().parents[3]
SK = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010')
JOIN = _project_path(ROOT / 'build/current_ability_bind_followup/conditional_item_selector_join_run1/conditional_item_selector_join_probe.json')
sys.path[:0] = [str(_project_path(ROOT/'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent)]
from trace_action_graph import typed
from trace_player import resource, u32
from source_fire_effects import sequence_nodes


def read(path):
    return json.loads(_project_path(Path(path)).read_text(encoding='utf-8-sig'))


def ref(path):
    path = _project_path(Path(path)).resolve()
    data = path.read_bytes()
    return dict(path=str(path), bytes=len(data), sha256=hashlib.sha256(data).hexdigest())


def save(path, value):
    path = _project_path(Path(path))
    path.parent.mkdir(parents=True, exist_ok=True)
    with path.open('x', encoding='utf-8') as f:
        json.dump(value, f, ensure_ascii=False, indent=2, allow_nan=False)
        f.write('\n')


def tags(path, values):
    with _project_path(Path(path)).open('x', encoding='ascii') as f:
        f.write('\n'.join(sorted(set(values)))+'\n')


def database():
    return sqlite3.connect((SK/'package_index.sqlite3').as_uri()+'?mode=ro', uri=True)


def metadata(db, tag):
    rows = db.execute('SELECT class,size,package FROM entries WHERE hash=?', (int(tag, 16),)).fetchall()
    if len(rows) != 1:
        raise ValueError('Ambiguous resource '+tag)
    cls, size, package = rows[0]
    return dict(hash=tag, schema=f'{cls:08X}', bytes=size, package=package)


def checked(db, folder, tag, schema=None):
    p = _project_path(Path(folder))/'raw'/(tag+'.bin')
    data = p.read_bytes()
    m = metadata(db, tag)
    if len(data) != m['bytes'] or schema and schema != m['schema']:
        raise ValueError('Resource type/size differs: '+tag)
    receipt = read(p.with_suffix('.json'))
    if receipt['sha256'].lower() != ref(p)['sha256'] or receipt['metadata']['Reference']['Hash32'] != int(m['schema'],16):
        raise ValueError('Extraction receipt differs: '+tag)
    return data, ref(p), m


def items():
    return [r for r in read(JOIN)['records'] if any(c['element']=='solar' and c['category'] in
        {'grenade','melee','class','movement','super'} for c in r['catalog_contexts'])]


def cached_wrapper(tag):
    folders = [SK/'raw', SK/'priority_actions_20261012/owned_run1/raw',
        SK/'sequence_cast_batch_20261012/owned_run1/raw',
        SK/'melee_source_batch_20261011/class_super_source/raw',
        SK/'grenade_action_batch_20261012/owned_routes_run1/raw',
        _project_path(ROOT/'build/current_ability_bind_followup/selector_ad8_raw')]
    p = next((d/(tag+'.bin') for d in folders if (d/(tag+'.bin')).exists()), None)
    if p is None:
        raise FileNotFoundError('Wrapper source unavailable: '+tag)
    return p


def plan(out):
    out.mkdir(parents=True, exist_ok=True)
    db = database()
    rows = []
    owners = set()
    for item in items():
        if ref(item['source']['path']) != item['source']:
            raise ValueError('Recorded item changed')
        properties = []
        for prop in item['property_rows']:
            wrapper = prop.get('conditional_wrapper')
            if not wrapper:
                properties.append(dict(selector_property=prop, status='no_resolved_wrapper'))
                continue
            p = cached_wrapper(wrapper)
            b = p.read_bytes()
            if len(b) != metadata(db, wrapper)['bytes']:
                raise ValueError('Cached wrapper size differs')
            components = [dict(offset=o, tag=f'{u32(b,o):08X}', raw12=b[o:o+12].hex())
                          for o in typed(b,8,12,0x80809ACD)]
            owners.add(wrapper)
            owners.update(c['tag'] for c in components)
            properties.append(dict(selector_property=prop, wrapper=wrapper,
                cached_plan_input=ref(p), typed_components=components))
        rows.append(dict(inventory_hash=item['inventory_hash'], item_tag=item['source_hash'],
            source_item=item['source'], catalog_contexts=[c for c in item['catalog_contexts']
                if c['element']=='solar'], properties=properties))
    payload = dict(schema=1, source_version=read(SK/'source_lock_extended.json')['exe_version'],
        source_lock=ref(SK/'source_lock_extended.json'), selector_join=ref(JOIN), tool=ref(__file__),
        items=rows, unique_owner_tags=sorted(owners),
        scope='All Solar base inventory choices and only their recorded wrappers/direct typed components',
        configured_ownership=True, live_selection_verified=False, production_modified=False)
    save(out/'owner_plan.json', payload)
    tags(out/'owner_tags.txt', owners)
    print(json.dumps(dict(items=len(rows), owner_tags=len(owners), output=str(out))))


def inventory(out, owners):
    plan = read(out/'owner_plan.json')
    db = database()
    rows = []
    particles = set()
    sequences = set()
    for item in plan['items']:
        properties = []
        for prop in item['properties']:
            if 'wrapper' not in prop:
                properties.append(prop)
                continue
            wrapper = prop['wrapper']
            wb, wr, wm = checked(db, owners, wrapper)
            actual = [dict(offset=o, tag=f'{u32(wb,o):08X}', raw12=wb[o:o+12].hex())
                      for o in typed(wb,8,12,0x80809ACD)]
            if actual != prop['typed_components']:
                raise ValueError('Current wrapper differs from plan')
            components = []
            for owner in actual:
                b, cr, cm = checked(db, owners, owner['tag'], '80809B06')
                body = resource(b,24)
                row = dict(**owner, source=cr, metadata=cm,
                    body_schema=f'{body[0]:08X}' if body else None,
                    body_offset=body[1] if body else None)
                if body and body[0] == 0x80808179:
                    nodes = sequence_nodes(b)
                    for node in nodes:
                        node['configured_duration'] = struct.unpack_from('<f',b,node['offset']+24)[0]
                        if node.get('particles'):
                            node['particle_metadata'] = []
                            for tag in node['particles']:
                                pm = metadata(db, tag)
                                if pm['schema'] != '80806920':
                                    raise ValueError('Sequence particle type differs')
                                node['particle_metadata'].append(pm)
                                particles.add(tag)
                    row['nodes'] = nodes
                    sequences.add(owner['tag'])
                components.append(row)
            properties.append(dict(selector_property=prop['selector_property'], wrapper=wrapper,
                wrapper_source=wr, wrapper_metadata=wm, components=components))
        rows.append(dict(**{k:v for k,v in item.items() if k!='properties'}, properties=properties,
            configured_item_wrapper_component_ownership_confirmed=True,
            native_selected_branch_verified=False, native_effect_complete=False))
    save(out/'item_owned_inventory.json', dict(schema=1, source_version=plan['source_version'],
        source_lock=plan['source_lock'], owner_plan=ref(out/'owner_plan.json'),
        locked_owner_extract=ref(_project_path(Path(owners))/'source_freeze_tags.json'), tool=ref(__file__),
        items=rows, unique_sequences=sorted(sequences), unique_particles=sorted(particles),
        native_live_dispatch_verified=False, production_modified=False,
        limitations=['Conditional item ownership is not a live selected branch.',
            'Shared class and movement definitions retain non-Solar branches; no cosmetic attribution is guessed.',
            'Sequence local start/duration are not release timing or emission counts.',
            'Only typed SSequenceParticleSystem references are followed; mesh/light/sound/event work are retained as opaque nodes.']))
    tags(out/'particle_tags.txt', particles)
    print(json.dumps(dict(items=len(rows), unique_sequences=len(sequences), unique_particles=len(particles))))


def derive(out, particles):
    db = database()
    inv = read(out/'item_owned_inventory.json')
    programs, materials, compute = set(), set(), set()
    rows = []
    for tag in inv['unique_particles']:
        b, pr, pm = checked(db, particles, tag, '80806920')
        if len(b) != 72:
            raise ValueError('Particle record size differs')
        slots = []
        for at in range(0,28,4):
            value=f'{u32(b,at):08X}'
            # +16 contains packed flags/counts, not a resource. Do not chase
            # arbitrary integers just because they occupy a four-byte slot.
            m=None if at not in (0,8,12,20,24) or value in {'00000000','FFFFFFFF'} else metadata(db,value)
            slots.append(dict(offset=at, tag=value, metadata=m,
                interpretation={0:'particle_CPU_program',8:'birth_Compute_material',
                    12:'update_Compute_material',20:'prepare_Compute_material',24:'raster_material'}.get(at,'opaque_direct_slot')))
            if m and at in (8,12,20):
                if m['schema'] != '80806DAA':
                    raise ValueError('Compute material schema differs')
                compute.add(value)
        program, material=slots[0]['tag'],slots[6]['tag']
        if slots[0]['metadata']['schema']!='80806927' or slots[6]['metadata']['schema']!='80806DAA':
            raise ValueError('Program/raster schema differs')
        programs.add(program);materials.add(material)
        rows.append(dict(particle=tag, source=pr, metadata=pm, direct_slots=slots,
            program=program, raster_material=material, native_live_dispatch_verified=False))
    save(out/'direct_particle_inputs.json', dict(schema=1, source_version=inv['source_version'],
        owned_inventory=ref(out/'item_owned_inventory.json'), particles=rows,
        programs=sorted(programs), raster_materials=sorted(materials), compute_materials=sorted(compute),
        runtime_ready=False, production_modified=False))
    tags(out/'program_material_tags.txt', programs|materials|compute)
    tags(out/'material_tags.txt', materials|compute)
    tags(out/'raster_material_tags.txt', materials)
    tags(out/'compute_material_tags.txt', compute)
    print(json.dumps(dict(particles=len(rows), programs=len(programs), raster=len(materials), compute=len(compute))))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('mode',choices=['plan','inventory','derive'])
    p.add_argument('--out',type=Path,required=True)
    p.add_argument('--owners',type=Path)
    p.add_argument('--particles',type=Path)
    a=p.parse_args()
    if a.mode=='plan':plan(a.out.resolve())
    elif a.mode=='inventory':inventory(a.out.resolve(),a.owners.resolve())
    else:derive(a.out.resolve(),a.particles.resolve())
