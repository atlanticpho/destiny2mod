"""Owned Praxic secondary particle CPU + unmodified D3D11 pixel programs.

MC supplies a camera-facing strip and neutral scene. Source particle size,
colour, masks, lifespan and Generic->material bindings are retained per frame.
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

def bake(destination):
 root=_project_path(Path('E:/A1/weapons/renegades_20261018/3049715579'));folder=_project_path(root/'source/blade_effects');out=_project_path(root/'converted/secondary_energy_v2')
 model_ratio=_project_path(read(root/'converted/rig.json')['units_per_metre']/16)
 materials={m['material']:m for m in read(folder/'materials/materials.json')};layers=[]
 for kind,particle,program,material in [('glow','80CEE42D','80CEE42B','80CEE39E'),('filament','80CEE429','80CEE41D','80CEE427')]:
  glow=kind=='glow';mat=materials[material];original=(folder/'materials'/(material+'_Pixel.bin')).read_bytes()
  vs=compile_vs('''cbuffer cb4:register(b4){float4 C[8];};struct O{float4 a:TEXCOORD0;'''+('float3 b:TEXCOORD1;float w:TEXCOORD5;'if glow else'float4 b:TEXCOORD1;')+'''float4 c:TEXCOORD2;float4 d:TEXCOORD3;float4 e:TEXCOORD4;'''+(''if glow else'float4 f:TEXCOORD5;float4 g:TEXCOORD6;')+'''float4 p:SV_POSITION;};O main(float4 attr:TEXCOORD0,uint id:SV_VertexID){O o;float2 uv=float2(id&1,id>>1);o.p=float4(uv.x*2-1,1-uv.y*2,0,1);o.a=C[0];o.a.xy=uv;'''+('o.b=C[1].xyz;o.w=C[1].w;'if glow else'o.b=C[1];')+'''o.c=C[2];o.d=C[3];o.e=C[4];'''+(''if glow else'o.f=C[5];o.g=C[6];')+'''return o;}''')
  textures={t['slot']:dict(rgba8_mips=[np.array(Image.open(l['file']).convert('RGBA'),np.uint8)for l in t['native_mips']['levels']],srgb=t['srgb'])for t in mat['stages']['Pixel']['textures']}
  samplers={s['index']+1:struct.pack('<4IfII6f',s['filter'],s['address_u'],s['address_v'],s['address_w'],s['mip_bias'],s['max_anisotropy'],1,*s['border_color'],s['min_lod'],s['max_lod'])for s in mat['stages']['Pixel']['samplers']}
  cb8=np.zeros((8,4),np.float32);cb8[7,:3]=1;cb8[6,3]=1
  cb13=np.zeros((2,4),np.float32);cb13[1,[0,3]]=1
  scene={10:[0,0,0,0],11:[0,0,0,0],13:[0,0,0,0],20:[0,0,0,1],21:np.zeros((1,1,1,4),np.float32)}
  frames=[];sizes=[];rows=[];oracle=NativePlateOracle()
  try:
   for i in range(32):
    p,m=sample(folder/'raw'/(program+'.bin'),(i+.5)/32);part=lambda n:m.banks[1,n];generic=lambda n:m.banks[5,n]
    cb=np.array(mat['stages']['Pixel']['cbuffer'],np.float32);c=np.zeros((8,4),np.float32);c[0]=[0,0,1,1];c[1,2]=1;c[2]=[0,0,2,0]
    if glow:
     c[1,3]=part(3)[2];c[3]=[*part(2)[:3],part(3)[0]];c[4,3]=part(3)[1]
     # Source VS: x0.yx * Generic3.yx * particle3.x, y origin +.85.
     length=2*generic(3)[0]*part(3)[0];width=2*generic(3)[1]*part(3)[0];offset=-.075*length
    else:
     c[3,:3]=part(2)[:3];c[5]=part(3);c[6]=part(4);cb[9]=generic(0);cb[11]=generic(2)
     length=width=2*part(4)[0];offset=part(1)[0]-.5*length
    rgba=oracle.draw(vs,original,np.zeros((1,1,4),np.float32),{4:c},{0:cb,2:np.array([[.000001,0,0,0]],np.float32),8:cb8,12:np.zeros((13,4),np.float32),13:cb13},{},size=(256,64),scene_textures={**scene,**textures},scene_samplers=samplers)
    if not np.isfinite(rgba).all():raise ValueError('Nonfinite native secondary')
    rgb=1-np.exp(-np.maximum(rgba[:,:,:3],0)*.4);alpha=np.clip(rgba[:,:,3],0,1)
    dest=out/'textures/gun/energy'/kind/(str(i)+'.png');dest.parent.mkdir(parents=True,exist_ok=True)
    Image.fromarray(np.uint8(np.clip(np.dstack([rgb,alpha]),0,1)*255)).save(dest)
    frames.append('destiny2_gunpack:textures/gun/energy/'+kind+'/'+str(i)+'.png');sizes.append([float(v)*model_ratio for v in (length,width,offset)])
    rows.append(dict(frame=i,pixels=int(np.count_nonzero(rgb>.01)),peak=float(rgb.max()),sha256=sha(dest.read_bytes())))
   if sum(r['pixels']>0 for r in rows)<16:raise ValueError('Invisible native secondary')
  finally:oracle.close()
  layers.append(dict(kind=kind,particle=particle,source_program=program,source_material=material,source_pixel_sha256=sha(original),source_program_sha256=p['source_sha256'],lifetime=float(m.scalar(10)),frames=frames,sizes=sizes,rows=rows,
   ownership=dict(sequence='80CEE8F4',default_variant=0,group='secondary'if glow else'core',node=9 if glow else 8),source_cpu_inputs=m.adapter_inputs))
  print(kind,'sizes',sizes[8],'pixels',[r['pixels']for r in rows[::8]],flush=True)
 profile=dict(schema=1,layers=layers,adapter='Original CPU curves and PS; MC camera-facing attached geometry, two staggered continuous births, neutral scene and exposure0.4. Source full emission scheduler and dynamic scene not executed.')
 write(out/'profile.json',profile)
 pack=_project_path(Path(destination))/'assets/destiny2_gunpack';shutil.copytree(out/'textures',pack/'textures',dirs_exist_ok=True)
 write(pack/'native/weapon_3049715579_secondary_energy.json',profile)

if __name__=='__main__':bake(sys.argv[1])
