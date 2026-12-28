"""Lower only Solar Grenade's three owned Compute DXBCs to GL43 SSBO stages.

Raw hexadecimal D3D disassembly retains float constants and integer RNG bits.
The original instruction body is separate from the explicit MC pool wrapper.
No source extraction, production install, Minecraft or Gradle operation.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import inspect
import json
import math
import os
from pathlib import Path
import re
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
sys.path.insert(0,str(_project_path(ROOT/'tools/destiny_skill_assets')))
from dxbc_assembly import disassemble
sys.path.insert(0,str(EV/'solar_grenade_sustain_candidate_run1'))
from prepare_source_candidate import read,save,ref,data,native,copy as checked_copy
import solar_tfx_bindings as tfx
from publish_solar_grenade_mesh_layers import wrappers,optional_scene_adapter
import compile_solar_closed_cpu_streams as cpu
import numpy as np

VERSION='245048.26.10.05.2202.v500_live.main'
COMPUTE=_project_path(Path('E:/A2/solar_element_compute_20261013_run1/compute'))

def split_operands(s):
    result=[];start=0;level=0
    for i,c in enumerate(s):
        if c in '([':level+=1
        elif c in ')]':level-=1
        elif c==','and level==0:result.append(s[start:i].strip());start=i+1
    result.append(s[start:].strip());return result

def operand(s):
    s=s.strip();neg=s.startswith('-')
    if neg:s=s[1:]
    absolute=s.startswith('|')and s.endswith('|')
    if absolute:s=s[1:-1]
    if s.startswith('l('):
        values=[v.strip()for v in s[2:-1].split(',')]
        if len(values)==1:values*=4
        if len(values)!=4 or any(not re.fullmatch(r'0x[0-9a-fA-F]{8}',v)for v in values):raise ValueError('Only exact hex immediate32 permitted: '+s)
        expression='uintBitsToFloat(uvec4('+','.join(v+'u'for v in values)+'))'
    else:
        match=re.fullmatch(r'(r\d+|vThreadID|cb\d+\[[^]]+\])(?:\.([xyzw]+))?',s)
        if not match:raise ValueError('Unsupported native operand '+s)
        base,swizzle=match.groups();swizzle=swizzle or'xyzw'
        if len(swizzle)==1:swizzle*=4
        if len(swizzle)!=4:raise ValueError('Unexpected source swizzle '+s)
        if base=='vThreadID':base='uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))'
        elif base.startswith('cb'):
            base='C_'+base
            base=re.sub(r'\[(r\d+)\.([xyzw])\s*\+\s*(\d+)\]',lambda m:'[int(floatBitsToInt('+m[1]+').'+m[2]+')+'+m[3]+']',base)
        expression='('+base+').'+swizzle
    if absolute:expression='abs('+expression+')'
    if neg:expression='-('+expression+')'
    return expression

def assign(dest,expression,index):
    m=re.fullmatch(r'(r\d+)\.([xyzw]+)',dest)
    if not m:raise ValueError('Unsupported destination '+dest)
    return f'vec4 nativeValue{index}={expression};{m[1]}.{m[2]}=nativeValue{index}.{m[2]};'

def lower(assembly,role):
    code=[];arrays={};temporary=0;opcounts={};instructions=[]
    for line in assembly.splitlines():
        line=line.strip()
        if not line or line.startswith('//')or line=='cs_5_0':continue
        op,_,tail=line.partition(' ');opcounts[op]=opcounts.get(op,0)+1
        if op=='dcl_constantbuffer':
            m=re.search(r'CB(\d+)\[(\d+)\]',tail);arrays['C_cb'+m[1]]=int(m[2]);continue
        if op=='dcl_temps':code.append('vec4 '+','.join('r'+str(i)for i in range(int(tail)))+';');continue
        if op.startswith('dcl_'):continue
        row=dict(index=len(instructions),opcode=op,operands=split_operands(tail)if tail else[],source=line);instructions.append(row)
        if op=='if_nz':code.append('if(floatBitsToUint('+operand(tail)+').x!=0u){');continue
        if op=='endif':code.append('}');continue
        if op=='ret':code.append('return;');continue
        args=row['operands'];sat=op.endswith('_sat');base=op[:-4]if sat else op
        if base=='store_uav_typed':
            if args[0]!='u0.xyzw':raise ValueError('Only original full float4 UAV writes are admitted')
            code.append('nativeOutput[int(floatBitsToUint('+operand(args[1])+').x)]='+operand(args[2])+';');continue
        if base.startswith('ld_indexable'):
            if len(args)!=3 or not args[2].startswith('t0.'):raise ValueError('Unexpected source buffer load')
            value='nativeInput[int(floatBitsToUint('+operand(args[1])+').x)].'+args[2].split('.')[1]
            code.append(assign(args[0],value,temporary));temporary+=1;continue
        if base=='sincos':
            v=operand(args[2]);code.append('vec4 nativeAngle'+str(temporary)+'='+v+';')
            code.append(assign(args[0],'sin(nativeAngle'+str(temporary)+')',temporary));temporary+=1
            code.append(assign(args[1],'cos(nativeAngle'+str(temporary-1)+')',temporary));temporary+=1;continue
        if base=='imul':
            if args[0]!='null':raise ValueError('Non-null signed high product needs dedicated semantics')
            dest=args[1];sources=args[2:]
        else:dest=args[0];sources=args[1:]
        v=[operand(x)for x in sources];u=['floatBitsToUint('+x+')'for x in v]
        value=None
        if base=='mov':value=v[0]
        elif base in ['add','mul','div']:value='('+v[0]+')'+{'add':'+','mul':'*','div':'/'}[base]+'('+v[1]+')'
        elif base=='mad':value='fma('+','.join(v)+')'
        elif base=='min':value='min('+','.join(v)+')'
        elif base=='max':value='max('+','.join(v)+')'
        elif base=='frc':value='fract('+v[0]+')'
        elif base=='round_ne':value='roundEven('+v[0]+')'
        elif base in ['dp2','dp3','dp4']:
            mask={'dp2':'xy','dp3':'xyz','dp4':'xyzw'}[base];value='vec4(dot(('+v[0]+').'+mask+',('+v[1]+').'+mask+'))'
        elif base=='ftou':value='uintBitsToFloat(uvec4('+v[0]+'))'
        elif base=='ftoi':value='intBitsToFloat(ivec4('+v[0]+'))'
        elif base=='utof':value='vec4('+u[0]+')'
        elif base=='itof':value='vec4(floatBitsToInt('+v[0]+'))'
        elif base in ['and','or','xor','iadd','imul','ishl','ushr']:
            symbol={'and':'&','or':'|','xor':'^','iadd':'+','imul':'*','ishl':'<<','ushr':'>>'}[base]
            value='uintBitsToFloat(('+u[0]+')'+symbol+'('+u[1]+'))'
        elif base=='imad':value='uintBitsToFloat('+u[0]+'*'+u[1]+'+'+u[2]+')'
        elif base in ['lt','ge','ult','uge','ieq','ine']:
            name={'lt':'lessThan','ge':'greaterThanEqual','ult':'lessThan','uge':'greaterThanEqual','ieq':'equal','ine':'notEqual'}[base]
            src=u if base in ['ult','uge','ieq','ine']else v
            value='uintBitsToFloat(uvec4('+name+'('+','.join(src)+'))*0xffffffffu)'
        elif base=='movc':value='mix('+v[2]+','+v[1]+',notEqual('+u[0]+',uvec4(0u)))'
        if value is None:raise ValueError('Native opcode not implemented: '+line)
        if sat:value='clamp('+value+',0.0,1.0)'
        code.append(assign(dest,value,temporary));temporary+=1
    prefix='#version 430\nlayout(local_size_x=64,local_size_y=1,local_size_z=1)in;\nlayout(std430,binding=0)readonly buffer NativeInput{vec4 nativeInput[];};\nlayout(std430,binding=1)writeonly buffer NativeOutput{vec4 nativeOutput[];};\n'
    prefix+='\n'.join('uniform vec4 '+name+'['+str(rows)+'];'for name,rows in arrays.items())+'\n'
    original_function='void nativeSource(){\n'+'\n'.join(code)+'\n}\n'
    if role=='birth':
        wrapper='''// Explicit MC pool policy; original nativeSource instruction body above.
layout(std430,binding=3)buffer McCounters{uint mcCounters[];};
uniform bool MCRespawnOnly;
void main(){
 uint tid=gl_GlobalInvocationID.x;uint count=uint(C_cb0[89].x+0.5);
 if(tid>=count)return;
 if(MCRespawnOnly&&nativeInput[tid*4u].w<1.0){
  for(uint row=0u;row<4u;row++)nativeOutput[tid*4u+row]=nativeInput[tid*4u+row];
  return;
 }
 nativeSource();atomicAdd(mcCounters[1],1u);
}
'''
    elif role=='prepare':
        wrapper='''// MC occupied/alive count, reset separately before prepare.
layout(std430,binding=3)buffer McCounters{uint mcCounters[];};
void main(){
 uint tid=gl_GlobalInvocationID.x;uint count=uint(C_cb0[88].x+0.5);
 if(tid>=count)return;
 nativeSource();if(nativeInput[tid*4u].w<1.0)atomicAdd(mcCounters[0],1u);
}
'''
    else:wrapper='void main(){nativeSource();}\n'
    return prefix+original_function+wrapper,dict(register_arrays=arrays,thread_group=[64,1,1],opcounts=opcounts,instructions=instructions,
        arithmetic='Original DXBC hex literals; uint32 register bit reinterpretation, fma for native mad; no decompiled decimal constants',
        MC_wrapper='64-slot normalized-age>=1 recycling and 2uint counters'if role=='birth'else'entrypoint only')

def decode_compute_tfx(stage):
    source=inspect.getsource(tfx.base.decode)
    source=source.replace('elif op in (74,75,76,77):','elif op in (74,75,76,77,79):').replace("77:'texture'","77:'texture',79:'uav'")
    source=source.replace('elif op in (86,88):','elif op in (86,87,88,89):').replace("kind='texture' if op==86 else 'sampler'","kind={86:'texture',87:'opaque_resource_0x57',88:'sampler',89:'uav'}[op]")
    namespace=dict(vars(tfx.base));exec(source,namespace)
    result=namespace['decode'](dict(stage,tfx_bytecode=stage['bytecode']))
    if result['status']!='decoded':raise ValueError(result.get('reason'))
    result['resource_semantics_boundary']='79 PushExternInputUav and89 SetShaderUav confirmed current Tiger enum; 87 Unk49 remains opaque. MC binds explicit input/output SSBO, not recovered native resource ABI.'
    return result

def main():
    ap=argparse.ArgumentParser(description=__doc__);ap.add_argument('--out',type=Path,required=True);ap.add_argument('--install',action='store_true');args=ap.parse_args();out=args.out.resolve()
    if os.path.exists(native(out)):raise ValueError('Fresh output required')
    os.makedirs(native(out))
    inputs=read(EV/'solar_element_sources_run1/direct_particle_inputs.json');owner=read(EV/'solar_grenade_sustain_candidate_run1/source_candidate_run2/source_chain.json')
    particles=[x for x in inputs['particles']if x['particle']in ['80C3212A','80C3212C']]
    assert len(particles)==2 and all(p['program']=='80C3211C'and p['raster_material']=='80C32128'for p in particles)
    save(out/'source_chain.json',dict(exact_owned_sequence_work=[0,1],sequence='80C3474F',wrapper='80A5A74D',inventory_hash=2216698406,
        frozen_owner=owner,particles=particles,phase_and_count_known=False))
    for p in particles:checked_copy(p['source']['path'],out/'source/particles'/(p['particle']+'.bin'),p['source']['sha256'])
    checked_copy('E:/A2/solar_element_inputs_20261013_run1/raw/80C3211C.bin',out/'source/80C3211C.bin')
    checked_copy(EV/'solar_element_cpu_programs_run3/80C3211C/decoded.json',out/'source/80C3211C_decoded.json')
    originals={x['material']:x for x in read(COMPUTE/'materials.json')};resources=out/'resources/assets/destiny2mod';kernels={}
    for role,tag in [('birth','80C3211F'),('update','80C32124'),('prepare','80C32126')]:
        row=originals[tag];binary=COMPUTE/(tag+'_Compute.bin');assembly=disassemble(data(binary));program,contract=lower(assembly,role)
        checked_copy(binary,out/'source/compute'/binary.name,row['dxbc_sha256'])
        checked_copy(COMPUTE/(tag+'_Compute.hlsl'),out/'source/compute'/(tag+'_Compute.hlsl'))
        path=out/'source/compute'/(tag+'.asm');os.makedirs(native(path.parent),exist_ok=True)
        with open(native(path),'w',encoding='ascii')as f:f.write(assembly)
        path=resources/f'native_skills/vfx/solar_compute/{tag.lower()}_{role}.comp';os.makedirs(native(path.parent),exist_ok=True)
        with open(native(path),'w',encoding='utf8',newline='\n')as f:f.write(program)
        save(out/f'compute/{tag}_lowering.json',dict(contract,source_DXBC=ref(binary),source_assembly=ref(out/'source/compute'/(tag+'.asm'))))
        kernels[role]=dict(material=tag,resource='destiny2mod:'+path.relative_to(resources).as_posix(),sha256=ref(path)['sha256'],
            register_arrays=contract['register_arrays'],source_static_rows=row['cbuffer'],source_tfx_AST=decode_compute_tfx(row),
            input_binding=0,output_binding=1,input_stride_vec4=0 if role=='birth' else 4,output_stride_vec4=8 if role=='prepare' else 4,thread_group=[64,1,1],
            source_DXBC=ref(binary),source_material=row,
            MC_providers=dict(buffer_base0=True,count='MC64 fixed slots',birth_ordinal_base='MC deterministic dispatch slot sequence: simulationStep*64; actual cumulative births are independent GPU counter[1]',seed='MC event seed',
                delta_seconds='MC fixed simulation step1/60',field_seconds='MC live field elapsed time',emitter_frames='MC identity local relative transforms; outer source+X maps field normal',
                Generic2=[1,1,1,0],Generic3=[0,1,0,0],Generic3_X_expression=dict(op='saturate',arg=dict(op='fraction',arg=dict(op='skill_input',key='clock_seconds'))),native_engine_ABI_recovered=False))
    tag='80C32128';folder=EV/f'solar_element_materials_run1/materials/{tag}';material=read(folder/'material.json');shader='native_solar_compute_'+tag.lower();arrays={};textures=[];samplers=[];adapters={};pschanges=[]
    from export_solar_mc_adapters import shader_reads,live_outputs
    for stage,st in material['stages'].items():
        code=data(folder/(stage+'.glsl')).decode('utf8');abi=st['abi'];tf=tfx.decode(st['original_material_stage']);assert tf['status']=='decoded'
        if stage=='Vertex':
            code,unused=wrappers(code,abi,stage)
            code=code.replace('#version 330','#version 430',1)
            code=re.sub(r'uniform vec4 V_inputs\[8\];','layout(std430,binding=2)readonly buffer SourceRender{vec4 sourceRender[];};',code)
            for i in range(8):code=code.replace('V_inputs['+str(i)+']','sourceRender[uint(gl_InstanceID)*8u+'+str(i)+'u]')
            code=code.replace('uint(gl_VertexID)','uint(Position.x)')
        else:
            code,unused=wrappers(code,abi,stage);code,pschanges=optional_scene_adapter(code)
        suffix='.vsh'if stage=='Vertex'else'.fsh';path=resources/f'shaders/core/{shader}{suffix}';os.makedirs(native(path.parent),exist_ok=True)
        with open(native(path),'w',encoding='utf8',newline='\n')as f:f.write(code)
        for key in ['original_hlsl','original_dxbc']:
            r=st[key];checked_copy(r['path'],out/'source/raster'/_project_path(Path(r['path'])).name,r['sha256'])
        checked_copy(folder/(stage+'.glsl'),out/'source/raster'/(stage+'.glsl'))
        arrays.update({x['uniform']:x['rows']for x in abi['cbuffers']})
        outputs,required=live_outputs(dict(st['original_material_stage'],stage_name=stage),tf,shader_reads(data(folder/(stage+'.glsl')).decode('utf8')))
        adapters[stage]=dict(material_uniform=('V'if stage=='Vertex'else'P')+'_cb0',source_static_rows=st['original_material_stage']['cbuffer'],live_tfx_outputs=outputs,required_inputs=required,
            source_shader_cb_reads=shader_reads(data(folder/(stage+'.glsl')).decode('utf8')))
        for pair in abi['texture_sampler_pairs']:
            slot=int(re.search(r'\d+',pair['source_texture'])[0])
            if slot in [20,21]:continue
            tx=next(x for x in st['texture_inputs']if x['slot']==slot);binding=next(x for x in tf['bindings']if x['kind']=='sampler'and x['encoded_target']&31==int(re.search(r'\d+',pair['source_sampler'])[0]))
            sampler=next(x for x in st['original_material_stage']['samplers']if x['index']==binding['expression']['index']);mips=[]
            for mip in tx['mips']:
                name=f"native_skills/vfx/solar_compute/{tx['tag'].lower()}_{tx['native_full_byte_sha256'][:12]}_m{mip['mip']}"
                checked_copy(mip['source']['path'],resources/f'textures/{name}.png',mip['source']['sha256'])
                mips.append(dict(texture='destiny2mod:'+name,width=mip['width'],height=mip['height'],source_png_sha256=mip['sha256']))
            textures.append(dict(uniform=pair['uniform'],filter=sampler['filter'],anisotropy=int(sampler['max_anisotropy']),source=dict(texture=mips[0]['texture'],mips=mips,srgb=tx['srgb'],wrap=[sampler['address_u']==1,sampler['address_v']==1],lod=[sampler['mip_bias'],sampler['min_lod'],min(sampler['max_lod'],len(mips)-1),sampler['max_anisotropy']])))
            samplers.append(dict(name=pair['uniform']))
    save(resources/f'shaders/core/{shader}.json',dict(vertex='destiny2mod:'+shader,fragment='destiny2mod:'+shader,attributes=['Position','UV0'],samplers=samplers,uniforms=[]))
    raster=dict(tag=tag,shader='destiny2mod:'+shader,output='source_color_additive',register_arrays=arrays,adapter_profile=dict(stages=adapters),textures=textures,requires_scene_depth=False,sampler_count=len(samplers),bank1_read_lanes={},
        render_SSBO_binding=2,render_stride_vec4=8,geometry_description='source VS generated velocity-aligned billboard; six corner indices0/1/2/2/1/3, instanced per prepared slot',
        original_render_states=material['original_render_states'],source_material=ref(folder/'material.json'),optional_scene_adapter=pschanges)
    # The native CPU produces birth transform3 through a known offset/half-turn.
    # MC's world field has no source held attachment. Supply an explicit inverse
    # attachment input, then evaluate the ORIGINAL stage2; don't overwrite its
    # known producer with a guessed identity output.
    cpu_program=read(out/'source/80C3211C_decoded.json')
    birth_machine=cpu.StrictMachine(cpu_program,123)
    birth_machine.host_scalars[1]=0
    birth_machine.transforms[1]=np.array([[0,-.1,0,1],[0,0,-1,0]],np.float32)
    birth_machine.supply(5,2,(0,),(1,),'Explicit MC emitter strength, original provider unknown')
    for stage in cpu.BIRTH_STAGES:birth_machine.stage(stage)
    frame_inputs={str(i):[[float(v)for v in row]for row in birth_machine.transforms[i]]for i in [0,1,2,3]}
    profile=dict(schema=1,source_version=VERSION,inventory_hash=2216698406,particles=['80C3212A','80C3212C'],active_source_particle='80C3212A',sibling_2C_not_implicitly_combined=True,
        kernels=kernels,raster=raster,mc_policy=dict(event='field_start',initial_birth_count=64,max_particles=64,fixed_step_seconds=1/60,
            respawn='MC64 slot pool; normalizedAge>=1 invokes original birth, live slot copies4 state rows',local_X_axis='field_normal',field_normal_fallback=[0,1,0],
            mc_generic2=[1,1,1,0],mc_generic3=[0,1,0,0],generic3_x_expression=dict(op='saturate',arg=dict(op='fraction',arg=dict(op='skill_input',key='clock_seconds'))),
            generic3_y_expression=dict(op='constant',value=[1,1,1,1]),
            Generic2_unknown_lanes='X source emitter-strength input; Y prepare size strength; Z raster visibility. All are explicit MC1, not CPU-produced native values',
            particle77=1,particle71=0,emitter_transform_slots=[2,3],emitter_local_frames=frame_inputs,native_attachment_restored=False,
            cpu_birth_attachment_adapter='MC input frame1 explicitly neutralizes source offset/half-turn, then ORIGINAL CPU stage2 produces frame3; no guessed replacement of known source producer',
            native_rate_restored=False,Generic3_source='X=CPUstage2@31 saturate(frac(host1)), host1 explicitly MC field clock. Y=CPUstage0@4 Generic2.X. ZW unused padding',counter_binding=3,
            counter_semantics=['MC occupied/alive count; clear only this first uint before prepare, not visible-pixel count','MC cumulative births; clear on field creation only, read both only in snapshot']),
        state_contract=dict(stride_bytes=64,velocity='row0.xyz',normalized_age='row0.w, update +=delta/life',position='row1.xyz',lifetime_seconds='row2.w .5..1.5',roll='row2.x',birth_ordinal='row2.y',source_randoms='row3.xyzw',
            prepare_stride_bytes=128,render_native_death_gate='prepared row1.w>0.999000013',native_schedule_known=False),
        source_chain=ref(out/'source_chain.json'),production_installed=args.install,MC_run=False)
    save(resources/'native_skills/vfx/solar_grenade_compute_profile.json',profile)
    files=[dict(path='src/main/resources/assets/destiny2mod/'+p.relative_to(_project_path(Path(native(resources)))).as_posix(),sha256=ref(p)['sha256'],bytes=p.stat().st_size)for p in sorted(_project_path(Path(native(resources))).rglob('*'))if p.is_file()]
    protected=[ref(_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_skills/vfx'/p))for p in ['solar_cpu_layers.json','solar_grenade_mesh_profiles.json']]
    if args.install:
        resource_root=(_project_path(ROOT/'src/main/resources')).resolve()
        for row in files:
            relative=_project_path(Path(row['path'])).relative_to('src/main/resources');target=(resource_root/relative).resolve();target.relative_to(resource_root)
            source=out/'resources'/relative
            if os.path.exists(native(target)):
                row['before_sha256']=ref(target)['sha256'];checked_copy(target,out/'before'/relative,row['before_sha256'])
            # Only the exact checked, generated paths in this batch are replaced;
            # the old bytes above are preserved before an intentional revision.
            payload=data(source)
            if hashlib.sha256(payload).hexdigest()!=row['sha256']:raise ValueError('Publication source SHA changed')
            os.makedirs(native(target.parent),exist_ok=True)
            with open(native(target),'wb')as f:f.write(payload)
            if ref(target)['sha256']!=row['sha256']:raise ValueError('Installed resource SHA mismatch')
        for old in protected:
            if ref(old['path'])['sha256']!=old['sha256']:raise ValueError('Protected mesh/core profile changed')
    save(out/'receipt.json',dict(schema=1,tool=ref(__file__),resources=len(files),files=files,profile_resource='destiny2mod:native_skills/vfx/solar_grenade_compute_profile.json',
        source_only=not args.install,original_compute_kernels=3,original_raster_materials=1,original_native_textures=2,native_mips=17,
        previous_mesh_resources_unchanged=True,protected_profiles=protected,GPU_run=False,MC_run=False,production_installed=args.install,
        corrected_previous_mesh_size='80C32143 actual native VS scale is v7.y≈.069, not v6.w. Previous frozen reports remain historical; no scale boost.',
        unknowns=['Native emission count/phase/attachment','MC pool is explicit adaptation','Original optional scene visibility replaced explicitly']))
    print(json.dumps(dict(out=str(out),resources=len(files),profile=str(resources/'native_skills/vfx/solar_grenade_compute_profile.json'))))

if __name__=='__main__':main()
