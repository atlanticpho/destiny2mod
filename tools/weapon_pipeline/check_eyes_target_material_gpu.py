"""Render the shipped Eyes material program with its source images and TFX.

Acquisition uses the decoded current 0/.5/1 scalar and actual marked-list count;
the MC target-selection/LOS policy remains an adapter.
This tests dynamic pixels on a UV plane, not in-game HUD/optical equivalence.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import argparse
import hashlib
import sys
import numpy as np
from PIL import Image

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(ROOT / 'build/native-screen-python')))
import moderngl
from native_glsl import load
from source_motion import read, write
from reticle_material import decode, evaluate
from source_render_globals import package_identity


def run(root, out, current):
    root, out = _project_path(Path(root)), _project_path(Path(out))
    runtime = read(_project_path(root / 'converted/source_lens_runtime.json'))
    # Refreshes come from charm_bridge's current package reads. A dated authoring
    # directory is allowed only when the actual owning bytes/programs still match.
    current=_project_path(Path(current))
    version=package_identity('E:/SteamLibrary/steamapps/common/Destiny 2')
    owner=current/'current-source/raw'/f"{runtime['object_graph']['component']}.bin"
    if hashlib.sha256(owner.read_bytes()).hexdigest()!=runtime['object_graph']['sha256']:
        raise AssertionError('Current weapon object graph changed; rebuild before testing')
    fresh={m['material']:m for m in read(current/'current-materials/materials/materials.json')}
    proofs={m['material']:m for m in runtime['proof']}
    native={}
    for tag,material in fresh.items():
        pixel=(current/'current-materials/materials'/f'{tag}_Pixel.bin').read_bytes()
        if hashlib.sha256(pixel).hexdigest()!=proofs[tag]['pixel_sha256']:
            raise AssertionError('Current native program changed: '+tag)
        stage=dict(material['stages']['Pixel']);stage['tfx_bytecode']=stage['bytecode']
        native[tag]=decode(stage)
        if native[tag]['status']!='decoded':raise AssertionError('Current TFX decode failed: '+tag)
    assets=read(_project_path(root / 'converted/source_lens_assets.json'))
    shared = _project_path(Path(assets['shared_root']))
    current_images={};texture_proof=[]
    for surface in assets['surfaces']:
        if surface['material'] not in fresh:continue
        stage=fresh[surface['material']]['stages']['Pixel']
        by_slot={int(t['slot']):t for t in stage['textures']}
        for source in surface['inputs']:
            if source['stage']!='Pixel':continue
            tx=by_slot[source['slot']]
            if tx['tag']!=source['source_tag']:raise AssertionError('Current source texture slot changed')
            resource=source['resource']
            pairs=[(resource['image'],_project_path(Path(tx['file'])))] if resource['dimension']=='D2' else [
                (resource['faces'][face['face']],_project_path(Path(face['file']))) for face in tx['faces']]
            for ref,path in pairs:
                actual=np.asarray(Image.open(path).convert('RGBA'))
                shipped=np.asarray(Image.open(shared/ref['asset']).convert('RGBA'))
                if actual.shape!=shipped.shape or not np.array_equal(actual,shipped):
                    raise AssertionError('Current source image changed: '+tx['tag'])
                current_images[ref['asset']]=path
            texture_proof.append(dict(material=surface['material'],slot=source['slot'],tag=tx['tag'],
                source_sha256=tx['source_sha256'],mip0_rgba_identical=True))
    ctx = moderngl.create_standalone_context(require=330)
    vertex = '''#version 150
in vec2 position;uniform vec4 InputTangent;
out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=position*.5+.5;viewPosition=vec3(0,0,-1);viewNormal=vec3(0,0,1);
vertexTangent=InputTangent;gl_Position=vec4(position,0,1);}'''
    fragment = load(_project_path(ROOT / 'src/main/resources/assets/minecraft/shaders/core/d2_lens_radial_cube.fsh'))
    program = ctx.program(vertex_shader=vertex, fragment_shader=fragment)
    vao = ctx.simple_vertex_array(program, ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1], 'f4').tobytes()), 'position')
    target = ctx.simple_framebuffer((128,128), components=4, dtype='f4'); target.use()
    program['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes())
    program['SourceGain'] = 1; program['SourceTangentStream'] = 1
    fallback = ctx.texture((1,1),4,np.ones(4,'f4').tobytes(),dtype='f4')
    geometry_assets={l[k]['asset'] for l in runtime['layers'] for k in ('normal','gstack') if l.get(k)}
    geometry_assets.update(l['mask']['asset'] for l in runtime['layers'] if l['gear_variant']==20)
    cache = {}; results = [];geometry_images=[]
    def bind(ref, slot):
        if ref:
            if ref['asset'] in current_images:path=current_images[ref['asset']]
            elif ref['asset'] in geometry_assets:
                # The original deferred model atlas is not one of
                # this material's native PS texture bindings. Keep that test
                # geometry input explicit; current PS-owned inputs above are fresh.
                path=shared/ref['asset']
                if ref['asset'] not in geometry_images:geometry_images.append(ref['asset'])
            else:raise AssertionError('Unverified native texture binding: '+ref['asset'])
            if path not in cache:
                a = np.asarray(Image.open(path).convert('RGBA'),np.float32)/255
                cache[path] = ctx.texture((a.shape[1],a.shape[0]),4,a.tobytes(),dtype='f4')
            cache[path].use(slot)
        else: fallback.use(slot)
        program[f'Sampler{slot}'] = slot
    for layer in runtime['layers']:
        if not any('CF0637C7' in str(layer.get(field,{})) for field in ('object_constants','time_constants')):
            continue
        for slot in range(12): bind(None,slot)
        bind(layer['mask'],0); bind(layer.get('normal'),7); bind(layer.get('gstack'),8); bind(layer.get('pattern_aux'),9)
        for i,face in enumerate(layer.get('faces',[])): bind(face,i+1)
        for i,ref in enumerate(layer.get('flow_textures',[])): bind(ref,i+1)
        program['FlowSrgb'] = tuple(map(int,layer.get('flow_srgb',[False]*3)))
        program['FlowBorder'] = tuple(map(int,layer.get('flow_border',[False]*3)))
        for i,wrap in enumerate(layer.get('flow_wrap',[[False,False]]*3)):
            program[f'FlowWrap{i+1}'] = tuple(map(int,wrap))
        for i,lod in enumerate(layer.get('flow_lod',[[0,0,0,0]]*3)):
            program[f'FlowLod{i+1}'] = lod
        program['Srgb'] = (int(layer['mask_srgb']),int(layer.get('cube_srgb',False)))
        program['ProgramMode'] = 7+layer['gear_variant']
        program['InputTangent'] = (1,0,0,1)
        images=[]; states=[]
        for progress,count,fired,time in ((0,0,0,.37),(.5,0,0,.37),(1,0,0,.37),
                (1,0,1,.37),(1,0,0,.87),(0,0,1,.37),(1,1,0,.37),(1,6,0,.37)):
            inputs={key:[float(v)]*4 for key,v in {'32CC5402':1,'59E4FF8D':fired,'1067404C':progress,
                '7B8F8685':count,'79FD498A':1,'9F7F13A9':1,'64590948':1}.items()}
            inputs.update({'1:0:float':time,'1:1:float':time})
            for channel in runtime['object_graph']['channels']:
                if channel['status']=='decoded': inputs[channel['hash']] = evaluate(channel['expression'],inputs)
            cb=np.asarray(layer['cbuffer'],float).copy()
            for key,values in layer.get('dynamic_constants',{}).items(): cb[int(key)] = values[1000]
            for field in ('object_constants','time_constants'):
                for key,expression in layer.get(field,{}).items():
                    actual=evaluate(expression,inputs)
                    original=evaluate(native[layer['material']]['outputs'][key]['expression'],inputs)
                    if max(abs(a-b) for a,b in zip(actual,original))>1e-6:
                        raise AssertionError((layer['material'],key,'current TFX/production mismatch'))
                    cb[int(key)] = original
            for i in range(77):
                if f'Cb{i}' in program: program[f'Cb{i}'] = cb[i] if i<len(cb) else [0,0,0,0]
            target.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
            pixels=np.frombuffer(target.read(components=4,dtype='f4'),np.float32).reshape(128,128,4).copy()
            if not np.isfinite(pixels).all(): raise AssertionError((layer['material'],'nonfinite output'))
            images.append(pixels);states.append(dict(acquisition=progress,marked_targets=count,fired=bool(fired),seconds=time,
                pixels_sha256=hashlib.sha256(pixels.tobytes()).hexdigest(),maximum_rgb=float(pixels[...,:3].max())))
        changed=lambda a,b:int(np.any(abs(images[a]-images[b])>1e-6,axis=-1).sum())
        results.append(dict(material=layer['material'],gear_variant=layer['gear_variant'],
            acquisition_changed_pixels=changed(0,2),launch_changed_pixels=changed(2,3),time_changed_pixels=changed(2,4),
            unlocked_launch_changed_pixels=changed(0,5),one_target_changed_pixels=changed(2,6),six_targets_changed_pixels=changed(2,7),states=states))
    if not results or not any(r['acquisition_changed_pixels'] for r in results):
        raise AssertionError('Original acquisition channel does not reach production pixels')
    if not any(r['launch_changed_pixels'] for r in results): raise AssertionError('Actual missile launch is visually masked')
    # The original TFX lerp operand order is b + (a-b)*t. Its outer
    # CF0637C7=0 gate selects the constant base and deliberately masks firing.
    # Keep this negative control rather than inventing an always-visible flash.
    if any(r['unlocked_launch_changed_pixels'] for r in results): raise AssertionError('Unlocked firing bypassed the original target gate')
    write(out,dict(status='passed',scope=__doc__,renderer=ctx.info['GL_RENDERER'],
        source_component=runtime['object_graph']['component'],source_sha256=runtime['object_graph']['sha256'],source_version=version,
        native_scalar_enum_verified=True,actual_client=False,current_source_textures=texture_proof,
        unlocked_firing_masked_by_original_target_gate=True,
        auxiliary_production_geometry_atlas_images=geometry_images,results=results))
    print('EYES_TARGET_MATERIAL_GPU_OK',[(r['material'],r['unlocked_launch_changed_pixels']) for r in results])
    ctx.release()


if __name__=='__main__':
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--root',type=Path,default=_project_path(Path('E:/A1/weapons/workbench/2399110176/runs/latest_20261006_2399110176')))
    parser.add_argument('--out',type=Path,default=_project_path(ROOT/'build/eyes-lock-20261010/target-material-gpu.json'))
    parser.add_argument('--current',type=Path,default=_project_path(ROOT/'build/eyes-lock-20261010'))
    args=parser.parse_args();run(args.root,args.out,args.current)
