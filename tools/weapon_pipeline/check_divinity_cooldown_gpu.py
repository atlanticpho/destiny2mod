"""Full latest 80CFFE7E PS candidate versus unmodified original DXBC.

This does not prove art-object parent registrations or authorize production
activation. Both APIs use exact original mip images and explicit scene inputs.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import sys, struct
from pathlib import Path
import numpy as np
from PIL import Image
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'tools/tests')),str(_project_path(ROOT/'build/native-screen-python'))]
from native_d3d_oracle import Oracle
from check_native_dye import compile_vs
from source_motion import read,write,sha
from reticle_material import decode,evaluate
import moderngl

GLSL='''#version 150
uniform sampler2D Source4,Source5,Source6,Atmosphere,Scene;
uniform sampler3D Volume;
uniform vec4 C[17];uniform vec3 World,Camera;
uniform vec2 SceneScale;uniform vec4 Exposure;
in vec2 UV;out vec4 fragColor;
void main(){
 vec4 v=texture(Source5,UV*C[12].xy+C[12].zw,-0.5)*C[13].x+C[13].y;
 float n=texture(Source6,UV*C[14].xy+C[14].zw,-0.5).x*C[15].x+C[15].y;
 v*=n;
 vec4 a=(texture(Source4,UV*C[10].xy+C[10].zw,-0.5)*C[11].x+C[11].y)*C[9];v*=a;
 vec3 d=World-Camera;float len=length(d);
 float nearDist=max(0.0,C[8].x*0.75);
 vec2 at=vec2(sqrt(clamp((len-nearDist)*0.00002,0.0,1.0)),d.z/len*0.5+0.5);
 vec3 fog=textureLod(Atmosphere,at,0.0).rgb;
 v.a*=dot(fog,vec3(0.300000012,0.589999974,0.109999999));
 v.rgb*=C[16].x*Exposure.w*Exposure.x;
 vec3 q=vec3(SceneScale*gl_FragCoord.xy,sqrt(min(1.0,len*0.015625)));
 float depth=textureLod(Volume,q,0.0).x;
 float scene=textureLod(Scene,q.xy,0.0).a;
 v.a*=depth*(scene-1.0)+1.0;
 fragColor=vec4(v.rgb*v.a,v.a*clamp(C[3].x,0.0,1.0));
}'''

def main():
    root=_project_path(Path('E:/A1/weapons/workbench/4103414242/runs/latest_20261007_4103414242'))
    folder=_project_path(root/'source/lens_effects/materials')
    mat=next(m for m in read(folder/'materials.json') if m['material']=='80CFFE7E')
    stage=dict(mat['stages']['Pixel']);stage['tfx_bytecode']=stage['bytecode'];vm=decode(stage)
    if vm['status']!='decoded':raise ValueError('Source material VM changed')
    ctx=moderngl.create_standalone_context(require=330)
    gl=ctx.program(vertex_shader='''#version 150
in vec2 position;uniform vec2 UVCenter,UVScale;out vec2 UV;
void main(){UV=UVCenter+position*UVScale;gl_Position=vec4(position,0,1);}''',fragment_shader=GLSL)
    vao=ctx.simple_vertex_array(gl,ctx.buffer(np.array([-1,-1,1,-1,-1,1,1,1],'f4').tobytes()),'position')
    fbo=ctx.simple_framebuffer((4,4),components=4,dtype='f4');fbo.use()
    vs=compile_vs('''cbuffer cb4:register(b4){float4 C[8];};
struct O{float4 n:TEXCOORD0;float4 t:TEXCOORD1;float4 b:TEXCOORD2;float4 uv:TEXCOORD3;float3 world:TEXCOORD4;float4 p:SV_POSITION;};
O main(float4 a:TEXCOORD0,uint id:SV_VertexID){O o;o.p=float4(float2((float)(id&1)*2-1,(float)(id>>1)*2-1),0,1);o.n=float4(0,0,1,1);o.t=float4(1,0,0,0);o.b=float4(0,1,0,0);o.uv=float4(C[3].xy+float2(o.p.x,-o.p.y)*C[3].zw,0,0);o.world=C[4].xyz;return o;}''')
    source={};texture_proof=[]
    for unit,slot in enumerate((4,5,6)):
        entry=next(t for t in stage['textures'] if t['slot']==slot);images=[]
        for mip in entry['native_mips']['levels']:
            path=_project_path(Path(mip['file']));image=np.asarray(Image.open(path).convert('RGBA'),'f4')/255
            if entry['srgb']:image[...,:3]=np.where(image[...,:3]>.04045,((image[...,:3]+.055)/1.055)**2.4,image[...,:3]/12.92)
            images.append(image);texture_proof.append(dict(slot=slot,mip=mip['mip'],sha256=sha(path.read_bytes())))
        h,w,_=images[0].shape;texture=ctx.texture((w,h),4,images[0].tobytes(),dtype='f4');texture.build_mipmaps(0,len(images)-1)
        for level,image in enumerate(images[1:],1):texture.write(image.tobytes(),level=level)
        texture.filter=(moderngl.LINEAR_MIPMAP_LINEAR,moderngl.LINEAR);texture.repeat_x=texture.repeat_y=True;texture.use(unit)
        gl[f'Source{slot}']=unit;source[slot]={'native_mips':images}
    atmosphere=ctx.texture((1,1),4,dtype='f4');atmosphere.use(3);gl['Atmosphere']=3
    scene=ctx.texture((1,1),4,dtype='f4');scene.use(4);gl['Scene']=4
    volume=ctx.texture3d((1,1,1),4,dtype='f4');volume.use(5);gl['Volume']=5
    sampler=struct.pack('<4IfII6f',21,1,1,1,-.5,1,1,0,0,0,0,0,16)
    clamp=struct.pack('<4IfII6f',20,3,3,3,-.5,1,1,0,0,0,0,0,16)
    out=_project_path(ROOT/'build/weapon-visual-repair-20261008/divinity-scope-native');out.mkdir(parents=True,exist_ok=True)
    (out/'80CFFE7E-candidate.fsh').write_text(GLSL,encoding='utf-8')
    rows=[];oracle=Oracle()
    try:
        for cooldown in (0,.1,.4,.7,1):
          for seconds in (0,.17,2.5,17):
            cb=np.asarray(stage['cbuffer'],'f4')
            inputs={'1BB3068B':[cooldown]*4,'1:0:float':seconds,'1:1:float':seconds,
                    'global_channel:25':[0]*4}
            for slot,output in vm['outputs'].items():cb[int(slot)]=evaluate(output['expression'],inputs)
            gl['C'].write(cb.tobytes())
            for scale in (0,.0078125,.125):
              for uv in ((.2,.3),(.5,.5),(.73,.61)):
                for context in (0,1):
                    p=np.zeros((8,4),'f4');p[3]=[*uv,scale,scale];p[4,:3]=[.2,.4,1.5]
                    camera=np.array([0,0,-1.],'f4');fog=[1,1,1,1] if context==0 else [.7,.4,.9,1]
                    exposure=[1,0,0,1] if context==0 else [.6,0,0,1.7]
                    vol=[0,0,0,0] if context==0 else [.35,0,0,0];sc=[0,0,0,1] if context==0 else [0,0,0,.8]
                    cb12=np.zeros((15,4),'f4');cb12[14,:3]=camera;cb12[12,2:]=.25
                    cb13=np.zeros((2,4),'f4');cb13[1]=exposure
                    native=oracle.draw(vs,(folder/'80CFFE7E_Pixel.bin').read_bytes(),np.zeros((1,1,4),'f4'),{4:p},
                        {0:cb,12:cb12,13:cb13},{},size=(4,4),scene_textures={**source,15:fog,20:sc,21:np.array(vol,'f4').reshape(1,1,1,4)},scene_samplers={1:clamp,2:clamp,3:sampler})[2,2]
                    gl['UVCenter']=uv;gl['UVScale']=(scale,scale);gl['World']=p[4,:3];gl['Camera']=camera;gl['SceneScale']=(.25,.25);gl['Exposure']=exposure
                    atmosphere.write(np.array(fog,'f4').tobytes());scene.write(np.array(sc,'f4').tobytes());volume.write(np.array(vol,'f4').tobytes())
                    fbo.clear();vao.render(moderngl.TRIANGLE_STRIP);actual=np.frombuffer(fbo.read(components=4,dtype='f4'),'f4').reshape(4,4,4)[2,2]
                    rows.append(dict(cooldown=cooldown,time=seconds,uv=uv,uv_gradient=scale,scene=context,source=native.tolist(),candidate=actual.tolist(),max_error=float(abs(native-actual).max())))
    finally:oracle.close()
    maximum=max(row['max_error'] for row in rows)
    nonzero=sum(max(row['source'])>1e-6 for row in rows)
    result=dict(status='passed' if maximum<.001 and nonzero>0 else 'failed',scope=__doc__,max_error=maximum,cases=rows,
        source_pixel_sha256=sha((folder/'80CFFE7E_Pixel.bin').read_bytes()),source_vertex_sha256=sha((folder/'80CFFE7E_Vertex.bin').read_bytes()),
        candidate_shader_sha256=sha(GLSL.encode('utf-8')),native_mip_images=texture_proof,complete_pixel_program_tested=True,
        nonzero_cases=nonzero,global_channel_25='explicit zero MC adapter, original scene producer not executed',
        original_vertex_program_tested=False,art_parent_registration_proved=False,runtime_enabled=False,
        tolerance='absolute .001; original 3 source texture mip chains, sRGB, -0.5 sampler bias, wrap and blend-ready premultiplication')
    write(out/'80CFFE7E-original-ps-gpu.json',result);print(result['status'],len(rows),maximum)
    if result['status']!='passed':raise SystemExit(1)

if __name__=='__main__':main()
