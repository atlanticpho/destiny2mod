"""Stage the owned 3575D GPU particle with its original volume and raster.

This is a bounded MC single-burst adapter, not the recovered D2 scheduler.
Preserves native DXBC instruction bodies and CPU-derived uniforms. Publishes
only into a fresh candidate directory; installation is a separate operation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import json
import re
import sys
from pathlib import Path

ROOT = _project_path(Path(__file__)).resolve().parents[3]
sys.path[:0] = [str(_project_path(ROOT/'build/weapon-tools/python')),str(_project_path(Path(__file__)).parent),str(_project_path(ROOT/'tools/weapon_pipeline'))]
import prepare_solar_grenade_compute as base
import prepare_solar_grenade_field_owner as helper
import compile_solar_closed_cpu_streams as cpu
import solar_tfx_bindings as tfx
from export_solar_mc_adapters import shader_reads,live_outputs
from publish_solar_grenade_mesh_layers import wrappers,optional_scene_adapter

SOURCE=helper.EV/'solar_grenade_a7bd_candidate_run1'
COMPUTE=_project_path(Path('E:/A2/solar_grenade_a7bd_compute_20261013_run1/compute'))

def text(path,content):
    p=_project_path(Path(helper.wp(path)));p.parent.mkdir(parents=True,exist_ok=True)
    p.write_text(content,encoding='utf-8',newline='\n')

def copy(source,target,expected=None):
    payload=helper.raw(source)
    if expected and helper.ref(source)['sha256']!=expected:raise ValueError('Source changed '+str(source))
    p=_project_path(Path(helper.wp(target)));p.parent.mkdir(parents=True,exist_ok=True);p.write_bytes(payload)

def main():
    ap=argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--out',type=Path,required=True)
    ap.add_argument('--volume-manifest',type=Path,required=True)
    ap.add_argument('--compute-source',type=Path,required=True)
    args=ap.parse_args();out=args.out.resolve()
    if _project_path(Path(helper.wp(out))).exists():raise FileExistsError('Fresh candidate output required')
    resources=out/'resources/assets/destiny2mod'
    volume_receipt=helper.read(args.volume_manifest)
    if not volume_receipt['passed'] or not volume_receipt['before_after_source_lock_verified']:
        raise ValueError('Incomplete source volume export')
    volume=dict(volume_receipt['texture'],tag=volume_receipt['texture_tag'])
    header=helper.read(volume['header']['path'])
    volume.update(dimension=header['dimension'],mip_levels=len(volume['exported_mips']))
    # The extractor's metadata is kept whole; only its exact tight RGBA8
    # payload is used at run time. No generated or flattened texture allowed.
    if volume['tag']!='80D8A478' or volume['dimension']!='D3' or volume['mip_levels']!=1:
        raise ValueError('Wrong original volume contract')
    vr=volume['rgba_mip0'];vp='native_skills/vfx/solar_a7bd_gpu/80d8a478_rgba8.bin'
    copy(vr['path'],resources/vp,vr['sha256'])
    if volume['width']*volume['height']*volume['depth']*4!=vr['bytes']:
        raise ValueError('Volume packing differs')
    copy(args.volume_manifest,out/'source/volume_manifest.json')
    kernels={};originals={r['material']:r for r in helper.read(COMPUTE/'materials.json')}
    roles=[('birth','80C35755'),('update','80C35758'),('prepare','80C35759')]
    for role,tag in roles:
        src=args.compute_source;abi=helper.read(src/f'{tag}_abi.json')
        if not abi.get('integer_source_negation'):raise ValueError('Integer bit negation semantics must be recorded')
        code=helper.raw(src/f'{tag}.comp').decode('utf-8').replace('\r\n','\n')
        end='void main(){nativeSource();}\n'
        if not code.endswith(end):raise ValueError('Source-only wrapper changed')
        if role=='birth':
            wrapper='''// Explicit MC single birth; no recycling or invented emission curve.
layout(std430,binding=3)buffer McCounters{uint mcCounters[];};
void main(){uint tid=gl_GlobalInvocationID.x;
 if(tid>=uint(C_cb0[89].x+0.5))return;
 nativeSource();atomicAdd(mcCounters[1],1u);
}
'''
        elif role=='prepare':
            wrapper='''layout(std430,binding=3)buffer McCounters{uint mcCounters[];};
void main(){uint tid=gl_GlobalInvocationID.x;
 if(tid>=uint(C_cb0[88].x+0.5))return;
 nativeSource();if(nativeInput[tid*3u].w<1.0)atomicAdd(mcCounters[0],1u);
}
'''
        else:wrapper=end
        code=code[:-len(end)]+wrapper
        name=f'native_skills/vfx/solar_a7bd_gpu/{tag.lower()}_{role}.comp'
        text(resources/name,code)
        original=originals[tag]
        for suffix in ['bin','hlsl']:copy(COMPUTE/f'{tag}_Compute.{suffix}',out/f'source/compute/{tag}_Compute.{suffix}')
        copy(src/f'{tag}.asm',out/f'source/compute/{tag}.asm')
        kernels[role]=dict(material=tag,resource='destiny2mod:'+name,sha256=helper.ref(resources/name)['sha256'],
            register_arrays=abi['register_arrays'],source_static_rows=original['cbuffer'],source_tfx_AST=base.decode_compute_tfx(original),
            input_binding=0,output_binding=1,input_stride_vec4=0 if role=='birth' else 3,
            output_stride_vec4=4 if role=='prepare' else 3,thread_group=[64,1,1],source_DXBC=helper.ref(COMPUTE/f'{tag}_Compute.bin'))
    tag='80C3575A';folder=SOURCE/f'material_stage_run1/materials/{tag}';material=helper.read(folder/'material.json')
    shader='native_solar_a7bd_gpu_'+tag.lower();arrays={};textures=[];samplers=[];adapters={};pschanges=[]
    for stage,st in material['stages'].items():
        original_code=helper.raw(folder/(stage+'.glsl')).decode('utf-8');abi=st['abi']
        tf=tfx.decode(st['original_material_stage'])
        if tf['status']!='decoded':raise ValueError('Unconverted raster TFX')
        code,slots=wrappers(original_code,abi,stage)
        code=code.replace('in vec3 NativeNormal;\n','')
        if stage=='Vertex':
            if slots!=4:raise ValueError('35759 prepares exactly four vec4s')
            code=code.replace('#version 330','#version 430',1)
            code=code.replace('uniform vec4 V_inputs[4];','layout(std430,binding=2)readonly buffer SourceRender{vec4 sourceRender[];};')
            for i in range(4):code=code.replace(f'V_inputs[{i}]',f'sourceRender[uint(gl_InstanceID)*4u+{i}u]')
            code=code.replace('uint(gl_VertexID)','uint(Position.x)')
        else:code,pschanges=optional_scene_adapter(code)
        suffix='.vsh' if stage=='Vertex' else '.fsh'
        text(resources/f'shaders/core/{shader}{suffix}',code)
        for key in ['original_hlsl','original_dxbc']:
            r=st[key];copy(r['path'],out/'source/raster'/_project_path(Path(r['path'])).name,r['sha256'])
        copy(folder/(stage+'.glsl'),out/'source/raster'/(stage+'.glsl'))
        arrays.update({x['uniform']:x['rows'] for x in abi['cbuffers']})
        outputs,required=live_outputs(dict(st['original_material_stage'],stage_name=stage),tf,shader_reads(original_code))
        adapters[stage]=dict(material_uniform=('V' if stage=='Vertex' else 'P')+'_cb0',source_static_rows=st['original_material_stage']['cbuffer'],
            live_tfx_outputs=outputs,required_inputs=required,source_shader_cb_reads=shader_reads(original_code))
        for pair in abi['texture_sampler_pairs']:
            slot=int(re.search(r'\d+',pair['source_texture'])[0])
            if slot in [20,21]:continue
            tx=next(x for x in st['texture_inputs'] if x['slot']==slot)
            binding=next(x for x in tf['bindings'] if x['kind']=='sampler' and x['encoded_target']&31==int(re.search(r'\d+',pair['source_sampler'])[0]))
            sampler=next(x for x in st['original_material_stage']['samplers'] if x['index']==binding['expression']['index'])
            mips=[]
            for mip in tx['mips']:
                name=f"native_skills/vfx/solar_a7bd_gpu/{tx['tag'].lower()}_{tx['native_full_byte_sha256'][:12]}_m{mip['mip']}"
                copy(mip['source']['path'],resources/f'textures/{name}.png',mip['source']['sha256'])
                mips.append(dict(texture='destiny2mod:'+name,width=mip['width'],height=mip['height'],source_png_sha256=mip['sha256']))
            textures.append(dict(uniform=pair['uniform'],filter=sampler['filter'],anisotropy=int(sampler['max_anisotropy']),source=dict(texture=mips[0]['texture'],mips=mips,srgb=tx['srgb'],
                wrap=[sampler['address_u']==1,sampler['address_v']==1],lod=[sampler['mip_bias'],sampler['min_lod'],min(sampler['max_lod'],len(mips)-1),sampler['max_anisotropy']])))
            samplers.append(dict(name=pair['uniform']))
    helper.save(resources/f'shaders/core/{shader}.json',dict(vertex='destiny2mod:'+shader,fragment='destiny2mod:'+shader,attributes=['Position','UV0'],samplers=samplers,uniforms=[]))
    raster=dict(tag=tag,shader='destiny2mod:'+shader,output='source_color_additive',register_arrays=arrays,adapter_profile=dict(stages=adapters),textures=textures,
        requires_scene_depth=False,sampler_count=len(samplers),bank1_read_lanes={},render_SSBO_binding=2,render_stride_vec4=4,
        original_render_states=material['original_render_states'],source_material=helper.ref(folder/'material.json'),optional_scene_adapter=pschanges)
    program=helper.read(SOURCE/'cpu/80C3574F/decoded.json');vm=cpu.StrictMachine(program,123)
    vm.supply(5,3,(0,1,2,3),(1,0,1,0),'Explicit MC constant Generic3, no native provider claim')
    for stage in cpu.BIRTH_STAGES:vm.stage(stage)
    generic_rows=[]
    for reg in (3,4,5):
        value=[float(x) if (5,reg,lane) in vm.valid else 0. for lane,x in enumerate(vm.banks[5,reg])]
        generic_rows.append(dict(register=reg,expression=dict(op='constant',value=value),valid_lanes=[1]*4,
            original_written_lanes=[int((5,reg,l) in vm.valid) for l in range(4)],unused_lane_padding='zero only for GPU-unread lanes'))
    life=float(vm.banks[5,4][3])
    if abs(life-.75)>1e-7:raise ValueError('Original life changed')
    helper.save(out/'source/CPU_closure.json',dict(program=program,explicit_MC_Generic3=[1,0,1,0],source_stage_order=list(cpu.BIRTH_STAGES),
        generic_rows=generic_rows,source_lifetime_seconds=life,source_emission_control_not_used=float(vm.banks[2,0][3]),native_provider_and_rate_recovered=False))
    frames={str(i):[[float(v) for v in r] for r in vm.transforms[i]] for i in [0,1,3,4]}
    tf=base.decode_compute_tfx(originals['80C35758'])
    binding=next(x for x in tf['bindings'] if x['kind']=='sampler' and x['encoded_target']&31==1)
    sampler=next(x for x in volume_receipt['material_binding']['samplers'] if x['index']==binding['expression']['index'])
    if sampler['filter']!=21 or [sampler['address_'+a] for a in 'uvw']!=[1,1,1]:
        raise ValueError('Expected original linear wrap3D sampler; additional modes need explicit runtime support')
    profile=dict(schema=1,source_version=base.VERSION,inventory_hash=2216698406,active_source_particle='80C3575D',kernels=kernels,raster=raster,
        lifetime_seconds=life,cpu_generic_rows=generic_rows,volume=dict(resource='destiny2mod:'+vp,sha256=vr['sha256'],width=volume['width'],height=volume['height'],depth=volume['depth'],
            filter=sampler['filter'],wrap=[sampler['address_u']==1,sampler['address_v']==1,sampler['address_w']==1],mip_levels=1,
            mip_bias=sampler['mip_bias'],min_lod=sampler['min_lod'],max_lod=0,source_max_lod=sampler['max_lod'],anisotropy=sampler['max_anisotropy'],
            source_tag='80D8A478',source_manifest=helper.ref(args.volume_manifest)),
        mc_policy=dict(event='field_start',initial_birth_count=64,max_particles=64,fixed_step_seconds=1/60,counter_binding=3,mc_field_binding_enabled=True,
            outer_frame='MC identity rotation and camera-relative field center',mc_generic3=[1,0,1,0],emitter_local_frames=frames,emitter_transform_slots={'birth':[3,1],'update':[0,0,1,0,4]},particle77=1,particle71=0,
            source_phase_verified=False,respawn=False,MC_mapping='One64-particle birth at actual MC field_start, source life .75s, no replenishment; native phase and count unresolved',
            generic_boundary='Generic3 X=1 emitter strength, Y=0, Z=1 visibility, W=0 fixed source phase. Native dynamic producers unresolved. All CPU0/1 equations preserved at these declared inputs.'),
        source_chain=helper.ref(SOURCE/'direct_particle_inputs.json'),source_CPU_closure=helper.ref(out/'source/CPU_closure.json'),
        original_optional_scene_visibility=False,original_whole_effect=False,MC_run=False)
    helper.save(resources/'native_skills/vfx/solar_grenade_a7bd_compute_profile.json',profile)
    files=[dict(path='src/main/resources/assets/destiny2mod/'+p.relative_to(_project_path(Path(helper.wp(resources)))).as_posix(),sha256=helper.ref(p)['sha256'],bytes=p.stat().st_size)
        for p in sorted(_project_path(Path(helper.wp(resources))).rglob('*')) if p.is_file()]
    helper.save(out/'receipt.json',dict(schema=1,tool=helper.ref(__file__),files=files,resources=len(files),source_particle='80C3575D',original_compute_stages=3,original_materials=1,
        original_volume=helper.ref(args.volume_manifest),source_RGB_alpha_size_equations_preserved=True,MC_inputs_explicit=True,production_installed=False,GPU_executed=False,MC_run=False))
    print(json.dumps(dict(out=str(out),resources=len(files),lifetime_seconds=life,production_installed=False)))

if __name__=='__main__':main()
