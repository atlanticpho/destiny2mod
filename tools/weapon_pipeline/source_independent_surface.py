"""Original independent material at an explicit, retained factory snapshot.

This is not a PlayerGear plate. Its own t4/t5/t6 inputs drive the visible pattern;
the original TFX is retained separately from the offline snapshot inputs.
"""
from pathlib import Path
import numpy as np
from PIL import Image
from source_motion import read,sha
from source_gear_forward import sample,linear,srgb,sat

PROGRAM='fe4a961802dd4dab6fb9fbbf0ae758aea119f583bd5d05331e9422b44bf637d8'


def recipe(source,record):
    source=Path(source);tag=record['part']['material'];binary=source/'materials'/(tag+'_Pixel.bin')
    if not binary.exists() or sha(binary.read_bytes())!=PROGRAM:return None
    from reticle_material import decode,evaluate
    material=next(m for m in read(source/'materials/materials.json') if m['material']==tag)
    stage=material['stages']['Pixel'];cb=np.asarray(stage['cbuffer'],float)
    if cb.shape!=(43,4) or stage['buffer_slot']!=0:raise ValueError('Independent source constants differ')
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    if vm['status']!='decoded':raise ValueError('Independent source TFX is undecoded')
    inputs={}
    for item in vm['inputs']:
        key=item['key'] if item['kind']=='object_channel' else f"{item['extern']}:{item['index']}:{item['kind']}"
        inputs[key]=0. if item['kind']=='float' else [0.]*4
    for index,row in vm['outputs'].items():cb[int(index)]=evaluate(row['expression'],inputs)
    # At this original neutral-object snapshot the complete multi-texture/view
    # branch is multiplied by cb42.x=0. The remaining expression is independent
    # of view, source position and vertex-normal magnitude; do not invent them.
    if cb[42,0]!=0 or cb[4,0]!=0:raise ValueError('Independent frozen branch/coverage differs')
    textures={t['slot']:t for t in stage['textures']}
    if set(textures)!={4,5,6,7,8} or any(t['dimension']!='D2' for t in textures.values()):
        raise ValueError('Independent texture bindings differ')
    if len(stage['samplers'])!=1 or any(stage['samplers'][0][k]!=v for k,v in [('filter',21),('address_u',1),('address_v',1)]):
        raise ValueError('Independent source sampler differs')
    reads=[]
    for slot in (4,5,6):
        texture=textures[slot];path=source/'textures'/(texture['tag']+'.png')
        if not path.is_file():raise FileNotFoundError(path)
        reads.append(dict(slot=slot,tag=texture['tag'],file=str(path),sha256=sha(path.read_bytes()),srgb=texture['srgb']))
    return dict(kind='independent_pattern_factory_snapshot',source_pixel_sha256=PROGRAM,constant_buffer=cb.tolist(),
                source_texture_reads=reads,source_stage=stage,source_tfx=vm,uniform=False,
                snapshot=dict(inputs=inputs,policy='offline_time_zero_neutral_object',
                              pruned_term='Original PS cb42.x is exactly zero at this snapshot',
                              native_live_object_semantics_recovered=False),
                sampling_adapter='Original t4/t5/t6 linear-repeat mip0 at source crop density')


def bake(source,record,*,atlas_size,native=False):
    spec=recipe(source,record)
    if spec is None:raise ValueError('No independent source program')
    from source_dye_pixels import gbuffer
    cb=np.asarray(spec['constant_buffer']);textures={}
    for item in spec['source_texture_reads']:
        with Image.open(item['file']) as image:value=np.asarray(image.convert('RGBA'),float)/255
        if item['srgb']:value[...,:3]=linear(value[...,:3])
        textures[item['slot']]=value
    part=record['part'];rw,rh=record['rect'][2:];cx,cy,cw,ch=record['crop'];pw,ph=record['plate_size']
    uv=np.array(part['uv']);native_uv=uv*[1,-1]+[0,1]
    points=np.stack([(uv[:,0]*pw-cx)*rw/cw,(cy+ch-uv[:,1]*ph)*rh/ch],-1)
    lookup={int(v):i for i,v in enumerate(part['vertex_indices'])}
    defaults={'color':[0,0,0,0],'n':[128,128,255,255],'s':[255,10,0,255],
              'r':[0,0,0,255],'m':[0,0,0,255],'emission':[0,0,0,0],
              'i':[255,0,0,0],'dye_base':[0,0,0,0]}
    out={k:np.full((rh,rw,4),v,np.uint8) for k,v in defaults.items()};covered=np.zeros((rh,rw),bool)
    encode=lambda v:np.uint8(np.floor(sat(v)*255+.5))
    for triangle in part['triangles']:
        ids=[lookup[int(v)] for v in triangle];p=points[ids];matrix=np.vstack([p.T,np.ones(3)])
        if abs(np.linalg.det(matrix))<1e-9:continue
        x,y=np.maximum([0,0],np.floor(p.min(0)).astype(int));X,Y=np.minimum([rw,rh],np.ceil(p.max(0)).astype(int))
        if X<=x or Y<=y:continue
        yy,xx=np.mgrid[y:Y,x:X];weights=np.einsum('ij,jhw->hwi',np.linalg.inv(matrix),np.array([xx+.5,yy+.5,np.ones_like(xx)]))
        inside=weights.min(-1)>=-1e-6;coords=weights@native_uv[ids]
        # Original lines 52-56, 128-144 and 213-240. All other contributions
        # cancel exactly through the asserted cb42=0 source branch.
        coverage=sat((1-sat(cb[1,1]*abs(sat(coords[...,1])+cb[1,2])+cb[1,0]))*(cb[2,0]+1))>=cb[3,0]
        select=inside&coverage
        if not select.any():continue
        warp=sample(textures[4],coords*cb[7,:2]+cb[7,2:],True)[...,:2]-cb[9,:2]
        q=coords+warp*cb[8,0]
        pattern=sample(textures[6],np.stack([q@cb[11,:2]+cb[11,2],q@cb[12,:2]+cb[12,2]],-1),True)[...,0]
        pattern*=sample(textures[5],q*cb[10,:2]+cb[10,2:],True)[...,0]
        pattern=np.minimum(1,np.maximum(pattern,0)**cb[13,0])
        emission=(cb[14,:3]+pattern[...,None]*cb[15,:3])*cb[16,0]
        color,code,glow=gbuffer(np.broadcast_to(cb[0,:3],emission.shape),emission,np.ones(pattern.shape))
        region=np.s_[y:Y,x:X]
        base=color if native else np.broadcast_to(cb[0,:3],emission.shape)
        emitted=glow if native else emission/np.maximum(1,np.max(emission,axis=-1))[...,None]
        for key,value in [('color',base),('dye_base',cb[0,:3]+emission),('emission',emitted)]:
            out[key][region][...,:3][select]=encode(srgb(value))[select]
            out[key][region][...,3][select]=255
        out['i'][region][...,2][select]=encode(code)[select];out['i'][region][...,3][select]=255
        out['s'][region][...,3][select]=np.maximum(1,np.floor(sat(np.max(glow,axis=-1))*254+.5)).astype(np.uint8)[select]
        covered[region]|=select
    out['emission'][...,3]=np.where(covered&np.any(out['emission'][...,:3]!=0,axis=-1),255,0).astype(np.uint8)
    valid=covered.copy()
    for _ in range(4):
        old=valid.copy()
        for dy,dx in ((0,1),(0,-1),(1,0),(-1,0)):
            neighbor=np.roll(old,(dy,dx),(0,1))
            if dy>0:neighbor[:dy]=False
            if dy<0:neighbor[dy:]=False
            if dx>0:neighbor[:,:dx]=False
            if dx<0:neighbor[:,dx:]=False
            take=~valid&neighbor
            for value in out.values():value[take]=np.roll(value.copy(),(dy,dx),(0,1))[take]
            valid|=take
    return {k:Image.fromarray(v) for k,v in out.items()}
