"""Restore an installed legacy mesh's atlas from its paired original atlas.

Only UVs and texture extents are edited. Intersecting source rectangles share
one crop, so overlapping parts do not duplicate the same source pixels.
"""
import argparse,copy,json,shutil
from pathlib import Path
import numpy as np
from PIL import Image
from atlas_budget import native_layout
from source_motion import read,write,sha


def canonical(doc):
    result=copy.deepcopy(doc)
    for geo in result['minecraft:geometry']:
        for key in ('texture_width','texture_height'):geo['description'].pop(key,None)
        for bone in geo['bones']:
            if 'poly_mesh' in bone:bone['poly_mesh'].pop('uvs',None)
    return result


def restore(source,resources,slug,work):
    source=Path(source).resolve();resources=Path(resources).resolve();work=Path(work).resolve()
    work.mkdir(parents=True,exist_ok=False)
    assets=resources/'assets/destiny2_gunpack';relative=Path('geo_models/gun')/(slug+'_geo.json')
    target=assets/relative;original=read(target);reference=read(source/'converted'/relative)
    current=original['minecraft:geometry'][0];ref=reference['minecraft:geometry'][0]
    oldsize=np.array([ref['description']['texture_width'],ref['description']['texture_height']])
    refs={b['name']:b for b in ref['bones'] if 'poly_mesh' in b};charts=[];names={}
    for bone in current['bones']:
        if 'poly_mesh' not in bone:continue
        mesh=bone['poly_mesh'];uv=np.array(refs[bone['name']]['poly_mesh']['uvs']);installed=np.array(mesh['uvs'])
        if uv.shape!=installed.shape:raise ValueError('Paired UV topology changed: '+bone['name'])
        for axis in range(2):
            design=np.c_[uv[:,axis],np.ones(len(uv))]
            if np.max(abs(design@np.linalg.lstsq(design,installed[:,axis],rcond=None)[0]-installed[:,axis]))>1e-8:
                raise ValueError('Installed UV is not the paired source mapping: '+bone['name'])
        pixels=uv*oldsize*[1,-1]+[0,oldsize[1]]
        low=np.floor(pixels.min(0)+1e-5).astype(int);high=np.maximum(low+1,np.ceil(pixels.max(0)-1e-5).astype(int))
        charts.append(dict(key=bone['name'],bounds=[*low.tolist(),*high.tolist()],bones=[bone['name']]))
    # Share the union of every intersecting source crop; no resampling occurs.
    merged=True
    while merged:
        merged=False
        for i,a in enumerate(charts):
            for j in range(i+1,len(charts)):
                b=charts[j];x,y,X,Y=a['bounds'];u,v,U,V=b['bounds']
                if x<U and u<X and y<V and v<Y:
                    a['bounds']=[min(x,u),min(y,v),max(X,U),max(Y,V)];a['bones']+=b['bones']
                    charts.pop(j);merged=True;break
            if merged:break
    for chart in charts:
        x,y,X,Y=chart['bounds'];chart.update(crop=[x,y,X-x,Y-y],size=[X-x,Y-y])
        for name in chart['bones']:names[name]=chart
    size=native_layout(charts)
    def remap(doc,projectile=False):
        result=copy.deepcopy(doc)
        for geo in result['minecraft:geometry']:
            geo['description'].update(texture_width=size[0],texture_height=size[1])
            for bone in geo['bones']:
                if 'poly_mesh' not in bone:continue
                name='mesh_80d06802_0_2' if projectile else bone['name']
                uv=refs[name]['poly_mesh']['uvs'];chart=names[name]
                if len(bone['poly_mesh']['uvs'])!=len(uv):raise ValueError('Projectile UV topology differs')
                x,y,w,h=chart['rect'];cx,cy,cw,ch=chart['crop']
                bone['poly_mesh']['uvs']=[[(x+u*oldsize[0]-cx)/size[0],1-(y+(1-v)*oldsize[1]-cy)/size[1]] for u,v in uv]
        if canonical(result)!=canonical(doc):raise ValueError('Non-UV model data changed')
        return result
    staged=work/'resources';changes=[]
    def save(path,data):
        rel=path.relative_to(assets);out=staged/rel;out.parent.mkdir(parents=True,exist_ok=True)
        backup=work/'before'/rel;backup.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(path,backup)
        if isinstance(data,Image.Image):data.save(out,optimize=True)
        else:write(out,data)
        changes.append(dict(path=str(path),staged=str(out),before=sha(path.read_bytes()),sha256=sha(out.read_bytes())))
    uvdir=assets/'textures/gun/uv'
    for suffix in ('','_n','_s','_r','_m','_emission'):
        path=uvdir/(slug+suffix+'.png');src=source/'converted/textures/gun/uv'/path.name
        with Image.open(src) as image:
            if image.size!=tuple(oldsize):raise ValueError('Legacy source channel extent differs')
            raw=image.convert('RGBA');out=Image.new('RGBA',size)
            for chart in charts:
                x,y,w,h=chart['rect'];cx,cy,cw,ch=chart['crop'];tile=raw.crop((cx,cy,cx+cw,cy+ch))
                if tile.size!=(w,h):raise ValueError('Source crop was resized')
                out.paste(Image.fromarray(np.pad(np.array(tile),((4,4),(4,4),(0,0)),mode='edge')),(x-4,y-4))
            save(path,out);out.close();raw.close()
    save(target,remap(original))
    projectile=assets/'models/bedrock'/(slug+'_grenade.json')
    if projectile.exists():save(projectile,remap(read(projectile),True))
    for item in changes:
        if sha(Path(item['path']).read_bytes())!=item['before']:raise ValueError('Concurrent edit: '+item['path'])
    for item in changes:shutil.copy2(item['staged'],item['path'])
    report=dict(schema=1,slug=slug,status='installed',source=str(source),source_atlas=oldsize.tolist(),atlas=size,
                source_crop_1_to_1=True,overlap_shared_charts=charts,changes=changes,
                models_and_animations_preserved=True,game_visual_acceptance=False)
    write(work/'receipt.json',report);print(json.dumps(dict(slug=slug,status=report['status'],atlas=size,charts=len(charts),files=len(changes))))
    return report


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('source');p.add_argument('resources');p.add_argument('slug');p.add_argument('work')
    a=p.parse_args();restore(a.source,a.resources,a.slug,a.work)
