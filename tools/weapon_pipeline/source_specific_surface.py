"""Owned static snapshots of source UV materials, independent of Gear plates.

The snapshots keep source TFX and expose their existing MC idle/time adapter.
They do not claim that a fixed atlas reproduces every live state or view.
"""
import copy
from pathlib import Path
import numpy as np
from PIL import Image
from source_motion import read,sha
from source_gear_forward import sample,linear,srgb,sat
from source_dye_pixels import shade as common_shade,gbuffer
from reticle_material import decode,evaluate

COOLDOWN_PIXEL='eaf66116260d4baf95aa9e242392cb0dcd51b38ce1c941d0dd923a3510795fb4'
GEAR_PIXELS={
    'f118480f04429790658cd14c7c66b206ec5894fe34d699d693c4c1d8f01ea381':0,
    '6e3850696051235b168ece2ba1500db462fe33c1dc323f7ee8b156ddaeff5d2b':2,
}
COMMON_PIXELS={
    '1a6cd063ff8e655747c831c2fb4f9e71cee372fb7db3a55b7ed5dfdedf0c3486':dict(rows=18,normal=17,emission=16,index=4),
    '04ba56673c6b0e0413e7e1f6d001e4cd84b33ea2bf3e97775b3924c616e3a981':dict(rows=17,normal=16,emission=15,index=3,smooth_remap=2),
    '32948d5130f81b9a1e6d2137e8b9cefd3d14730af1d79fb09899cc0882f30c63':dict(rows=23,normal=22,emission=21,index=9,smooth_remap=8),
    '0d8e25cde65841f724238876b0c29f0168cb65b317bf98756ce25842dcd4ff56':dict(rows=18,normal=17,emission=14,index=2,detail_affine=[15,16]),
}
PROGRAMS=frozenset(GEAR_PIXELS)|frozenset(COMMON_PIXELS)|{COOLDOWN_PIXEL}


def recipe(source,record):
    source=Path(source);tag=record['part']['material'];binary=source/'materials'/(tag+'_Pixel.bin')
    pixel=sha(binary.read_bytes()) if binary.exists() else ''
    if pixel not in PROGRAMS:return None
    material=next(m for m in read(source/'materials/materials.json') if m['material']==tag)
    stage=material['stages']['Pixel'];cb=np.asarray(stage['cbuffer'],dtype=float)
    common=COMMON_PIXELS.get(pixel);rows=common['rows'] if common else 38-GEAR_PIXELS.get(pixel,0)
    if stage['buffer_slot']!=0 or cb.shape!=(rows,4) or not np.isfinite(cb).all():
        raise ValueError(f'{tag}: owned UV surface constant layout differs')
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    if vm['status']!='decoded':raise ValueError(f'{tag}: source UV material TFX is not decoded')
    if pixel==COOLDOWN_PIXEL:
        inputs={'1:0:float':0.,'1BB3068B':[0.]*4};selected=(2,5,7);slots=(4,)
        snapshot=dict(policy='existing_MC_idle_cooldown_and_time_origin',inputs=inputs,
                      producer='source_divinity_cooldown.compile_layer idle initialization',
                      source_live_object_getters_recovered=False)
    elif pixel in GEAR_PIXELS:
        shift=GEAR_PIXELS[pixel];inputs={'1:0:float':0.};selected=tuple(i-shift for i in (21,25,27));slots=(10,11,12)
        snapshot=dict(policy='source_material_time_origin_and_front_facing_view',inputs=inputs,
                      view_dot_normal_squared=1.,source_scene_terms_baked=False,
                      source_view_dependence_recovered=False)
    else:
        selected=();slots=();snapshot=dict(policy='source_static_material_before_scene_lighting',source_scene_terms_baked=False)
        consumed=[common[k] for k in ('normal','emission','index')]+([common['smooth_remap']] if 'smooth_remap' in common else [])+common.get('detail_affine',[])
        if any(str(i) in vm['outputs'] for i in consumed):raise ValueError(f'{tag}: owned static material input is overwritten by TFX')
    for index in selected:
        if str(index) not in vm['outputs']:raise ValueError(f'{tag}: source material TFX row {index} missing')
        cb[index]=evaluate(vm['outputs'][str(index)]['expression'],inputs)
    textures=[]
    for slot in slots:
        bound=[t for t in stage['textures'] if t['slot']==slot]
        if len(bound)!=1 or bound[0]['dimension']!='D2':raise ValueError(f'{tag}: original texture slot {slot} missing')
        texture=bound[0];path=source/'textures'/(texture['tag']+'.png')
        if not path.exists():raise ValueError(f'{tag}: original texture image missing: {path}')
        textures.append(dict(slot=slot,tag=texture['tag'],file=str(path),srgb=bool(texture['srgb']),sha256=sha(path.read_bytes())))
    # s1 for the cooldown program, s2 for the gear's t10/t11/t12. The TFX
    # binding names use the source s-register minus one in captured metadata.
    sampler_index=0 if pixel==COOLDOWN_PIXEL else 1
    samplers=[s for s in stage['samplers'] if s['index']==sampler_index]
    if slots and (len(samplers)!=1 or any(samplers[0][k]!=v for k,v in [('filter',21),('address_u',1),('address_v',1)])):
        raise ValueError(f'{tag}: owned linear-repeat image sampler differs')
    plate_reads=([dict(channel=k,file=str(source/'textures'/(record['entity']+'_'+k+'.png')),
                       srgb=k=='albedo') for k in ('albedo','normal','gstack')]
                 if pixel!=COOLDOWN_PIXEL else [])
    return dict(kind='source_specific_snapshot',source_pixel_sha256=pixel,constant_buffer=cb.tolist(),
                source_texture_reads=textures,source_tfx=vm,source_pixel_stage=copy.deepcopy(stage),
                entity_plate_reads=plate_reads,source_dye_reads=pixel!=COOLDOWN_PIXEL,
                uniform=False,snapshot=snapshot,
                sampling_adapter='Original bound image sRGB decoding and linear-repeat mip0; screen LOD is not exported',
                source_screen_lod_recovered=False)


def bake_chart(source,record,*,atlas_size,native=False):
    info=recipe(source,record)
    if info is None:raise ValueError('No owned source-specific UV material')
    source=Path(source);part=record['part'];pixel=info['source_pixel_sha256'];cb=np.asarray(info['constant_buffer'])
    cache={}
    def image(name,display=False):
        key=(name,display)
        if key not in cache:
            with Image.open(source/'textures'/(name+'.png')) as im:value=np.asarray(im.convert('RGBA'),dtype=float)/255
            if display:value[...,:3]=linear(value[...,:3])
            cache[key]=value
        return cache[key]
    patterns={t['slot']:image(t['tag'],t['srgb']) for t in info['source_texture_reads']}
    if pixel!=COOLDOWN_PIXEL:
        from source_dye_materials import vertex_slot
        from source_dye_order import ordered
        dyes=ordered(read(source/'dyes.json'))
        shift=GEAR_PIXELS.get(pixel,0)
        # Both compared PSes share the complete material body; all cb0 rows
        # from 2 onward move by two in the second program.
        if shift:cb=np.concatenate([np.zeros((shift,4)),cb])
        common=COMMON_PIXELS.get(pixel)
    rx,ry,rw,rh=record['rect'];cx,cy,cw,ch=record['crop'];pw,ph=record['plate_size']
    lookup={int(v):i for i,v in enumerate(part['vertex_indices'])};uv=np.asarray(part['uv'],dtype=float)
    positions=np.asarray(part['positions']);detailuv=np.asarray(part.get('uv1',uv),dtype=float)
    atlas=np.stack([(uv[:,0]*pw-cx)*rw/cw,(cy+ch-uv[:,1]*ph)*rh/ch],axis=-1)
    output={key:np.zeros((rh,rw,4),np.uint8) for key in ('color','n','s','r','m','emission','i','dye_base')}
    output['n'][:]=[128,128,255,255];output['s'][:]=[0,10,0,255];covered=np.zeros((rh,rw),bool)
    def encode(value,display=False):return np.uint8(np.floor(sat(srgb(value) if display else value)*255+.5))
    for triangle in part['triangles']:
        ii=[lookup[int(v)] for v in triangle]
        if np.linalg.norm(np.cross(positions[ii[1]]-positions[ii[0]],positions[ii[2]]-positions[ii[0]]))<1e-14:continue
        t=atlas[ii];matrix=np.vstack([t.T,np.ones(3)])
        if abs(np.linalg.det(matrix))<1e-9:continue
        x0,y0=np.maximum([0,0],np.floor(t.min(0)).astype(int));x1,y1=np.minimum([rw,rh],np.ceil(t.max(0)).astype(int))
        if x1<=x0 or y1<=y0:continue
        yy,xx=np.mgrid[y0:y1,x0:x1];weights=np.einsum('ij,jhw->hwi',np.linalg.inv(matrix),np.array([xx+.5,yy+.5,np.ones_like(xx)]))
        inside=weights.min(-1)>=-1e-6
        if not inside.any():continue
        coords=weights@uv[ii];coords[...,1]=1-coords[...,1]
        if pixel==COOLDOWN_PIXEL:
            factor=sat(cb[0,1]*np.abs(coords[...,1]+cb[0,2])+cb[0,0])
            raw=cb[1,:3]+cb[2,:3]*factor[...,None]
            e=(sample(patterns[4],coords*cb[5,:2]+cb[5,2:],True)[...,:3]*cb[6,0]+cb[6,1])*cb[7,:3]
            color,code,glow=gbuffer(raw,e,np.ones_like(factor));smooth=np.full_like(factor,sat(cb[37,0]));metal=np.ones_like(factor)
            normal=np.full((*factor.shape,2),.5);ao=np.ones_like(factor);index=np.zeros_like(factor)
        else:
            base=sample(image(record['entity']+'_albedo',True),coords)
            gs=sample(image(record['entity']+'_gstack'),coords);n=sample(image(record['entity']+'_normal'),coords)
            slots=[vertex_slot(part['colour_slots'][i]) for i in ii]
            if len(set(slots))!=1:raise ValueError('Owned gear material dye slot varies inside a triangle')
            slot=slots[0];dye=dyes[slot//2];fields=dye['fields'];prefix='Primary' if slot%2==0 else 'Secondary'
            details=[];native_detail=weights@detailuv[ii]
            # Source PS applies this affine transform to v3.zw, before each
            # dye's separate diffuse/normal transform. Keep the D3D V space.
            if common and 'detail_affine' in common:
                if part.get('uv1_provenance',{}).get('convention')!='native_d3d':native_detail[...,1]=1-native_detail[...,1]
                a,b=common['detail_affine'];native_detail=np.stack([native_detail@cb[a,:2]+cb[a,2],native_detail@cb[b,:2]+cb[b,2]],axis=-1)
            for j,key in enumerate(('DetailDiffuseTransform','DetailNormalTransform')):
                transform=np.asarray(fields[key]);q=native_detail*transform[:2]+transform[2:]
                if not (common and 'detail_affine' in common) and part.get('uv1_provenance',{}).get('convention')!='native_d3d':q[...,1]=1-q[...,1]
                details.append(sample(image(dye['textures'][j],j==0),q,True))
            if common:
                adjusted=gs.copy()
                if 'smooth_remap' in common:
                    remap=cb[common['smooth_remap']];adjusted[...,1]=gs[...,1]*remap[1]+remap[0]
                result=common_shade(base,adjusted,n,*details,fields,prefix,cb[common['normal'],:2],
                                    dict(kind='dye',dynamic=False,gain=cb[common['emission'],0],mask_power=1))
                raw=result['raw_color'];e=result['raw_emission'];ao=gs[...,0]
                color=result['color'];code=result['o2y'];glow=result['emission'];smooth=result['smoothness'];metal=result['metal'];normal=result['normal']
                active=gs[...,3]>=40/255;gate_index=np.where(active,sat(fields[prefix+'MaterialParams'][3]),metal)
                index=np.where(gate_index<=.0500000007,(np.where(active,fields[prefix+'MaterialAdvancedParams'][0],cb[common['index'],0])+128.5)/256,0)
            else:
                gate=sat(gs[...,2]*7.96875);adjusted=gs.copy()
                adjusted[...,1]=gate*cb[5,0]+(1-gate)*cb[6,0]
                # Original front-facing view has squared dot=1. Its two source
                # gates are evaluated, rather than replacing colour terms by zero.
                facing=1.;a=sat(facing*cb[31,0]+cb[31,1]);b=sat(facing*cb[34,0]+cb[34,1])
                coefficient=(cb[32]+cb[33]*a)*gate[...,None]+(cb[35]+cb[36]*b)*(1-gate[...,None])
                result=common_shade(base,adjusted,n,*details,fields,prefix,cb[37,:2],None,
                                    (7.96875*cb[4,0],cb[4,1]))
                active=gs[...,3]>=40/255
                raw=np.where(active[...,None],result['raw_color'],base[...,:3]+coefficient[...,:3])
                q=np.stack([coords@cb[19,:2]+cb[19,2],coords@cb[20,:2]+cb[20,2]],axis=-1)
                p=sat(sample(patterns[10],q*cb[21,:2]+cb[21,2:],True)[...,0]*cb[22,0]+cb[22,1])
                p1=sat(sample(patterns[11],coords*cb[25,:2]+cb[25,2:],True)[...,0]*cb[26,0]+cb[26,1])
                p2=sat(sample(patterns[12],coords*cb[27,:2]+cb[27,2:],True)[...,0]*cb[28,0]+cb[28,1])
                e=(cb[23,:3]+p[...,None]*cb[24,:3])*(p1*p2*sat(gs[...,2]*cb[29,0]+cb[29,1]))[...,None]*cb[30,:3]
                ao=gs[...,0];color,code,glow=gbuffer(raw,e,ao)
                smooth=np.where(active,result['smoothness'],sat(adjusted[...,1]+coefficient[...,3]))
                metal=result['metal'];normal=result['normal']
                gate_index=np.where(active,sat(fields[prefix+'MaterialParams'][3]),metal)
                index=np.where(gate_index<=.0500000007,(np.where(active,fields[prefix+'MaterialAdvancedParams'][0],cb[7,0])+128.5)/256,0)
        region=np.s_[y0:y1,x0:x1]
        values={'color':color if native else raw,'emission':glow if native else e/np.maximum(1,np.max(e,axis=-1))[...,None],'dye_base':raw}
        for key,value in values.items():output[key][region][...,:3][inside]=encode(value,True)[inside]
        output['color'][region][...,3][inside]=255;output['dye_base'][region][...,3][inside]=encode(ao)[inside]
        output['emission'][region][...,3][inside]=np.where(np.any(output['emission'][region][...,:3]!=0,axis=-1),255,0)[inside]
        output['n'][region][...,:2][inside]=encode(normal)[inside];output['n'][region][...,2][inside]=encode(ao)[inside];output['n'][region][...,3][inside]=255
        output['s'][region][...,0][inside]=encode(smooth)[inside];output['s'][region][...,1][inside]=np.where(metal>=.5,255,10)[inside]
        radiance=np.max(values['emission'],axis=-1)
        output['s'][region][...,3][inside]=np.where(radiance>0,np.maximum(1,np.floor(sat(radiance)*254+.5)),255).astype(np.uint8)[inside]
        for key,value in [('r',1-smooth),('m',metal)]:
            output[key][region][...,:3][inside]=np.repeat(encode(value)[...,None],3,axis=-1)[inside];output[key][region][...,3][inside]=255
        output['i'][region][inside]=encode(np.stack([index,metal,code,np.ones_like(code)],axis=-1))[inside]
        covered[region]|=inside
    if not covered.any():raise ValueError('Owned source UV snapshot has no covered source triangles')
    valid=covered.copy()
    for _ in range(4):
        previous=valid.copy()
        for dy,dx in ((0,1),(0,-1),(1,0),(-1,0)):
            neighbor=np.roll(previous,(dy,dx),(0,1))
            if dy>0:neighbor[:dy]=False
            if dy<0:neighbor[dy:]=False
            if dx>0:neighbor[:,:dx]=False
            if dx<0:neighbor[:,dx:]=False
            take=~valid&neighbor
            for tile in output.values():tile[take]=np.roll(tile.copy(),(dy,dx),(0,1))[take]
            valid|=take
    record['_factory_snapshot']=copy.deepcopy(info)
    return {key:Image.fromarray(tile) for key,tile in output.items()}
