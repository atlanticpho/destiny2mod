"""Bounded audit of the latest Recluse PlayerGear DXBC, independent of old exports.

The original pixel bytecode executes on D3D11. Synthetic constant textures make
every owned dye branch deterministic; no Minecraft atlas is used as an oracle.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse, ctypes as c, hashlib, json, struct, sys
from pathlib import Path
import numpy as np

ROOT=_project_path(Path(__file__)).resolve().parents[2]
SOURCE=_project_path(Path('E:/A1/weapons/workbench/3354242550/runs/latest_20261007_3354242550/source'))
DIGEST='21c53f2ff2ab6884465becb51d9a4e638cbdc47d916e2cdb73a7bc3d2ff53c58'
sys.path.insert(0,str(_project_path(ROOT/'tools/tests')))
from native_d3d_oracle import Oracle, call, P, U, L

def read(path):return json.loads(_project_path(Path(path)).read_text(encoding='utf-8-sig'))
def compile_vs(source):
    data=source.encode();blob=P();errors=P();fn=c.WinDLL('d3dcompiler_47.dll').D3DCompile
    fn.argtypes=[P,c.c_size_t,c.c_char_p,P,P,c.c_char_p,c.c_char_p,U,U,c.POINTER(P),c.POINTER(P)];fn.restype=L
    raw=c.create_string_buffer(data);hr=fn(raw,len(data),None,None,None,b'main',b'vs_5_0',0,0,c.byref(blob),c.byref(errors))
    if hr<0:raise RuntimeError(c.string_at(call(errors,3,P)()).decode())
    result=c.string_at(call(blob,3,P)(),call(blob,4,c.c_size_t)());call(blob,2,U)();return result

def main():
    parser=argparse.ArgumentParser();parser.add_argument('--report',type=Path,default=_project_path(ROOT/'build/recluse-dye-current-20261009/numeric'))
    parser.add_argument('--check-adapter',action='store_true');args=parser.parse_args();args.report.mkdir(parents=True,exist_ok=True)
    pixel=(SOURCE/'materials/80CF83A7_Pixel.bin').read_bytes();assert hashlib.sha256(pixel).hexdigest()==DIGEST
    material=next(r for r in read(SOURCE/'materials/materials.json') if r['material']=='80CF83A7')
    stage=material['stages']['Pixel'];cb=np.array(stage['cbuffer'],dtype=np.float32)
    assert list(cb[2,:2])==[10.,np.float32(-.225)]
    from reticle_material import decode
    tfx=decode(dict(stage,tfx_bytecode=stage['bytecode']))
    assert tfx['status']=='decoded' and not set(('2','3','15','16'))&set(tfx['outputs'])
    dyes=sorted(read(SOURCE/'dyes.json'),key=lambda r:r['channel']);assert len(dyes)==3 and all(not d['locked'] for d in dyes)
    fields=['AlbedoTint','EmissiveTintColorAndIntensityBias','MaterialParams','MaterialAdvancedParams','RoughnessRemap','WornAlbedoTint','WearRemap','WornRoughnessRemap','WornMaterialParameters']
    cb7=np.zeros((63,4),np.float32)
    for i,d in enumerate(dyes):
        for j,key in enumerate(('DetailDiffuseTransform','DetailNormalTransform','SpecAaTransform')):cb7[i*3+j]=d['fields'][key]
        for part,prefix in enumerate(('Primary','Secondary')):
            for k,key in enumerate(fields):cb7[9+(i*2+part)*9+k]=d['fields'][prefix+key]
    vertex=compile_vs('''cbuffer Slot : register(b1) {float4 selected;};
struct Out {float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 world:TEXCOORD4;float4 p:SV_POSITION;};
Out main(float4 attr:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p,0,1);o.n=float4(0,0,1,0);o.t=float4(1,0,0,0);o.b=float4(0,1,0,selected.x+.1);o.uv=float4(.5,.5,.5,.5);o.world=0;return o;}''')
    sampler=struct.pack('<4IfII6f',21,1,1,1,0,1,1,0,0,0,0,0,0)
    albedo=[.11,.29,.48,1];normal=[.57,.39,1,1];detail=[.09,.4,.77,.6];dn=[.58,.41,.88,1]
    rows=[];native=[];results=[];oracle=Oracle()
    from source_dye_pixels import shade
    try:
        for slot in range(6):
            for alpha in (0,.02,.0275,.1,.124,.15,39/255,40/255,.19,.45,1):
                for ao in (.6,1.):
                    gs=[ao,.38,.7,alpha];textures={0:albedo,1:normal,2:gs,**{i:detail if i%2==0 else dn for i in range(4,10)}}
                    original=oracle.draw(vertex,pixel,np.zeros((1,1,4),np.float32),{1:np.array([[slot,0,0,0]],np.float32)},
                        {0:cb,7:cb7,12:np.zeros((8,4),np.float32)}, {},size=(4,4),scene_textures=textures,
                        scene_samplers={i:sampler for i in range(1,5)},render_targets=4)[:3,2,2]
                    prefix='Primary' if slot%2==0 else 'Secondary';f=dyes[slot//2]['fields']
                    emission=dict(kind='dye',dynamic=False,gain=float(cb[15,0]),mask_power=1,color=[1,1,1])
                    row=dict(slot=slot,albedo=albedo,normal=normal,gs=gs,detail=detail,detail_normal=dn,fields=f,prefix=prefix,
                        decode=cb[16,:2].tolist(),emission=emission,base_index=float(cb[3,0]),base_metallic_scale_bias=cb[2,:2].tolist())
                    kwargs={'base_metallic_scale_bias':row['base_metallic_scale_bias']} if args.check_adapter else {}
                    got=shade(*[np.asarray(row[k]) for k in ('albedo','gs','normal','detail','detail_normal')],f,prefix,row['decode'],emission,**kwargs)
                    vector=original[1,:3]-.5;radius=np.linalg.norm(vector);n=vector/radius;smooth=np.clip((radius-.375)*8,0,1)
                    errors=dict(color=float(abs(got['color']-original[0,:3]).max()),normal=float(abs((got['normal']*2-1)-n[:2]).max()),
                        smoothness=float(abs(got['smoothness']-smooth)),metal=float(abs(got['metal']-np.clip(original[2,0],0,1))),
                        emission=float(abs(got['o2y']-original[2,1])))
                    rows.append(row);native.append(original.tolist());results.append(dict(slot=slot,alpha=alpha,ao=ao,errors=errors))
    finally:oracle.close()
    maximum={key:max(r['errors'][key] for r in results) for key in results[0]['errors']}
    report=dict(status='passed' if max(maximum.values())<2e-5 else 'failed',cases=len(rows),max_error=maximum,
        source=str(SOURCE),pixel_sha256=DIGEST,source_tfx_outputs=sorted(tfx['outputs']),
        source_static_fields={'base_metallic_scale_bias':cb[2,:2].tolist(),'base_iridescence':float(cb[3,0]),'emission_gain':float(cb[15,0]),'normal_decode':cb[16,:2].tolist()},
        oracle='Unmodified latest 80CF83A7 Pixel.bin; D3D11 hardware; six original dye slots and original default dye fields',
        boundaries=['CB14=source zero: scene auxiliary glow is neutral, not a restored scene provider.',
            'Negative native sentinel/material metal values are clamped only at the MC UNORM/PBR adapter boundary.',
            'Synthetic constant textures isolate the equations; no historical export or rendered atlas is a reference.'],results=results)
    for name,value in (('inputs',rows),('native',native),('report',report)):(args.report/(name+'.json')).write_text(json.dumps(value,indent=2),encoding='utf-8')
    print(json.dumps({k:report[k] for k in ('status','cases','max_error','pixel_sha256')}))
    if args.check_adapter and report['status']!='passed':raise SystemExit(1)
if __name__=='__main__':main()
