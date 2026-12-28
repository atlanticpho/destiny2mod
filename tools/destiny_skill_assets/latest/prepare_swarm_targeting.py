"""Close only the selected C3B0E5 target-query chain, with its actual readers.

No enum business names are inferred from native actor kind/handle predicates.
The generated policy keeps their short-circuit order and explicit host inputs.
"""
import argparse
import json
import struct
from pathlib import Path

import prepare_swarm_continuation as s
from prepare_thermite_continuation import write
from divinity_current_native_index import CurrentNativeIndex
from hud_transition import decode_scalar_curve


def export(out):
    n=CurrentNativeIndex();b=s.raw('80C3B0E5').read_bytes()
    u=lambda p:struct.unpack_from('<I',b,p)[0]
    q=lambda p:struct.unpack_from('<q',b,p)[0]
    f=lambda p:struct.unpack_from('<f',b,p)[0]
    assert s.base.resource(b,16)==(0x80802d49,0xc0)
    assert s.base.resource(b,24)==(0x80802040,0x448)
    assert u(0x448+0x48)==0 and f(0x448+0x4c)==-1
    assert 0xc0+0x30+q(0xc0+0x30)==0x220 and u(0x21c)==0x80802031
    assert q(0x340)==0 and q(0x670)==0 # No alternate query selected.
    assert 0x648+q(0x648)==0x6e0 and u(0x6dc)==0x80809138
    assert b[0x6e0]==2 and f(0x6e4)==6
    assert b[0x650]==0 and b[0x651]==1 and struct.unpack_from('<i',b,0x668)[0]==-1
    assert u(0xc0+0x38)==1 and u(0x3b8)==0x80802029
    assert u(0x3fc)==0x80802026 and f(0xad0)==1
    curve=decode_scalar_curve(b,0x5a0,'latest',input_names=['caller_projectile224','parameter_860B3B0F'])
    assert curve['expression']['op']=='input' and curve['expression']['hash']=='parameter_860B3B0F',curve
    assert u(0x2b0)==1 and u(0x368)==0x80809590 and u(0x6d0)==0x860b3b0f
    # 08C7F0 supplies exactly one caller float at input0. 08C490 appends
    # the real bound graph values after it; bytecode4A01 selects input1.
    assert n.image[0x8c814:0x8c824].hex()=='41b9010000000f29442420e86cfcffff'
    assert n.image[0x8c5de:0x8c5eb].hex()=='410f10004883c130f3410f7f02'

    def boolean_group(p):
        mode=b[p];count=u(p+8);h=p+16+q(p+16)
        assert mode in (0,1) and u(h+8)==0x808091b7 and u(h)==count
        children=[row(h+16+i*16)for i in range(count)]
        return dict(op='and'if mode==0 else'or',children=children)
    def row(p):
        inv=b[p];dest=p+8+q(p+8);tag=u(dest-4)
        assert inv in(0,1)
        if tag==0x808091b1:node=boolean_group(dest)
        elif tag==0x808042c9:node=dict(op='kind_mask',mask=u(dest),handler='C52530',reader='actor+8 unsigned byte')
        elif tag==0x808042d8:node=dict(op='has_field3c',handler='C524E0',reader='actor+3C != -1',business_name='unknown')
        elif tag==0x808042cb:
            a=dest+0x58;bits=a+8+q(a+8)
            assert b[a]==0 and u(bits-4)==0x8080976e
            required=b[bits:bits+56];excluded=b[bits+56:bits+112]
            assert any(required)and not any(excluded)and b[bits+112:bits+114]==bytes([0,1])
            node=dict(op='required_tags',handler='C50E70 ->941E0 ->940F0 ->93D20',namespace=f'{u(dest+0x48):08X}',name_hash=f'{u(0x9e0):08X}',
                compiled_required=required.hex(),compiled_excluded=excluded.hex(),missing_977A_component=False,
                relative_pointer_note='9B8 value4C is a relative pointer toA04, not a tag bit mask')
        elif tag==0x808042d4:
            assert u(dest)==0
            node=dict(op='owner_reference0',handler='C51A50 ->17D46D0 ->854960',business_name='unknown')
        else:raise ValueError(('Unclosed selected predicate',hex(tag),hex(dest)))
        node.update(source_offset=dest,schema=f'{tag:08X}')
        return dict(op='not',child=node)if inv else node
    tree=boolean_group(0x650)
    def lower(t):
        op=t['op']
        if op in('and','or'):return '('+('&&'if op=='and'else'||').join(lower(x)for x in t['children'])+')'
        if op=='not':return '!'+lower(t['child'])
        return {'kind_mask':lambda:'f.kindMask(0x%08X)'%t['mask'], 'has_field3c':lambda:'f.hasField3c()',
            'required_tags':lambda:'f.requiredTags()', 'owner_reference0':lambda:'f.ownerReference0()'}[op]()

    provider=s.raw('80C2F14B').read_bytes()
    assert s.base.u32(provider,0x128)==0x80808768
    assert s.base.u32(provider,0x164)==0x80808769 and s.base.u32(provider,0x2a4)==0x80808768
    assert struct.unpack_from('<f',provider,0x180)[0]==1
    default=struct.unpack_from('<4f',provider,0x2e0)
    assert default==(1,1,1,1)
    wrapper=s.raw('80C3046D').read_bytes()
    assert struct.pack('<I',0x80c3b0e5)in wrapper
    assert struct.pack('<II',0x80c3b0ef,0x808095b0)in wrapper[0x9e0:0xa30]
    assert struct.pack('<II',0x80c2f14b,0x808098d2)in wrapper[0x9e0:0xa30]
    steering=s.raw('80C30451').read_bytes();runtime=s.base.resource(steering,16)[1]
    assert s.base.u32(steering,runtime+0x1c0)==0
    assert n.image[0x1649c1b:0x1649c25].hex()=='8b540140b00141895120'
    assert n.image[0x16cad70:0x16cad7f].hex()=='f30f10412032c00fc6c0000f1102c3'
    seconds=struct.unpack_from('<f',n.image,0x22455e4)[0]
    ticks_per_second=struct.unpack_from('<f',n.image,0x21ddf04)[0]
    assert seconds==struct.unpack('<f',bytes.fromhex('5f98cc3d'))[0]and ticks_per_second==673200
    refresh_ticks=int(struct.unpack('<f',struct.pack('<f',seconds*ticks_per_second))[0])
    maximum=struct.unpack_from('<f',n.image,0x22455f0)[0];assert maximum==999
    proofs={f'{at:08X}':n.image[at:at+size].hex()for at,size in[(0x9564d6,5),(0x956534,5),(0xc93b1,40),(0xc9651,5),(0xc981e,5),(0xc99ab,21),(0xc99d2,23),
        (0xbb8d3,21),(0x8c814,16),(0x8c554,7),(0x8c5de,19),(0x28b515,27),(0x1649c1b,10),(0x16cad70,15),(0x17ed2e0,48),(0xc52530,56),(0xc524e0,56),(0xc50e70,13),(0xc51a50,13),(0xba23db,15),(0x10d22e0,67)]}
    literal=lambda x:'Float.intBitsToFloat(0x%08X)'%struct.unpack('<I',struct.pack('<f',x))[0]
    java='''package com.atlanticpho.destiny2mod.ability;

/** Generated by prepare_swarm_targeting.py from selected C3B0E5 and C2F14B.
 * 955D50 calls C90F0 before B7CA0. Native image SHA256 %s.
 * Predicate fields retain actual reader names where business meaning is unknown. */
public final class NativeSwarmSourceTargeting {
    public static final float RADIUS=%s,QUERY_SCALE=%s;
    public static final float REFRESH_SECONDS=%s,MAX_SAMPLE_DISTANCE=%s;
    public static final long REFRESH_CLOCK_TICKS=%d;
    public interface Facts {
        boolean kindMask(int mask);
        boolean hasField3c();
        boolean requiredTags();
        boolean ownerReference0();
    }
    public static boolean accepts(Facts f){return %s;}
    private NativeSwarmSourceTargeting(){}
}
'''%(n.sha256,literal(f(0x6e4)),literal(default[0]),literal(seconds),literal(maximum),refresh_ticks,lower(tree))
    (s.base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSwarmSourceTargeting.java').write_text(java,encoding='utf-8')
    motion=s.base.read(s.SOURCE/'feedback_run3/steering_feedback.json')
    motion['runtime160']['meaning']='active motion elapsed seconds, retained across target changes/loss; target writer C99AB/C99B3 ->B79C0, selected caller955D50'
    motion['unknown']=[];motion['targeting_contract']='targeting_feedback.json'
    write(out/'steering_feedback.json',motion)
    write(out/'deployment_feedback.json',s.base.read(s.SOURCE/'feedback_run3/deployment_feedback.json'))
    refs={tag:s.base.ref(s.raw(tag))for tag in('80C3046D','80C3B0E5','80C30451','80C2F14B','80C3B0EF')}
    refs['80C3A659']=s.base.ref(s.base.EV/'solar_grenade_ad9e_inputs_closure_run2/source/80C3A659.bin')
    write(out/'targeting_feedback.json',dict(item=s.ITEM,sources=refs,native_image_sha256=n.sha256,instruction_bytes=proofs,
        selected_call_chain=['955D50@9564D6 ->C90F0','C9651 ->16CAFF0 ->2031 method0 BB240 ->AF48B0 ->28B310 sphere','17EF360 ->17EEA50 relation/retired/self/exclude ->BA3930 selected predicates',
            '2026 method0 17ED2E0 ->233B10 ->3904 method10 CCD050 ->CCC760 target samples','C981E ->B5E40 ascending score','C9830 ->2031 method1 BBA70 final world acceptance','C99AB/C99B3 target130/140 ->B79C0','955D50@956534 ->B7CA0 motion'],
        radius=dict(source=6,shape_schema='80809138',shape_type=2,reader='28B515 ->12B6A10 ->28B860',query_curve=curve,scale=1,
            curve_input_reader='08C7F0 passes one caller float as input0;08C490@8C554 starts append at input count*16,8C5DE loads each bound graph value.4A01 selects the appended860B3B0F value, not caller projectile224',
            scale_binding='C3046D@9E0 C3B0EF/95B0 ->C2F14B/98D2; C3A659 selector1 ->8768 method1 16CAD70 runtime20; constructor1649BD0 def40 ->runtime20',
            units_per_MC_block='NativeSkillMetric.SOURCE_UNITS_PER_BLOCK',MC_blocks='NativeSkillMetric.blocks(6)'),
        refresh=dict(source_definition4C=-1,selected_native_default_seconds=seconds,clock_ticks_per_second=ticks_per_second,clock_ticks=refresh_ticks,
            reader='C92DE..C93DA; 10D22E0 float seconds ->clock ticks; 10D1D50 adds absolute deadline',MC_quantization='20Hz: next eligible query at second tick, no per-tick nearest lock'),
        predicate_tree=tree,criterion=dict(schema='80802026',weight=1,score='source-unit distance to admitted authored targeting sample',max_distance=maximum,
            target_sample_reader='233B10 dispatches3708 method7 signature39FC6465 ->3904 method10 CCD050 ->CCC760 point/segment parts',
            MC_sample='actual MC body centre; original3904 part geometry is not invented for MC actors'),
        selection=dict(candidate_limit=-1,order='ascending score; B5E40 selection sort <=8, middle-pivot partition otherwise',final_test='BBA70 after sorting; optional extra origin ray plus16D6FE0 world test, mask10000080',
            retargets=True,invalid_target='relationship/retired invalidation before deadline gate',empty_query='retain still-valid old target: selected steering runtime1C0 observer source list empty; B8590 builds runtime1D0 from that list',
            target_change_does_not_reset_active160=True),
        MC_inputs=['actual hostile/liveness relation','physical sphere versus entity colliders','body centre targeting sample','block collider and barricade reachability','20Hz source clock and NativeSkillMetric'],
        unknown=['business names of actor+3C and42D4/854960 predicates; raw readers and selected short-circuit tree are preserved',
            'original3904 authored target geometry for MC-only actors has no native asset counterpart'],
        MC_absence_policy='Ordinary MC actors explicitly lack native actor+3C/977A components. The all-kind mask admits the full basic domain without inventing a category code; source short-circuit avoids the narrower mask and unknown42D4 input. Any selected unavailable input throws.',
        supersedes='run5 only: radius8/one-time-nearest/fixed identity and unresolved acquisition caller statements; accepted adjacent skills unchanged',visual_acceptance_passed=False))
    print(json.dumps(dict(refresh_ticks=refresh_ticks,radius_MC=3,predicate=lower(tree),sources=len(refs)),ensure_ascii=False))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,default=s.SOURCE/'targeting_run2');a=p.parse_args()
    a.out.mkdir(parents=True,exist_ok=True);export(a.out)
