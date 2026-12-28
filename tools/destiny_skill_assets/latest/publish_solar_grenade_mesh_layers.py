"""Publish Solar Grenade's exact owned geometry1 layers and live field ASTs.

Keeps the existing Solar CPU bundle untouched. The single active binding uses
an explicit MC lifetime-repeat policy; the sibling material is switch-ready but
unbound. Does not run Gradle, GPU compilation, Minecraft or source extraction.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse
from copy import deepcopy
import hashlib
import json
import math
import os
from pathlib import Path
import re
import struct
import sys

ROOT=_project_path(Path(__file__)).resolve().parents[3]
EV=_project_path(ROOT/'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
SOURCE=EV/'solar_grenade_sustain_candidate_run1'
sys.path.insert(0,str(SOURCE))
from prepare_source_candidate import read,save,ref,data,native,copy as copy_ref,f32
from evaluate_field_candidate import FieldMachine
import compile_solar_closed_cpu_streams as cpu
from export_solar_batch_materials import replace_calls
import numpy as np

VERSION='245048.26.10.05.2202.v500_live.main'
LIVE_OPS={'constant','skill_input','select','splice','swizzle','merge13','merge22','dot','add','subtract','multiply','divide','min','max',
    'mad','lerp','cubic','spline4','spline8','spline8_chain','gradient4','saturate','negate','fraction','splat_x','cos_rotations','sincos_rotations','lerp_const','wander','jitter'}

def constant(values):return dict(op='constant',value=[f32(x)for x in values])

class ClosedMath(cpu.Machine):
    def __init__(self,program,clock=0,age=0):
        super().__init__(program,{},123)
        self.clock,self.age=clock,age
    def evaluate(self,node):
        if node['op']=='skill_input':
            return np.full(4,self.clock if node['key']=='clock_seconds' else self.age,dtype=float)
        if node['op']=='select':
            a=self.evaluate(node['arg']);out=np.zeros(4)
            if node.get('splat'):out[:]=a[node['components'][0]]
            else:
                for i,c in enumerate(node['components']):out[i]=a[c]
            return out
        if node['op']=='splice':
            a=self.evaluate(node['args'][0]);b=self.evaluate(node['args'][1]);out=a.copy()
            for i,c in enumerate(node['components']):out[c]=b[i]
            return out
        return super().evaluate(node)

def depth(node):
    return 1+max([depth(c)for c in node.get('args',[])]+([depth(node['arg'])]if 'arg'in node else[])+[0])

def live_lane(node,lane):
    """Trace one actually consumed SIMD lane through source stores/reads."""
    op=node['op']
    if op=='constant':return constant([node['value'][lane]]*4)
    if op=='skill_input':return node
    if op=='select':
        components=node['components']
        return live_lane(node['arg'],components[0]if node.get('splat')else components[lane])if node.get('splat')or lane<len(components)else constant([0]*4)
    if op=='splice':
        components=node['components']
        return live_lane(node['args'][1],components.index(lane))if lane in components else live_lane(node['args'][0],lane)
    if op=='swizzle':return live_lane(node['arg'],node['components'][lane])
    if op=='merge13':return live_lane(node['args'][0],0)if lane==0 else live_lane(node['args'][1],lane-1)
    if op=='merge22':return live_lane(node['args'][0],lane)if lane<2 else live_lane(node['args'][1],lane-2)
    if op in ['spline4','spline8','gradient4','wander','jitter','dot','spline8_chain']:
        result=deepcopy(node)
        if 'arg'in node:result['arg']=live_vector(node['arg'],range(4))
        if 'args'in node:result['args']=[live_vector(a,range(4))for a in node['args']]
        return dict(op='swizzle',components=[lane]*4,arg=result)
    result={k:deepcopy(v)for k,v in node.items()if k not in ['arg','args']}
    if op=='lerp_const':result['constants']=[[row[lane]]*4 for row in node['constants']]
    if 'arg'in node:result['arg']=live_lane(node['arg'],lane)
    if 'args'in node:result['args']=[live_lane(a,lane)if op!='cubic'or index==0 else a for index,a in enumerate(node['args'])]
    return result

def live_vector(node,lanes):
    used=set(lanes);values=[live_lane(node,i)if i in used else constant([0]*4)for i in range(4)]
    if all(v==values[0]for v in values):return values[0]
    result=constant([0]*4)
    for i,value in enumerate(values):
        if i in used:result=dict(op='splice',components=[i],args=[result,value])
    return result

def fold_constants(node,evaluator):
    result={k:deepcopy(v)for k,v in node.items()if k not in ['arg','args']}
    if 'arg'in node:result['arg']=fold_constants(node['arg'],evaluator)
    if 'args'in node:result['args']=[fold_constants(a,evaluator)for a in node['args']]
    if not any(n.get('op')=='skill_input'for n in cpu.walk(result)):
        return constant(evaluator.evaluate(result))
    if result['op']=='splice'and result['args'][0]==result['args'][1]:return result['args'][0]
    return result

def symbolic(program,machine):
    banks={key:constant(vec)for key,vec in machine.banks.items()}
    valid=set(machine.valid)
    def resolve(node):
        op=node['op']
        if op=='read':
            b,r,f=node['address'];lanes=cpu.FIELDS[f]
            if any((b,r,l)not in valid for l in lanes):raise ValueError('Symbolic read of invalid native lane '+str(node))
            return dict(op='select',components=list(lanes),splat=f>=4,arg=banks[b,r])
        if op=='host_scalar':
            if node['index']!=0:raise ValueError('Unexpected host input')
            return dict(op='skill_input',key='clock_seconds')
        if op=='channel':
            if node['key']!='72AC5D68':raise ValueError('Unexpected source channel')
            return constant([1,0,0,0])
        if op not in LIVE_OPS:raise ValueError('Unsupported live expression '+op)
        value={k:deepcopy(v)for k,v in node.items()if k not in ['arg','args']}
        if 'arg'in node:value['arg']=resolve(node['arg'])
        if 'args'in node:value['args']=[resolve(c)for c in node['args']]
        return value
    def store(b,r,lanes,expression):
        old=banks.get((b,r),constant([0,0,0,0]))
        banks[b,r]=expression if list(lanes)==list(range(4)) else dict(op='splice',components=list(lanes),args=[old,expression])
        valid.update((b,r,l)for l in lanes)
    b,scalar=program['descriptors'][0]
    store(b,scalar//4,[scalar%4],dict(op='skill_input',key='normalized_age'))
    for stage in [1,4]:
        for row in program['stages'][stage]:
            if 'target_transform'in row:
                # Exact two stage1 transforms have no dynamic host/channel or
                # later stage4 transform reader. Original birth VM closes them.
                if any(n.get('op')in ['host_scalar','channel','random']for n in cpu.walk(row['expression'])):raise ValueError('Dynamic transform requires a source bridge')
                if any(n.get('op')=='read_transform'for n in cpu.walk(program['stages'][4])):raise ValueError('Stage4 transform dependency changed')
                continue
            b,r,f=row['target'];store(b,r,cpu.FIELDS[f],resolve(row['expression']))
    return banks,valid

def wrappers(code,abi,stage):
    decl=[];call=[];assign=[];slots=[]
    if stage=='Vertex':decl+=['in vec3 Position;','in vec2 UV0;','in vec3 NativeNormal;']
    for row in abi['signature']:
        name,typ,semantic=row['name'],row['type'],row['semantic']
        if row['output']:
            decl.append(typ+' '+name+';');call.append(name)
            if stage=='Vertex'and semantic.startswith('SV_POSITION'):
                assign.append('gl_Position='+name+';gl_Position.z=2.0*gl_Position.z-gl_Position.w;')
            else:
                qualifier='out 'if stage=='Vertex'else'layout(location='+re.search(r'\d+$',semantic)[0]+') out '
                decl.append(qualifier+typ+' Native_'+semantic+';');assign.append('Native_'+semantic+'='+name+';')
        elif semantic.startswith('SV_VERTEXID'):call.append('uint(gl_VertexID)')
        elif semantic.startswith('SV_InstanceID'):call.append('uint(gl_InstanceID)')
        elif semantic.startswith('SV_isFrontFace'):call.append('(gl_FrontFacing?1u:0u)')
        elif semantic.startswith('SV_POSITION'):call.append('gl_FragCoord')
        elif stage=='Vertex'and semantic.startswith('POSITION'):
            assert (semantic,typ)in [('POSITION0','vec3'),('POSITION1','vec2'),('POSITION2','vec3')]
            call.append({'POSITION0':'Position','POSITION1':'UV0','POSITION2':'NativeNormal'}[semantic])
        elif stage=='Vertex'and semantic.startswith('TEXCOORD'):
            assert typ=='vec4';index=int(semantic[8:]);slots.append(index);call.append('V_inputs['+str(index)+']')
        elif stage=='Pixel':decl.append('in '+typ+' Native_'+semantic+';');call.append('Native_'+semantic)
        else:raise ValueError('Unsupported original signature '+str(row))
    if slots:decl.append('uniform vec4 V_inputs['+str(max(slots)+1)+'];')
    return '#version 330\n'+code+'\n'+'\n'.join(decl)+'\nvoid main(){'+abi['function']+'('+','.join(call)+');'+''.join(assign)+'}\n',max(slots)+1 if slots else 0

def optional_scene_adapter(code):
    changes=[]
    def replace(match,call):
        uniform=call[0];tag=re.match(r'P_(t\d+)_',uniform)[1]
        changes.append(dict(texture=tag,uniform=uniform,arguments=call[1:]))
        return ('NativeMcDisabledVisibility2D('+call[1]+')'if tag=='t20'else'NativeMcDisabledVisibility3D('+call[1]+')')
    code=replace_calls(code,r'(textureLod|texture)(?=\(P_t(?:20|21)_)',replace)
    if {r['texture']for r in changes}!={'t20','t21'}:raise ValueError('Original optional visibility expression changed')
    for name in {r['uniform']for r in changes}:code=re.sub(r'^uniform sampler(?:2D|3D) '+re.escape(name)+r';\s*\n','',code,flags=re.M)
    helper='// Explicit MC optional visibility adapter, not a native texture.\nvec4 NativeMcDisabledVisibility2D(vec2 uv){return vec4(0,0,0,1);}\nvec4 NativeMcDisabledVisibility3D(vec3 uv){return vec4(0);}\n'
    code=code.replace('#version 330\n','#version 330\n'+helper,1)
    return code,changes

def build_stream(candidate,interface):
    program=read(candidate/f"programs/{interface['program']}/decoded.json")
    profile=read(candidate/f"materials/{interface['material']}/adapter_profile.json")
    needed={r['register']:r['GPU_consumed_lanes']for r in interface['bank1_interface']['slots']if r['GPU_consumed_lanes']}
    generic={}
    for s in profile['stages'].values():
        for key,lanes in s['required_inputs'].items():
            if key.startswith('26:'):generic.setdefault(int(key.split(':')[1]),set()).update(lanes)
    variants=[];maxdepth=0
    for seed in cpu.SEEDS:
        machine=FieldMachine(program,seed,1,0)
        for stage in cpu.BIRTH_STAGES:machine.stage(stage)
        life=float(machine.scalar(10));banks,valid=symbolic(program,machine)
        render=[];generics=[]
        for b,registers,dest in [(1,needed,render),(5,generic,generics)]:
            for register in sorted(registers):
                consumed=registers[register]
                mask=[int((b,register,l)in valid and l in consumed)for l in range(4)]
                expression=fold_constants(live_vector(banks[b,register],[l for l in consumed if mask[l]]),ClosedMath(program))
                maxdepth=max(maxdepth,depth(expression))
                if b==1 and any(not mask[l]for l in needed[register]):raise ValueError('Uninitialized live bank1 lane')
                ops={n['op']for n in cpu.walk(expression)if 'op'in n}
                if ops-LIVE_OPS:raise ValueError('Unbound expression operation')
                dest.append(dict(register=register,expression=expression,valid_lanes=mask,
                    source_valid_lanes=[int((b,register,l)in valid)for l in range(4)],GPU_consumed_lanes=sorted(consumed)))
        variants.append(dict(mc_birth_seed=seed,lifetime_seconds=life,render_rows=render,generic_rows=generics))
    if maxdepth>64:raise ValueError('NativeParticleUniforms AST depth exceeds supported limit')
    result=dict(schema=1,kind='live_field_particle_expressions',source_version=VERSION,program=interface['program'],
        source_program=ref(candidate/f"programs/{interface['program']}/original_program.bin"),decoded_program=ref(candidate/f"programs/{interface['program']}/decoded.json"),
        source_birth_stages=list(cpu.BIRTH_STAGES),live_source_stages=[1,4],variants=variants,
        MC_adapters=dict(channel72AC5D68=[1,0,0,0],initial_Generic_X=1,local_birth_direction=[1,0,0],
            clock_seconds='MC field elapsed seconds',normalized_age='MC particle age divided by unchanged source lifetime',
            random='source birth VM evaluated separately for original eight MC seeds',native_ABI_recovered=False),
        maximum_expression_depth=maxdepth,source_curves_lifetimes_size_colors_preserved=True)
    # Compare newly lowered live expressions against the already frozen finite
    # VM samples, instead of re-running old whole-program/whole-element batches.
    prior=read(SOURCE/'finite_adapter_run1/finite_CPU_TFX_samples.json');errors=[];maximum=0;checked=0
    for sample in prior:
        if sample['program']!=interface['program']or sample['explicit_MC_inputs']['field_intensity']!=1:continue
        variant=next(v for v in variants if v['mc_birth_seed']==sample['mc_birth_seed'])
        ev=ClosedMath(program,sample['explicit_MC_inputs']['field_elapsed_seconds'],sample['sample']['normalized_age'])
        for bank,rows in [(1,variant['render_rows']),(5,variant['generic_rows'])]:
            for row in rows:
                actual=ev.evaluate(row['expression']);reg=row['register']
                wanted=(sample['sample']['render_vectors'][reg]if bank==1 else next(x['vector']for x in sample['sample']['bank5_vectors']if x['register']==reg))
                for lane in range(4):
                    if not row['valid_lanes'][lane]:continue
                    delta=abs(float(actual[lane])-wanted[lane]);maximum=max(maximum,delta)
                    if not math.isfinite(float(actual[lane]))or delta>2e-5+abs(wanted[lane])*2e-6:errors.append(dict(bank=bank,register=reg,lane=lane,actual=float(actual[lane]),expected=wanted[lane]))
        checked+=1
    if errors:raise ValueError('Closed AST differs from frozen VM sample: '+str(errors[:3]))
    result['lowering_fixture']=dict(reused_prior_finite_samples=checked,max_abs_difference=maximum,failures=0,
        source=ref(SOURCE/'finite_adapter_run1/finite_CPU_TFX_samples.json'),GPU_run=False)
    return result

def publish(args):
    out=args.out.resolve()
    if os.path.exists(native(out)):raise ValueError('Fresh output required')
    candidate=args.source.resolve();raw_geometry=read(candidate/'geometry_contract.json')
    interfaces=read(candidate/'cpu_material_interfaces.json')['candidates']
    if len(interfaces)!=2 or {x['program']for x in interfaces}!={'80C32141','80C32147'}:raise ValueError('Only the owned two sphere programs are permitted')
    stage=out/'resources';os.makedirs(native(stage))
    bundle=dict(schema=1,source_version=VERSION,element='solar',materials=[],programs=[],bindings=[],native_dispatch_verified=False,full_native_element=False,
        mc_adaptations=dict(scope='SolarGrenade2216698406 exact own mesh layers',source_phase_unknown=True,source_count_unknown=True,
            field_repeat='MC restarts one source-life particle while the same field_start is active; source per-particle life and curves unchanged',
            sibling_80C3214B='prepared but not bound; do not assume same native branch',original_scene_optional_visibility_disabled=True))
    meshbase='native_skills/vfx/solar_mesh/80d8a117'
    vertex_name=meshbase+'_vertices.bin';index_name=meshbase+'_indices.bin'
    for reference,name in [(raw_geometry['original_vertex_buffer'],vertex_name),(raw_geometry['original_index_buffer'],index_name)]:
        copy_ref(reference['path'],stage/'assets/destiny2mod'/name,reference['sha256'])
    geometry=dict(mode=1,vertex_resource='destiny2mod:'+vertex_name,vertex_sha256=raw_geometry['original_vertex_buffer']['sha256'],
        index_resource='destiny2mod:'+index_name,index_sha256=raw_geometry['original_index_buffer']['sha256'],vertex_count=559,triangle_count=960,index_count=2880,
        vertex_stride=32,attributes=['Position','UV0','NativeNormal'],source_cb1_rows=[raw_geometry['source_cb1_rows'][str(i)]for i in [4,5,6]],
        native_geometry_pretransform=True,native_UV_flipped=False,mesh_base_material_not_used='80D8A447',source_contract=ref(candidate/'geometry_contract.json'))
    for interface in interfaces:
        tag=interface['material'];program=interface['program'];m=read(candidate/f'materials/{tag}/material.json')
        adapter=read(candidate/f'materials/{tag}/adapter_profile.json');tf=read(candidate/f'materials/{tag}/tfx_profile.json')
        shader='native_solar_mesh_'+tag.lower();arrays={};textures=[];samplers=[];shader_sha={};changes=[]
        for stage_name,st in m['stages'].items():
            code=data(candidate/f'materials/{tag}/{stage_name}.glsl').decode('utf8')
            wrapper,input_rows=wrappers(code,st['abi'],stage_name)
            if stage_name=='Pixel':wrapper,changes=optional_scene_adapter(wrapper)
            suffix='.vsh'if stage_name=='Vertex'else'.fsh';target=stage/f'assets/destiny2mod/shaders/core/{shader}{suffix}'
            os.makedirs(native(target.parent),exist_ok=True)
            with open(native(target),'w',encoding='utf8',newline='\n')as f:f.write(wrapper)
            shader_sha[stage_name]=ref(target)
            arrays.update({x['uniform']:x['rows']for x in st['abi']['cbuffers']})
            if input_rows:arrays['V_inputs']=input_rows
            bindings=tf['programs'][stage_name]['bindings']
            for pair in st['abi']['texture_sampler_pairs']:
                slot=int(re.search(r'\d+',pair['source_texture'])[0])
                if slot in [20,21]:continue
                binding=[b for b in bindings if b['kind']=='sampler'and b['encoded_target']&31==int(re.search(r'\d+',pair['source_sampler'])[0])]
                if len(binding)!=1 or binding[0]['expression']['op']!='sampler':raise ValueError('Unresolved native sampler')
                source_index=binding[0]['expression']['index'];native_sampler=next(s for s in st['original_material_stage']['samplers']if s['index']==source_index)
                tx=next(t for t in st['texture_inputs']if t['slot']==slot)
                if pair['dimension']!='Texture2D'or native_sampler['filter']not in [20,21,85]:raise ValueError('Unsupported native texture')
                miprefs=[]
                for mip in tx['mips']:
                    name=f"native_skills/vfx/solar_cpu/{tx['tag'].lower()}_{tx['native_full_byte_sha256'][:12]}_m{mip['mip']}"
                    copy_ref(mip['source']['path'],stage/f'assets/destiny2mod/textures/{name}.png',mip['source']['sha256'])
                    miprefs.append(dict(texture='destiny2mod:'+name,width=mip['width'],height=mip['height'],source_png_sha256=mip['sha256']))
                textures.append(dict(uniform=pair['uniform'],filter=native_sampler['filter'],anisotropy=int(native_sampler['max_anisotropy']),
                    source=dict(texture=miprefs[0]['texture'],mips=miprefs,srgb=tx['srgb'],
                        wrap=[native_sampler['address_u']==1,native_sampler['address_v']==1],
                        lod=[native_sampler['mip_bias'],native_sampler['min_lod'],min(native_sampler['max_lod'],len(miprefs)-1),native_sampler['max_anisotropy']])))
                samplers.append(dict(name=pair['uniform']))
            for load in st['abi']['texture_loads']:
                if load['source_texture']!='t10':raise ValueError('Unknown scene texture load')
                samplers.append(dict(name=load['uniform']))
        save(stage/f'assets/destiny2mod/shaders/core/{shader}.json',dict(vertex='destiny2mod:'+shader,fragment='destiny2mod:'+shader,
            attributes=['Position','UV0','NativeNormal'],samplers=samplers,uniforms=[]))
        state=m['original_render_states'];blend=state['blend']['BlendDesc'][0]
        if [blend[k]for k in ['SourceBlend','DestinationBlend','BlendOperation','SourceAlphaBlend','DestinationAlphaBlend','AlphaBlendOperation']]!=[2,6,1,2,6,1]:raise ValueError('Unsupported original blend')
        if m['native_outputs']['targets']!=[0]or m['native_outputs']['zero_alpha_registers']!=['o0']:raise ValueError('Non-color/MRT output not admitted')
        generic='1'if program=='80C32141'else'4'
        material=dict(tag=tag,shader='destiny2mod:'+shader,output='source_color_additive',register_arrays=arrays,adapter_profile=adapter,
            textures=textures,requires_scene_depth=True,sampler_count=len(samplers),geometry=geometry,
            mc_generic_lane_overrides={generic:{'1':1.0}},
            bank1_read_lanes={str(x['register']):x['GPU_consumed_lanes']for x in interface['bank1_interface']['slots']if x['GPU_consumed_lanes']},
            original_render_states=state,original_pixel_dxbc_sha256=m['stages']['Pixel']['original_dxbc']['sha256'],
            source_evidence=dict(original_material=ref(candidate/f'materials/{tag}/material.json'),original_shader_functions={s:ref(candidate/f'materials/{tag}/{s}.glsl')for s in ['Vertex','Pixel']},
                scene_optional_visibility_replacements=changes,source_CPU_VS_geometry_preserved=True,MC_shader_wrappers=shader_sha,
                source_item=2216698406,source_sequence='80C3474F',source_work=interface['work'],native_phase_confirmed=False))
        bundle['materials'].append(material)
        stream=build_stream(candidate,interface);name=f'native_skills/vfx/solar_mesh/{program.lower()}_live_field.json'
        save(stage/'assets/destiny2mod'/name,stream)
        bundle['programs'].append(dict(tag=program,resource='destiny2mod:'+name,sha256=ref(stage/'assets/destiny2mod'/name)['sha256']))
    bundle['bindings'].append(dict(inventory_hash=2216698406,particle='80C32145',program='80C32141',material='80C32143',event='field_start',
        mc_delay_seconds=0,mc_birth_count=1,mc_repeat_source_lifetime=True,source_phase_verified=False,source_birth_count_verified=False,
        source_ownership=dict(item='80DE111A',wrapper='80A5A74D',sequence='80C3474F',work=6),
        MC_policy='single source-life particle repeated while matching field event exists; clear on field removal, death or world exit'))
    profile_path='assets/destiny2mod/native_skills/vfx/solar_grenade_mesh_profiles.json';save(stage/profile_path,bundle)
    protected=_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_skills/vfx/solar_cpu_layers.json');protected_before=ref(protected)
    existing=read(protected)
    if [len(existing[k])for k in ['materials','programs','bindings']]!=[19,18,19]:raise ValueError('Expected current Blade+Song baseline counts 19/18/19')
    resources=[]
    for path in sorted(_project_path(Path(native(stage))).rglob('*')):
        if not path.is_file():continue
        relative=path.relative_to(_project_path(Path(native(stage))));b=data(path);target=_project_path(ROOT/'src/main/resources'/relative)
        row=dict(path=('src/main/resources/'+relative.as_posix()),sha256=hashlib.sha256(b).hexdigest(),bytes=len(b))
        if os.path.exists(native(target)):row['before_sha256']=ref(target)['sha256']
        if args.install:
            target.resolve().relative_to((_project_path(ROOT/'src/main/resources')).resolve())
            if 'before_sha256'in row:
                copy_ref(target,out/'before'/relative,row['before_sha256'])
            copy_ref(path,target,row['sha256'])
        resources.append(row)
    if ref(protected)['sha256']!=protected_before['sha256']:raise ValueError('Existing Solar CPU profile changed')
    receipt=dict(schema=1,tool=ref(__file__),source_receipt=ref(candidate/'receipt.json'),files=resources,
        installed=args.install,resources=len(resources),new_resource_count=sum('before_sha256'not in r for r in resources),
        new_profile=dict(path='src/main/resources/'+profile_path,materials=2,programs=2,bindings=1,sibling_unbound=True),
        protected_existing_profile=protected_before,protected_counts=dict(materials=19,programs=18,bindings=19),
        source_life_seconds=[.9240000247955322,.33000001311302185],native_mesh_vertices=559,native_mesh_triangles=960,native_mips=19,
        MC_adaptations=bundle['mc_adaptations'],original_source_shader_functions_modified=False,original_source_textures_modified=False,
        GPU_run=False,Gradle_run=False,MC_run=False,full_native_effect=False)
    save(out/'receipt.json',receipt)
    print(json.dumps(dict(receipt=str(out/'receipt.json'),resources=len(resources),new=sum('before_sha256'not in r for r in resources),installed=args.install,profile_counts=[2,2,1])))

def install_prepared(args):
    prepared=args.install_prepared.resolve();out=args.out.resolve()
    if os.path.exists(native(out)):raise ValueError('Fresh installation receipt directory required')
    receipt=read(prepared/'receipt.json')
    if receipt['installed']or receipt['new_profile']['materials']!=2 or receipt['new_profile']['programs']!=2 or receipt['new_profile']['bindings']!=1:
        raise ValueError('Not the prepared two-mesh single-binding batch')
    protected=_project_path(Path(receipt['protected_existing_profile']['path']))
    if ref(protected)['sha256']!=receipt['protected_existing_profile']['sha256']:raise ValueError('Protected Blade+Song baseline changed')
    root=(_project_path(ROOT/'src/main/resources')).resolve();checked=[]
    for row in receipt['files']:
        relative=_project_path(Path(row['path'])).relative_to('src/main/resources')
        target=(_project_path(root/relative)).resolve();target.relative_to(root)
        source=(prepared/'resources'/relative).resolve();source.relative_to((prepared/'resources').resolve())
        if ref(source)['sha256']!=row['sha256']:raise ValueError('Prepared resource SHA changed')
        before=ref(target)['sha256']if os.path.exists(native(target))else None
        if before!=row.get('before_sha256'):raise ValueError('Resource baseline changed: '+row['path'])
        checked.append((row,relative,source,target))
    os.makedirs(native(out))
    for row,relative,source,target in checked:
        if row.get('before_sha256'):copy_ref(target,out/'before'/relative,row['before_sha256'])
        copy_ref(source,target,row['sha256'])
    if ref(protected)['sha256']!=receipt['protected_existing_profile']['sha256']:raise ValueError('Protected profile modified')
    result=dict(receipt,installed=True,prepared_receipt=ref(prepared/'receipt.json'),installation_tool=ref(__file__),
        installation_scope='30 staged resources; existing Blade+Song Solar CPU profile remains byte-identical')
    save(out/'receipt.json',result)
    print(json.dumps(dict(receipt=str(out/'receipt.json'),resources=len(result['files']),new=result['new_resource_count'],installed=True,profile_counts=[2,2,1])))

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('--source',type=Path,default=SOURCE/'source_candidate_run2')
    p.add_argument('--out',type=Path,required=True)
    p.add_argument('--install',action='store_true')
    p.add_argument('--install-prepared',type=Path,help='Install a successful prepared stage without rebuilding AST/shader assets')
    args=p.parse_args()
    if args.install_prepared:install_prepared(args)
    else:publish(args)
