"""Compare the shipped complete GPU dye producer with unchanged original Gear DXBC fixtures."""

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
from source_dye_presets import FIELDS

def main():
    source=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/include')
    producer=(source/'destiny2_native_dye.glsl').read_text(encoding='utf-8')
    packing=(source/'destiny2_native_gbuffer.glsl').read_text(encoding='utf-8')
    fixtures=_project_path(ROOT/'build/requested-weapons-20261006/dye-numeric')
    inputs=json.loads((fixtures/'inputs.json').read_text(encoding='utf-8'))
    native=json.loads((fixtures/'native.json').read_text(encoding='utf-8'))
    ctx=moderngl.create_standalone_context(require=330)
    prefix='''#version 330
uniform sampler2D Sampler0,Sampler3,Sampler4,Sampler5,Sampler6,Sampler8,Sampler9,Sampler10;
uniform vec4 A,G,N,D,DN,R0,R1,R2;
uniform int Part,NativeDye;
vec3 linearColor(vec3 c){return mix(c/12.92,pow((c+.055)/1.055,vec3(2.4)),step(vec3(.04045),c));}
layout(location=0) out vec4 ColorCode;
layout(location=1) out vec4 NormalRough;
layout(location=2) out vec4 Material;
'''
    program=ctx.program(vertex_shader='''#version 330
void main(){vec2 p=vec2(float(gl_VertexID&1)*2.-1.,float(gl_VertexID>>1)*2.-1.);gl_Position=vec4(p,0,1);}
''',fragment_shader=prefix+packing+producer+'''
void main(){vec3 c,n;float r,m,a,i,e;nativeDyeProducer(A,G,N,D,DN,0,Part,R0,R1,R2,c,n,r,m,a,i,e);
ColorCode=vec4(c,e);NormalRough=vec4(n,r);Material=vec4(m,a,i,1);}
''')
    vao=ctx.vertex_array(program,[]);fbo=ctx.framebuffer([ctx.texture((4,4),4,dtype='f4') for _ in range(3)]);fbo.use();rows=[]
    for case,(src,expected) in enumerate(zip(inputs,native)):
        fields=np.array([src['fields'][name] for name in FIELDS]*3,np.float32)
        program['DyeFields'].write(fields.tobytes())
        for key,value in [('A',src['albedo']),('G',src['gs']),('N',src['normal']),('D',src['detail']),('DN',src['detail_normal'])]:program[key].value=value
        light=src['emission'];program['Part'].value=0 if src['prefix']=='Primary' else 1
        program['R0'].value=(*src['decode'],light['mask_power'],light['gain'])
        program['R1'].value=(2,0,0,0);program['R2'].value=(1,1,1,0)
        vao.render(moderngl.TRIANGLE_STRIP,vertices=4)
        got=[np.frombuffer(fbo.read(attachment=i,components=4,dtype='f4'),np.float32).reshape(4,4,4)[2,2] for i in range(3)]
        expected=np.array(expected);v=expected[1,:3]-.5;radius=np.linalg.norm(v);normal=v/radius
        rough=np.clip(1-np.clip((radius-.375)*8,0,1),.05,1)
        errors={'color_code':float(abs(got[0]-np.r_[expected[0,:3],expected[2,1]]).max()),
                'normal_roughness':float(abs(got[1]-np.r_[normal,rough]).max()),
                'metal_ao':float(abs(got[2][:2]-np.r_[expected[2,0],src['gs'][0]]).max()),
                # MC's normalized material map stores the source -1 sentinel as zero.
                'material_index':float(abs(got[2][2]-np.clip(expected[0,3],0,1)))}
        rows.append(dict(case=case,errors=errors))
    maximum=max(max(row['errors'].values()) for row in rows)
    report=dict(status='passed' if maximum<2e-5 else 'failed',max_error=maximum,cases=rows,gpu=ctx.info['GL_RENDERER'],
                producer_sha256=hashlib.sha256(producer.encode()).hexdigest(),reference='96 unchanged original common Gear DXBC outputs from check_native_dye.py',
                scope='Complete production GPU material algebra including wear, detail, normal, smoothness, metal, material index, MRT color/emission; sampling and MC scene lighting tested separately')
    out=_project_path(ROOT/'build/weapon-followup-20261006/full-dye-gpu.json');out.write_text(json.dumps(report,indent=2),encoding='utf-8')
    print(report['status'],len(rows),maximum);ctx.release()
    if report['status']!='passed':raise SystemExit(1)

if __name__=='__main__':main()
