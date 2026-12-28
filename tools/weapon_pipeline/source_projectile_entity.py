"""Convert a barrel-referenced projectile entity, independently of held ammo bones."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import numpy as np
from PIL import Image
from source_motion import read, write, sha
from reticle_material import decode, evaluate


def build(root, slug, out):
    root, out = _project_path(Path(root)), _project_path(Path(out))
    folder = _project_path(root/'source/projectile-models')
    if not (folder/'source_link.json').exists():
        return None
    link = read(folder/'source_link.json')
    raw = (_project_path(root/'source/raw'/f"{link['component']}.bin")).read_bytes()
    if sha(raw).lower() != link['sha256'].lower():
        raise ValueError('Projectile barrel source changed')
    for offset in link['offsets']:
        if raw[offset:offset+8] != bytes.fromhex(link['hash64'])[::-1]:
            raise ValueError('Projectile entity link no longer matches source bytes')
    entities = read(folder/'entity_models.json')
    entity = next(e for e in entities if e['entity'] == link['entity'])
    parts = entity['parts']
    materials = read(folder/'materials/materials.json')
    if len({p['material'] for p in parts}) != 1:
        raise ValueError('Projectile entity requires a multi-material atlas')
    material = next(m for m in materials if m['material'] == parts[0]['material'])
    pixel = folder/'materials'/f"{material['material']}_Pixel.bin"
    # Audited source G-buffer program, not a weapon-specific colour template.
    expected = 'afc2c4e4d0d7b731119ceeedb4f465985c4c034b4199255240e68f75b0297b4a'
    if sha(pixel.read_bytes()) != expected:
        raise ValueError('Projectile material program changed')
    stage = material['stages']['Pixel']; cb = np.array(stage['cbuffer'])
    textures = {t['slot']:t for t in stage['textures']}
    def texture(slot):
        p = _project_path(Path(textures[slot]['file']))
        return np.array(Image.open(p).convert('RGBA'), dtype=float)/255
    color, normal = texture(0), texture(1)
    if color.shape != normal.shape or color.shape[0] > 2048 or color.shape[1] > 2048:
        raise ValueError('Unsupported projectile texture dimensions')
    vm = decode(dict(stage, tfx_bytecode=stage['bytecode']))
    if vm['status'] != 'decoded' or set(vm['outputs']) != {'0'}:
        raise ValueError('Projectile material parameter program unsupported')
    # Source time input repeats every .5 seconds; bake its ten 20 Hz frames.
    linear = np.where(color[:,:,:3] <= .04045, color[:,:,:3]/12.92,
                      ((color[:,:,:3]+.055)/1.055)**2.4)
    frames=[]; specs=[]
    rough=np.minimum(np.clip(cb[34,1]*linear[:,:,1]+cb[34,0],cb[32,0],cb[33,0]),
                     np.clip(normal[:,:,2]+cb[1,2],0,1))
    for frame in range(10):
        tint=np.array(evaluate(vm['outputs']['0']['expression'], {'1:0:float':frame/20}))[:3]
        emission=color[:,:,3,None]*tint
        albedo=linear[:,:,0,None]*(1-np.clip((emission+linear[:,:,0,None]).max(2,keepdims=True)-1,0,1))+emission
        albedo/=np.maximum(1,albedo.max(2,keepdims=True))
        srgb=np.where(albedo<=.0031308,albedo*12.92,1.055*albedo**(1/2.4)-.055)
        frames.append(np.concatenate([np.clip(srgb,0,1),np.ones((*rough.shape,1))],axis=2))
        spec=np.zeros_like(color);spec[:,:,0]=1-np.sqrt(rough);spec[:,:,1]=.04
        spec[:,:,3]=np.clip(emission.max(2),0,254/255)
        specs.append(spec)
    name=slug+'_projectile';target=out/'textures/gun/uv';target.mkdir(parents=True,exist_ok=True)
    def save(path, data):Image.fromarray(np.rint(np.clip(data,0,1)*255).astype('uint8'),'RGBA').save(path)
    n=np.zeros_like(normal);n[:,:,:2]=(normal[:,:,:2]*cb[1,0]+cb[1,1]+1)/2;n[:,:,2]=1;n[:,:,3]=1
    save(target/(name+'.png'),frames[0]);save(target/(name+'_s.png'),specs[0]);save(target/(name+'_n.png'),n)
    frame_names=[]
    for frame in range(10):
        basename=name+'_'+str(frame)
        save(target/(basename+'.png'),frames[frame]);save(target/(basename+'_s.png'),specs[frame]);save(target/(basename+'_n.png'),n)
        frame_names.append(f'destiny2_gunpack:textures/gun/uv/{basename}.png')
    rig=read(out/'rig.json');scale=rig.get('units_per_metre',38)
    def vector(values):
        v=np.array(values);return np.stack([v[:,1],v[:,2],-v[:,0]],axis=1)
    meshes=[]
    for part in parts:
        lookup={int(v):i for i,v in enumerate(part['vertex_indices'])}
        triangles=[[lookup[int(v)] for v in row] for row in part['triangles']]
        meshes.append(dict(name='source_projectile_'+str(part['index']),pivot=[0,0,0],poly_mesh=dict(
            normalized_uvs=True,positions=(vector(part['positions'])*scale).round(6).tolist(),
            normals=vector(part['normals']).round(6).tolist(),uvs=part['uv'],
            polys=[[[i,i,i] for i in t] for t in triangles])))
    write(out/'models/bedrock'/f'{slug}_grenade.json',dict(format_version='1.12.0',**{'minecraft:geometry':[
        dict(description=dict(identifier='geometry.'+slug+'_grenade',texture_width=color.shape[1],texture_height=color.shape[0],
            visible_bounds_width=2,visible_bounds_height=2,visible_bounds_offset=[0,0,0]),bones=meshes)]}))
    report=dict(source='barrel_owned_entity',link=link,entity=entity['entity'],model=entity['model'],
        material=material['material'],vertices=sum(len(p['positions']) for p in parts),scale=scale,
        material_time_sample_hz=20,texture=f'destiny2_gunpack:textures/gun/uv/{name}.png',texture_frames=frame_names,native_origin_preserved=True)
    write(_project_path(root/'converted/source_projectile_mesh.json'),report)
    return report
