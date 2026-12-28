"""Source-only audit of build-86657 particle scene/camera inputs.

Only analysis/scene_inputs is written. Original instructions run in Unicorn
scratch memory; synthetic inputs are not captured grenade/camera/pass values.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import math
import sqlite3
import struct
import sys
from pathlib import Path

from grenade_vfx import ROOT, OUT, DEFAULT_OUT, array, ptr, u32
from dxbc_assembly import disassemble

sys.path.insert(0, str(_project_path(ROOT / 'build/mobility-python')))
import capstone
import numpy as np
from unicorn import Uc, UC_ARCH_X86, UC_MODE_64, UC_HOOK_CODE
from unicorn.x86_const import *

SOURCE = _project_path(ROOT / 'art/abilities/d2_pulse_86657')
DEST = SOURCE / 'analysis/scene_inputs'
INPUTS = {}


def sha(data):
    return hashlib.sha256(data).hexdigest()


def save(name, data):
    (DEST / name).write_text(json.dumps(data, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def raw(tag):
    for folder in (DEST, SOURCE, OUT, DEFAULT_OUT):
        path = folder / 'raw' / f'{tag}.bin'
        if path.exists():
            data = path.read_bytes()
            INPUTS[tag] = dict(path=path.relative_to(ROOT).as_posix(), bytes=len(data), sha256=sha(data))
            return data
    raise FileNotFoundError(tag)


def source_scopes(db):
    registry = raw('80B9E57C')
    records = []
    relevant = {'frame', 'view', 'transparent', 'transparent_advanced'}
    for index, row in enumerate(array(registry, 0x10, 16, 0x80806CB6)):
        start = ptr(registry, row)
        name = registry[start:registry.index(b'\0', start)].decode('ascii')
        if name not in relevant:
            continue
        tag = f'{u32(registry, row+12):08X}'
        data = raw(tag)
        code_offsets = list(array(data, 0x58, 1, 0x80800009))
        defaults = list(array(data, 0x88, 16, 0x80800090))
        header = u32(data, 0xBC)
        entry = db.execute('select class,type,subtype,size from entries where hash=?', (header,)).fetchone()
        assert entry[1:3] == (32, 7)
        record = dict(name=name, registry_index=index, registry_row_offset=row,
            tag=tag, sha256=sha(data), ps_expression_descriptor_offset=0x58,
            ps_expression_data_offset=code_offsets[0] if code_offsets else None,
            ps_expression_hex=bytes(data[o] for o in code_offsets).hex(),
            ps_expression_constants=[dict(offset=o, values=list(struct.unpack_from('<4f', data, o)))
                for o in array(data, 0x68, 16, 0x80800090)],
            ps_cb_slot_offset=0xB8, ps_cb_slot=u32(data, 0xB8),
            ps_cb_header_offset=0xBC, ps_cb_header=f'{header:08X}',
            ps_cb_payload_from_package_entry=f'{entry[0]:08X}',
            ps_inline_cb_defaults=[dict(offset=o, bits=data[o:o+16].hex(), values=list(struct.unpack_from('<4f', data, o)))
                for o in defaults])
        records.append(record)
    by_name = {r['name']: r for r in records}
    assert {name: by_name[name]['ps_cb_slot'] for name in relevant} == {
        'frame':13, 'view':12, 'transparent':2, 'transparent_advanced':8}
    assert by_name['frame']['ps_expression_hex'] == '4c004920'
    assert by_name['transparent_advanced']['ps_expression_hex'] == ''
    assert by_name['transparent']['ps_expression_hex'].startswith('3f0307472a')
    assert '3d03004300' in by_name['transparent']['ps_expression_hex']
    assert by_name['view']['ps_expression_hex'] == '3e021244003e020a44043e021e44083c02003c02010c34003c02003c02010c040d430c3d0201430d'
    return dict(registry_tag='80B9E57C', registry_sha256=sha(registry), scopes=records,
        raw_extern_ids_preserved=True,
        mapping=[dict(input='PS cb13', scope='frame', binding='special CPU fill, not expression vec4 assignment'),
                 dict(input='PS cb12', scope='view', binding='source material VM expression'),
                 dict(input='PS cb2 and t10', scope='transparent', binding='extern3 vec4[0] -> cb2[0]; extern3 texture[7] -> t10'),
                 dict(input='PS cb8', scope='transparent_advanced', binding='zero inline defaults, empty expression; producer not established')])


def shader_inputs(db):
    result = []
    for material_tag, shader_tag in [('80FC6A18','80FEB767'), ('80FC7095','80FC7094')]:
        mat = raw(material_tag)
        assert u32(mat, 0x2C8) == int(shader_tag, 16)
        entry = db.execute('select class,type,subtype from entries where hash=?', (int(shader_tag, 16),)).fetchone()
        assert entry[1:] == (33, 0)
        payload_tag = f'{entry[0]:08X}'
        dxbc = raw(payload_tag)
        assert dxbc[:4] == b'DXBC'
        asm = disassemble(dxbc)
        (DEST / f'{shader_tag}.dxbc').write_bytes(dxbc)
        (DEST / f'{shader_tag}.asm').write_text(asm, encoding='ascii')
        lines = asm.splitlines()
        selected = set()
        for index, line in enumerate(lines):
            if any(x in line for x in ('cb8[4]', 'cb13[1]', 'cb2[0]', 't10.', 'cb12[12]')):
                selected.update(range(max(index-3,0), min(index+5,len(lines))))
        result.append(dict(material=material_tag, material_sha256=sha(mat), pixel_shader=shader_tag,
            source_payload=payload_tag, dxbc_sha256=sha(dxbc), assembly_sha256=sha(asm.encode('ascii')),
            ps_material_expression_hex=bytes(mat[o] for o in array(mat, 0x2E8, 1, 0x80800009)).hex(),
            texture_file_slots=[u32(mat,o) for o in array(mat, 0x2D0, 8, 0x80807211)],
            scene_input_instruction_context=[dict(line=i+1, text=lines[i]) for i in sorted(selected)]))
    assert 10 not in result[1]['texture_file_slots']
    assert result[0]['ps_material_expression_hex'] == '4c0049214c0149223d19004300'
    assert result[1]['ps_material_expression_hex'] == '4c0049214c014922'
    return result


def pe_evidence():
    """Read only original import/pdata records, without loading the executable."""
    path = _project_path(Path('E:/OLDD2/111/destiny2.exe'))
    data = path.read_bytes()
    pe = u32(data, 0x3C)
    optional = pe+24
    section_start = optional+struct.unpack_from('<H', data, pe+20)[0]
    sections = []
    for index in range(struct.unpack_from('<H', data, pe+6)[0]):
        row = section_start+index*40
        virtual_size, rva, size, offset = struct.unpack_from('<4I',data,row+8)
        sections.append((rva,max(virtual_size,size),offset))
    def offset(rva):
        return next(start+rva-base for base,size,start in sections if base<=rva<base+size)
    def string(rva):
        start=offset(rva)
        return data[start:data.index(b'\0',start)].decode('ascii')
    import_rva, import_size = struct.unpack_from('<II', data, optional+112+8)
    imports = []
    for row in range(offset(import_rva),offset(import_rva)+import_size,20):
        original, _, _, name, first = struct.unpack_from('<5I',data,row)
        if not original:
            continue
        for index in range(10000):
            value = struct.unpack_from('<Q',data,offset(original)+8*index)[0]
            if not value:
                break
            if first+8*index==0x3CC7E80:
                imports.append(dict(dll=string(name),name=string(value+2),iat_rva='03CC7E80',
                    descriptor_file_offset=row,descriptor_hex=data[row:row+20].hex(),
                    name_rva=f'{value:08X}', name_file_offset=offset(value)))
    assert len(imports)==1 and imports[0]['name']=='powf'
    pdata_rva, pdata_size = struct.unpack_from('<II',data,optional+112+8*3)
    pdata = data[offset(pdata_rva):offset(pdata_rva)+pdata_size]
    ranges = []
    for address in (0x11CE650,0x11D4E50,0x122C420,0x122C610,0x1256550,0x1257C40):
        for row in range(0,len(pdata)//12*12,12):
            begin,end,unwind=struct.unpack_from('<III',pdata,row)
            if begin<=address<end:
                ranges.append(dict(rva=f'{begin:08X}',end_exclusive=f'{end:08X}',unwind_rva=f'{unwind:08X}',
                    pdata_record_rva=f'{pdata_rva+row:08X}',record_hex=pdata[row:row+12].hex()))
                break
    assert len(ranges)==6
    return dict(path=str(path),sha256=sha(data),bytes=len(data),imports=imports,pdata=ranges)


def instruction_evidence(sections):
    text = sections['text-1000.bin'][1]
    ranges = [
        ('depth_extern3_producer',0x11CE650,0x11CE7A6),
        ('surface_handle_to_resource_pointer',0x116AB50,0x116AB61),
        ('frame_extern1_setup_and_scope_bind',0x11D4E50,0x11D4F3C),
        ('frame_extern1_values',0x122C420,0x122C60B),
        ('frame_cb13_fill',0x1257C40,0x1257E8A),
        ('frame_scope_special_bind',0x1256550,0x12565E3),
        ('frame_scope_resource_and_slot',0x12573B0,0x125744D),
        ('frame_scope_gpu_commit',0x1257AC0,0x1257B71),
        ('frame_scope_gpu_commit_other_path',0x1257B80,0x1257BF5),
        ('view_extern2_input_copy',0x122C610,0x122C953),
        ('view_extern2_allocation_and_scope_bind',0x122D5B0,0x122D5ED),
        ('frame_input_candidate_caller',0x11D27E0,0x11D29CC),
        ('extern_allocate_publish',0x125EB90,0x125EC9C),
        ('material_vm_extern_scalar_vector_matrix_texture',0x125E1DB,0x125E2D5),
        ('material_vm_vec_matrix_store',0x125E373,0x125E3F6),
        ('material_vm_texture_bind',0x125E437,0x125E48C),
        ('powf_import_trampoline',0x187E8D4,0x187E8DA),
    ]
    cs=capstone.Cs(capstone.CS_ARCH_X86,capstone.CS_MODE_64)
    cs.detail=True
    output=[]; decoded={}
    for name,start,end in ranges:
        data=text[start-0x1000:end-0x1000]
        instructions=list(cs.disasm(data,start))
        assert sum(i.size for i in instructions)==len(data),name
        decoded.update({i.address:(i.mnemonic,i.op_str) for i in instructions})
        (DEST/f'{name}.bin').write_bytes(data)
        (DEST/f'{name}.asm').write_text(''.join(f'{i.address:08X} {i.bytes.hex():24} {i.mnemonic} {i.op_str}\n' for i in instructions),encoding='ascii')
        output.append(dict(name=name,rva=f'{start:08X}',end_exclusive=f'{end:08X}',bytes=len(data),sha256=sha(data)))
    expected={
        0x11CE673:('mov','edx, 3'),0x11CE711:('movups','xmmword ptr [rax], xmm4'),
        0x11CE71D:('mov','qword ptr [rbx + 0x38], rax'),
        0x116AB57:('mov','rax, qword ptr [rax + rcx + 0x28]'),
        0x116AB5C:('mov','rax, qword ptr [rax + 0x48]'),
        0x1257C4F:('mov','rsi, qword ptr [rcx + 0x1010]'),
        0x1257C8D:('movss','xmm0, dword ptr [rsi + 0x28]'),
        0x1257CBF:('movups','xmmword ptr [rdx + 0x10], xmm5'),
        0x122C490:('mov','dword ptr [rdi + 0x18], 0x3c888889'),
        0x122C4AB:('movss','dword ptr [rdi + 0x1c], xmm7'),
        0x122C4CC:('divss','xmm0, xmm7'),0x122C4E8:('movss','dword ptr [rdi + 0x28], xmm0'),
        0x125E2B2:('mov','rax, qword ptr [rax + rcx*8]'),
        0x125E223:('add','rcx, qword ptr [rsi + rax*8 + 0x1008]'),
        0x125E472:('call','0x1230a30'),0x125EBE2:('mov','qword ptr [rcx + rbp*8 + 0x1008], rbx'),
    }
    for rva,value in expected.items():
        assert decoded.get(rva)==value,(hex(rva),decoded.get(rva),value)
    constants=[]
    for address,meaning in [(0x122C43B,'powf base 2'),(0x122C4A3,'powf base 2'),
        (0x1257C9A,'CB13[1].y scale 16'),(0x11CE6B8,'plane epsilon'),(0x11CE6F9,'reciprocal numerator 1')]:
        instruction=next(cs.disasm(text[address-0x1000:address-0x1000+15],address))
        rva=instruction.address+instruction.size+instruction.operands[-1].mem.disp
        data=sections['rdata.bin'][1][rva-0x1B91000:rva-0x1B91000+4]
        constants.append(dict(consumer_rva=f'{address:08X}',rva=f'{rva:08X}',bits=data.hex(),value=struct.unpack('<f',data)[0],meaning=meaning))
    assert [c['value'] for c in constants[:3]]==[2.,2.,16.]
    dispatch=text[0x125E938-0x1000:0x125E938-0x1000+85*4]
    (DEST/'material_vm_dispatch.bin').write_bytes(dispatch)
    return dict(fragments=output,instruction_assertions=len(expected),constants=constants,
        dispatch_rva='0125E938',dispatch_sha256=sha(dispatch),
        bounded_scope='Only these source functions/fragments and four relevant scope tags are analyzed. No claim of exhaustive renderer/pass coverage.')


def native_checks(sections,scopes):
    uc=Uc(UC_ARCH_X86,UC_MODE_64)
    for _,(rva,data) in sections.items():
        uc.mem_map(rva,(len(data)+4095)//4096*4096);uc.mem_write(rva,data)
    base=0x10000000;uc.mem_map(base,0x400000)
    outer,context,camera,surfaces=base,base+0x1000,base+0x4000,base+0x10000
    records,cb,scope_raw,extern39=base+0x20000,base+0x30000,base+0x40000,base+0x50000
    view_data,extern2,manager=base+0x60000,base+0x70000,base+0x80000
    stack,stop=base+0x3EFFF8,base+0x3F0000
    texture_calls=[];pow_calls=[]
    def qw(address,value):uc.mem_write(address,struct.pack('<Q',value))
    def uint(address,value):uc.mem_write(address,struct.pack('<I',value))
    def f(address,value):uc.mem_write(address,struct.pack('<f',value))
    def floats(address,values):uc.mem_write(address,np.asarray(values,dtype='<f4').tobytes())
    def readf(address,count):return list(struct.unpack('<'+'f'*count,uc.mem_read(address,count*4)))
    def getx(register):return struct.unpack('<f',uc.reg_read(register).to_bytes(16,'little')[:4])[0]
    def setx(register,value):uc.reg_write(register,int.from_bytes(struct.pack('<4f',value,0,0,0),'little'))
    def ret():
        sp=uc.reg_read(UC_X86_REG_RSP);target=struct.unpack('<Q',uc.mem_read(sp,8))[0]
        uc.reg_write(UC_X86_REG_RSP,sp+8);uc.reg_write(UC_X86_REG_RIP,target)
    def hook(machine,address,size,user):
        if address==0x187E862:
            dst,value,count=[uc.reg_read(r) for r in (UC_X86_REG_RCX,UC_X86_REG_RDX,UC_X86_REG_R8)]
            uc.mem_write(dst,bytes([value&255])*count);uc.reg_write(UC_X86_REG_RAX,dst);ret()
        elif address==0x187C480:
            ret()
        elif address==0x1230A30:
            stage,slot,resource=[uc.reg_read(r) for r in (UC_X86_REG_RDX,UC_X86_REG_R8,UC_X86_REG_R9)]
            texture_calls.append(dict(raw_stage=stage,slot=slot,resource=resource));ret()
        elif address==0x187E8D4:
            x,y=getx(UC_X86_REG_XMM0),getx(UC_X86_REG_XMM1)
            value=float(np.float32(math.pow(x,y)))
            pow_calls.append(dict(base=x,exponent=y,result=value));setx(UC_X86_REG_XMM0,value);ret()
    uc.hook_add(UC_HOOK_CODE,hook)
    def run(address,args=(),stack_args=(),end=None):
        qw(stack,stop);uc.reg_write(UC_X86_REG_RSP,stack)
        for reg,value in zip((UC_X86_REG_RCX,UC_X86_REG_RDX,UC_X86_REG_R8,UC_X86_REG_R9),args):uc.reg_write(reg,value)
        for i,value in enumerate(stack_args):qw(stack+0x28+i*8,value)
        target=end or stop
        try:uc.emu_start(address,target,count=500000)
        except Exception as exc:raise RuntimeError(f'Native scene fixture {address:X} failed at {uc.reg_read(UC_X86_REG_RIP):X}') from exc
        assert uc.reg_read(UC_X86_REG_RIP)==target
    by_name={s['name']:s for s in scopes['scopes']}
    depth_cases=[]
    for plane_a,plane_b,flag in [(1000.,.1,0),(.1,1000.,1),(150.,.25,0),(.25,150.,1),(0.,2.,0),(-3.,0.,1)]:
        uc.mem_write(context,bytes(0x2000));uint(context+0x1000,0x20)
        qw(outer+8,context);qw(outer+0x10,surfaces);qw(outer+0x20,camera)
        f(camera+0x100,plane_a);f(camera+0x104,plane_b);uc.mem_write(camera+0x623,bytes([flag]))
        handles=[1,2,3,4,5,6]
        for handle in handles:
            record=records+handle*0x100;qw(surfaces+0x28+handle*32,record);qw(record+0x48,0xB0000000+handle*0x100)
        run(0x11CE650,(outer,*handles[:3]),handles[3:])
        pointer=uc.reg_read(UC_X86_REG_RAX)
        assert struct.unpack('<Q',uc.mem_read(context+0x1008+3*8,8))[0]==pointer
        output=readf(pointer,4)
        epsilon=np.float32(1e-4)
        far,near=(np.float32(plane_a),np.float32(plane_b)) if flag==0 else (np.float32(plane_b),np.float32(plane_a))
        far=max(far,epsilon);near=max(near,epsilon)
        expected=np.asarray([np.float32(np.float32(1)/far),np.float32(np.float32(far-near)/np.float32(far*near)),0,0],dtype='<f4').tobytes()
        assert bytes(uc.mem_read(pointer,16))==expected
        code=raw(by_name['transparent']['tag']);uc.mem_write(scope_raw,code)
        qw(context+0x1008+39*8,extern39);qw(context+0x1650,base+0x90000)
        uc.mem_write(cb,bytes(0x1000));texture_calls.clear()
        run(0x125C830,(context,scope_raw+0x58,cb,base+0xA0000))
        assert bytes(uc.mem_read(cb,16))==expected
        t10=next(row for row in texture_calls if row['raw_stage']==1 and row['slot']==10)
        assert t10['resource']==0xB0000100
        depth_cases.append(dict(camera_float100=plane_a,camera_float104=plane_b,camera_flag623=flag,
            cb2_vec0=output,first_surface_handle=handles[0],t10=t10,
            distance_at_depth0=float(1/output[0]),distance_at_depth1=float(1/(output[0]+output[1]))))
    view_cases=[]
    for width,height in [(1920,1080),(1280,720),(3440,1440)]:
        code=raw(by_name['view']['tag']);uc.mem_write(scope_raw,code)
        uc.mem_write(extern2,bytes(0x400));qw(context+0x1008+2*8,extern2)
        # Execute the original dimension conversion before the unrelated view matrices.
        uc.mem_write(view_data,bytes(0x400));uc.mem_write(view_data+6,struct.pack('<HH',width,height))
        run(0x122C610,(view_data,extern2),end=0x122C659)
        assert readf(extern2,2)==[width,height]
        uc.mem_write(cb,bytes(0x1000));run(0x125C830,(context,scope_raw+0x58,cb,base+0xA0000))
        result=readf(cb+12*16,4)
        expected=np.asarray([width,height,np.float32(1)/np.float32(width),np.float32(1)/np.float32(height)],dtype='<f4').tobytes()
        assert bytes(uc.mem_read(cb+12*16,16))==expected,(result,expected.hex())
        view_cases.append(dict(input_word6=width,input_word8=height,cb12_vec12=result))
    frame_cases=[]
    for exponent_a,exponent_b in [(0.,0.),(-2.,1.),(2.,-3.),(.5,1.25)]:
        frame=base+0xB0000;uc.mem_write(frame,bytes(0x2000));qw(context+0x1010,frame)
        qw(stack+0x48,frame)
        # Original prologue reads output argument9 at entry RSP+48.
        setx(UC_X86_REG_XMM1,exponent_a);setx(UC_X86_REG_XMM2,exponent_b);setx(UC_X86_REG_XMM3,.125)
        pow_calls.clear();run(0x122C420,(manager,),end=0x122C4ED)
        ratio=np.float32(np.float32(math.pow(2,exponent_b))/np.float32(math.pow(2,exponent_a)))
        assert readf(frame+0x28,1)==[float(ratio)]
        uc.reg_write(UC_X86_REG_RSI,frame);uc.reg_write(UC_X86_REG_RDX,cb)
        uc.reg_write(UC_X86_REG_RSP,stack-0x80)
        uc.emu_start(0x1257C6E,0x1257CC3,count=100)
        assert uc.reg_read(UC_X86_REG_RIP)==0x1257CC3
        result=readf(cb+16,4)
        exposure=np.float32(math.pow(2,exponent_a))
        # UNPCKLPS interleaves E,E and 16*q,q: it does not concatenate them.
        expected=np.asarray([exposure,np.float32(ratio*np.float32(16)),exposure,ratio],dtype='<f4').tobytes()
        assert bytes(uc.mem_read(cb+16,16))==expected,(exponent_a,exponent_b,result,list(struct.unpack('<4f',expected)))
        frame_cases.append(dict(input_exponent1=exponent_a,input_exponent2=exponent_b,
            original_powf_import_calls=list(pow_calls),extern1_float28=float(ratio),cb13_vec1=result))
    return dict(passed=True,depth_cases=depth_cases,view_cases=view_cases,frame_exposure_cases=frame_cases,
        depth_functions_executed=['011CE650','0116AB50','0125EB90','0125C830'],
        view_aligned_fragments_executed=['0122C610..0122C659'],
        view_functions_executed=['0125C830'],
        frame_aligned_fragments_executed=['0122C420..0122C4ED','01257C6E..01257CC3'],
        hooks=['CRT memset','security cookie check','1230A30 texture-bind call capture (no D3D object)',
            'Imported CRT powf: Python math.pow rounded to float32; import identity verified against original EXE'],
        original_text_modified=False,game_process_started_or_modified=False,
        evidence_boundary='These fixtures prove buffer/pointer flow and source arithmetic for supplied inputs. They do not prove a live grenade selects these scopes/passes, identify the live surface object, capture auto exposure, or execute GPU shading.')


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    sections={name:(rva,(_project_path(ROOT/'build/native-d2-probe'/name)).read_bytes()) for name,rva in [
        ('text-1000.bin',0x1000),('rdata.bin',0x1B91000),('data.bin',0x1F11000)]}
    db=sqlite3.connect(f'file:{(DEFAULT_OUT/"package_index.sqlite3").as_posix()}?mode=ro',uri=True)
    scopes=source_scopes(db)
    shaders=shader_inputs(db)
    engine=instruction_evidence(sections)
    executable=pe_evidence()
    checks=native_checks(sections,scopes)
    result=dict(build='86657.20.08.23.1800.d2_rc',scopes=scopes,shaders=shaders,engine=engine,
        original_executable=executable,native_execution=checks,
        depth=dict(binding='transparent PS: extern3 vec4[0] -> cb2[0]; extern3 texture[7] -> t10',
            producer='011CE650 allocates extern3, calculates its first vec4, resolves its first surface handle through 0116AB50 and stores returned pointer at +38',
            coefficients='Let F = max(flag623 ? camera[104] : camera[100], epsilon); N = max(flag623 ? camera[100] : camera[104], epsilon). cb2[0] = (1/F, (F-N)/(N*F), 0, 0).',
            shader='sceneDistance = rcp(depth * cb2[0].y + cb2[0].x); depthFade = saturate((sceneDistance - interpolated clipW) / particleData4.z)',
            interpretation='For positive F>N this maps depth 0 to F and depth 1 to N (reverse-depth mathematical convention). F/N names describe the math, not verified camera field names.',
            pixel_coordinates='CB12[12] = (width, height, 1/width, 1/height). Shader int2(SV_Position.xy * cb12[12].zw * cb12[12].xy) loads t10 without a sampler.',
            live_surface_identity_verified=False,live_grenade_pass_applicability_verified=False),
        frame_exposure=dict(binding='frame scope -> CB13, original special CPU fill 01257C40',
            source='extern1[+1C] = powf(2, input1); extern1[+24] = powf(2, input2); extern1[+28] = extern1[+24] / extern1[+1C]',
            cb13_vec1='(extern1[+1C], 16*extern1[+28], extern1[+1C], extern1[+28])',
            rgb_multiplier_mathematical_derivation='Let E=powf(2,input1), q=powf(2,input2)/E. Both audited PS multiply RGB by cb13[1].z and .w, so their combined exposure term is E*q, algebraically powf(2,input2), subject to the original float32 rounding. The 16*q term is .y and is not read by these two PS.',
            shader_input='The two audited particle PS programs consume cb13[1].z/w in their RGB/coverage arithmetic; exact operations remain in original disassembly.',
            known_candidate_caller='011D27E0 loads input1 from a global and input2 from 01232DA0; other original callers also exist. These inputs are not traced to a live automatic-exposure value here.',
            live_auto_exposure_producer_verified=False,live_values_verified=False),
        cb8=dict(scope='transparent_advanced 80B356EB PS CB8',
            shader='Both PS programs multiply coverage by (1-cb8[4].y)',
            source='Eight zero inline float4 defaults; PS expression is empty. This does not establish runtime zero or a dynamic producer.',
            dynamic_producer_verified=False,live_value_verified=False),
        unresolved=['Actual grenade dispatch and live selected layer/pass/scopes',
            'First handle of 011CE650 at the relevant grenade pass and its live surface/SRV identity',
            'Camera +100/+104/+623 field names, source values and full upstream construction',
            'Input1/input2 producer and live automatic-exposure state for CB13',
            'CB8[4].y dynamic producer/live value and complete advanced-scope binding',
            'Port coordinate conventions, MSAA/resolution/pass depth variant and resulting visual equivalence'],
        ready_to_port=False)
    save('audit.json',result)
    save('source_manifest.json',dict(tags=INPUTS,sections=[dict(file=name,rva=f'{rva:08X}',bytes=len(data),sha256=sha(data)) for name,(rva,data) in sections.items()],
        tool_sha256=sha(_project_path(Path(__file__)).read_bytes())))
    report='''# 原版粒子场景 / 相机输入专项（86657）

本专项只读取原 tag、DXBC 与原引擎指令；所有原生执行发生于 Unicorn scratch 内存。未启动或修改游戏，未改 MOD，未推定原版手雷会选择这个候选层。

## 已确认的 scope 与输入

| PS 输入 | 86657 原 scope | 原 producer / 绑定 |
|---|---|---|
| CB2[0] 与 t10 | transparent / 80B356E8 | 表达式 `3D 03 00 43 00` 将 extern3 vec4[0] 写入 CB2[0]；`3F 03 07 47 2A` 将 extern3 texture[7] 绑定 t10 |
| CB12[12] | view / 80B356A5 | 原 VM 将 extern2 float[0/1] 及倒数写成 `(width,height,1/width,1/height)` |
| CB13[1].z/w | frame / 80B35698 | 01256550 调用专用填充 01257C40，使用 context+1010 的 extern1；并按 scope 原槽位提交 CB13 |
| CB8[4].y | transparent_advanced / 80B356EB | 仅已知八个零 inline float4、空 PS 表达式；动态 producer 尚未确认 |

这里的 extern 数字来自原 VM 与原 producer 指令，不使用其他版本的枚举名称。

## 场景深度链

原完整函数 **011CE650..011CE7A6** 分配 extern3（160 字节），同时写入 vec4[0] 与 texture[7]。相机对象 `+100/+104` 随 `+623` 分支交换，经原 epsilon `1e-4` 下限后：

```
F = max(flag623 ? camera[104] : camera[100], epsilon)
N = max(flag623 ? camera[100] : camera[104], epsilon)
CB2[0] = (1/F, (F-N)/(N*F), 0, 0)
```

F、N 为本报告对数学端点的称呼，尚未确认这些相机字段的原名称。正数 F>N 时，深度 0 还原 F、深度 1 还原 N，符合倒置深度数学形式。

函数首个 surface handle 经 **0116AB50** 读取 `*( *(surfaceRegistry + handle*32 + 28) + 48 )`，存到 extern3+38，即 texture[7]。由此确认 t10 是运行时对象输入，而不是材质纹理表中的文件贴图。**尚未追到该手雷 pass 调用时的实 handle / surface / SRV 身份**。

球壳 PS 80FC7094 使用 `t10.Load`，不需要纹理 sampler。CB12[12] 是原尺寸与倒数；原 DXBC 将 SV_Position.xy 乘其 zw、xy 后转整数。深度转距离与软交界：

```
sceneDistance = 1 / (depth*CB2[0].y + CB2[0].x)
depthFade = saturate((sceneDistance - interpolated_clipW) / particleData4.z)
```

需要保留 camera/projection 深度约定、场景深度与片元距离的同单位关系；原相机字段与单位、pass 深度类型尚未全部闭合。

## Frame 曝光比例链

原 **0122C420** 通过原 EXE 导入的 CRT `powf`（IAT **03CC7E80**，跳板 **0187E8D4**）写入：

```
extern1[+1C] = powf(2,input1)
extern1[+24] = powf(2,input2)
extern1[+28] = extern1[+24] / extern1[+1C]
```

原 **01257C40** 将 CB13[1] 填成：

```
(extern1[+1C], 16*extern1[+28], extern1[+1C], extern1[+28])
```

令 `E=powf(2,input1)`、`q=powf(2,input2)/E`。原 `UNPCKLPS` 是交错排列，受控执行证明 CB13[1] 为 `(E,16*q,E,q)`。两个 PS 的 RGB 都各乘 `.z=E` 与 `.w=q`，其合并曝光项为 `E*q`，代数上等于 `powf(2,input2)`（原 float32 运算仍有舍入）。`16*q` 在 `.y`，这两个 PS 未使用；**不能写成 16*q²**。这是已知乘法路径的数学推导，不是屏幕亮度等价证明。

input1/input2 的上游物理意义、自动曝光 producer、真实值仍未确认；**不可仅把 q 固定成 1 就声称恢复原版曝光**。候选 caller 011D27E0 的 input1 来自全局、input2 来自 01232DA0；本轮到此保留未知，其他调用者也存在。

## CB8 的边界

两个 PS 都使用 `1-cb8[4].y` 调节 coverage。80B356EB 的零默认值与空表达式只能确认静态来源，不代表实际运行值为零，不证明已找到其 CPU/GPU producer。本专项不为该值添加猜测语义。

## 原生核对与复跑

- 6 个完整深度 producer + 原指令读取合成 surface registry 指针 + 原材质 VM case：核对 extern3 发布、CB2[0] 原位 float32 字节、t10 绑定参数，含相机交换与 epsilon 边界；未取得现场 surface。
- 3 个尺寸 case：执行原尺寸转换片段与完整原材质 VM，核对 CB12[12] 全四分量。
- 4 个曝光 case：执行原写入及 CB 填充片段，使用已核对导入身份的 powf host stub，核对 CB13[1] 全四分量。
- Hook 只覆盖 memset、安全 cookie、纹理提交捕获及 powf；未创建 D3D 对象、未执行 GPU、未修改原 .text。详见 audit.json 的 native_execution。

复跑：`python tools/destiny_skill_assets/audit_particle_scene_inputs.py`。需要已有 build/native-d2-probe 三段快照、build/mobility-python 的 Unicorn/Capstone、原 EXE 与本目录提取的 scope tags。输入路径 / SHA、原片段 bin / asm、PE import / pdata 记录保存在本目录。

## 尚不能开始声称保真移植

尚未确认实际技能派发、球壳 / 闪电实时 pass 与 scope、t10 实 surface 身份、CB8 动态值和自动曝光输入。此处已解析的公式和机制属于原资源 / 引擎证据，**不是实手雷视觉验收，也不是第一人称致盲后处理**。
'''
    (DEST/'原版场景与相机输入.md').write_text(report,encoding='utf-8')
    print(json.dumps(dict(passed=checks['passed'],depth_cases=len(checks['depth_cases']),view_cases=len(checks['view_cases']),frame_cases=len(checks['frame_exposure_cases']),ready_to_port=False)))


if __name__=='__main__':
    main()
