"""Bake owned original DXBC with named MC scene inputs for an animated MC strip.

This is a raster atlas adaptation, not the native sequence/scene renderer. Source
textures, pixel bytecode and particle arithmetic are retained. MC owns attachment,
strip geometry, exposure, emission and depth against its actual world.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import sys,struct,shutil
from pathlib import Path
from renegades_particle_probe import sample,ROOT,np
sys.path[:0]=[str(_project_path(ROOT/'build/native-screen-python')),str(_project_path(ROOT/'tools/tests'))]
from PIL import Image
from check_ntte_plate_native import NativePlateOracle
from check_native_dye import compile_vs
from source_motion import read,write,sha

BASE=_project_path(Path('E:/A1/weapons/renegades_20261018'))

def bake(kind,resources=None):
    blade=kind=='blade';root=_project_path(BASE/('3049715579' if blade else '1685137410'))
    folder=_project_path(root/'source'/('blade_effects' if blade else 'projectile_effects'))
    material='80CEE419' if blade else '80CF184D';program='80CEE40F' if blade else '80CF184A'
    mat=next(m for m in read(folder/'materials/materials.json') if m['material']==material)
    original=(folder/'materials'/(material+'_Pixel.bin')).read_bytes()
    output=_project_path(root/'converted/current_runtime');tex=output/'textures/gun/energy'/kind;tex.mkdir(parents=True,exist_ok=True)
    # The interpolant fixture is an explicit MC strip. The original PS itself
    # runs unmodified on D3D11; no decompiled shader arithmetic is baked by hand.
    vs=compile_vs('''cbuffer cb4:register(b4){float4 C[8];};
struct O{float4 a:TEXCOORD0;float3 b:TEXCOORD1;float w:TEXCOORD'''+('7' if blade else '6')+''';float4 c:TEXCOORD2;float4 d:TEXCOORD3;float4 e:TEXCOORD4;float4 f:TEXCOORD5;'''+('float4 g:TEXCOORD6;' if blade else '')+'''float4 p:SV_POSITION;};
O main(float4 attr:TEXCOORD0,uint id:SV_VertexID){O o;float2 uv=float2(id&1,id>>1);o.p=float4(uv.x*2-1,1-uv.y*2,0,1);o.a=C[0];o.a.xy=uv*C[7].xy;o.b=C[1].xyz;o.w=C[1].w;o.c=C[2];o.d=C[3];o.e=C[4];o.f=C[5];'''+('o.g=C[6];' if blade else 'o.e.z=uv.x*C[7].z;')+'''return o;}''')
    textures={t['slot']:{'rgba8_mips':[np.array(Image.open(l['file']).convert('RGBA'),np.uint8) for l in t['native_mips']['levels']],'srgb':t['srgb']} for t in mat['stages']['Pixel']['textures']}
    samplers={s['index']+1:struct.pack('<4IfII6f',s['filter'],s['address_u'],s['address_v'],s['address_w'],s['mip_bias'],s['max_anisotropy'],1,*s['border_color'],s['min_lod'],s['max_lod']) for s in mat['stages']['Pixel']['samplers']}
    sh=np.zeros((1,1,1,4),np.float32);sh[:,:,:,3]=1
    scene={10:[0,0,0,0],11:[0,0,0,0],13:[0,0,0,0],16:sh,17:sh,18:sh,19:np.ones((1,1,1,4),np.float32),20:[0,0,0,1],21:np.zeros((1,1,1,4),np.float32)}
    cb8=np.zeros((8,4),np.float32);cb8[7,:3]=1;cb8[6,3]=1
    cb13=np.zeros((2,4),np.float32);cb13[1,[0,3]]=1
    cb3=np.zeros((16,4),np.float32);cb3[[2,3,4,6],:3]=4;cb3[8,0]=1
    oracle=NativePlateOracle();frames=[];rows=[]
    try:
        for frame in range(32):
            age=(frame+.5)/32;p,m=sample(folder/'raw'/(program+'.bin'),age)
            part=lambda i:m.banks[1,i];generic=lambda i:m.banks[5,i]
            c=np.zeros((8,4),np.float32);c[0]=[0,0,1,1];c[1,2]=1;c[2]=[0,0,2,0]
            cb=np.array(mat['stages']['Pixel']['cbuffer'],np.float32)
            if blade:
                c[1,3]=part(4)[2];c[3]=part(0);c[4,:3]=part(3)[:3];c[6,2:]=part(4)[:2];c[7,:2]=[1,1]
            else:
                for source,target in ((0,9),(1,10),(2,11),(3,12),(4,13),(5,14),(7,16),(8,17),(11,20),(12,21),(13,22)):cb[target]=generic(source)
                cb[164,:3]=0;cb[165,:3]=0;cb[167,0]=0;cb[171]=[0,1,0,0]
                c[1,3]=part(5)[1];c[3,2:]=part(3)[2:];c[4,:2]=part(4)[:2];c[5,2:]=[part(4)[3],part(5)[0]];c[7]=[3*.06,1,3,0]
            image=oracle.draw(vs,original,np.zeros((1,1,4),np.float32),{4:c},
                {**({0:cb} if len(cb) else {}),2:np.array([[.000001,0,0,0]],np.float32),3:cb3,8:cb8,12:np.zeros((15,4),np.float32),13:cb13},{},size=(256,64),scene_textures={**scene,**textures},scene_samplers=samplers)
            if not np.isfinite(image).all():raise ValueError('Nonfinite original PS raster')
            rgb=np.maximum(image[:,:,:3],0)
            # MC SDR additive atlas: one explicit fixed exposure, source hue and
            # shape retained. Alpha records coverage for non-additive shaderpacks.
            exposed=1-np.exp(-rgb*.4)
            alpha=np.max(exposed,axis=2)
            rgba=np.dstack([exposed,alpha]);path=tex/(str(frame)+'.png')
            Image.fromarray(np.uint8(np.clip(rgba,0,1)*255),'RGBA').save(path)
            frames.append('destiny2_gunpack:textures/gun/energy/'+kind+'/'+str(frame)+'.png')
            rows.append(dict(frame=frame,age=age,source_peak=float(rgb.max()),pixels=int(np.count_nonzero(alpha>.01)),sha256=sha(path.read_bytes())))
        if sum(r['pixels']>0 for r in rows)<16:raise ValueError('Source PS atlas never becomes visibly active')
    finally:oracle.close()
    model_ratio=_project_path(read(root/'converted/rig.json')['units_per_metre']/16) if blade else 1
    profile=dict(schema=1,source_material=material,source_program=program,source_pixel_sha256=sha(original),source_program_sha256=p['source_sha256'],
        lifetime=float(m.scalar(10)),frames=frames,length=1.08*model_ratio if blade else 3,width=.108*model_ratio if blade else .14,
        anchor=[0,3.2*model_ratio,0] if blade else [0,0,0],source_ps_hardware_baked=True,
        mc_adapter='original D3D11 PS and owned textures; neutral isotropic scene and exposure0.4; sampled CPU age; MC attached animated strip and world depth; source scheduler and secondary layers not reproduced',
        source_cpu_inputs=m.adapter_inputs,rows=rows)
    dest=_project_path(output/'native'/('weapon_'+root.name+'_energy.json'));write(dest,profile)
    write(_project_path(root/'converted'/('current_'+kind+'_energy_bake.json')),profile)
    if resources:
        pack=_project_path(Path(resources))/'assets/destiny2_gunpack'
        shutil.copytree(tex,pack/'textures/gun/energy'/kind,dirs_exist_ok=True);shutil.copy2(dest,pack/'native'/dest.name)
    print(kind,[(r['frame'],r['pixels'],round(r['source_peak'],4)) for r in rows[::8]],flush=True)

if __name__=='__main__':bake(sys.argv[1],sys.argv[2] if len(sys.argv)>2 else None)
