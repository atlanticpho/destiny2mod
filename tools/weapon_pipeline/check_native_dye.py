"""Compare Java dye synthesis to unmodified original D3D11 pixel bytecode."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes as c,json,struct,sys,subprocess
from pathlib import Path
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2];sys.path.insert(0,str(_project_path(ROOT/'tools/tests')))
from native_d3d_oracle import Oracle,call,check,P,U,L
def compile_vs(source):
    data=source.encode();blob=P();errors=P();dll=c.WinDLL('d3dcompiler_47.dll');fn=dll.D3DCompile
    fn.argtypes=[P,c.c_size_t,c.c_char_p,P,P,c.c_char_p,c.c_char_p,U,U,c.POINTER(P),c.POINTER(P)];fn.restype=L
    raw=c.create_string_buffer(data);hr=fn(raw,len(data),None,None,None,b'main',b'vs_5_0',0,0,c.byref(blob),c.byref(errors))
    if hr<0:raise RuntimeError(c.string_at(call(errors,3,P)()).decode())
    result=c.string_at(call(blob,3,P)(),call(blob,4,c.c_size_t)());call(blob,2,U)();return result

def main():
    source=_project_path(Path('E:/A1/weapons/workbench/1392919471/runs/latest_20261006_1392919471/source'))
    report=_project_path(ROOT/'build/requested-weapons-20261006/dye-numeric');report.mkdir(exist_ok=True)
    read=lambda path:json.loads(_project_path(Path(path)).read_text(encoding='utf-8-sig'))
    dyes=sorted(read(source/'dyes.json'),key=lambda d:d['channel'])
    material=next(r for r in read(source/'materials/materials.json') if r['material']=='80CF5F7B')
    original=np.array(material['stages']['Pixel']['cbuffer'],dtype=np.float32)
    cb=np.zeros_like(original);cb[15]=original[15];cb[14,0]=.4
    cb7=np.zeros((63,4),dtype=np.float32)
    fields=['AlbedoTint','EmissiveTintColorAndIntensityBias','MaterialParams','MaterialAdvancedParams','RoughnessRemap','WornAlbedoTint','WearRemap','WornRoughnessRemap','WornMaterialParameters']
    for i,row in enumerate(dyes):
        for j,key in enumerate(['DetailDiffuseTransform','DetailNormalTransform','SpecAaTransform']):cb7[i*3+j]=row['fields'][key]
        for j,prefix in enumerate(['Primary','Secondary']):
            for k,key in enumerate(fields):cb7[9+(i*2+j)*9+k]=row['fields'][prefix+key]
    vertex=compile_vs('''struct Out {float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 world:TEXCOORD4;float4 p:SV_POSITION;};
Out main(float4 attr:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p,0,1);o.n=float4(0,0,1,0);o.t=float4(1,0,0,0);o.b=float4(0,1,0,0);o.uv=float4(.5,.5,.5,.5);o.world=0;return o;}''')
    pixel=(source/'materials/80CF5F7B_Pixel.bin').read_bytes();oracle=Oracle()
    rows=[];native=[];cases=[]
    albedo=[.11,.29,.48,1];normal=[.57,.39,1,1];detail=[.09,.4,.77,.6];dn=[.58,.41,.88,1]
    for slot in range(6):
        for active,ao,gain in [(a,ao,g) for a in [0,.19,.45,1] for ao in (.6,1.) for g in (.4,15.)]:
            cb[14,0]=gain
            stack=[ao,.38,.7,active];dmap=[slot%2,1 if slot//2>=1 else 0,1 if slot//2==2 else 0,1]
            textures={0:albedo,1:normal,2:stack,3:dmap,**{i:(detail if i%2==0 else dn) for i in range(4,10)}}
            sampler=struct.pack('<4IfII6f',21,1,1,1,0,1,1,0,0,0,0,0,0)
            result=oracle.draw(vertex,pixel,np.zeros((1,1,4),np.float32),{},
                {0:cb,7:cb7,12:np.zeros((8,4),np.float32)}, {},size=(4,4),scene_textures=textures,scene_samplers={5:sampler},render_targets=4)
            native.append(result[:,2,2].tolist());cases.append(dict(slot=slot,gstack_alpha=active,source_ao=ao,source_gain=gain))
            rows.append(dict(albedo=albedo,normal=normal,gs=stack,detail=detail,detail_normal=dn,fields=dyes[slot//2]['fields'],prefix='Primary' if slot%2==0 else 'Secondary',decode=cb[15,:2].tolist(),emission=dict(kind='dye',dynamic=False,gain=gain,mask_power=1,color=[1,1,1])))
    oracle.close();(report/'inputs.json').write_text(json.dumps(rows));(report/'native.json').write_text(json.dumps(native))
    cp=(_project_path(ROOT/'build/animation-system-checks/classpath.txt')).read_text().strip();classes=_project_path(ROOT/'build/native-dye-check')
    java=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    subprocess.run([str(java/'javac.exe'),'-proc:none','-cp',cp,'-d',str(classes),str(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/shader/NativeDyeSynth.java')),str(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/shader/NativeDyeDecals.java')),str(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/shader/NativeDyeFields.java')),str(_project_path(ROOT/'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeMaterialTime.java')),str(_project_path(ROOT/'tools/weapon_pipeline/NativeDyeProbe.java'))],check=True)
    subprocess.run([str(java/'java.exe'),'-cp',str(classes)+';'+cp,'NativeDyeProbe','shade',str(report/'inputs.json'),str(report/'java.json')],check=True)
    subprocess.run([str(java/'java.exe'),'-cp',str(classes)+';'+cp,'NativeDyeProbe','material',str(report/'inputs.json'),str(report/'java-material.json')],check=True)
    metadata=read(report/'java-material.json')
    converted=read(report/'java.json');results=[]
    from source_dye_pixels import shade as factory_shade
    for case,got,expected,encoded,source_row in zip(cases,converted,native,metadata,rows):
        color,n,s,e,raw_e,raw_c=np.array(got);expected=np.array(expected)
        vector=expected[1,:3]-.5;radius=np.linalg.norm(vector);native_n=vector/radius
        native_smooth=np.clip((radius-.375)*8,0,1)
        scalar=2**(np.clip(expected[2,1]*2-1.00784314,0,1)*13-7)-.0078125
        errors=dict(color=float(abs(color[:3]-expected[0,:3]).max()),normal=float(abs((n[:2]*2-1)-native_n[:2]).max()),smoothness=float(abs(s[0]-native_smooth)),metal=float(abs((1 if expected[2,0]>=.5 else 10/255)-s[1])),gbuffer_emission=float(abs(raw_e[3]-expected[2,1])),emission_consumer=float(abs(e[:3]-expected[0,:3]*scalar).max()))
        py=factory_shade(*[np.asarray(source_row[k]) for k in ('albedo','gs','normal','detail','detail_normal')],source_row['fields'],source_row['prefix'],source_row['decode'],source_row['emission'])
        errors['factory_color']=float(abs(py['color']-expected[0,:3]).max())
        errors['factory_smoothness']=float(abs(py['smoothness']-native_smooth))
        errors['factory_emission']=float(abs(py['o2y']-expected[2,1]))
        errors['material_index_byte']=abs(((encoded>>16)&255)-int(np.floor(np.clip(expected[0,3],0,1)*255+.5)))
        errors['continuous_metal_byte']=abs(((encoded>>8)&255)-int(np.floor(np.clip(expected[2,0],0,1)*255+.5)))
        results.append(dict(**case,errors=errors))
    maximum=max(max(r['errors'].values()) for r in results)
    write=dict(status='passed' if maximum<2e-5 else 'failed',cases=results,max_error=maximum,reference='unmodified source 80CF5F7B Pixel.bin executed by D3D11 hardware; actual Java/Python o0/o2 outputs compared directly',scope='Common PlayerGear six slots, source wear/smoothness/normal/metal, normalized color and unclamped emission encoding/consumer; not MC scene-lighting fidelity')
    (report/'report.json').write_text(json.dumps(write,indent=2));print(write['status'],len(results),maximum)
    if maximum>=2e-5:raise SystemExit(1)
if __name__=='__main__':main()
