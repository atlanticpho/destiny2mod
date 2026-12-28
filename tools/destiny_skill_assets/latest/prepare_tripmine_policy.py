"""Export the selected Tripmine query and post-burst clock, with reader checks.

Only C38F6B's directly selected physics resource is decoded. The MC convex
test uses its vertices; editor floats are not reinterpreted as a cone.
"""
import argparse, hashlib, itertools, json, struct
from pathlib import Path
import prepare_tripmine_continuation as t
from divinity_current_native_index import CurrentNativeIndex, BASE
from hud_transition import decode_scalar_curve
from source_object_channels import component


def export(out):
    import numpy as np
    n=CurrentNativeIndex()
    b=(t.FLIGHT/'80C38F6B.bin').read_bytes()
    u=lambda p:struct.unpack_from('<I',b,p)[0]
    q=lambda p:struct.unpack_from('<q',b,p)[0]
    assert t.base.resource(b,16)==(0x80802d4b,0xc0)
    assert t.base.resource(b,24)==(0x80802a17,0x228)
    assert all(b[0x228+x]==0 for x in (0x158,0x159,0x15a,0x1b8))
    assert 0x340+q(0x340)==0x518 and u(0x514)==0x80809132
    assert b[0x518]==4 and u(0x540)==0x80c2e131
    curve=decode_scalar_curve(b,0x298,'latest',input_names=['caller_age','bound_parameter'])
    assert curve['expression']=={'op':'constant','value':[1.,1.,1.,1.]},curve
    def group(p):
        h=p+16+q(p+16);assert b[p]in(0,1)and u(h+8)==0x808091b7 and u(h)==u(p+8)
        return dict(op='and'if b[p]==0 else'or',children=[row(h+16+i*16)for i in range(u(p+8))])
    def row(p):
        dest=p+8+q(p+8);schema=u(dest-4)
        if schema==0x808091b1:r=group(dest)
        elif schema==0x808042c9:r=dict(op='kind_mask',mask=u(dest),reader='C52530 actor+8')
        elif schema==0x808042d8:r=dict(op='has_field3c',reader='C524E0 actor+3C != -1')
        elif schema==0x808042ce:r=dict(op='relation_mask',mask=b[dest],reader='C50DF0 ->17D4AF0 ->17D4460 ->1650210')
        else:raise ValueError(('Unclosed selected predicate',hex(schema)))
        r.update(schema=f'{schema:08X}',source_offset=dest)
        return dict(op='not',child=r)if b[p]else r
    tree=group(0x348)
    assert tree['children'][1]['mask']==1
    # Immutable predicate registration, rather than a name inferred from byte1.
    assert struct.unpack_from('<Q',n.image,0x2a6e018)[0]==BASE+0x3e9e400
    assert struct.unpack_from('<Q',n.image,0x223f330)[0]==BASE+0xc50df0
    raw=(out/'raw/80C2E131.bin').read_bytes()
    assert len(raw)==1040 and raw[0x14:0x18]==b'TAG0' and raw[0x2c:0x30]==b'DATA'
    assert struct.unpack_from('<3I',raw,0x3d8)==(0x20000020,0x80,7)
    assert struct.unpack_from('<3I',raw,0x3e4)==(0x2000001b,0x1d0,25)
    vertices=[]
    for g in range(7):
        for v in np.array(struct.unpack_from('<12f',raw,0xb0+g*48)).reshape(3,4).T:
            if not any(np.linalg.norm(v-x)<1e-6 for x in vertices):vertices.append(v)
    v=np.array(vertices,dtype=float)
    planes=np.array(struct.unpack_from('<100f',raw,0x200)).reshape(25,4).astype(float)
    distances=v@planes[:,:3].T+planes[:,3]
    # The baked plane coefficients differ from vertex supports by <=.00027
    # source units. Verify support topology with that measured tolerance.
    support=abs(distances)<.001
    assert np.max(distances)<1e-6 and np.all(support.sum(0)>=3)
    edges=[(i,j)for i,j in itertools.combinations(range(len(v)),2)if np.count_nonzero(support[i]&support[j])>=2]
    assert len(v)==25 and len(edges)==48 and len(v)-len(edges)+len(planes)==2
    assert np.allclose((v.max(0)-v.min(0))/2,struct.unpack_from('<3f',raw,0x60),atol=1e-6)
    assert np.allclose((v.max(0)+v.min(0))/2,struct.unpack_from('<3f',raw,0x70),atol=1e-6)
    controller=(t.FLIGHT/'80C2E130.bin').read_bytes();body=t.base.resource(controller,24)[1]
    tail=struct.unpack_from('<2f',controller,body+0x64)
    assert tail[0]==tail[1] and struct.pack('<f',tail[0]).hex()=='3333333f'
    expected={0xbf0721:'call 0x141812e80',0xbf0712:'test dword ptr [rcx], 0x204',
        0xbf0b02:'call 0x140bde040',0xbde0f7:'mov r9d, dword ptr [r14 + 0x1b8]',
        0xbde1ec:'or dword ptr [rbp], 8',0xbe0e85:'movss xmm0, dword ptr [r15 + 0x64]',
        0xbe0e8b:'movss xmm7, dword ptr [r15 + 0x68]',0xbe1035:'movss dword ptr [rdx + 0x104], xmm3',
        0xbe11da:'comiss xmm0, dword ptr [rsi + 0x108]',0x17d4b22:'call 0x141650210',
        0xbde2a4:'movss xmm1, dword ptr [r8]',0xbde2a9:'divss xmm1, xmm2',
        0xbd277e:'movss xmm1, dword ptr [r8]',0xbd278a:'comiss xmm1, xmm0',
        0xbd3571:'call 0x141814c70',0xbd350b:'test byte ptr [rax + 0x40], 1',
        0xbd35cd:'mov eax, dword ptr [rip + 0x1c17c61]',0xbd3600:'movss dword ptr [rbp + 0x94], xmm7'}
    proofs=[]
    for at,want in expected.items():
        ins=next(n.md.disasm(n.image[at:at+15],BASE+at,count=1));actual=ins.mnemonic+' '+ins.op_str
        assert actual==want,(hex(at),actual,want)
        proofs.append(dict(rva=f'{at:08X}',instruction=actual,bytes=ins.bytes.hex()))
    def f(x):return 'Float.intBitsToFloat(0x%08X)'%struct.unpack('<I',struct.pack('<f',x))[0]
    rows=lambda a:'{'+','.join('{'+','.join(f(x)for x in row)+'}'for row in a)+'}'
    java='''package com.atlanticpho.destiny2mod.ability;

/** Generated by prepare_tripmine_policy.py from C38F6B ->80C2E131.
 * Original convex vertex stream and face directions; no guessed cone.
 * Source clock: BDE040 sets snapshot160 bit3; BE0F80 advances104 until108.
 * Native image SHA256 %s. */
public final class NativeTripmineSourcePolicy {
    public static final float TRIGGER_DELAY_SECONDS=%s;
    static final float[][] VERTICES=%s;
    static final float[][] PLANES=%s;
    static final int[][] EDGES=%s;
    public interface Facts {boolean kindMask(int mask);boolean hasField3c();int relation();}
    public static boolean accepts(Facts f){return ((f.kindMask(0x1FFFFFFF)&&!f.hasField3c())||(f.kindMask(0x19000)&&f.hasField3c()))&&((1>>>f.relation())&1)!=0;}
    public static float elapsedRatio(double seconds){return (float)(Math.max(0,seconds)/TRIGGER_DELAY_SECONDS);}
    public static boolean elapsedStarted(double seconds){return seconds>0;}
    private NativeTripmineSourcePolicy(){}
}
'''%(n.sha256,f(tail[0]),rows(v),rows(planes),'{'+','.join('{%d,%d}'%e for e in edges)+'}')
    (t.base.ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeTripmineSourcePolicy.java').write_text(java,encoding='utf8')
    refs={tag:t.base.ref(folder/(tag+'.bin'))for tag,folder in [('80C38F6B',t.FLIGHT),('80C2E130',t.FLIGHT),('80C38F6D',t.FLIGHT),('80C44B8C',t.SOURCE/'attached_child_components/raw')]}
    refs['80C2E131']=t.base.ref(out/'raw/80C2E131.bin')
    result=dict(item=t.ITEM,sources=refs,native_image_sha256=n.sha256,readers=proofs,
        query=dict(schema='80802A1B',shape='80809132 type4',physical_resource='80C2E131',curve=curve,predicate_tree=tree,
            vertices=v.tolist(),planes=planes.tolist(),edges=edges,vertex_SOA_offset=0xb0,plane_offset=0x200,
            bounds_min=v.min(0).tolist(),bounds_max=v.max(0).tolist(),max_plane_support_gap=float(np.max(abs(np.max(distances,axis=0)))),
            caller='BF0630 ->CB040 ->AF48B0 ->28B310@28B6C4 ->28B860',final_visibility='BF09CE/BF0A1D mask10000080'),
        warning=dict(caller='BF0630@BF0712 settled snapshot mask204 ->BF0721 ->1812E80 ->635870',wrapper='C38F6B+148/+150 ->C3C429/C44B8B',
            external_projectile_variant='BF1510 ->952380 bit24C.1 ->1812E80; not treated as proof of the selected2DCC getter semantics',
            relation='1814C70 ->1650210; 0hostile/1ally/2unknown; BD3120 publishesE729F6E8; C44B8C imports parentE729F6E8',
            own_viewer_branch='C44B8B groups4/8 selectE729 in[-.0001,.1001); do not force0 for own casts'),
        DC44E70B=dict(writer='BD3120@BD350B actor+40 bit0 ->sil ->float0/1; BD35CD loadskey27EB234;BD3600 writes scalar row;BD3610/BD3624 publishes;851A80 also publishes actor+40bit0',
            reader='C44B8C imports parent; C44B6E selected CPU colour lerp; matching materialTFX scalar',business_meaning='unknown',
            MC_input='Explicit contact-feature bridge off: MC-only actors/surfaces do not expose the native actor flag; this is not a restored native classification'),
        clock=dict(seconds=tail[0],key_ratio='C4173DA8',key_positive='31786B3A',getter='2DCC13 BDE240 snapshot104/108;2DCC14 BD2740 snapshot104>0',
            writer='BDFF90 def64/68 ->snapshot108;BDE040 bit160.3;BE0F80 increments104 byactualdt;104>=108 retires',
            starts='same actual query trigger that createsC3C3FA/C44B68, not arming countdown'),
        MC_inputs=dict(t.current_metric_inputs(),query_frame='+X outward from actual physical contact; source geometry stays unmodified',
            colliders='MC AABB versus source convex via complete separating axes',relation='actual owner/team hostility',
            target_sample='actual body centre; MC block/barricade visibility',field_lifetime_ticks=400,damage_radius_blocks=4,damage=12,scorch=40),
        unknown=['host4 original texture-clock producer; existing C44B7B-only live MC clock retained',
            'DC44E70B actor+40bit0 business meaning and a faithful native classification for MC-only actors/surfaces; explicit MC contact-feature bridge remains off',
            'native actor+3C business category; MC actors explicitly lack that component',
            'source world-pose provider cannot supply an original pose for MC-only contact surfaces'],
        supersedes='source_run4 arming12/remaining12 ratio; caller andE729 producer unknown; sphere+angle trigger approximation',visual_acceptance_passed=False)
    (out/'policy.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(dict(vertices=len(v),edges=len(edges),planes=len(planes),tail_seconds=tail[0],readers=len(proofs)))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,default=t.SOURCE/'native_policy_run1');a=p.parse_args();a.out.mkdir(parents=True,exist_ok=True);export(a.out)
