"""Work[63] graphics with native known curves; unresolved VM statements remain opaque."""
import hashlib
import json
import re
import struct
from grenade_vfx import ROOT,OUT,array,u32,write
from dxbc_assembly import disassemble
from export_native_spark import translate
from export_native_shockwave import curves
from export_native_core import expression,FIELDS
import native_depth_adapter as depth
from native_particle_math import wander_glsl

DEST=ROOT/'src/main/resources/assets/destiny2mod/native_vfx/smoke'
# Opcodes 21/29 are now verified against the original particle interpreter.
OPAQUE={}
BANKS=('material','p','q',None,None,'emitter')


def lanes(target):
    bank,register,field=target
    return {(bank,register,c) for c in FIELDS[field]}


def depends_on_unknown(node,unknown):
    if node['kind']=='unresolved':return True
    if node['kind']=='read':return bool(lanes((node['bank'],node['register'],node['field']))&unknown)
    if 'input' in node:return depends_on_unknown(node['input'],unknown)
    return any(depends_on_unknown(n,unknown) for n in node.get('inputs',[]))


def export():
    DEST.mkdir(parents=True,exist_ok=True);digest=lambda b:hashlib.sha256(b).hexdigest()
    data=(OUT/'raw/80BDE33B.bin').read_bytes();constants,writes,code=curves(data,OPAQUE)
    helper=(DEST.parent/'shockwave/curves.comp').read_text();helper=helper[helper.index('vec4 nativeCubic'):helper.index('void main()')]
    shader='''#version 430 core
layout(local_size_x=1) in;
layout(std430,binding=1) writeonly buffer Result { vec4 particleOut[]; };
uniform float NormalizedAge;
uniform float HostEmitterPhase;
uniform vec4 HostRandom;
'''+helper+wander_glsl()+'''void main() {
    vec4 p[8],q[6],material[1],emitter[1];
    for(int i=0;i<8;i++)p[i]=vec4(0);
    for(int i=0;i<6;i++)q[i]=vec4(0);
    material[0]=vec4(0);emitter[0]=vec4(0,HostEmitterPhase,0,0);
    p[2].w=NormalizedAge;
    p[6].w=HostRandom.x;p[7].xyz=HostRandom.yzw;
'''
    known=[];skipped=[];unknown=set()
    for i,w in enumerate(writes):
        target=lanes(w['target'])
        if depends_on_unknown(w['expression'],unknown):
            unknown|=target;skipped.append(w);continue
        unknown-=target;known.append(w)
        bank,reg,field=w['target'];value=expression(w['expression'],constants,BANKS)
        shader+=f'    vec4 value{i}={value};\n    {BANKS[bank]}[{reg}].{FIELDS[field]}=value{i}.{"xyzw"[:len(FIELDS[field])]};\n'
    shader+='    for(int i=0;i<8;i++)particleOut[i]=p[i];\n    particleOut[8]=material[0];\n}\n'
    (DEST/'curves.comp').write_text(shader,encoding='ascii',newline='\n')
    vertex=dict(header=['uniform mat4 HostClip;']+depth.VERTEX_HEADER+[f'out vec4 NativeV{i};' for i in range(8)],
        inputs=['uvec4 v8=uvec4(gl_VertexID);']+[f'uvec4 v{i}=floatBitsToUint(particleIn[gl_InstanceID*9+{i}]);' for i in range(8)],
        outputs=[f'NativeV{i}=uintBitsToFloat(o{i});' for i in range(8)]+depth.vertex_outputs('o8'))
    pixel=dict(samplers={'t0':('texture2d','s1'),'t1':('texture2d','s1'),'t10':('texture2d','s2')},
        header=['uniform sampler2D t0;','uniform sampler2D t1;','uniform sampler2D t10;',
                'uniform vec2 HostViewport;','uniform int HostUseMaterialBuffer;','uniform int HostUseSingleDepth;']+depth.PIXEL_HEADER+[
            '''vec4 hostDualDepth(vec2 uv) {
    if(HostUseSingleDepth==0) return texture(t10,uv);
    if(HostUseSceneDepth==0) return vec4(1000000,1000000,0,1);
    float inverseDepth=loadScene10(ivec2(uv*vec2(textureSize(HostSceneDepth,0)))).x;
    float d=inverseDepth>0.0?1.0/inverseDepth:1000000.0;
    return vec4(d,d,0,1);
}''']+[f'in vec4 NativeV{i};' for i in range(8)]+[f'layout(location={i}) out vec4 NativeTarget{i};' for i in range(4)],
        inputs=[f'uvec4 v{i}=floatBitsToUint(NativeV{i});' for i in range(8)]+[
            'uvec4 v8=floatBitsToUint(vec4(gl_FragCoord.x,HostViewport.y-gl_FragCoord.y,gl_FragCoord.zw));'],
        outputs=[f'NativeTarget{i}=uintBitsToFloat(o{i});' for i in range(4)])
    records=[]
    for tag,name,config in [('80FEB75E','vertex.vert',vertex),('80FEB75C','pixel.frag',pixel)]:
        binary=(OUT/f'shaders/{tag}.dxbc').read_bytes();glsl,ops=translate(disassemble(binary),graphics=config)
        glsl=re.sub(r'\bcb(\d+)\b',lambda m:('vs_' if name.endswith('vert') else 'ps_')+m.group(),glsl)
        if name.endswith('frag'):
            glsl=glsl.replace('texture(t10,(', 'hostDualDepth((')
            glsl=glsl.replace('ps_cb0[0]','(HostUseMaterialBuffer!=0?particleIn[8]:ps_cb0[0])')
        (DEST/name).write_text(glsl,encoding='ascii',newline='\n')
        records.append(dict(shader=tag,file=name,dxbc_sha256=digest(binary),glsl_sha256=digest(glsl.encode()),instructions=ops))
    textures=[]
    for tag in ['80C70B9C','80C70B9A']:
        dds=(OUT/f'textures/{tag}.dds').read_bytes();(DEST/f'{tag.lower()}.dds').write_bytes(dds)
        textures.append(dict(tag=tag,dxgi=struct.unpack_from('<I',dds,128)[0],sha256=digest(dds)))
    material=(OUT/'raw/80FEB75A.bin').read_bytes()
    tfx=bytes(material[p] for p in array(material,0x2e8,1,0x80800009))
    if tfx!=bytes.fromhex('4c0049214c0149223d19004300'):raise ValueError('Unverified smoke sampler/material binding')
    defaults=[list(struct.unpack_from('<4f',material,p)) for p in array(material,0x318,16,0x80800090)]
    edges=json.loads((OUT/'dependency_edges.json').read_text());samplers=[]
    for i,row in enumerate(array(material,0x308,16,0x808073F3)):
        tag=f'{u32(material,row):08X}';buffer=next(e['target'] for e in edges if e['source']==tag and e['role']=='package_reference')
        raw=(OUT/f'raw/{buffer}.bin').read_bytes()
        if struct.unpack_from('<4I',raw)!=((21,1,1,1) if i==0 else (0,3,3,3)):raise ValueError('Unexpected source sampler')
        samplers.append(dict(slot=i+1,header=tag,buffer=buffer,sha256=digest(raw)))
    report=dict(node=63,particle='815282A6',program='80BDE33B',material='80FEB75A',program_sha256=digest(data),
        program_hex=code.hex(),executed_writes=known,unresolved_writes=skipped,curves_glsl_sha256=digest(shader.encode()),
        shaders=records,textures=textures,samplers=samplers,material_sampler_expression=tfx.hex(),ps_defaults=[dict(register=i,value=v) for i,v in enumerate(defaults) if any(v)],
        runtime_installed=True,targets=4,full_explosion=False,emitter_vm_complete=False,blend_state_verified=False,
        host_inputs=dict(lifetime_seconds=1,emitter_phase='elapsed / host lifetime',random=[.5,.5,.5,.5],
            uv='native size and random offset expressions',position=[0,0,0],rotation='native random-dependent expression; q4.w Wander semantics unverified',exposure=[1,1],material='original known curve in SSBO[8]',
            vertex_opacity=1,external_opacity=1,view_fade_base=.3,view_fade_external=0,
            scene='one Minecraft depth replicated to both native depths; use target 0',blend='host additive RGB'),
        depth_adapter=depth.PROVENANCE,
        unresolved=['complete emitter scheduling and q4.w semantics','native lifetime and random initialization',
                    'native dual-depth compositor and blend state','skill hash binding'])
    write(DEST/'provenance.json',report);write(OUT/'native_smoke_port.json',report)
    print(dict(executed_writes=len(known),unresolved_writes=len(skipped),shaders=2,targets=4))


if __name__=='__main__':export()
