"""Bounded Solar Grenade3474B -> A77F ->35721 source batch, no production writes.

Uses only the exact four direct wrapper refs and the seven A77F-owned particles.
It preserves raw source references and exposes phase uncertainty explicitly.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import os
from pathlib import Path
import sqlite3
import struct
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
SK=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010')
EV=SK/'skill_effects_20261012/native_vfx_port_20261012'
OUT=EV/'solar_grenade_field_owner_candidate_run1'
RAW=_project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw'))
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(ROOT/'tools/weapon_pipeline')),str(_project_path(Path(__file__)).parent)]
from trace_player import array,resource,u32
from source_fire_effects import sequence_nodes
import solar_cpu_opcode_decoder as decoder
import compile_solar_cpu_programs as compiler
import compile_solar_closed_cpu_streams as cpu

def wp(path):
    value=os.path.abspath(str(path))
    return value if value.startswith('\\\\?\\')else'\\\\?\\'+value
def raw(path):return _project_path(Path(wp(path))).read_bytes()
def read(path):return json.loads(raw(path))
def ref(path):
    value=raw(path);return dict(path=str(_project_path(Path(path)).resolve()),bytes=len(value),sha256=hashlib.sha256(value).hexdigest())
def save(path,value):
    path=_project_path(Path(wp(path)));path.parent.mkdir(parents=True,exist_ok=True)
    path.write_text(json.dumps(value,indent=2,ensure_ascii=False,allow_nan=False)+'\n',encoding='utf8')

def collect(out):
    inventory=read(EV/'solar_element_sources_run1/item_owned_inventory.json')
    item=next(x for x in inventory['items']if x['inventory_hash']==2216698406)
    main=next(p for p in item['properties']if p['wrapper']=='80A5A74D')
    source=_project_path(Path('E:/A2/solar_element_owners_20261013_run1/raw/80C3474B.bin'))
    b=raw(source);body_schema,body=resource(b,24)
    if (body_schema,body)!=(0x80803647,7472):raise ValueError('Original owner body changed')
    schema=read(out/'schema_declarations.json')
    f=next(f for f in schema['80803647']['declarations']['fields']if f['name_hash']=='03127261')
    if (f['byte_offset'],f['type_handle'])!=(1616,'8080381D'):raise ValueError('Owner field declaration changed')
    db=sqlite3.connect((SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    references=[]
    for offset,expected in [(9200,'80A5A77F'),(9224,'80C372C1'),(11464,'80C36AC8'),(11488,'80C3A58E')]:
        h=f'{struct.unpack_from("<Q",b,offset)[0]:016X}'
        rows=db.execute('select hash32,class,package,record_offset from hash64 where hash64=?',(h,)).fetchall()
        if len({(x[0],x[1])for x in rows})!=1 or rows[0][:2]!=(int(expected,16),0x80809AD8):raise ValueError('Source direct wrapper differs')
        wb=raw(RAW/(expected+'.bin'));components=[]
        for row in array(wb,8,12):
            tag=f'{u32(wb,row):08X}';cp=RAW/(tag+'.bin');cb=raw(cp);kind,at=resource(cb,24)
            record=dict(tag=tag,wrapper_component_offset=row,source=ref(cp),body_schema=f'{kind:08X}',body_offset=at)
            if kind==0x80808179:
                record['nodes']=sequence_nodes(cb)
                for node in record['nodes']:node['configured_duration']=struct.unpack_from('<f',cb,node['offset']+20)[0]
            components.append(record)
        references.append(dict(owner_source=ref(source),owner_offset=offset,raw_hash64=h,wrapper=expected,wrapper_source=ref(RAW/(expected+'.bin')),
            hash64_records=[dict(hash32=f'{x[0]:08X}',schema=f'{x[1]:08X}',package=x[2],record_offset=x[3])for x in rows],components=components))
    selected=next(x for x in references if x['wrapper']=='80A5A77F');sequence=next(x for x in selected['components']if x['tag']=='80C35721')
    particles=[]
    for node in sequence['nodes']:
        for tag in node.get('particles',[]):
            pb=raw(RAW/(tag+'.bin'));slots=[]
            for off,role in [(0,'particle_CPU_program'),(8,'birth_Compute_material'),(12,'update_Compute_material'),(20,'prepare_Compute_material'),(24,'raster_material')]:
                target=f'{u32(pb,off):08X}';slots.append(dict(offset=off,tag=target,interpretation=role))
            if any(s['tag']!='FFFFFFFF'for s in slots[1:4]):raise ValueError('Unexpected Compute dependency')
            particles.append(dict(particle=tag,source=ref(RAW/(tag+'.bin')),program=slots[0]['tag'],raster_material=slots[-1]['tag'],direct_slots=slots,
                source_work=node,source_sequence='80C35721',native_live_dispatch_verified=False))
    if len(particles)!=7:raise ValueError('Expected exact7 owned particles')
    owner=dict(schema=1,source_version=inventory['source_version'],source_inventory=ref(EV/'solar_element_sources_run1/item_owned_inventory.json'),
        item=item,selected_direct_field=references[0],direct_references=references,source_owner_body=dict(schema='80803647',offset=body,field=f,
            nested_field_base=body+1616,h64_inside_nested_field_offsets=[112,136],field_semantics_recovered=False),
        source_sequence=sequence,configured_5_second_work=[n['index']for n in sequence['nodes']if n.get('particles')and n['configured_duration']==5],
        native_field_phase_verified=False,production_modified=False,MC_run=False)
    save(out/'item_owned_inventory.json',owner)
    direct=dict(schema=1,source_version=inventory['source_version'],owned_inventory=ref(out/'item_owned_inventory.json'),particles=particles,
        programs=sorted({p['program']for p in particles}),raster_materials=sorted({p['raster_material']for p in particles}),compute_materials=[],runtime_ready=False,production_modified=False)
    save(out/'direct_particle_inputs.json',direct)
    return direct

def decode_all(out,direct):
    rows=[]
    for tag in direct['programs']:
        path=RAW/(tag+'.bin');row=dict(tag=tag,source=ref(path))
        try:
            p=decoder.decode(raw(path));save(out/f'cpu/{tag}/decoded.json',p)
            glsl,abi=compiler.Compiler(p,tag).compile();dest=_project_path(Path(wp(out/f'cpu/{tag}/program.glsl')));dest.write_text(glsl,encoding='utf8');save(out/f'cpu/{tag}/abi.json',abi)
            row.update(decoded=True,converted=True,geometry_mode=p['geometry_mode'],birth_transform=p['birth_transform'],render_transform=p['render_transform'],
                unbound_inputs=cpu.source_unbound_table(p),decoded_program=ref(out/f'cpu/{tag}/decoded.json'))
        except Exception as e:row.update(decoded=False,converted=False,error=str(e))
        rows.append(row)
    save(out/'cpu/batch_receipt.json',dict(schema=1,programs=rows,decoded=sum(x['decoded']for x in rows),GPU_run=False,MC_run=False,production_modified=False))
    print(json.dumps(rows,ensure_ascii=False))

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('--out',type=Path,default=OUT);args=parser.parse_args()
    direct=collect(args.out);decode_all(args.out,direct)
if __name__=='__main__':main()
