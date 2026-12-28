"""Explicit offline probe of the still-unadmitted native Ticuu flow program."""
import argparse
from pathlib import Path
from source_motion import read,write,sha
from source_lens_runtime import source_uv_transform
import source_simple_optics


def stage(root,output):
    root=Path(root);folder=root/'source/lens_effects/materials';tag='80CF7D29'
    plan=read(root/'converted/material_plan.json');assets=read(root/'converted/source_lens_assets.json')
    geo=read(next((root/'converted/first_person/geo_models').rglob('*.json')))['minecraft:geometry'][0]
    material=next(m for m in read(folder/'materials.json')if m['material']==tag)
    pixel=sha((folder/f'{tag}_Pixel.bin').read_bytes());vertex=sha((folder/f'{tag}_Vertex.bin').read_bytes())
    if not pixel.startswith('c00e77aa'):raise ValueError('Different original probe payload')
    if pixel in source_simple_optics.PROGRAMS:raise ValueError('Probe already became a production compiler')
    source_simple_optics.PROGRAMS[pixel]=(48,29,vertex)
    reference=next(r for r in assets['surfaces']if r['material']==tag);rows=[]
    try:
        for chart in plan['charts']:
            if chart['part']['material']!=tag:continue
            prefix='mesh_'+chart['entity'].lower()+'_'+str(chart['part']['index'])+'_'
            bones=[b['name']for b in geo['bones']if b['name'].startswith(prefix)and b.get('poly_mesh')]
            layer,proof=source_simple_optics.compile_layer(root,chart,material,folder,Path(assets['shared_root']),bones,source_uv_transform(plan,chart),reference,geo)
            proof['probe_only']=True;rows.append(dict(layer=layer,proof=proof))
    finally:del source_simple_optics.PROGRAMS[pixel]
    write(output,rows);print('BOW_FLOW_PROBE',len(rows))


if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--root',required=True);p.add_argument('--out',required=True);a=p.parse_args();stage(a.root,a.out)
