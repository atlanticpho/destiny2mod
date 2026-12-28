"""Move shared-atlas projectile UVs with the gun, preserving model structure."""
import copy
from pathlib import Path
import numpy as np
from source_motion import read


def canonical(document):
    document=copy.deepcopy(document)
    for geo in document['minecraft:geometry']:
        for key in ('texture_width','texture_height'):geo['description'].pop(key,None)
        for bone in geo['bones']:
            if 'poly_mesh' in bone:bone['poly_mesh'].pop('uvs',None)
    return document


def paired_uvs(before,after,document):
    old={b['name']:b['poly_mesh'] for g in before['minecraft:geometry'] for b in g['bones'] if 'poly_mesh' in b}
    new={b['name']:b['poly_mesh'] for g in after['minecraft:geometry'] for b in g['bones'] if 'poly_mesh' in b}
    old_extent=tuple(before['minecraft:geometry'][0]['description'][k] for k in ('texture_width','texture_height'))
    extent=tuple(after['minecraft:geometry'][0]['description'][k] for k in ('texture_width','texture_height'))
    result=copy.deepcopy(document)
    for geo in result['minecraft:geometry']:
        if tuple(geo['description'][k] for k in ('texture_width','texture_height'))!=old_extent:
            raise ValueError('Shared projectile is not at the paired original atlas extent')
        for bone in geo['bones']:
            if 'poly_mesh' not in bone:continue
            name=bone['name'];uv=np.asarray(bone['poly_mesh']['uvs'])
            if name not in old or name not in new:raise ValueError('Shared projectile has no source mesh: '+name)
            a=np.asarray(old[name]['uvs']);b=np.asarray(new[name]['uvs'])
            if a.shape!=b.shape:raise ValueError('Gun UV topology changed')
            if np.any(uv.min(0)<a.min(0)-1e-6) or np.any(uv.max(0)>a.max(0)+1e-6):
                raise ValueError('Projectile UV does not belong to the paired gun mesh')
            mapped=np.empty_like(uv)
            for axis in range(2):
                design=np.c_[a[:,axis],np.ones(len(a))];fit,_,rank,_=np.linalg.lstsq(design,b[:,axis],rcond=None)
                if rank!=2 or np.max(abs(design@fit-b[:,axis]))>1e-8:
                    raise ValueError('Gun mesh atlas mapping is not affine: '+name)
                mapped[:,axis]=uv[:,axis]*fit[0]+fit[1]
            bone['poly_mesh']['uvs']=mapped.tolist()
        geo['description'].update(texture_width=extent[0],texture_height=extent[1])
    if canonical(result)!=canonical(document):raise ValueError('Non-UV projectile data changed')
    return result


def independent_texture(data,slug):
    if isinstance(data,dict):
        value=data.get('projectile_texture')
        if value and value!='destiny2_gunpack:textures/gun/uv/'+slug+'.png':return True
        return any(independent_texture(v,slug) for v in data.values())
    if isinstance(data,list):return any(independent_texture(v,slug) for v in data)
    return False


def stage_related(assets,slug,before,after):
    assets=Path(assets);path=assets/'models/bedrock'/(slug+'_grenade.json')
    if not path.exists():return []
    data=assets/'data/guns'/(slug+'_data.json')
    if data.exists() and independent_texture(read(data),slug):return []
    return [(path,paired_uvs(before,after,read(path)))]
