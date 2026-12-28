"""Unmodified outer beam DXBC and source VM versus runtime expressions/GLSL."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import sys,struct
from pathlib import Path
import numpy as np
ROOT=_project_path(Path(__file__)).resolve().parents[2]
sys.path[:0]=[str(_project_path(ROOT/'tools/tests')),str(_project_path(ROOT/'build/native-screen-python'))]
from native_d3d_oracle import Oracle
from check_native_dye import compile_vs
from check_projectile_kinetic_gpu import native_image
from source_motion import read,write,sha
from particle_curves import decode,Machine
from source_beam_outer import find
import moderngl

class Inputs(Machine):
    def __init__(self,p,values):super().__init__(p,{},123,host_scalars={0:values['clock'],1:values['clock']});self.values=values
    def evaluate(self,n):
        if n['op']=='beam_input':return np.full(4,self.values[n['key']])
        if n['op']=='select':
            a=self.evaluate(n['arg']);v=a[n['components']]
            return np.full(4,v[0]) if n.get('splat') else np.pad(v,(0,4-len(v)))
        return super().evaluate(n)

def source_vm(program,family,seed,values):
    m=Machine(program,{'D9C46BC4':values['aim'],'E154A1E6':0,'C99C4386':0,'9F03B41A':0},seed,{0:values['clock'],1:values['clock']})
    for bank in (1,2,4,5):
        for r in range(20):m.banks[bank,r]=np.zeros(4)
    for descriptor,key in [(0,'age'),(35,'longitudinal'),(38,'longitudinal'),(51,'beam_length')]:
        b,i=program['descriptors'][descriptor]
        if b!=255:m.banks[b,i//4][i%4]=values[key]
    m.banks[5,3][1]=values['beam_length']
    for binding in family.get('external_bindings',[]):
        b,r,c=binding['address'];m.banks[b,r][c]=binding['value']
    for stage in (7,0,1,6,2,3,4,5):m.stage(stage)
    return m

def main():
    folder=_project_path(ROOT/'build/weapon-followup-20261007/eyes/all-projectile-chains/entity_sources');out=_project_path(ROOT/'build/weapon-followup-20261008/beam')
    mats={m['material']:m for m in read(folder/'materials/materials.json')}
    vs=compile_vs('''cbuffer cb4:register(b4){float4 C[8];};struct O{float4 a:TEXCOORD0;float4 b:TEXCOORD1;float4 c:TEXCOORD2;float4 d:TEXCOORD3;float4 e:TEXCOORD4;float4 f:TEXCOORD5;float4 p:SV_POSITION;};O main(float4 attr:TEXCOORD0,uint id:SV_VertexID){O o;o.p=float4(float2((float)(id&1)*2-1,(float)(id>>1)*2-1),0,1);o.a=C[0];o.b=C[1];o.c=C[2];o.d=C[3];o.e=C[4];o.f=C[5];return o;}''')
    ctx=moderngl.create_standalone_context(require=330)
    fragment='''#version 330
uniform sampler2D Sampler0,SourceMask,SourcePalette;uniform vec2 UV;uniform vec3 ViewDelta,Tint;uniform vec4 Control,UVTransform,MaskTransform;uniform float MaskMix,PalettePhase,PaletteMaxLod;uniform int Mode;out vec4 fragColor;
'''+(_project_path(ROOT/'tools/weapon_pipeline/glsl/source_beam_core.glsl')).read_text()+'\n'+(_project_path(ROOT/'tools/weapon_pipeline/glsl/source_beam_outer.glsl')).read_text()+'''
void main(){fragColor=Mode==0?sourceBeamCore(UV,ViewDelta,Tint,Control,UVTransform,MaskMix):sourceBeamOuter(UV,ViewDelta,Tint,Control,UVTransform,MaskTransform,MaskMix,Mode,PalettePhase);}'''
    gl=ctx.program(vertex_shader='#version 330\nin vec2 p;void main(){gl_Position=vec4(p,0,1);}',fragment_shader=fragment)
    vao=ctx.simple_vertex_array(gl,ctx.buffer(np.array([[-1,-1],[1,-1],[-1,1],[1,1]],np.float32)),'p');target=ctx.texture((4,4),4,dtype='f4');fb=ctx.framebuffer([target]);fb.use()
    oracle=Oracle();checks=[];cpu=[];nonzero={}
    sampler=struct.pack('<4IfII6f',21,1,1,1,-.5,1,1,0,0,0,0,0,0);point=struct.pack('<4IfII6f',20,3,3,3,-.5,1,1,0,0,0,0,0,0)
    yy,xx=np.mgrid[:8,:8];gradient=[np.stack([(xx+1)/9,(yy+1)/9,(xx+yy+1)/17,np.ones((8,8))],2).astype(np.float32)]
    try:
        for tag in ['80CF8706','80CF84EC','80CF853D','80CF84D2','80CF8526','80CF86F5']:
            layer=read(out/(tag+'.json'));mat=mats[layer['material']];mode=layer['mode'];family=find([layer['pixel_sha256'],layer['vertex_sha256']]);program=decode((folder/'raw'/f"{layer['program']}.bin").read_bytes())
            for texture_set in ['gradient','source_mips_srgb']:
                inputs={i:gradient for i in range(3)} if texture_set=='gradient' else {t['slot']:native_image(t) for t in mat['stages']['Pixel']['textures']};textures=[]
                key=tag+'/'+texture_set;nonzero[key]=0
                for slot,name in enumerate(('Sampler0','SourceMask','SourcePalette')):
                    data=inputs.get(slot,inputs[0]);h,w,_=data[0].shape;tex=ctx.texture((w,h),4,data[0].tobytes(),dtype='f4')
                    if len(data)>1:
                        tex.build_mipmaps(0,len(data)-1)
                        for i,img in enumerate(data[1:],1):tex.write(img.tobytes(),level=i)
                    tex.filter=(moderngl.LINEAR_MIPMAP_LINEAR if len(data)>1 else moderngl.LINEAR,moderngl.LINEAR);tex.repeat_x=tex.repeat_y=not(mode==2 and slot==2);tex.use(slot);gl[name]=slot;textures.append(tex)
                for index,(clock,aim,longitudinal,age) in enumerate([(0,0,.1,0),(.12,1,.4,.24),(.71,.5,.95,.81),(1.37,0,.7,.37)]):
                    values=dict(clock=clock,aim=aim,longitudinal=longitudinal,beam_length=15,age=age);seed=(123,456,789,1357)[index];vm=source_vm(program,family,seed,values);ev=Inputs(program,values)
                    e={k:ev.evaluate(n) for k,n in layer['expression_variants'][index].items()}
                    errors={}
                    for k,b in family['bindings'].items():
                        expected=np.full(4,b) if isinstance(b,(int,float)) else np.array(b) if len(b)==4 else vm.banks[tuple(b)] if len(b)==2 else np.full(4,vm.banks[tuple(b[:2])][b[2]])
                        expected=expected[:3] if k=='color' else expected;actual=e[k][:3] if k=='color' else e[k]
                        errors[k]=float(abs(expected-actual).max())
                    cpu.append(dict(particle=tag,inputs=values,max_error=max(errors.values()),errors=errors))
                    coordinates=[([.2,.4],.5),([.85,.63],2),([1.1,-.3],8)]
                    if tag=='80CF8526' and texture_set=='source_mips_srgb':coordinates += [([float(x),float(y)],8) for x in np.linspace(0,2,16) for y in np.linspace(.05,.95,16)]
                    for uv,dist in coordinates:
                        cb=np.array(mat['stages']['Pixel']['cbuffer'],np.float32)
                        for r in range(8):
                            if 9+r<len(cb):cb[9+r]=vm.banks[5,r]
                        p=lambda r:vm.banks[1,r]
                        interp=np.zeros((8,4),np.float32);visible=float(e.get('visibility',[1])[0]);interp[0]=[*uv,visible,0];interp[2]=[0,0,dist,0]
                        if tag=='80CF8706':interp[3]=[uv[0],0,p(3)[2],p(3)[3]]
                        elif tag in ['80CF84EC','80CF853D']:interp[3,:2]=[uv[0],0]
                        elif tag=='80CF84D2':interp[3]=p(0);interp[4]=[p(4)[0],p(4)[1],uv[0],p(5)[0]];interp[5]=[p(5)[1],0,p(5)[2],0]
                        elif tag=='80CF8526':interp[3]=p(0);interp[4]=[p(4)[0],p(4)[1],uv[0],p(5)[0]];interp[5]=[p(5)[1],0,p(5)[2],p(5)[3]]
                        else:interp[3]=[*p(3)[:3],uv[0]];interp[4]=[0,p(4)[1],p(4)[2],0]
                        cb8=np.zeros((8,4),np.float32);cb8[7,:3]=1;cb13=np.zeros((2,4),np.float32);cb13[1,[0,3]]=1
                        native=oracle.draw(vs,(folder/'materials'/f"{layer['material']}_Pixel.bin").read_bytes(),np.zeros((1,1,4),np.float32),{4:interp},{0:cb,2:np.array([[.000001,0,0,0]],np.float32),8:cb8,12:np.zeros((13,4),np.float32),13:cb13},{},size=(4,4),scene_textures={**{i:{'native_mips':v} for i,v in inputs.items()},10:[0,0,0,0],20:[0,0,0,1],21:np.zeros((1,1,1,4),np.float32)},scene_samplers={1:sampler,2:sampler,3:point})[2,2]
                        gl['UV']=uv;gl['ViewDelta']=[0,0,dist];gl['Tint']=e['color'][:3];gl['Control']=[visible,e['mask_bias'][0],e['mask_gain'][0],e['intensity'][0]];gl['UVTransform']=e['uv'];gl['MaskTransform']=e.get('mask_uv',[1,1,0,0]);gl['MaskMix']=layer['mask_mix'];gl['Mode']=mode;gl['PalettePhase']=float(e.get('palette_phase',[0])[0]);gl['PaletteMaxLod']=len(inputs.get(2,inputs[0]))-1
                        fb.clear();vao.render(moderngl.TRIANGLE_STRIP);actual=np.frombuffer(target.read(),np.float32).reshape(4,4,4)[2,2];nonzero[key]+=int(max(actual[:3])>1e-6)
                        checks.append(dict(particle=tag,textures=texture_set,inputs=values,uv=uv,distance=dist,native=native.tolist(),glsl=actual.tolist(),max_error=float(abs(native-actual).max())))
                for t in textures:t.release()
        maximum=max(c['max_error'] for c in checks);cpumax=max(c['max_error'] for c in cpu);passed=maximum<2e-4 and cpumax<1e-8 and all(nonzero.values())
        write(out/'outer-gpu.json',dict(status='passed' if passed else 'failed',max_pixel_error=maximum,max_cpu_error=cpumax,nonzero=nonzero,pixel_cases=checks,cpu_cases=cpu,scope='Unmodified native PS versus shared runtime GL; original particle VM versus closed AST using identical explicit MC inputs; real source textures/sRGB/mips. Scene exposure/fog/soft depth neutral. Native dispatcher is not reconstructed.'))
        print('PASS' if passed else 'FAIL',maximum,cpumax,nonzero)
        if not passed:raise SystemExit(1)
    finally:oracle.close();ctx.release()

if __name__=='__main__':main()
