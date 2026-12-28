"""Bake owned original opaque pixel programs into their source-density charts.

The actual DXBC computes material output; no other weapon's Gear recipe is
substituted. Only the explicit time/object/view snapshot is an export adapter.
"""
import struct,sys
from pathlib import Path
import numpy as np
from PIL import Image
from source_motion import read,sha
from source_gear_forward import linear,srgb,sat

PROGRAMS={
 'e2fb12437f65dee9b831075fa873d501003735ad99f2e83d11edc848e7a9d101',
 'b59ac7a1ca13bfbbc6d0966ffff5cac58e33b7b21f08486abc9b493cc58f7370',
 '7b80f6f5523aba22246608cceee6e638cd868ca15e38a48bf89920bc411d806d',
 'e14b2985888a077ed3c712a528979e5af635c9343a34521032ac369d530e22b7',
 '2cb81b8e93622153d2fcda554c5d361e1dfac47d710bbd951bb2af1a328382e8',
 '77c8719c8279f55c5a64d6b7736d295bab3cee793e12334731741e63c411a0ed',
 '9513344b2ac18177a9f30fcc15f8c769465eea135f4f4a7c16b9945b66da9515',
 '3f7f6c544a9b48ea0321759ad99b1f42db47afc859404beb879c858189e6f329',
 '227781456895012d863f0b6650fb61844113f803cd551677f848a3fee7e5b3e5',
 '8655c3ac1172f7707227bd9b7268d5f826d76c800109dddc1f17dbff510f8d91',
}
INDEPENDENT_PIXEL='7b80f6f5523aba22246608cceee6e638cd868ca15e38a48bf89920bc411d806d'
STRIPED_PIXEL='b59ac7a1ca13bfbbc6d0966ffff5cac58e33b7b21f08486abc9b493cc58f7370'
PROCEDURAL_PIXEL='e2fb12437f65dee9b831075fa873d501003735ad99f2e83d11edc848e7a9d101'
INDEPENDENT_PROGRAMS={INDEPENDENT_PIXEL,STRIPED_PIXEL,PROCEDURAL_PIXEL}


def recipe(source,record):
    source=Path(source);tag=record['part']['material'];binary=source/'materials'/(tag+'_Pixel.bin')
    digest=sha(binary.read_bytes()) if binary.exists() else ''
    if digest not in PROGRAMS:return None
    from reticle_material import decode,evaluate,prune_vector_lanes
    stage=next(m for m in read(source/'materials/materials.json') if m['material']==tag)['stages']['Pixel']
    vm=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    if stage['buffer_slot']!=0 or vm['status']!='decoded':raise ValueError('Original source material parameters are not decoded')
    inputs={}
    for item in vm['inputs']:
        key=(item['key'] if item['kind']=='object_channel' else
             f"{item['kind']}:{item['key']}" if 'key' in item else
             f"{item['extern']}:{item['index']}:{item['kind']}")
        inputs[key]=0. if item['kind']=='float' else [0.]*4
    cb=np.array(stage['cbuffer'],dtype='f4')
    for index,row in vm['outputs'].items():cb[int(index)]=evaluate(prune_vector_lanes(row['expression']),inputs)
    if not np.isfinite(cb).all():raise ValueError('Nonfinite source snapshot')
    binding=None
    if digest in INDEPENDENT_PROGRAMS:
        expected=(5,set()) if digest==PROCEDURAL_PIXEL else (61,{4,5,6}) if digest==STRIPED_PIXEL else (51,{4,5,6,7})
        if len(cb)!=expected[0] or {t['slot'] for t in stage['textures']}!=expected[1]:
            raise ValueError('Independent source image material layout differs')
        binding=dict(material=tag,constant_buffers=[0],textures=[dict(slot=t['slot'],tag=t['tag'],srgb=t['srgb']) for t in stage['textures']],
                     entity_plates_read=False,dye_textures_read=False,
                     vertex_inputs='PS uses UV0 xy and tangent/bitangent/normal xyz; no UV1, TC8, view or world-position read',
                     source_uv='VS o3.xyzw repeats transformed native UV0; PS reads xy only',
                     normal_adapter='Neutral tangent frame exports the original t7 normal as tangent-space PNG XY')
        if digest in (STRIPED_PIXEL,PROCEDURAL_PIXEL):
            binding.update(vertex_inputs='PS uses UV0 xy, neutral N/T/B xyz and front-face flag; no UV1, TC8, view or world-position read',
                           normal_adapter='Original t6 normal in a neutral front-facing tangent frame; atlas triangles keep front winding',
                           derivative_adapter='Original PS ddx/ddy executes on source-density atlas texels, not native screen pixels')
    return dict(kind='original_dxbc_factory_snapshot',source_pixel_sha256=digest,source_binding=binding,
                source_stage=stage,source_tfx=vm,constant_buffer=cb.tolist(),uniform=False,
                snapshot=dict(policy='offline_time_zero_neutral_object_front_facing',inputs=inputs,
                              source_live_object_semantics_recovered=False,
                              source_scene_lighting_baked=False),
                sampling_adapter='Original material sampler descriptors; verified source mip0 only')


VERTEX='''struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 w:TEXCOORD4;float4 color:TEXCOORD8;float4 p:SV_POSITION;};
Out main(float4 a:TEXCOORD0,float4 b:TEXCOORD1,float4 c:TEXCOORD2,float4 x:TEXCOORD3,float4 y:TEXCOORD4,float4 z:TEXCOORD5,float4 c0:TEXCOORD6,float4 c1:TEXCOORD7,float4 c2:TEXCOORD8,uint id:SV_VertexID){
Out o;float4 uv=id==0?a:(id==1?b:c);float4 p=id==0?x:(id==1?y:z);
o.p=float4(p.xy,0,1);o.n=float4(0,0,1,0);o.t=float4(1,0,0,0);o.b=float4(0,1,0,p.z);o.uv=uv;o.w=float3(0,0,-1);o.color=id==0?c0:(id==1?c1:c2);return o;}'''


def bake(source,record,*,atlas_size,native=False):
    source=Path(source);spec=recipe(source,record)
    if spec is None:raise ValueError('No owned original pixel program')
    # Reuse the already maintained local D3D backend; this is an asset bake and
    # does not create or launch a Minecraft client.
    sys.path.insert(0,str(Path(__file__).resolve().parents[1]/'tests'))
    from native_d3d_oracle import Oracle
    from check_native_dye import compile_vs
    from source_dye_materials import vertex_slot
    part=record['part'];rw,rh=record['rect'][2:];cx,cy,cw,ch=record['crop'];pw,ph=record['plate_size']
    stage=spec['source_stage'];independent=spec['source_pixel_sha256'] in INDEPENDENT_PROGRAMS
    from source_dye_order import ordered
    dyes=[] if independent else ordered(read(source/'dyes.json'))
    cb7=np.zeros((63,4),'f4');textures={};reads=[]
    def texture(slot,tag,display):
        path=source/'textures'/(tag+'.png')
        with Image.open(path) as image:data=np.asarray(image.convert('RGBA'),dtype='f4')/255
        if display:data[...,:3]=linear(data[...,:3])
        textures[slot]=data;reads.append(dict(slot=slot,tag=tag,srgb=bool(display),sha256=sha(path.read_bytes())))
    if not independent:
        for slot,suffix,display in [(0,'albedo',True),(1,'normal',False),(2,'gstack',False)]:texture(slot,record['entity']+'_'+suffix,display)
    names=['AlbedoTint','EmissiveTintColorAndIntensityBias','MaterialParams','MaterialAdvancedParams','RoughnessRemap','WornAlbedoTint','WearRemap','WornRoughnessRemap','WornMaterialParameters']
    native_uv1=part.get('uv1_provenance',{}).get('convention')=='native_d3d'
    for i,row in enumerate(dyes):
        for j,key in enumerate(['DetailDiffuseTransform','DetailNormalTransform','SpecAaTransform']):cb7[i*3+j]=row['fields'][key]
        if not native_uv1:
            for j in (0,1):cb7[i*3+j,1]*=-1;cb7[i*3+j,3]=1-cb7[i*3+j,3]
        for side,prefix in enumerate(['Primary','Secondary']):
            for j,name in enumerate(names):cb7[9+(i*2+side)*9+j]=row['fields'][prefix+name]
        for j,tag in enumerate(row['textures'][:2]):texture(4+i*2+j,tag,j==0)
    for item in stage['textures']:
        if item['dimension']!='D2':raise ValueError('Source opaque material requires a non-2D binding')
        texture(item['slot'],item['tag'],item['srgb'])
    uv=np.asarray(part['uv']);detail=np.asarray(part['uv1']);lookup={int(v):i for i,v in enumerate(part['vertex_indices'])}
    clip=np.stack([((uv[:,0]*pw-cx)/cw)*2-1,1-((cy+ch-uv[:,1]*ph)/ch)*2],-1)
    attributes=[]
    for triangle in part['triangles']:
        ids=[lookup[int(v)] for v in triangle];slots=[0]*3 if independent else [vertex_slot(part['colour_slots'][i]) for i in ids]
        if len(set(slots))!=1:raise ValueError('Source slot changes within a triangle')
        if abs(np.linalg.det(np.vstack([clip[ids].T,np.ones(3)])))<1e-10:continue
        if spec['source_pixel_sha256']==STRIPED_PIXEL and np.linalg.det(np.vstack([clip[ids].T,np.ones(3)]))<0:
            # The source PS flips its geometric normal on backfaces. This
            # texture bake owns the front surface's neutral tangent frame;
            # UV island winding must not impersonate a back-facing mesh.
            ids=[ids[0],ids[2],ids[1]]
        coords=[[uv[i,0],1-uv[i,1],*detail[i]] for i in ids]
        colours=part.get('colours')
        if spec['source_pixel_sha256']=='227781456895012d863f0b6650fb61844113f803cd551677f848a3fee7e5b3e5' and not colours:
            raise ValueError('Source cutout requires its actual TEXCOORD8 stream')
        attributes.append(coords+[[*clip[i],slots[0],0] for i in ids]+[colours[i] if colours else [1.]*4 for i in ids])
    if not attributes:raise ValueError('Source chart has no UV triangles')
    samplers={}
    for item in stage['samplers']:
        # Shader sampler table starts at s1 (s0 is reserved by the engine).
        slot=item['index']+1
        border=list(item['border_color'])
        samplers[slot]=struct.pack('<4IfII6f',item['filter'],item['address_u'],item['address_v'],item['address_w'],
                                   item['mip_bias'],item['max_anisotropy'],1,*border,item['min_lod'],item['max_lod'])
    engine=Oracle()
    try:
        buffers={0:spec['constant_buffer']} if independent else {0:spec['constant_buffer'],7:cb7,12:np.zeros((8,4),'f4')}
        mrt=engine.draw(compile_vs(VERTEX),(source/'materials'/(part['material']+'_Pixel.bin')).read_bytes(),
                        np.asarray(attributes,'f4'),{},buffers,{},
                        size=(rw,rh),scene_textures=textures,scene_samplers=samplers,render_targets=4)
    finally:engine.close()
    # Every admitted opaque program writes a packed unit normal. A discarded
    # pixel leaves the zero-cleared normal target untouched, independently of
    # the material-index value in o0.a.
    coverage=np.any(mrt[1,...,:3]!=0,axis=-1)
    if not coverage.any() or not np.isfinite(mrt[:3,...,:3][:,coverage]).all():
        raise ValueError('Original program produced no finite covered material')
    vector=mrt[1,...,:3]-.5;radius=np.linalg.norm(vector,axis=-1)
    normal=vector/np.maximum(radius[...,None],1e-12);smooth=sat((radius-.375)*8)
    metal=sat(mrt[2,...,0]);code=sat(mrt[2,...,1]);rgb=sat(mrt[0,...,:3])
    intensity=np.exp2(sat(code*2-1.00784314)*13-7)-.0078125
    glow=rgb*intensity[...,None];base=rgb if native else rgb/(1+intensity[...,None])
    emit=glow if native else glow/(1+intensity[...,None])
    alpha=np.where(coverage,255,0).astype('uint8');encode=lambda v:np.uint8(np.floor(sat(v)*255+.5))
    def rgba(value,a=alpha):return np.concatenate([encode(value),a[...,None]],-1)
    out=dict(color=rgba(srgb(base)),n=rgba(np.concatenate([normal[...,:2]*.5+.5,np.ones((rh,rw,1))],-1),np.full_like(alpha,255)),
             s=rgba(np.stack([smooth,np.where(metal>=.5,1.,10/255),np.zeros_like(smooth)],-1),
                    np.where(np.max(emit,axis=-1)>0,np.maximum(1,np.floor(sat(np.max(emit,axis=-1))*254+.5)),255).astype('uint8')),
             r=rgba(np.repeat((1-smooth)[...,None],3,-1)),m=rgba(np.repeat(metal[...,None],3,-1)),
             i=rgba(np.stack([sat(mrt[0,...,3]),metal,code],-1)),emission=rgba(srgb(emit)),dye_base=rgba(srgb(rgb)))
    out['emission'][...,3]=np.where(coverage&np.any(out['emission'][...,:3]!=0,axis=-1),255,0).astype(np.uint8)
    valid=coverage.copy()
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
    record['_factory_snapshot']=dict(**spec,source_texture_reads=reads,covered_pixels=int(coverage.sum()))
    return {k:Image.fromarray(v) for k,v in out.items()}
