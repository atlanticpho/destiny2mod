"""Preserve core work[57]'s four render targets, native VS/PS and particle curves.

Minecraft uses an explicit single-depth adapter. Native scope/blend inheritance
and emitter scheduling remain unresolved; diagnostic inputs stay separately testable.
"""
import hashlib
import json
import re
import struct
from grenade_vfx import OUT,ROOT,write,array,u32
from dxbc_assembly import disassemble
from export_native_spark import translate
from export_native_shockwave import curves
from export_native_core import expression,FIELDS
import native_depth_adapter as depth
import native_lit_depth_adapter as lit_depth

DEST=ROOT/'src/main/resources/assets/destiny2mod/native_vfx/lit_core'


def export():
    DEST.mkdir(parents=True,exist_ok=True);digest=lambda b:hashlib.sha256(b).hexdigest()
    data=(OUT/'raw/80C23FD6.bin').read_bytes();constants,writes,code=curves(data)
    helper=(DEST.parent/'shockwave/curves.comp').read_text();helper=helper[helper.index('vec4 nativeCubic'):helper.index('void main()')]
    shader='''#version 430 core
layout(local_size_x=1) in;
layout(std430,binding=1) writeonly buffer Result { vec4 particleOut[]; };
uniform float NormalizedAge;
uniform float HostRandom;
'''+helper+'''void main() {
    vec4 p[4],q[6];
    for(int i=0;i<4;i++)p[i]=vec4(0);
    for(int i=0;i<6;i++)q[i]=vec4(0);
    p[0].w=NormalizedAge;p[3].x=HostRandom;
'''
    executed=[];unresolved=[]
    for i,w in enumerate(writes):
        if w['expression']['kind']=='unresolved':unresolved.append(w);continue
        value=expression(w['expression'],constants);bank,reg,field=w['target']
        if bank not in (1,2):raise ValueError('Unexpected bank')
        destination=f'{["material","p","q"][bank]}[{reg}].{FIELDS[field]}'
        shader+=f'    vec4 value{i}={value};\n    {destination}=value{i}.{"xyzw"[:len(FIELDS[field])]};\n'
        executed.append(w)
    shader+='    for(int i=0;i<4;i++)particleOut[i]=p[i];\n}\n'
    (DEST/'curves.comp').write_text(shader,encoding='ascii',newline='\n')
    vertex=dict(header=['uniform mat4 HostClip;']+depth.VERTEX_HEADER+[f'out vec4 NativeV{i};' for i in range(4)],
        inputs=['uvec4 v4=uvec4(gl_VertexID);']+[f'uvec4 v{i}=floatBitsToUint(particleIn[gl_InstanceID*4+{i}]);' for i in range(4)],
        outputs=[f'NativeV{i}=uintBitsToFloat(o{i});' for i in range(4)]+depth.vertex_outputs('o4'))
    bindings={'t0':('texture2d','s1'),'t10':('texture2d','s2'),'t11':('texture2d','s3'),
              't16':('texture2d','s4'),'t17':('texture3d','s4')}
    pixel=dict(samplers=bindings,header=['uniform vec2 HostViewport;']+
        [f'uniform sampler{"3D" if spec[0]=="texture3d" else "2D"} {name};' for name,spec in bindings.items()]+
        lit_depth.HEADER+[f'in vec4 NativeV{i};' for i in range(4)]+[f'layout(location={i}) out vec4 NativeTarget{i};' for i in range(4)],
        inputs=[f'uvec4 v{i}=floatBitsToUint(NativeV{i});' for i in range(4)]+[
            'uvec4 v4=floatBitsToUint(vec4(gl_FragCoord.x,HostViewport.y-gl_FragCoord.y,gl_FragCoord.zw));'],
        outputs=[f'NativeTarget{i}=uintBitsToFloat(o{i});' for i in range(4)])
    records=[]
    for tag,name,config in [('80FEA763','vertex.vert',vertex),('80C23FDC','pixel.frag',pixel)]:
        dxbc=(OUT/f'shaders/{tag}.dxbc').read_bytes();glsl,ops=translate(disassemble(dxbc),graphics=config)
        prefix='vs_' if name.endswith('vert') else 'ps_';glsl=re.sub(r'\bcb(\d+)\b',lambda m:prefix+m.group(),glsl)
        if name.endswith('frag'):glsl=lit_depth.install(glsl)
        (DEST/name).write_text(glsl,encoding='ascii',newline='\n')
        records.append(dict(shader=tag,file=name,dxbc_sha256=digest(dxbc),glsl_sha256=digest(glsl.encode()),instructions=ops))
    texture=(OUT/'textures/80C23FD9.dds').read_bytes();(DEST/'80c23fd9.dds').write_bytes(texture)
    material=(OUT/'raw/80FEA761.bin').read_bytes()
    tfx=bytes(material[p] for p in array(material,0x2e8,1,0x80800009))
    if tfx!=bytes.fromhex('4c0049214c0149224c0249234c034924'):raise ValueError('Unverified sampler slot bindings')
    edges=json.loads((OUT/'dependency_edges.json').read_text());samplers=[]
    for i,row in enumerate(array(material,0x308,16,0x808073F3)):
        tag=f'{u32(material,row):08X}';buffer=next(e['target'] for e in edges if e['source']==tag and e['role']=='package_reference')
        raw=(OUT/f'raw/{buffer}.bin').read_bytes();values=struct.unpack('<4IfII6f',raw)
        expected=(21,1,1,1) if i==0 else (0,3,3,3) if i==1 else (20,3,3,3)
        if values[:4]!=expected:raise ValueError('Unexpected source sampler')
        samplers.append(dict(slot=i+1,header=tag,buffer=buffer,sha256=digest(raw),filter=values[0],address=list(values[1:4]),mip_lod_bias=values[4]))
    report=dict(node=57,particle='80FDA3BE',program='80C23FD6',material='80FEA761',program_sha256=digest(data),
        program_hex=code.hex(),executed_writes=executed,unresolved_writes=unresolved,
        curves_glsl_sha256=digest(shader.encode()),shaders=records,
        textures=[dict(tag='80C23FD9',dxgi=72,sha256=digest(texture))],targets=4,samplers=samplers,material_sampler_expression=tfx.hex(),
        runtime_installed=True,full_explosion=False,emitter_vm_complete=False,blend_state_verified=False,
        runtime_adapter='full-resolution single depth; Minecraft local brightness; native blend descriptor 8 selected by host',
        host_inputs=dict(normalized_age='diagnostic phase, no verified lifetime',random=.5,position=[0,0,0],rotation=0,
            scene_depth='explicit two linear depths and coverage weight',lighting='explicit linear RGBA texture and CB8',
            atmosphere='explicit RGBA 2D and scalar 3D texture',mips='top mip only',exposure=[1,1]))
    write(DEST/'provenance.json',report);write(OUT/'native_lit_core_port.json',report)
    print(dict(executed_writes=len(executed),unresolved_writes=len(unresolved),shaders=2,targets=4))


if __name__=='__main__':export()
