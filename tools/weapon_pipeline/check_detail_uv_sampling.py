"""Couple actual exported UV1 and nontrivial transforms to the shipped GPU sampler.

An asymmetric texture exposes flipped V, preview offsets and transform order.
The reference is an independent top-origin D3D bilinear/wrap implementation.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import argparse,json,sys,hashlib
from pathlib import Path
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
import moderngl

def reference(texture,uv,srgb):
    h,w=texture.shape[:2];p=uv*np.array([w,h])-.5
    lo=np.floor(p).astype(int);f=p-lo
    def at(dx,dy):
        v=texture[(lo[1]+dy)%h,(lo[0]+dx)%w].astype(float)
        if srgb:v[:3]=np.where(v[:3]<=.04045,v[:3]/12.92,((v[:3]+.055)/1.055)**2.4)
        return v
    return (at(0,0)*(1-f[0])+at(1,0)*f[0])*(1-f[1])+(at(0,1)*(1-f[0])+at(1,1)*f[0])*f[1]

def run(evidence,output):
    rows=json.loads(_project_path(Path(evidence)).read_text(encoding='utf-8-sig'))
    source=(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/include/destiny2_native_dye.glsl')).read_text()
    sampling=source[:source.index('vec4 dyeDiffuse')]
    ctx=moderngl.create_standalone_context(require=330)
    p=ctx.program(vertex_shader='''#version 330
void main(){gl_Position=vec4(float(gl_VertexID&1)*2.-1.,float(gl_VertexID>>1)*2.-1.,0,1);}''',fragment_shader='''#version 330
uniform sampler2D Input;uniform vec2 UV;uniform vec4 Transform;uniform int NativeDye;uniform bool Srgb;
vec3 linearColor(vec3 c){return mix(c/12.92,pow((c+.055)/1.055,vec3(2.4)),step(vec3(.04045),c));}
out vec4 Color;
'''+sampling+'''void main(){Color=dyeDetail(Input,UV*Transform.xy+Transform.zw,Srgb);}''')
    image=np.random.default_rng(1729).random((11,17,4),dtype=np.float32)
    tex=ctx.texture((17,11),4,image.tobytes(),dtype='f4');tex.use(0)
    fbo=ctx.simple_framebuffer((2,2),components=4,dtype='f4');fbo.use();vao=ctx.vertex_array(p,[])
    transforms=[(1,1,0,0),(2.3,.7,.12,-.31),(-.5,1.9,.7,.23)]
    maximum=0;count=0
    for row in rows:
        uv=np.array(row['uv1'],np.float32)
        for v in uv[np.linspace(0,len(uv)-1,min(8,len(uv)),dtype=int)]:
            for t in transforms:
                for mode in (2,3):
                    p['UV'].value=tuple(v);p['Transform'].value=t;p['NativeDye'].value=mode
                    transformed=v*np.array(t[:2],np.float32)+np.array(t[2:],np.float32)
                    if mode==2:transformed[1]=1-transformed[1]
                    for srgb in (False,True):
                        p['Srgb'].value=srgb;vao.render(moderngl.TRIANGLE_STRIP,vertices=4)
                        actual=np.frombuffer(fbo.read(components=4,dtype='f4'),np.float32).reshape(2,2,4)[0,0]
                        maximum=max(maximum,float(abs(actual-reference(image,transformed,srgb)).max()));count+=1
    report=dict(status='passed' if maximum<5e-5 else 'failed',cases=count,max_error=maximum,
                evidence_sha256=hashlib.sha256(_project_path(Path(evidence)).read_bytes()).hexdigest(),
                producer_sha256=hashlib.sha256(source.encode()).hexdigest(),
                scope='Actual source UV1, detail transforms, sRGB-before-bilinear, wrap and legacy/native V conventions; not scene lighting')
    _project_path(Path(output)).write_text(json.dumps(report,indent=2));ctx.release();print(report)
    if report['status']!='passed':raise SystemExit(1)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('evidence');p.add_argument('output');a=p.parse_args();run(a.evidence,a.output)
