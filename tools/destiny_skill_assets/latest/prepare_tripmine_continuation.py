"""Follow only Tripmine's selected cast, projectile and typed contact controller.

The contact controller is not relabelled as a visible explosion. Preserve its
actual Work kinds and retain model overrides as separate selected dependencies.
"""
import argparse
import sqlite3
import struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from prepare_thermite_continuation import write, taglist, timeline, emitters
from divinity_current_native_index import BASE, CurrentNativeIndex
from trace_solar_grenade_geometry_upload import IMAGE, IMAGE_SHA

SOURCE=Path('E:/A2/tripmine_source_20261016_run1')
ITEM=2946990961
OWNER=Path('E:/A2/solar_element_owners_20261013_run1/raw')
FLIGHT=Path('E:/A2/solar_seven_grenade_components_20261013_run1/raw')
WRAPPERS=Path('E:/A2/solar_seven_grenade_owners_20261013_run1/raw')
ROOTS=(('CAST','80C2E12D',OWNER,OWNER),
       ('PROJECTILE','80C2E136',WRAPPERS,FLIGHT),
       ('CONTACT_CONTROLLER','80C2E139',SOURCE/'contact_wrapper/raw',SOURCE/'contact_components/raw'),
       ('DETONATION','80C3C3FA',SOURCE/'explosion_wrapper/raw',SOURCE/'explosion_components/raw'),
       ('TRIGGER_PAYLOAD','80C3C429',SOURCE/'attached_child_wrapper/raw',SOURCE/'attached_child_components/raw'))


def current_metric_inputs():
    """New exports reference the common MC bridge; old snapshots stay intact."""
    contract=base.ROOT/'src/main/resources/data/destiny2mod/native_skill_metric.json'
    data=base.read(contract)
    if data['schema']!=1 or data['policy']!='DEFAULT_GUARDIAN_CAMERA_TO_MC_STANDING_EYE' \
            or data['native_metre_claim'] or data['dynamic_camera_recovered']:
        raise ValueError('Unknown current common skill metric')
    return dict(source_units_per_block='NativeSkillMetric.SOURCE_UNITS_PER_BLOCK',
        metric_authority='com.atlanticpho.destiny2mod.ability.NativeSkillMetric',
        metric_contract='data/destiny2mod/native_skill_metric.json',
        metric_policy=data['policy'],native_metre_claim=False,dynamic_camera_recovered=False)


def plan(out):
    native=CurrentNativeIndex(IMAGE,IMAGE_SHA)
    readers=[]
    for at,expected in ((0xBE6700,'mov eax, dword ptr [rbx + 0x240]'),
                        (0xBE6706,'mov rdx, qword ptr [rbx + 0x248]')):
        ins=next(native.md.disasm(native.image[at:at+15],BASE+at,count=1))
        actual=ins.mnemonic+' '+ins.op_str
        if actual!=expected:raise ValueError('Actual 2AA1 reader changed')
        readers.append(dict(rva=f'{at:08X}',instruction=actual,bytes=ins.bytes.hex()))
    control=FLIGHT/'80C2E130.bin';data=control.read_bytes();schema,body=base.resource(data,24)
    if schema!=0x80802AA1:raise ValueError('Not the selected Tripmine controller')
    direct,flags,h64=struct.unpack_from('<IIQ',data,body+0x240)
    db=sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)
    refs=sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{h64:016X}',))))
    if (direct,flags,refs)!=(0xffffffff,0,[(0x80C2E139,0x80809AD8)]):raise ValueError('Tripmine contact edge changed')
    phases=[];particles=set();aux=[];overrides=set()
    for phase,wrapper,wrappers,components in ROOTS:
        wp=wrappers/(wrapper+'.bin');raw=wp.read_bytes();seq=[]
        for x in base.array(raw,8,12):
            tag=f'{base.u32(raw,x):08X}';p=components/(tag+'.bin');b=p.read_bytes()
            if base.resource(b,24)[0]!=0x80808179:continue
            nodes=base.sequence_nodes(b)
            for n in nodes:
                if n['group']!='work':continue
                at=n['offset'];kind=b[at+28]
                n.update(kind=kind,flags=f'{base.u32(b,at+8):08X}',
                    configured_delay_range=list(struct.unpack_from('<2f',b,at+12)),
                    configured_duration_range=list(struct.unpack_from('<2f',b,at+20)))
                particles.update(n.get('particles',[]))
                if kind in (23,33,39):
                    aux.append(dict(sequence=tag,work=n['index'],kind=kind,offset=at,
                        tag=f'{base.u32(b,at+(0x28 if kind==23 else 0x24)):08X}',source=base.ref(p)))
                if kind==5:overrides.add(f'{base.u32(b,at+0x24):08X}')
            seq.append(dict(sequence=tag,source=base.ref(p),nodes=nodes))
        phases.append(dict(mc_phase=phase,wrapper=wrapper,source=base.ref(wp),sequences=seq))
    write(out/'tripmine_source.json',dict(item=ITEM,format=1,phases=phases,
        actual_contact_edge=dict(source=base.ref(control),field_offset=body+0x240,
            target='80C2E139',readers=readers,mode231=data[body+0x231]),
        owner_second_pattern_not_auto_admitted='80C2E149',
        native_contact_event_producers='unresolved',runtime_admitted=False,visual_acceptance_passed=False))
    taglist(out/'particle_tags.txt',particles);write(out/'auxiliary_edges_v2.json',aux)
    taglist(out/'auxiliary_and_model_override_tags.txt',{r['tag']for r in aux}|overrides)
    timeline(out,'tripmine_source.json',ITEM);emitters(out,'tripmine_source.json',ITEM)
    print(dict(sequences=sum(len(p['sequences'])for p in phases),particles=len(particles),auxiliary=len(aux),model_overrides=sorted(overrides)))


def derive(out,raw):
    rows=[];tags=set();rasters=set();compute=set()
    for t in (out/'particle_tags.txt').read_text(encoding='ascii').splitlines():
        p=raw/(t+'.bin');b=p.read_bytes()
        if len(b)!=72:raise ValueError('Particle declaration changed: '+t)
        slots=[dict(offset=i,tag=f'{base.u32(b,i):08X}')for i in (0,8,12,20,24)]
        tags.update(s['tag']for s in slots if s['tag']!='FFFFFFFF');rasters.add(slots[-1]['tag'])
        compute.update(s['tag']for s in slots[1:4]if s['tag']!='FFFFFFFF')
        rows.append(dict(particle=t,source=base.ref(p),program=slots[0]['tag'],raster_material=slots[-1]['tag'],direct_slots=slots))
    write(out/'direct_particle_inputs.json',dict(item=ITEM,particles=rows,programs=sorted({r['program']for r in rows}),raster_materials=sorted(rasters),compute_materials=sorted(compute)))
    taglist(out/'program_material_tags.txt',tags);taglist(out/'material_tags.txt',rasters|compute)
    print(dict(particles=len(rows),programs=len({r['program']for r in rows})))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('action',choices=('plan','derive','decode'))
    p.add_argument('--out',type=Path,default=SOURCE/'stage2');p.add_argument('--raw',type=Path);a=p.parse_args();a.out.mkdir(parents=True,exist_ok=True)
    if a.action=='plan':plan(a.out)
    elif a.action=='derive':derive(a.out,a.raw)
    else:base.RAW=a.raw;base.decode_all(a.out,base.read(a.out/'direct_particle_inputs.json'))
