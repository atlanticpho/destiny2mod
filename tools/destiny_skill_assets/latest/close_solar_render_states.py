"""Decode current immutable render-state tables and their original constructors.

Only source parsing is performed. No device/state is created and no native,
shader, expression, effect, or Minecraft execution is performed.
"""
import argparse
import json
import re
import struct
from pathlib import Path
from close_solar_grenade_work_clocks import CurrentNativeIndex, BASE, pin


def depth_combinations(source):
    lines = source.splitlines()
    result = {}
    for index, line in enumerate(lines):
        if 'call 0x140d75d00' not in line:
            continue
        window = '\n'.join(lines[max(0,index-10):index])
        slots = re.findall(r'lea r9, \[rbx \+ (0x[0-9a-f]+)\]', window)
        if not slots:
            raise ValueError('Original depth table output slot is not explicit')
        slot = (int(slots[-1],16)-0x11E0)//8
        depths = re.findall(r'mov edx, (0x[0-9a-f]+|\d+)', window)
        if depths:
            depth = int(depths[-1],0)
        elif 'xor edx, edx' in window:
            depth = 0
        else:
            raise ValueError('Original depth index not explicit')
        if 'xor r8d, r8d' in window:
            stencil = 0
        elif 'mov r8d, edx' in window:
            stencil = depth
        else:
            offset = re.findall(r'lea r8d, \[rdx ([+-]) (0x[0-9a-f]+|\d+)\]', window)
            if not offset:
                raise ValueError('Original stencil index not explicit')
            sign, value = offset[-1]
            stencil = depth + (1 if sign=='+' else -1)*int(value,0)
        record = dict(depth=depth, stencil=stencil)
        if slot in result and result[slot]['source_indices'] != record:
            raise ValueError('Inconsistent source constructor branch')
        result.setdefault(slot,dict(source_indices=record,source_call_sites=[]))['source_call_sites'].append(line)
    if set(result) != set(range(88)):
        raise ValueError('Current88 source depth/stencil slots were not fully decoded')
    return result


def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out',type=Path,required=True)
    args=ap.parse_args()
    if args.out.exists():raise FileExistsError('Fresh static source evidence required')
    args.out.mkdir(parents=True)
    n=CurrentNativeIndex()
    functions=[]
    for rva in (0x499F90,0xD75A10,0xD75D00,0xD75890,0x52D190,
                0x18D40B0,0x18D4380,0x18D4AC0,0x18D4330,0x7C2E10,0x7BDD80):
        p=args.out/f'{rva:08X}.asm';n.dump(rva,p);functions.append(pin(p))
    exact=[]
    for rva,expected in {
        0xD75A38:'imul rbx, rax, 0x84',
        0xD75A63:'mov dword ptr [rsp + 0x24], 1',
        0xD75C61:'call qword ptr [rax + 0xa0]',
        0x49A04B:'cmp esi, 0x5a',
        0xD75DE7:'call qword ptr [rax + 0xa8]',
        0xD75E37:'call qword ptr [r9 + 0xa8]',
        0xD75905:'mov dword ptr [rsp + 0x40], 0',
        0xD75928:'call qword ptr [rax + 0xb0]',
        0x7C2E20:'mov dword ptr [rdx + 0x4738], 0x81818181',
        0x7C2E32:'mov dword ptr [rax + 0x473c], 0',
        0x7BDDC8:'mov dword ptr [rax + 0x473c], esi',
    }.items():
        ins=next(n.md.disasm(n.image[rva:rva+16],BASE+rva))
        actual=ins.mnemonic+' '+ins.op_str
        if actual!=expected:raise ValueError(f'Changed original instruction {rva:X}: {actual}')
        exact.append(dict(rva=f'{rva:08X}',instruction=actual,bytes=ins.bytes.hex()))
    tables={}
    for name,rva,stride,count in (
        ('blend',0x227E070,132,90),('depth',0x2280EE0,16,14),
        ('reverse_depth',0x2280FC0,16,14),('stencil',0x22810A0,44,49),
        ('raster',0x2281910,44,9),('depth_bias',0x2281AA0,16,9)):
        data=n.image[rva:rva+stride*count]
        p=args.out/(name+'.bin');p.write_bytes(data)
        rows=[list(struct.unpack_from('<'+'I'*(stride//4),data,stride*i)) for i in range(count)]
        assert [x[0] for x in rows]==list(range(count))
        tables[name]=dict(rva=f'{rva:08X}',stride=stride,count=count,source=pin(p),u32_rows=rows)
    fields=('blend_enabled','source_blend','destination_blend','blend_operation',
            'source_alpha_blend','destination_alpha_blend','alpha_blend_operation','write_mask')
    blend=[]
    for values in tables['blend']['u32_rows']:
        targets=[dict(zip(fields,values[1+i*8:1+(i+1)*8])) for i in range(4)]
        # D75C4E/55/59/5D explicitly clear only the write-mask bytes of slots4..7.
        blend.append(dict(index=values[0],alpha_to_coverage=False,independent_blend=True,
            targets=targets+[dict(targets[3],write_mask=0) for _ in range(4)]))
    combinations=depth_combinations((args.out/'00499F90.asm').read_text())
    for slot,record in combinations.items():
        depth=record['source_indices']['depth'];stencil=record['source_indices']['stencil']
        d=tables['depth']['u32_rows'][depth];rev=tables['reverse_depth']['u32_rows'][depth]
        s=tables['stencil']['u32_rows'][stencil]
        record['descriptor']=dict(depth_enabled=d[1],depth_write_mask=d[2],depth_function=d[3],
            reverse_depth_function=rev[3],stencil_enabled=s[1],stencil_read_mask=s[2]&255,
            stencil_write_mask=(s[2]>>8)&255,
            front=dict(function=s[3],pass_op=s[4],fail_op=s[5],depth_fail_op=s[6]),
            back=dict(function=s[7],pass_op=s[8],fail_op=s[9],depth_fail_op=s[10]))
    raster=[]
    for b in tables['depth_bias']['u32_rows']:
        for r in tables['raster']['u32_rows']:
            desc=dict(zip(('fill_mode','cull_mode','front_counter_clockwise','depth_bias',
                'depth_bias_clamp_bits','slope_scaled_depth_bias_bits','depth_clip_enabled',
                'scissor_enabled','multisample_enabled','antialiased_line_enabled'),r[1:]))
            desc.update(depth_bias=struct.unpack('<i',struct.pack('<I',b[1]))[0],
                slope_scaled_depth_bias_bits=b[2],depth_bias_clamp_bits=b[3],multisample_enabled=0)
            raster.append(dict(raster_index=r[0],depth_bias_index=b[0],descriptor=desc))
    report=dict(schema=1,source_image_sha256=n.sha256,tool=pin(__file__),functions=functions,
        exact_instructions=exact,tables=tables,blend_states=blend,depth_stencil_states=combinations,
        raster_states=raster,
        source_selection='Per byte: context4738 default, material30 when high bit selected, context473C when high bit selected; final index&127',
        screen_pass=dict(default_word='81818181',source_initializer='7C2E10',
            material_word='00000000',override_before_draw='00000000 from7BDD80, restored after optional copy',
            selected_indices=dict(blend=1,depth_stencil=1,rasterizer=1,depth_bias=1),
            blend=blend[1],depth_stencil=combinations[1],
            raster=next(x for x in raster if x['raster_index']==1 and x['depth_bias_index']==1)),
        source_only=True,source_tables_closed=True,render_pass_attachment_graph_closed=False,
        complete_skill_source_closed=False,whole_skill_test_allowed=False,device_created=False,
        shader_compiled=False,VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False)
    p=args.out/'report.json';p.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(report=pin(p),blend_count=len(blend),depth_stencil_count=len(combinations),
        raster_combinations=len(raster),whole_skill_test_allowed=False)))


if __name__=='__main__':main()
