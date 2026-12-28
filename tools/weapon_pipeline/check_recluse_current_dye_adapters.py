"""Compare actual Java and staged GPU producers against current source DXBC outputs."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib, json, subprocess, sys
from pathlib import Path
import numpy as np
from audit_recluse_current_dye import ROOT, read
from source_dye_presets import FIELDS
from recluse_current_dye_resources import SHADER, stage

def main():
    report=_project_path(ROOT/'build/recluse-dye-current-20261009/numeric');rows=read(report/'inputs.json');native=read(report/'native.json')
    source_report=read(report/'report.json');assert source_report['status']=='passed'
    cp=(_project_path(ROOT/'build/animation-system-checks/classpath.txt')).read_text().strip();classes=report/'java-classes'
    jdk=_project_path(Path('C:/Program Files/Eclipse Adoptium/jdk-21.0.12.8-hotspot/bin'))
    sources=['src/main/java/com/atlanticpho/destiny2mod/client/shader/NativeDyeSynth.java','src/main/java/com/atlanticpho/destiny2mod/client/shader/NativeDyeDecals.java',
        'src/main/java/com/atlanticpho/destiny2mod/client/shader/NativeDyeFields.java',
        'src/main/java/com/atlanticpho/destiny2mod/client/render/NativeMaterialTime.java','tools/weapon_pipeline/NativeDyeProbe.java']
    subprocess.run([str(jdk/'javac.exe'),'-proc:none','-cp',cp,'-d',str(classes),*[str(_project_path(ROOT/s)) for s in sources]],check=True)
    for mode in ('shade','material'):
        subprocess.run([str(jdk/'java.exe'),'-cp',str(classes)+';'+cp,'NativeDyeProbe',mode,str(report/'inputs.json'),str(report/('java-'+mode+'.json'))],check=True)
    java=read(report/'java-shade.json');indices=read(report/'java-material.json')
    resource_root=_project_path(ROOT/'build/recluse-dye-current-20261009/resources');stage(resource_root)
    producer=(resource_root/SHADER).read_text();packing=(_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/include/destiny2_native_gbuffer.glsl')).read_text()
    sys.path.insert(0,str(_project_path(ROOT/'build/native-screen-python')));import moderngl
    ctx=moderngl.create_standalone_context(require=330)
    prefix='''#version 330
uniform sampler2D Sampler0,Sampler3,Sampler4,Sampler5,Sampler6,Sampler8,Sampler9,Sampler10;
uniform vec4 A,G,N,D,DN,R0,R1,R2,R3;
uniform int Part,NativeDye,Legacy;
vec3 linearColor(vec3 c){return mix(c/12.92,pow((c+.055)/1.055,vec3(2.4)),step(vec3(.04045),c));}
layout(location=0) out vec4 ColorCode;layout(location=1) out vec4 NormalRough;layout(location=2) out vec4 Material;
'''
    program=ctx.program(vertex_shader='''#version 330
void main(){vec2 p=vec2(float(gl_VertexID&1)*2.-1.,float(gl_VertexID>>1)*2.-1.);gl_Position=vec4(p,0,1);}
''',fragment_shader=prefix+packing+producer+'''
void main(){vec3 c,n;float r,m,a,i,e;
if(Legacy==1)nativeDyeProducer(A,G,N,D,DN,0,Part,R0,R1,R2,c,n,r,m,a,i,e);
else nativeDyeProducer(A,G,N,D,DN,0,Part,R0,R1,R2,R3,c,n,r,m,a,i,e);
ColorCode=vec4(c,e);NormalRough=vec4(n,r);Material=vec4(m,a,i,1);}
''')
    vao=ctx.vertex_array(program,[]);fbo=ctx.framebuffer([ctx.texture((4,4),4,dtype='f4') for _ in range(3)]);fbo.use();cases=[];default_equal=True
    def draw():
        vao.render(moderngl.TRIANGLE_STRIP,vertices=4)
        return [np.frombuffer(fbo.read(attachment=i,components=4,dtype='f4'),np.float32).reshape(4,4,4)[2,2].copy() for i in range(3)]
    for index,(row,expected,j,m) in enumerate(zip(rows,native,java,indices)):
        original=np.asarray(expected);v=original[1,:3]-.5;radius=np.linalg.norm(v);normal=v/radius;smooth=np.clip((radius-.375)*8,0,1)
        j=np.array(j);fields=np.array([row['fields'][name] for name in FIELDS]*3,np.float32)
        program['DyeFields'].write(fields.tobytes())
        for key,value in [('A',row['albedo']),('G',row['gs']),('N',row['normal']),('D',row['detail']),('DN',row['detail_normal'])]:program[key].value=value
        light=row['emission'];program['Part'].value=0 if row['prefix']=='Primary' else 1
        program['R0'].value=(*row['decode'],light['mask_power'],light['gain']);program['R1'].value=(2,0,0,0)
        program['R2'].value=(1,1,1,row['base_index']);program['R3'].value=(*row['base_metallic_scale_bias'],0,0);program['Legacy'].value=0
        gpu=draw();rough=np.clip(1-smooth,.05,1)
        error=dict(java_color=float(abs(j[0,:3]-original[0,:3]).max()),java_normal=float(abs(j[1,:2]*2-1-normal[:2]).max()),
            java_smooth=float(abs(j[2,0]-smooth)),java_emission=float(abs(j[4,3]-original[2,1])),
            java_metal_byte=abs(((m>>8)&255)-int(np.floor(np.clip(original[2,0],0,1)*255+.5))),
            java_index_byte=abs(((m>>16)&255)-int(np.floor(np.clip(original[0,3],0,1)*255+.5))),
            gpu_color_code=float(abs(gpu[0]-np.r_[original[0,:3],original[2,1]]).max()),
            gpu_normal_rough=float(abs(gpu[1]-np.r_[normal,rough]).max()),
            gpu_metal_ao=float(abs(gpu[2][:2]-np.r_[np.clip(original[2,0],0,1),row['gs'][0]]).max()),
            gpu_index=float(abs(gpu[2][2]-np.clip(original[0,3],0,1))))
        program['R3'].value=(7.96875,0,0,0);explicit=draw();program['Legacy'].value=1;legacy=draw()
        default_equal=default_equal and all(np.array_equal(a,b) for a,b in zip(explicit,legacy))
        cases.append(dict(case=index,slot=row['slot'],alpha=row['gs'][3],errors=error))
    maximum={k:max(r['errors'][k] for r in cases) for k in cases[0]['errors']}
    result=dict(status='passed' if max(maximum.values())<2e-5 and default_equal else 'failed',cases=len(cases),max_error=maximum,
        default_legacy_gpu_bitwise_equal=default_equal,gpu=ctx.info['GL_RENDERER'],producer_sha256=hashlib.sha256(producer.encode()).hexdigest(),
        current_source_sha256=source_report['pixel_sha256'],java_sources={s:hashlib.sha256((_project_path(ROOT/s)).read_bytes()).hexdigest() for s in sources},
        scope='Latest source DXBC vs actual Java CPU and staged complete GPU material producers; default-overload compatibility at all 132 cases',results=cases)
    (report/'adapter-report.json').write_text(json.dumps(result,indent=2));print(json.dumps({k:result[k] for k in ('status','cases','max_error','default_legacy_gpu_bitwise_equal')}));ctx.release()
    if result['status']!='passed':raise SystemExit(1)
if __name__=='__main__':main()
