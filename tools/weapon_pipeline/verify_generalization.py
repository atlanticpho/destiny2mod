"""Check a real converted material/animation artifact against its basic export."""
import argparse
import json
from pathlib import Path
import numpy as np
from PIL import Image


def read(path):return json.loads(path.read_text(encoding='utf-8-sig'))


def verify(root,baseline,slug):
    out=root/'converted';geo_path=Path('geo_models/gun')/f'{slug}_geo.json'
    geo=read(out/geo_path)['minecraft:geometry'][0]
    old=read(baseline/'converted'/geo_path)['minecraft:geometry'][0]
    meshes={b['name']:b['poly_mesh'] for b in geo['bones'] if 'poly_mesh' in b}
    before={b['name']:b['poly_mesh'] for b in old['bones'] if 'poly_mesh' in b}
    assert meshes.keys()==before.keys(),'Mesh parts changed'
    for name,mesh in meshes.items():
        for key in ('positions','normals','polys'):
            assert mesh[key]==before[name][key],f'{name}: changed {key}'
    plan=read(out/'material_plan.json');charts={r['key'].lower():r for r in plan['charts']}
    rects=[r['rect'] for r in charts.values()]
    for i,(x,y,w,h) in enumerate(rects):
        assert 0<=x<x+w<=plan['width'] and 0<=y<y+h<=plan['height']
        for xx,yy,ww,hh in rects[:i]:assert x+w<=xx or xx+ww<=x or y+h<=yy or yy+hh<=y,'Overlapping material charts'
    for name,mesh in meshes.items():
        chart=charts[name[5:].rsplit('_',1)[0]];x,y,w,h=chart['rect']
        uv=np.array(mesh['uvs']);pixel=np.c_[uv[:,0]*plan['width'],(1-uv[:,1])*plan['height']]
        assert np.all(pixel.min(axis=0)>=[x-1e-4,y-1e-4]) and np.all(pixel.max(axis=0)<=[x+w+1e-4,y+h+1e-4]),name+' leaves own chart'
    directory=out/'textures/gun/uv'
    color=np.array(Image.open(directory/f'{slug}.png'));n=np.array(Image.open(directory/f'{slug}_n.png'));s=np.array(Image.open(directory/f'{slug}_s.png'))
    mask=color[...,3]>127;xy=np.median(n[...,:2][mask],axis=0)
    assert np.all((xy>=105)&(xy<=150)),f'Unexpected normal centre (possible gamma error): {xy}'
    assert len(np.unique(s[...,0][mask]))>16,'Roughness became constant'
    assert {10,255}<=set(np.unique(s[...,1][mask])),'Metal/dielectric distinction missing'
    result=dict(meshes=len(meshes),triangles=sum(len(m['polys']) for m in meshes.values()),charts=len(charts),normal_xy_median=xy.tolist(),
                roughness_levels=len(np.unique(s[...,0][mask])),geometry_unchanged=True,material_charts_valid=True)
    native=out/'animations'/f'{slug}_native.animation.json'
    if native.exists():
        animations=read(native)['animations'];provenance=read(native.with_suffix('.provenance.json'))
        bb=read(out/f'{slug}_native.bbmodel')
        assert set(animations)=={a['name'] for a in bb['animations']},'BB lost native clips'
        assert {'lefthand_pos','righthand_pos'}<={b['name'] for b in geo['bones'] if b.get('cubes')},'Missing arm preview cubes'
        max_error=max(c['runtime_roundtrip_error'] for c in provenance['clips']);assert max_error<1e-5
        result.update(native_clips=len(animations),max_pose_roundtrip_error=max_error,bb_arms=True,
                      quarantined=provenance['quarantined_clips'])
    (out/'generalization_validation.json').write_text(json.dumps(result,indent=2),encoding='utf-8')
    print(json.dumps(result,ensure_ascii=False))
    return result


if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('root',type=Path);p.add_argument('baseline',type=Path);p.add_argument('--weapon',required=True)
    a=p.parse_args();verify(a.root,a.baseline,a.weapon)
