"""Repack mesh UV bounds and aligned atlas channels, preserving an exact backup.

Source extraction files and user Blockbench edits are not inputs or outputs.
"""
import argparse
import copy
import math
from pathlib import Path
import shutil
import numpy as np
from PIL import Image
from atlas_budget import layout
from reticle_pack import read_pack_json,resource_path
from source_motion import write,sha


def remap_lens(profile,before,after):
    """Lens masks use source UVs; keep that mapping invariant under atlas packing."""
    old={b['name']:b for g in before['minecraft:geometry'] for b in g['bones']}
    new={b['name']:b for g in after['minecraft:geometry'] for b in g['bones']}
    result=copy.deepcopy(profile)
    for layer in result.get('layers',[]):
        transforms=[]
        for name in layer['bones']:
            a=np.asarray(old[name]['poly_mesh']['uvs']);b=np.asarray(new[name]['poly_mesh']['uvs'])
            if a.shape!=b.shape:raise ValueError('Lens mesh topology changed during UV repack')
            uv=layer['uv_transform'];updated=list(uv)
            for axis in range(2):
                design=np.c_[b[:,axis],np.ones(len(b))]
                coefficients,_,rank,_=np.linalg.lstsq(design,a[:,axis],rcond=None)
                if rank!=2 or not np.allclose(design@coefficients,a[:,axis],atol=1e-6):
                    raise ValueError('Lens atlas remap is not affine')
                updated[axis]=uv[axis]*coefficients[0]
                updated[axis+2]=uv[axis]*coefficients[1]+uv[axis+2]
            transforms.append(updated)
        if not all(np.allclose(t,transforms[0],atol=1e-5) for t in transforms):
            raise ValueError('Lens layer spans differently packed charts')
        layer['uv_transform']=[float(v) for v in transforms[0]]
    return result


def repack(resources,display_path,output):
    resources=Path(resources).resolve();output=Path(output).resolve();d=read_pack_json(display_path)
    image_path=resource_path(resources,d['texture'],'textures','.png')
    with Image.open(image_path) as im:size=im.size
    if max(size)<=2048:return dict(display=str(display_path),status='already_2k',size=size)
    surface=image_path.with_suffix('.surface.json')
    texture_paths=set(image_path.parent.glob(image_path.stem+'*.png'))
    def references(value):
        if isinstance(value,str) and ':textures/' in value and value.endswith('.png'):yield value
        elif isinstance(value,dict):
            for v in value.values():yield from references(v)
        elif isinstance(value,list):
            for v in value:yield from references(v)
    if surface.exists():
        for ref in references(read_pack_json(surface)):
            path=resource_path(resources,ref.replace(':textures/',':')[:-4],'textures','.png')
            with Image.open(path) as im:
                if im.size!=size:raise ValueError('Surface frame dimensions differ from mesh atlas: '+str(path))
            texture_paths.add(path)
    geo_path=resource_path(resources,d['model'],'geo_models')
    documents={geo_path:read_pack_json(geo_path)}
    old_geo=copy.deepcopy(documents[geo_path])
    slug=Path(display_path).stem.removesuffix('_display')
    projectile=resources/'assets/destiny2_gunpack/models/bedrock'/f'{slug}_grenade.json'
    if projectile.exists():documents[projectile]=read_pack_json(projectile)
    charts={};meshes=[]
    for doc in documents.values():
        for g in doc['minecraft:geometry']:
            for bone in g['bones']:
                mesh=bone.get('poly_mesh')
                if not mesh:continue
                if not mesh.get('normalized_uvs'):raise ValueError('Non-normalized mesh UV')
                uv=np.array(mesh['uvs'],float);pixels=uv*np.array(size)*[1,-1]+[0,size[1]]
                low=np.floor(pixels.min(0)+1e-5).astype(int);high=np.ceil(pixels.max(0)-1e-5).astype(int)
                high=np.maximum(high,low+1)
                if (low<0).any() or (high>size).any():raise ValueError('UV outside source atlas')
                bounds=tuple([*low,*high]);key=','.join(map(str,bounds))
                charts.setdefault(key,dict(key=key,crop=[*low.tolist(),*(high-low).tolist()],size=(high-low).tolist()))
                meshes.append((mesh,charts[key]))
            g['description'].update(texture_width=2048,texture_height=2048)
    rows=list(charts.values());layout(rows)
    for mesh,r in meshes:
        cx,cy,cw,ch=r['crop'];x,y,w,h=r['rect']
        mesh['uvs']=[[(x+(u*size[0]-cx)*w/cw)/2048,
                     1-(y+((1-v)*size[1]-cy)*h/ch)/2048] for u,v in mesh['uvs']]
    lens=resources/'assets/destiny2_gunpack/native'/f'{slug}_lens.json'
    if lens.exists():documents[lens]=remap_lens(read_pack_json(lens),old_geo,documents[geo_path])
    changed=[];before=after=0
    def save(path,payload):
        nonlocal before,after
        rel=path.relative_to(resources);backup=output/'before'/rel;staged=output/'resources'/rel
        if backup.exists():raise ValueError('Backup exists: use a new output')
        backup.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,backup)
        staged.parent.mkdir(parents=True,exist_ok=True)
        if isinstance(payload,Image.Image):payload.save(staged,optimize=True)
        else:write(staged,payload)
        before+=path.stat().st_size;after+=staged.stat().st_size
        changed.append(dict(path=rel.as_posix(),before_sha256=sha(path.read_bytes()),after_sha256=sha(staged.read_bytes())))
    for path in sorted(texture_paths):
        with Image.open(path) as im:
            if im.size!=size:continue
            src=im.convert('RGBA');dest=Image.new('RGBA',(2048,2048))
            for r in rows:
                cx,cy,cw,ch=r['crop'];x,y,w,h=r['rect']
                tile=src.crop((cx,cy,cx+cw,cy+ch))
                if path.stem.endswith(('_n','_s','_r','_m')):
                    resized=Image.merge('RGBA',[c.resize((w,h),Image.Resampling.LANCZOS) for c in tile.split()])
                else:resized=tile.resize((w,h),Image.Resampling.LANCZOS)
                if path.stem.endswith('_s'):
                    # LabPBR metal IDs and the no-emission sentinel are categorical.
                    channels=list(resized.split());nearest=tile.resize((w,h),Image.Resampling.NEAREST).split()
                    channels[1]=nearest[1];channels[3]=nearest[3];resized=Image.merge('RGBA',channels)
                padded=Image.fromarray(np.pad(np.array(resized),((4,4),(4,4),(0,0)),mode='edge'))
                dest.paste(padded,(x-4,y-4))
            save(path,dest)
    for path,doc in documents.items():save(path,doc)
    result=dict(display=str(display_path),status='staged',old_size=size,size=[2048,2048],
        charts=len(rows),before_bytes=before,after_bytes=after,files=changed,
        method='per-mesh used UV bounds, duplicate rectangle sharing, 4px gutters, maxrects',game_visual_acceptance=False)
    write(output/'report.json',result);return result


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--resources',type=Path,required=True)
    p.add_argument('--display',type=Path,required=True);p.add_argument('--output',type=Path,required=True)
    p.add_argument('--install',action='store_true');a=p.parse_args()
    r=repack(a.resources,a.display,a.output)
    if a.install and r['status']=='staged':
        for f in r['files']:
            dst=a.resources/f['path']
            if sha(dst.read_bytes())!=f['before_sha256']:raise ValueError('Target changed during repack')
        for f in r['files']:shutil.copy2(a.output/'resources'/f['path'],a.resources/f['path'])
        r['status']='installed';write(a.output/'report.json',r)
    print({k:v for k,v in r.items() if k!='files'})
