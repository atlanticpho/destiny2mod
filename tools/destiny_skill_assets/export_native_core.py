"""Export arc_grenades/core work[58]: original additive arc sheet and its curve writes.

Birth, random seeds, axis and timing remain explicit host inputs. This does not
substitute for the separate lit, four-MRT work[57] material.
"""
import hashlib
import re
import struct
import json
from grenade_vfx import OUT, ROOT, write
from dxbc_assembly import disassemble
from export_native_spark import translate
from export_native_shockwave import curves
import native_depth_adapter as depth

DEST=ROOT/'src/main/resources/assets/destiny2mod/native_vfx/core'
FIELDS=['xyzw','xyz','xy','zw','x','y','z','w']


def expression(node,constants,banks=('material','p','q')):
    kind=node['kind']
    if kind=='constant':return constants[node['index']]
    if kind=='read':
        bank,reg,field=node['bank'],node['register'],node['field']
        if bank not in range(len(banks)) or banks[bank] is None:raise ValueError('Unknown bank')
        value=f'{banks[bank]}[{reg}].{FIELDS[field]}'
        if field==0:return value
        return f'vec4({value}'+(',0.0)' if field==1 else ',0.0,0.0)' if field in (2,3) else ')')
    if kind=='unresolved':raise ValueError('Unresolved value must remain host input')
    if 'input' in node:
        value=expression(node['input'],constants,banks)
        if kind=='saturate':return f'clamp({value},0.0,1.0)'
        if kind=='fraction':return f'fract({value})'
        if kind=='negate':return f'(-{value})'
        if kind=='splat_x':return f'({value}).xxxx'
        if kind=='wander':return f'nativeWander({value})'
        if kind=='swizzle':
            if node['argument']!=0:raise ValueError('Unverified swizzle')
            return f'({value}).xxxx'
        index=node['argument']
        if kind=='lerp':return f'({constants[index]}+{value}*({constants[index+1]}-{constants[index]}))'
        if kind=='spline':return 'nativeSpline('+','.join([value]+constants[index:index+5])+')'
    values=[expression(n,constants,banks) for n in node['inputs']]
    if kind in ('multiply','subtract'):return '('+('*' if kind=='multiply' else '-').join(values)+')'
    if kind in ('min','max'):return kind+'('+','.join(values)+')'
    if kind=='cubic':return 'nativeCubic('+','.join(values)+')'
    if kind=='mad':return f'({values[0]}*{values[1]}+{values[2]})'
    if kind=='merge13':return f'vec4(({values[0]}).x,({values[1]}).xyz)'
    if kind=='merge22':return f'vec4(({values[0]}).xy,({values[1]}).xy)'
    raise ValueError(kind)


def export():
    DEST.mkdir(parents=True,exist_ok=True);digest=lambda b:hashlib.sha256(b).hexdigest()
    program=(OUT/'raw/80C23FD5.bin').read_bytes();constants,writes,code=curves(program)
    # Shared arithmetic is generated from the same source VM operations as work[59].
    helpers=(DEST.parent/'shockwave/curves.comp').read_text()
    helpers=helpers[helpers.index('vec4 nativeCubic'):helpers.index('void main()')]
    shader='''#version 430 core
layout(local_size_x=1) in;
layout(std430,binding=1) writeonly buffer Result { vec4 particleOut[]; };
uniform float NormalizedAge;
uniform vec3 HostRandom;
uniform vec3 HostAxis;
'''+helpers+'''void main() {
    vec4 p[10],q[6],material[1];
    for(int i=0;i<10;i++)p[i]=vec4(0);
    for(int i=0;i<6;i++)q[i]=vec4(0);
    material[0]=vec4(0);
    q[2]=vec4(normalize(HostAxis),0); // Host emission axis; native initialization not decoded.
    p[3].w=NormalizedAge;
    p[4].y=1.0; // Host aspect component not written by this expression program.
    p[8].zw=HostRandom.xy;p[9].x=HostRandom.z;
'''
    executed=[];unresolved=[]
    for index,w in enumerate(writes):
        if w['expression']['kind']=='unresolved':unresolved.append(w);continue
        value=expression(w['expression'],constants)
        bank,reg,field=w['target'];destination=f'{["material","p","q"][bank]}[{reg}].{FIELDS[field]}'
        # Values from a narrow field always occupy the low lanes of the VM stack.
        rhs='xyzw'[:len(FIELDS[field])]
        shader+=f'    vec4 value{index}={value};\n    {destination}=value{index}.{rhs};\n'
        executed.append(w)
    shader+='    for(int i=0;i<10;i++)particleOut[i]=p[i];\n}\n'
    (DEST/'curves.comp').write_text(shader,encoding='ascii',newline='\n')
    varyings=[f'NativeV{i}' for i in range(9)]
    vertex=dict(header=['uniform mat4 HostClip;']+depth.VERTEX_HEADER+[f'out vec4 {v};' for v in varyings],
        inputs=['uvec4 v10=uvec4(gl_VertexID);']+[f'uvec4 v{i}=floatBitsToUint(particleIn[gl_InstanceID*10+{i}]);' for i in range(10)],
        outputs=[f'{v}=uintBitsToFloat(o{i});' for i,v in enumerate(varyings)]+depth.vertex_outputs('o9'))
    pixel=dict(header=[f'uniform sampler2D t{i};' for i in range(3)]+['uniform vec2 HostViewport;',
        'out vec4 fragColor;']+depth.PIXEL_HEADER+[f'in vec4 {v};' for v in varyings],
        inputs=[f'uvec4 v{i}=floatBitsToUint({v});' for i,v in enumerate(varyings)]+[
        'uvec4 v9=floatBitsToUint(vec4(gl_FragCoord.x,HostViewport.y-gl_FragCoord.y,gl_FragCoord.zw));'],
        outputs=['fragColor=uintBitsToFloat(o0);'])
    shaders=[]
    for tag,name,config in [('80FDA81F','vertex.vert',vertex),('80FDA821','pixel.frag',pixel)]:
        dxbc=(OUT/f'shaders/{tag}.dxbc').read_bytes();glsl,ops=translate(disassemble(dxbc),graphics=config)
        prefix='vs_' if name.endswith('vert') else 'ps_'
        glsl=re.sub(r'\bcb(\d+)\b',lambda m:prefix+m.group(),glsl)
        (DEST/name).write_text(glsl,encoding='ascii',newline='\n')
        shaders.append(dict(shader=tag,file=name,dxbc_sha256=digest(dxbc),glsl_sha256=digest(glsl.encode()),instructions=ops))
    textures=[]
    for tag in ('80C709F4','80C709EA','80C23FCF'):
        dds=(OUT/f'textures/{tag}.dds').read_bytes();(DEST/f'{tag.lower()}.dds').write_bytes(dds)
        textures.append(dict(tag=tag,dxgi=struct.unpack_from('<I',dds,128)[0],sha256=digest(dds)))
    report=dict(node=58,branch='arc_grenades/core',particle='80FC6A40',program='80C23FD5',material='80FDA820',
        program_sha256=digest(program),program_hex=code.hex(),executed_writes=executed,unresolved_writes=unresolved,
        curves_glsl_sha256=digest(shader.encode()),shaders=shaders,textures=textures,
        full_explosion=False,grenade_binding_verified=False,emitter_vm_complete=False,depth_adapter=depth.PROVENANCE,
        host_inputs=dict(lifetime_seconds=1,lifetime_verified=False,random=[.5,.15,.5],axis=[0,1,0],aspect_y=1,
                         uv_scale=[1,1],exposure=[1,1],scene_depth='Minecraft snapshot when available; far for offline probe',
                         view_fade='native distance/angle/lifetime instructions retained',
                         angle_degrees=[0,90],opacity=1,particle_id=0,
                         blend='host additive, native blend state unresolved'))
    write(DEST/'provenance.json',report);write(OUT/'native_core_port.json',report)
    print(json.dumps(dict(executed_writes=len(executed),unresolved_writes=len(unresolved),shaders=2,textures=3)))


if __name__=='__main__':export()
