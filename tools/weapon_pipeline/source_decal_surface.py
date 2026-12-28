"""Bake source decal materials, including their actual discard and opacity.

Decal MRT alpha is inverse transmission, not ordinary material coverage. The
original DXBC supplies colour/material values; a separately compiled copy of
its decompiled source adds only a coverage target after the original discard.
No entity plate is substituted for a material-owned image.
"""
import copy
import ctypes as ct
import re
import struct
import sys
from functools import lru_cache
from pathlib import Path

import numpy as np
from PIL import Image

from source_motion import read,sha
from source_gear_forward import linear,srgb,sat
from source_dye_order import ordered as ordered_dyes


PROGRAMS={
 '08e1b93d432ca92b8804d404960339f6b25454d090284c301af0080c24344bad',
 '73f023bf3fe0d1a52f1ca2b50ec7c2819ca5349353f8bbb1568a8e09fb9d397f',
 '7f18fa87497f295beb7390e93450f7cc5db8b80628349b9664ec02b1e0b5f337',
 '9c236f6753911af464ceb3bcd278ace229877dd606b0693970a9d09c4b3bb6c0',
 '636d6cd268ca268bfea712c74be76b025b369eafe86ecc032aa703449a3d6987',
 '0ab20cf3a5fe549846ccf3866c398f1fb802dba9d863e71f46704f0dc97cf373',
 '018dcdec2f5f72bc5ccc1102a9005f84f33e0bf6ab77d031c46f15247e89a32a',
 'ed48a8eb8c62710474b0f65baa1aa7d59c5f00f61ccdcb62b9641b5dc3a71c9f',
 '411cf01c112ba00b3714a8e9e734fdfd09ab880276bd85332c47541dbc9bd0cb',
 'd9e371ddbf3f971f33e3d329dd0f7498baf12ad9bea47307e8d58cd92e80f7fe',
 '0465c10d60186b888f25a80efa14941019216758a7309f40e3c6ea095abd488c',
 '46468e6c928cec3216376a1dc2c3d87fa3eb09271f1cef25d4d035603b063f94',
 'eee04026c15006779abf5ca02c7717732ef386f3ae03353f673d5d2a78137568',
}
SUFFIXES=dict(color='',n='_n',s='_s',r='_r',m='_m',i='_i',emission='_emission')
# These seven typed texture headers were read through Charm IsSrgb, not guessed
# from their appearance or filename. Part bindings can override material slots.
PART_TEXTURE_SRGB={tag:True for tag in ('80C366D2','80C3A18D','80C3AA83','80C3AAA6','80C40752','80C4234F','81087059')}
READS=re.compile(r'\bt(\d+)\s*\.\s*(?:Sample\w*|Load|Gather\w*)\s*\(')


def _used_indices(part):
    lookup={int(v):i for i,v in enumerate(part['vertex_indices'])}
    return sorted({lookup[int(v)] for tri in part['triangles'] for v in tri})


def _palette_domains(record,slots,skeletonids=None):
    from convert import mesh_owners
    from source_dye_materials import vertex_slot
    part=record['part'];lookup={int(v):i for i,v in enumerate(part['vertex_indices'])}
    if skeletonids is None:skeletonids={int(i) for row in part['weights'] for i,w in zip(row['indices'],row['values']) if w}
    owners=mesh_owners(part,set(skeletonids));groups={}
    for tri in part['triangles']:
        local=[lookup[int(v)] for v in tri]
        if len({vertex_slot(part['colour_slots'][i]) for i in local})!=1:
            raise ValueError('A zero-UV decal triangle interpolates different dye slots')
        owner=owners[local[0]] if owners is not None else 'skin'
        groups.setdefault(owner,[]).append(local)
    domains={};topology={}
    for owner,triangles in groups.items():
        used=sorted({i for tri in triangles for i in tri});remap={v:i for i,v in enumerate(used)}
        name=f"mesh_{record['entity'].lower()}_{part['index']}_{owner}"
        domains[name]=[[slots.index(vertex_slot(part['colour_slots'][i]))+.5,.5] for i in used]
        topology[name]=[[[remap[i]]*3 for i in tri] for tri in triangles]
    return domains,topology


def apply_palette_uvs(bone,record,atlas_size,skeletonids):
    """Rebind only existing UV values; keep source topology and UV indices."""
    palette=record.get('_decal_palette')
    if not palette:return False
    domains,topology=_palette_domains(record,palette['slots'],skeletonids)
    name=bone['name']
    if name not in domains:return False
    mesh=bone['poly_mesh'];values=domains[name]
    if len(mesh['positions'])!=len(values) or len(mesh['uvs'])!=len(values) or mesh['polys']!=topology[name]:
        raise ValueError('Decal palette differs from the existing source mesh order: '+name)
    x,y=record['rect'][:2];w,h=atlas_size
    mesh['uvs']=[[(x+u)/w,1-(y+v)/h] for u,v in values]
    return True


def _folder(path):
    path=Path(path)
    return path/'source' if (path/'source/materials').is_dir() else path


def recipe(source,record,*,material_source=None):
    if record['part']['render_stage']!='Decals':return None
    source=Path(source);tag=record['part']['material'];folders=[source]
    if material_source is not None:
        folders=[_folder(p) for p in (material_source if isinstance(material_source,(list,tuple)) else [material_source])]+folders
    for folder in folders:
        binary=folder/'materials'/(tag+'_Pixel.bin');index=folder/'materials/materials.json'
        if not binary.exists() or not index.exists():continue
        pixel=sha(binary.read_bytes())
        if pixel not in PROGRAMS:continue
        if folder.resolve()!=source.resolve():
            a=source/'raw'/(tag+'.bin');b=folder/'raw'/(tag+'.bin')
            if not a.exists() or not b.exists() or a.read_bytes()!=b.read_bytes():
                raise ValueError('Decal donor raw differs from its own source: '+tag)
        materials=read(index);materials=materials if isinstance(materials,list) else [materials]
        material=next((m for m in materials if m['material']==tag),None)
        if material is None:continue
        hlsl=folder/'materials'/(tag+'_Pixel.hlsl')
        if not hlsl.exists():raise FileNotFoundError(hlsl)
        text=hlsl.read_text(encoding='utf-8-sig');stage=material['stages']['Pixel']
        from reticle_material import decode,evaluate,prune_vector_lanes
        vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
        if vm['status']!='decoded':raise ValueError('Decal source TFX is not decoded: '+tag)
        inputs={}
        for item in vm['inputs']:
            if item['kind'] in ('texture','sampler'):continue
            key=item['key'] if item['kind']=='object_channel' else (f"{item['kind']}:{item['key']}" if 'key' in item else f"{item['extern']}:{item['index']}:{item['kind']}")
            inputs[key]=0. if item['kind']=='float' else [0.]*4
        cb=np.asarray(stage['cbuffer'],dtype='f4')
        for i,row in vm['outputs'].items():cb[int(i)]=evaluate(prune_vector_lanes(row['expression']),inputs)
        return dict(kind='source_decal',source_pixel_sha256=pixel,material=tag,source_folder=str(folder),
            pixel_file=str(binary),hlsl_file=str(hlsl),stage=stage,constant_buffer=cb.tolist(),
            reads=sorted(set(map(int,READS.findall(text)))),render_states=material['render_states'],
            source_tfx=vm,snapshot_inputs=inputs,
            adapter='MC factory time/object zero; source decal inverse-transmission converted to straight PNG alpha; source scene normal uses a neutral tangent frame',
            normal_without_source_write='MC neutral tangent normal and rough dielectric surface; underlying deferred target cannot be sampled by an ordinary mesh atlas',
            source_scene_lighting_recovered=False)
    return None


@lru_cache(maxsize=16)
def _coverage_pixel(text):
    from native_d3d_oracle import call,check,P,U,L
    # The three original MRT equations and discard are kept. The fourth target
    # is a coverage sentinel, including valid pure-black/zero-normal decals.
    marker='out float4 o2 : SV_TARGET2'
    if text.count(marker)!=1:raise ValueError('Decal MRT source signature changed')
    text=text.replace(marker,marker+', out float4 decalCoverage : SV_TARGET3',1)
    text=text.replace('return;','decalCoverage=float4(1,1,1,1); return;')
    blob=P();errors=P();dll=ct.WinDLL('d3dcompiler_47.dll');fn=dll.D3DCompile
    fn.argtypes=[P,ct.c_size_t,ct.c_char_p,P,P,ct.c_char_p,ct.c_char_p,U,U,ct.POINTER(P),ct.POINTER(P)];fn.restype=L
    data=text.encode();raw=ct.create_string_buffer(data)
    hr=fn(raw,len(data),None,None,None,b'main',b'ps_5_0',0,0,ct.byref(blob),ct.byref(errors))
    if hr<0:raise RuntimeError(ct.string_at(call(errors,3,P)()).decode())
    value=ct.string_at(call(blob,3,P)(),call(blob,4,ct.c_size_t)());call(blob,2,U)()
    if errors:call(errors,2,U)()
    return value


def native_size(source,record,*,material_source=None):
    """One chart pixel per consumed source texel, using the proven PS UV scale.

    Admitted PSs sample UV0.xy; none reads UV1. Scene t10.Load is
    excluded because it is the explicitly frozen normal-buffer adapter.
    """
    source=Path(source);spec=recipe(source,record,material_source=material_source)
    if spec is None:raise ValueError('Unknown source decal density')
    pixel=spec['source_pixel_sha256'];cb=np.asarray(spec['constant_buffer']);samples=[]
    bound={int(t['slot']):t['tag'] for t in spec['stage'].get('textures',[])}
    bound.update({int(t['slot']):t.get('hash') or t.get('tag') for t in record['part'].get('textures',[])})
    def sample(slot,tag,scale=(1.,1.),coordinate='UV0.xy'):
        with Image.open(source/'textures'/(tag+'.png')) as image:size=np.array(image.size)
        samples.append(dict(slot=slot,tag=tag,texture_size=size.tolist(),uv_scale=list(map(float,scale)),
                            coordinate=coordinate,texels_per_uv=(size*abs(np.asarray(scale))).tolist()))
    for slot,name in ((0,'albedo'),(1,'normal'),(2,'gstack')):
        if slot in spec['reads']:sample(slot,record['entity']+'_'+name)
    if pixel=='08e1b93d432ca92b8804d404960339f6b25454d090284c301af0080c24344bad':
        from source_dye_materials import vertex_slot
        dyes=ordered_dyes(read(source/'dyes.json'))
        used={vertex_slot(record['part']['colour_slots'][i])//2 for i in _used_indices(record['part'])}
        for i in sorted(used):sample(4+i*2,dyes[i]['textures'][0],dyes[i]['fields']['DetailDiffuseTransform'][:2],
            f'UV0.xy * cb7[{i*3}].xy + cb7[{i*3}].zw')
    elif pixel=='7f18fa87497f295beb7390e93450f7cc5db8b80628349b9664ec02b1e0b5f337':
        sample(5,bound[5])
        for index in (3,6):sample(4,bound[4],cb[index,:2],f'UV0.xy * cb0[{index}].xy + cb0[{index}].zw')
    elif pixel in ('018dcdec2f5f72bc5ccc1102a9005f84f33e0bf6ab77d031c46f15247e89a32a',
                    '73f023bf3fe0d1a52f1ca2b50ec7c2819ca5349353f8bbb1568a8e09fb9d397f'):
        sample(4,bound[4])
    elif pixel in ('0ab20cf3a5fe549846ccf3866c398f1fb802dba9d863e71f46704f0dc97cf373',
                   'ed48a8eb8c62710474b0f65baa1aa7d59c5f00f61ccdcb62b9641b5dc3a71c9f'):
        sample(4,bound[4],cb[2,:2],'UV0.xy * cb0[2].xy + cb0[2].zw')
        sample(5,bound[5])
    elif pixel in ('411cf01c112ba00b3714a8e9e734fdfd09ab880276bd85332c47541dbc9bd0cb',
                   'd9e371ddbf3f971f33e3d329dd0f7498baf12ad9bea47307e8d58cd92e80f7fe'):
        sample(10,bound[10],cb[4,:2],'UV0.xy * cb0[4].xy + cb0[4].zw')
    elif pixel in ('46468e6c928cec3216376a1dc2c3d87fa3eb09271f1cef25d4d035603b063f94',
                   'eee04026c15006779abf5ca02c7717732ef386f3ae03353f673d5d2a78137568'):
        # Both original PSs multiply two independent opacity samples. The
        # second variant remaps Gstack first, shifting the cb0 UV rows by one.
        first=4 if pixel.startswith('46468e6c') else 5
        for slot,index in ((10,first),(11,first+3)):
            sample(slot,bound[slot],cb[index,:2],f'UV0.xy * cb0[{index}].xy + cb0[{index}].zw')
        from source_dye_materials import vertex_slot
        dyes=ordered_dyes(read(source/'dyes.json'))
        used={vertex_slot(record['part']['colour_slots'][i])//2 for i in _used_indices(record['part'])}
        for i in sorted(used):sample(4+i*2,dyes[i]['textures'][0],dyes[i]['fields']['DetailDiffuseTransform'][:2],
            f'UV0.xy * cb7[{i*3}].xy + cb7[{i*3}].zw')
    elif pixel in ('636d6cd268ca268bfea712c74be76b025b369eafe86ecc032aa703449a3d6987',
                   '0465c10d60186b888f25a80efa14941019216758a7309f40e3c6ea095abd488c'):
        index=4 if pixel.startswith('636d') else 5
        sample(11,bound[11],cb[index,:2],f'UV0.xy * cb0[{index}].xy + cb0[{index}].zw')
        from source_dye_materials import vertex_slot
        dyes=ordered_dyes(read(source/'dyes.json'))
        used={vertex_slot(record['part']['colour_slots'][i])//2 for i in _used_indices(record['part'])}
        for i in sorted(used):sample(4+i*2,dyes[i]['textures'][0],dyes[i]['fields']['DetailDiffuseTransform'][:2],
            f'UV0.xy * cb7[{i*3}].xy + cb7[{i*3}].zw')
    elif pixel!='9c236f6753911af464ceb3bcd278ace229877dd606b0693970a9d09c4b3bb6c0':
        raise ValueError('Decal source sampling transform is not identified')
    rate=np.max([s['texels_per_uv'] for s in samples],axis=0)
    span=np.asarray(record['crop'][2:],dtype=float)/np.asarray(record['plate_size'])
    size=np.maximum(1,np.ceil(span*rate-1e-8).astype(int)).tolist()
    part=record['part'];uv=np.asarray(part['uv'])[_used_indices(part)];constant=np.ptp(uv,axis=0)<1e-12
    size=[1 if constant[i] else v for i,v in enumerate(size)]
    text=Path(spec['hlsl_file']).read_text(encoding='utf-8-sig')
    if constant.all() and re.search(r'\bcb7\[',text):
        from source_dye_materials import vertex_slot
        slots=sorted({vertex_slot(part['colour_slots'][i]) for i in _used_indices(part)})
        if len(slots)>1:
            record['_decal_palette']=dict(slots=slots,source_uv=uv[0].tolist(),size=[len(slots),1])
            size=[len(slots),1]
    record['_decal_density']=dict(size=size,samples=samples,uv_span=span.tolist(),
        native_uv_bounds=[uv.min(0).tolist(),uv.max(0).tolist()],constant_uv_axes=constant.tolist(),
        max_source_texels_per_uv=rate.tolist(),
        policy='One pixel per largest consumed source mip0 texel rate along UV0 axes; constants/translations do not add spatial frequency',
        original_entity_crop_size=record['crop'][2:],source_scene_normal_not_an_atlas_frequency=True)
    return size


def _neutral_pixel(text,pixel):
    # Extract only material-owned samples. b7 and the three dye detail textures
    # are supplied by the client. The MC destination material index is zero,
    # so the 0465c10d destination-index discard cannot fire.
    if pixel not in PROGRAMS or pixel[:8] not in ('636d6cd2','411cf01c','d9e371dd','0465c10d'):
        raise ValueError('Unsupported dynamic decal program: '+pixel)
    smooth=pixel[:8] in ('636d6cd2','0465c10d')
    wear=pixel[:8] in ('636d6cd2','411cf01c')
    start=2 if smooth else 1
    k=5 if pixel.startswith('0465c10d') else 4
    body=text[:text.index('{',text.index('void main('))+1]+f"""
    float3 albedo=t0.Sample(s{start}_s,v3.xy).xyz;
    float4 g=t2.Sample(s{start+1}_s,v3.xy);
    float noise=t{start+9}.Sample(s{start+2}_s,v3.xy*cb0[{k}].xy+cb0[{k}].zw).x;
    float n=noise*cb0[{k+1}].x+cb0[{k+1}].y;
    float a=saturate(7.96875*g.b);
    """
    if k==5:body+='a=saturate(saturate(cb0[4].y*a+cb0[4].x)*(((1-a)*n)*cb0[7].x+cb0[7].y));'
    elif not wear:body+='a*=saturate(n);'
    body+="""
    o0=float4(albedo,g.g);
    o1=float4(a,saturate(n),g.a>=0.156862751 ? 1 : 0,0);
    o2=0;
    return;
    }"""
    return _coverage_pixel(body),smooth,wear


def export_decal_input(source,record,assets,*,material_source=None):
    """Sparse D2D1: big-endian pixel index, linear RGB, gloss, coverage,
    pre-remap wear and dye mask. No shader selection is read or stored."""
    import zlib
    from source_dye_materials import vertex_slot
    part=record['part']
    slots={vertex_slot(part['colour_slots'][i]) for i in _used_indices(part)}
    if len(slots)!=1 or record.get('_decal_palette'):
        raise ValueError('Separate dynamic decal UV charts by dye slot')
    mrt,smooth,wear,pixel=decal_tiles(source,record,material_source=material_source,neutral=True)
    x,y,w,h=record['rect']
    visible=(mrt[3,...,0]>.5)&(mrt[1,...,0]>0)
    values=np.concatenate([mrt[0][visible],mrt[1][visible,:2]],axis=-1)
    if not np.isfinite(values).all() or (values<0).any() or (values>1).any():
        raise ValueError('Invalid neutral material data')
    data=np.empty(len(values),dtype=[('index','>u4'),('samples','>f4',6),('mask','u1')])
    data['index']=np.flatnonzero(visible)
    data['samples']=values
    data['mask']=mrt[1][visible,2]
    payload=zlib.compress(struct.pack('>4sIII',b'D2D1',w,h,len(data))+data.tobytes(),9)
    name='destiny2_shared:decal_inputs/'+sha(payload)+'.bin'
    dest=Path(assets)/name.replace(':','/')
    dest.parent.mkdir(exist_ok=True,parents=True)
    dest.write_bytes(payload)
    cx,cy,cw,ch=record['crop']
    pw,ph=record['plate_size']
    return dict(resource=name,rect=record['rect'],slot=slots.pop(),smooth=smooth,wear=wear,
        uv=[cx/pw,1-(cy+ch)/ph,cw/pw,ch/ph],source_program=pixel,material=part['material'])


def decal_tiles(source,record,*,native=False,material_source=None,neutral=False):
    source=Path(source);spec=recipe(source,record,material_source=material_source)
    if spec is None:raise ValueError('Missing owned source decal material: '+record['part']['material'])
    if not record.get('_decal_density'):native_size(source,record,material_source=material_source)
    palette=record.get('_decal_palette')
    if palette:
        from source_dye_materials import vertex_slot
        cells=[];proofs=[];used=_used_indices(record['part'])
        for slot in palette['slots']:
            cell=copy.deepcopy(record);cell.pop('_decal_palette',None);cell.pop('_decal_density',None)
            value=next(record['part']['colour_slots'][i] for i in used if vertex_slot(record['part']['colour_slots'][i])==slot)
            for i in used:cell['part']['colour_slots'][i]=value
            cell['rect']=[0,0,1,1]
            cells.append(decal_tiles(source,cell,native=native,material_source=material_source));proofs.append(cell['_decal_surface'])
        output={key:Image.new('RGBA',(len(cells),1)) for key in cells[0]}
        for x,cell in enumerate(cells):
            for key,image in cell.items():output[key].paste(image,(x,0));image.close()
        domains,topology=_palette_domains(record,palette['slots'])
        record['_decal_surface']=copy.deepcopy(proofs[0])
        record['_decal_surface'].update(
            palette_slots=palette['slots'],palette_source_uv=palette['source_uv'],per_bone_uv_domains=domains,
            palette_expected_polys=topology,native_sampler_density=record['_decal_density'],
            covered_pixels=sum(p['covered_pixels'] for p in proofs),
            drawable_pixels=sum(p['drawable_pixels'] for p in proofs),
            source_sampler_native=tuple(record['rect'][2:])==tuple(palette['size']),
            source_pixels_resampled=False,matches_entity_crop_size=record['rect'][2:]==record['crop'][2:])
        return output
    sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'tests'))
    from native_d3d_oracle import Oracle
    from check_native_dye import compile_vs
    from source_dxbc_surface import VERTEX
    from source_dye_materials import vertex_slot
    part=record['part'];rw,rh=record['rect'][2:];cx,cy,cw,ch=record['crop'];pw,ph=record['plate_size']
    text=Path(spec['hlsl_file']).read_text(encoding='utf-8-sig');stage=spec['stage'];reads=set(spec['reads'])
    if neutral:reads.difference_update((4,6,8))
    textures={};evidence=[]
    def texture(slot,tag,display):
        path=source/'textures'/(tag+'.png')
        with Image.open(path) as image:data=np.asarray(image.convert('RGBA'),dtype='f4')/255
        if display:data[...,:3]=linear(data[...,:3])
        textures[slot]=data;evidence.append(dict(slot=slot,tag=tag,srgb=display,sha256=sha(path.read_bytes())))
    for slot,name,display in ((0,'albedo',True),(1,'normal',False),(2,'gstack',False)):
        if slot in reads:texture(slot,record['entity']+'_'+name,display)
    cb7=np.zeros((63,4),'f4')
    if not neutral and re.search(r'register\s*\(b7\)',text):
        dyes=ordered_dyes(read(source/'dyes.json'))
        names=['AlbedoTint','EmissiveTintColorAndIntensityBias','MaterialParams','MaterialAdvancedParams','RoughnessRemap','WornAlbedoTint','WearRemap','WornRoughnessRemap','WornMaterialParameters']
        for i,row in enumerate(dyes):
            for j,key in enumerate(('DetailDiffuseTransform','DetailNormalTransform','SpecAaTransform')):cb7[i*3+j]=row['fields'][key]
            for side,prefix in enumerate(('Primary','Secondary')):
                for j,key in enumerate(names):cb7[9+(i*2+side)*9+j]=row['fields'][prefix+key]
            for j,tag in enumerate(row['textures'][:2]):
                if 4+i*2+j in reads:texture(4+i*2+j,tag,j==0)
    bound={int(t['slot']):dict(tag=t['tag'],srgb=t['srgb']) for t in stage.get('textures',[])}
    for item in part.get('textures',[]):
        tag=item.get('hash') or item.get('tag');slot=int(item['slot'])
        if slot not in reads:continue
        display=PART_TEXTURE_SRGB.get(tag,bound.get(slot,{}).get('srgb') if bound.get(slot,{}).get('tag')==tag else None)
        if display is None:raise ValueError('Decal typed texture colour format missing: '+tag)
        bound[slot]=dict(tag=tag,srgb=display)
    for slot,item in bound.items():
        if slot in reads:texture(slot,item['tag'],item['srgb'])
    # The source's t10.Load is an existing scene normal only in these two PSs;
    # an explicit material t10 image above always takes precedence.
    if 10 in reads and 10 not in textures and 't10.Load' in text:
        textures[10]=np.array([[[.5,.5,1.,0.]]],'f4')
        evidence.append(dict(slot=10,adapter='MC neutral source scene normal and material index zero'))
    if reads-set(textures):raise ValueError('Decal original texture bindings missing: '+str(sorted(reads-set(textures))))
    uv=np.asarray(part['uv']);detail=np.asarray(part.get('uv1',part['uv']));lookup={int(v):i for i,v in enumerate(part['vertex_indices'])}
    clip=np.stack([((uv[:,0]*pw-cx)/cw)*2-1,1-((cy+ch-uv[:,1]*ph)/ch)*2],-1);attributes=[]
    for triangle in part['triangles']:
        ids=[lookup[int(v)] for v in triangle]
        if abs(np.linalg.det(np.vstack([clip[ids].T,np.ones(3)])))<1e-10:continue
        slots=[vertex_slot(part['colour_slots'][i]) for i in ids] if re.search(r'register\s*\(b7\)',text) else [0]*3
        if len(set(slots))!=1:raise ValueError('Source decal dye slot changes inside a triangle')
        coords=[[uv[i,0],1-uv[i,1],*detail[i]] for i in ids]
        attributes.append(coords+[[*clip[i],slots[0],0] for i in ids]+[[1.]*4]*3)
    domain_fallback=not attributes
    if domain_fallback:
        # A visible source triangle can sample one constant UV or a UV line.
        # Its zero UV area is not transparency. Evaluate the same shader on
        # the chart UV domain, fixing constant axes to their original value.
        used=_used_indices(part)
        slots={vertex_slot(part['colour_slots'][i]) for i in used} if re.search(r'\bcb7\[',text) else {0}
        if len(slots)!=1:raise ValueError('Zero-area decal UVs have multiple source dye slots')
        slot=next(iter(slots));active_uv=uv[used];bounds=[active_uv.min(0),active_uv.max(0)];constant=np.ptp(active_uv,axis=0)<1e-12
        corners=[(-1.,-1.),(1.,-1.),(-1.,1.),(1.,1.)]
        coords=[]
        for x,y in corners:
            q=np.array([(cx+(x+1)*.5*cw)/pw,(cy+(y+1)*.5*ch)/ph])
            q[constant]=bounds[0][constant]
            coords.append([q[0],1-q[1],0.,0.])
        for ids in ((0,1,2),(2,1,3)):
            attributes.append([coords[i] for i in ids]+[[*corners[i],slot,0.] for i in ids]+[[1.]*4]*3)
    samplers={}
    for item in stage['samplers']:
        samplers[item['index']+1]=struct.pack('<4IfII6f',item['filter'],item['address_u'],item['address_v'],item['address_w'],
            item['mip_bias'],item['max_anisotropy'],1,*item['border_color'],item['min_lod'],item['max_lod'])
    engine=Oracle()
    try:
        buffers={7:cb7,12:np.zeros((13,4),'f4')}
        if spec['constant_buffer']:buffers[0]=spec['constant_buffer']
        args=(compile_vs(VERTEX),Path(spec['pixel_file']).read_bytes(),np.asarray(attributes,'f4'),{},buffers,{})
        if neutral:
            code,smooth,wear=_neutral_pixel(text,spec['source_pixel_sha256'])
            mrt=engine.draw(args[0],code,*args[2:],size=(rw,rh),scene_textures=textures,scene_samplers=samplers,render_targets=4)
            return mrt,smooth,wear,spec['source_pixel_sha256']
        mrt=engine.draw(*args,size=(rw,rh),scene_textures=textures,scene_samplers=samplers,render_targets=4)
        mask=engine.draw(args[0],_coverage_pixel(text),*args[2:],size=(rw,rh),scene_textures=textures,scene_samplers=samplers,render_targets=4)[3,...,0]>.5
    finally:engine.close()
    if mask.any() and not np.isfinite(mrt[:3][:,mask]).all():raise ValueError('Nonfinite source decal output')
    opacity=np.where(mask,sat(1-mrt[0,...,3]),0);safe=np.maximum(opacity,1e-10)
    colour=np.maximum(mrt[0,...,:3]/safe[...,None],0)
    vector=mrt[1,...,:3]/safe[...,None]-.5;radius=np.linalg.norm(vector,axis=-1)
    has_normal=mask&np.any(mrt[1,...,:3]!=0,axis=-1)
    normal=np.zeros((rh,rw,3));normal[...,2]=1
    normal[has_normal]=vector[has_normal]/np.maximum(radius[has_normal,None],1e-10)
    smooth=np.where(has_normal,sat((radius-.375)*8),0)
    metal=sat(mrt[2,...,0]/safe);alpha=np.uint8(np.floor(opacity*255+.5))
    encode=lambda v:np.uint8(np.floor(sat(v)*255+.5))
    def rgba(rgb,a=alpha):return np.concatenate([encode(rgb),np.broadcast_to(a,(rh,rw))[...,None]],-1)
    output=dict(color=rgba(srgb(colour)),n=rgba(np.concatenate([normal[...,:2]*.5+.5,np.ones((rh,rw,1))],-1),np.full_like(alpha,255)),
        s=rgba(np.stack([smooth,np.where(metal>=.5,1.,10/255),np.zeros_like(smooth)],-1),np.full_like(alpha,255)),
        r=rgba(np.repeat((1-smooth)[...,None],3,-1)),m=rgba(np.repeat(metal[...,None],3,-1)),
        i=rgba(np.stack([np.zeros_like(metal),metal,np.full_like(metal,.5)],-1)),emission=np.zeros((rh,rw,4),np.uint8),
        dye_base=rgba(srgb(colour)))
    record['_decal_surface']=dict(**spec,source_texture_reads=evidence,covered_pixels=int(mask.sum()),
        drawable_pixels=int(np.count_nonzero(alpha)),
        source_pixels_resampled=False,matches_entity_crop_size=(rw,rh)==(cw,ch),
        source_sampler_native=(rw,rh)==tuple(record['_decal_density']['size']),
        native_sampler_density=record.get('_decal_density'),
        actual_sampler_rate=[None if fixed else float(n/span) for n,span,fixed in
            zip((rw,rh),record['_decal_density']['uv_span'],record['_decal_density']['constant_uv_axes'])],
        zero_area_uv_domain_evaluation=domain_fallback,
        colour_alpha_contract='source premultiplied decal RGB / (1-o0.w), PNG alpha=(1-o0.w) and exact original discard',
        native_material_adapter='Decals preserve destination material index in the source blend; ordinary MC mesh atlas uses default index zero, no emission')
    return {key:Image.fromarray(value) for key,value in output.items()}


def replacement_tiles(source,plan,*,material_source=None,native=True):
    result={}
    for chart in plan['charts']:
        if chart['part']['render_stage']!='Decals':continue
        target=copy.deepcopy(chart)
        size=native_size(source,target,material_source=material_source)
        target['rect']=[*chart['rect'][:2],*size]
        tiles=decal_tiles(source,target,material_source=material_source,native=native)
        chart['_decal_surface']=target['_decal_surface'];chart['_decal_density']=target['_decal_density']
        if target.get('_decal_palette'):chart['_decal_palette']=target['_decal_palette']
        chart['surface_kind']='source_decal'
        result[chart['key'].lower()]={suffix:tiles[channel] for channel,suffix in SUFFIXES.items()}
        result[chart['key'].lower()]['_dye_base']=tiles['dye_base']
    return result
