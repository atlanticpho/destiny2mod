"""Export the independently selected Fusion, Incendiary and Tripmine damage events.

Keep the query shape, source component and consumer separate. A shared
3F70 schema or equal curve bytes does not make two events interchangeable.
"""
import hashlib, itertools, json, struct
from pathlib import Path
import prepare_tripmine_continuation as t
from current_native_schema_index import CurrentSchemaIndex
from divinity_current_native_index import CurrentNativeIndex, BASE
from trace_player import resource
from audit_solar_collision_sources import typed_array
from close_solar_work29_curves import ast, emit, typed, JAVA_PREFIX, JAVA_SUFFIX

ROOT=t.base.ROOT
OUT=t.SOURCE/'damage_run1'
JAVA=ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability'

def pin(p):
    b=p.read_bytes();return dict(path=str(p),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def main():
    import numpy as np
    n=CurrentNativeIndex();s=CurrentSchemaIndex(n)
    cases=[];events=[]
    for name,tag,path,index,at,component in (
        ('incendiary','80C378C2',Path('E:/A2/incendiary_source_20261016_run1/impact_components/raw/80C378C2.bin'),0,0xf10,'80A5BA34'),
        ('tripmine','80C38F73',t.SOURCE/'contact_components/raw/80C38F73.bin',2,0xe40,'80C2E137')):
        b=path.read_bytes();assert t.base.u32(b,at-4)==0x80803f24
        shape,offset=resource(b,at+0x28)
        assert shape==(0x80809138 if name=='incendiary' else 0x80809132)
        co=OUT/('own_events' if name=='incendiary' else 'direct')/'raw'/(component+'.bin')
        cb=co.read_bytes();assert resource(cb,24)==(0x80803f70,224)
        code=bytes(b[x]for x in typed(b,at+0x98,1,0x80800009))
        constants=[list(struct.unpack_from('<4I',b,x))for x in typed(b,at+0xa8,16,0x80800090)]
        tree,_=ast(code,constants)
        cases.append('            case "'+name+'" -> '+emit(tree)+';')
        events.append(dict(skill=name,sequence=tag,work=index,offset=at,component=component,
            source=pin(path),component_source=pin(co),shape_schema=f'{shape:08X}',
            shape_source_offset=offset,shape_raw=b[offset:offset+s.schema(shape)['declared_value_size']].hex(),
            falloff_bytecode=code.hex(),falloff_constant_bits=constants,
            MC_inputs='Actual MC contact transform, hostile living colliders and line of sight. Source query scale is explicitly bridged as 1; native actor category mapping remains unresolved.'))
    # Fusion's actual contact Work1 owns C2F963. Its sibling Work28 is a
    # different group/shape and is not used as the basic damage envelope.
    fusion_path=Path('E:/A2/fusion_source_20261016_run1/impact_components/raw/80C3CABF.bin')
    fb=fusion_path.read_bytes();fa=0x2670
    assert t.base.u32(fb,fa-4)==0x80803f24 and fb[fa+28]==29
    assert struct.unpack_from('<H',fb,fa+6)[0]==0
    schema,shape=resource(fb,fa+0x28)
    assert schema==0x80809138 and struct.unpack_from('<IfI',fb,shape)==(2,6.,16)
    assert struct.unpack_from('<4f',fb,fa+0x70)==(0.,0.,0.,0.)
    # Actual source+160 child array ->3F34 direct component+8.
    child_rows=t.base.array(fb,fa+0x160,96)
    components=[]
    for child_row in child_rows:
        selected=resource(fb,child_row+0x58)
        if selected and selected[0]==0x80803f34:
            child=selected[1];components.append((child,t.base.u32(fb,child+8)))
    assert components==[(0x32A0,0x80C2F963)]
    code=bytes(fb[x]for x in typed(fb,fa+0x98,1,0x80800009))
    constants=[list(struct.unpack_from('<4I',fb,x))for x in typed(fb,fa+0xa8,16,0x80800090)]
    tree,_=ast(code,constants)
    cases.insert(0,'            case "fusion" -> '+emit(tree)+';')
    from hud_transition import decode_scalar_curve
    scale=decode_scalar_curve(fb,fa+0xc8,'latest',input_names=['source_time','bound_query_scale'])
    assert scale['expression']=={'op':'input','hash':'bound_query_scale'}
    assert [t.base.u32(fb,x)for x in t.base.array(fb,fa+0xf8,4)]==[0]
    root_catalog=ROOT/'src/main/resources/assets/destiny2mod/native_skills/fusion_full/source_run2/catalog.json'
    catalog=json.loads(root_catalog.read_bytes());timeline_ref=catalog['parameters']['fusion_timeline']
    timeline_path=ROOT/'src/main/resources/assets/destiny2mod'/timeline_ref['resource'].split(':',1)[1]
    assert pin(timeline_path)['sha256']==timeline_ref['sha256']
    seq=next(v for v in json.loads(timeline_path.read_bytes())['sequences']if v['sequence']=='80C3CABF')
    assert seq['bound_keys'][0]=='99B1D826'
    group=next(v for v in seq['groups']if v['index']==0)
    assert group['parent']==-1 and group['start_predicate'] is None and group['finish_predicate'] is None and group['channel_gate'] is None
    events.insert(0,dict(skill='fusion',sequence='80C3CABF',work=1,offset=fa,component='80C2F963',
        source=pin(fusion_path),shape_schema=f'{schema:08X}',shape_source_offset=shape,
        shape_raw=fb[shape:shape+16].hex(),source_radius=6,
        selection=dict(parent_group=0,source_timeline=pin(timeline_path),root_group_has_no_predicate=True,
            direct_child_schema='80803F34',direct_child_offset=components[0][0],direct_child_original=fb[components[0][0]:components[0][0]+32].hex(),
            sibling_work28_sphere8_is_not_this_selection=True),
        query_scale=dict(definition_offset=fa+0xc8,original=scale,bound_index=0,bound_key='99B1D826',
            MC_policy='explicit_MC_query_scale1_not_a_recovered_native_live_value'),
        falloff_bytecode=code.hex(),falloff_constant_bits=constants,
        curve_input='1726180: proximity=clamp(1-distance/effectiveRadius); 98 receives 1-proximity. Java caller supplies distance/effectiveRadius; source expression saturates it.',
        MC_inputs='Actual contact frame, MC hostile colliders/occlusion and explicit query scale1; source radius6 is converted by NativeSkillMetric. Maximum health12/scorch40 remain MC values; original actor categories are not manufactured.'))
    # Original vertex/plane streams are selected by the Work29 9132 resource,
    # not the warning query's C2E131 and not the editor's extent floats.
    raw=OUT/'own_events/raw/80C3C42C.bin';b=raw.read_bytes()
    assert b[0x2c:0x30]==b'DATA' and struct.unpack_from('<3I',b,0x3d8)==(0x20000020,128,7)
    assert struct.unpack_from('<3I',b,0x3e4)==(0x2000001b,464,25)
    vertices=[]
    for g in range(7):
        for v in np.array(struct.unpack_from('<12f',b,0xb0+g*48)).reshape(3,4).T:
            if not any(np.linalg.norm(v-x)<1e-6 for x in vertices):vertices.append(v)
    v=np.array(vertices,dtype=float);planes=np.array(struct.unpack_from('<100f',b,0x200)).reshape(25,4)
    distance=v@planes[:,:3].T+planes[:,3];support=abs(distance)<.001
    assert distance.max()<1e-5 and np.all(support.sum(0)>=3)
    edges=[(i,j)for i,j in itertools.combinations(range(len(v)),2)if np.count_nonzero(support[i]&support[j])>=2]
    assert len(v)==25 and len(edges)==48 and len(v)-len(edges)+len(planes)==2
    assert np.allclose((v.max(0)-v.min(0))/2,struct.unpack_from('<3f',b,0x60),atol=1e-6)
    def f(x):return 'Float.intBitsToFloat(0x%08X)'%struct.unpack('<I',struct.pack('<f',x))[0]
    rows=lambda a:'{'+','.join('{'+','.join(f(x)for x in row)+'}'for row in a)+'}'
    sb=(t.SOURCE/'contact_components/raw/80C38F73.bin').read_bytes();_,sh=resource(sb,0xe40+0x28)
    analytic=list(struct.unpack_from('<6f',sb,sh+4));assert analytic==[8.,20.,18.,13.5,15.,1.]
    text='''package com.atlanticpho.destiny2mod.ability;

/** Generated from C38F73 Work29 -> C3C42C, distinct from C38F6B -> C2E131.
 * Native actor categories are not manufactured for MC colliders. */
final class NativeTripmineDamageShape {
    static final float[] PROXIMITY=%s;
    static final float[][] VERTICES=%s;
    static final float[][] PLANES=%s;
    static final int[][] EDGES=%s;
    private NativeTripmineDamageShape(){}
}
'''%('{'+','.join(f(x)for x in analytic)+'}',rows(v),rows(planes),'{'+','.join('{%d,%d}'%e for e in edges)+'}')
    (JAVA/'NativeTripmineDamageShape.java').write_text(text,encoding='utf8')
    prefix=JAVA_PREFIX.replace('NativeSolarFeedbackCurves','NativeSolarGrenadeDamageCurves').replace("A752's 33 feedback curves","Fusion/Incendiary/Tripmine damage curves").replace('audit_solar_a752_feedback_curves.py','prepare_solar_grenade_damage_events.py').replace('Unregistered source conversion','Source conversion').replace('No fixture, VM, compilation, rendering, or client execution admits this class.','Called by each independent server damage event; MC health values stay separate.')
    prefix=prefix.replace('sample(int resourceTag, int offset, float time, float seed)','sample(String key, float time, float seed)')
    start=prefix.index('        String key =');end=prefix.index('        Vec4 result',start)
    prefix=prefix[:start]+prefix[end:]
    suffix=JAVA_SUFFIX.replace('    private static Vec4 multiply','    private static Vec4 subtract(Vec4 a, Vec4 b) { return new Vec4(a.x-b.x,a.y-b.y,a.z-b.z,a.w-b.w); }\n    private static Vec4 multiply')
    (JAVA/'NativeSolarGrenadeDamageCurves.java').write_text(prefix+'\n'.join(cases)+'\n'+suffix,encoding='utf8')
    # Check the actual trigger -> clock expiry -> controller delivery path.
    expected={0xbde0f7:'mov r9d, dword ptr [r14 + 0x1b8]',0xbe1035:'movss dword ptr [rdx + 0x104], xmm3',
        0xbe11da:'comiss xmm0, dword ptr [rsi + 0x108]',0xbe12a8:'mov word ptr [rsi + 0xc0], 0x101',
        0xbe1394:'call 0x140be76b0',0xbe7921:'mov ecx, dword ptr [r8 + rax + 0x240]',
        0xbe7a34:'call 0x140bda0e0',0xbda215:'call 0x140be4500',
        0x28b2b0:'call 0x140287510',0x287596:'movss xmm9, dword ptr [rbx + 4]',
        0x287679:'movss xmm0, dword ptr [rbx + 8]',0x28769c:'movss xmm1, dword ptr [rbx + 0x18]',
        0x28773b:'movss xmm0, dword ptr [rbx + 0xc]',0x287825:'movss xmm1, dword ptr [rbx + 0x10]',
        0x28782f:'movss xmm0, dword ptr [rbx + 0x14]',0x28787f:'call 0x1410433e0',0x2878b7:'call 0x1410433e0'}
    proofs=[]
    for at,want in expected.items():
        ins=next(n.md.disasm(n.image[at:at+15],BASE+at,count=1));got=ins.mnemonic+' '+ins.op_str
        assert got==want,(hex(at),got,want);proofs.append(dict(rva=f'{at:08X}',instruction=got,bytes=ins.bytes.hex()))
    # Confirm this selected 9132's scalar fields against the actual type4
    # proximity reader287510. They are not its Havok collision geometry.
    sb=(t.SOURCE/'contact_components/raw/80C38F73.bin').read_bytes();_,sh=resource(sb,0xe40+0x28)
    analytic=list(struct.unpack_from('<6f',sb,sh+4));assert analytic==[8.,20.,18.,13.5,15.,1.]
    displacement=list(struct.unpack_from('<4f',sb,0xe40+0x70));assert displacement==[-.5,0.,0.,0.]
    result=dict(schema=1,native_image_sha256=n.sha256,events=events,damage_shape=pin(raw),
        tripmine_proximity=dict(reader='28B0C0 type4 ->287510; angular/radial remaps10433E0',source_values=analytic,displacement70=displacement,
            rule='Point relative to frame -8*axis; near plane7/cos; angular fade13.5..18 degrees; radial fade15/cos..20; multiply clamped factors, feed1-proximity to the original Work29 curve98.',
            MC_numeric_boundary='Java trig and MC epsilon1e-6; mutable native tolerance globals are not inferred from offline zeros'),
        source_trigger_delay_seconds=struct.unpack('<f',bytes.fromhex('3333333f'))[0],readers=proofs,
        supersedes='C38F73 labelled contact-only; .7 labelled cleanup-only; Fusion-style sphere used for Tripmine damage.',
        unresolved=['Native actor-kind mapping for the two Work29 recipient branches. MC hostile collider admission is explicit.',
            'Native damage component values are not converted directly to MC health. Existing MC maximum damage/scorch values remain adapters.'],
        visual_acceptance_passed=False)
    target=ROOT/'src/main/resources/data/destiny2mod/native_solar_grenade_damage_events.json'
    target.write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(dict(events=len(events),vertices=len(v),edges=len(edges),source_damage_shape_bounds=[v.min(0).tolist(),v.max(0).tolist()],contract=pin(target)))

if __name__=='__main__':main()
