"""Export work[60] unchanged graphics and known curves for four-target validation.

Minecraft uses a single-depth adapter and local brightness. Original scene scopes,
compositor inheritance and emitter transforms remain unresolved; UV math is decoded.
"""
import hashlib
import json
import re
import struct
from grenade_vfx import ROOT,OUT,array,u32,write
from dxbc_assembly import disassemble
from export_native_spark import translate
from export_native_shockwave import curves
from export_native_core import expression,FIELDS
from export_native_smoke import lanes,depends_on_unknown
import native_depth_adapter as depth
import native_lit_depth_adapter as lit_depth

DEST=ROOT/'src/main/resources/assets/destiny2mod/native_vfx/volume_core'
BANKS=('material','p','q',None,None,'emitter')
OPAQUE={19:'46533f050200',25:'46523f050300',31:'46533f050000',37:'46523f050100'}


def export():
    DEST.mkdir(parents=True,exist_ok=True);digest=lambda b:hashlib.sha256(b).hexdigest()
    data=(OUT/'raw/80FC6A11.bin').read_bytes();constants,writes,code=curves(data,OPAQUE)
    helper=(DEST.parent/'shockwave/curves.comp').read_text()
    helper=helper[helper.index('vec4 nativeCubic'):helper.index('void main()')]
    shader='''#version 430 core
layout(local_size_x=1) in;
layout(std430,binding=1) writeonly buffer Result { vec4 particleOut[]; };
uniform float NormalizedAge;
uniform vec4 HostRandom;
uniform float HostEmitterRandom;
'''+helper+'''void main() {
    vec4 p[11],q[6],material[1],emitter[5];
    for(int i=0;i<11;i++)p[i]=vec4(0);
    for(int i=0;i<6;i++)q[i]=vec4(0);
    for(int i=0;i<5;i++)emitter[i]=vec4(0);
    material[0]=vec4(0);emitter[4].w=HostEmitterRandom;
    p[3].w=NormalizedAge;p[10]=HostRandom;
'''
    known=[];skipped=[];unknown=set()
    for i,w in enumerate(writes):
        target=lanes(w['target'])
        if depends_on_unknown(w['expression'],unknown):
            unknown|=target;skipped.append(w);continue
        unknown-=target;known.append(w)
        bank,reg,field=w['target'];value=expression(w['expression'],constants,BANKS)
        shader+=f'    vec4 value{i}={value};\n    {BANKS[bank]}[{reg}].{FIELDS[field]}=value{i}.{"xyzw"[:len(FIELDS[field])]};\n'
    shader+='    for(int i=0;i<11;i++)particleOut[i]=p[i];\n    particleOut[11]=material[0];\n}\n'
    (DEST/'curves.comp').write_text(shader,encoding='ascii',newline='\n')
    vertex=dict(header=['uniform mat4 HostClip;']+depth.VERTEX_HEADER+[f'out vec4 NativeV{i};' for i in range(10)],
        inputs=['uvec4 v11=uvec4(gl_VertexID);']+[f'uvec4 v{i}=floatBitsToUint(particleIn[gl_InstanceID*12+{i}]);' for i in range(11)],
        outputs=[f'NativeV{i}=uintBitsToFloat(o{i});' for i in range(10)]+depth.vertex_outputs('o10'))
    bindings={f't{i}':('texture2d','s1') for i in range(3)}
    bindings.update({'t10':('texture2d','s2'),'t11':('texture2d','s4'),
                     **{f't{i}':('texture2d','s3') for i in range(12,16)},
                     't16':('texture2d','s5'),'t17':('texture3d','s5')})
    pixel=dict(samplers=bindings,header=['uniform vec2 HostViewport;']+
        [f'uniform sampler{"3D" if spec[0]=="texture3d" else "2D"} {name};' for name,spec in bindings.items()]+
        lit_depth.HEADER+[f'in vec4 NativeV{i};' for i in range(10)]+[f'layout(location={i}) out vec4 NativeTarget{i};' for i in range(4)],
        inputs=[f'uvec4 v{i}=floatBitsToUint(NativeV{i});' for i in range(10)]+[
            'uvec4 v10=floatBitsToUint(vec4(gl_FragCoord.x,HostViewport.y-gl_FragCoord.y,gl_FragCoord.zw));'],
        outputs=[f'NativeTarget{i}=uintBitsToFloat(o{i});' for i in range(4)])
    records=[]
    for tag,name,config in [('80FEB759','vertex.vert',vertex),('80FEB756','pixel.frag',pixel)]:
        binary=(OUT/f'shaders/{tag}.dxbc').read_bytes();glsl,ops=translate(disassemble(binary),graphics=config)
        glsl=re.sub(r'\bcb(\d+)\b',lambda m:('vs_' if name.endswith('vert') else 'ps_')+m.group(),glsl)
        if name.endswith('frag'):glsl=lit_depth.install(glsl)
        (DEST/name).write_text(glsl,encoding='ascii',newline='\n')
        records.append(dict(shader=tag,file=name,dxbc_sha256=digest(binary),glsl_sha256=digest(glsl.encode()),instructions=ops))
    textures=[]
    for tag in ['80C70BA6','80C7093B','80C709EA']:
        dds=(OUT/f'textures/{tag}.dds').read_bytes();(DEST/f'{tag.lower()}.dds').write_bytes(dds)
        textures.append(dict(tag=tag,dxgi=struct.unpack_from('<I',dds,128)[0],sha256=digest(dds)))
    material=(OUT/'raw/80FEB755.bin').read_bytes()
    tfx=bytes(material[p] for p in array(material,0x2e8,1,0x80800009))
    expected='4c0049214c0149224c0249234c0349244c0449253d190043003d190443044e53220043764e0943774e084e830343784e62221a1c4379'
    if tfx.hex()!=expected:raise ValueError('Unverified material bindings')
    defaults=[list(struct.unpack_from('<4f',material,p)) for p in array(material,0x318,16,0x80800090)]
    edges=json.loads((OUT/'dependency_edges.json').read_text());samplers=[]
    for i,row in enumerate(array(material,0x308,16,0x808073F3)):
        tag=f'{u32(material,row):08X}';buffer=next(e['target'] for e in edges if e['source']==tag and e['role']=='package_reference')
        raw=(OUT/f'raw/{buffer}.bin').read_bytes();values=struct.unpack('<4IfII6f',raw)
        expected=(21,1,1,1) if i==0 else (0,3,3,3) if i in (1,2) else (20,3,3,3)
        if values[:4]!=expected:raise ValueError('Unexpected source sampler')
        samplers.append(dict(slot=i+1,header=tag,buffer=buffer,sha256=digest(raw),filter=values[0],address=list(values[1:4])))
    report=dict(node=60,particle='80F82770',program='80FC6A11',material='80FEB755',program_sha256=digest(data),
        program_hex=code.hex(),executed_writes=known,unresolved_writes=skipped,curves_glsl_sha256=digest(shader.encode()),
        shaders=records,textures=textures,samplers=samplers,material_expression=tfx.hex(),
        ps_defaults=[dict(register=i,value=v) for i,v in enumerate(defaults) if any(v)],
        runtime_installed=True,targets=4,full_explosion=False,emitter_vm_complete=False,blend_state_verified=False,
        runtime_adapter='full-resolution single depth; Minecraft local brightness; native blend descriptor 8 selected by host',
        host_inputs=dict(normalized_age='diagnostic phase; native lifetime unresolved',random='explicit vec4',
            emitter_random='explicit scalar',uv='native size and random offset expressions',position=[0,0,0],exposure=[1,1],
            lighting='explicit SH coefficient textures t12..15, material CB0 and lighting CB8',
            scene='explicit dual linear depth, light, 2D/3D atmosphere textures',mips='top mip only'),
        unresolved=['particle VM opcode 46, random initialization, host fields',
                    'native lifetime and emitter transforms','live material and lighting externs',
                    'native four-target compositor and blend state','skill hash binding'])
    write(DEST/'provenance.json',report);write(OUT/'native_volume_core_port.json',report)
    print(dict(executed_writes=len(known),unresolved_writes=len(skipped),shaders=2,targets=4))


if __name__=='__main__':export()
