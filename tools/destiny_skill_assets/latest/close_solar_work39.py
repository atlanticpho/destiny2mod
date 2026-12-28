"""Freeze Work39's actual type24 consumers and literal geometry, source only.

No converted formula, original callback, shader, JVM, VM or game is executed.
This receipt keeps unresolved row placement/visibility separate from the
fully decoded owned resources and original data-transfer methods.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import shutil
import struct
from pathlib import Path

from close_solar_grenade_work_clocks import CurrentNativeIndex, ROOT, BASE, pin
from source_object_channels import decode
from trace_player import array

EV = _project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--out', type=Path, required=True)
    args = parser.parse_args()
    if args.out.exists():
        raise FileExistsError('Fresh source receipt required')
    args.out.mkdir(parents=True)
    sources = {}
    for tag, original in {
        '80C357D6': EV/'solar_grenade_ff_package_sources_run1/raw/80C357D6.bin',
        '80A5AD20': _project_path(Path('E:/A2/solar_grenade_recursive_owned_20261013_run1/raw/80A5AD20.bin')),
    }.items():
        copied = args.out/f'{tag}.bin'
        shutil.copyfile(original, copied)
        sources[tag] = dict(original=pin(original), snapshot=pin(copied))
    b = (args.out/'80C357D6.bin').read_bytes()
    resource = (args.out/'80A5AD20.bin').read_bytes()
    work = 19776
    assert struct.unpack_from('<I', b, work-4)[0] == 0x80806a48
    assert b[work+28] == 39 and struct.unpack_from('<I', b, work+36)[0] == 0x80a5ad20
    assert struct.unpack_from('<4f', b, work+48) == (0, 0, 0, 0)
    assert struct.unpack_from('<f', b, work+0x80)[0] == 0
    assert struct.unpack_from('<f', b, work+0xc8)[0] == 0
    expressions = []
    for relative in (0x40, 0x88, 0xd0):
        offset = work+relative
        code = bytes(b[p] for p in array(b, offset, 1))
        constants = [list(struct.unpack_from('<4f', b, p)) for p in array(b, offset+16, 16)]
        refs = [struct.unpack_from('<I', b, p)[0] for p in array(b, offset+48, 4)]
        assert code.hex() == '42004c00' and constants == [[1, 1, 1, 1]] and not refs
        expressions.append(dict(offset=offset, relative=f'{relative:X}',
            bytecode=code.hex(), constants=constants, bound_references=refs,
            AST=decode(code, constants, ['reserved_seed']), formula_evaluated=False))
    assert len(resource) == 116 and struct.unpack_from('<Q', resource)[0] == 116
    rows = array(resource, 0x20, 12)
    elements = [dict(offset=p, material=f'{struct.unpack_from("<I",resource,p)[0]:08X}',
        parameters=f'{struct.unpack_from("<I",resource,p+4)[0]:08X}',
        flags=struct.unpack_from('<I',resource,p+8)[0]) for p in rows]
    assert [(e['material'],e['parameters'],e['flags']) for e in elements] == [
        ('80A5AD1D','80C3A160',1),('80A5AD1E','80C3A161',1),('80A5AD1F','80C3A162',1)]
    n = CurrentNativeIndex()
    native = []
    for rva in (0x507e0, 0x18f9d40, 0x18fa1d0, 0x18fa300, 0x18fa570,
                0x18fa5a0, 0x18fa790, 0x18fa840, 0x18fab00, 0xf6d340,
                0x1ee400, 0x1ef710, 0x1f0080, 0x1f05d0, 0x1f0cb0,
                0x1ee5d0, 0x18ef7f0, 0x18efba0, 0x1646f80,
                0x10ed660, 0x10ef890, 0x1efcf0, 0x1fe250, 0x1fee80, 0x1fe530,
                0x1ff2d0, 0x1ff8c0, 0x1ffb10, 0x1fd690, 0x1fd5f0,
                0x1fe7b0, 0x1fea80, 0x1ed650, 0x18eff60,
                0x2d5d70, 0x2d5e00, 0x2d5490):
        path = args.out/f'{rva:08X}.asm'
        n.dump(rva, path)
        native.append(pin(path))
    for begin, end in ((0x1ff4d0,0x1ff525),(0x10d39f0,0x10d3a00)):
        instructions = list(n.md.disasm(n.image[begin:end],BASE+begin))
        assert instructions[-1].mnemonic == 'ret'
        assert instructions[-1].address+instructions[-1].size == BASE+end
        path = args.out/f'{begin:08X}_bounded_leaf.asm'
        path.write_text('\n'.join(f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in instructions)+'\n')
        native.append(pin(path))
    checks = []
    for rva, expected in {
        0x18fa24f:'mov dword ptr [rsp + 0x28], 0x18',
        0x18fa26a:'call 0x140f6d340',
        0x1ef947:'call 0x1401f0080',
        0x1f0486:'mov eax, dword ptr [rdi + 0x50]',
        0x1f0492:'mov dword ptr [rsi + 0x48], eax',
        0x1f0495:'movzx eax, byte ptr [rdi + 0x58]',
        0x1f0499:'mov byte ptr [rsi + 0x54], al',
        0x1f04b1:'lea rcx, [r13 + 0x80]',
        0x1f04be:'call 0x141646f80',
        0x1f0509:'lea r8, [r13 + 0x40]',
        0x1f0517:'call 0x1410ed660',
        0x1f0535:'mulss xmm7, dword ptr [rax]',
        0x1f0541:'movss dword ptr [rsi + 0x4c], xmm7',
        0x1ee72f:'mov eax, dword ptr [rbx + 0x18]',
        0x1ee736:'call 0x1418ef7f0',
        0x1eee2e:'lea r9d, [rcx + 7]',
        0x18ef9af:'lea r9d, [rcx + 6]',
        0x18ef9f8:'movss dword ptr [rax + 0x54], xmm6',
        0x1ef3d4:'call 0x1418efba0',
        0x18efc8a:'movsd xmm2, qword ptr [rax]',
        0x18efc96:'movups xmmword ptr [rdx + 0x60], xmm2',
        0x18efea7:'mov rcx, qword ptr [rbx + 0x4728]',
        0x18efeb4:'lea edx, [r9 + 3]',
        0x18efeb8:'call 0x1418d3610',
        0x1efe91:'call 0x140ac4d90',
        0x1efec6:'call 0x140ac4940',
        0x1fe491:'call 0x140ac4d90',
        0x1fe4c6:'call 0x140ac4940',
    }.items():
        ins = next(n.md.disasm(n.image[rva:rva+15], BASE+rva))
        actual = ins.mnemonic+' '+ins.op_str
        assert actual == expected, f'{rva:X}: {actual}'
        checks.append(dict(rva=f'{rva:08X}', instruction=actual, bytes=ins.bytes.hex()))

    imports = []
    pe = struct.unpack_from('<I',n.image,0x3c)[0]
    import_at, import_size = struct.unpack_from('<II',n.image,pe+24+112+8)
    for jump_rva, expected_name in ((0x1aaff34,'tanf'),(0x1aaff8e,'acosf'),
                                    (0x1aaff28,'powf'),(0x1aafefe,'atan2f'),
                                    (0x1aaff9a,'cosf'),(0x1aaffac,'sinf'),(0x1aaffb8,'sqrtf')):
        jump = next(n.md.disasm(n.image[jump_rva:jump_rva+15],BASE+jump_rva))
        assert jump.mnemonic == 'jmp'
        target = jump.address+jump.size+jump.operands[0].mem.disp-BASE
        found = []
        for descriptor in range(import_at,import_at+import_size,20):
            ilt,stamp,chain,name,iat = struct.unpack_from('<5I',n.image,descriptor)
            if not any((ilt,stamp,chain,name,iat)): break
            if target < iat or target >= iat+8000 or (target-iat)%8: continue
            for index in range((target-iat)//8+1):
                pointer = struct.unpack_from('<Q',n.image,ilt+index*8)[0]
                if pointer == 0: break
                if index != (target-iat)//8: continue
                assert pointer>>63 == 0
                function = n.image[pointer+2:pointer+100].split(b'\0')[0].decode()
                found.append(dict(jump_RVA=f'{jump_rva:08X}',IAT_RVA=f'{target:08X}',
                    function=function,dll=n.image[name:name+150].split(b'\0')[0].decode()))
        assert len(found) == 1 and found[0]['function'] == expected_name
        imports.extend(found)
    placement_constants = {}
    for name, rva, bits in [('range_epsilon',0x218e8e8,0x3c23d70a),
            ('projection_epsilon',0x219fc04,0x38d1b717),('degrees',0x21de1f0,0x3c8efa35),
            ('rotation_offset',0x218e6e0,0x40000000),('rotation_multiplier',0x219fbc0,0x3dcccccd),
            ('luminance_weight',0x227cb40,0x3eaaaaab),('tau',0x21b1178,0x40c90fdb),
            ('depth_bounds_bias',0x218c2e0,0x3a83126f),
            ('query_half_angle',0x227cae0,0x3e490fdb),('query_step',0x21b1358,0x3ec90fdb),
            ('pi',0x219fc68,0x40490fdb),('query_scale_z',0x227cb10,0xc2200000),
            ('visibility_lower',0x224913c,0xbc23d70a),('visibility_upper',0x227cae4,0x3f8147ae),
            ('visibility_step',0x21a5190,0x3da3d70a),('visibility_sample_threshold',0x297a118,0x3f266666)]:
        assert struct.unpack_from('<I',n.image,rva)[0] == bits
        placement_constants[name] = dict(rva=f'{rva:08X}',bits=f'{bits:08X}',
            value=struct.unpack_from('<f',n.image,rva)[0])

    literals = {}
    for name, rva in dict(uv11=0x2245720,uv01=0x2194110,uv10=0x2194420,
                         left_top=0x227cb00,right_top=0x227caf0,
                         right_bottom=0x227cb20,left_bottom=0x227cb30,
                         center_top=0x227b3c0,center_bottom=0x227c3e0).items():
        literals[name] = dict(rva=f'{rva:08X}', bits=[f'{x:08X}' for x in struct.unpack_from('<4I',n.image,rva)],
                             value=list(struct.unpack_from('<4f',n.image,rva)))
    def vertex(position, uv):
        # Literal lane selection proved by source MOVSS stack stores, not execution.
        return literals[position]['value'][:2]+([0.0,0.0] if uv=='zero' else literals[uv]['value'][:2])
    layouts = dict(normal=[('left_top','uv11'),('right_top','uv01'),('right_bottom','zero'),
                          ('right_bottom','zero'),('left_bottom','uv10'),('left_top','uv11')],
        alternate=[('center_top','uv11'),('center_bottom','uv10'),('left_bottom','zero'),
                   ('left_bottom','zero'),('left_top','uv01'),('center_top','uv11'),
                   ('center_bottom','uv10'),('center_top','uv11'),('right_bottom','zero'),
                   ('right_top','uv01'),('right_bottom','zero'),('center_top','uv11')])
    geometry = {}
    for name, layout in layouts.items():
        vertices = [vertex(*pair) for pair in layout]
        path = args.out/f'{name}_float4_vertices.bin'
        path.write_bytes(b''.join(struct.pack('<4f',*row) for row in vertices))
        index_path = args.out/f'{name}_u16_indices.bin'
        index_path.write_bytes(struct.pack('<'+'H'*len(vertices),*range(len(vertices))))
        geometry[name] = dict(literal_layout=layout,vertices=vertices,
            vertex_buffer=pin(path),index_buffer=pin(index_path),stride=16,
            index_count=len(vertices),source_topology=3,
            native_global_buffers=['03A8A00C','03A8A010'] if name=='normal' else ['03A8A014','03A8A018'])
    original_vector_initializers = []
    for begin,end,global_rva,literal_rva,pointer_rva,bits in (
            (0x39670,0x3967f,0x302f920,0x21a0550,0x2161e68,0x38d1b717),
            (0x397e0,0x397ef,0x302f980,0x21de1d0,0x2161e98,0xbf800000)):
        code=list(n.md.disasm(n.image[begin:end],BASE+begin))
        assert code[-1].mnemonic=='ret' and code[-1].address+code[-1].size==BASE+end
        assert code[0].address+code[0].size+code[0].operands[1].mem.disp==BASE+literal_rva
        assert code[1].address+code[1].size+code[1].operands[0].mem.disp==BASE+global_rva
        assert struct.unpack_from('<Q',n.image,pointer_rva)[0]==BASE+begin
        assert struct.unpack_from('<4I',n.image,literal_rva)==(bits,)*4
        original_vector_initializers.append(dict(function_RVA=f'{begin:08X}',global_RVA=f'{global_rva:08X}',
            literal_RVA=f'{literal_rva:08X}',initializer_pointer_RVA=f'{pointer_rva:08X}',bits=f'{bits:08X}',
            source=[f'{i.address:X}: {i.mnemonic} {i.op_str}' for i in code]))
    report = dict(schema=2,item=2216698406,tool=pin(__file__),image=pin(n.path),
        source_lock=pin(_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/source_lock_extended.json')),
        sources=sources,native_snapshots=native,instruction_assertions=checks,
        work=dict(sequence='80C357D6',index=2,offset=work,schema='80806A48',kind=39,
            raw272_hex=b[work:work+272].hex(),flags=40,selector=1,offset_vector=[0,0,0,0],
            resource='80A5AD20',expressions=expressions,fade_times=[0,0]),
        dispatch=dict(work_registration='18F9D40 ->10F0340 kind27hex',
            start='18FA5A0',tick='18FA840',finish='18FA790',visibility='18FA570',
            duration_callback=None,create='18FA1D0 ->F6D340 type18hex',
            render_registration='507E0 ->F6DCD0 struct3A8BED0 type24',
            instance_create='1EE400',frame_producer='1EF710 ->1F0080',
            visible_queue='1F05D0 ->18C48C0',draw='1F0CB0 ->1EE5D0 ->18EFBA0'),
        resource=dict(flags=list(resource[8:16]),radius=struct.unpack_from('<f',resource,16)[0],
            primitive=struct.unpack_from('<I',resource,20)[0],parameters='80A5AD1C',elements=elements),
        actual_frame=dict(transform='10EC450 sequence selector1 then source offset rotation and10D33E0',
            object_channels='19107B0 from actual sequence actor+1A0',
            field48='Work state50 remaining ratio',field4C='1646F80 fade times and original+40 expression; owned values yield1',
            field54='Work state58 source visibility complement',
            clock='generic10E7D40 duration4 / remaining clock8; kind39 has no duration override'),
        scope69=dict(parameter_initialization='D0 bytes zero; +54 is original remaining ratio',
            main_parameter_rows=6,element_parameter_rows=7,
            draw_writes={'20':'positionXY,1,0','30':'colour4','40':'width','44':'height',
                '48':'rotation','4C':'arg10','50':'arg11','54':'frame48','58':'frame4C',
                '60':'secondXY,0,0','70':'scene40600.xyz,sourceFlag?1:0','80..B0':'camera50..80'},
            uninitialized_draw_bytes='No fabricated values; only actual written/read fields may be bound'),
        original_literals=literals,geometry=geometry,
        TFX_receipt=pin(EV/'solar_grenade_full_source_closure_run1/type24_owned_parameters_run1/report.json'),
        Java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarWork39.java')),
        placement_Java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarWork39Placement.java')),
        visibility_Java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarWork39Visibility.java')),
        query_Java=pin(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarWork39Query.java')),
        placement_constants=placement_constants,original_CRT_imports=imports,
        original_vector_initializers=original_vector_initializers,
        placement_scope='Original category0 normal/auxiliary placement and1FE530/1FF2D0 source depth formulas. Full4-lane camera/world vectors are retained until original xyz length reduction. Original scene/view/frame inputs remain explicit; formulas are not evaluated here.',
        auxiliary=dict(admission='context80 bit2 && scene49E8C valid && AD20+B && source angle/intensity branches',
            pipeline=414,consumer='1EF483..1EF67C',vertices=[[-1,1,0],[-1,-1,0],[1,-1,0],[1,-1,0],[1,1,0],[-1,1,0]],
            stride=12,vertex_global='03A8A01C',index_global='03A8A020',indices=list(range(6)),state='81818182',
            written_scope69=['20:screenXY,1,0','30:colour4','40:radius','44:radius','80..B0:view50..80']),
        query=dict(update='1FEA80 advances source query slot;1ED650 polls actual asynchronous receipts, then1FF8C0 updates visibility, then1FD690 submits next request/expected coverage',
            stable_index='scene40 entry ->E792E0 resourcepool-index (u16), capacity1024',
            pending='Query flag2 is a retained valid result, not only the frame a GPU result newly arrives. Flags1/2/4/8 and frame ages belong to original query pool.',
            circle_mesh='1FE7B0:16 triangles,48 vertices at12-byte stride; source ring lane shuffle is sin(angle),cos(angle),0,0, angle=(i+.5)*bits3EC90FDB, outervertex.z=1/cos(bits3E490FDB)',
            generation_executed=False,vertex_global='03A8A004',index_global='03A8A008',indices=list(range(48)),
            radius='1FFB10 resource10=.5 plus evaluatedmain6/7,1FF2D0 depthscale and main12/13 projected radius bounds',
            expected_coverage='1FD690 projects center+radius; original1FD5F0 circle segment clipping; unsigned u16 view666/668 area->CVTTSS2SI64 then low32 store',
            authored_projection='NativeSolarWork39Query.ownedCoverage retains original category0 normalisation, matrix addition order, world radius, source(1,0) z/w plane lanes and1FD690 circle projection',
            visibility='1FF8C0 counts unsigned samples/expected, remaps by297A118, source flagsC/D, source[-.01,1.01] interpolation, sqrt-space step.08; arrays explicitly zeroed1EFCF0',
            render='2D5E00 writes03AB480C=1 and dispatches977420 pass11 ->1EE5D0 ->18EFF60',
            pipeline=408,owned_category=0,other_categories_pipeline409=False,
            normal_state='81818FCE',scene3E8FC_state='81818F81',
            draw='18D51D0 begin query ->AE23B0 topology3,index48 ->18D5240 end query',
            scope69='copy original view scope bytes0..7,10..1F;40/44=radius;20=source world point4; other bytes left untouched'),
        query_lifecycle_receipt=pin(EV/'solar_query_lifecycle_closure_run3/report.json'),
        original_math_sources=[pin(_project_path(ROOT/path)) for path in (
            'src/main/java/com/atlanticpho/destiny2mod/ability/NativeSolarFloatMath.java',
            'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeSolarOriginalMath.java',
            'tools/destiny_skill_assets/latest/native_solar_math/solar_math.cpp',
            'tools/destiny_skill_assets/latest/native_solar_math/CMakeLists.txt')],
        original_math_status='Authored RSQRTPS/SQRTSS and actual API-set float CRT imports. Native library has not been built, loaded, or executed; source math/runtime whole-skill integration remains open.',
        remaining=['Bind authored query lifecycle/GPU backend and actual camera/viewport/settings into the complete MC renderer.',
                   'Actual MC scene/actor/camera inputs and owned original raster programs must be integrated as a whole skill.',
                   'New recursively owned resources and component behavior remain independently open.'],
        source_only=True,AST_values_evaluated=False,original_callback_executed=False,
        compiled=False,VM_run=False,GL_run=False,MC_run=False,registered=False,
        whole_skill_complete=False,whole_skill_test_allowed=False)
    out = args.out/'report.json'
    out.write_text(json.dumps(report,indent=2)+'\n',encoding='utf8')
    print(json.dumps(pin(out)))


if __name__ == '__main__':
    main()
