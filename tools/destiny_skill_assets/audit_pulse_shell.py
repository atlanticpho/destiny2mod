"""Audit the original 86657 mesh-shell candidate; no Minecraft exports.

All writes stay in art/abilities/d2_pulse_86657/analysis/shell. The original CPU
VM executes only in Unicorn scratch memory. Synthetic ages/seeds are arithmetic
fixtures, not captured game inputs, skill-dispatch evidence or visual acceptance.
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

from grenade_vfx import ROOT, OUT, DEFAULT_OUT, array, sequence, u32
from export_native_shockwave import curves  # Pure parser; export() never called.
from dxbc_assembly import disassemble

SOURCE = _project_path(ROOT / 'art/abilities/d2_pulse_86657')
DEST = SOURCE / 'analysis/shell'
SUPPLEMENTAL_MATERIAL_AUDIT = SOURCE / 'analysis/material_link/audit.json'
INPUTS = {}


def digest(data):
    return hashlib.sha256(data).hexdigest()


def raw(tag):
    for folder in (SOURCE, OUT, DEFAULT_OUT):
        path = folder / 'raw' / f'{tag}.bin'
        if path.exists():
            data = path.read_bytes()
            INPUTS[tag] = dict(path=path.relative_to(ROOT).as_posix(), bytes=len(data), sha256=digest(data))
            return data
    raise FileNotFoundError(tag)


def save(name, value):
    (DEST / name).write_text(json.dumps(value, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')


def source_program():
    data = raw('80BFB111')
    defaults = [dict(offset=o, values=list(struct.unpack_from('<4f', data, o)), bits=data[o:o+16].hex())
                for o in array(data, 8, 16, 0x80800090)]
    constants = [dict(offset=o, values=list(struct.unpack_from('<4f', data, o)), bits=data[o:o+16].hex())
                 for o in array(data, 0x60, 16, 0x80800090)]
    flat = [v for row in defaults for v in row['values']]
    descriptors = []
    for offset in range(0, 0x6e, 2):
        bank, scalar = data[0x80+offset:0x82+offset]
        descriptors.append(dict(descriptor_offset=offset, program_offset=0x80+offset,
            bank=bank, scalar=scalar, register=scalar//4, lane='xyzw'[scalar%4], sentinel=bank==255,
            source_default=flat[scalar] if bank==6 and scalar<len(flat) else None))
    roles = {}
    for role, offset, bank, scalar, expected in [
        ('lifetime', 0x0a, 6, 12, .65), ('rate', 0x14, 6, 15, 1),
        ('burst', 0x20, 6, 14, 1), ('capacity', 0x22, 6, 13, 1),
        ('speed', 0x1e, 6, 11, 0), ('normalized_age', 0, 1, 7, None)]:
        row = descriptors[offset//2]
        assert (row['bank'],row['scalar'])==(bank,scalar)
        if expected is not None:
            assert abs(row['source_default']-expected)<1e-6
        roles[role] = row
    _, writes, code = curves(data)
    lengths = list(struct.unpack_from('<8H',data,0x70))
    assert lengths==[19,0,0,32,161,0,0,5] and len(code)==sum(lengths)
    stages = []; position = 0
    for index, length in enumerate(lengths):
        stages.append(dict(index=index, bytecode_offset=position, bytes=length,
            writes=[w for w in writes if position<=w['offset']<position+length]))
        position += length
    assert data[0x115:0x117]==bytes([0,2])
    result = dict(tag='80BFB111', sha256=digest(data), default_bank=6, defaults=defaults,
        constants=constants, descriptors=descriptors, engine_consumer_roles=roles,
        position_selector=dict(offset=0x115,value=0), velocity_selector=dict(offset=0x116,value=2),
        stage_byte_counts=lengths, bytecode_hex=code.hex(), bytecode_sha256=digest(code), stages=stages,
        birth_order=[6,2,'native position/velocity generation',3,'native transform'],
        no_particle_random_stage=True,
        emitter_random_stage=7,
        source_seed_and_world_transform_verified=False,
        emitter_bank5_to_material_extern25_checked_in_this_audit=False,
        supplemental_material_link_audit=dict(path=SUPPLEMENTAL_MATERIAL_AUDIT.relative_to(ROOT).as_posix(),
            scope='Common CPU-particle mechanism traced separately for 80BFB10F/80FC6A18; this audit does not establish the shell draw uses it',
            actual_live_applicability_to_this_shell_verified=False),
        skill_dispatch_verified=False)
    save('80BFB111_program.json',result)
    return data, code, result


def geometry(db):
    layout = raw('80FDBE61'); model = raw('80FDBE60')
    refs = array(layout,0x10,4,0x808073a4)
    assert len(refs)==1 and u32(layout,refs[0])==0x80fdbe60
    meshes = array(model,0x10,0x88,0x80807378)
    assert len(meshes)==1 and meshes[0]==0xc0
    mesh = meshes[0]
    vh_tag=f'{u32(model,mesh):08X}';ih_tag=f'{u32(model,mesh+0x10):08X}'
    assert (vh_tag,ih_tag)==('80FDBE5D','80FDBE5F')
    vh=raw(vh_tag);ih=raw(ih_tag)
    vp_tag=f'{db.execute("SELECT class FROM entries WHERE hash=?",(int(vh_tag,16),)).fetchone()[0]:08X}'
    ip_tag=f'{db.execute("SELECT class FROM entries WHERE hash=?",(int(ih_tag,16),)).fetchone()[0]:08X}'
    vb=raw(vp_tag);ib=raw(ip_tag)
    assert u32(vh,0)==len(vb) and struct.unpack_from('<H',vh,4)[0]==32
    assert struct.unpack_from('<Q',ih,8)[0]==len(ib) and ih[1]==0
    vertices=[struct.unpack_from('<8f',vb,o) for o in range(0,len(vb),32)]
    indices=struct.unpack('<'+'H'*(len(ib)//2),ib)
    assert len(vertices)==559 and len(indices)==2880 and max(indices)<len(vertices)
    scale=struct.unpack_from('<3f',model,0x50);translation=struct.unpack_from('<3f',model,0x60)
    uv_scale=struct.unpack_from('<2f',model,0x70);uv_translate=struct.unpack_from('<2f',model,0x78)
    positions=[tuple(v[i]*scale[i]+translation[i] for i in range(3)) for v in vertices]
    radii=[math.sqrt(sum(x*x for x in p)) for p in positions]
    assert max(abs(r-1) for r in radii)<3e-7
    parts=[]
    for part in array(model,mesh+0x18,0x20,0x8080737e):
        material,variant,topology,index_start,index_count,unknown10=struct.unpack_from('<IhhIII',model,part)
        assert topology==3 and index_start==0 and index_count==len(indices)
        parts.append(dict(offset=part, raw_hex=model[part:part+32].hex(), material=f'{material:08X}',
            variant_shader_index=variant, topology=topology, index_start=index_start,index_count=index_count,
            unknown_10=unknown10,external_identifier=struct.unpack_from('<h',model,part+0x14)[0],
            remaining_flags_hex=model[part+0x16:part+32].hex()))
    schema=_project_path(Path('C:/Users/Administrator/Documents/ChatGPT/New project/research/Charm/Tiger/Schema/Entity/EntityStructs.cs'))
    index_schema=schema.parent.parent/'Model/IndexBuffer.cs'
    schema_refs=[dict(path=str(p),sha256=digest(p.read_bytes())) for p in (schema,index_schema)]
    result=dict(layout='80FDBE61',model='80FDBE60',layout_reference_offset=refs[0],mesh_offset=mesh,
        vertex_header=vh_tag,vertex_payload=vp_tag,index_header=ih_tag,index_payload=ip_tag,
        stride=32,vertex_count=len(vertices),index_element_bytes=2,index_count=len(indices),triangle_count=len(indices)//3,
        vertex_decode=[dict(offset=0,type='float3',role='position'),dict(offset=12,type='float2',role='uv'),
                       dict(offset=20,type='float3',role='normal')],
        decode_status='Float layout matches stride, VS input signature and sphere geometry; original input-layout registration not independently traced',
        model_scale=dict(offset=0x50,value=scale),model_translation=dict(offset=0x60,value=translation),
        uv_scale=dict(offset=0x70,value=uv_scale),uv_translation=dict(offset=0x78,value=uv_translate),
        transformed_radius_min=min(radii),transformed_radius_max=max(radii),
        bounds_min=[min(p[i] for p in positions) for i in range(3)],bounds_max=[max(p[i] for p in positions) for i in range(3)],
        parts=parts,part_flags_and_runtime_material_override_verified=False,local_model_radius=1,
        world_units_verified=False,schema_cross_checks=schema_refs)
    save('80FDBE60_geometry.json',result)
    # Source study artifact, using the original vertices/indices; no game assets.
    with (DEST/'source_sphere.obj').open('w',encoding='ascii') as f:
        f.write('# Original 80FDBE60 study mesh. Original model scale/translation and UV transform applied.\n')
        f.write('# This is an analysis artifact; no Minecraft format, invented geometry or runtime export.\n')
        for p in positions:f.write('v '+' '.join(format(x,'.9g') for x in p)+'\n')
        for v in vertices:f.write('vt '+' '.join(format(v[3+i]*uv_scale[i]+uv_translate[i],'.9g') for i in range(2))+'\n')
        for v in vertices:f.write('vn '+' '.join(format(x,'.9g') for x in v[5:8])+'\n')
        for i in range(0,len(indices),3):
            f.write('f '+' '.join(f'{x+1}/{x+1}/{x+1}' for x in indices[i:i+3])+'\n')
    return result


def material(db):
    data=raw('80FC7095');stages={}
    for name,sh,tex,expr,constants,samplers in [
        ('vs',0x48,0x50,0x68,0x98,0x88),('ps',0x2c8,0x2d0,0x2e8,0x318,0x308)]:
        tag=f'{u32(data,sh):08X}';dxbc=(SOURCE/'shaders'/f'{tag}.dxbc').read_bytes()
        payload=f'{db.execute("SELECT class FROM entries WHERE hash=?",(int(tag,16),)).fetchone()[0]:08X}'
        assert dxbc==raw(payload) and dxbc[:4]==b'DXBC'
        assembly=disassemble(dxbc)
        (DEST/f'{tag}.asm').write_text(assembly,encoding='ascii')
        stages[name]=dict(shader=tag,reference_offset=sh,dxbc_sha256=digest(dxbc),source_payload=payload,
            textures=[dict(slot=u32(data,o),tag=f'{u32(data,o+4):08X}',reference_offset=o+4)
                      for o in array(data,tex,8,0x80807211)],
            expression_hex=bytes(data[o] for o in array(data,expr,1,0x80800009)).hex(),
            inline_constants=[dict(index=i,offset=o,bits=data[o:o+16].hex(),value=struct.unpack_from('<4f',data,o))
                              for i,o in enumerate(array(data,constants,16,0x80800090))],
            samplers=[dict(index=i,reference_offset=o,tag=f'{u32(data,o):08X}',record=data[o:o+16].hex())
                      for i,o in enumerate(array(data,samplers,16,0x808073f3))])
    assert stages['vs']['shader']=='80FDA886' and stages['ps']['shader']=='80FC7094'
    assert stages['vs']['expression_hex']=='3d190043003c1a4d4350'
    assert stages['ps']['expression_hex']=='4c0049214c014922'
    expected=['80C70BA6','80C70ECF','80C70DC5','80C709BC']
    assert [x['tag'] for x in stages['ps']['textures']]==expected
    uses=['RG warps base UV, then R noise at scrolling UV becomes LUT coordinate',
          'RGB lookup at (noise, 1-depthFade)',
          'R coverage sampled at 2*baseUV', 'R coverage sampled at baseUV']
    for tex,use in zip(stages['ps']['textures'],uses):
        tag=tex['tag'];h=raw(tag);fmt=u32(h,4)
        _,width,height,depth,layers=struct.unpack_from('<5H',h,12)
        reference=db.execute('SELECT class FROM entries WHERE hash=?',(int(tag,16),)).fetchone()[0]
        large=u32(h,0x24);payload=reference if large in (0,0xffffffff) else large
        source=raw(f'{payload:08X}');dds=(SOURCE/'textures'/f'{tag}.dds').read_bytes()
        assert dds[:4]==b'DDS ' and dds[148:]==source and u32(dds,128)==fmt
        tex.update(width=width,height=height,depth=depth,layers=layers,dxgi=fmt,
                   payload=f'{payload:08X}',payload_sha256=digest(source),dds_sha256=digest(dds),shader_use=use)
    supplemental_bytes=SUPPLEMENTAL_MATERIAL_AUDIT.read_bytes()
    supplemental=json.loads(supplemental_bytes)
    supplemental_samplers=supplemental['samplers_and_states']['samplers']
    assert [row['tag'] for row in stages['ps']['samplers']]==['80C70B8E','80C70D20']
    assert [row['header'] for row in supplemental_samplers]==['80C70B8E','80C70D20']
    for sampler,peer in zip(stages['ps']['samplers'],supplemental_samplers):
        sampler['resource_bytes']=raw(sampler['tag']).hex()
        header_tag=int(sampler['tag'],16)
        entry=db.execute('SELECT class,type,subtype,size FROM entries WHERE hash=?',(header_tag,)).fetchone()
        assert entry[1:]==(34,1,8)
        payload_tag=f'{entry[0]:08X}';payload=raw(payload_tag)
        assert len(payload)==52
        values=struct.unpack('<4IfII6f',payload)
        assert sampler['tag']==peer['header'] and payload_tag==peer['payload']
        assert payload.hex()==peer['payload_hex'] and digest(payload)==peer['payload_sha256']
        desc=dict(filter=values[0],address_u=values[1],address_v=values[2],address_w=values[3],
            mip_lod_bias=values[4],max_anisotropy=values[5],comparison_func=values[6],
            border_color=list(values[7:11]),min_lod=values[11],max_lod=values[12])
        assert desc==peer['d3d11_sampler_desc']
        expected=(21,1,1,1) if sampler['index']==0 else (20,3,3,3)
        assert values[:4]==expected
        sampler.update(shader_sampler_slot=sampler['index']+1,payload=payload_tag,
            payload_reference_source='Package entry class/reference word; eight-byte sampler header itself is zero',
            package_entry=dict(reference_class=f'{entry[0]:08X}',type=entry[1],subtype=entry[2],header_size=entry[3]),
            payload_hex=payload.hex(),payload_sha256=digest(payload),d3d11_sampler_desc=desc,
            filter_name='MIN_MAG_MIP_LINEAR' if values[0]==21 else 'MIN_MAG_LINEAR_MIP_POINT',
            address_uvw_name='WRAP' if values[1]==1 else 'CLAMP',
            payload_matches_supplemental_material_link_audit=True)
    result=dict(tag='80FC7095',sha256=digest(data),stages=stages,
        runtime_texture_inputs=[dict(slot=10,role='scene depth via integer Load',file_texture=False,binding_verified=False)],
        material_inputs=dict(vs_cb0_0='extern25 vec4[0]',vs_cb0_80='extern26 float[77]',
            ps_sampler1='sampler table row0',ps_sampler2='sampler table row1'),
        ps_texture_sampler_slots={'t0':1,'t1':2,'t2':1,'t3':1,'t10':'integer Load; no sampler'},
        source_sampler_descriptors_verified=True,
        live_sampler_object_creation_and_binding_verified=False,
        supplemental_material_link_audit=dict(path=SUPPLEMENTAL_MATERIAL_AUDIT.relative_to(ROOT).as_posix(),
            sha256=digest(supplemental_bytes),same_sampler_payloads_verified=True,
            emitter_bank5_to_material_extern25_checked_in_this_audit=False,
            actual_live_applicability_to_this_shell_verified=False),
        external_depth_provider_checked_in_this_audit=False,
        supplemental_scene_input_audit='scene_inputs/audit.json',
        original_render_pass_blend_cull_and_part_selection_verified=False,
        alpha_output=0,no_atlas_frame_selection_found=True)
    save('80FC7095_material.json',result)
    return result


def native_vm_checks(data,code,program):
    # Optional dependencies already available locally; no installation/network.
    sys.path.insert(0,str(_project_path(ROOT/'build/mobility-python')))
    import numpy as np
    from unicorn import Uc,UC_ARCH_X86,UC_MODE_64
    from unicorn.x86_const import (UC_X86_REG_GS_BASE,UC_X86_REG_RBP,UC_X86_REG_RCX,
        UC_X86_REG_RDX,UC_X86_REG_R8,UC_X86_REG_R9,UC_X86_REG_RSP,UC_X86_REG_RIP)
    uc=Uc(UC_ARCH_X86,UC_MODE_64);snapshots=[];source_text=None
    for name,address in [('text-1000.bin',0x1000),('rdata.bin',0x1b91000),('data.bin',0x1f11000)]:
        path=_project_path(ROOT/'build/native-d2-probe'/name);blob=path.read_bytes()
        uc.mem_map(address,(len(blob)+4095)//4096*4096);uc.mem_write(address,blob)
        snapshots.append(dict(path=path.relative_to(ROOT).as_posix(),rva=address,sha256=digest(blob)))
        if name=='text-1000.bin':source_text=blob
    heap=0x10000000;uc.mem_map(heap,0x200000)
    uc.reg_write(UC_X86_REG_GS_BASE,heap+0x100000)
    uc.mem_write(heap+0x100058,struct.pack('<Q',heap+0x110000))
    tls_index=struct.unpack('<I',uc.mem_read(0x330f0e0,4))[0]
    uc.mem_write(heap+0x110000+8*tls_index,struct.pack('<Q',heap+0x120000))
    uc.mem_write(heap+0x120000+0x9aa54,struct.pack('<I',0x7fffffff))
    # Snapshot preceded lazy lane-mask initialization. Execute the ORIGINAL
    # constant-copy block, stopping before CRT init-completion bookkeeping.
    uc.reg_write(UC_X86_REG_RBP,heap+0x30000)
    uc.emu_start(0x12744c6,0x1274585,count=1000)
    init=source_text[0x12744c6-0x1000:0x1274585-0x1000]
    (DEST/'original_vm_lane_mask_init.bin').write_bytes(init)
    raw_at=heap+0x10000;uc.mem_write(raw_at,data)
    read_at=heap+0x100;write_at=heap+0x200;seed_at=heap+0x300
    uc.mem_write(heap+0x40,struct.pack('<Q',seed_at))
    for bank in range(8):
        address=heap+0x1000+bank*0x1000
        uc.mem_write(read_at+8*bank,struct.pack('<Q',address))
        uc.mem_write(write_at+8*bank,struct.pack('<Q',address))
    code_at=heap+0x20000;stack=heap+0x7fff8;stop=heap+0x80000
    lengths=program['stage_byte_counts']
    def stage(index):
        chunk=code[sum(lengths[:index]):sum(lengths[:index+1])]
        if not chunk:return
        uc.mem_write(code_at,chunk);uc.mem_write(stack,struct.pack('<Q',stop))
        for offset,pointer in [(0x28,seed_at),(0x30,read_at),(0x38,write_at)]:
            uc.mem_write(stack+offset,struct.pack('<Q',pointer))
        for reg,value in [(UC_X86_REG_RCX,heap),(UC_X86_REG_RDX,code_at),(UC_X86_REG_R8,len(chunk)),
                          (UC_X86_REG_R9,raw_at+0x60),(UC_X86_REG_RSP,stack)]:uc.reg_write(reg,value)
        uc.emu_start(0x1271140,stop,count=50000)
        assert uc.reg_read(UC_X86_REG_RIP)==stop
    constants=np.array([x['values'] for x in program['constants']],dtype=np.float32)
    def sat(x):return np.clip(x,np.float32(0),np.float32(1))
    def cubic(t,index):
        a,b,c,d=constants[index]
        return sat((a*t+b)*(t*t)+(c*t+d))
    def lerp(t,index):return constants[index,0]+t*(constants[index+1,0]-constants[index,0])
    max_error=0.;records=[]
    for age in np.linspace(0,1,101,dtype=np.float32):
        uc.mem_write(heap+0x2000,bytes(0x1000))
        uc.mem_write(heap+0x2000+16+12,struct.pack('<f',age))
        stage(4)
        native=np.frombuffer(uc.mem_read(heap+0x2000,6*16),dtype='<f4').reshape(6,4).copy()
        expected=np.zeros((6,4),dtype=np.float32);expected[1,3]=age
        expected[3,3]=constants[0,0]*cubic(age,1)
        expected[4]=[constants[2,0]*cubic(age,3),lerp(cubic(age,4),5),
                     lerp(cubic(age,7),8),constants[10,0]*cubic(age,11)]
        expected[5,:2]=[lerp(cubic(age,12),13),cubic(age,15)]
        expected[3,:2]=[expected[4,0],expected[3,3]]
        expected[0]=[12,4,expected[3,0],expected[3,1]]
        np.testing.assert_allclose(native,expected,rtol=3e-6,atol=3e-6)
        max_error=max(max_error,float(np.max(abs(native-expected))))
        records.append(dict(age=float(age),bank1=native.tolist(),bank1_bits=native.view(np.uint32).tolist()))
    births=[]
    generator_frame=heap+0x40000;generator_context=heap+0x41000
    uc.mem_write(generator_frame,struct.pack('<Q',raw_at))
    uc.mem_write(generator_frame+0x10,struct.pack('<QQ',seed_at,generator_context))
    uc.mem_write(generator_context,struct.pack('<Q',raw_at+0x80))
    for bank in range(8):
        uc.mem_write(generator_context+8+8*bank,struct.pack('<Q',heap+0x1000+bank*0x1000))
    defaults=b''.join(struct.pack('<4f',*row['values']) for row in program['defaults'])
    uc.mem_write(heap+0x7000,defaults)
    def generator(address,output,position):
        uc.mem_write(stack,struct.pack('<Q',stop))
        for reg,value in [(UC_X86_REG_RCX,generator_frame),(UC_X86_REG_RDX,output),
                          (UC_X86_REG_R8,position),(UC_X86_REG_RSP,stack)]:uc.reg_write(reg,value)
        uc.emu_start(address,stop,count=50000)
        assert uc.reg_read(UC_X86_REG_RIP)==stop
    for seed in (0,1,123,0x80000000,0xffffffff):
        uc.mem_write(heap+0x6000,bytes(0x1000));uc.mem_write(seed_at,struct.pack('<I',seed))
        stage(7);stage(0)
        state=np.frombuffer(uc.mem_read(heap+0x6000,16),dtype='<f4').copy()
        next_seed=(1664525*seed+1013904223)&0xffffffff
        rng=np.float32(next_seed>>16)*np.float32(struct.unpack('<f',bytes.fromhex('80008037'))[0])
        np.testing.assert_allclose(state[2:],[-1+2*rng,rng],rtol=1e-6,atol=1e-6)
        local_position=heap+0x42000;local_velocity=heap+0x42010
        generator(0x11e13f0,local_position,0)
        generator(0x11e1050,local_velocity,local_position)
        p=struct.unpack('<4f',uc.mem_read(local_position,16));v=struct.unpack('<4f',uc.mem_read(local_velocity,16))
        np.testing.assert_array_equal(p,[0,0,0,1]);np.testing.assert_array_equal(v,[0,0,0,0])
        after_direction=next_seed
        for _ in range(3):after_direction=(1664525*after_direction+1013904223)&0xffffffff
        assert struct.unpack('<I',uc.mem_read(seed_at,4))[0]==after_direction
        births.append(dict(synthetic_seed=seed,seed_after_stage7=next_seed,bank5_0=state.tolist(),
                           local_position=p,local_velocity=v,seed_after_native_direction=after_direction,
                           direction_random_draws=3))
    # Stage 3 forwards native generator outputs. Arbitrary fixtures establish
    # the copies only, not generator shape, distribution or world transforms.
    uc.mem_write(heap+0x3000+2*16,struct.pack('<4f',1,2,3,4))
    uc.mem_write(heap+0x3000+3*16,struct.pack('<4f',5,6,7,8))
    uc.mem_write(heap+0x2000,bytes(0x1000));stage(3)
    copied=np.frombuffer(uc.mem_read(heap+0x2000,3*16),dtype='<f4').reshape(3,4)
    np.testing.assert_array_equal(copied[1,:3],[1,2,3]);np.testing.assert_array_equal(copied[2,:3],[5,6,7])
    save('native_vm_checks.json',dict(original_build=86657,original_vm_rva=0x1271140,
        source_snapshots=snapshots,lane_mask_init=dict(start=0x12744c6,end_exclusive=0x1274585,sha256=digest(init),
            method='Executed original constant-copy block in emulated data memory; no executable patch'),
        age_cases=len(records),stage4_max_absolute_error=max_error,age_records=records,
        emitter_init_cases=births,stage3_copy_check=True,
        scope='Original unmodified stage bytecode arithmetic under explicitly synthetic ages/seeds/generator vectors; no actual emitter dispatch or gameplay capture'))
    return dict(age_cases=len(records),stage4_max_absolute_error=max_error,emitter_init_cases=len(births),stage3_copy_check=True)


def main():
    DEST.mkdir(parents=True,exist_ok=True)
    db=sqlite3.connect(f'file:{(DEFAULT_OUT/"package_index.sqlite3").as_posix()}?mode=ro',uri=True)
    sequence_data=raw('80BC051A');node=sequence('80BC051A',sequence_data,{})['work'][2]
    assert node['particle_systems'][0]['tag']=='80FC707E'
    particle=raw('80FC707E')
    assert [u32(particle,o) for o in (0,0x14,0x18)]==[0x80bfb111,0x80fc7095,0x80fdbe61]
    program_data,code,program=source_program()
    model=geometry(db);material_record=material(db)
    checks=native_vm_checks(program_data,code,program)
    engine=json.loads((SOURCE/'analysis/engine_evidence.json').read_text(encoding='utf-8'))
    relevant={'particle_age_to_stage4','spawn_rate_accumulator','spawn_capacity_consumer',
              'emitter_init_stage0_burst','position_shape_selector','velocity_selector','random_direction'}
    fragments=[r for r in engine['fragments'] if r['name'] in relevant]
    for fragment in fragments:
        b=(SOURCE/'analysis/engine_86657'/f'{fragment["name"]}.bin').read_bytes()
        assert digest(b)==fragment['sha256']
    jump=[int(x,16) for x in engine['shape_jump_table']['targets']]
    assert jump[0]==0x11e1472
    rdata=(_project_path(ROOT/'build/native-d2-probe/rdata.bin')).read_bytes()
    assert struct.unpack_from('<4f',rdata,0x1bce9f0-0x1b91000)==(0,0,0,1)
    save('source_manifest.json',dict(build=86657,inputs=INPUTS,engine_fragments=fragments,
        position_selector=dict(value=0,jump_target=jump[0],constant_rva=0x1bce9f0,local_position=[0,0,0,1]),
        actual_skill_dispatch_verified=False,runtime_material_override_verified=False))
    summary=dict(scope='Original-source shell candidate analysis only',runtime_files_written=False,
        sequence='80BC051A',work_index=2,node=node,particle='80FC707E',program='80BFB111',
        material='80FC7095',layout='80FDBE61',model='80FDBE60',lifetime=.65,
        source_default_rate=1,source_default_burst=1,source_default_capacity=1,source_default_speed=0,
        original_local_geometry='unit sphere mesh',source_radius_curve_endpoints=[.25,7],
        vertex_count=model['vertex_count'],triangle_count=model['triangle_count'],
        checks=checks,skill_dispatch_verified=False,world_transform_verified=False,ready_to_port=False)
    save('summary.json',summary)
    write_report()
    print(json.dumps(summary,ensure_ascii=False,indent=2))


def write_report():
    (DEST/'球壳候选源逻辑.md').write_text('''# 原版球壳候选 80BC051A/work2：网格、发射与采样

本报告限于本地 D2 build 86657 的候选层。技能事件到该序列的实际选择尚未闭合，不能将它直接命名为已确认的脉冲手雷电离壳。所有输出仅写 analysis/shell，未改 Minecraft 代码或资源。

## 几何和来源

资源链为 `80BC051A/work2 → 80FC707E → program 80BFB111 / material 80FC7095 / layout 80FDBE61 → model 80FDBE60`。粒子资源的三个固定引用偏移依次是 `+0、+0x14、+0x18`；layout 类型数组在 `+0x10`、模型引用在 `+0x40`。

原模型包含 559 个顶点和 2880 个 uint16 索引，按 topology=3 解释为 960 个三角形。顶点步长32：float3位置、float2 UV、float3法线。模型 `+0x50` 的三轴缩放为约1.000213623，`+0x60` 平移为0；应用后每个顶点距原点0.999999765～1.000000099，确认单位球面几何。UV 原范围为[-1,1]，再用模型 `+0x70/+0x78` 的缩放和平移映射到约[0,1]。`source_sphere.obj` 只用于研究原始网格。

模型有两个part，都引用同一索引范围2880及内嵌材质80FEB81F，部分flags不同。尚未证明粒子渲染时如何覆盖内嵌材质、选part和设置剔除；不能把两个part当作已确认的双面重复绘制。

## 发射和生命周期

程序的默认数组映射bank6，不能当作粒子bank1初值。语义描述表在`+0x80`：寿命`+0x0A→bank6 scalar12=0.65`；连续率`+0x14→scalar15=1`；初始突发`+0x20→scalar14=1`；容量`+0x22→scalar13=1`；速度`+0x1E→scalar11=0`。年龄`+0x00→bank1 scalar7=p1.w`。这些角色依据已保存的原引擎消费者，源偏移和SHA见JSON。

位置选择器`program+0x115=0`进入`RVA011E1472`，装载(0,0,0,1)，随后应用三轴缩放，故局部出生位置为原点。方向选择器`+0x116=2`进入原随机方向生成器，仍消费三次LCG抽样，最终乘速度0得到零速度。不能因为速度为0就省掉随机抽样，它会影响之后的种子状态。网格扩张由VS使用的缩放曲线产生，不靠粒子向外移动。其世界坐标、附着与父级缩放仍待核实。

work节点开始字段为0、持续字段约0.0001秒；**这与单粒子0.65的寿命是不同字段**。没有依据将0.65套成节点发射窗口，或宣称每次技能脉冲必定播放该层。

八个VM阶段长度为`[19,0,0,32,161,0,0,5]`。stage7生成一个随机值写发射器bank5[0].w；stage0把其经恒等曲线转换为[-1,1]并写bank5[0].z；stage1、2、5、6为空；stage3复制原生生成位置和速度；stage4按粒子年龄更新以下属性。补充分析`../material_link/audit.json`已经追踪另一候选层80BFB10F/80FC6A18的通用CPU粒子bank5→extern25机制；本审计没有核对球壳实际draw是否采用该分支，故只记录该补充证据路径，保持本层实际适用性未确认。

设a为已夹到[0,1]的粒子归一化年龄，S表示夹到[0,1]。下式按源float常量展示数学含义，不声称字符串十进制与SSE逐位一致。

| 属性 | 原VM表达式 / 区间 | shader消费者 |
|---|---|---|
| 网格半径p4.z | 0.25+6.75*S(0.353760a³−1.680492a²+2.326733a)，0.25→7 | VS乘原单位球顶点；同时给PS深度软交叠宽度 |
| 扰动p4.y | 0.05+0.2a | PS t0的RG扰动UV |
| 溶解p4.w | 0.8*S(−1.957747a³+2.957747a²) | PS颜色阈值；还有原pow(2.2) |
| 强度p5.x | 0.5+699.5*S(−0.04a³+1.08a²−2.04a+1) | PS颜色与曝光输入相乘 |
| 可见性p5.y | S(−0.221154a³+1.442307a²−2.221154a+1) | VS可见性判断与PS覆盖强度 |
| 横向UV滚动 | 0.05a | p0.z，经VS输出给PS |
| 纵向UV滚动 | 0.5*S(−0.188889a³−0.261111a²+1.45a) | p0.w，经VS输出给PS |
| UV重复 | (12,4) | p0.xy，供PS噪声坐标使用 |

VS在粒子归一化年龄大于约0.999、可见性接近0或外部透明度接近0时移出屏幕。必须保留这些时间条件，不能只绘制一个持续膨胀的球。

## 贴图槽和PS逻辑

| PS槽 | 原纹理 | 运算 |
|---|---|---|
| t0 | 80C70BA6，512×512 DXGI72 | RG先扰动基础UV，再以滚动/重复UV采R，作为颜色表横坐标 |
| t1 | 80C70ECF，256×64 DXGI72 | 在(noise,1−depthFade)处查RGB颜色 |
| t2 | 80C70DC5，512×512 DXGI72 | 在2×基础UV处采R，作为电弧覆盖 |
| t3 | 80C709BC，256×256 DXGI80 | 在基础UV处采R，与t2覆盖相乘 |
| t10 | 运行时场景深度 | 整数Load读取，不在四张文件贴图表里 |

材质PS表在`+0x2D0`，槽号来自每项前四字节。DDS payload与原始资源逐字节核对；shader DXBC与源payload核对。

本层PS表达式`4c0049214c014922`把sampler表行0/1绑定到s1/s2。表项源偏移分别为`+0x9D0/+0x9E0`，引用80C70B8E/80C70D20；它们与闪电候选层共用同一对sampler。八字节header为0，真正52字节D3D11_SAMPLER_DESC来自包索引的reference/class字段，不能把header的0解释成point/wrap。

| shader槽 | sampler header → 原payload | 过滤 | U/V/W寻址 | 其余源值 |
|---|---|---|---|---|
| s1，供t0/t2/t3 | 80C70B8E → 80C70B8D | 0x15，MIN_MAG_MIP_LINEAR | 1/1/1，WRAP | LOD bias −0.5；anisotropy 1；comparison 1；border全0；LOD 0～FLT_MAX |
| s2，供t1 | 80C70D20 → 80C70D1F | 0x14，MIN_MAG_LINEAR_MIP_POINT | 3/3/3，CLAMP | 同上 |

两个payload分别以SHA-256 `6da67797a8d196718d4bd121b3be0cc17a1fbc429973952795bb4f4383a3425e`、`f178b9b1376eabe7d60d128edf374201dcbfa6cc285be6b66fa523d8adf81c8d`和`material_link/audit.json`逐字节交叉核对。这里确认源描述值和材质表达式；原D3D对象创建、实际GPU绑定及draw/pass覆盖仍没有实机捕获。t10使用整数Load，不使用sampler。

PS先按cb2把场景深度转为可比较的距离，再计算`depthFade=saturate((sceneDistance−clipW)/radius)`。这个值同时决定颜色表的第二坐标及最终覆盖。之后用法线与视线方向的点积平方产生角度权重，用相机距离产生约0.25到3源单位的近距离淡入；最终覆盖乘t2、t3、可见性、外部透明度和cb8控制量。RGB还受cb13曝光与固定通道系数影响，输出alpha为0。pass混合、深度、剔除状态尚未闭合。

本层没有发现四格图集的随机帧选择。它使用真实球面网格和连续UV噪声/电弧遮罩。中心闪电候选80BFB10F则使用沿轴的片、每粒子随机选图案、0.08～0.10短寿命、连续率20/突发15/容量20；两层应保留独立资源与生命周期。

## 原VM运算核对及未解项

`audit_pulse_shell.py`在Unicorn中执行原86657 VM `RVA01271140`，输入为本层未经改写的字节码，核对101个年龄样本、5个明确标记的测试随机种子及stage3复制。原section快照早于lane-mask惰性初始化，因此先执行原`012744C6～01274585`常量复制块，只跳过CRT初始化记账；没有替换运算代码。记录见`native_vm_checks.json`。

这些核对证明本层字节码计算，输入仍是研究夹具；它们不能证明实际技能调度、帧时间、出生数量、世界缩放、extern25绑定、现场深度输入或最终画面。后续[场景与相机输入专项](../scene_inputs/原版场景与相机输入.md)已补齐深度/尺寸提供机制及CB13曝光分量，实际pass/surface、曝光上游和CB8动态值仍未知；[原选择器专项](../native_selection/原引擎选择与派发表.md)已补齐分类/材质回退和逐项派发，真实脉冲入参仍未知。`summary.json`继续保持`ready_to_port=false`。

复跑：

```powershell
& 'C:/Users/Administrator/.cache/codex-runtimes/codex-primary-runtime/dependencies/python/python.exe' tools/destiny_skill_assets/audit_pulse_shell.py
```
''',encoding='utf-8')


if __name__=='__main__':
    main()
