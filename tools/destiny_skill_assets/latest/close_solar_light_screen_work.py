"""Decode owned light/screen callback inputs without evaluating or rendering them."""
import argparse
import json
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, ROOT, BASE, pin
from trace_player import array


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--owned',type=Path,required=True)
    p.add_argument('--queue',type=Path,required=True);p.add_argument('--out',type=Path,required=True)
    a=p.parse_args();a.out.mkdir(parents=True,exist_ok=False)
    owned=json.loads(a.owned.read_text(encoding='utf8'));queue=json.loads(a.queue.read_text(encoding='utf8'))
    definitions={x['tag']:x for x in queue['definitions']};rows=[];java={23:[],33:[]}
    for seq in owned['expanded']:
        if seq['role']!='sequence':continue
        source=Path(seq['source']['path']);blob=source.read_bytes()
        if pin(source)['sha256']!=seq['source']['sha256']:raise ValueError('Original sequence changed')
        for work in seq['works']:
            kind=work['kind']
            if kind not in java:continue
            at=work['offset'];size=256 if kind==23 else 304;record=blob[at:at+size]
            tag=f'{struct.unpack_from("<I",record,0x28 if kind==23 else 0x24)[0]:08X}'
            resource=definitions[tag];raw=Path(resource['source']['path']).read_bytes()
            route=record[0x24]if kind==23 else struct.unpack_from('<I',record,0x28)[0]
            expressions=[]
            for rel in ([0x30,0x78,0xC0]if kind==23 else [0x58,0xA0,0xE8]):
                code=bytes(blob[x]for x in array(blob,at+rel,1))
                constant=[blob[x:x+16]for x in array(blob,at+rel+16,16)]
                references=array(blob,at+rel+48,4)
                if code!=bytes.fromhex('42004c00')or constant!=[struct.pack('<4I',*[0x3F800000]*4)]or references:
                    raise ValueError('Additional original light/screen parameter behavior requires translation')
                expressions.append(dict(relative_offset=rel,bytecode=code.hex(),constant_bits=constant[0].hex(),bound_references=[]))
            if kind==33 and any(record[x:x+4]!=bytes(4)for x in (0x98,0xE0)):
                raise ValueError('Additional original light fade time')
            row=dict(sequence=seq['tag'],sequence_source=pin(source),work=work,record=record.hex(),resource=tag,
                resource_source=resource['source'],route=route,constant_expressions=expressions)
            rows.append(row)
            args='0x%s,%d,%d,0x%s,'%(seq['tag'],work['index'],at,tag)
            if kind==23:args+=str(route)+',"'+raw.hex()+'"'
            else:args+='bytes("%s"),bytes("%s")'%(record.hex(),raw.hex())
            java[kind].append('        new NativeSolarWork%d.Definition(%s)'%(kind,args))
    generated=[]
    for kind,constructors in java.items():
        path=ROOT/f'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarWork{kind}Sources.java'
        path.write_text('package com.atlanticpho.destiny2mod.client.render;\n\nimport java.util.List;\nimport java.util.HexFormat;\n\n'
            '/** Complete original owned work records; statically converted, not registered. */\n'
            f'final class NativeSolarWork{kind}Sources {{\n    private NativeSolarWork{kind}Sources() {{}}\n'
            +('' if kind==23 else '    private static byte[] bytes(String hex) { return HexFormat.of().parseHex(hex); }\n')+
            f'    static final List<NativeSolarWork{kind}.Definition> ALL = List.of(\n'+',\n'.join(constructors)+');\n'
            f'    static NativeSolarWork{kind}.Definition require(int sequence,int work) {{\n'
            '        for(var row:ALL)if(row.sequence()==sequence&&row.workIndex()==work)return row;\n'
            '        throw new IllegalArgumentException("Unknown original light/screen work");\n'
            '    }\n}\n',encoding='utf8');generated.append(pin(path))
    n=CurrentNativeIndex();native=[]
    for rva in [0x76D550,0x769C50,0x76E860,0x772D70,0x76DD80,0x190F540,0x190FEF0,0x1910000,0x1910060,
                0x190FA90,0x190FAF0,0x190FCC0,0x19106C0,0x1910760,0x75B830,0xB63C30,0x18CECC0,
                0x190F7B0,0x1910190,0x1910420,0x1646F80,0x10EC450]:
        path=a.out/f'{rva:08X}.asm';n.dump(rva,path);native.append(pin(path))
    leaves=[]
    for start,end in [(0x541E0,0x541EF),(0xD69F10,0xD69F39),(0x45D190,0x45D197),(0x39890,0x3989F),(0x398A0,0x398AF),
                      (0x396E0,0x396F1),(0x39740,0x39751),(0x39820,0x3982F),(0x141B750,0x141B76A)]:
        instructions=list(n.md.disasm(n.image[start:end],BASE+start))
        if instructions[-1].address+instructions[-1].size!=BASE+end:raise ValueError('Native leaf bounds differ')
        path=a.out/f'{start:08X}_bounded.asm';path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}'for i in instructions)+'\n')
        leaves.append(pin(path))
    view_constants=[]
    for rva,bits in [(0x216DE90,[0xffffffff]*3+[0]),(0x21DE490,[0,0,0,0xffffffff]),
                     (0x21DE2C0,[0xffffffff]*3+[0]),(0x21D61F0,[0x3f000000]*4),
                     (0x218E6D0,[0xffffffff]*4)]:
        raw=n.image[rva:rva+16]
        if raw!=struct.pack('<4I',*bits):raise ValueError('Original light-view constant changed')
        view_constants.append(dict(rva=f'{rva:08X}',bits=bits,raw=raw.hex()))
    result=dict(item=2216698406,tool=pin(__file__),owned_inventory=pin(a.owned),queue=pin(a.queue),works=rows,
        counts={str(k):len(v)for k,v in java.items()},generated=generated,native=native,bounded_leaves=leaves,
        callback_sources=[pin(ROOT/f'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarWork{k}.java')for k in java],
        view_source=pin(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarLightView.java'),
        view_constants=view_constants,original_view_consumer_converted=True,
        original_constant_expressions_preserved=True,actual_backend_assembly_closed=False,
        remaining=['actual owner384/382 lifetime adapters','screen global compositor records and resource pool',
                   'light type17/visibility actual backend','actual10EC450 view routes and141B750 camera adapter',
                   'light complete scope/scene resolve'],
        source_only=True,formulas_evaluated=False,whole_skill_test_allowed=False,complete_skill=False,
        compiled=False,VM_run=False,GL_run=False,MC_run=False,registered=False)
    (a.out/'report.json').write_text(json.dumps(result,ensure_ascii=False,indent=2)+'\n',encoding='utf8')
    print(dict(works=result['counts'],source_only=True,backend_assembly_closed=False))


if __name__=='__main__':main()
