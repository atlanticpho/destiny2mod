"""Source-program-identified three-texture cooldown layer, with scoped objects.

The original complete PS/VS are admitted by DXBC execution evidence. Cross-object
registration and scene exposure/atmosphere are explicit MC adapters, not native
runtime claims. No weapon ID, material ID or guessed timeout chooses the layer.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy
import json
import re
import numpy as np
from PIL import Image
from pathlib import Path
from source_motion import read,sha
from reticle_material import decode,evaluate,vector,prune_vector_lanes
from source_gear_pattern import mask_sampler,body_view_adapter
from source_material_object_scope import compile_scope
from shared_textures import import_texture

PIXEL='e78ff88094dfe45134a20722b11be1a55c1cc88856db165f1e974fcab76204d5'
VERTEX='22a6592c3d9bfc96ef6f2aa19a0aa148fe1a77e46429bf1bf79410baa06e3198'
PIXEL_CONTRACT='4d671c52369555b65b4298bb3ddc5abf9899849f17a64d71277c17dcbc85c621'
VERTEX_CONTRACT='0eca63b61df06d3d1dc00276ae8c986f57f5865904ee93ab1bdcc198bc8bee49'
VARIANT=56
ROOT=_project_path(Path(__file__)).resolve().parents[2]

def token_contract(text):
    text=re.sub(r'//[^\n]*|/\*.*?\*/','',text,flags=re.S)
    tokens=re.findall(r'[A-Za-z_]\w*|0x[0-9a-fA-F]+|\d+(?:\.\d*)?(?:[eE][-+]?\d+)?|[^\s]',text)
    return sha(' '.join(tokens).encode())

def fold(node):
    if node.get('op')=='input':
        if node.get('kind')=='object_channel' or(node.get('kind')=='float'and node.get('extern')==1 and node.get('index')in(0,1)):return copy.deepcopy(node)
        if node.get('kind')=='global_channel' and node.get('key')=='25':return dict(op='constant',value=[0.]*4)
        if node.get('kind')=='float'and node.get('extern')==1 and node.get('index')==8:return dict(op='constant',value=[0.]*4)
        raise ValueError('Unbound cooldown material input '+str(node))
    result=copy.deepcopy(node)
    if 'args'in result:result['args']=[fold(n)for n in result['args']]
    if 'arg'in result:result['arg']=fold(result['arg'])
    return result

def admission(folder,tag,stage,root,chart):
    reports=_project_path(ROOT/'build/weapon-visual-repair-20261008/divinity-scope-native')
    ps=read(reports/'80CFFE7E-original-ps-gpu.json');vs=read(reports/'80CFFE7E-original-vs-gpu.json')
    pixel=sha((folder/f'{tag}_Pixel.bin').read_bytes());vertex=sha((folder/f'{tag}_Vertex.bin').read_bytes())
    if ps.get('status')!='passed' or ps.get('source_pixel_sha256')!=pixel or ps.get('source_vertex_sha256')!=vertex or not ps.get('complete_pixel_program_tested') or len(ps.get('cases',[]))<360 or not ps.get('nonzero_cases') or ps.get('max_error',1)>=.001:
        raise ValueError('Original cooldown PS admission report missing or changed')
    if vs.get('status')!='passed' or vs.get('source_vertex_sha256')!=vertex or vs.get('max_error',1)>=1e-6:
        raise ValueError('Original cooldown VS admission report missing or changed')
    mesh=_project_path(Path(root)/'source/models'/f"{chart['entity']}.json")
    if vs.get('source_mesh_sha256')!=sha(mesh.read_bytes()):raise ValueError('Changed original cooldown VS mesh')
    mips=[dict(slot=t['slot'],mip=m['mip'],sha256=sha(_project_path(Path(m['file'])).read_bytes()))for t in stage['textures']if t['slot']in(4,5,6)for m in t['native_mips']['levels']]
    if mips!=ps.get('native_mip_images'):raise ValueError('Changed original cooldown texture/mip contract')
    from native_glsl import load
    runtime_path=reports/'80CFFE7E-production-ps-gpu.json';runtime=read(runtime_path)
    original_mips=[dict(slot=t['slot'],mip=m['mip'],rgba_sha256=sha(np.asarray(Image.open(m['file']).convert('RGBA'),np.uint8).tobytes()))for t in stage['textures']if t['slot']in(4,5,6)for m in t['native_mips']['levels']]
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']));bindings={b['encoded_target']-32:b['expression']['index']for b in vm['bindings']if b['kind']=='sampler'}
    sampler=next(s for s in stage['samplers']if s['index']==bindings[3])
    current_contract=dict(source_pixel_sha256=pixel,source_vertex_sha256=vertex,
        source_pixel_cbuffer_sha256=sha(np.asarray(stage['cbuffer'],'f4').tobytes()),source_sampler_sha256=sha(json.dumps(sampler,sort_keys=True).encode()),
        source_mip_rgba8_sha256=original_mips,production_shader_expanded_sha256=sha(load(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_bow_forward.fsh')).encode()),
        source_rgba8_srgb8_native_mips=True,production_variant=VARIANT,source_ps_unmodified=True)
    if runtime.get('status')!='passed'or runtime.get('engineering_tolerance')!=.005 or len(runtime.get('cases',[]))<100 or runtime.get('max_normalized_error',1)>=.005 or any(runtime.get(k)!=v for k,v in current_contract.items()):raise ValueError('Production cooldown PS admission report missing or changed')
    return dict(pixel_report=str(reports/'80CFFE7E-original-ps-gpu.json'),pixel_report_sha256=sha((reports/'80CFFE7E-original-ps-gpu.json').read_bytes()),
        vertex_report=str(reports/'80CFFE7E-original-vs-gpu.json'),vertex_report_sha256=sha((reports/'80CFFE7E-original-vs-gpu.json').read_bytes()),
        complete_source_pixel_program_tested=True,complete_source_vertex_program_tested=True,pixel_cases=len(ps['cases']),pixel_maximum_error=ps['max_error'],vertex_maximum_error=vs['max_error'],
        production_report=str(runtime_path),production_report_sha256=sha(runtime_path.read_bytes()),production_contract=current_contract,
        production_frame_cases=len(runtime['cases']),production_maximum_normalized_error=runtime['max_normalized_error'])

def compile_layer(root,chart,material,folder,shared,bones,uv,reference,geo):
    tag=material['material'];pixel=sha((folder/f'{tag}_Pixel.bin').read_bytes())
    source=folder/f'{tag}_Pixel.hlsl'
    if not source.exists()or token_contract(source.read_text())!=PIXEL_CONTRACT:return None
    if token_contract((folder/f'{tag}_Vertex.hlsl').read_text())!=VERTEX_CONTRACT:raise ValueError('Unsupported cooldown VS token contract')
    vertex=sha((folder/f'{tag}_Vertex.bin').read_bytes())
    if not bones:raise ValueError('Cooldown source surface has no runtime mesh')
    state=material['render_states'];blend=state['blend']['BlendDesc'][0]
    if not state['blend_enabled']or any(blend[k]!=v for k,v in dict(SourceBlend=2,DestinationBlend=6,BlendOperation=1,SourceAlphaBlend=2,DestinationAlphaBlend=6,AlphaBlendOperation=1,RenderTargetWriteMask=15).items()):raise ValueError('Changed cooldown premultiplied blend')
    stage=material['stages']['Pixel'];cb=[vector(v)for v in stage['cbuffer']];vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    if len(cb)!=17 or vm['status']!='decoded':raise ValueError('Changed cooldown TFX layout')
    keys={v['key']for v in vm['inputs']if v['kind']=='object_channel'}
    scope=compile_scope(root,chart['entity'],keys)
    if not any('weapon_firing'in p['engine_inputs'].values()for p in scope['objects']):raise ValueError('Cooldown scope lacks a firing lifecycle provider')
    programs={slot:prune_vector_lanes(fold(v['expression']))for slot,v in vm['outputs'].items()}
    inputs={k:[0.]*4 for k in keys};inputs.update({'1:0:float':0.,'1:1:float':0.})
    for slot,program in programs.items():cb[int(slot)]=evaluate(program,inputs)
    textures={r['slot']:r['resource']for r in reference['inputs']if r['stage']=='Pixel'}
    triple=[textures[s]for s in(4,5,6)]
    if any(t['dimension']!='D2'for t in triple):raise ValueError('Cooldown texture dimensions')
    samplers=[mask_sampler(stage,vm,3,t['image'])for t in triple]
    if any(s[2]['descriptor']['filter']!=21 or s[2]['descriptor']['mip_bias']!=-.5 for s in samplers):raise ValueError('Changed cooldown hardware trilinear sampler')
    gpu=admission(folder,tag,stage,root,chart)
    layer=dict(program='d2_lens_gear_pattern_v1',gear_variant=VARIANT,material=tag,bones=bones,uv_transform=uv,
        cbuffer=cb+[[0.]*4 for _ in range(51-len(cb))],ads_gain=[1.]*1001,dynamic_constants={},time_constants=programs,
        mask=triple[0]['image'],mask_srgb=triple[0]['srgb'],faces=[],cube_srgb=False,tangent=[1,0,0,1],
        flow_textures=[t['image']for t in triple],flow_srgb=[t['srgb']for t in triple],flow_wrap=[s[0]for s in samplers],flow_lod=[s[1]for s in samplers],
        object_scope=scope,model_units_per_metre=read(_project_path(Path(root)/'converted/first_person/rig.json'))['units_per_metre'])
    part=next(b for b in geo['bones']if b['name']in bones)
    body=body_view_adapter(root,chart,dict(render_stage=chart['part']['render_stage'],source_part=part.get('source_part',{})),layer)
    if body:layer['body_views']=True
    proof=dict(material=tag,variant=VARIANT,pixel_sha256=pixel,vertex_sha256=vertex,pixel_token_contract=PIXEL_CONTRACT,vertex_token_contract=VERTEX_CONTRACT,tfx=vm,
        source_mask_sampler=[s[2]for s in samplers],gpu_acceptance=gpu,object_scope=scope,
        adapter=dict(kind='MC selected-art namespace dependency routing',native_handles_recovered=False,native_cross_object_order_verified=False,
            neutral_object_inputs=[],global_channel_25=0,frame_1_8=0,exposure=1,atmosphere=1,volume_visibility=1,
            scene_depth='existing MC world/hand depth rejection',body_views=body),native_runtime_complete=False)
    return layer,proof
