"""Decode owned B7BD works and their original B789 message producer, source only."""
import argparse
import json
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, ROOT, BASE, pin
from current_native_schema_index import CurrentSchemaIndex


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--recursive-report',type=Path,required=True)
    ap.add_argument('--out',type=Path,required=True)
    args=ap.parse_args()
    args.out.mkdir(parents=True,exist_ok=False)
    n=CurrentNativeIndex(); schemas=CurrentSchemaIndex(n)
    graph=json.loads(args.recursive_report.read_text(encoding='utf8'))
    rows=[]
    for owner in graph['expanded']:
        for work in owner.get('works',[]):
            if work['kind']!=75:continue
            source=Path(owner['source']['path']);source_pin=pin(source)
            if source_pin['sha256']!=owner['source']['sha256']:raise ValueError('Source changed')
            data=source.read_bytes();at=work['offset']
            if struct.unpack_from('<I',data,at-4)[0]!=0x8080b7bd:raise ValueError('Source schema changed')
            rows.append(dict(owner=owner['tag'],source=source_pin,work=work,
                selector20=data[at+0x20],event_hash24=f'{struct.unpack_from("<I",data,at+0x24)[0]:08X}',
                source_record=data[at:at+40].hex(),resource_references_in_record=[]))
    native=[]
    for rva in (0x828f20,0x18486a0,0x16124c0,0x10f12a0,0x1453920,
                0x3ba780,0x144d710,0x144d550,0x144d900,0x1454740,0x1452cb0,0x144c950):
        path=args.out/f'{rva:08X}.asm';n.dump(rva,path);native.append(pin(path))
    leaves=[]
    for start,end in ((0xeda6f0,0xeda6fd),(0x6d1600,0x6d162c)):
        code=list(n.md.disasm(n.image[start:end],BASE+start))
        if code[-1].address+code[-1].size!=BASE+end or code[-1].mnemonic not in ('ret','jmp'):
            raise ValueError('Leaf boundary differs')
        path=args.out/f'{start:08X}_bounded.asm'
        path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in code)+'\n')
        leaves.append(pin(path))
    exact=[]
    for rva,expected in {
        0x8291fe:'mov ecx, 0x4b',0x829203:'lea rax, [rip + 0x101f496]',
        0x829214:'lea rax, [rip + 0x8c7c05]',0x829248:'call 0x1410f0340',
        0x18486d6:'call 0x140eda6f0',0x18486e5:'call 0x1410f12a0',
        0x1848723:'mov ecx, dword ptr [rax + 0x78]',
        0x184872f:'mov rax, qword ptr [rip + 0x124735a]',
        0x1848795:'mov ecx, dword ptr [rsi + 0x24]',
        0x184879d:'mov dword ptr [rax], ecx',
        0x18487ba:'mov qword ptr [rbx + 4], rcx',
        0x18487d6:'mov qword ptr [rbx + 0xc], rax',
        0x18487e6:'movups xmmword ptr [rbx + 0x20], xmm0',
        0x18487ee:'call 0x14144d900',
        0x144d917:'or word ptr [rdx + rax + 4], 1',
        0x144ca39:'call 0x1406d1600',
    }.items():
        ins=next(n.md.disasm(n.image[rva:rva+15],BASE+rva,count=1));actual=ins.mnemonic+' '+ins.op_str
        if actual!=expected:raise ValueError((hex(rva),actual,expected))
        exact.append(dict(rva=f'{rva:08X}',instruction=actual,bytes=ins.bytes.hex()))
    pointer=struct.unpack_from('<Q',n.image,0x2a8fa90)[0]
    identity=struct.unpack_from('<QII',n.image,0x238c880)
    schema=schemas.schema('8080B789')
    if pointer!=BASE+0x3ecde70 or identity!=(pointer,0x7a13dc0f,0) or schema['declared_value_size']!=48:
        raise ValueError('Original typed message identity differs')
    report=dict(schema=1,skill=2216698406,source_only=True,tool=pin(__file__),image=pin(n.path),
        recursive_source=pin(args.recursive_report),owned_works=rows,native=native,bounded_leaves=leaves,
        exact_instructions=exact,message_type=schema,
        type_identity=dict(pointer_slot='02A8FA90',descriptor='03ECDE70',immutable_identity='0238C880',
            runtime_descriptor_zero_is_not_type_id=True),
        registry=dict(kind=75,start08='018486A0',seek38='010F0E20',
            duration00=None,end10=None,stop18=None,tick30=None,visibility48=None),
        owned_selector='All current rowsFF:10F12A0 resolves sequenceB0 weak ref; valid uses it, missing usessequence2C.',
        producer='18486A0 obtains16124C0 local player, requires local record78 recipient,3BA780 allocates B789 using144D710(owner); writes hash0,ownerWeak4,actorWeakC,actorPosition20. Missing local player/recipient or failed allocation returns without message.',
        queue='144D900 marks message header flag1 in pool3233680; it does not synchronously execute a receiver. Later1454740/1452CB0 routes typed messages via144C950 ->6D1600 ->actual recipient component callback.',
        Java=pin(ROOT/'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarLocalEvent.java'),
        remaining=['Actual local-player recipient component and B789 receiver semantics',
            'Bind original actor weakrefs/position, typed allocation and queued publication in complete skill',
            'Any downstream source resources exposed by the actual receiver remain open'],
        formulas_executed=False,compiled=False,VM_run=False,GL_run=False,MC_run=False,
        registered=False,whole_skill_complete=False,whole_skill_test_allowed=False)
    dest=args.out/'report.json';dest.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print(json.dumps(pin(dest)))


if __name__=='__main__':main()
