"""Numeric comparison with four unmodified source PS on D3D11 hardware."""
import sys,struct
from pathlib import Path
import numpy as np
from source_thermal_body import *
from check_native_dye import compile_vs
sys.path.insert(0,str(ROOT/'tools/tests'))
from native_d3d_oracle import Oracle

def run(weapon='71057630'):
    root=SOURCE/weapon;materials=read(root/'source/materials/materials.json');dyes=sorted(read(root/'source/dyes.json'),key=lambda d:d['channel'])
    cb7=np.zeros((63,4),np.float32)
    for i,row in enumerate(dyes):
        for j,key in enumerate(['DetailDiffuseTransform','DetailNormalTransform','SpecAaTransform']):cb7[i*3+j]=row['fields'][key]
        for j,pre in enumerate(['Primary','Secondary']):
            for k,key in enumerate(['AlbedoTint','EmissiveTintColorAndIntensityBias','MaterialParams','MaterialAdvancedParams','RoughnessRemap','WornAlbedoTint','WearRemap','WornRoughnessRemap','WornMaterialParameters']):cb7[9+(i*2+j)*9+k]=row['fields'][pre+key]
    vertex_source='''struct Out {float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 world:TEXCOORD4;float4 p:SV_POSITION;};
Out main(float4 a:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p,0,1);o.n=float4(0,0,1,0);o.t=float4(1,0,0,0);o.b=float4(0,1,0,SLOT);o.uv=float4(.5,.5,.5,.5);o.world=0;return o;}'''
    vertices=[compile_vs(vertex_source.replace('SLOT',str(i))) for i in range(len(dyes)*2)]
    oracle=Oracle();rows=[]
    albedo=np.array([.11,.29,.48,1]);normal=np.array([.57,.39,1,1]);detail=np.array([.09,.4,.77,.6]);dn=np.array([.58,.41,.88,1]);noise=np.array([.1,.4,.7,1])
    for m in materials:
        tag=m['material'];ps=(root/'source/materials'/f'{tag}_Pixel.bin').read_bytes();recipe=PROGRAMS.get(sha(ps))
        if recipe is None:continue
        stage=m['stages']['Pixel'];canonical,times,vm=constants(stage,recipe)
        for heat,over,vent,seconds in [(0,0,0,0),(.25,0,0,1),(.5,0,0,1.25),(.85,0,0,2),(1,1,1,2.25),(.5,1,1,2.5),(0,0,1,3)]:
            inputs={'CD887E17':[heat]*4,'03961246':[over]*4,'FAA7B860':[vent]*4,'1:0:float':seconds,'1:1:float':seconds,'1:8:float':0.,'global_channel:7':[0.]*4,'global_channel:25':[0.]*4}
            for i in vm['inputs']:
                key=i['key'] if i['kind']=='object_channel' else f"{i['kind']}:{i['key']}" if 'key' in i else f"{i['extern']}:{i['index']}:{i['kind']}"
                inputs.setdefault(key,0. if i['kind']=='float' else [0.]*4)
            cb=np.asarray([vector(v) for v in stage['cbuffer']],np.float32)
            required={v for k,v in recipe.items() if isinstance(v,int)}
            if recipe['kind']=='noise':required.add(recipe['uv']+1)
            for k,o in vm['outputs'].items():
                if int(k) in required:cb[int(k)]=evaluate(o['expression'],inputs)
            # Native full-visible factory state; do not mistake a discarded
            # pixel at the uninitialized visibility cbuffer for black color.
            if 'visible_cb' in recipe:cb[recipe['visible_cb']]=[6.]*4
            for slot in range(len(dyes)*2):
                for active in [0.,.19,.45,1.]:
                    gs=np.array([.8,.38,.7,active]);dmap=[slot%2,1 if slot//2>=1 else 0,1 if slot//2==2 else 0,1]
                    textures={0:albedo,1:normal,2:gs,3:dmap,**{i:detail if i%2==0 else dn for i in range(4,10)},10:noise}
                    sampler=struct.pack('<4IfII6f',21,1,1,1,0,1,1,0,0,0,0,0,0)
                    native=oracle.draw(vertices[slot if recipe.get('vertex_dye') else 0],ps,np.zeros((1,1,4),np.float32),{}, {0:cb,7:cb7,12:np.zeros((8,4),np.float32)}, {},size=(4,4),scene_textures=textures,scene_samplers={i:sampler for i in range(1,6)},render_targets=4)[:,2,2]
                    f=dyes[slot//2]['fields'];pre='Primary' if slot%2==0 else 'Secondary'
                    result=shade(albedo,gs,normal,detail,dn,f,pre,cb[recipe['normal'],:2],None)
                    if 'metal_affine' in recipe and active<40/255:
                        a=cb[recipe['metal_affine']];result['metal']=sat(sat(gs[3]*7.96875)*a[0]+a[1])
                    if recipe['kind']=='uniform':emission=cb[recipe['hot'] if abs(cb[recipe['overheat'],0]-cb[recipe['threshold'],0])<1e-5 else recipe['cold'],:3]
                    elif recipe['kind']=='noise':emission=(noise[:3]*cb[recipe['decode'],0]+cb[recipe['decode'],1])*cb[recipe['color'],:3]*(cb[recipe['gain'],0] if 'gain' in recipe else 1)*(cb[recipe['scene'],0] if 'scene' in recipe else 1)
                    else:emission=cb[recipe['color'],:3]*(cb[recipe['gain'],0] if 'gain' in recipe else 1)*(cb[recipe['scene'],0] if 'scene' in recipe else 1)
                    emission=emission*sat((gs[2]-.156862751)*1.18604648)
                    color,code,_=gbuffer(result['raw_color'],emission,gs[0])
                    nxy=result['normal']*2-1;n=np.r_[nxy,np.sqrt(max(0,1-np.sum(nxy*nxy)))];n/=np.linalg.norm(n)
                    expected_n=n*(result['smoothness']*.125+.375)+.5
                    error=max(float(abs(color-native[0,:3]).max()),float(abs(expected_n-native[1,:3]).max()),float(abs(code-native[2,1])),float(abs(result['metal']-native[2,0])))
                    rows.append(dict(material=tag,heat=heat,overheated=over,venting=vent,seconds=seconds,slot=slot,active=active,error=error))
    oracle.close();maximum=max((r['error'] for r in rows),default=0);result=dict(status='passed' if maximum<3e-5 else 'failed',max_error=maximum,cases=rows,reference='unmodified owned PS; actual D3D11; source color/normal/smoothness/metal/emission MRTs',boundary='Does not validate scene lighting, atlas quantization or actual client presentation')
    write(REPORT/('native-thermal-mrt-'+weapon+'.json'),result);print(weapon,result['status'],len(rows),maximum,flush=True)
    if maximum>=3e-5:raise SystemExit(1)
if __name__=='__main__':
    for w in sys.argv[1:] or ['71057630']:run(w)
