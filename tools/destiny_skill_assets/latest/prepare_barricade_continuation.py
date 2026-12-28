"""Bounded Towering/Rally world surface and base lifecycle source.

The original Work33 resources are lights. The shield surface comes from the
actual placed wrapper Entity.Model, never from a light volume or a generated
pane. Parent extension predicates are retained, not filled with zero.
"""
import argparse
import json
import struct
from pathlib import Path

import prepare_swarm_continuation as source
from prepare_thermite_continuation import write, taglist, timeline, emitters
from source_object_channels import component

base = source.base
SOURCE = Path('E:/A2/barricade_source_20261017_run1')
WRAPPERS = base.EV/'solar_grenade_ff_package_sources_run1/wrappers'
PAIRS = [('TOWERING',2495523340,'80C37467','80C33171','80C3334D','80C33336'),
         ('RALLY',2495523341,'80C3740E','80C32FAF','80C330D3','80C32F12')]


def plan(out):
    phases, particles, auxiliary = [], set(), []
    models = base.read(SOURCE/'entity_models/entity_models.json')
    for mode,item,wrapper,seq,graph,model in PAIRS:
        wp=WRAPPERS/(wrapper+'.bin'); wb=wp.read_bytes()
        owned={f'{base.u32(wb,a):08X}' for a in base.array(wb,8,12)}
        assert seq in owned and graph in owned
        actual=next(r for r in models if r['entity']==wrapper)
        assert actual['model']==model
        sp=SOURCE/'world_components/raw'/(seq+'.bin'); raw=sp.read_bytes()
        nodes=base.sequence_nodes(raw)
        for node in nodes:
            if node['group']!='work': continue
            at=node['offset']; kind=raw[at+28]
            node.update(kind=kind,flags=f'{base.u32(raw,at+8):08X}',
                configured_delay_range=list(struct.unpack_from('<2f',raw,at+12)),
                configured_duration_range=list(struct.unpack_from('<2f',raw,at+20)))
            particles.update(node.get('particles',[]))
            if kind in (23,33):
                tag=f'{base.u32(raw,at+(0x24 if kind==33 else 0x28)):08X}'
                auxiliary.append(dict(sequence=seq,work=node['index'],kind=kind,offset=at,
                    tag=tag,source=base.ref(sp)))
            elif kind==16:
                node['declared_child']=dict(wrapper=source.reference(raw,at+0x70),
                    field_offset=at+0x70,selected_branch_verified=False)
        phases.append(dict(mc_phase=mode,inventory_hash=item,wrapper=wrapper,source=base.ref(wp),
            actual_entity_model=model,graph=graph,sequences=[dict(sequence=seq,source=base.ref(sp),nodes=nodes)]))
    write(out/'barricade_source.json',dict(format=1,items=[p[1] for p in PAIRS],phases=phases,
        native_parent_input_producers='875C inputs such as 1212F42C/977B9884/FB58AB6E remain unresolved; not zero-filled',
        MC_boundary='Actual paid MC placement chooses its inventory-specific basic world wrapper; MC owns collision, health, dimensions, duration and retirement. This does not establish native world-variant selection.',
        runtime_admitted=False,visual_acceptance_passed=False))
    write(out/'auxiliary_edges.json',auxiliary)
    taglist(out/'particle_tags.txt',particles)
    timeline(out,'barricade_source.json',2495523340)
    emitters(out,'barricade_source.json',2495523340)
    print(dict(phases=len(phases),particles=len(particles),auxiliary=len(auxiliary)))


def derive(out):
    rows=[];deps=set();rasters=set();compute=set()
    for tag in (out/'particle_tags.txt').read_text('ascii').splitlines():
        p=SOURCE/'visual_inputs/raw'/(tag+'.bin');raw=p.read_bytes();assert len(raw)==72
        slots=[dict(offset=a,tag=f'{base.u32(raw,a):08X}') for a in(0,8,12,20,24)]
        deps.update(r['tag']for r in slots if r['tag']!='FFFFFFFF')
        rasters.add(slots[-1]['tag']);compute.update(r['tag']for r in slots[1:4]if r['tag']!='FFFFFFFF')
        rows.append(dict(particle=tag,source=base.ref(p),program=slots[0]['tag'],raster_material=slots[-1]['tag'],direct_slots=slots))
    surfaces={p['material']for r in base.read(SOURCE/'entity_models/entity_models.json')for p in r['parts']}
    lights=set();screens=set();params=set()
    for edge in base.read(out/'auxiliary_edges.json'):
        raw=(SOURCE/'visual_inputs/raw'/(edge['tag']+'.bin')).read_bytes()
        offsets=(0xe8,0xec)if edge['kind']==33 else (0x40,0x44)
        params.update(f'{base.u32(raw,a):08X}' for a in offsets)
        (lights if edge['kind']==33 else screens).add(edge['tag'])
    write(out/'direct_particle_inputs.json',dict(items=[p[1]for p in PAIRS],particles=rows,
        programs=sorted({r['program']for r in rows}),raster_materials=sorted(rasters),
        compute_materials=sorted(compute),surface_materials=sorted(surfaces),
        actual_models=[p[-1]for p in PAIRS]))
    taglist(out/'program_material_tags.txt',deps|surfaces|params)
    taglist(out/'material_tags.txt',rasters|compute|surfaces)
    taglist(out/'model_tags.txt',[p[-1]for p in PAIRS])
    graphs={}
    for mode,_,_,_,graph,_ in PAIRS:
        p=SOURCE/'world_components/raw'/(graph+'.bin');graphs[mode]=dict(source=base.ref(p),graph=component(p.read_bytes(),graph))
    write(out/'graphs.json',graphs)
    print(dict(CPU=len({r['program']for r in rows}),materials=len(rasters|compute|surfaces),parameters=len(params)))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('action',choices=('plan','derive','decode'))
    a=p.parse_args();out=SOURCE/'stage1';out.mkdir(parents=True,exist_ok=True)
    if a.action=='plan':plan(out)
    elif a.action=='derive':derive(out)
    else:base.RAW=SOURCE/'inputs/raw';base.decode_all(out,base.read(out/'direct_particle_inputs.json'))
