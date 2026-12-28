"""Bounded Hammer of Sol / Burning Maul source ownership and direct inputs.

No item names or shader appearances establish ownership. The only seeds are
the two already confirmed publication contracts, their typed entity component
arrays and sequence particle rows. This tool never searches or extracts tags.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
from pathlib import Path
import shutil
import sqlite3
import struct
import sys

REPO = _project_path(Path(__file__)).resolve().parents[3]
SK = _project_path(REPO / 'art/abilities/d2_skills_245048_20261010')
MESH = SK / 'remaining_actions_mesh_20261012/mesh'
sys.path[:0] = [str(_project_path(REPO / 'tools/weapon_pipeline')), str(_project_path(Path(__file__)).parent)]
from source_fire_effects import sequence_nodes
from trace_player import array, resource, u32
from particle_curves import decode

TARGETS = [(2747500761, '80C2FAAB'), (2747500760, '80C2F2E9')]


def read(p):
    return json.loads(_project_path(Path(p)).read_text(encoding='utf-8-sig'))


def ref(p):
    p = _project_path(Path(p)).resolve()
    b = p.read_bytes()
    return dict(path=str(p), bytes=len(b), sha256=hashlib.sha256(b).hexdigest())


def save(p, v):
    p = _project_path(Path(p))
    if p.exists():
        raise FileExistsError('Evidence is immutable; choose a fresh path: ' + str(p))
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(v, ensure_ascii=False, indent=2, allow_nan=False) + '\n', encoding='utf8')


def db_open():
    return sqlite3.connect((SK / 'package_index.sqlite3').as_uri() + '?mode=ro', uri=True)


def meta(db, tag):
    rows = db.execute('SELECT class,size,package FROM entries WHERE hash=?', (int(tag, 16),)).fetchall()
    if len(rows) != 1:
        raise ValueError('Package identity is not unique: ' + tag)
    c, n, pkg = rows[0]
    return dict(hash=tag, schema=f'{c:08X}', bytes=n, package=pkg)


def checked_bytes(db, folder, tag, schema=None):
    p = _project_path(Path(folder)) / 'raw' / (tag + '.bin')
    b = p.read_bytes()
    m = meta(db, tag)
    if len(b) != m['bytes'] or schema and m['schema'] != schema:
        raise ValueError('Resource schema/size differs: ' + tag)
    receipt = p.with_suffix('.json')
    if receipt.exists():
        rr = read(receipt)
        if rr['sha256'].lower() != ref(p)['sha256'] or rr['metadata']['Reference']['Hash32'] != int(m['schema'], 16):
            raise ValueError('Tiger extraction receipt differs: ' + tag)
    return b, ref(p), m


def inventory(out):
    if out.exists():
        raise FileExistsError('Choose a fresh inventory directory')
    out.mkdir(parents=True)
    db = db_open()
    publication = MESH / 'publication_run2/publication_index.json'
    contracts = read(publication)['contracts']
    source = MESH / 'props_run3'
    meshes = read(source / 'skill_meshes.json')
    archived = {}

    def archive(p):
        p = _project_path(Path(p)).resolve()
        identity = ref(p)
        dest = out / 'original_owned_raw' / p.name
        if dest.name in archived and archived[dest.name]['sha256'] != identity['sha256']:
            raise ValueError('Hash filename collision')
        if not dest.exists():
            dest.parent.mkdir(parents=True, exist_ok=True)
            shutil.copyfile(p, dest)
        archived[dest.name] = identity
        return dict(original=identity, archived=ref(dest))

    skills = []
    tags = set()
    for inventory_hash, entity in TARGETS:
        cs = [c for c in contracts if c['inventory_hash'] == inventory_hash and c['entity'] == entity]
        if len(cs) != 1 or cs[0]['configured_item_to_prop_resource_confirmed'] is not True:
            raise ValueError('Missing unique confirmed configured prop contract')
        c = cs[0]
        for key in ['source_item', 'wrapper', 'component', 'source_mesh', 'evidence']:
            if ref(c[key]['path']) != c[key]:
                raise ValueError('Changed confirmed source: ' + key)
        for key in ['source_item', 'wrapper', 'component']:
            archive(c[key]['path'])
        eb, er, em = checked_bytes(db, source, entity, '80809AD8')
        archive(er['path'])
        owners = array(eb, 8, 12)
        component_tags = [f'{u32(eb, p):08X}' for p in owners]
        mesh = next(m for m in meshes if m['entity'] == entity)
        if set(component_tags) != {m['hash'] for m in mesh['components']}:
            raise ValueError('Entity typed components differ from mesh source')
        components = []
        for owner_row, tag in zip(owners, component_tags):
            b, r, m = checked_bytes(db, source, tag, '80809B06')
            archive(r['path'])
            body = resource(b, 24)
            row = dict(tag=tag, source=r, metadata=m, entity_owner_row=owner_row,
                       entity_owner_raw12_hex=eb[owner_row:owner_row+12].hex(),
                       body_schema=f'{body[0]:08X}' if body else None, body_offset=body[1] if body else None)
            if body and body[0] == 0x80808179:
                nodes = sequence_nodes(b)
                for node in nodes:
                    for particle in node.get('particles', []):
                        pm = meta(db, particle)
                        if pm['schema'] != '80806920':
                            raise ValueError('Typed particle reference differs')
                        node.setdefault('particle_metadata', []).append(pm)
                        tags.add(particle)
                row.update(nodes=nodes, group_count=sum(n['group'] == 'group' for n in nodes),
                           work_count=sum(n['group'] == 'work' for n in nodes),
                           live_branch_verified=False, host_attachment_verified=False)
            components.append(row)
        skills.append(dict(inventory_hash=inventory_hash, entity=entity, source_contract=c,
                           entity_source=er, entity_metadata=em, direct_component_count=len(owners),
                           components=components, configured_item_to_entity_reference_confirmed=True,
                           native_live_dispatch_verified=False, impact_binding_verified=False))
    lock = read(SK / 'source_lock_extended.json')
    result = dict(schema=1, source_version=lock['exe_version'], source_lock=ref(SK / 'source_lock_extended.json'),
                  publication=ref(publication), tool=ref(__file__), skills=skills,
                  unique_particles=sorted(tags), archived_owned_inputs=archived,
                  scope='two confirmed entities, their direct typed owner components and owned sequence particle declarations',
                  production_modified=False, complete_native_effect=False,
                  limitations=['Source configured ownership is not native selected/live dispatch.',
                               'Sequence start offsets are source-local values, not MC skill event timing.',
                               'No weapon consumption graph, unrelated actor or appearance matching is followed.'])
    save(out / 'owned_inventory.json', result)
    (out / 'particle_tags.txt').write_text('\n'.join(sorted(tags)) + '\n', encoding='ascii')
    print(json.dumps(dict(skills=len(skills), unique_particles=len(tags), output=str(out)), ensure_ascii=False))


def derive(out, particles):
    owners = read(out / 'owned_inventory.json')
    db = db_open()
    programs, materials, rows = set(), set(), []
    for tag in owners['unique_particles']:
        b, r, m = checked_bytes(db, particles, tag, '80806920')
        if len(b) != 72:
            raise ValueError('Particle declaration size differs')
        slots = []
        for offset in range(0, 28, 4):
            target = f'{u32(b, offset):08X}'
            if target in ('00000000', 'FFFFFFFF'):
                slots.append(dict(offset=offset, raw_hash=target, status='native_null'))
                continue
            matches = db.execute('SELECT class,size,package FROM entries WHERE hash=?', (int(target, 16),)).fetchall()
            tm = meta(db, target) if len(matches) == 1 else None
            slots.append(dict(offset=offset, raw_u32_hex=target, target_metadata=tm,
                              selected_for_direct_input_extract=offset in (0, 24),
                              interpretation='known_typed_slot' if offset in (0,24) else 'uninterpreted_direct_u32_not_semantic_proof'))
        program, material = f'{u32(b, 0):08X}', f'{u32(b, 24):08X}'
        if meta(db, program)['schema'] != '80806927' or meta(db, material)['schema'] != '80806DAA':
            raise ValueError('Known direct program/raster material type differs')
        programs.add(program)
        materials.add(material)
        rows.append(dict(particle=tag, source=r, metadata=m, direct_slots=slots,
                         program=program, raster_material=material,
                         source_ownership='confirmed_entity_sequence_particle', native_emitter_verified=False))
    if len(programs) > 26 or len(materials) > 26:
        raise ValueError('Direct dependency bound exceeded')
    save(out / 'direct_particle_inputs.json', dict(schema=1, owned_inventory=ref(out/'owned_inventory.json'),
          particles=rows, programs=sorted(programs), raster_materials=sorted(materials),
          unextracted_slots='4,8,12,16,20 are retained as exact source values/metadata; no independent semantic or compute runtime claim'))
    (out / 'program_material_tags.txt').write_text('\n'.join(sorted(programs | materials)) + '\n', encoding='ascii')
    (out / 'material_tags.txt').write_text('\n'.join(sorted(materials)) + '\n', encoding='ascii')
    print(json.dumps(dict(particles=len(rows), programs=len(programs), raster_materials=len(materials))))


def terms(v):
    if isinstance(v, dict):
        if 'op' in v:
            yield v
        for child in v.values():
            yield from terms(child)
    elif isinstance(v, list):
        for child in v:
            yield from terms(child)


def inspect(out, dependencies, materials):
    src = read(out / 'direct_particle_inputs.json')
    db = db_open()
    decoded, program_rows = {}, []
    for tag in src['programs']:
        b, r, m = checked_bytes(db, dependencies, tag, '80806927')
        row = dict(tag=tag, source=r, metadata=m, decoded=False)
        try:
            d = decode(b)
            dp = out / 'decoded_programs' / (tag + '.json')
            save(dp, d)
            ts = list(terms(d))
            row.update(decoded=True, decoded_source=ref(dp), geometry_mode=d['geometry_mode'],
                       birth_transform=d['birth_transform'], render_transform=d['render_transform'],
                       host_scalars=sorted({t['index'] for t in ts if t['op'] == 'host_scalar'}),
                       channels=sorted({t['key'] for t in ts if t['op'] == 'channel'}),
                       banks=sorted({tuple(t['address']) for t in ts if t['op'] == 'read'}),
                       ops=sorted({t['op'] for t in ts}),
                       transform_input_required=any(t['op'] in ('read_transform','offset_transform') for t in ts))
            decoded[tag] = row
        except (ValueError, IndexError, KeyError) as e:
            row['decode_error'] = str(e)
        program_rows.append(row)
    mp = _project_path(Path(materials)) / 'materials/materials.json'
    mats = {m['material']:m for m in read(mp)} if mp.exists() else {}
    rows = []
    for row in src['particles']:
        row = dict(row)
        mat = mats.get(row['raster_material'])
        row['program_decode'] = next(p for p in program_rows if p['tag'] == row['program'])
        row['material_extracted'] = mat is not None
        if mat is not None:
            stages = {}
            for stage, data in mat['stages'].items():
                stages[stage] = dict(shader_hash=data['shader'],
                    dxbc=ref(_project_path(Path(materials))/'materials'/(row['raster_material']+'_'+stage+'.bin')),
                    hlsl=ref(_project_path(Path(materials))/'materials'/(row['raster_material']+'_'+stage+'.hlsl')),
                    texture_count=len(data.get('textures', [])),
                    textures=[dict(tag=t['tag'],dimension=t['dimension'],input=ref(t['file']) if t.get('file') and _project_path(Path(t['file'])).exists() else None,
                                   source_sha256=t['source_sha256']) for t in data.get('textures',[])],
                    cbuffer_rows=len(data.get('cbuffer',[])), tfx_bytecode_bytes=len(data.get('bytecode',[])))
            row['material_stages'] = stages
            row['material_render_states'] = mat['render_states']
            row['material_externs'] = mat['externs']
        row.update(independent_shader_translation_candidate=row['program_decode']['decoded'] and row['material_extracted'],
                   native_emission_runtime_ready=False, native_live_dispatch_verified=False, production_installed=False)
        rows.append(row)
    save(out/'input_inspection.json', dict(schema=1, direct_inputs=ref(out/'direct_particle_inputs.json'), tool=ref(__file__),
         original_material_export=ref(mp) if mp.exists() else None, programs=program_rows, particles=rows,
         decoded_program_count=len(decoded), material_count=len(mats), runtime_ready=False,
         limitations=['Decoded expressions and shaders permit bounded conversion research only.',
                      'Native host banks, emitter transform, sequencer conditions and live branch selection remain unverified.',
                      'Extra direct compute/material slots are inventoried, not extracted or interpreted by this batch.',
                      'No approximate visual, gameplay event, or production resource is generated or installed.']))
    print(json.dumps(dict(particles=len(rows), decoded_programs=len(decoded), materials=len(mats),
                          shader_translation_candidates=sum(r['independent_shader_translation_candidate'] for r in rows))))


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('mode', choices=['inventory','derive','inspect'])
    ap.add_argument('--out', type=Path, required=True)
    ap.add_argument('--particles', type=Path)
    ap.add_argument('--dependencies', type=Path)
    ap.add_argument('--materials', type=Path)
    a = ap.parse_args()
    if a.mode == 'inventory':
        inventory(a.out.resolve())
    elif a.mode == 'derive':
        derive(a.out.resolve(), a.particles.resolve())
    else:
        inspect(a.out.resolve(), a.dependencies.resolve(), a.materials.resolve())


if __name__ == '__main__':
    main()
