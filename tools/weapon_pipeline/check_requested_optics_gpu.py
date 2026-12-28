"""Exercise nine new source optic programs on the shipped GLSL, including bands.

Uniform 1x1 native inputs isolate math from geometry. Source UV varies across a
16x16 target so derivative-filtered bands are tested rather than replaced by a
single constant texel. This is shader arithmetic acceptance, not in-game parity.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import sys
from pathlib import Path
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
import moderngl
from reticle_material import evaluate


def reference(variant,c,uv,vc=(.2,.6,.8)):
    a=np.array([.2,.3,.4]);s=np.array([.25,.35,.45,.1]);env=np.array([.25,.25,.25])
    sat=lambda v:np.clip(v,0,1)
    band=lambda v,row:sat(row[1]*abs(v+row[2])+row[0])
    mix=lambda a,b,t:np.asarray(a)+np.asarray(t)[...,None]*(np.asarray(b)-np.asarray(a))
    def stripe(v,frequency,width,softness,slope=1):
        return sat((abs(np.mod(v*frequency,1)-.5)-width)*softness/max(abs(frequency*slope)/16,1e-8)+.5)
    x,y=uv[...,0],uv[...,1];coverage=s[1]
    if variant==17:
        color=(a[0]*(c[7,:3] if c[9,0]>=c[6,0] else c[8,:3])+a[1]*c[10,:3]+a[2]*c[11,:3])*c[12,0]
        coverage=sat(s[1]*c[13,1]+c[13,0]);gain=c[14,0];alpha=c[15,0]
    elif variant==18:
        blue=np.where((x<=c[12,0])[...,None],c[9,:3]*c[10,:3],c[11,:3])
        color=(c[6,:3]+a[0]*c[7,:3]+a[1]*c[8,:3]+a[2]*blue)*c[13,0];gain=c[14,0];alpha=c[15,0]
    elif variant==19:
        radius=sat(np.linalg.norm(uv-c[16,:2],axis=-1)*c[18,0]+c[18,1])
        edge=band(y,c[7])-c[8,0];edge=sat(np.minimum(c[9,0]+c[9,2]*edge,c[9,1]+c[9,3]*edge))
        color=a[1]*mix(c[10,:3],c[11,:3],radius)+edge[...,None]+a[0]*c[6,:3]
        radius=sat(np.linalg.norm(uv-c[32,:2],axis=-1)*c[34,0]+c[34,1])
        color+=a[2]*(c[24,:3]+c[25,:3]*env[0])*mix(c[26,:3],c[27,:3],radius)
        v=y*c[44,1]+c[44,3]
        stripes=mix(c[39,:3],c[40,:3],stripe(y,c[41,0],c[42,0],c[43,0]))
        stripes*=mix(c[45,:3],c[46,:3],stripe(v,c[47,0],c[48,0],c[49,0],c[44,1]))
        stripes*=mix(c[50,:3],c[51,:3],stripe(v,c[52,0],c[53,0],c[54,0],c[44,1]))
        color=(color+s[2]*env*c[35,:3]+stripes)*c[55,0];gain=c[56,0];alpha=c[57,0]
    elif variant==20:
        color=a[0]*c[6,:3]+a[1]*c[7,:3]+a[2]*c[15,:3]*(c[13,:3]+c[14,:3]*env[0])
        v=y*c[22,1]+c[22,3]
        stripes=mix(c[17,:3],c[18,:3],stripe(y,c[19,0],c[20,0],c[21,0]))
        stripes*=mix(c[23,:3],c[24,:3],stripe(v,c[25,0],c[26,0],c[27,0],c[22,1]))
        stripes*=mix(c[28,:3],c[29,:3],stripe(v,c[30,0],c[31,0],c[32,0],c[22,1]))
        color=(color+c[16,:3]*stripes)*c[33,0];gain=c[34,0];alpha=c[35,0]
    elif variant==21:
        color=a[0]*c[6,:3]*c[7,0];coverage=s[1]*c[8,0];gain=c[9,0];alpha=c[10,0]
    elif variant in (22,23):
        value=np.array([.2,.3,.4,.5])*(c[8] if variant==23 else 1)
        value[:3]*=c[14 if variant==23 else 9,0]
        result=np.zeros((*uv.shape[:2],4));result[...,:3]=value[:3]*value[3]
        return result
    elif variant==24:
        value=(c[12]+c[13]*a[0]+c[14])*band(x,c[15])[...,None]*band(y,c[16])[...,None]
        value[...,:3]*=c[17,0]
        result=np.zeros((*uv.shape[:2],4));result[...,:3]=value[...,:3]*value[...,3,None]
        return result
    elif variant==25:
        radius=sat(np.linalg.norm(uv-c[17,:2],axis=-1)*c[19,0]+c[19,1])
        color=a[1]*mix(c[11,:3],c[12,:3],radius)+a[0]*c[10,:3]
        radius=sat(np.linalg.norm(uv-c[31,:2],axis=-1)*c[33,0]+c[33,1])
        color+=env*a[2]*mix(c[25,:3],c[26,:3],radius)
        color*=c[9,:3]*c[34,0];gain=c[35,0];alpha=c[36,0]
    elif variant in (26,27):
        # Constant mask .25; independently transcribed native PS arithmetic.
        clamp=lambda v,b,p:sat(np.minimum((v-b)*p[2]+p[0],(v-b)*p[3]+p[1]))
        r,g,b=vc;overlap=r*g+r*b+g*b+b*(1-r)*(1-g)
        green=g*(1-r)*(1-b);red=r*(1-g)*(1-b)
        if variant==26:
            noise=sat((.75*c[11,0]+.0625)*sat(c[18,0]*(1-band(y,c[19]))))*.0625*c[24,0]
            value=noise[...,None]+c[9]*sat(c[8,0]+c[8,1])
            scan=sat((.75*c[11,0]+.0625)*c[34,0])*clamp(band(y,c[31]),c[32,0],c[33])
            scan=clamp(scan-band(y*c[42,1]+c[42,3],c[43]),c[44,0],c[45])
            scan*=sat(.75*c[26,0]*c[27,0]+c[27,1])*sat(.75*c[29,0]*c[30,0]+c[30,1])*clamp(0,c[32,0],c[47])
            value=(value*r+(scan*green)[...,None]+c[48]*overlap)*c[49]*c[50,0];value[...,:3]*=c[51,0]
        else:
            scan=sat((.0625+.25*c[17,0])*c[15,0])*clamp(band(y,c[12]),c[13,0],c[14])
            scan=clamp(scan-band(y*c[22,1]+c[22,3],c[23]),c[24,0],c[25])*clamp(0,c[13,0],c[27])
            stroke=clamp(band(y,c[8]),c[9,0],c[10])*c[11,0]
            value=((scan*green+stroke*red)[...,None]+c[28]*overlap)*c[29];value[...,:3]*=c[30,0]
        result=np.zeros((*uv.shape[:2],4));result[...,:3]=value[...,:3]*value[...,3,None];return result
    elif variant==28:
        assert c[9,0]==0,'Nonneutral dither requires separate stochastic acceptance'
        value=c[6]*c[7];result=np.zeros((*uv.shape[:2],4))
        if sat(s[2]*7.96875)>=c[8,0]:result[...,:3]=value[:3]*value[3]
        return result
    elif variant==29:
        import colorsys
        value=sat(np.array([.2,.3,.4,.5])**5*c[4,0]*c[5]+c[4,1]*c[5])
        h,saturation,brightness=colorsys.rgb_to_hsv(*value[:3]);rgb=colorsys.hsv_to_rgb(sat(h+c[6,0]),sat(saturation+c[7,0]),sat(brightness+c[8,0]))
        value[:3]=rgb;value=np.clip(value,c[9,0],c[10,0]);value[:3]*=c[11,0]
        result=np.zeros((*uv.shape[:2],4));result[...,:3]=value[:3]*value[3];return result
    elif variant==30:
        value=(np.array([.25,.25,.25,1])*c[18]+c[19])*c[12,0]+np.clip(.2*c[11,1]+c[11,0],c[9,0],c[10,0])
        value[:3]*=c[24,0];value[3]*=c[25,0]
        result=np.zeros((*uv.shape[:2],4));result[...,:3]=value[:3]*value[3];return result
    elif variant in (31,32,33,34,35):
        result=np.ones((*uv.shape[:2],4));visible=np.ones(uv.shape[:2],bool)
        if variant==31:
            assert c[6,0]==0
            color=c[0,:3];emission=np.zeros(3);visible[:]=.5>=c[5,0]
        elif variant==32:
            assert c[22,0]==0
            tex=uv*c[17,:2]+c[17,2:]
            visible=1-sat(np.linalg.norm(tex-c[18,:2],axis=-1)*c[20,0]+c[20,1])>=c[21,0]
            v=y*c[5,1]+c[5,3]
            color=mix(c[0,:3],c[1,:3],stripe(y,c[2,0],c[3,0],c[4,0]))
            color*=mix(c[6,:3],c[7,:3],stripe(v,c[8,0],c[9,0],c[10,0],c[5,1]))*mix(c[11,:3],c[12,:3],stripe(v,c[13,0],c[14,0],c[15,0],c[5,1]))
            color*=c[16,:3];emission=(sat(.25*c[26,0]+c[26,1])*c[27,:3]+.25*c[28,:3])*c[29,:3]
        elif variant in (33,34):
            r=sat(np.linalg.norm(uv-c[6,:2],axis=-1)*c[8,0]+c[8,1]);color=mix(c[0,:3],c[1,:3],r)+sat(a*a*c[11,0]+c[11,1])
            r=sat(np.linalg.norm(uv-c[18,:2],axis=-1)*c[20,0]+c[20,1]);color*=mix(c[12,:3],c[13,:3],r)*c[21,:3]
            emission=c[24,:3]
            if variant==34:
                v=y*c[31,1]+c[31,3]
                stripes=mix(c[32,:3],c[33,:3],stripe(v,c[34,0],c[35,0],c[36,0],c[31,1]))*mix(c[37,:3],c[38,:3],stripe(v,c[39,0],c[40,0],c[41,0],c[31,1]))
                stripes*=mix(c[26,:3],c[27,:3],stripe(y,c[28,0],c[29,0],c[30,0]))
                emission=((stripes*c[25,:3]+sat(.25*c[44,0]+c[44,1])*c[42,:3]+.25*c[45,:3])*vc[0]+c[24,:3])*c[46,0]
        else:
            color=c[0,:3]*.2+c[3,:3]+c[4,:3]*min(1,sat(c[1,0]+c[1,1])**c[2,0])+env*sat(c[10,0]+c[10,1])
            emission=c[13,:3]*sat(.25*c[21,1]+c[21,0])
        result[...,:3]=color+emission/np.maximum(1,np.max(emission,axis=-1,keepdims=True));result[~visible]=0;return result
    else:raise ValueError(variant)
    result=np.zeros((*uv.shape[:2],4));result[...,:3]=color*gain*coverage*gain;result[...,3]=coverage*gain*sat(alpha)
    return result


def run(roots,out):
    ctx=moderngl.create_standalone_context(require=330)
    vert='''#version 150
in vec2 position;uniform vec4 InputTangent;out vec2 texCoord;out vec3 viewPosition;out vec3 viewNormal;out vec4 vertexTangent;
void main(){texCoord=position*.5+.5;viewPosition=vec3(0,0,-1);viewNormal=vec3(0,0,1);vertexTangent=InputTangent;gl_Position=vec4(position,0,1);}
'''
    p=ctx.program(vertex_shader=vert,fragment_shader=__import__('native_glsl').load(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core/d2_lens_radial_cube.fsh')))
    textures=[]
    for i in range(11):
        value=[.2,.3,.4,.5] if i==0 else [.5,.5,1,1] if i==7 else [.25,.35,.45,.1] if i==8 else [.25,.25,.25,1]
        t=ctx.texture((1,1),4,np.array(value,'f4').tobytes(),dtype='f4');t.use(i);textures.append(t)
        if f'Sampler{i}' in p:p[f'Sampler{i}']=i
    p['Srgb']=(0,0);p['CameraToWorld'].write(np.eye(4,dtype='f4').tobytes())
    vao=ctx.simple_vertex_array(p,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    fbo=ctx.simple_framebuffer((16,16),components=4,dtype='f4');fbo.use()
    y,x=np.mgrid[:16,:16];uv=np.stack([(x+.5)/16,(y+.5)/16],axis=-1);cases=[]
    for root in roots:
        data=json.loads((_project_path(Path(root)/'converted/source_lens_runtime.json')).read_text())
        for l in data['layers']:
            if l.get('gear_variant') not in range(17,36):continue
            p['InputTangent']=(-.6,.2,.6,1) if l['gear_variant'] in (26,27,34) else (1,0,0,1)
            for name,value in [('FlowSrgb',(0,0,0)),('FlowWrap1',(1,1)),('FlowWrap2',(1,1)),('FlowWrap3',(1,1))]:p[name]=value
            for aim,ammo,time in [(0,0,0),(.5,5,.37),(1,30,1.23)]:
                cb=np.asarray(l['cbuffer'],float).copy();inputs={'79FD498A':[aim]*4,'32CC5402':[ammo]*4,'9F7F13A9':[30]*4,'64590948':[1]*4,
                    '1:0:float':time,'1:1:float':time}
                for k,v in l['dynamic_constants'].items():cb[int(k)]=v[round(aim*1000)]
                for field in ['object_constants','time_constants']:
                    for k,v in l.get(field,{}).items():cb[int(k)]=evaluate(v,inputs)
                for i,c in enumerate(cb):
                    if f'Cb{i}' in p:p[f'Cb{i}']=c
                p['ProgramMode']=7+l['gear_variant'];fbo.clear();vao.render(mode=moderngl.TRIANGLE_STRIP)
                got=np.frombuffer(fbo.read(components=4,dtype='f4'),np.float32).reshape(16,16,4)
                want=reference(l['gear_variant'],cb,uv);error=float(abs(got-want).max());relative=float(np.max(abs(got-want)/(1+abs(want))))
                assert relative<2e-5,(l['material'],aim,error,relative,got[0,0],want[0,0])
                cases.append(dict(material=l['material'],variant=l['gear_variant'],aim=aim,ammo=ammo,time=time,max_error=error,max_normalized_error=relative))
    assert {x['variant'] for x in cases}==set(range(17,36))
    result=dict(status='passed',renderer=ctx.info['GL_RENDERER'],cases=cases,scope=__doc__)
    _project_path(Path(out)).write_text(json.dumps(result,indent=2));print('REQUESTED_OPTICS_GPU_OK',len(cases),max(x['max_error'] for x in cases))
    return result


if __name__=='__main__':
    import argparse
    p=argparse.ArgumentParser();p.add_argument('roots',nargs='+');p.add_argument('--out',required=True);a=p.parse_args();run(a.roots,a.out)
