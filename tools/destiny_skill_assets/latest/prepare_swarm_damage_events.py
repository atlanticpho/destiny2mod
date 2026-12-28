"""Lower only C3B0F0 Work16/17 contact damage, retaining unknown scale ownership.

Does not change the frozen Swarm visual snapshot or invent native actor types.
The generated MC helper requires its query-scale adapter as an explicit input.
"""
import hashlib, json, struct
from pathlib import Path
import prepare_swarm_continuation as s
from trace_player import resource
from divinity_current_native_index import CurrentNativeIndex, BASE
from current_native_schema_index import CurrentSchemaIndex
from audit_solar_collision_sources import typed_array
from close_solar_work29_curves import ast, emit, typed, JAVA_PREFIX, JAVA_SUFFIX
from hud_transition import decode_scalar_curve

ROOT=s.base.ROOT
JAVA=ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability'
OUT=s.SOURCE/'damage_run1'

def pin(path):
    b=path.read_bytes()
    return dict(path=str(path.resolve()),bytes=len(b),sha256=hashlib.sha256(b).hexdigest())

def main():
    n=CurrentNativeIndex();index=CurrentSchemaIndex(n)
    source=s.raw('80C3B0F0');b=source.read_bytes();works=[];cases=[]
    predicate=(OUT/'raw/80C31119.bin').read_bytes()
    # These are original compiled 976E masks consumed at 42CB+58 by941E0,
    # not the editor-side C3A713 list length or 42CB's first mode byte.
    def mask(bb,at):
        assert bb[at+0x58]==0
        typ,p=resource(bb,at+0x60);assert typ==0x8080976e
        required=list(struct.unpack_from('<14I',bb,p))
        excluded=list(struct.unpack_from('<14I',bb,p+56))
        return dict(required=required,excluded=excluded,skip_required=bool(bb[p+112]),skip_excluded=bool(bb[p+113]))
    excluded=mask(predicate,0x140);required=mask(b,0x5468)
    bit=[0]*14;bit[6]=0x8000
    assert excluded==dict(required=[0]*14,excluded=bit,skip_required=True,skip_excluded=False)
    assert required==dict(required=bit,excluded=[0]*14,skip_required=False,skip_excluded=True)
    assert struct.unpack_from('<I',predicate,0x124)[0]==0x18000
    assert predicate[0x100]==0 and predicate[0x110]==0 and predicate[0xb0]==1
    for work,at,bits in [(16,15520,0x3fb33333),(17,20224,0x40000000)]:
        assert struct.unpack_from('<I',b,at-4)[0]==0x80803f24 and b[at+28]==29
        sh,p=resource(b,at+0x28);assert sh==0x80809138 and b[p]==2
        assert struct.unpack_from('<I',b,p+4)[0]==bits and resource(b,p+8) is None
        assert b[at+0x70:at+0x80]==bytes(16)
        assert struct.unpack_from('<i',b,at+0x48)[0]==-1
        assert resource(b,at+0x148) is None and struct.unpack_from('<I',b,at+0x1c8)[0]==0
        code=bytes(b[x]for x in typed(b,at+0x98,1,0x80800009))
        constants=[list(struct.unpack_from('<4I',b,x))for x in typed(b,at+0xa8,16,0x80800090)]
        tree,_=ast(code,constants);cases.append('            case "'+str(work)+'" -> '+emit(tree)+';')
        children=[]
        for r in typed_array(b,at+0x160,index)['rows']:
            typ,c=resource(b,r['offset']+0x58)
            children.append(dict(schema=f'{typ:08X}',offset=c,component=f'{struct.unpack_from("<I",b,c+8)[0]:08X}'if typ==0x80803f34 else None))
        assert sum(c['component']=='80C3111A'for c in children)==1
        scale=decode_scalar_curve(b,at+0xc8,'latest',input_names=['source_time','bound_graph'])
        if work==16:
            bound=typed_array(b,at+0xc8+0x30,index);assert len(bound['rows'])==1
            assert struct.unpack_from('<I',b,bound['rows'][0]['offset'])[0]==2
            assert scale['bytecode']==[0x4a,1,0x4c,0]
        else:assert scale['constants']==[[1.]*4] and scale['bytecode']==[0x42,0,0x4c,0]
        works.append(dict(work=work,offset=at,radius_source_bits=f'{bits:08X}',radius_source=struct.unpack('<f',struct.pack('<I',bits))[0],curve98_bytecode=code.hex(),curve98_constant_bits=constants,query_scale=scale,children=children,predicate=excluded if work==16 else required))
    component=(OUT/'raw/80C3111A.bin').read_bytes();assert resource(component,24)==(0x80803f70,224)
    # Work16 C8 index2 is a real named graph binding, not a caller-age input.
    from source_object_channels import component as graph
    g=graph(s.raw('80C3B0F1').read_bytes(),'80C3B0F1')
    assert g['channels']['25A3FBC0']['index']==2
    wrapper=s.raw('80C3111E').read_bytes()
    pairs=[(struct.unpack_from('<IIQII',wrapper,a),struct.unpack_from('<IIQII',wrapper,a+24))for a in s.base.array(wrapper,24,56)]
    assert ((0x80c3b0f1,0x808095b0,0xb80,0x811c9dc5,4),(0x80c2f156,0x808098d2,0x370,0x811c9dc5,2)) in pairs
    provider=s.raw('80C2F156').read_bytes()
    assert struct.unpack_from('<I',provider,0x370+8)[0]==0x80c3a6a3
    assert struct.unpack_from('<I',provider,0x370+32)[0]==0x25a3fbc0
    assert n.image[0x16cada0:0x16cadaa].hex()=='0f10412032c00f2902c3'
    proofs=[]
    for at,want in {0xc50e70:'lea rcx, [rdx + 0x58]',0xc50e78:'jmp 0x1400941e0',0x941ec:'je 0x1400942d9',0x942d4:'jmp 0x1400940f0',0x941aa:'call 0x140093d20',0x28b180:'movss xmm7, dword ptr [r10 + 4]',0x28b18a:'mulps xmm7, xmm0',0x17266c6:'call 0x14028b0c0',0x17266ce:'lea rcx, [r14 + 0x98]'}.items():
        ins=next(n.md.disasm(n.image[at:at+15],BASE+at,count=1));got=ins.mnemonic+' '+ins.op_str
        assert got==want,(hex(at),got,want);proofs.append(dict(rva=f'{at:08X}',instruction=got,bytes=ins.bytes.hex()))
    prefix=JAVA_PREFIX.replace('NativeSolarFeedbackCurves','NativeSwarmDamageCurves').replace("A752's 33 feedback curves","Swarm Work16/17 damage curves").replace('audit_solar_a752_feedback_curves.py','prepare_swarm_damage_events.py').replace('Unregistered source conversion','Source conversion').replace('No fixture, VM, compilation, rendering, or client execution admits this class.','Independent contact damage delivery; MC health values stay separate.')
    prefix=prefix.replace('sample(int resourceTag, int offset, float time, float seed)','sample(String key, float time, float seed)')
    start=prefix.index('        String key =');end=prefix.index('        Vec4 result',start);prefix=prefix[:start]+prefix[end:]
    suffix=JAVA_SUFFIX.replace('    private static Vec4 multiply','    private static Vec4 subtract(Vec4 a, Vec4 b) { return new Vec4(a.x-b.x,a.y-b.y,a.z-b.z,a.w-b.w); }\n    private static Vec4 multiply')
    (JAVA/'NativeSwarmDamageCurves.java').write_text(prefix+'\n'.join(cases)+'\n'+suffix,encoding='utf8')
    contract=dict(schema=1,inventory_hash=s.ITEM,sequence='80C3B0F0',component='80C3111A',native_image_sha256=n.sha256,works=works,
        sources={t:pin(p)for t,p in [('80C3B0F0',source),('80C31119',OUT/'raw/80C31119.bin'),('80C3111A',OUT/'raw/80C3111A.bin'),('80C3A713',OUT/'raw/80C3A713.bin'),('80C3111E',s.raw('80C3111E')),('80C3B0F1',s.raw('80C3B0F1')),('80C2F156',s.raw('80C2F156'))]},readers=proofs,
        lifecycle='C30450+240/+248 contact -> C3111E -> C3B0F0. These Work29 regions execute after actual contact; do not create a new per-tick proximity self-destruct trigger.',
        selection='Work16: ((kindMask18000 && hasField3c) || !hasField3c) && !tagWord6Bit15. Work17: tagWord6Bit15. Each actor matches at most one; absent native3C/977A on ordinary MC actors selects16 without inventing a native category.',
        query_scale='Work16 C8 input1 -> graph index2 25A3FBC0 -> C3111E binding -> C2F156875C runtime20 via C3A6A3/16CADA0. Initial template0 is not its permanently live value. The selected production writer is unresolved; caller must supply explicit MC query scale, with no silent default. Work17 C8 constant1.',
        MC_boundaries=['source length through NativeSkillMetric','Actual hostile living colliders, closest AABB point and block visibility are explicit MC world inputs','Maximum3 damage/scorch10 and finite child hurt-cooldown delivery remain MC health adapters','One query per actual contact and one accepted delivery per recipient/child; separate children remain separate events'],
        remaining=['25A3FBC0 selected producer/live value','Native actor category and native977A component equivalents for MC entities that actually expose such state','Work16 conditional211B child state presentation and full3F70 native status runtime are not claimed restored'],visual_acceptance_passed=False)
    target=ROOT/'src/main/resources/data/destiny2mod/native_swarm_grenade_damage_events.json'
    target.write_text(json.dumps(contract,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(works=len(works),contract=pin(target),generated=pin(JAVA/'NativeSwarmDamageCurves.java'))))

if __name__=='__main__':main()
