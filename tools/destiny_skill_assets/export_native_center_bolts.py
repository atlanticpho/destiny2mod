"""Port the separate lightning atlas layer from 80F2F014/work[2].

The effect-table route is a candidate binding, not a verified engine dispatch.
Birth positions/directions, count and emission schedule remain host adapters.
Native particle defaults, random operation, lifetime writes, curves, VS, PS and
texture bytes are preserved. This is NOT the old 80EF1C70/work[58] arc sheet.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import re
import struct
from pathlib import Path
from grenade_vfx import ROOT, array, write
from export_native_shockwave import curves, vector
from export_native_core import expression, FIELDS
from export_native_spark import translate
from dxbc_assembly import disassemble

SOURCE = _project_path(ROOT/'art/abilities/d2_pulse_86657')
DEST = _project_path(ROOT/'src/main/resources/assets/destiny2mod/native_vfx/center_bolts')
TEXTURES = ('80C70B91','80C23FC1','80C23C13','80C70BA6')


def export():
    DEST.mkdir(parents=True, exist_ok=True)
    program=(SOURCE/'raw/80BFB10F.bin').read_bytes()
    constants,writes,code=curves(program)
    stages=[];offset=0
    for count in struct.unpack_from('<8H',program,0x70):
        stages.append([w for w in writes if offset <= w['offset'] < offset+count])
        offset+=count
    assert offset==len(code)
    defaults=[vector(struct.unpack_from('<4I',program,o)) for o in array(program,8,16,0x80800090)]
    helpers=(DEST.parent/'shockwave/curves.comp').read_text()
    helpers=helpers[helpers.index('vec4 nativeCubic'):helpers.index('void main()')]
    shader='''#version 430 core
layout(local_size_x=1) in;
layout(std430,binding=0) readonly buffer BirthInputs { vec4 birthIn[]; };
layout(std430,binding=1) writeonly buffer Result { vec4 particleOut[]; };
uniform float Elapsed;
uniform uint Seed;
// BirthInputs: host axis XYZ / birth seconds. No native emitter shape is claimed.
float random16(inout uint state) {
    state=state*0x19660du+0x3c6ef35fu;
    return float(state>>16u)*uintBitsToFloat(0x37800080u);
}
'''+helpers+'''void main() {
    uint id=gl_GlobalInvocationID.x;
    vec4 birth=birthIn[id];
    vec4 p[8],q[8],material[1],emitter[1];
    for(int i=0;i<8;i++){p[i]=vec4(0);q[i]=vec4(0);}
    material[0]=vec4(0);emitter[0]=vec4(1,clamp(Elapsed/0.4,0.0,1.0),0,0);
'''
    for i,value in enumerate(defaults):shader+=f'    p[{i}]={value};\n'
    shader+='''    q[2]=vec4(normalize(birth.xyz),0);
    q[3]=vec4(0); // Host birth position: grenade center.
    uint state=Seed+id*7919u;
'''
    # Source birth runner orders random initialization before initialization/spawn.
    serial=0
    for stage in (1,6,2,3,4):
        if stage==4:
            shader+='''    // Bank 0 scalar is retained as the source lifetime candidate.
    // Using it to normalize age is a host binding, distinct from material cb0.
    float age=(Elapsed-birth.w)/max(material[0].z,0.000001);
    p[3].w=clamp(age,0.0,1.0);
'''
        for w in stages[stage]:
            node=w['expression']
            if node['kind']=='unresolved':
                if node.get('opcode')!=0x3d:raise ValueError(node)
                value='vec4(random16(state))'
            else:value=expression(node,constants,('material','p','q',None,None,'emitter'))
            bank,reg,field=w['target'];dest=f'{["material","p","q",None,None,"emitter"][bank]}[{reg}].{FIELDS[field]}'
            shader+=f'    vec4 value{serial}={value};\n    {dest}=value{serial}.{"xyzw"[:len(FIELDS[field])]};\n'
            serial+=1
    shader+='''    if(age<0.0 || age>=1.0)p[3].w=1.0;
    for(int i=0;i<8;i++)particleOut[id*9u+uint(i)]=p[i];
    particleOut[id*9u+8u]=emitter[0];
}
'''
    (DEST/'curves.comp').write_text(shader,encoding='ascii',newline='\n')
    varyings=[f'NativeV{i}' for i in range(7)]
    vertex=dict(header=['uniform mat4 HostClip;','flat out float NativeEmission;']+[f'out vec4 {v};' for v in varyings],
        inputs=[f'uvec4 v{i}=floatBitsToUint(particleIn[gl_InstanceID*9+{i}]);' for i in range(8)]+['uvec4 v8=uvec4(gl_VertexID);','uvec4 v9=uvec4(gl_InstanceID);'],
        outputs=[f'{v}=uintBitsToFloat(o{i});' for i,v in enumerate(varyings)]+['gl_Position=HostClip*uintBitsToFloat(o7);','NativeEmission=particleIn[gl_InstanceID*9+8].z;'])
    pixel=dict(header=[f'uniform sampler2D t{i};' for i in range(4)]+['out vec4 fragColor;','flat in float NativeEmission;']+[f'in vec4 {v};' for v in varyings],
        inputs=[f'uvec4 v{i}=floatBitsToUint({v});' for i,v in enumerate(varyings)]+['uvec4 v7=floatBitsToUint(gl_FragCoord);'],
        outputs=['fragColor=uintBitsToFloat(o0);'],samplers={'t1':('texture2d','s2')})
    records=[]
    for tag,name,config in [('80FDA5E0','vertex.vert',vertex),('80FEB767','pixel.frag',pixel)]:
        dxbc=(SOURCE/f'shaders/{tag}.dxbc').read_bytes();glsl,ops=translate(disassemble(dxbc),graphics=config)
        prefix='vs_' if name.endswith('vert') else 'ps_'
        glsl=re.sub(r'\bcb(\d+)\b',lambda m:prefix+m.group(),glsl)
        if name=='pixel.frag':
            # Explicit host binding: emitter bank 5 register 0.z -> particle
            # material extern 25 vector 0.z. Values come from source stage 1;
            # the engine pointer relationship is not yet independently verified.
            assert glsl.count('floatBitsToUint(ps_cb0[0]).zzzz')==1
            glsl=glsl.replace('floatBitsToUint(ps_cb0[0]).zzzz','floatBitsToUint(vec4(NativeEmission))')
        (DEST/name).write_text(glsl,encoding='ascii',newline='\n')
        records.append(dict(shader=tag,file=name,dxbc_sha256=hashlib.sha256(dxbc).hexdigest(),glsl_sha256=hashlib.sha256(glsl.encode()).hexdigest(),instructions=ops))
    textures=[]
    for tag in TEXTURES:
        b=(SOURCE/f'textures/{tag}.dds').read_bytes();(DEST/f'{tag.lower()}.dds').write_bytes(b)
        textures.append(dict(tag=tag,sha256=hashlib.sha256(b).hexdigest(),dxgi=struct.unpack_from('<I',b,128)[0]))
    write(SOURCE/'native_center_bolts_port.json',dict(sequence='80F2F014',work=2,particle='80F2F00E',program='80BFB10F',material='80FC6A18',
        program_sha256=hashlib.sha256(program).hexdigest(),curves_sha256=hashlib.sha256(shader.encode()).hexdigest(),
        stages=stages,shaders=records,textures=textures,source_emission_duration_seconds=.4,
        source_atlas_variants=4,old_core_sheet=False,grenade_binding_verified=False,full_native_emitter_verified=False,
        host_bindings=['birth axis and center position','emission schedule and count','bank 0.z lifetime interpretation','bank 5 register 0.z to particle material extern 25 vector 0.z','Minecraft projection'],
        source_stage_1_scalar_range=[250,1500],emitter_to_material_pointer_verified=False))
    print('Exported native lightning atlas layer 80F2F014/work[2] (candidate binding).')


if __name__=='__main__':export()
