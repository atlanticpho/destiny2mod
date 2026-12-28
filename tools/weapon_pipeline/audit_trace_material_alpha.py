"""Audit Effigy's actual installed geometry/material ownership and alpha.

This excludes an opaque-body alpha routing fault. It does not establish the
appearance of unrecovered native exposure, lighting or conditional emitters.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import numpy as np
from PIL import Image
from source_motion import read,write,sha
from reticle_material import decode
ROOT=_project_path(Path(__file__)).resolve().parents[2]

def main():
    run=_project_path(Path('E:/A1/weapons/workbench/1363238943/runs/latest_20261007_1363238943'))
    lens_path=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/native/weapon_1363238943_lens.json');lens=read(lens_path)
    folder=run/'source/lens_effects/materials';materials={m['material']:m for m in read(folder/'materials.json')}
    geo_path=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/geo_models/gun/weapon_1363238943_geo.json');geo=read(geo_path)['minecraft:geometry'][0]
    plan=read(run/'converted/material_plan.json');charts={f'mesh_{c["entity"].lower()}_{c["part"]["index"]}':c for c in plan['charts']}
    atlas_path=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack/textures/gun/uv/weapon_1363238943.png');atlas=np.asarray(Image.open(atlas_path).convert('RGBA'));height,width,_=atlas.shape
    layers=[];owned={bone for l in lens['layers'] for bone in l['bones']}
    for layer in lens['layers']:
        mat=materials[layer['material']];ps=mat['stages']['Pixel'];vm=decode(dict(ps,tfx_bytecode=ps['bytecode']))
        assert ps['cbuffer'][3][0]==layer['cbuffer'][3][0]==0
        assert '3' not in vm['outputs'] and all('3' not in layer.get(k,{}) for k in ('dynamic_constants','time_constants','object_constants'))
        hlsl=(folder/f'{layer["material"]}_Pixel.hlsl').read_text();assert 'r0.x = saturate(cb0[3].x);' in hlsl and 'o0.w = r0.w * r0.x;' in hlsl
        blend=mat['render_states']['blend']['BlendDesc'][0];assert blend['SourceBlend']==2 and blend['DestinationBlend']==6
        parts=[]
        for name in layer['bones']:
            bone=next(b for b in geo['bones'] if b['name']==name);chart=next(c for prefix,c in charts.items() if name.startswith(prefix+'_'))
            assert chart['part']['material']==layer['material'] and chart['part']['render_stage']=='Transparents'
            parts.append(dict(bone=name,entity=chart['entity'],part=chart['part']['index'],source_stage=chart['part']['render_stage'],vertices=len(bone['poly_mesh']['positions'])))
        layers.append(dict(material=layer['material'],variant=layer['gear_variant'],source_alpha_equation='coverage*saturate(cb0[3].x)',source_cb3=ps['cbuffer'][3],source_tfx_writes_cb3=False,installed_cb3=layer['cbuffer'][3],output_alpha=0,blend=blend,source_ps_sha256=sha((folder/f'{layer["material"]}_Pixel.bin').read_bytes()),parts=parts))
    body=[];weights=np.array([[1/3,1/3,1/3],[.6,.2,.2],[.2,.6,.2],[.2,.2,.6],[.45,.45,.1]])
    for bone in geo['bones']:
        name=bone['name'];mesh=bone.get('poly_mesh')
        if not mesh:continue
        chart=next((c for prefix,c in charts.items() if name.startswith(prefix+'_')),None)
        if not chart or chart['part']['render_stage']!='GenerateGbuffer':continue
        assert name not in owned
        uv=np.asarray(mesh['uvs']);positions=np.asarray(mesh['positions']);alpha=[];areas=[]
        for triangle in mesh['polys']:
            if len(triangle)!=3:continue
            pts=positions[[c[0] for c in triangle]];area=np.linalg.norm(np.cross(pts[1]-pts[0],pts[2]-pts[0]))*.5
            if area<1e-12:continue
            q=weights@uv[[c[2] for c in triangle]];x=np.clip((q[:,0]*width).astype(int),0,width-1);y=np.clip(((1-q[:,1])*height).astype(int),0,height-1)
            alpha.extend(atlas[y,x,3].tolist());areas.extend([area/len(weights)]*len(weights))
        a=np.asarray(alpha);w=np.asarray(areas)
        body.append(dict(bone=name,source_material=chart['part']['material'],source_stage='GenerateGbuffer',native_lens_owns=False,samples=len(a),area_weighted_alpha255_fraction=float(w[a==255].sum()/w.sum()),area_weighted_cutout_fraction=float(w[a<25.5].sum()/w.sum())))
    result=dict(scope=__doc__,lens_sha256=sha(lens_path.read_bytes()),geometry_sha256=sha(geo_path.read_bytes()),base_atlas_sha256=sha(atlas_path.read_bytes()),transparent_layers=layers,opaque_body=body,
        body_runtime='NativeGearRenderer selects NO_TRANSPARENCY; d2_gear_surface only discards alpha<0.1. Remaining body fragments cannot reveal the destination via alpha blending.',
        forward_runtime='NativeLensRenderer uses ONE/ONE_MINUS_SRC_ALPHA and preserves source cb3=0, so destination RGB retains blend weight 1; these layers do not make the opaque body translucent via alpha.',
        finding='No alpha-routing evidence explains a transparent whole body. Gray/white body remains a source-colour/lighting/display comparison question; no arbitrary alpha/exposure change was made.')
    write(_project_path(ROOT/'build/weapon-visual-repair-20261008/beam/effigy-material-alpha-audit.json'),result);print(result['finding']);print([(x['bone'],round(x['area_weighted_alpha255_fraction'],6),round(x['area_weighted_cutout_fraction'],6)) for x in body])

if __name__=='__main__':main()
