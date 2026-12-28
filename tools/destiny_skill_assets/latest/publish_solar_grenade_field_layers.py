"""Publish owned Solar Grenade CPU color layers with original live curves.

Shared lowering/NativeParticleUniforms ABI with the mesh publisher. This batch
admits only the two single-target native-alpha layers; four-MRT layers require
their own explicit compositor policy, never implicit target dropping.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
sys.path.insert(0,str(EV/'solar_grenade_sustain_candidate_run1'))
from prepare_source_candidate import read,save,ref,data,native,copy as checked_copy
import compile_solar_closed_cpu_streams as cpu
from publish_solar_grenade_mesh_layers import symbolic,live_vector,fold_constants,ClosedMath,depth,wrappers,optional_scene_adapter,LIVE_OPS
from export_solar_mc_adapters import shader_reads,live_outputs
import solar_tfx_bindings as tfx

VERSION='245048.26.10.05.2202.v500_live.main'
PAIRS={'80C32158':dict(program='80C32153',material='80C32156',work=9),
       '80C32160':dict(program='80C3215D',material='80C3215E',work=11)}

def disable_additive_environment(code):
    """Disable only source's separable t11/t13 additive scene contribution."""
    pattern=r'(?m)^\s*r3\.xyzw = texture\(P_t11_[^\n]+\n.*?^\s*r0\.yzw = r1\.xyz \* P_cb13\[1\]\.xxx \+ r0\.yzw;'
    blocks=list(re.finditer(pattern,code,flags=re.M|re.S))
    if len(blocks)!=1:raise ValueError('Exact additive native environment block changed')
    original=blocks[0][0]
    # 5E interleaves the later Texture.Load pixel-coordinate preparation with
    # additive environment samples. These are live depth dependencies, not fog.
    depth_coordinates=[]
    if 'r1.yz = P_cb12[12].xy * r2.xy;' in original:
        for statement in ['r1.yz = P_cb12[12].xy * r2.xy;','r2.xy = ivec2(r1.yz);']:
            if original.count(statement)!=1:raise ValueError('Native depth-coordinate dependency changed')
            depth_coordinates.append('  '+statement)
    changed=code[:blocks[0].start()]+'\n  // Explicit MC adaptation: unbound additive scene environment term disabled.\n  // Original source t11/t13 block is archived; no black/white fake textures.\n'+'\n'.join(depth_coordinates)+'\n  r0.yzw = vec3(0.0) + r0.yzw;'+code[blocks[0].end():]
    removed_fog=[]
    def remove_fog(match):removed_fog.append(match[0]);return ''
    changed=re.sub(r'(?m)^\s*r1\.x = sourceSat\(r1\.x \* P_cb0\[(?:100|109)\]\.x \+ P_cb0\[(?:100|109)\]\.y\);\n',remove_fog,changed)
    if len(removed_fog)!=1:raise ValueError('Dead fog-only scene interpolation read changed')
    changed=re.sub(r'(?m)^uniform sampler2D P_t(?:11|13)_[^;]+;\s*\n','',changed)
    if re.search(r'P_t(?:11|13)_',changed):raise ValueError('Unclosed scene environment sampler remains')
    return changed,dict(mode='explicit_MC_disable_only_additive_environment_contribution',
        original_block=original,original_block_sha256=hashlib.sha256(original.encode()).hexdigest(),preserved_depth_coordinate_statements=depth_coordinates,
        removed_dead_fog_interpolation=removed_fog,global_channels_37_41='Only interpolate the removed source scene term; no remaining live shader reader',
        native_emissive_RGB_alpha_and_depth_block_preserved=True,fake_textures_generated=0,native_full_environment_restored=False)

def lower_cpu(program,needed,required_generic):
    variants=[];max_depth=0;frames=[]
    for seed in cpu.SEEDS:
        machine=cpu.StrictMachine(program,seed,local_birth_direction=(1,0,0))
        # This input has no producer in the current own program. Preserve its
        # actual stage0 copy rather than replacing any known source equation.
        machine.supply(5,1,(2,),(1,),'Explicit MC initial Generic1.Z; original producer unknown')
        for stage in cpu.BIRTH_STAGES:machine.stage(stage)
        life=float(machine.scalar(10));banks,valid=symbolic(program,machine)
        if not 0<life<10:raise ValueError('Invalid original source life')
        rendered=[];generic=[]
        for bank,registers,dest in [(1,needed,rendered),(5,required_generic,generic)]:
            for register in sorted(registers):
                lanes=registers[register]
                source_mask=[int((bank,register,l)in valid)for l in range(4)]
                mask=[int(source_mask[l]and l in lanes)for l in range(4)]
                if bank==1 and any(not mask[l]for l in lanes):raise ValueError('Unwritten shader-live CPU lane')
                if (bank,register)not in banks:
                    # Entire row absent is allowed only if every source lane is
                    # invalid and an explicit material override supplies it.
                    if any(mask):raise ValueError('Missing initialized bank row')
                    expression=dict(op='constant',value=[0,0,0,0])
                else:expression=fold_constants(live_vector(banks[bank,register],[l for l in lanes if mask[l]]),ClosedMath(program))
                if {n['op']for n in cpu.walk(expression)if 'op'in n}-LIVE_OPS:raise ValueError('Unsupported closed AST')
                max_depth=max(max_depth,depth(expression))
                dest.append(dict(register=register,expression=expression,valid_lanes=mask,source_valid_lanes=source_mask,GPU_consumed_lanes=sorted(lanes)))
        variants.append(dict(mc_birth_seed=seed,lifetime_seconds=life,render_rows=rendered,generic_rows=generic))
        frame=machine.transforms[program['render_transform']]
        frames.append([[float(v)for v in row]for row in frame])
    if max_depth>64 or any(f!=frames[0]for f in frames):raise ValueError('Unclosed source transform or expression depth')
    if frames[0][1]!=[0,0,0,1]:raise ValueError('Non-identity render quaternion needs runtime frame bridge')
    return dict(schema=1,kind='live_field_particle_expressions',source_version=VERSION,variants=variants,
        source_birth_stages=list(cpu.BIRTH_STAGES),live_source_stages=[1,4],maximum_expression_depth=max_depth,
        MC_adapters=dict(clock_seconds='MC field elapsed seconds; source stage1 UV equations unchanged',normalized_age='particle age/original lifetime',
            initial_Generic1_Z=1,Generic1_W='explicit MC layer visibility1 only; CPU producer unknown',source_ABI_recovered=False),
        source_render_transform=frames[0],source_program_sha256=program['source_sha256'],
        source_curves_sizes_colors_lifetimes_preserved=True),frames[0][0][:3]

def publish(args):
    out=args.out.resolve()
    if os.path.exists(native(out)):raise ValueError('Fresh output required')
    os.makedirs(native(out));resources=out/'resources/assets/destiny2mod'
    own=read(EV/'solar_grenade_sustain_candidate_run1/source_candidate_run2/owned_particle_dependencies.json')
    source_nodes=own['source_sequence']['nodes'];bundle=dict(schema=1,source_version=VERSION,element='solar',materials=[],programs=[],bindings=[],native_dispatch_verified=False,full_native_element=False,
        mc_adaptations=dict(scope='SolarGrenade2216698406 owned CPU glow/flame candidates',native_phase_and_count_verified=False,
            simultaneous_MC_layers='58 and60 are an explicit MC composition, not recovered native branch selection',
            repeat_policy='one original-life particle per binding repeats while the same real field_start persists; field_stop/death/world exit cleanup',
            additive_scene_environment='source t11/t13 separable additive term explicitly disabled, no generated substitute textures'))
    summaries=[]
    for particle in args.particle or PAIRS:
        config=PAIRS[particle];program_tag=config['program'];tag=config['material'];work=next(n for n in source_nodes if n.get('group')=='work'and n['index']==config['work'])
        if work.get('particles')!=[particle]:raise ValueError('Owned work reference changed')
        folder=EV/f'solar_element_materials_run1/materials/{tag}';material=read(folder/'material.json');program=read(EV/f'solar_element_cpu_programs_run3/{program_tag}/decoded.json')
        if program['geometry_mode']!=0 or material['native_outputs']['targets']!=[0]or material['native_outputs']['zero_alpha_registers']:raise ValueError('This batch requires exact single-target native alpha domain')
        shader='native_solar_core_'+tag.lower();arrays={};textures=[];samplers=[];stages={};generic={};adaptation={}
        for stage,st in material['stages'].items():
            code=data(folder/(stage+'.glsl')).decode('utf8');original_code=code
            if stage=='Pixel':code,environment=disable_additive_environment(code);adaptation['environment']=environment
            wrapped,inputs=wrappers(code,st['abi'],stage)
            wrapped=wrapped.replace('in vec3 NativeNormal;\n','')
            if stage=='Vertex':wrapped=wrapped.replace('uint(gl_VertexID)','uint(Position.x)')
            else:wrapped,visibility=optional_scene_adapter(wrapped);adaptation['optional_visibility']=visibility
            suffix='.vsh'if stage=='Vertex'else'.fsh';path=resources/f'shaders/core/{shader}{suffix}';os.makedirs(native(path.parent),exist_ok=True)
            with open(native(path),'w',encoding='utf8',newline='\n')as f:f.write(wrapped)
            arrays.update({c['uniform']:c['rows']for c in st['abi']['cbuffers']})
            if inputs:arrays['V_inputs']=inputs
            tf=tfx.decode(st['original_material_stage'])
            if tf['status']!='decoded':raise ValueError('Unclosed material TFX')
            reads=shader_reads(wrapped);outputs,required=live_outputs(dict(st['original_material_stage'],stage_name=stage),tf,reads)
            for key,lanes in required.items():
                if key.startswith('26:'):generic.setdefault(int(key.split(':')[1]),set()).update(lanes)
                elif key!='27:77:float':raise ValueError('Unknown live material provider after scene adapter '+key)
            stages[stage]=dict(material_uniform=('V'if stage=='Vertex'else'P')+'_cb0',source_static_rows=st['original_material_stage']['cbuffer'],
                live_tfx_outputs=outputs,required_inputs=required,source_shader_cb_reads=reads,resource_bindings=tf['bindings'])
            for pair in st['abi']['texture_sampler_pairs']:
                slot=int(re.search(r'\d+',pair['source_texture'])[0])
                if slot in [11,13,20,21]:continue
                tx=next(t for t in st['texture_inputs']if t['slot']==slot);binding=next(b for b in tf['bindings']if b['kind']=='sampler'and b['encoded_target']&31==int(re.search(r'\d+',pair['source_sampler'])[0]))
                source_sampler=next(s for s in st['original_material_stage']['samplers']if s['index']==binding['expression']['index']);mips=[]
                for mip in tx['mips']:
                    name=f"native_skills/vfx/solar_core/{tx['tag'].lower()}_{tx['native_full_byte_sha256'][:12]}_m{mip['mip']}"
                    checked_copy(mip['source']['path'],resources/f'textures/{name}.png',mip['source']['sha256'])
                    mips.append(dict(texture='destiny2mod:'+name,width=mip['width'],height=mip['height'],source_png_sha256=mip['sha256']))
                textures.append(dict(uniform=pair['uniform'],filter=source_sampler['filter'],anisotropy=int(source_sampler['max_anisotropy']),
                    source=dict(texture=mips[0]['texture'],mips=mips,srgb=tx['srgb'],wrap=[source_sampler['address_u']==1,source_sampler['address_v']==1],
                        lod=[source_sampler['mip_bias'],source_sampler['min_lod'],min(source_sampler['max_lod'],len(mips)-1),source_sampler['max_anisotropy']])))
                samplers.append(dict(name=pair['uniform']))
            for load in st['abi']['texture_loads']:
                if load['source_texture']!='t10':raise ValueError('Unknown scene depth reader')
                samplers.append(dict(name=load['uniform']))
            for key in ['original_dxbc','original_hlsl']:
                source=st[key];checked_copy(source['path'],out/f'source/materials/{tag}'/_project_path(Path(source['path'])).name,source['sha256'])
            checked_copy(folder/(stage+'.glsl'),out/f'source/materials/{tag}/{stage}.glsl')
        save(resources/f'shaders/core/{shader}.json',dict(vertex='destiny2mod:'+shader,fragment='destiny2mod:'+shader,attributes=['Position','UV0'],samplers=samplers,uniforms=[]))
        state=material['original_render_states'];blend=state['blend']['BlendDesc'][0]
        if [blend[k]for k in ['SourceBlend','DestinationBlend','BlendOperation','SourceAlphaBlend','DestinationAlphaBlend','AlphaBlendOperation']]!=[2,6,1,2,6,1]:raise ValueError('Unsupported source native-alpha blend')
        interface,needed=cpu.material_interface(EV,tag);live={slot['register']:slot['GPU_consumed_lanes']for slot in interface['slots']if slot['GPU_consumed_lanes']}
        stream,offset=lower_cpu(program,live,generic)
        name=f'native_skills/vfx/solar_core/{program_tag.lower()}_live_field.json';save(resources/name,stream)
        bundle['programs'].append(dict(tag=program_tag,resource='destiny2mod:'+name,sha256=ref(resources/name)['sha256']))
        bundle['materials'].append(dict(tag=tag,shader='destiny2mod:'+shader,output='source_color_native_alpha',register_arrays=arrays,
            adapter_profile=dict(stages=stages),textures=textures,requires_scene_depth=True,sampler_count=len(samplers),bank1_read_lanes={str(k):v for k,v in live.items()},
            mc_generic_lane_overrides={'1':{'3':1.0}},source_frame_offset=offset,
            original_pixel_dxbc_sha256=material['stages']['Pixel']['original_dxbc']['sha256'],original_render_states=state,
            geometry_description='Original CPU camera-facing billboard; POSITION.x source corner ids; source original radius/alpha/depth/visibility gates',
            source_evidence=dict(material=ref(folder/'material.json'),program=ref(EV/f'solar_element_cpu_programs_run3/{program_tag}/decoded.json'),
                work=work,sequence='80C3474F',wrapper='80A5A74D',inventory_hash=2216698406,scene_adaptation=adaptation,original_curve_phase_confirmed=False)))
        bundle['bindings'].append(dict(inventory_hash=2216698406,particle=particle,program=program_tag,material=tag,event='field_start',
            mc_delay_seconds=0,mc_birth_count=1,mc_repeat_source_lifetime=True,source_phase_verified=False,source_count_verified=False,
            MC_policy='explicit same-field composition/repeat; do not claim both native source branches are selected simultaneously'))
        checked_copy(EV/f'solar_element_cpu_programs_run3/{program_tag}/decoded.json',out/f'source/programs/{program_tag}_decoded.json')
        checked_copy(f'E:/A2/solar_element_inputs_20261013_run1/raw/{program_tag}.bin',out/f'source/programs/{program_tag}.bin',program['source_sha256'])
        summaries.append(dict(particle=particle,material=tag,program=program_tag,life_seconds=stream['variants'][0]['lifetime_seconds'],
            source_frame_offset=offset,maximum_expression_depth=stream['maximum_expression_depth'],live_render_rows=len(stream['variants'][0]['render_rows']),live_generic_rows=len(stream['variants'][0]['generic_rows'])))
    profile_path='native_skills/vfx/solar_grenade_core_profiles.json';save(resources/profile_path,bundle)
    protected=[ref(_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_skills/vfx'/name))for name in ['solar_cpu_layers.json','solar_grenade_mesh_profiles.json','solar_grenade_compute_profile.json']]
    files=[]
    for path in sorted(_project_path(Path(native(resources))).rglob('*')):
        if not path.is_file():continue
        relative=path.relative_to(_project_path(Path(native(resources))));row=dict(path='src/main/resources/assets/destiny2mod/'+relative.as_posix(),sha256=ref(path)['sha256'],bytes=path.stat().st_size)
        target=(_project_path(ROOT/row['path'])).resolve();target.relative_to((_project_path(ROOT/'src/main/resources')).resolve())
        if os.path.exists(native(target)):row['before_sha256']=ref(target)['sha256']
        if args.install:
            if 'before_sha256'in row:checked_copy(target,out/'before/assets/destiny2mod'/relative,row['before_sha256'])
            checked_copy(path,target,row['sha256'])
        files.append(row)
    for reference in protected:
        if ref(reference['path'])['sha256']!=reference['sha256']:raise ValueError('Protected existing source bundle changed')
    save(out/'receipt.json',dict(schema=1,tool=ref(__file__),files=files,resources=len(files),installed=args.install,
        materials=len(bundle['materials']),programs=len(bundle['programs']),bindings=len(bundle['bindings']),summaries=summaries,
        protected_profiles=protected,source_reference=ref(EV/'solar_grenade_sustain_candidate_run1/source_candidate_run2/owned_particle_dependencies.json'),
        original_color_textures_generated=0,source_RGBA_sizes_life_depth_gates_preserved=True,
        original_scene_environment_disabled_explicitly=True,native_branch_phase_count_verified=False,MC_run=False,GPU_run=False,Gradle_run=False))
    print(json.dumps(dict(receipt=str(out/'receipt.json'),resources=len(files),materials=len(bundle['materials']),programs=len(bundle['programs']),bindings=len(bundle['bindings']),installed=args.install)))

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);p.add_argument('--particle',action='append',choices=PAIRS);p.add_argument('--install',action='store_true');publish(p.parse_args())
