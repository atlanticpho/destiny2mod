"""Classify remaining B8 scene inputs using unchanged original DXBC outputs.

Diagnostic CB perturbations open the auxiliary branch solely to identify which
MRT components it can affect. They are never exported or used as runtime values.
"""
from pathlib import Path
import struct, sys
import numpy as np
from source_motion import read, write, sha
from check_native_dye import compile_vs

ROOT=Path(__file__).resolve().parents[2]
sys.path.insert(0,str(ROOT/'tools/tests'))
from native_d3d_oracle import Oracle


def run(root,out):
    source=Path(root)/'source'
    materials=read(source/'materials/materials.json')
    m=next(m for m in materials if m['material']=='80D096B8')
    path=source/'materials/80D096B8_Pixel.bin'
    digest=sha(path.read_bytes())
    if digest!='4fcbf1f81157658f9f817dc91925393ae404380cec572ff8512429e609dbd8bf':
        raise ValueError('Unrecognized original B8 program')
    dyes=sorted(read(source/'dyes.json'),key=lambda r:r['channel'])
    cb7=np.zeros((63,4),'f4')
    names=['AlbedoTint','EmissiveTintColorAndIntensityBias','MaterialParams','MaterialAdvancedParams',
           'RoughnessRemap','WornAlbedoTint','WearRemap','WornRoughnessRemap','WornMaterialParameters']
    for i,row in enumerate(dyes):
        for j,name in enumerate(['DetailDiffuseTransform','DetailNormalTransform','SpecAaTransform']):cb7[i*3+j]=row['fields'][name]
        for j,pre in enumerate(['Primary','Secondary']):
            for k,name in enumerate(names):cb7[9+(i*2+j)*9+k]=row['fields'][pre+name]
    vs=compile_vs('''cbuffer Inputs:register(b2){float4 Slot;};
struct Out{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 w:TEXCOORD4;float4 p:SV_POSITION;};
Out main(float4 a:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);
o.p=float4(p,0,1);o.n=float4(0,0,1,0);o.t=float4(1,0,0,0);o.b=float4(0,1,0,Slot.x);
o.uv=.5;o.w=0;return o;}''')
    sampler=struct.pack('<4IfII6f',21,1,1,1,0,1,1,0,0,0,0,0,0)
    oracle=Oracle();rows=[]
    try:
        for slot in (0,5):
            for alpha in (0,.026,.45):
                cb=np.asarray(m['stages']['Pixel']['cbuffer'],'f4').copy()
                # Controlled diagnostic stimulus; no guessed scene parameters
                # enter the runtime or source-converted material.
                for key,value in {4:[.3,0,0,0],5:[.8,0,0,0],6:[0,0,1,0],7:[0,0,-.5,0],
                                  8:[.55,0,0,0],9:[1,0,0,0],10:[1,0,0,0],11:[-.1,1,0,0],
                                  12:[.5,0,0,0],13:[0,0,0,0],14:[2,0,0,0]}.items():cb[key]=value
                cb12=np.zeros((8,4),'f4');cb12[7,:3]=[0,0,1]
                textures={0:[.11,.32,.71,1],1:[.55,.46,1,1],2:[.7,.4,.8,alpha],10:[.31,.77,.9,1],
                          **{i:[.09,.4,.77,.6] if i%2==0 else [.63,.41,.7,1] for i in range(4,10)}}
                def draw(value):
                    return oracle.draw(vs,path.read_bytes(),np.zeros((1,1,4),'f4'),
                        {2:np.asarray([[slot,0,0,0]],'f4')},{0:value,7:cb7,12:cb12},{},size=(4,4),
                        scene_textures=textures,scene_samplers={i:sampler for i in range(1,6)},render_targets=4)[:3,2,2]
                baseline=draw(cb)
                changes={7:(2,-.2),8:(0,.8),9:(0,2),11:(0,-.3),12:(0,.9),13:(0,.5),14:(0,4)}
                for index,(component,value) in changes.items():
                    changed=cb.copy();changed[index,component]=value;result=draw(changed)
                    difference=np.abs(result-baseline)
                    affected=np.argwhere(difference>1e-7).tolist()
                    expected=[[2,3]] if index==13 else [[2,1]]
                    if affected!=expected:raise AssertionError((slot,alpha,index,affected))
                    rows.append(dict(material='80D096B8',slot=slot,gstack_alpha=alpha,source_cb=index,changed_mrt_components=affected,
                                     max_change=float(difference.max()),unchanged_pbr_and_colour=bool(np.all(difference[:2]==0) and difference[2,0]==0),
                                     baseline=baseline.tolist(),perturbed=result.tolist()))
        bb=next(m for m in materials if m['material']=='80D096BB')
        bbpath=source/'materials/80D096BB_Pixel.bin';bbdigest=sha(bbpath.read_bytes())
        if bbdigest!='e2426f560a3dd047692a0aa7925778d462d7fe9d9d54c5a71d137f750942a114':raise ValueError('Unrecognized original BB program')
        for slot in (0,5):
            for alpha in (0,.026,.45):
                cb=np.asarray(bb['stages']['Pixel']['cbuffer'],'f4').copy()
                textures[2]=[.7,.4,.8,alpha]
                outputs=[]
                for gain in (0.,4.):
                    cb[15,0]=gain
                    outputs.append(oracle.draw(vs,bbpath.read_bytes(),np.zeros((1,1,4),'f4'),
                        {2:np.asarray([[slot,0,0,0]],'f4')},{0:cb,7:cb7,12:cb12},{},size=(4,4),
                        scene_textures=textures,scene_samplers={i:sampler for i in range(1,6)},render_targets=4)[:3,2,2])
                difference=np.abs(outputs[1]-outputs[0]);affected=np.argwhere(difference>1e-7).tolist()
                if affected!=[[2,1]]:raise AssertionError(('BB',slot,alpha,affected))
                rows.append(dict(material='80D096BB',slot=slot,gstack_alpha=alpha,source_cb=15,
                    changed_mrt_components=affected,max_change=float(difference.max()),unchanged_pbr_and_colour=True,
                    baseline=outputs[0].tolist(),perturbed=outputs[1].tolist()))
    finally:oracle.close()
    report=dict(status='passed',cases=len(rows),pixel_sha256={'80D096B8':digest,'80D096BB':bbdigest},
                scope='B8 CB7/8/9/11/12/14 and BB CB15 affect only auxiliary emission o2.y; B8 CB13 affects only o2.w flag. Original source DXBC, controlled diagnostic inputs only, no runtime binding claim.',
                diagnostic_values_exported=False,details=rows)
    write(out,report);print({k:v for k,v in report.items() if k!='details'})


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser();p.add_argument('root');p.add_argument('--out',required=True)
    a=p.parse_args();run(a.root,a.out)
