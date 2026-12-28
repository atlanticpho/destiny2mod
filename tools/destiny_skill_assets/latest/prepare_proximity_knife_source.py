"""Follow the selected Proximity Knife item and its actual projectile chain.

The shared C33BCE cast declarations retain their original gates. Membership
never selects another knife's cast group. C3463D/3F are damage components,
not actor wrappers; C35272 is the controller's actual +240 actor successor.
"""
from __future__ import annotations
import argparse, json, sqlite3, struct
from pathlib import Path
import prepare_solar_grenade_field_owner as base
from prepare_thermite_continuation import timeline, emitters
from prepare_throwing_hammer_source import save, taglist

SOURCE=Path('E:/A2/solar_hunter_knife_20261017_run1')
OWNER=Path('E:/A2/solar_element_owners_20261013_run1/raw')
ITEM=4016776973


def raw(tag):
    for folder in [SOURCE/'inputs/raw',SOURCE/'particles/raw',SOURCE/'auxiliary/raw',
                   SOURCE/'auxiliary_inputs/raw',SOURCE/'flare_parameters/raw',
                   SOURCE/'prox_components/raw',SOURCE/'impact_components/raw',
                   SOURCE/'contact_wrappers/raw',SOURCE/'prox_projectile/raw',
                   Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run6/raw'),
                   Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run7/raw'),
                   Path('E:/A2/solar_grenade_work27_5_components_20261013_run1/raw'),
                   base.EV/'solar_grenade_ff_package_sources_run1/raw',
                   Path('E:/A2/solar_grenade_recursive_dependencies_20261013_run5/raw'),OWNER]:
        p=folder/(tag+'.bin')
        if p.exists():return p
    raise FileNotFoundError(tag)


def plan():
    out=SOURCE/'stage2';out.mkdir(parents=True,exist_ok=True)
    modifier=raw('80C31034').read_bytes()
    # Exact selected local's entity reference; row+48 is the value resource.
    from trace_action_graph import typed
    rows=typed(modifier,base.resource(modifier,24)[1]+0xA8,56,0x8080386B)
    actual=[(i,a,base.resource(modifier,a+48))for i,a in enumerate(rows)
            if base.u32(modifier,a+16)==0x44D95B59 and base.u32(modifier,a+20)==0x76F42960]
    assert actual==[(29,0x2F58,(0x80803685,0x40F8))]
    ref=struct.unpack_from('<IIQ',modifier,0x40F8+0x20)
    assert ref==(0xFFFFFFFF,0,0x958FBE0CE6C50000)
    with sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro',uri=True)as db:
        assert sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{ref[2]:016X}',))))==[(0x80C3464B,0x80809AD8)]
        b=raw('80C34640').read_bytes();typ,d=base.resource(b,24)
        assert(typ,d)==(0x80802AA1,0xE40)
        direct,flags,h=struct.unpack_from('<IIQ',b,d+0x240)
        assert(direct,flags)==(0xFFFFFFFF,0)
        assert sorted(set(db.execute('select hash32,class from hash64 where hash64=?',(f'{h:016X}',))))==[(0x80C35272,0x80809AD8)]
    phases=[];particles=set();aux=[];overrides=set()
    for phase,wrapper,sequence in [('CAST','80C31036','80C33BCE'),
                                    ('PROJECTILE','80C3464B','80C3E532'),
                                    ('CONTACT_REGION','80C35272','80C3E53D'),
                                    ('ACCEPTED_TARGET_RESPONSE','80C3A65F','80A5B717'),
                                    ('ACCEPTED_TARGET_AUDIO','80C3A65F','80A5B715')]:
        wb=raw(wrapper).read_bytes();owned={f'{base.u32(wb,a):08X}'for a in base.array(wb,8,12)}
        assert sequence in owned
        p=raw(sequence);b=p.read_bytes();nodes=base.sequence_nodes(b)
        runtime=base.resource(b,16)[1]
        work_runtime=base.array(b,runtime+0xD0,48)
        for n in nodes:
            if n['group']!='work':continue
            at=n['offset'];kind=b[at+28]
            n.update(kind=kind,flags=f'{base.u32(b,at+8):08X}',
                configured_delay_range=list(struct.unpack_from('<2f',b,at+12)),
                configured_duration_range=list(struct.unpack_from('<2f',b,at+20)))
            particles.update(n.get('particles',[]))
            if kind in(23,33,39):
                rp=work_runtime[n['index']]+32;ri=rp+struct.unpack_from('<q',b,rp)[0]
                aux.append(dict(sequence=sequence,work=n['index'],kind=kind,offset=at,
                    tag=f'{base.u32(b,at+(0x28 if kind==23 else 0x24)):08X}',
                    source=base.ref(p),runtime_offset=ri))
            if kind==5:overrides.add(f'{base.u32(b,at+0x24):08X}')
        phases.append(dict(mc_phase=phase,wrapper=wrapper,source=base.ref(raw(wrapper)),
            sequences=[dict(sequence=sequence,source=base.ref(p),nodes=nodes)]))
    save(out/'proximity_knife_source.json',dict(format=1,item=ITEM,phases=phases,
        selected_local='44D95B59',modifier=base.ref(raw('80C31034')),
        modifier_row=actual[0][1],value_offset=actual[0][2][1],
        actual_projectile='80C3464B',actual_model='80C3E523',
        collision_controller='80C34640',direct_damage='80C3463D',
        conditional_direct_damage='80C3463F',contact_region='80C35272',
        cast_selection='Original C33BCE gates retained; no unconditional all-knife admission',
        actual_runtime_selected=False,visual_acceptance_passed=False))
    save(out/'auxiliary_edges.json',aux);taglist(out/'particle_tags.txt',particles)
    taglist(out/'auxiliary_tags.txt',{r['tag']for r in aux}|overrides)
    taglist(out/'model_tags.txt',{'80C3E523'})
    timeline(out,'proximity_knife_source.json',ITEM);emitters(out,'proximity_knife_source.json',ITEM)
    print(dict(particles=len(particles),auxiliary=len(aux),model_overrides=sorted(overrides)))


def derive():
    out=SOURCE/'stage2';rows=[];tags=set();materials={'80C33F24'}
    for tag in(out/'particle_tags.txt').read_text('ascii').splitlines():
        p=raw(tag);b=p.read_bytes();assert len(b)==72
        slots=[dict(offset=a,tag=f'{base.u32(b,a):08X}')for a in(0,8,12,20,24)]
        tags.update(r['tag']for r in slots if r['tag']!='FFFFFFFF')
        materials.update(r['tag']for r in slots[1:]if r['tag']!='FFFFFFFF')
        rows.append(dict(particle=tag,source=base.ref(p),program=slots[0]['tag'],
            raster_material=slots[-1]['tag'],direct_slots=slots))
    save(out/'direct_particle_inputs.json',dict(item=ITEM,particles=rows,
        programs=sorted({r['program']for r in rows}),surface_materials=['80C33F24']))
    taglist(out/'input_tags.txt',tags|{'80C33F24'});taglist(out/'material_tags.txt',materials)
    print(dict(particles=len(rows),programs=len({r['program']for r in rows}),materials=len(materials)))


if __name__=='__main__':
    a=argparse.ArgumentParser(description=__doc__);a.add_argument('action',choices=('plan','derive'));arg=a.parse_args()
    (plan if arg.action=='plan'else derive)()
