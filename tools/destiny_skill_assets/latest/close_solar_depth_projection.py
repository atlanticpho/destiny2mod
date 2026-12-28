"""Freeze original depth projection and the named CRT import, without execution."""
import argparse,json,struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex,BASE,ROOT,pin
from capstone import x86 as cx


def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',required=True,type=Path)
    args=ap.parse_args()
    if args.out.exists():raise FileExistsError('Fresh evidence required')
    args.out.mkdir(parents=True);n=CurrentNativeIndex();functions=[]
    for rva in (0x18E8380,0x18E84A0,0x18E7730,0x18E7980,0xF6B570):
        p=args.out/f'{rva:08X}.asm';n.dump(rva,p);functions.append(pin(p))
    call=next(n.md.disasm(n.image[0x18E83CC:0x18E83DC],BASE+0x18E83CC))
    assert call.mnemonic=='call' and call.operands[0].imm==BASE+0x1AAFF34
    jump=next(n.md.disasm(n.image[0x1AAFF34:0x1AAFF44],BASE+0x1AAFF34))
    assert jump.mnemonic=='jmp' and jump.operands[0].mem.base==cx.X86_REG_RIP
    target=jump.address+jump.size+jump.operands[0].mem.disp-BASE
    assert target==0x4B0481C
    pe=struct.unpack_from('<I',n.image,0x3c)[0]
    at,size=struct.unpack_from('<II',n.image,pe+24+112+8);imports=[]
    for descriptor in range(at,at+size,20):
        ilt,stamp,chain,name,iat=struct.unpack_from('<5I',n.image,descriptor)
        if not any((ilt,stamp,chain,name,iat)):break
        index=(target-iat)//8
        if target<iat or target>=iat+8000 or (target-iat)%8:continue
        for ordinal in range(index+1):
            pointer=struct.unpack_from('<Q',n.image,ilt+ordinal*8)[0]
            if pointer==0:break
            if ordinal!=index:continue
            if pointer>>63:raise ValueError('Unexpected ordinal-only projection import')
            dll=n.image[name:name+150].split(b'\0')[0].decode()
            function=n.image[pointer+2:pointer+80].split(b'\0')[0].decode()
            imports.append(dict(descriptor_RVA=f'{descriptor:08X}',ILT_RVA=f'{ilt:08X}',
                IAT_RVA=f'{target:08X}',name_RVA=f'{pointer:08X}',dll=dll,function=function))
    assert len(imports)==1 and imports[0]['function']=='tanf'
    exact=[]
    for rva,expected in {
        0x18E8394:'movss xmm0, dword ptr [rdx + 0x12c]',
        0x18E83D1:'cmp byte ptr [rbx + 0x663], 0',
        0x18E83DD:'movss xmm3, dword ptr [rbx + 0x114]',
        0x18E83E5:'movss xmm1, dword ptr [rbx + 0x110]',
        0x18E83EF:'movss xmm3, dword ptr [rbx + 0x110]',
        0x18E83F7:'movss xmm1, dword ptr [rbx + 0x114]',
        0x18E8432:'subss xmm0, xmm1',0x18E8436:'mulss xmm1, xmm3',
        0x18E8440:'divss xmm7, xmm3',0x18E8444:'divss xmm0, xmm1',
        0x18E8448:'divss xmm2, xmm4',0x18E8464:'movups xmmword ptr [rdi], xmm3',
        0xF6B800:'movups xmmword ptr [r13 + 0x50], xmm0',
        0xF6B854:'movups xmmword ptr [r13 + 0x70], xmm2',
        0xF6B95E:'add r8d, 0xf',0xF6B962:'add edx, 0xf',
        0xF6B965:'shr r8d, 4',0xF6B969:'shr edx, 4',
    }.items():
        ins=next(n.md.disasm(n.image[rva:rva+16],BASE+rva));actual=ins.mnemonic+' '+ins.op_str
        if actual!=expected:raise ValueError(f'Original source changed {rva:X}: {actual}')
        exact.append(dict(RVA=f'{rva:08X}',instruction=actual,bytes=ins.bytes.hex()))
    constants={}
    for rva in (0x218C2E8,0x218B580,0x219FC04):
        constants[f'{rva:08X}']=dict(bits=f'{struct.unpack_from("<I",n.image,rva)[0]:08X}',
            float32=struct.unpack_from('<f',n.image,rva)[0])
    report=dict(source_image_sha256=n.sha256,tool=pin(__file__),functions=functions,
        exact_instructions=exact,immutable_constants=constants,
        original_import=imports[0],original_import_jump=dict(RVA='01AAFF34',bytes=jump.bytes.hex()),
        equations=dict(first='view663 ?view114:view110',second='view663 ?view110:view114',
            tangent='original CRT tanf(float32(view12C*0.5))',
            zero_rule='Only either sign of exact zero becomes float32 bits38D1B717; NaN and negative values are not clamped',
            row=['1/first','(first-second)/(second*first)','1/tangent','sourceSetting3A75858==0 ?1:0'],
            float_order='Each original add/mul/div is float32; no double intermediate or algebraic reciprocal rewrite'),
        dimensions=dict(source='18E84A0 chooses supplied texture renderID or original dimension table2 on original ID0',
            row=['float(u16 width)','float(u16 height)','1/max(width,epsilon)','1/max(height,epsilon)'],
            original_compute_extent=[0,0,'width','height'],dispatch=['(u16 width+15)>>4','(u16 height+15)>>4',1]),
        unregistered_Java=pin(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarDepthInputs.java'),
        explicit_bridge_inputs=['camera fields110/114/12C/663','source setting3A75858','original float tangent implementation','actual u16 texture dimensions'],
        source_setting_zero_was_not_inferred_from_partial_snapshot=True,
        source_only=True,formula_executed=False,native_import_executed=False,compiled=False,
        MC_run=False,GL_run=False,whole_skill_test_allowed=False)
    path=args.out/'report.json';path.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8');print(json.dumps(pin(path)))


if __name__=='__main__':main()
