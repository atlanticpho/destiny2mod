"""Collect only A77F's direct A7BD declaration and its nine owned particle inputs."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from pathlib import Path
import sqlite3
import struct
import sys
ROOT=_project_path(Path(__file__)).resolve().parents[3]
sys.path[:0]=[str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'tools/weapon_pipeline'))]
import prepare_solar_grenade_field_owner as base
from source_fire_effects import sequence_nodes
from trace_player import resource,array,u32

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,default=base.EV/'solar_grenade_a7bd_candidate_run1');args=ap.parse_args();out=args.out
    source=_project_path(Path('E:/A2/solar_grenade_a77f_direct_patterns_20261013_run1/raw'));inputs=_project_path(Path('E:/A2/solar_grenade_a7bd_inputs_20261013_run1/raw'))
    parent=_project_path(Path('E:/A2/solar_grenade_field_owner_20261013_run1/raw/80A5A754.bin'));data=base.raw(parent)
    h=f'{struct.unpack_from("<Q",data,0xF38)[0]:016X}'
    if h!='CB1E4056BACA0000':raise ValueError('Parent direct source64 changed')
    db=sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True);physical=db.execute('select hash32,class,package,record_offset from hash64 where hash64=?',(h,)).fetchall()
    if len({(r[0],r[1])for r in physical})!=1 or physical[0][:2]!=(0x80A5A7BD,0x80809AD8):raise ValueError('A7BD direct reference differs')
    wb=base.raw(source/'80A5A7BD.bin');components={f'{u32(wb,row):08X}':row for row in array(wb,8,12)}
    if not {'80C3576A','80C3576B'}<=components.keys():raise ValueError('Owned new components differ')
    sequence=base.raw(source/'80C3576A.bin');kind,at=resource(sequence,24)
    if kind!=0x80808179:raise ValueError('Direct sequence type changed')
    nodes=sequence_nodes(sequence)
    for node in nodes:node['configured_duration']=struct.unpack_from('<f',sequence,node['offset']+20)[0]
    owner=dict(schema=1,source_version=base.read(base.SK/'source_lock_extended.json')['exe_version'],inventory_hash=2216698406,source_parent_wrapper='80A5A77F',
        direct_component=base.ref(parent),direct_hash64_offset=0xF38,direct_hash64=h,physical_references=[dict(hash32=f'{r[0]:08X}',schema=f'{r[1]:08X}',package=r[2],record_offset=r[3])for r in physical],
        wrapper=base.ref(source/'80A5A7BD.bin'),wrapper_components=components,source_sequence=base.ref(source/'80C3576A.bin'),source_sequence_body_offset=at,nodes=nodes,
        component_channels=base.ref(source/'80C3576B.bin'),native_phase_verified=False,native_collision_field_role_verified=False,production_modified=False)
    base.save(out/'item_owned_inventory.json',owner);particles=[]
    for node in nodes:
        for tag in node.get('particles',[]):
            pb=base.raw(inputs/(tag+'.bin'));slots=[dict(offset=o,tag=f'{u32(pb,o):08X}',interpretation=role)for o,role in [(0,'particle_CPU_program'),(8,'birth_Compute_material'),(12,'update_Compute_material'),(20,'prepare_Compute_material'),(24,'raster_material')]]
            particles.append(dict(particle=tag,source=base.ref(inputs/(tag+'.bin')),program=slots[0]['tag'],raster_material=slots[-1]['tag'],direct_slots=slots,source_work=node,source_sequence='80C3576A',native_live_dispatch_verified=False))
    if len(particles)!=9:raise ValueError('Expected9 exact owned particles')
    direct=dict(schema=1,source_version=owner['source_version'],owned_inventory=base.ref(out/'item_owned_inventory.json'),particles=particles,programs=sorted({p['program']for p in particles}),
        raster_materials=sorted({p['raster_material']for p in particles}),compute_materials=sorted({s['tag']for p in particles for s in p['direct_slots']if s['offset']in [8,12,20]and s['tag']!='FFFFFFFF'}),runtime_ready=False,production_modified=False)
    base.save(out/'direct_particle_inputs.json',direct)
    original=base.RAW
    try:base.RAW=inputs;base.decode_all(out,direct)
    finally:base.RAW=original
if __name__=='__main__':main()
