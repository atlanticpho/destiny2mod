"""Bounded static provenance for actual custom-screen Frame1:8 input."""
import argparse,struct,hashlib
from pathlib import Path
from trace_solar_grenade_geometry_upload import CurrentNativeIndex,IMAGE,IMAGE_SHA,BASE
import prepare_solar_grenade_field_owner as base

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    a.out.mkdir(parents=True,exist_ok=False);n=CurrentNativeIndex(IMAGE,IMAGE_SHA);functions={}
    for rva in [0x97DD30,0xA4890]:
        target=a.out/f'{rva:08X}.asm';n.dump(rva,target);functions[f'{rva:08X}']=base.ref(target)
    raw=n.image[0x1AAFF28:0x1AAFF2E];inst=next(n.md.disasm(raw,BASE+0x1AAFF28));iat=inst.address-BASE+inst.size+inst.operands[0].mem.disp
    data=n.image;pe=struct.unpack_from('<I',data,0x3c)[0];directory=struct.unpack_from('<I',data,pe+24+112+8)[0];match=None
    for off in range(directory,directory+20*200,20):
        orig,stamp,chain,name,first=struct.unpack_from('<5I',data,off)
        if not(orig or name or first):break
        dll=data[name:data.index(0,name)].decode()
        for index in range(20000):
            v=struct.unpack_from('<Q',data,orig+index*8)[0]
            if not v:break
            if first+index*8==iat:match=dict(dll=dll,name=data[v+2:data.index(0,v+2)].decode(),IAT_RVA=f'{iat:08X}',name_RVA=f'{v:08X}')
    assert match and match['name']=='powf'
    literal=n.image[0x218E6E0:0x218E6E4];assert literal.hex()=='00000040'
    base.save(a.out/'report.json',dict(item=2216698406,image=base.ref(IMAGE),functions=functions,
        actual_extern=dict(registration='97DD7B extern1/0x200 bytes ->527990',writer='97DDD1 ->A4890',
            float8='A48F8 scope+20 = function arg2/xmm1',float7='A48AB/A4907/A491B scope+1C = powf(2,arg2)',
            float9='A490F/A4920/A4935 scope+24 = powf(2,arg3)',float10='A493C/A4955 scope+28 = float9/float7'),
        pow_import=match,pow_thunk_bytes=raw.hex(),base2_literal=dict(RVA='0218E6E0',raw=literal.hex()),
        MC_transport='Frame1:7 is actual host linear exposure; Frame1:8 is its base2 exponent. Unit exposure therefore has exponent0.',
        source_only=True,formulas_evaluated=False,shader_compiled=False,Java_compiled=False,VM_run=False,GL_run=False,MC_run=False,
        runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(source_only=True,Frame1_8='base2 exponent paired with linear Frame1_7'))

if __name__=='__main__':main()
