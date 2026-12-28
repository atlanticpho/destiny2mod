"""Original GPU-driven, camera-facing projectile layer compiler.

Admitted by complete source PS/VS/compute fingerprints, never inventory IDs.
The three unmodified compute DXBC programs run at export time using D3D11.
CPU VM defaults are not mistaken for GPU particle lifetime/render streams.
MC supplies the emitter frame, seeds, 60 Hz step, zero inherited velocity/force,
and neutral ambient/visibility. Native scene lighting and emitter scheduling
remain explicit adapters. Mesh/velocity-facing/unknown-host families fail.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes as c
from pathlib import Path
import sys
import numpy as np
from source_motion import read, sha, u32
from particle_curves import decode
from shared_textures import import_texture
from source_lens_assets import native_mips

PAIR=('e98d372b76e88697b8464930bc5c3239472b3d81d8794707811a7b6d6d673ecc',
      '2f82a17a079b55b625a792b46366ba8c72be994ae1da4b3405331e9b89029907')
COMPUTE=('26f958441b5d5c3fd7fa4c12823148e426e4376ef8f0fe3adaff8aa850974a5f',
         'c7ad5dae6e0a82c59641d2096ee7604612f55d5c5d8515c73e6d55401796d31f',
         '079b86a9ddfaf3c190c7af50fbe50bc5bae602c84fff7488c9b89ca2a4747d46')
COMPUTE_TFX=(
 [79,80,7,89,160,74,27,79,82,19,74,27,82,82,21,74,27,83,82,23,74,27,84,82,24,74,80,32,82,89,75,80,5,41,170,82,91,75,27,16,41,26,82,163],
 [77,80,0,87,160,79,80,7,89,160,74,27,78,82,22,74,80,32,82,89,75,80,5,41,0,82,90,75,80,5,41,170,82,91,74,27,78,82,170,74,27,78,82,175,75,27,15,41,26,82,176,74,27,78,82,177],
 [77,80,0,87,160,79,80,7,89,160,74,80,32,82,88,75,80,5,41,0,82,89,75,80,5,41,170,82,90])
PIXEL_TFX=[91,0,88,33,91,1,88,34,91,2,88,35,91,3,88,36,91,4,88,37,91,5,88,38,97,6,17,82,129,97,7,187,82,130,98,8,0,82,133,93,98,41,26,31,82,121,93,83,41,0,82,123,93,41,41,0,66,0,1,85,0,93,9,41,26,93,8,41,0,93,145,41,0,3,66,1,3,40,3,82,120,66,2,84,0,4,93,37,41,0,84,0,4,32,12,82,127]
VERTEX_TFX=[75,26,2,82,2,74,27,77,82,146,66,0,74,27,71,66,1,3,2,82,106]
SEEDS=(123,456,789,1357,2468,31415,27182,65535)


# Production export backend; no dependency on tools/tests or cached build data.
P=c.c_void_p;U=c.c_uint;L=c.c_long
def _call(obj,index,result,*types):
    address=c.cast(obj,c.POINTER(c.POINTER(P))).contents[index]
    fn=c.WINFUNCTYPE(result,P,*types)(address)
    return lambda *args:fn(obj,*args)
def _check(hr):
    if hr<0:raise OSError(f'D3D11 HRESULT {hr & 0xffffffff:#x}')
class _BufferDesc(c.Structure):
    _fields_=[(n,U) for n in ('bytes','usage','bind','cpu','misc','stride')]
class _Initial(c.Structure):
    _fields_=[('data',P),('pitch',U),('slice',U)]
class _Mapped(c.Structure):
    _fields_=[('data',P),('row',U),('depth',U)]
class NativeCompute:
    """Scoped offline runner for unmodified source compute DXBC."""
    def __init__(self,driver=1):
        if sys.platform!='win32':raise ValueError('Original DXBC export requires Windows D3D11')
        self.device=P();self.context=P();self.objects=[]
        fn=c.WinDLL('d3d11.dll').D3D11CreateDevice
        fn.argtypes=[P,U,P,U,c.POINTER(U),U,U,c.POINTER(P),c.POINTER(U),c.POINTER(P)];fn.restype=L
        feature=U(0xb000);actual=U()
        _check(fn(None,driver,None,0,c.byref(feature),1,7,c.byref(self.device),c.byref(actual),c.byref(self.context)))
    def _buffer(self,data=None,size=None,bind=0,staging=False):
        data=data.tobytes() if hasattr(data,'tobytes') else data
        size=len(data) if data is not None else size
        desc=_BufferDesc(size,3 if staging else 0,bind,0x20000 if staging else 0,0,0)
        raw=c.create_string_buffer(data) if data is not None else None
        initial=_Initial(c.cast(raw,P),0,0) if raw is not None else None
        out=P();_check(_call(self.device,3,L,c.POINTER(_BufferDesc),c.POINTER(_Initial),c.POINTER(P))(c.byref(desc),c.byref(initial) if initial else None,c.byref(out)))
        self.objects.append(out);return out
    def _view(self,buffer,count,uav=False):
        desc=(U*(5 if uav else 6))(2,1,0,count,*([0] if uav else [0,0]))
        out=P();_check(_call(self.device,8 if uav else 7,L,P,P,c.POINTER(P))(buffer,desc,c.byref(out)))
        self.objects.append(out);return out
    def execute(self,dxbc,constants,count,data=None,stride=6,source_slot=0):
        mark=len(self.objects)
        try:
            shader=P();raw=c.create_string_buffer(dxbc)
            _check(_call(self.device,18,L,P,c.c_size_t,P,c.POINTER(P))(raw,len(dxbc),None,c.byref(shader)));self.objects.append(shader)
            output=self._buffer(size=count*stride*16,bind=128);uav=self._view(output,count*stride,True)
            for slot,values in constants.items():
                buffer=self._buffer(np.asarray(values,dtype=np.float32),bind=4)
                _call(self.context,71,None,U,U,c.POINTER(P))(slot,1,c.byref(buffer))
            if data is not None:
                source=self._buffer(np.ascontiguousarray(data,dtype=np.float32),bind=8);srv=self._view(source,data.size//4)
                _call(self.context,67,None,U,U,c.POINTER(P))(source_slot,1,c.byref(srv))
            _call(self.context,68,None,U,U,c.POINTER(P),c.POINTER(U))(0,1,c.byref(uav),None)
            _call(self.context,69,None,P,P,U)(shader,None,0)
            _call(self.context,41,None,U,U,U)((count+63)//64,1,1)
            readback=self._buffer(size=count*stride*16,staging=True)
            _call(self.context,47,None,P,P)(readback,output)
            mapped=_Mapped();_check(_call(self.context,14,L,P,U,U,U,c.POINTER(_Mapped))(readback,0,1,0,c.byref(mapped)))
            result=np.frombuffer(c.string_at(mapped.data,count*stride*16),np.float32).copy().reshape(count,stride,4)
            _call(self.context,15,None,P,U)(readback,0)
            if not np.isfinite(result).all():raise ValueError('Nonfinite original GPU particle stream')
            return result
        finally:
            null=(P*1)();_call(self.context,67,None,U,U,c.POINTER(P))(source_slot,1,null)
            _call(self.context,68,None,U,U,c.POINTER(P),c.POINTER(U))(0,1,null,None)
            for obj in self.objects[mark:]:_call(obj,2,U)()
            del self.objects[mark:]
    def close(self):
        if self.context:_call(self.context,110,None)();_call(self.context,2,U)();self.context=None
        for obj in self.objects:_call(obj,2,U)()
        self.objects=[]
        if self.device:_call(self.device,2,U)();self.device=None


def _constants(material,stage,seed,step=0):
    cb=np.array(material['cbuffer'],np.float32)
    if stage=='birth':
        cb[89,0]=1;cb[21,0]=seed
        transforms=np.zeros((64,4),np.float32);transforms[32:,3]=1
        return {0:cb,9:transforms,10:np.zeros((3,4),np.float32)}
    if stage=='update':
        cb[89,0]=1
        # All four writes bind the identical native extern 27:78 float.
        for index in (22,170,175,177):cb[index,:]=step
    else:cb[88,0]=1
    return {0:cb}


def _samples(gpu,programs,materials,seed):
    state=gpu.execute(programs[0],_constants(materials[0],'birth',seed),1)
    lifetime=float(state[0,3,1])
    if not .001<lifetime<=5:raise ValueError('GPU birth lifetime outside admitted range')
    dense=[];time=0.
    while time<lifetime+1/60:
        render=gpu.execute(programs[2],_constants(materials[2],'prepare',seed),1,state,stride=10)[0]
        dense.append((time,render.copy()))
        if time>=lifetime:break
        step=min(1/60,lifetime-time)
        state=gpu.execute(programs[1],_constants(materials[1],'update',seed,step),1,state)
        time+=step
    times=np.array([t for t,_ in dense]);streams=np.array([v for _,v in dense]);rows=[];positions=[]
    for t in np.linspace(0,lifetime*.999,64):
        i=min(len(times)-2,max(0,np.searchsorted(times,t,side='right')-1));weight=(t-times[i])/(times[i+1]-times[i])
        p=streams[i]*(1-weight)+streams[i+1]*weight
        # Source VS v7.x radius, v7.w turn + v5.y angle. Source PS v6.w
        # is VS v6.y noise, PS v7.y is VS v6.z atlas phase, TEXCOORD8=v7.y.
        row=[t,p[7,0],p[7,3]*6.282+p[5,1],.379447013,.459421009,1.,
             1.,p[7,1],p[6,2],p[6,1],*p[0],1.,1.,*p[1]]
        if len(row)!=20 or not np.isfinite(row).all() or not 0<=row[1]<5:raise ValueError('Invalid stasis render record')
        rows.append([round(float(v),7) for v in row])
        # Original axes/metres. Runtime rotates local XYZ by the MC birth
        # frame (native +X = travel); camera offset moves towards viewer.
        positions.append([round(float(v),7) for v in [t,*p[3,:3],p[6,3]]])
    return dict(lifetime=lifetime,samples=rows,position_samples=positions,
                source_visibility_distance=[3.,10000.],birth_seed=seed)


def compile_layer(folder,node,ancestry,tag,materials,shared,element):
    folder=_project_path(Path(folder));raw=(folder/'raw'/f'{tag}.bin').read_bytes()
    if len(raw)!=72 or read(folder/'raw'/f'{tag}.json')['metadata']['Reference']['Hash32']!=0x80806920:raise ValueError('Invalid native particle reference')
    mat_tag=f'{u32(raw,24):08X}';mat=materials[mat_tag]
    pair=tuple(sha((folder/'materials'/f'{mat_tag}_{s}.bin').read_bytes()) for s in ('Pixel','Vertex'))
    if pair!=PAIR:
        if pair[1]=='83ace0056bf0b9d6831f95c01d8bfd57d5e5c044e06da4e49588f10e1382e971':raise ValueError('Original velocity-facing stretched billboard requires world velocity geometry; not ordinary mode3')
        if pair[1]=='0fa6a735b0b500733ed89bdeb5aeb9ec34cdabc8a2e80da51776085fe8b74a23':raise ValueError('Original mesh particle requires typed ModelContainer geometry; not billboard mode3')
        if pair[1]=='6ca28bbf78c9c09dda843c50f48eb7a2cc5c1b98025778e59a92b03b084caa40':raise ValueError('Original ribbon uses unbound host_scalar 1; no guessed value')
        raise ValueError('Unimplemented stasis projectile GPU pair '+ '/'.join(pair))
    ps,vs=mat['stages']['Pixel'],mat['stages']['Vertex']
    if ps['bytecode']!=PIXEL_TFX or vs['bytecode']!=VERTEX_TFX:raise ValueError('Stasis render TFX changed')
    pt=f'{u32(raw,0):08X}';program=decode((folder/'raw'/f'{pt}.bin').read_bytes())
    if program['geometry_mode']!=0 or program['birth_transform']!=2 or program['render_transform']!=1:raise ValueError('Stasis transform/geometry layout changed')
    compute_tags=[f'{u32(raw,offset):08X}' for offset in (8,12,20)]
    cms={row['material']:row for row in read(folder/'compute/materials.json')}
    programs=[];compute_materials=[];compute_proof=[]
    for i,ct in enumerate(compute_tags):
        if read(folder/'raw'/f'{ct}.json')['metadata']['Reference']['Hash32']!=0x80806DAA:raise ValueError('GPU particle stage is not material')
        source=(folder/'compute'/f'{ct}_Compute.bin').read_bytes();cm=cms[ct]
        if sha(source)!=COMPUTE[i] or cm['bytecode']!=COMPUTE_TFX[i]:raise ValueError('Stasis compute program/TFX changed')
        if any(any(v) for v in cm['cbuffer']) or cm['tfx_constants']:raise ValueError('Unimplemented stasis compute defaults')
        programs.append(source);compute_materials.append(cm)
        compute_proof.append(dict(particle_offset=(8,12,20)[i],material=ct,material_sha256=sha((folder/'raw'/f'{ct}.bin').read_bytes()),shader_sha256=sha(source),stage=('birth','update','prepare')[i]))
    tiles=[ps['tile_inputs'][str(i)] for i in (6,7,8)]
    textures={t['slot']:t for t in ps['textures']}
    if any(t['tag']!=textures[1]['tag'] for t in tiles):raise ValueError('Mask atlas reference mismatch')
    sampler=next(s for s in ps['samplers'] if s['index']==0)
    if sampler['filter']!=21 or (sampler['address_u'],sampler['address_v'])!=(1,1):raise ValueError('Unsupported original stasis sampler')
    refs=[]
    for slot in (0,1,2):
        tex=textures[slot]
        if tex['dimension']!='D2' or max(tex['width'],tex['height'])>2048:raise ValueError('Unsupported original stasis texture')
        ref=import_texture(tex['file'],shared);mips=native_mips(tex,shared)
        if not mips or mips[0]['content_sha256']!=ref['content_sha256']:raise ValueError('Native stasis mip chain missing')
        ref.update(mips=mips,srgb=tex['srgb'],wrap=[True,True],lod=[sampler['mip_bias'],sampler['min_lod'],min(sampler['max_lod'],len(mips)-1),1.])
        refs.append(ref)
    gpu=NativeCompute()
    try:variants=[_samples(gpu,programs,compute_materials,seed) for seed in SEEDS]
    finally:gpu.close()
    return dict(node=node['index'],particle=tag,material=mat_tag,mode=3,source_group_path=[r['index'] for r in ancestry],
        pixel_sha256=pair[0],vertex_sha256=pair[1],program=pt,program_sha256=program['source_sha256'],textures=refs,
        mask_exponent=2.20000005,angle_start=0.,angle_span=90.,atlas_scale=tiles[0]['scale_offset'][:2],
        atlas_offset=tiles[1]['scale_offset'][2:],atlas_count=tiles[2]['tile_count'],variants=variants,
        source_compute=compute_proof,source_compute_update_hz=60,
        source_render_stream='10 float4 vectors from unmodified native GPU prepare, sampled at 64 ages per native GPU birth lifetime',
        source_position_convention='metres, native +X travel; local positions rotate by MC projectile birth frame; positive camera offset towards viewer',
        source_blend_adapter='Original deferred MRT with inherited blend; MC premultiplied ONE/INV_SRC_ALPHA and hard world depth',
        source_scene_adapter='Neutral ambient white, unobstructed visibility, zero inherited emitter velocity and external force, full quality LOD; native soft depth/volumetric scene lighting not reproduced',
        native_emitter_complete=False,visual_acceptance=False)
