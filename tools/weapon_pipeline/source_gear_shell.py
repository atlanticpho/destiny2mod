"""Original PlayerGear shell programs, including their separate undyed branch.

Dispatch is by DXBC identity, never by inventory ID. Static source MRT inputs are
baked; the second, view-dependent colour producer remains a runtime operation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
from pathlib import Path
import copy
import numpy as np
from PIL import Image
from source_motion import read, write, sha
from source_gear_forward import sample, linear, srgb, sat
from source_dye_pixels import shade as common_shade, gbuffer
from source_partial_gear_color import PROGRAMS as COLOR_PROGRAMS

PROGRAMS = {
    **COLOR_PROGRAMS,
    '7fcdb763b78734afbdaffe2f43bf2000fab5e1be78eaa2c0dbc929083af76ea6':
        dict(family='dye_emissive', base_decode=16, emission_index=15),
    '8fc21c7b3fa2d0d230d85c73b7cbf4c01dd1eb740421688d16da95d8200c6abd':
        dict(family='dye_emissive', base_decode=18, emission_index=15, extra_uv=16, extra_decode=17, extra_uv_scalar=True),
    'a3d34a9a9041e8de1909f9c333d3d4bec3e51ceecfd4c28f77fcae06f686ecd4':
        dict(family='pattern_factory_snapshot', base_decode=38, snapshot_zero_gain=37,
             requires_extra_normal=False,
             evidence=dict(materials=['80CFA001','80CFA006'],
                 source_hlsl='E:/A1/weapons/workbench/2213848862/runs/004d4a040e9d/source/materials/80CFA001_Pixel.hlsl',
                 scope='Exported factory cbuffer snapshot; original pattern/view TFX is retained, not executed by the static atlas')),
}


def requires_extra_normal(recipe):
    return recipe.get('requires_extra_normal',
                      recipe.get('family')!='dye_emissive' or 'extra_decode' in recipe)


def _factory_snapshot_cb(cb,recipe):
    cb=np.asarray(cb,dtype=float)
    if cb.shape!=(39,4) or not np.all(np.isfinite(cb)):
        raise ValueError('Pattern factory snapshot requires the original 39 float4 rows')
    if cb[recipe['snapshot_zero_gain'],0]!=0:
        raise ValueError('Nonzero pattern factory gain requires its original pattern/view calculation')
    return cb


def factory_snapshot(stage,recipe):
    """Keep the exact source material/TFX beside the explicitly frozen bake."""
    if recipe.get('family')!='pattern_factory_snapshot':return None
    cb=_factory_snapshot_cb(stage['cbuffer'],recipe)
    return dict(kind='exported_material_cbuffer',gain_cb_slot=recipe['snapshot_zero_gain'],
                gain=float(cb[recipe['snapshot_zero_gain'],0]),
                folded_terms='t10/t11 pattern and view colour contribute only through cb0[37].x = 0',
                source_pixel_stage=copy.deepcopy(stage),live_source_tfx_preserved=True,
                live_source_tfx_executed=False)


def pattern_factory_snapshot(albedo,gs,normal,detail,dn,fields,prefix,cb,recipe):
    """Exact cold o0/o2 branch of A3D34, with its zero source pattern gain.

    The additional t10/t11/view calculation feeds only r5.xyz = cb0[37].x *
    pattern.  At the exported zero gain it changes neither base colour nor
    normal, smoothness, metalness, or material index.  A nonzero snapshot must
    retain that separate calculation rather than silently becoming common dye.
    """
    cb=_factory_snapshot_cb(cb,recipe)
    result=common_shade(albedo,gs,normal,detail,dn,fields,prefix,
                        cb[recipe['base_decode'],:2],None)
    active=gs[...,3]>=40/255
    params=np.asarray(fields[prefix+'MaterialParams'])
    index=np.where(active,fields[prefix+'MaterialAdvancedParams'][0],cb[2,0])
    gate=np.where(active,sat(params[3]),result['metal'])
    result['index']=np.where(gate<=.0500000007,(index+128.5)/256,-1)
    xy=result['normal']*2-1
    result['normal_xyz']=np.concatenate([xy,np.sqrt(np.maximum(0,1-np.sum(xy*xy,axis=-1)))[...,None]],axis=-1)
    return result


def extra_coordinates(uv, cb, recipe):
    transform=cb[recipe.get('extra_uv',17 if 'view_color_index' in recipe else 16)]
    # The source program explicitly swizzles .xx, rather than using .xy/zw.
    return uv*transform[0] if recipe.get('extra_uv_scalar') else uv*transform[:2]+transform[2:]


def dye_emissive(albedo, gs, normal, detail, dn, extra, fields, prefix, cb, recipe):
    """Original common dye branch plus its separate native undyed metal/normal.

    The t10 normal is blended into undyed pixels only. Emission still uses the
    original dye tint, wear mask, active threshold and material CB gain.
    """
    result=common_shade(albedo,gs,normal,detail,dn,fields,prefix,cb[recipe['base_decode'],:2],
        dict(kind='dye',dynamic=False,gain=cb[recipe['emission_index'],0],mask_power=1))
    active=gs[...,3]>=40/255
    result['metal']=np.where(active,result['metal'],sat(gs[...,3]*cb[2,0]+cb[2,1]))
    if 'extra_decode' in recipe:
        decode=cb[recipe['extra_decode']];base=cb[recipe['base_decode']]
        xy=normal[...,:2]*base[0]+base[1]+extra[...,:2]*decode[0]+decode[1]
        n=np.concatenate([xy,np.sqrt(np.maximum(0,1-np.sum(xy*xy,axis=-1)))[...,None]],axis=-1)
        n/=np.maximum(np.linalg.norm(n,axis=-1,keepdims=True),1e-12)
        result['normal']=np.where(active[...,None],result['normal'],n[...,:2]*.5+.5)
    result['normal_xyz']=np.concatenate([result['normal']*2-1,np.sqrt(np.maximum(0,1-np.sum((result['normal']*2-1)**2,axis=-1)))[...,None]],axis=-1)
    p=np.asarray(fields[prefix+'MaterialParams'])
    index=np.where(active,fields[prefix+'MaterialAdvancedParams'][0],cb[3,0])
    gate=np.where(active,sat(p[3]),result['metal'])
    result['index']=np.where(gate<=.0500000007,(index+128.5)/256,-1)
    return result


def view_fields(cb):
    return [list(cb[5][:2])+[float(cb[6][0]), 0.],
            list(cb[9][:2])+[float(cb[10][0]), 0.],
            list(np.asarray(cb[7])+np.asarray(cb[11])), list(cb[8]), list(cb[12]), list(cb[13])]


def view_color(base, facing2, fields):
    p=np.asarray(fields)
    a=np.minimum(1, sat(facing2*p[0,0]+p[0,1])**p[0,2])
    b=np.minimum(1, sat(facing2*p[1,0]+p[1,1])**p[1,2])
    effect=p[5,:3]*(p[2,:3]+p[3,:3]*a[...,None]+p[4,:3]*b[...,None])
    combined=base*(1-sat(np.max(base+effect,axis=-1)-1))[...,None]+effect
    return combined/np.maximum(1,np.max(combined,axis=-1))[...,None]


def material(albedo, gs, normal, detail, detail_normal, extra_normal, fields, prefix, cb, recipe):
    """Unlit source MRT data. TBN/view/scene operations are performed by consumers."""
    cb=np.asarray(cb)
    if recipe.get('family')=='pattern_factory_snapshot':
        return pattern_factory_snapshot(albedo,gs,normal,detail,detail_normal,fields,prefix,cb,recipe)
    if recipe.get('family')=='dye_emissive':
        return dye_emissive(albedo,gs,normal,detail,detail_normal,extra_normal,fields,prefix,cb,recipe)
    base_decode=cb[22 if 'view_color_index' in recipe else 20,:2]
    adjusted=gs.copy()
    if 'view_color_index' in recipe:adjusted[...,1]=gs[...,1]*cb[3,1]+cb[3,0]
    result=common_shade(albedo,adjusted,normal,detail,detail_normal,fields,prefix,base_decode,None)
    active=gs[...,3]>=40/255
    gate=sat(gs[...,recipe['gate_channel']]*recipe['gate_scale'])
    if 'gate_remap' in recipe:gate=gate*cb[recipe['gate_remap'],1]+cb[recipe['gate_remap'],0]
    coefficient=cb[recipe['low_tint']]+(cb[recipe['high_tint']]-cb[recipe['low_tint']])*gate[...,None]
    # Use the original unnormalised colour; emission/view normalization is later.
    result['raw_color']=np.where(active[...,None],result['raw_color'],albedo[...,:3]*coefficient[...,:3])
    smooth=np.where(active,result['smoothness'],adjusted[...,1]*coefficient[...,3])
    result['smoothness']=smooth
    result['metal']=np.where(active,result['metal'],gs[...,3]*cb[2,0]+cb[2,1])
    decode=cb[18 if 'view_color_index' in recipe else 17]
    extra_xy=extra_normal[...,:2]*decode[0]+decode[1]
    xy=normal[...,:2]*base_decode[0]+base_decode[1]+extra_xy
    n=np.concatenate([xy,np.sqrt(np.maximum(0,1-np.sum(xy*xy,axis=-1)))[...,None]],axis=-1)
    n/=np.maximum(np.linalg.norm(n,axis=-1,keepdims=True),1e-12)
    result['normal']=np.where(active[...,None],result['normal'],n[...,:2]*.5+.5)
    result['normal_xyz']=np.concatenate([result['normal']*2-1,np.sqrt(np.maximum(0,1-np.sum((result['normal']*2-1)**2,axis=-1)))[...,None]],axis=-1)
    result['raw_emission']=cb[recipe['emission_index'],:3]*sat((gs[...,2]-.156862751)*1.18604648)[...,None]
    result['color'],result['o2y'],result['emission']=gbuffer(result['raw_color'],result['raw_emission'],gs[...,0])
    p=np.asarray(fields[prefix+'MaterialParams'])
    index=np.where(active,fields[prefix+'MaterialAdvancedParams'][0],cb[4 if 'view_color_index' in recipe else 3,0])
    index_gate=np.where(active,sat(p[3]),result['metal'])
    result['index']=np.where(index_gate<=.0500000007,(index+128.5)/256,-1)
    return result


def build(root, slug, destination=None):
    root=_project_path(Path(root));destination=_project_path(Path(destination)) if destination else _project_path(root/'converted/first_person/textures/gun/uv')
    plan=read(_project_path(root/'converted/material_plan.json'))
    from source_art_regions import selected_charts
    charts=selected_charts(root,plan['charts']);owned=[]
    for chart in charts:
        path=_project_path(root/'source/materials'/(chart['part']['material']+'_Pixel.bin'))
        digest=sha(path.read_bytes()) if path.exists() else ''
        if chart['part']['render_stage']=='GenerateGbuffer' and digest in PROGRAMS:owned.append((chart,digest,PROGRAMS[digest]))
    if not owned:return dict(schema=1,status='not_required',charts=[])
    materials={m['material']:m for m in read(_project_path(root/'source/materials/materials.json'))}
    dyes=sorted(read(_project_path(root/'source/dyes.json')),key=lambda r:r['channel'])
    if [r['channel'] for r in dyes]!=['Weapon1','Weapon2','Weapon3']:raise ValueError('Incomplete original dye channels')
    cache={}
    def image(name,display=False):
        key=(name,display)
        if key not in cache:
            value=_project_path(np.asarray(Image.open(root/'source/textures'/(name+'.png')).convert('RGBA'),float)/255)
            if display:value[...,:3]=linear(value[...,:3])
            cache[key]=value
        return cache[key]
    suffixes={'color':'','normal':'_n','specular':'_s','emission':'_emission','material':'_i','roughness':'_r','metal':'_m'}
    output={k:np.array(Image.open(destination/(slug+s+'.png')).convert('RGBA')) for k,s in suffixes.items()}
    before={k:v.copy() for k,v in output.items()};viewmask=np.zeros_like(output['color']);rows=[];programs=[]
    emission_programs=[];raw_atlas=np.zeros((*output['color'].shape[:2],4),dtype=np.float32);emission_bindings={}
    def encode(v,display=False):return np.uint8(np.floor(sat(srgb(v) if display else v)*255+.5))
    for chart,digest,recipe in owned:
        part=chart['part'];rx,ry,rw,rh=chart['rect'];cx,cy,cw,ch=chart['crop'];pw,ph=chart['plate_size']
        cb=np.asarray(materials[part['material']]['stages']['Pixel']['cbuffer'])
        needs_extra=requires_extra_normal(recipe)
        tex=None;extra=None
        if needs_extra:
            textures=[t for t in part['textures'] if t['slot']==10]
            if len(textures)!=1:raise ValueError('Original shell t10 must be explicitly bound')
            tex=textures[0]['hash'];extra=image(tex)
        viewid=0
        if 'view_color_index' in recipe:
            if cb[15,0]!=0:raise ValueError('Nonzero source auxiliary view emission requires an independent scene-emission consumer')
            fields=view_fields(cb);candidate=dict(source_program=digest,fields=fields)
            if candidate not in programs:programs.append(candidate)
            viewid=programs.index(candidate)+1
        from source_shell_emission import compile_emission
        if part['material'] not in emission_bindings:
            emission_bindings[part['material']]=(None,'Explicit exported factory snapshot; original pattern/view TFX retained') if recipe.get('family')=='pattern_factory_snapshot' else compile_emission(root,materials[part['material']]['stages']['Pixel'],recipe)
        emission,emission_gap=emission_bindings[part['material']]
        emissionid=0
        if emission:
            candidate=dict(source_program=digest,**emission)
            if candidate not in emission_programs:emission_programs.append(candidate)
            emissionid=emission_programs.index(candidate)+1
        ids={v:i for i,v in enumerate(part['vertex_indices'])};uv0=np.asarray(part['uv']);uv1=np.asarray(part['uv1'])
        atlas=np.stack([rx+(uv0[:,0]*pw-cx)*rw/cw,ry+(cy+ch-uv0[:,1]*ph)*rh/ch],axis=-1)
        covered=np.zeros((rh,rw),bool)
        for triangle in part['triangles']:
            ii=[ids[v] for v in triangle];t=atlas[ii];matrix=np.vstack([t.T,np.ones(3)])
            if abs(np.linalg.det(matrix))<1e-9:continue
            x0,y0=np.maximum([rx,ry],np.floor(t.min(0)).astype(int));x1,y1=np.minimum([rx+rw,ry+rh],np.ceil(t.max(0)).astype(int))
            if x1<=x0 or y1<=y0:continue
            yy,xx=np.mgrid[y0:y1,x0:x1];weights=np.einsum('ij,jhw->hwi',np.linalg.inv(matrix),np.array([xx+.5,yy+.5,np.ones_like(xx)]))
            inside=weights.min(-1)>=-1e-6
            if not inside.any():continue
            from source_dye_materials import vertex_slot
            slots=[vertex_slot(part['colour_slots'][i]) for i in ii]
            if len(set(slots))!=1:raise ValueError('Varying source shell dye slot')
            slot=slots[0];row=dyes[slot//2];f=row['fields'];pre='Primary' if slot%2==0 else 'Secondary'
            uv=weights@uv0[ii];uv[...,1]=1-uv[...,1];detailuv=weights@uv1[ii];details=[]
            for index,key in enumerate(('DetailDiffuseTransform','DetailNormalTransform')):
                transform=np.asarray(f[key]);coord=detailuv*transform[:2]+transform[2:]
                if part.get('uv1_provenance',{}).get('convention')!='native_d3d':coord[...,1]=1-coord[...,1]
                details.append(sample(image(row['textures'][index],index==0),coord,True))
            extra_sample=None
            if needs_extra:
                extra_uv=extra_coordinates(uv,cb,recipe)
                extra_sample=sample(extra,extra_uv,True)
            gs=sample(image(chart['entity']+'_gstack'),uv)
            result=material(sample(image(chart['entity']+'_albedo',True),uv),gs,sample(image(chart['entity']+'_normal'),uv),*details,extra_sample,f,pre,cb,recipe)
            region=np.s_[y0:y1,x0:x1];alpha=output['color'][region][...,3]
            output['color'][region][...,:3][inside]=encode(result['color'],True)[inside]
            output['normal'][region][...,:2][inside]=encode(result['normal'])[inside]
            output['normal'][region][...,2][inside]=encode(gs[...,0])[inside]
            output['specular'][region][...,0][inside]=encode(result['smoothness'])[inside]
            output['specular'][region][...,1][inside]=np.where(result['metal']>=.5,255,10)[inside]
            glow=encode(result['emission'],True);radiance=np.max(result['emission'],axis=-1)
            output['specular'][region][...,3][inside]=np.where(radiance>0,np.maximum(1,np.floor(sat(radiance)*254+.5)),255).astype('uint8')[inside]
            output['emission'][region][...,:3][inside]=glow[inside]
            output['emission'][region][...,3][inside]=np.where(glow.max(-1)>0,alpha,0)[inside]
            packed=np.stack([sat(result['index']),sat(result['metal']),result['o2y'],np.ones_like(result['metal'])],axis=-1)
            output['material'][region][inside]=encode(packed)[inside]
            for key,value in [('roughness',1-sat(result['smoothness'])),('metal',result['metal'])]:
                output[key][region][...,:3][inside]=np.repeat(encode(value)[...,None],3,axis=-1)[inside]
            viewmask[region][inside]=[viewid,emissionid,0,255]
            if emissionid:
                raw_atlas[region][...,:3][inside]=result['raw_color'][inside]
                raw_atlas[region][...,3][inside]=sat((gs[...,2]-.156862751)*1.18604648)[inside]
            covered[y0-ry:y1-ry,x0-rx:x1-rx]|=inside
        all_outputs={**output,'view':viewmask,'raw':raw_atlas};valid=covered.copy()
        for _ in range(plan.get('gutter',4)):
            old=valid.copy()
            for dy,dx in ((0,1),(0,-1),(1,0),(-1,0)):
                neighbor=np.roll(old,(dy,dx),(0,1))
                if dy>0:neighbor[:dy]=False
                if dy<0:neighbor[dy:]=False
                if dx>0:neighbor[:,:dx]=False
                if dx<0:neighbor[:,dx:]=False
                take=~valid&neighbor
                for value in all_outputs.values():
                    tile=value[ry:ry+rh,rx:rx+rw];tile[take]=np.roll(tile.copy(),(dy,dx),(0,1))[take]
                valid|=take
        g=plan.get('gutter',4)
        for value in all_outputs.values():value[ry-g:ry+rh+g,rx-g:rx+rw+g]=np.pad(value[ry:ry+rh,rx:rx+rw],((g,g),(g,g),(0,0)),mode='edge')
        remaining=(['Exported source cbuffer factory snapshot; original pattern/view TFX preserved but not executed']
                   if recipe.get('family')=='pattern_factory_snapshot' else
                   ['Original scene auxiliary emission inputs; original dye emission and CB gain baked']
                   if recipe.get('family')=='dye_emissive' else
                   ['Original scene auxiliary emission and unrelated object/global PBR inputs remain unbound'] if emissionid else
                   ['Original object/global-channel emission inputs; exported zero-emission state retained: '+str(emission_gap)])
        rows.append(dict(material=part['material'],program_sha256=digest,rect=chart['rect'],covered_pixels=int(covered.sum()),
                         factory_snapshot=factory_snapshot(materials[part['material']]['stages']['Pixel'],recipe),
                         normal_binding=dict(slot=10,texture=tex,sha256=sha((_project_path(root/'source/textures'/(tex+'.png'))).read_bytes())) if tex else None,
                         view_program=viewid,emission_program=emissionid,
                         emission_nonzero_covered_pixels=int(np.count_nonzero(covered&(raw_atlas[ry:ry+rh,rx:rx+rw,3]>0))) if emissionid else 0,
                         remaining=remaining))
    if len(programs)>8:raise ValueError('Native view-colour program capacity exceeded')
    if len(emission_programs)>8:raise ValueError('Native shell-emission program capacity exceeded')
    # Gutter dilation fills sampled material channels, never source coverage.
    output['color'][...,3]=before['color'][...,3]
    for key,suffix in suffixes.items():Image.fromarray(output[key]).save(destination/(slug+suffix+'.png'),optimize=True)
    manifest=None
    if programs or emission_programs:
        # Sampler10 also owns legacy E outside the proven shell coverage.
        # Preserve that fallback when a partially converted atlas shares it.
        raw_output=output['emission'].copy()
        for i,program in enumerate(emission_programs,1):
            selected=viewmask[...,1]==i
            if not selected.any():raise ValueError('Empty source shell-emission coverage')
            raw=raw_atlas[selected]
            if np.any(~np.isfinite(raw)) or np.any(raw[:,:3]<0):raise ValueError('Invalid original raw shell colour')
            scale=max(1.,float(raw[:,:3].max()))
            program['raw_color_scale']=scale
            encoded=encode(raw[:,:3]/scale,True)
            raw_output[...,:3][selected]=encoded
            program['raw_color_quantization_max_abs_error']=float(np.max(abs(linear(encoded.astype(float)/255)*scale-raw[:,:3])))
            weight=np.floor(sat(raw[:,3])*65535+.5).astype('uint16')
            program['emission_weight_quantization_max_abs_error']=float(np.max(abs(weight.astype(float)/65535-raw[:,3])))
            viewmask[...,2][selected]=(weight>>8).astype('uint8')
            raw_output[...,3][selected]=(weight&255).astype('uint8')
        Image.fromarray(viewmask).save(destination/(slug+'_view.png'),optimize=True)
        manifest=dict(schema='destiny_native_gear_view_v1',mask='destiny2_gunpack:textures/gun/uv/'+slug+'_view.png',programs=programs)
        if emission_programs:
            Image.fromarray(raw_output).save(destination/(slug+'_shell_raw.png'),optimize=True)
            manifest.update(schema='destiny_native_gear_view_v2',
                            raw_color='destiny2_gunpack:textures/gun/uv/'+slug+'_shell_raw.png',
                            emission_programs=emission_programs,
                            encoding='mask G=program, B=weight high; raw A=weight low; original raw linear RGB / program scale stored sRGB; uncovered raw texels retain legacy emission')
        else:(destination/(slug+'_shell_raw.png')).unlink(missing_ok=True)
        write(destination/(slug+'.view.json'),manifest)
    else:
        for suffix in ('_view.png','.view.json','_shell_raw.png'):(destination/(slug+suffix)).unlink(missing_ok=True)
    report=dict(schema=1,status='source_shell_material',charts=rows,view_manifest=manifest,
                changed_pixels={k:int(np.any(output[k]!=before[k],axis=-1).sum()) for k in output},
                alpha_unchanged=bool(np.array_equal(output['color'][...,3],before['color'][...,3])),
                scope='Original factory base RGB, additional normal, smoothness, metallic, material index, AO and MRT emission encoding; independent view colour and proven shell emission TFX consumed live; unbound scene/PBR inputs remain explicit')
    write(_project_path(root/'converted/source_gear_shell.json'),report)
    return report
