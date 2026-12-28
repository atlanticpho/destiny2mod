"""Thermal PlayerGear consumer: owned static dye data + live original TFX.

Only bytecode-identified programs are admitted. MC supplies heat/overheat/vent;
the native engine getters and global scene exposure are not reconstructed.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import copy, json, sys
from pathlib import Path
import numpy as np
from PIL import Image
from source_motion import read,write,sha
from source_gear_forward import sample,linear,srgb,sat
from source_dye_pixels import shade,gbuffer
from source_dye_materials import normal_decode,texture_slots,vertex_slot
from reticle_material import decode,evaluate,vector,thermal_live as live
from source_lens_runtime import source_uv_transform
from source_art_regions import selected_charts

ROOT=_project_path(Path(__file__)).resolve().parents[2]
ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2_gunpack')
SOURCE=_project_path(Path('E:/A1/weapons/renegades_20261018'))
REPORT=_project_path(ROOT/'build/renegades-thermal-body-20261018')
UNIFORM_TRANSLATION_VS='41bfae4d8b17b5891b1ff7c19212092245dcd8e45aba44a1a2d4cf773eb2571a'
# PS hashes, rather than inventory identities, select the exact emission suffix.
PROGRAMS={
 'c2fba18aff01cfbd5336a9931441f945cdcdf54de50af34dc9d448905437cd29':dict(kind='uniform',normal=19,index=4,hot=16,cold=17,overheat=18,threshold=6),
 '5892af6066d739c64c040fe2bbb407679a99c68bba103a62f0483aa60456b77c':dict(kind='uniform',normal=18,index=3,hot=15,cold=16,overheat=17,threshold=5),
 'f9f50b69a2e178cf49a0ef1df520ee6a16c4c3bf071df28de78c868eedac3606':dict(kind='noise',normal=21,index=3,color=19,uv=16,decode=18,gain=20,scene=15),
 'dde96812d7e73eb251eeab4f01e849bbcace0920ecc891f3ae79f6ca1f40a089':dict(kind='noise',normal=23,index=3,color=21,uv=18,decode=20,gain=22,scene=17),
 '5f0c846498924fc487f5d1b11fd4a3a136b129fd3454d42844c5ed59719c04c4':dict(kind='uniform',normal=17,index=2,hot=14,cold=15,overheat=16,threshold=4),
 'fdb7cee14d71425e6abfaba36f16efc24424cfe37d97ef89f62039c1bcdfb5cc':dict(kind='uniform',normal=21,index=6,hot=18,cold=19,overheat=20,threshold=8),
 '314a575c39f2060e5277cf43620c4cda05b6fca37db8b025dfa570c443425eed':dict(kind='noise',normal=25,index=7,color=23,uv=20,decode=22,gain=24,scene=19,metal_affine=6),
 '133194eaf1a08d542abc449db45d28525c789cedf074e7d6762f48a54bba49aa':dict(kind='noise',normal=21,index=5,color=20,uv=17,decode=19,metal_affine=4),
 '89037c4b9f325461ca1b9f02701ff476e5d022c50ac51b359da5b72aba6bf5a9':dict(kind='noise',normal=19,index=3,color=18,uv=15,decode=17,metal_affine=2),
 '24e4524008bde54a9313027e1581fdbdda818afb85796e255f0d2ab22ffaa867':dict(kind='color',normal=18,index=3,color=17,gain=16,scene=15,metal_affine=2),
 '4c81362a8ab8602f42c52ea2b23e74ef2fc00a8329a1eb7ebece9a20230185d7':dict(kind='color',normal=17,index=2,color=14,gain=15,mask_affine=16,vertex_dye=True),
 # Sullen's independent blade program adds a source visibility/scene suffix.
 # Its ordinary factory surface is checked against the original PS separately;
 # the unnamed charge producer is explicitly frozen, not inferred from heat.
 'dfc83a020ce67e00f68155f77d1f9f738c87cfeae0365abe8d40a18ef5bb95d4':dict(kind='color',normal=21,index=3,color=20,gain=19,scene=18,metal_affine=2,visible_cb=4,fixed_inputs={'69967547':[0.]*4}),
 '14e12ed6ac0a3182b21273df3045095b3f243182693b342595fea9361c20672a':dict(kind='noise',normal=21,index=3,color=19,uv=16,decode=18,gain=20,scene=15,metal_affine=2,vertex_dye=True),
}

def constants(stage,recipe):
    cb=np.asarray([vector(x) for x in stage['cbuffer']]);vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    def expression(index):return live(vm['outputs'].get(str(index),{}).get('expression',dict(op='constant',value=cb[index].tolist())),recipe.get('fixed_inputs'))
    c=[[0.]*4 for _ in range(51)];t={}
    if recipe['kind']=='uniform':
        t={'0':expression(recipe['cold']),'1':expression(recipe['hot']),'2':expression(recipe['overheat'])}
        c[6][0]=cb[recipe['threshold'],0]
    elif recipe['kind']=='noise':
        t={str(i):expression(recipe[k]) for i,k in [(0,'color'),(3,'uv'),(5,'decode'),(6,'gain'),(10,'scene')] if k in recipe}
        for i,k in [(6,'gain'),(10,'scene')]:
            if k not in recipe:c[i]=[1.]*4
        t['4']=expression(recipe['uv']+1);c[11][0]=1
    else:
        def scalar(index):return dict(op='swizzle',components=[0]*4,arg=expression(index))
        e=expression(recipe['color'])
        for k in ('gain','scene'):
            if k in recipe:e=dict(op='multiply',args=[e,scalar(recipe[k])])
        if 'mask_affine' in recipe:
            affine=cb[recipe['mask_affine']]
            if not np.array_equal(affine,np.array([0.,.5,0.,0.])):
                raise ValueError('Original half-mask thermal suffix changed')
            # The authenticated Vikala PS has zero emission-mask offset, so
            # its half-mask gain folds exactly into colour before raw.a.
            e=dict(op='multiply',args=[e,dict(op='constant',value=[float(affine[1])]*4)])
        t={'0':e,'1':e};c[6][0]=1
    return c,t,vm

def encode(v,display=False):return np.uint8(np.floor(sat(srgb(v) if display else v)*255+.5))

def build(weapon, *, asset_root=None, source_root=None, report_root=None, include_materials=None):
    assets=_project_path(Path(asset_root)) if asset_root else ASSETS
    root=_project_path(Path(source_root)) if source_root else SOURCE/str(weapon)
    report_root=_project_path(Path(report_root)) if report_root else REPORT
    slug='weapon_'+str(weapon);report=[];installed=[]
    def recorded(path):return str(path.relative_to(ROOT)) if path.is_relative_to(ROOT) else str(path)
    plan=read(_project_path(root/'converted/material_plan.json'));rig=read(_project_path(root/'converted/rig.json'))
    geo=read(assets/'geo_models/gun'/(slug+'_geo.json'))['minecraft:geometry'][0]
    materials={m['material']:m for m in read(_project_path(root/'source/materials/materials.json'))}
    dyes=sorted(read(_project_path(root/'source/dyes.json')),key=lambda r:r['channel']);cache={}
    folder=assets/'textures/gun/thermal'/slug;folder.mkdir(parents=True,exist_ok=True)
    def image(name,display=False):
        key=(name,display)
        if key not in cache:
            a=_project_path(np.asarray(Image.open(root/'source/textures'/(name+'.png')).convert('RGBA'),float)/255)
            if display:a[...,:3]=linear(a[...,:3])
            cache[key]=a
        return cache[key]
    def save(name,value):
        path=folder/(name.lower()+'_'+entity.lower()+'_'+str(part['index'])+'.png');Image.fromarray(value).save(path);path.rename(path.with_name(path.name.lower()));installed.append(recorded(path))
        return dict(texture='destiny2_gunpack:'+path.relative_to(assets/'textures').with_suffix('').as_posix())
    lenspath=assets/'native'/(slug+'_lens.json');lens=read(lenspath) if lenspath.exists() else dict(schema=1,layers=[])
    lens['layers']=[l for l in lens['layers'] if l.get('gear_variant')!=87 or (include_materials is not None and l['material'] not in include_materials)]
    thermal_parts=[];partproof=[]
    suffixes={'color':'','normal':'_n','specular':'_s','emission':'_emission','material':'_i','rough':'_r','metal':'_m'}
    atlases={k:np.array(Image.open(assets/'textures/gun/uv'/(slug+s+'.png')).convert('RGBA')) for k,s in suffixes.items()}
    for chart in selected_charts(root,plan['charts']):
        part=chart['part'];tag=part['material'];m=materials[tag];entity=chart['entity']
        if include_materials is not None and tag not in include_materials:continue
        prefix=f"mesh_{entity.lower()}_{part['index']}_"
        bones=[b for b in geo['bones'] if b['name'].startswith(prefix) and b.get('poly_mesh')]
        if not bones:continue
        vs=(_project_path(root/'source/materials'/f'{tag}_Vertex.hlsl')).read_text()
        if 'r0.xyz = cb0[0].xyz + r0.xyz;' in vs:
            if sha((_project_path(root/'source/materials'/f'{tag}_Vertex.bin')).read_bytes())!=UNIFORM_TRANSLATION_VS:raise ValueError('Unverified uniform translation VS identity')
            stage=m['stages']['Vertex'];vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
            if set(vm['outputs'])=={'0'} and {i.get('key') for i in vm['inputs']}=={'391A377D'}:
                e=vm['outputs']['0']['expression'];a=np.asarray(evaluate(e,{'391A377D':[0.]*4}))[:3];b=np.asarray(evaluate(e,{'391A377D':[1.]*4}))[:3]
                if np.max(abs(a))>1e-8:raise ValueError('Nonzero cold displacement')
                scale=rig['units_per_metre'];delta=[b[1]*scale,-b[2]*scale,-b[0]*scale]
                for bone in bones:thermal_parts.append(dict(bone=bone['name'],translation=delta))
                partproof.append(dict(material=tag,vertex_sha256=sha((_project_path(root/'source/materials'/f'{tag}_Vertex.bin')).read_bytes()),expression=e,source_metres=b.tolist()))
        if part['render_stage']!='GenerateGbuffer':continue
        digest=sha((_project_path(root/'source/materials'/f'{tag}_Pixel.bin')).read_bytes());recipe=PROGRAMS.get(digest)
        if recipe is None:continue
        stage=m['stages']['Pixel'];cb=np.asarray([vector(v) for v in stage['cbuffer']]);hlsl=(_project_path(root/'source/materials'/f'{tag}_Pixel.hlsl')).read_text()
        if not np.allclose(normal_decode(hlsl,cb),cb[recipe['normal'],:2]):raise ValueError('Normal decoder identity')
        c,t,vm=constants(stage,recipe)
        rx,ry,rw,rh=chart['rect'];cx,cy,cw,ch=chart['crop'];pw,ph=chart['plate_size']
        raw=np.zeros((rh,rw,4));normal=np.zeros_like(raw);props=np.zeros_like(raw);covered=np.zeros((rh,rw),bool)
        ids={v:i for i,v in enumerate(part['vertex_indices'])};uv0=np.asarray(part['uv']);uv1=np.asarray(part['uv1'])
        atlas=np.stack([(uv0[:,0]*pw-cx)*rw/cw,(cy+ch-uv0[:,1]*ph)*rh/ch],axis=-1)
        dmap_path=_project_path(root/'source/textures'/(entity+'_dyemap.png'))
        if not recipe.get('vertex_dye') and not dmap_path.exists():raise FileNotFoundError(dmap_path)
        for tri in part['triangles']:
            ii=[ids[v] for v in tri];xy=atlas[ii];matrix=np.vstack([xy.T,np.ones(3)])
            if abs(np.linalg.det(matrix))<1e-9:continue
            x0,y0=np.maximum([0,0],np.floor(xy.min(0)).astype(int));x1,y1=np.minimum([rw,rh],np.ceil(xy.max(0)).astype(int))
            if x1<=x0 or y1<=y0:continue
            yy,xx=np.mgrid[y0:y1,x0:x1];w=np.einsum('ij,jhw->hwi',np.linalg.inv(matrix),np.array([xx+.5,yy+.5,np.ones_like(xx)]))
            inside=w.min(-1)>=-1e-6
            if not inside.any():continue
            uv=w@uv0[ii];uv[...,1]=1-uv[...,1];detailuv=w@uv1[ii]
            if recipe.get('vertex_dye'):
                corner_slots=[vertex_slot(part['colour_slots'][i]) for i in ii]
                if len(set(corner_slots))!=1:raise ValueError('Varying source categorical vertex dye')
                slots=np.full(inside.shape,corner_slots[0])
            else:slots=texture_slots(sample(image(entity+'_dyemap'),uv)*255)
            gs=sample(image(entity+'_gstack'),uv);albedo=sample(image(entity+'_albedo',True),uv);n=sample(image(entity+'_normal'),uv)
            region=np.s_[y0:y1,x0:x1]
            for slot in np.unique(slots[inside]):
                row=dyes[slot//2];f=row['fields'];pre='Primary' if slot%2==0 else 'Secondary';details=[]
                for index,key in enumerate(('DetailDiffuseTransform','DetailNormalTransform')):
                    transform=np.asarray(f[key]);coord=detailuv*transform[:2]+transform[2:]
                    if part.get('uv1_provenance',{}).get('convention')!='native_d3d':coord[...,1]=1-coord[...,1]
                    details.append(sample(image(row['textures'][index],index==0),coord,True))
                result=shade(albedo,gs,n,*details,f,pre,cb[recipe['normal'],:2],None)
                selected=inside&(slots==slot);active=gs[...,3]>=40/255
                if 'metal_affine' in recipe:
                    affine=cb[recipe['metal_affine']];result['metal']=np.where(active,result['metal'],sat(sat(gs[...,3]*7.96875)*affine[0]+affine[1]))
                index=np.where(active,f[pre+'MaterialAdvancedParams'][0],cb[recipe['index'],0]);gate=np.where(active,sat(f[pre+'MaterialParams'][3]),result['metal'])
                code=np.where(gate<=.0500000007,(index+128.5)/256,0)
                raw[region][...,:3][selected]=result['raw_color'][selected];raw[region][...,3][selected]=sat((gs[...,2]-.156862751)*1.18604648)[selected]
                normal[region][selected]=np.concatenate([result['normal'],gs[...,0,None],result['smoothness'][...,None]],axis=-1)[selected]
                props[region][selected]=np.stack([result['metal'],code,np.zeros_like(code),np.ones_like(code)],axis=-1)[selected]
            covered[region]|=inside
        # Fill uncovered chart texels for bilinear edges, without changing mesh coverage.
        valid=covered.copy()
        for _ in range(8):
            old=valid.copy()
            for dy,dx in ((0,1),(0,-1),(1,0),(-1,0)):
                neighbor=np.roll(old,(dy,dx),(0,1))
                if dy>0:neighbor[:dy]=False
                if dy<0:neighbor[dy:]=False
                if dx>0:neighbor[:,:dx]=False
                if dx<0:neighbor[:,dx:]=False
                take=~valid&neighbor
                for a in (raw,normal,props):a[take]=np.roll(a.copy(),(dy,dx),(0,1))[take]
                valid|=take
        scale=max(1.,float(raw[...,:3].max()));packed=encode(raw);packed[...,:3]=encode(raw[...,:3]/scale,True)
        refs=[save(tag+'_raw',packed),save(tag+'_normal',encode(normal)),save(tag+'_material',encode(props))]
        if recipe['kind']=='noise':
            noise=next(x['hash'] for x in part['textures'] if x['slot']==10);refs.append(save(tag+'_noise',encode(image(noise))))
        else:refs.append(refs[0])
        uv=source_uv_transform(plan,chart)
        c[7]=[scale,0,0,0];c[8]=[plan['width']/rw,-plan['height']/rh,-rx/rw,(plan['height']-ry)/rh];c[9]=uv
        from convert import split_tiled_uv,rigid_bones
        from source_vertex_deform import map_mesh
        original=read(_project_path(root/'source/models'/f'{entity}.json'));original=original if isinstance(original,list) else [original]
        original=next(p for p in original if p['index']==part['index'])
        stream=split_tiled_uv(dict(original,colours=original['tangents']),rigid_bones(original,{b['index'] for b in rig['source']}))
        tangents={b['name']:[[v[1],-v[2],-v[0],v[3]] for v in map_mesh(stream,b,rig['units_per_metre'],uv)['colours']] for b in bones}
        layer=dict(program='d2_lens_gear_pattern_v1',gear_variant=87,material=tag,bones=[b['name'] for b in bones],atlas_rect=chart['rect'],uv_transform=[1,1,0,0],cbuffer=c,time_constants=t,dynamic_constants={},ads_gain=[1.]*1001,
                   mask=refs[0],normal=refs[1],gstack=refs[2],faces=[],tangent=[1,0,0,1],tangents=tangents,source_opaque=True,held_world=True,body_views=True,
                   pattern_textures=refs,pattern_srgb=[True,False,False,False],pattern_wraps=[[False,False]]*3+[[True,True]],pattern_lods=[[0.,0.,0.,0.]]*4)
        lens['layers'].append(layer)
        # Cold fallback derives from raw source material, never from the old red bake.
        inputs={'MC_RENEGADES_HEAT':[0.]*4,'MC_RENEGADES_OVERHEATED':[0.]*4,'MC_RENEGADES_VENTING':[0.]*4,'1:0:float':0.,'1:1:float':0.}
        ec=np.asarray(evaluate(t['0'],inputs))[:3] if recipe['kind']!='noise' else np.zeros(3)
        color,emissioncode,emission=gbuffer(raw[...,:3],raw[...,3,None]*ec,normal[...,2]);region=np.s_[ry:ry+rh,rx:rx+rw]
        atlases['color'][region][...,:3]=encode(color,True);atlases['normal'][region][...,:3]=encode(normal[...,:3]);atlases['specular'][region][...,0]=encode(normal[...,3]);atlases['specular'][region][...,3]=255
        # Match the factory LabPBR metal/dielectric rule when replacing its material.
        atlases['specular'][region][...,1]=np.where(props[...,0]>=.5,255,10)
        atlases['emission'][region]=0;atlases['material'][region]=encode(np.stack([props[...,1],props[...,0],emissioncode,np.ones_like(emissioncode)],axis=-1))
        atlases['rough'][region][...,:3]=encode(np.repeat((1-normal[...,3])[...,None],3,-1));atlases['metal'][region][...,:3]=encode(np.repeat(props[...,0,None],3,-1))
        g=plan.get('gutter',4)
        for a in atlases.values():a[ry-g:ry+rh+g,rx-g:rx+rw+g]=np.pad(a[region],((g,g),(g,g),(0,0)),mode='edge')
        report.append(dict(material=tag,pixel_sha256=digest,recipe=recipe,rect=chart['rect'],covered_pixels=int(covered.sum()),thermal_mask_pixels=int(np.count_nonzero(covered&(raw[...,3]>.01))),tfx=vm,source_expression=t))
    if report:
        write(lenspath,lens);installed.append(recorded(lenspath))
        for key,s in suffixes.items():
            path=assets/'textures/gun/uv'/(slug+s+'.png');Image.fromarray(atlases[key]).save(path);installed.append(recorded(path))
    if thermal_parts:
        path=assets/'native'/(slug+'_thermal_parts.json');write(path,dict(schema=1,parts=thermal_parts,source=partproof,adapter='MC entry/active/exit fraction; source 391A377D engine producer unresolved'));installed.append(recorded(path))
    result=dict(weapon=str(weapon),materials=report,motion=partproof,files=installed,boundaries=['MC heat, overheat and vent inputs replace native engine getters','Original source static dye/detail preintegrated at atlas resolution; source categorical dyemap derivative edges omitted','Original level-zero noise retained; source mips and scene exposure are not yet reproduced','MC lighting, opening phase timing; actual source displacement retained','Iris thermal material pass not validated'])
    write(report_root/(slug+'.json'),result);print(weapon,'materials',len(report),'moving',len(thermal_parts),flush=True);return result

if __name__=='__main__':
    results=[build(w) for w in (sys.argv[1:] or ['71057630'])];write(REPORT/'installed-resources.json',[dict(path=p,sha256=sha((_project_path(ROOT/p)).read_bytes())) for r in results for p in r['files']])
