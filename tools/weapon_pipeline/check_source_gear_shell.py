"""Compare every shell MRT channel with executable, unchanged source DXBC."""
from pathlib import Path
import struct,sys
import numpy as np
from source_motion import read,write,sha
from source_gear_shell import PROGRAMS,material,view_color,view_fields,extra_coordinates
from source_gear_forward import sample
from check_native_dye import compile_vs
ROOT=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(ROOT/'tools/tests'))
from native_d3d_oracle import Oracle


def run(source,out):
    source=Path(source);dyes=sorted(read(source/'dyes.json'),key=lambda r:r['channel']);cb7=np.zeros((63,4),'f4')
    names=['AlbedoTint','EmissiveTintColorAndIntensityBias','MaterialParams','MaterialAdvancedParams','RoughnessRemap','WornAlbedoTint','WearRemap','WornRoughnessRemap','WornMaterialParameters']
    for i,row in enumerate(dyes):
        for j,name in enumerate(['DetailDiffuseTransform','DetailNormalTransform','SpecAaTransform']):cb7[i*3+j]=row['fields'][name]
        for j,pre in enumerate(['Primary','Secondary']):
            for k,name in enumerate(names):cb7[9+(i*2+j)*9+k]=row['fields'][pre+name]
    vs=compile_vs('''cbuffer Inputs:register(b2){float4 Slot;};
struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 w:TEXCOORD4;float4 p:SV_POSITION;};
Out main(float4 a:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);
o.p=float4(p,0,1);o.n=float4(0,0,1,0);o.t=float4(1,0,0,0);o.b=float4(0,1,0,Slot.x);
o.uv=float4(Slot.yz,Slot.yz);o.w=0;return o;}''')
    sampler=struct.pack('<4IfII6f',21,1,1,1,0,1,1,0,0,0,0,0,0);oracle=Oracle();rows=[]
    rng=np.random.default_rng(370712896)
    try:
        for m in read(source/'materials/materials.json'):
            path=source/'materials'/(m['material']+'_Pixel.bin');digest=sha(path.read_bytes())
            if digest not in PROGRAMS:continue
            recipe=PROGRAMS[digest]
            for slot in range(6):
                for alpha in [0.,.026,.1,.155,.157,.45,1.]:
                    for blue in [0.,.08,.2,.8]:
                        for dynamic in [False,True]:
                            cb=np.asarray(m['stages']['Pixel']['cbuffer'],'f4').copy()
                            if dynamic:
                                if recipe.get('family')=='dye_emissive':cb[recipe['emission_index'],0]=3.25
                                else:cb[recipe['emission_index'],:3]=[.2,1.7,.4]
                            albedo=np.array([.11,.32,.71,1.],'f4');gs=np.array([.7,rng.uniform(.05,.85),blue,alpha],'f4')
                            detail=np.array([.09,.4,.77,.6],'f4');normal=np.array([.55,.46,1,1],'f4')
                            dn=np.array([.63,.41,.7,1],'f4');extra=np.array([.31,.77,.9,1],'f4')
                            textures={0:albedo,1:normal,2:gs,10:extra,**{i:detail if i%2==0 else dn for i in range(4,10)}}
                            cb12=np.zeros((8,4),'f4');v=rng.normal(size=3);v/=np.linalg.norm(v);cb12[7,:3]=v
                            original=oracle.draw(vs,path.read_bytes(),np.zeros((1,1,4),'f4'),{2:np.array([[slot,.5,.5,0]],'f4')},
                                {0:cb,7:cb7,12:cb12},{},size=(4,4),scene_textures=textures,scene_samplers={i:sampler for i in range(1,6)},render_targets=4)[:3,2,2]
                            result=material(albedo,gs,normal,detail,dn,extra,dyes[slot//2]['fields'],'Primary' if slot%2==0 else 'Secondary',cb,recipe)
                            expected_color=result['color']
                            if 'view_color_index' in recipe:
                                expected_color=view_color(expected_color,np.asarray(np.dot(result['normal_xyz'],v)**2),view_fields(cb))
                            expected=np.array([np.append(expected_color,result['index']),
                                np.append(np.clip(result['normal_xyz']*(result['smoothness']*.125+.375)+.5,0,1),0),
                                [result['metal'],result['o2y'],original[2,2],original[2,3]]])
                            errors=np.max(np.abs(expected-original),axis=1)
                            rows.append(dict(material=m['material'],slot=slot,alpha=alpha,blue=blue,emission=dynamic,errors=errors.tolist()))
            # A constant texture cannot expose a wrong UV swizzle. Execute the
            # unchanged source with a spatially varying t10 and non-centre UVs.
            if recipe.get('extra_uv_scalar'):
                cb=np.asarray(m['stages']['Pixel']['cbuffer'],'f4')
                yy,xx=np.mgrid[:4,:4];spatial=np.stack((.3+.06*xx,.35+.07*yy,np.ones_like(xx),np.ones_like(xx)),axis=-1).astype('f4')
                textures[10]=spatial
                # Binary texel fractions avoid hardware subtexel quantisation
                # differences while retaining wrap and independent X/Y values.
                for uv in ([.1328125,.2734375],[.2265625,.6328125],[-.21875,1.375]):
                    for slot in (0,3,5):
                        gs=np.array([.7,.4,.2,.026],'f4');textures[2]=gs
                        original=oracle.draw(vs,path.read_bytes(),np.zeros((1,1,4),'f4'),{2:np.array([[slot,*uv,0]],'f4')},
                            {0:cb,7:cb7,12:cb12},{},size=(4,4),scene_textures=textures,scene_samplers={i:sampler for i in range(1,6)},render_targets=4)[:3,2,2]
                        extra=sample(spatial,extra_coordinates(np.asarray(uv),cb,recipe),True)
                        result=material(albedo,gs,normal,detail,dn,extra,dyes[slot//2]['fields'],'Primary' if slot%2==0 else 'Secondary',cb,recipe)
                        expected=np.clip(result['normal_xyz']*(result['smoothness']*.125+.375)+.5,0,1)
                        rows.append(dict(material=m['material'],slot=slot,uv=uv,spatial_extra=True,errors=[float(np.max(abs(expected-original[1,:3])))]))
    finally:oracle.close()
    maximum=max(max(r['errors']) for r in rows)
    report=dict(status='passed' if maximum<3e-6 else 'failed',cases=len(rows),max_error=maximum,
                scope='o0 RGBA, o1 RGB including normal/smoothness packing, o2 metallic/emission encoding; native view constants retained, source extra-normal texture supplied; synthetic emission tests included; auxiliary scene channels excluded',details=rows)
    write(out,report);print(report['status'],len(rows),maximum)
    if report['status']!='passed':
        print(sorted(rows,key=lambda r:max(r['errors']),reverse=True)[:4]);raise AssertionError('Source shell MRT differs')


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser();p.add_argument('source');p.add_argument('--out',required=True);a=p.parse_args();run(a.source,a.out)
