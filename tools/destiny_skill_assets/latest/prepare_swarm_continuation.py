"""Follow only Swarm's selected cast, main contact, and typed drone chain.

This exports source manifests, never treats array membership as branch proof,
and reuses the existing timeline/CPU exporters. Original events remain unknown.
"""
import argparse
import sqlite3
import struct
from pathlib import Path

import prepare_solar_grenade_field_owner as base
from prepare_thermite_continuation import write, taglist, timeline, emitters

SOURCE = Path('E:/A2/swarm_source_20261016_run1')
ITEM = 3199702642
OWNER = Path('E:/A2/solar_element_owners_20261013_run1/raw')
PROJECTILE = Path('E:/A2/solar_seven_grenade_components_20261013_run1/raw')


def raw(tag):
    folders = [SOURCE/'child_contact_components/raw', SOURCE/'child_contact_wrapper/raw', SOURCE/'child_components/raw',
               SOURCE/'child_wrappers/raw', SOURCE/'contact_components/raw',
               SOURCE/'contact_wrappers/raw', PROJECTILE,
               Path('E:/A2/solar_seven_grenade_owners_20261013_run1/raw'), OWNER]
    for folder in folders:
        path = folder/(tag+'.bin')
        if path.exists():
            return path
    raise FileNotFoundError(tag)


def reference(data, at):
    direct, flags, h64 = struct.unpack_from('<IIQ', data, at)
    with sqlite3.connect((base.SK/'package_index.sqlite3').as_uri()+'?mode=ro', uri=True) as db:
        matches = [(direct, 0x80809AD8)] if flags & 1 else sorted(set(db.execute(
            'select hash32,class from hash64 where hash64=?', (f'{h64:016X}',))))
    if len(matches)!=1 or matches[0][1]!=0x80809AD8:
        raise ValueError(('Not one typed wrapper', hex(at), matches))
    return f'{matches[0][0]:08X}'


def plan(out):
    roots = [('CAST','80C2F148'), ('PROJECTILE','80C2F158'),
             ('CONTACT','80C2F173'), ('DRONE','80C3046D')]
    if (SOURCE/'child_contact_wrapper/raw').exists():
        for path in (SOURCE/'child_contact_wrapper/raw').glob('*.bin'):
            roots.append(('DRONE_CONTACT',path.stem))
    phases, particles, auxiliary, children = [], set(), [], set()
    for phase, wrapper in roots:
        wp = raw(wrapper)
        sequences = []
        for at in base.array(wp.read_bytes(),8,12):
            tag = f'{base.u32(wp.read_bytes(),at):08X}'
            path = raw(tag)
            data = path.read_bytes()
            if base.resource(data,24)[0]!=0x80808179:
                continue
            nodes = base.sequence_nodes(data)
            for node in nodes:
                if node['group']!='work':
                    continue
                a = node['offset']
                kind = data[a+28]
                node.update(kind=kind, flags=f'{base.u32(data,a+8):08X}',
                    configured_delay_range=list(struct.unpack_from('<2f',data,a+12)),
                    configured_duration_range=list(struct.unpack_from('<2f',data,a+20)))
                particles.update(node.get('particles',[]))
                if kind in (23,33,39):
                    auxiliary.append(dict(sequence=tag,work=node['index'],kind=kind,
                        offset=a,tag=f'{base.u32(data,a+(0x24 if kind==33 else 0x28)):08X}',source=base.ref(path)))
                elif kind==16:
                    child = reference(data,a+0x70)
                    node['declared_child'] = dict(wrapper=child,field_offset=a+0x70,
                        raw_reference=data[a+0x70:a+0x80].hex(),selected_branch_verified=False)
                    children.add(child)
            sequences.append(dict(sequence=tag,source=base.ref(path),nodes=nodes))
        phases.append(dict(mc_phase=phase,wrapper=wrapper,source=base.ref(wp),sequences=sequences))
    edges=[]
    for component in ('80C2F14A','80C30450'):
        path=raw(component);data=path.read_bytes();kind,body=base.resource(data,24)
        assert kind==0x80802AA1
        edges.append(dict(component=component,source=base.ref(path),definition=body,
            field_offset=body+0x240,target=reference(data,body+0x240),mode231=data[body+0x231],
            raw_reference=data[body+0x240:body+0x250].hex(),original_event_producer='unknown'))
    write(out/'swarm_source.json',dict(item=ITEM,format=1,phases=phases,actual_contact_edges=edges,
        owner_second_pattern_not_auto_admitted='80A5BE45',original_child_selection_events='unknown',
        runtime_admitted=False,visual_acceptance_passed=False))
    taglist(out/'particle_tags.txt',particles);taglist(out/'declared_child_wrapper_tags.txt',children)
    write(out/'auxiliary_edges.json',auxiliary)
    timeline(out,'swarm_source.json',ITEM);emitters(out,'swarm_source.json',ITEM)
    print(dict(phases=len(phases),sequences=sum(len(p['sequences'])for p in phases),particles=len(particles),children=sorted(children)))


def derive(out, folder):
    rows=[];deps=set();rasters=set();compute=set()
    for tag in (out/'particle_tags.txt').read_text('ascii').splitlines():
        path=folder/(tag+'.bin');data=path.read_bytes()
        assert len(data)==72,tag
        slots=[dict(offset=a,tag=f'{base.u32(data,a):08X}')for a in(0,8,12,20,24)]
        deps.update(r['tag']for r in slots if r['tag']!='FFFFFFFF');rasters.add(slots[-1]['tag'])
        compute.update(r['tag']for r in slots[1:4]if r['tag']!='FFFFFFFF')
        rows.append(dict(particle=tag,source=base.ref(path),program=slots[0]['tag'],raster_material=slots[-1]['tag'],direct_slots=slots))
    write(out/'direct_particle_inputs.json',dict(item=ITEM,particles=rows,programs=sorted({r['program']for r in rows}),
        raster_materials=sorted(rasters),compute_materials=sorted(compute)))
    taglist(out/'program_material_tags.txt',deps);taglist(out/'material_tags.txt',rasters|compute)


def motion(out):
    """Only C30451's selected 2960 programs and their actual 2D47 readers."""
    from hud_transition import decode_scalar_curve
    b=raw('80C30451').read_bytes();runtime=base.resource(b,16);definition=base.resource(b,24)
    assert runtime[0]==0x80802D47 and definition[0]==0x80802960
    a=definition[1];assert list(b[a+0x48:a+0x4d])==[3,0,0,0,0]
    fields={'age':0x58,'distance':0xb0,'turnScale':0x108,'clock':0x170}
    programs={name:decode_scalar_curve(b,a+off+16,'latest',input_name='input') for name,off in fields.items()}
    extra=a+0x158+struct.unpack_from('<q',b,a+0x158)[0]
    assert base.u32(b,extra-4)==0x8080295A and struct.unpack_from('<q',b,a+0x160)[0]==0
    programs['speed']=decode_scalar_curve(b,extra+40,'latest',input_name='input')
    def literal(x):return 'Float.intBitsToFloat(0x%08X)'%struct.unpack('<I',struct.pack('<f',x))[0]
    def lower(n):
        op=n['op'];args=n.get('args',[])
        if op=='input':assert n['hash']=='input';return 'input'
        if op=='constant':return literal(n['value'][0])
        if op=='swizzle':assert n['components']==[0]*4;return lower(args[0])
        if op=='saturate':return 'sat('+lower(args[0])+')'
        if op=='multiply':return '('+lower(args[0])+'*'+lower(args[1])+')'
        if op=='multiply_add':return '(('+lower(args[0])+'*'+lower(args[1])+')+'+lower(args[2])+')'
        if op=='cubic':
            x=lower(args[0]);v=args[1];assert v['op']=='constant'
            c=list(map(literal,v['value']))
            return '(('+c[0]+'*'+x+'+'+c[1]+')*('+x+'*'+x+')+('+c[2]+'*'+x+'+'+c[3]+'))'
        if op=='lerp_const':
            c=n['constants'];assert all(len(set(v))==1 for v in c)
            return '('+literal(c[0][0])+'+('+literal(c[1][0])+'-'+literal(c[0][0])+')*'+lower(args[0])+')'
        raise ValueError(('Unclosed selected Swarm expression',n))
    source=base.ref(raw('80C30451'))
    rate,max_change=struct.unpack_from('<f',b,a+0x1c0)[0],struct.unpack_from('<f',b,extra+0x78)[0]
    text='package com.atlanticpho.destiny2mod.ability;\n\n/** Generated from C30451 by prepare_swarm_continuation.py motion.\n * Source SHA256 '+source['sha256']+'.\n * B7CA0: a0=age,30=distance,d0=446FE0; extra90=speed(active160).\n * B9F20: 1C0 rad/s, min(angle,rate*strength*delta), then1042620. */\npublic final class NativeSwarmSourceMotion {\n'
    text+='    public static final float TURN_RADIANS_PER_SECOND='+literal(rate)+';\n    public static final float MAX_SPEED_CHANGE='+literal(max_change)+';\n'
    for name,p in programs.items():text+='    public static float '+name+'(float input){return '+lower(p['expression'])+';}\n'
    text+='    private static float sat(float x){return Math.min(Math.max(x,0f),1f);}\n    private NativeSwarmSourceMotion(){}\n}\n'
    (base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSwarmSourceMotion.java').write_text(text,encoding='utf-8')
    write(out/'steering_feedback.json',dict(item=ITEM,source=source,programs=programs,turn_radians_per_second=rate,max_speed_change=max_change,
        runtime160=dict(reader='B8CE0',writers=['B8365..B8388 external +=delta after valid/previously active/held-point gate','BB01D..BB025 owner +=actual step delta under same gate','B6C8B writes zero in component cleanup; upstream trigger unresolved'],meaning='active motion elapsed seconds, retained across target loss; original acquisition caller remains unresolved'),
        source_flags48=list(b[a+0x48:a+0x4d]),selected_MC_path='B7CA0 external step; B9F20 ballistic caller argument false; optional turnScale caller gate zero',
        unknown=['original targeting actor-query caller'],MC_bridge='server target identity, physical contact frame, units supplied by NativeSkillMetric and20tick integration',visual_acceptance_passed=False))
    deployment(out)
    print(dict(source=source['sha256'],programs=list(programs),rate=rate,max_change=max_change))


def deployment(out):
    from divinity_current_native_index import CurrentNativeIndex,BASE
    n=CurrentNativeIndex();b=raw('80C3B0D0').read_bytes();target=raw('80C30450').read_bytes();a=base.resource(target,24)[1]
    # Actual8492 method0 multiplies signed fields48/4A; not array length.
    assert n.image[0x1116a30:0x1116a3c].hex()=='0fbf414a0fbf49480fafc1c3'
    rows=[]
    for at in (8672,9664,10560):
        assert b[at+0x67]==2 and b[at+0xb0:at+0xb4]==bytes.fromhex('01000000')
        assert b[at+0x30:at+0x40]==bytes(16)
        p=at+0xc8;rel=struct.unpack_from('<q',b,p)[0]
        if rel:
            d=p+rel;assert base.u32(b,d-4)==0x80808492
            angular,radial=struct.unpack_from('<hh',b,d+0x48);lo,hi,exponent,jitter=struct.unpack_from('<4f',b,d+0x4c)
            assert angular==4 and radial==1 and lo==hi and exponent==.5 and jitter==0
            rows.append(dict(work_offset=at,count=angular*radial,angle=lo,distribution_offset=d,raw96=b[d:d+96].hex()))
        else:rows.append(dict(work_offset=at,count=1,angle=0,distribution_offset=None))
    speed=struct.unpack_from('<f',target,a+0xf0)[0]
    assert speed==20 and sum(r['count'] for r in rows)==9
    # BD19E0 copies definitionF0 to runtime190; BDFF90 uses190 *188c
    # to scale quaternion forward and writes the real target motion40.
    proof={hex(at):n.image[at:at+size].hex() for at,size in [(0xbd1a3d,12),(0xbe0ac2,16),(0xbe0b5b,8),(0xbe0b8b,5),(0xb8361,12),(0xb8388,8)]}
    text='''package com.atlanticpho.destiny2mod.ability;

import net.minecraft.world.phys.Vec3;

/** Generated from C3B0D0 Work16/8492 and C30450. Count is read by
 * 1116A30; directions follow142DD80 ->8A1090, with actual zero jitter.
 * MC supplies the collision frame; no guessed fan geometry or delay. */
public final class NativeSwarmSourceDeployment {
    public static final int COUNT=9;
    public static final float INITIAL_SPEED=20f;
    private static final float INNER=Float.intBitsToFloat(0x%08X),OUTER=Float.intBitsToFloat(0x%08X);
    public static Vec3 direction(int ordinal,Vec3 forward,Vec3 perpendicular,Vec3 second){
        if(ordinal<0||ordinal>=COUNT)throw new IllegalArgumentException("Swarm source ordinal");
        if(ordinal==4)return forward;
        int angular=ordinal<4?ordinal:ordinal-5;
        float radius=ordinal<4?INNER:OUTER;
        float angle=((angular+.5f)/4)*Float.intBitsToFloat(0x40C90FDB)-Float.intBitsToFloat(0x40490FDB);
        Vec3 axis=perpendicular.scale((float)Math.cos(angle)).add(second.scale((float)Math.sin(angle)));
        return forward.scale((float)Math.cos(radius)).add(axis.cross(forward).scale((float)Math.sin(radius))).normalize();
    }
    private NativeSwarmSourceDeployment(){}
}
'''%tuple(struct.unpack('<I',struct.pack('<f',r['angle']))[0] for r in (rows[0],rows[2]))
    (base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSwarmSourceDeployment.java').write_text(text,encoding='utf-8')
    write(out/'deployment_feedback.json',dict(item=ITEM,sequence=base.ref(raw('80C3B0D0')),controller=base.ref(raw('80C30450')),
        selected_group='C3B0D0 group1: ordered, no predicates; Work3,delay.01,Work5,delay.001,Work7',rows=rows,total_count=9,
        count_reader='1116A30 signed16 48 *4A',direction_reader='142DD80 ->8A1090; angular48/radial4A; both rings fixed angle, jitter0; original stratum midpoint',
        birth_motion=dict(definition_offset='F0',value=speed,consumer='BD1A3D->runtime190; BE0AC2->BE0B5B/BE0B8B forward*(190*18C) ->target40',native_image_sha256=n.sha256,instruction_bytes=proof),
        MC_boundary='actual surface normal provides the contact frame; source units supplied by NativeSkillMetric; .205block clearance only for MC .18 swept collision. No hover, no invented spread/seek timer.',visual_acceptance_passed=False))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('action',choices=('plan','derive','decode','motion'))
    p.add_argument('--out',type=Path,default=SOURCE/'stage1');p.add_argument('--raw',type=Path)
    a=p.parse_args();a.out.mkdir(parents=True,exist_ok=True)
    if a.action=='plan':plan(a.out)
    elif a.action=='derive':derive(a.out,a.raw)
    elif a.action=='motion':motion(a.out)
    else:base.RAW=a.raw;base.decode_all(a.out,base.read(a.out/'direct_particle_inputs.json'))
