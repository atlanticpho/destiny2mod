"""Check migrated resources against the preserved pre-migration geometry.

This proves pixel density, UV placement and cache consistency, not game visuals.
"""
import argparse,copy,json,hashlib
from pathlib import Path
from PIL import Image

def read(path):return json.loads(path.read_text(encoding='utf8'))
def digest(path):
    with path.open('rb') as stream:return hashlib.file_digest(stream,'sha256').hexdigest()

def audit(stage,source,resources):
    receipt=read(stage/'receipt.json');slug=receipt['weapon'];owner=source/slug.removeprefix('weapon_')
    old=read(stage/'before_plan.json');new=read(stage/'converted/material_plan.json')
    assert new['texel_density']=='source_crop_1_to_1' and not receipt['source_pixels_resampled']
    assert digest(stage/'converted/material_plan.json')==digest(owner/'converted/material_plan.json')
    before={c['key'].lower():c for c in old['charts']};after={c['key'].lower():c for c in new['charts']}
    assert set(before)==set(after)
    for c in after.values():assert c['crop'][2:]==c['rect'][2:],c['key']
    target=resources/'assets/destiny2_gunpack/geo_models/gun'/(slug+'_geo.json')
    prior=read(stage/'before_geo.json');current=read(target);points=0;maximum=0.
    assert len(prior['minecraft:geometry'])==len(current['minecraft:geometry'])
    for a,b in zip(prior['minecraft:geometry'],current['minecraft:geometry']):
        assert len(a['bones'])==len(b['bones'])
        for aa,bb in zip(a['bones'],b['bones']):
            original,updated=copy.deepcopy(aa),copy.deepcopy(bb)
            if 'poly_mesh' in original:
                uv0=original['poly_mesh'].pop('uvs');uv1=updated['poly_mesh'].pop('uvs')
                assert len(uv0)==len(uv1)
                key=original['name'][5:].rsplit('_',1)[0];ca,cb=before[key],after[key]
                def source_uv(uv,plan,chart):
                    x,y,w,h=chart['rect'];cx,cy,cw,ch=chart['crop'];pw,ph=chart['plate_size']
                    return ((cx+(uv[0]*plan['width']-x)*cw/w)/pw,
                            (cy+ch-((1-uv[1])*plan['height']-y)*ch/h)/ph)
                for u,v in zip(uv0,uv1):
                    x,y=source_uv(u,old,ca),source_uv(v,new,cb)
                    maximum=max(maximum,abs(x[0]-y[0]),abs(x[1]-y[1]));points+=1
            assert original==updated,original['name']
    assert maximum<1e-12,maximum
    pngs=0
    for row in receipt['changes']:
        path=Path(row['path']);assert digest(path)==row['sha256'],str(path)
        if path.parent==resources/'assets/destiny2_gunpack/textures/gun/uv' and path.suffix=='.png':
            with Image.open(path) as image:assert image.size==(new['width'],new['height']),str(path)
            pngs+=1
    migration=read(stage/'cache_migration.json')
    for row in migration['changes']:assert digest(Path(row['path']))==row['sha256'],row['path']
    manifest=read(resources/'assets/destiny2_gunpack/textures/gun/uv'/(slug+'.dye.json'))
    assert manifest['texel_density']=='source_crop_1_to_1'
    return dict(weapon=slug,atlas=[new['width'],new['height']],charts=len(after),uv_points=points,
        max_source_uv_error=maximum,unchanged_non_uv_geometry=True,exact_source_crop_density=True,
        resource_files=len(receipt['changes']),atlas_images=pngs,cache_files=len(migration['changes']),
        source_pixels_resampled=False,client_visual_acceptance=False)

if __name__=='__main__':
    p=argparse.ArgumentParser();p.add_argument('stages',type=Path);p.add_argument('source',type=Path);p.add_argument('resources',type=Path);p.add_argument('output',type=Path);a=p.parse_args()
    rows=[audit(s.parent.resolve(),a.source.resolve(),a.resources.resolve()) for s in sorted(a.stages.glob('*/cache_migration.json'))]
    a.output.write_text(json.dumps(rows,indent=2)+'\n',encoding='utf8')
    print(json.dumps(dict(weapons=len(rows),uv_points=sum(r['uv_points'] for r in rows),max_uv_error=max(r['max_source_uv_error'] for r in rows)),indent=2))
