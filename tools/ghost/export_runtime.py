"""Package original Generalist geometry and decoded source bone poses for MC.

Actor placement is rebased to the native Ghost body frame; no shell motion is authored.
The runtime is a small rigid-skin sampler, independent of weapon animation state.
"""
import hashlib,json,shutil,sys
from pathlib import Path
import numpy as np
from scipy.spatial.transform import Rotation
from PIL import Image
from export_eye_channels import export as export_eye_channels

ROOT=Path('E:/A1/ghost')
REPO=Path(__file__).resolve().parents[2]
ASSETS=REPO/'src/main/resources/assets/destiny2mod'
read=lambda p:json.loads(p.read_text(encoding='utf-8-sig'))
def write(p,x):
    p.parent.mkdir(parents=True,exist_ok=True)
    p.write_text(json.dumps(x,ensure_ascii=False,separators=(',',':'),allow_nan=False)+'\n',encoding='utf-8')
def transform(a):
    m=np.eye(4);m[:3,:3]=Rotation.from_quat(a[:4]).as_matrix()*a[7];m[:3,3]=a[4:7];return m
def pose(m):
    scale=np.linalg.norm(m[:3,:3],axis=0)
    if not np.allclose(scale,scale[0],atol=2e-5):raise ValueError('Nonuniform native Ghost scale')
    return np.r_[Rotation.from_matrix(m[:3,:3]/scale).as_quat(),m[:3,3],scale[0]]

source=ROOT/'source';work=ROOT/'material_work/converted'
skeleton=read(source/'80BFC873/skeleton.json')
bind=np.array([b['rotation']+b['position']+[b['scale']] for b in skeleton])
inverse=[np.linalg.inv(transform(a)) for a in bind]
plan=read(work/'material_plan.json');w,h=plan['width'],plan['height']
vertices=[];triangles=[]
for chart in plan['charts']:
    p=chart['part'];x,y,_,_=chart['rect'];cx,cy,cw,ch=chart['crop'];pw,ph=chart['plate_size'];offset=len(vertices)
    lookup={int(v):i for i,v in enumerate(p['vertex_indices'])}
    for xyz,normal,uv,weights in zip(p['positions'],p['normals'],p['uv'],p['weights']):
        bone=[int(i) for i,v in zip(weights['indices'],weights['values']) if v>0]
        if len(bone)!=1:raise ValueError('Generalist requires unsupported blended skin')
        i=bone[0];local=inverse[i]@np.r_[xyz,1];n=inverse[i][:3,:3]@normal;n/=np.linalg.norm(n)
        vertices.append([*local[:3],*n,(x+uv[0]*pw-cx)/w,(y+cy+ch-uv[1]*ph)/h,i])
    triangles.extend([[offset+lookup[int(i)] for i in tri] for tri in p['triangles']])
# Preserve the separate original decal and eye meshes. The fallback texture uses
# normal-incidence colour; the dedicated shader consumes source parallax/eyelids.
layers=[]
eye_source=read(ROOT/'eye/native/80CF7110/mesh.json')
eye_mesh=next(p for p in eye_source if p['material']=='80CF64DF')
eye_tangents=dict(zip(eye_mesh['vertex_indices'],eye_mesh['tangents']))
for p in read(ROOT/'generalist/80CF7110/mesh.json'):
    if p['render_stage'] not in ('Decals','Transparents'):continue
    offset=len(vertices);lookup={int(v):i for i,v in enumerate(p['vertex_indices'])}
    for xyz,normal,uv,weights in zip(p['positions'],p['normals'],p['uv'],p['weights']):
        bones=[int(i) for i,v in zip(weights['indices'],weights['values']) if v>0]
        if len(bones)!=1:raise ValueError('Blended custom surface')
        i=bones[0];local=inverse[i]@np.r_[xyz,1];n=inverse[i][:3,:3]@normal;n/=np.linalg.norm(n)
        vertices.append([*local[:3],*n,uv[0],1-uv[1],i])
        if p['render_stage']=='Transparents':
            native_index=p['vertex_indices'][len(vertices)-offset-1]
            original_index=eye_mesh['vertex_indices'].index(native_index)
            if not np.allclose(xyz,eye_mesh['positions'][original_index],atol=1e-8):
                raise ValueError('Eye tangent source does not match original geometry')
            tangent=eye_tangents[native_index]
            t=inverse[i][:3,:3]@np.array(tangent[:3]);t/=np.linalg.norm(t)
            vertices[-1].extend([*t,tangent[3]])
    layers.append(dict(texture='generalist_eye' if p['render_stage']=='Transparents' else 'generalist_decals',
        emissive=p['render_stage']=='Transparents',triangles=[[offset+lookup[int(i)] for i in tri] for tri in p['triangles']]))
write(ASSETS/'models/ghost/generalist.json',dict(vertices=[np.round(v,8).tolist() for v in vertices],triangles=triangles,layers=layers,bones=13,display_scale=2.5))

tags=dict(summon='80A8A445',idle='80A8A444',recall='80A8A446',scan_start='80A8A45D',scan_loop='80A8A45E',scan_end='80A8A45F')
scan_reference=transform(np.load(ROOT/'decoded/80A8A45E.npz')['object_poses'][0,1])
clips={};checks={}
for role,tag in tags.items():
    loaded=np.load(ROOT/'decoded'/f'{tag}.npz');poses=loaded['object_poses'];times=loaded['normalized_times']
    anchor=scan_reference if role.startswith('scan_') else transform(poses[0,1])
    rebase=transform(bind[1])@np.linalg.inv(anchor)
    frames=np.array([[pose(rebase@transform(b)) for b in frame] for frame in poses])
    for f in range(1,len(frames)):
        flip=np.sum(frames[f,:,:4]*frames[f-1,:,:4],axis=1)<0;frames[f,flip,:4]*=-1
    count=(len(times)-1)//4+1;duration=(count-1)/30
    clips[role]=dict(tag=tag,duration=duration,frames=np.round(frames,8).tolist())
    # Independently check the rebased skinning against unconverted source poses.
    max_error=0.
    for f in [0,len(frames)//2,len(frames)-1]:
        for i,b in enumerate(frames[f]):max_error=max(max_error,float(np.max(np.abs(transform(b)-rebase@transform(poses[f,i])))))
    checks[role]=dict(source_tag=tag,source_frames=count,samples=len(frames),matrix_roundtrip_error=max_error,
        original_action_hash=next(a['action_hash'] for a in read(source/'actions.json')['actions'] if any(c['clip']==tag for group in a['choices'] for c in group)))
write(ASSETS/'animations/ghost/native.json',dict(fps=30,clips=clips))

texture_dir=ASSETS/'textures/entity/ghost';texture_dir.mkdir(parents=True,exist_ok=True)
for suffix in ['', '_n', '_s']:
    shutil.copy2(work/f'textures/gun/uv/generalist{suffix}.png',texture_dir/f'generalist{suffix}.png')
em=np.array(Image.open(work/'textures/gun/uv/generalist_emission.png').convert('RGBA'))
em[...,3]=np.max(em[...,:3],axis=2);Image.fromarray(em).save(texture_dir/'generalist_glow.png')
custom=ROOT/'generalist/80CF7110/textures'
shutil.copy2(custom/'80C3AA83.png',texture_dir/'generalist_decals.png')
constants=next(m for m in read(ROOT/'eye/materials/materials.json') if m['material']=='80CF64DF')['stages']['Pixel']['cbuffer']
colour=np.array(constants[14][:3])+(1-constants[18][0])*np.array(constants[15][:3])+constants[18][0]*np.array(constants[17][:3])
mask=np.array(Image.open(custom/'80CEBE80.png').convert('RGB'))[...,0]/255.
eye=np.zeros((*mask.shape,4),dtype=np.uint8)
# EYES uses ONE/ONE additive blending: alpha does not mask its RGB. Bake the
# source shape into RGB as well, or the entire original eye surface glows as a
# rectangle. Retain zero alpha on black texels for shader-pack interoperability.
eye[...,:3]=np.rint(mask[...,None]*np.clip(colour,0,1)**(1/2.2)*255).astype(np.uint8)
eye[...,3]=np.rint(mask*255).astype(np.uint8)
Image.fromarray(eye).save(texture_dir/'generalist_eye.png')
shutil.copy2(custom/'80CEBE80.png',texture_dir/'generalist_eye_mask.png')
if max(mask[0].max(),mask[-1].max(),mask[:,0].max(),mask[:,-1].max()) != 0:
    raise ValueError('Source black-border adapter requires a zero-valued border')
# Source parallax coefficients are shader uniforms, not duplicated magic values
# in Java. Native clip eyelids are exported separately; exposure remains neutral.
uniforms=[dict(name=n,type='matrix4x4',count=16,values=np.eye(4).flatten().tolist()) for n in ['ModelViewMat','ProjMat']]
uniforms += [dict(name=n,type='float',count=c,values=v) for n,c,v in [
    ('Parallax',2,[constants[13][0],constants[16][0]]),
    ('NearColour',4,constants[14]),('SurfaceColour',4,constants[15]),('FarColour',4,constants[17]),
    ('LayerMix',1,[constants[18][0]]),('FogStart',1,[0]),('FogEnd',1,[1])]]
write(ASSETS.parent/'minecraft/shaders/core/d2_ghost_eye.json',dict(vertex='d2_ghost_eye',fragment='d2_ghost_eye',
    samplers=[dict(name=f'Sampler{i}') for i in range(3)],uniforms=uniforms))
eye_channels=export_eye_channels()
eye_inputs=next(m for m in read(ROOT/'vfx/material_inputs.json') if m['material']=='80CF64DF')
sampler=next(s for s in eye_inputs['stages']['Pixel']['samplers'] if s['slot']==4)
if sampler['tag']!='80CF64E6' or 'AddressU: Border' not in sampler['description']:
    raise ValueError('Original eye sampler changed; re-audit the border adapter')
write(REPO/'docs/ghost/eye_material_manifest.json',dict(material='80CF64DF',pixel_shader='80CF64E1',
    source_tangents_sha256=hashlib.sha256((ROOT/'eye/native/80CF7110/mesh.json').read_bytes()).hexdigest(),
    original_inputs=eye_inputs,mask_sha256=hashlib.sha256((custom/'80CEBE80.png').read_bytes()).hexdigest(),
    source_parallax=[constants[13][0],constants[16][0]],source_colours=[constants[i] for i in (14,15,17)],source_mix=constants[18][0],
    adaptations=['Tangent transported through unused signed-short light/overlay attributes for this dedicated unlit pass.',
                 'D2 normal/tangent/bitangent skinning and cyclic axis conversion; texture V and displacement V both flipped.',
                 'Source black border retained; bilinear top mip replaces source anisotropic 2x and mip bias -0.5.',
                 'Source C9759679 clip threshold and t4/t5 eyelid masks are bound; external overrides/exposure remain neutral. See eye_channel_manifest.json.',
                 'Back-facing and near-tangent samples are discarded to prevent division singularities.',
                 'Source particle/light/flare scan sequences remain separate and are not implemented by this eye material.']))
report=dict(inventory_hash=1715842350,shell='Generalist Shell',entity='80BFC873',skeleton='80A866DE',control='80A866DF',
    mesh_entities=['80D0E90A','80CF7110'],vertices=len(vertices),triangles=len(triangles),bones=13,
    clips=checks,source_animation_backend=read(ROOT/'decoded/decode_report.json'),
    timing='30 source frames per second is an explicit MC playback adapter; source event scheduler is not reproduced.',
    placement='Fixed body reference rebasing; shell articulation and within-clip root deltas preserved. MC owns world position and target facing.',
    source_geometry_sha256={p.parent.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in (ROOT/'generalist').glob('*/mesh.json')},
    source_action_evidence=read(source/'actions.json')['source_sha256'],
    material=read(work/'material_report.json'),custom_surfaces=layers,
    eye_tangents_sha256=hashlib.sha256((ROOT/'eye/native/80CF7110/mesh.json').read_bytes()).hexdigest(),
    limitations=['Latest executable parity and source full scheduler not verified; SK2999 original-instruction compatibility backend.',
                 'Source player arms use the separate joint rig export in first_person_manifest.json. Transmat sequences and joint-rig audio dispatch are not yet bound; world Ghost sound markers remain in audio_manifest.json.',
                 'Original eye mesh, tangents, parallax and clip eyelids are ported; external overrides, emotional colour TFX and exposure remain neutral MC adapters. Gamma/fog use MC.',
                 'Display scale 2.5 is a deliberate MC readability adapter. Normal/specular textures packaged but vanilla renderer does not consume PBR channels.'])
write(REPO/'docs/ghost/native_asset_manifest.json',report)
print(json.dumps(dict(vertices=len(vertices),triangles=len(triangles),clips=len(clips),bones=13,max_matrix_error=max(x['matrix_roundtrip_error'] for x in checks.values()))))
