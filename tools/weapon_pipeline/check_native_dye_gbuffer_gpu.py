"""Production dynamic dye MRT packing versus the original common Gear DXBC fixtures.

This checks the shipped shared GLSL includes; Minecraft lighting and same-pose
client visibility remain separate acceptance boundaries.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib,json,sys
from pathlib import Path
import numpy as np

ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')))
import moderngl

def main():
 d=_project_path(ROOT/'build/requested-weapons-20261006/dye-numeric')
 inputs=json.loads((d/'inputs.json').read_text());java=json.loads((d/'java.json').read_text());native=json.loads((d/'native.json').read_text())
 inc=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/include')
 producer=(inc/'destiny2_native_gbuffer.glsl').read_text()
 consumer=(inc/'destiny2_native_lighting.glsl').read_text()
 ctx=moderngl.create_standalone_context(require=430)
 p=ctx.program(vertex_shader='''#version 430
void main(){vec2 p=vec2(float(gl_VertexID&1)*2.-1.,float(gl_VertexID>>1)*2.-1.);gl_Position=vec4(p,0,1);}
''',fragment_shader='''#version 430
uniform vec3 RawColor,RawEmission;
uniform float SourceAo;
layout(location=0) out vec4 ColorCode;
layout(location=1) out vec4 Glow;
'''+producer+consumer+'''
void main(){vec3 c;float e;nativeDyeGbuffer(RawColor,RawEmission,SourceAo,c,e);ColorCode=vec4(c,e);Glow=vec4(c*nativeGbufferEmission(e),1);}
''')
 vao=ctx.vertex_array(p,[]);f=ctx.framebuffer([ctx.texture((4,4),4,dtype='f4') for _ in range(2)]);f.use();rows=[]
 for i,(src,j,n) in enumerate(zip(inputs,java,native)):
  p['RawColor'].value=j[5][:3];p['RawEmission'].value=j[4][:3];p['SourceAo'].value=src['gs'][0]
  vao.render(moderngl.TRIANGLE_STRIP,vertices=4)
  got=np.frombuffer(f.read(attachment=0,components=4,dtype='f4'),np.float32).reshape(4,4,4)[2,2]
  glow=np.frombuffer(f.read(attachment=1,components=4,dtype='f4'),np.float32).reshape(4,4,4)[2,2,:3]
  expected=np.r_[n[0][:3],n[2][1]];scale=2**(np.clip(n[2][1]*2-1.00784314,0,1)*13-7)-.0078125
  rows.append(dict(case=i,producer_error=float(abs(got-expected).max()),consumer_error=float(abs(glow-np.array(n[0][:3])*scale).max())))
 maximum=max(max(v['producer_error'],v['consumer_error']) for v in rows)
 out=dict(status='passed' if maximum<2e-5 else 'failed',cases=rows,max_error=maximum,gpu=ctx.info['GL_RENDERER'],producer_sha256=hashlib.sha256(producer.encode()).hexdigest(),consumer_sha256=hashlib.sha256(consumer.encode()).hexdigest(),reference='Unmodified original common Gear DXBC MRT0/MRT2 from check_native_dye.py, source-derived raw C/E at 96 inputs',scope='Production shared GLSL producer and emission consumer; not full Minecraft lighting or same-pose visibility')
 (d/'production-gbuffer-gpu.json').write_text(json.dumps(out,indent=2),encoding='utf-8');print(out['status'],len(rows),maximum);ctx.release()
 if out['status']!='passed':raise SystemExit(1)

if __name__=='__main__':main()
