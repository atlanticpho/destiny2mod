"""Export the two texture-only arc particle pixel programs and the original BC4 blocks.

The original vertex/compute programs remain unresolved. These materials are exposed
as a world-space diagnostic, not silently substituted for a complete grenade effect.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import hashlib
import json
import re
import struct
from pathlib import Path
from grenade_vfx import OUT, ROOT, array, u32, write

DEST=_project_path(ROOT/'src/main/resources/assets/minecraft/shaders/core')
ASSETS=_project_path(ROOT/'src/main/resources/assets/destiny2mod/native_vfx')


def export():
    edges=json.loads((OUT/'dependency_edges.json').read_text())
    branch=json.loads((OUT/'arc_branch.json').read_text())
    def edge(tag,role):return next(e['target'] for e in edges if e['source']==tag and e['role']==role)
    digest=lambda data:hashlib.sha256(data).hexdigest()
    texture='80C70C86'
    dds=(OUT/f'textures/{texture}.dds').read_bytes()
    if struct.unpack_from('<I',dds,128)[0]!=80:raise ValueError('Expected original BC4 UNORM')
    (ASSETS/'textures').mkdir(parents=True,exist_ok=True)
    (ASSETS/f'textures/{texture.lower()}.dds').write_bytes(dds)
    vertex='''#version 150
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
out vec2 texCoord;
void main() {
    texCoord = UV0;
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
}
'''
    records=[]
    for index in (61,62):
        node=next(n for n in branch['nodes'] if n['group']=='work' and n['index']==index)
        particle=node['particle_systems'][0]['tag'];material=edge(particle,'raster_material')
        shader=edge(material,'ps_shader_header');vs=edge(material,'vs_shader_header')
        if edge(material,'ps_texture_slot_0')!=texture:raise ValueError('Unexpected texture')
        sampler=edge(material,'ps_sampler_0');sampler_buffer=edge(sampler,'package_reference')
        sampler_data=(OUT/f'raw/{sampler_buffer}.bin').read_bytes()
        if struct.unpack_from('<4I',sampler_data)!=(0x15,1,1,1):raise ValueError('Unexpected original sampler')
        hlsl=(OUT/f'shaders/decompiled/{shader}.hlsl').read_text()
        body=hlsl[hlsl.index('  r0.'):hlsl.index('  return;')]
        body=re.sub(r'float([234])\(',r'vec\1(',body)
        body=body.replace('cb13[1]','CB13').replace('saturate(', 'sat(')
        body=body.replace('t0.Sample(s1_s, v0.xy)','texture(NativeMask, v0.xy)')
        # Decompiler splits one register into a scalar input; all referenced components are that scalar.
        body=body.replace('w1.xww','vec3(ScalarControl)')
        body=body.replace('o0.', 'fragColor.')
        if 'Sample' in body or 'cb13[' in body:raise ValueError('Incomplete translation')
        name=f'd2_native_particle_{index}'
        dxbc=(OUT/f'shaders/{shader}.dxbc').read_bytes()
        fragment=(f'#version 150\n// Native build 86657 PS {shader}; SHA256 {digest(dxbc)}\n'
            '// BC4 is uploaded as GL_COMPRESSED_RED_RGTC1: sampled channels are (R,0,0,1).\n'
            'uniform sampler2D NativeMask;\nuniform vec4 CB13;\nuniform vec4 Control;\n'
            'uniform float ScalarControl;\nuniform float Opacity;\n'
            'in vec2 texCoord;\nout vec4 fragColor;\n'
            'float sat(float x) { return clamp(x,0.0,1.0); }\n'
            'void main() {\n  vec4 v0=vec4(texCoord,Opacity,1.0);\n  vec4 v3=Control;\n'
            '  vec4 r0, r1;\n'+body+'}\n')
        (DEST/f'{name}.fsh').write_text(fragment,encoding='ascii',newline='\n')
        (DEST/f'{name}.vsh').write_text(vertex,encoding='ascii',newline='\n')
        uniforms=[dict(name=n,type='matrix4x4',count=16,values=[1,0,0,0,0,1,0,0,0,0,1,0,0,0,0,1]) for n in ['ModelViewMat','ProjMat']]
        uniforms.extend(dict(name=n,type='float',count=c,values=v) for n,c,v in [
            ('CB13',4,[1,1,1,1]),('Control',4,[1,1,1,1]),('Opacity',1,[1])])
        if index==62:uniforms.append(dict(name='ScalarControl',type='float',count=1,values=[1]))
        write(DEST/f'{name}.json',dict(vertex=name,fragment=name,attributes=['Position','UV0'],
            samplers=[dict(name='NativeMask')],uniforms=uniforms))
        records.append(dict(node=index,particle=particle,material=material,pixel_shader=shader,
            pixel_sha256=digest(dxbc),glsl_sha256=digest(fragment.encode()),vertex_shader=vs,
            vertex_ported=False,simulation_ported=False,source_program=edge(particle,'particle_program'),
            shader=name,texture=texture,texture_dds_sha256=digest(dds),
            sampler=dict(header=sampler,buffer=sampler_buffer,sha256=digest(sampler_data),filter=21,address_uvw=[1,1,1])))
    report=dict(build='86657.20.08.23.1800.d2_rc',source_sequence='80EF1C70',source_branch='arc_grenades',
        mode='world_material_probe',grenade_binding_verified=False,native_animation_installed=False,
        host_inputs='Static quad; explicit diagnostic color/intensity/opacity/exposure; host additive blend, native blend state unresolved',
        texture_sampling='Original BC4 top mip, linear wrap. Original mip chain and -0.5 bias not reproduced.',materials=records)
    write(OUT/'native_particle_port.json',report)
    write(ASSETS/'particle_materials_86657.json',report)
    print(json.dumps(dict(native_pixel_programs=len(records),original_bc4_bytes=len(dds),simulation_ported=False)))


if __name__=='__main__':export()
