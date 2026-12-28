"""Source-backed loot surfaces. Retain inward opaque walls, core and outer layers.

Local colour/parallax equations come from the extracted shaders. MC lighting and
display mapping remain adapters; no original scene cubemap/TFX animation claim.
"""
import hashlib,json,shutil
from pathlib import Path
import numpy as np
from PIL import Image

ROOT=Path('E:/A1/loot');REPO=Path(__file__).resolve().parents[2]
ASSETS=REPO/'src/main/resources/assets/destiny2mod';CORE=REPO/'src/main/resources/assets/minecraft/shaders/core'
read=lambda p:json.loads(p.read_text(encoding='utf-8-sig'))
parts={p['index']:p for p in read(ROOT/'source/80C31379/mesh.json')}
glimmer_parts={p['index']:p for p in read(ROOT/'glimmer-extra-source/80C31199/mesh.json')}
mats={m['material']:m['stages']['Pixel'] for m in read(ROOT/'materials/materials.json')}
mats.update({m['material']:m['stages']['Pixel'] for m in read(ROOT/'glimmer-extra-source/materials/materials.json')})
inputs={m['material']:m['stages']['Pixel'] for m in read(ROOT/'material_inputs.json')}
tfx={m['material']:m['outputs'] for m in read(ROOT/'tfx.json')}
programs={};files=[]
identity=[1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1]
def uniform(name,values):
    return dict(name=name,type='float',count=len(values),values=values)
def authored(tag,slot):
    """Evaluate the authored gradient's first key (neutral GlobalChannel135=0).

    Do not mistake a zero static cbuffer for a runtime material value. Parse the
    decompiled call's top-level arguments, not an arbitrary TFX constant index.
    """
    expr=tfx[tag].get(str(slot),'')
    token='bytecode_op_gradient4_const('
    if token not in expr:return mats[tag]['cbuffer'][slot]
    text=expr.split(token,1)[1];depth=0;args=[];start=0
    for i,ch in enumerate(text):
        if ch=='(':depth+=1
        elif ch==')':
            if depth==0:args.append(text[start:i]);break
            depth-=1
        elif ch==',' and depth==0:args.append(text[start:i]);start=i+1
    return [float(x) for x in args[1].strip().removeprefix('float4(').removesuffix(')').split(',')]
def program(tag,family,params):
    key='d2_loot_'+tag.lower()
    if key in programs:return key
    source_parts=glimmer_parts if tag=='80C3EA3D' else parts
    source_dir='glimmer-extra-source/80C31199' if tag=='80C3EA3D' else 'source/80C31379'
    slots={t['slot']:t['hash'] for p in source_parts.values() if p['material']==tag for t in p['textures']}
    # Bind only the source channels actually used by the selected equations.
    selected={'solid':[], 'surface':[0,1,3], 'glyph':[0,1,2], 'glimmer_block':[2,3,4], 'glimmer_shell':[1,2,3]}[family]
    textures=[]
    for slot in selected:
        src=ROOT/f'{source_dir}/textures/{slots[slot]}.png';dest=ASSETS/f'textures/entity/loot/source/{slots[slot].lower()}.png'
        dest.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(src,dest);files.append(dest)
        textures.append('destiny2mod:'+str(dest.relative_to(ASSETS)).replace('\\','/'))
    if family=='glimmer_shell':
        meta=read(ROOT/'volume.json');assert (meta['Width'],meta['Height'],meta['Depth'])==(64,64,64)
        volume=np.frombuffer((ROOT/'volume.rgba').read_bytes(),dtype=np.uint8).reshape(64*64,64,4)
        dest=ASSETS/'textures/entity/loot/source/80d8a478_volume.png';Image.fromarray(volume).save(dest);files.append(dest)
        textures.append('destiny2mod:textures/entity/loot/source/80d8a478_volume.png')
    if family=='surface':
        cube=np.frombuffer((ROOT/'cubemap.rgba').read_bytes(),np.uint8).reshape(384,64,4)
        dest=ASSETS/'textures/entity/loot/source/80c3a6e0_faces.png';Image.fromarray(cube).save(dest);files.append(dest)
        textures.append('destiny2mod:textures/entity/loot/source/80c3a6e0_faces.png')
    data=dict(vertex='d2_loot_native',fragment='d2_loot_'+family,
        samplers=[dict(name='Sampler'+str(i)) for i in range(len(textures))],
        uniforms=[dict(name=n,type='matrix4x4',count=16,values=identity) for n in ['ModelViewMat','ProjMat']]+[uniform(k,v) for k,v in params.items()])
    if family=='surface':data['uniforms'].append(dict(name='CameraRotation',type='matrix4x4',count=16,values=identity))
    path=CORE/(key+'.json');path.write_text(json.dumps(data,separators=(',',':'))+'\n');files.append(path)
    programs[key]=dict(textures=textures,blend='opaque' if family in ['solid','glimmer_block'] else 'premultiplied',cull=family!='glyph')
    return key

def mesh(index,key,source=None):
    p=(parts if source is None else source)[index];lookup={int(v):i for i,v in enumerate(p['vertex_indices'])};vertices=[]
    for xyz,n,uv,t in zip(p['positions'],p['normals'],p['uv'],p['tangents']):
        # Undo Charm's export V flip, retain shader-native UV. Z-up to Y-up.
        vertices.append([xyz[0],xyz[2],-xyz[1],n[0],n[2],-n[1],uv[0],1-uv[1],t[0],t[2],-t[1],t[3]])
    return dict(vertices=vertices,triangles=[[lookup[int(i)] for i in tri] for tri in p['triangles']],program=key,source_part=index)

roles={'common':(1,'grey',0,9,66,62),'uncommon':(6,'green',6,14,73,56),'rare':(3,'blue',2,11,71,75),
       'legendary':(4,'purple',3,12,53,58),'exotic':(0,'gold',5,8,46,51),'material':(8,'quest',None,15,55,70)}
models={};audit={}
for role,(group,native,core,wall,shell,glyph) in roles.items():
    selected=[]
    for idx in [core,wall]:
        if idx is None:continue
        tag=parts[idx]['material'];cb=mats[tag]['cbuffer']
        selected.append(mesh(idx,program(tag,'solid',{'BaseColour':cb[0]})))
    tag=parts[glyph]['material'];mat=mats[tag];cb=mat['cbuffer'];quest=role=='material'
    colour=authored(tag,12 if quest else 10)
    selected.append(mesh(glyph,program(tag,'glyph',{'GlyphColour':colour,'NoiseUV':cb[9 if quest else 7],
        'GlyphParams':[cb[8 if quest else 6][0],cb[11 if quest else 9][0],authored(tag,15 if quest else 13)[0],cb[16 if quest else 14][0]],
        'GameTime':[0],'QuestFactor':[.4 if quest else 1.0],'QuestDistance':[1.0 if quest else 0.0]})))
    tag=parts[shell]['material'];mat=mats[tag];cb=mat['cbuffer']
    colour=authored(tag,8)
    selected.append(mesh(shell,program(tag,'surface',{'Tint':colour,'SurfaceUV':cb[7],
        'DetailColour':authored(tag,11),'GameTime':[0],
        'SurfaceParams':[cb[9][0],cb[22 if quest else 21][0],cb[22 if quest else 21][1],cb[34 if quest else 33][0]],
        'OpacityScale':[cb[35 if quest else 34][0]],'ReflectionColour':cb[19 if quest else 11],
        'ReflectionParams':[cb[18][0],cb[20 if quest else 19][0],cb[21 if quest else 20][0],cb[21 if quest else 20][1]]})))
    # Source stage iterator submits original part indices in ascending order.
    # Shell/glyph order is not identical across rarity permutations.
    selected.sort(key=lambda p:p['source_part'])
    models[role]=selected;audit[role]=dict(group=group,permutation=native,parts=[m['source_part'] for m in selected],triangles=sum(len(m['triangles']) for m in selected))
cb=mats['80C3EA3D']['cbuffer']
block_program=program('80C3EA3D','glimmer_block',{'MaskUV':cb[15],'MaskRemap':cb[16],
    'NormalUV':cb[26],'NormalRemap':cb[27],'DetailUV':cb[28],'DetailRemap':cb[29],
    'BaseColour':cb[1],'BaseTint':cb[2],'BasePower':[cb[0][0]],
    'RimParams':[cb[17][0],cb[17][1],cb[18][0],cb[21][0]],
    'EmissionMask':[cb[19][0],cb[19][1],cb[20][0]],
    'EmissionBase':cb[22],'EmissionColour':cb[23],'EmissionLimits':[cb[24][0],cb[25][0]]})
cb=mats['80A5B6C9']['cbuffer']
shell_program=program('80A5B6C9','glimmer_shell',{'MaskUV':cb[11],'MaskParams':[cb[12][0],cb[13][0],cb[16][0],cb[16][1]],
    'NearUV':cb[17],'FarUV':cb[19],'Parallax':[cb[20][0],cb[24][0],cb[27][0]],
    'NearRemap':cb[18],'FarRemap':cb[21],'BlendParams':cb[22],'ColourUV':cb[23],
    'ColourUV2':cb[26],'ColourRemap':cb[25],'ColourRemap2':cb[28],'ColourBlend':cb[29],
    'Blue':cb[33],'Green':cb[34],'Other':cb[35],'Intensity':[cb[32][0],cb[36][0],cb[37][0]],
    'Facing':[cb[38][0],cb[38][1],cb[39][0]],'Opacity':[cb[57][0]],
    'VolumeScale':cb[5][:3],'VolumeColour':cb[10],'VolumeParams':[cb[7][0],cb[8][0],cb[9][0],cb[40][0]],
    'GameTime':[0],'CameraWorld':[0,0,0]})
for variant in range(6):
    role='glimmer' if variant==0 else f'glimmer_{variant}'
    models[role]=[mesh(variant,block_program,glimmer_parts),mesh(24+variant,shell_program,glimmer_parts)]
    audit[role]=dict(source_entity='80C31199',model='80C3EA3F',component='80C3EA44',group=variant,
        parts=[variant,24+variant],scale=1,triangles=sum(len(p['triangles']) for p in models[role]))
path=ASSETS/'models/loot/native.json';path.write_text(json.dumps(dict(models=models,programs=programs),separators=(',',':'),allow_nan=False)+'\n');files.append(path)
# Compute winding from original coordinates, so inward geometry cannot be mistaken for duplicates again.
for role,model in models.items():
    audit[role]['surfaces']=[]
    for m in model:
        p=(glimmer_parts if role.startswith('glimmer') else parts)[m['source_part']];xyz=np.array(p['positions']);lookup={v:i for i,v in enumerate(p['vertex_indices'])};tri=np.array([[lookup[i] for i in t] for t in p['triangles']]);v=xyz[tri];cross=np.cross(v[:,1]-v[:,0],v[:,2]-v[:,0]);dot=np.sum(cross*(v.mean(1)-xyz.mean(0)),1)
        audit[role]['surfaces'].append(dict(part=p['index'],material=p['material'],outward_triangles=int(sum(dot>0)),inward_triangles=int(sum(dot<0)),bounds=np.ptp(xyz,axis=0).tolist()))
files+=list(CORE.glob('d2_loot_*.vsh'))+list(CORE.glob('d2_loot_*.fsh'))+[CORE/'d2_loot_blur.json',CORE/'d2_loot_composite.json']
for existing in (ASSETS/'textures/entity/loot/source').glob('*.png'):
    # NTFS preserves the old spelling when overwriting an existing file. ZIP
    # resource lookup does not; normalize actual directory entries, not just JSON.
    if existing.name!=existing.name.lower():existing.rename(existing.with_name(existing.name.lower()))
report=dict(source_entity='80C31379',model='80A5B704',component='80A5B709',roles=audit,original_model=True,
    geometry_policy='Original selected vertices, normals, tangents, UVs and triangle winding; proper axis rotation only, uniform scale 1. Inward GBuffer walls are intentional.',
    material_scope='Source local equations, original premultiplied blend/cull states, sRGB colour decoding, six-face material cubemap, full 64-cubed noise and time scroll. Static TFX first colour. Shared RGBA16F composition with explicit MC lighting/exposure/bloom adapters; no D2 global-scene or postprocess equivalence.',
    sampler_evidence='E:/A1/loot/material_inputs.json',files={str(p.relative_to(REPO/'src/main/resources')).replace('\\','/'):hashlib.sha256(p.read_bytes()).hexdigest() for p in sorted(set(files))})
(REPO/'docs/loot/native_asset_manifest.json').write_text(json.dumps(report,indent=2)+'\n')
print(json.dumps(audit,indent=2))
