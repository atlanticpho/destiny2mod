"""Translate three extracted 86657 pixel shaders; preserve the unresolved bindings.

This is a deliberately narrow, reproducible translation, not a general HLSL compiler.
The preview supplies diagnostic constant buffers, not claimed Destiny engine inputs.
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

from grenade_vfx import OUT, ROOT, array, ptr, u32, write

DEST = _project_path(ROOT / 'src/main/resources/assets/minecraft/shaders/core')


def digest(data):
    return hashlib.sha256(data).hexdigest()


def export():
    raw = OUT / 'raw'
    globals_data = (raw / '80B9E57C.bin').read_bytes()
    pipelines = {}
    for row in array(globals_data, 0x20, 16, 0x80806CB5):
        start = ptr(globals_data, row)
        name = globals_data[start:globals_data.index(b'\0', start)].decode('ascii')
        if name.startswith(('screen_area_', 'radial_')):
            pipelines[name] = dict(name=name, tag=f'{u32(globals_data,row+12):08X}', offset=row)
    write(OUT / 'screen_global_pipelines.json', list(pipelines.values()))
    (OUT/'plan_screen_pipelines.txt').write_text('\n'.join(sorted({p['tag'] for p in pipelines.values()}))+'\n')
    records = []
    edges = json.loads((OUT/'dependency_edges.json').read_text())
    DEST.mkdir(parents=True, exist_ok=True)
    for taps in (8, 12, 16):
        material_tag = pipelines[f'radial_blur_{taps}']['tag']
        material = (raw / f'{material_tag}.bin').read_bytes()
        shader_tag = f'{u32(material,0x2c8):08X}'
        hlsl = (OUT / f'shaders/decompiled/{shader_tag}.hlsl').read_text()
        dxbc = (OUT / f'shaders/{shader_tag}.dxbc').read_bytes()
        # Keep every register operation, swizzle, constant, tap and accumulation order.
        body = hlsl[hlsl.index('  r0.z = 2;'):hlsl.index('  return;')]
        if body.count('t4.Sample') != taps or 'cb0[9].xxxx * r0.xyzw' not in body:
            raise ValueError(f'Unexpected shader body: {shader_tag}')
        body = re.sub(r'float([234])\(', r'vec\1(', body)
        body = re.sub(r'cb0\[(\d+)\]', r'CB\1', body)
        body = re.sub(r't4.Sample\(s1_s, (r\d+\.\w+)\)', r'scene(\1)', body)
        body = body.replace('o0.xyzw', 'fragColor')
        if 'Sample' in body or 'cb0[' in body:
            raise ValueError('Incomplete translation')
        slots = sorted({int(s) for s in re.findall(r'CB(\d+)', body)})
        name = f'd2_native_radial_{taps}'
        fragment = (f'#version 150\n// D2 build 86657: material {material_tag}, PS {shader_tag}.\n'
            f'// DXBC SHA256 {digest(dxbc)}\n'
            '// Arithmetic is translated verbatim. D3D top-left UV is flipped only at the GL sampler.\n'
            'uniform sampler2D Scene;\n'
            + ''.join(f'uniform vec4 CB{s};\n' for s in slots)
            + 'out vec4 fragColor;\n'
            'vec4 scene(vec2 uv) { return texture(Scene, vec2(uv.x, 1.0 - uv.y)); }\n'
            'void main() {\n'
            '  vec4 v0 = vec4(gl_FragCoord.x, 1.0 / CB10.w - gl_FragCoord.y, 0.0, 1.0);\n'
            '  vec4 r0, r1, r2, r3, r4;\n' + body + '}\n')
        vertex = '#version 150\n// Host full-screen geometry adapter; native PS has no interpolants.\nin vec3 Position;\nvoid main() { gl_Position = vec4(Position, 1.0); }\n'
        (DEST / f'{name}.fsh').write_text(fragment, encoding='ascii', newline='\n')
        (DEST / f'{name}.vsh').write_text(vertex, encoding='ascii', newline='\n')
        write(DEST / f'{name}.json', dict(vertex=name, fragment=name, attributes=['Position'],
            samplers=[dict(name='Scene')], uniforms=[dict(name=f'CB{s}',type='float',count=4,values=[0,0,0,0]) for s in slots]))
        code = bytes(material[r] for r in array(material,0x2e8,1,0x80800009))
        sampler_rows = list(array(material,0x308,16,0x808073F3))
        if len(sampler_rows) != 1 or not code.startswith(bytes.fromhex('4c004921')):
            raise ValueError('Expected material sampler 0 bound to pixel slot 1')
        sampler_tag = f'{u32(material,sampler_rows[0]):08X}'
        sampler_buffer = next(e['target'] for e in edges if e['source']==sampler_tag and e['role']=='package_reference')
        sampler_data = (raw/f'{sampler_buffer}.bin').read_bytes()
        sampler_values = struct.unpack('<4IfII6f',sampler_data)
        if sampler_values[:4] != (0x14,3,3,3):
            raise ValueError('Native sampler is not min/mag linear, mip point, clamp')
        vecs = lambda offset: [list(struct.unpack_from('<4f',material,r)) for r in array(material,offset,16,0x80800090)]
        records.append(dict(taps=taps,material=material_tag,material_sha256=digest(material),
            pixel_shader=shader_tag,dxbc_sha256=digest(dxbc),glsl_sha256=digest(fragment.encode('ascii')),
            material_expression_hex=code.hex(),expression_constants=vecs(0x2f8),
            sampler=dict(header=sampler_tag,buffer=sampler_buffer,sha256=digest(sampler_data),
                filter=sampler_values[0],address_uvw=list(sampler_values[1:4]),mip_lod_bias=sampler_values[4],
                min_lod=sampler_values[-2],max_lod=sampler_values[-1]),
            default_outputs=vecs(0x318),expression_executed=False,
            runtime_shader=name,uniform_slots=slots))
    manifest = dict(build='86657.20.08.23.1800.d2_rc', render_globals='80B9E57C',
        render_globals_sha256=digest(globals_data),mode='explicit_first_person_shader_probe',
        grenade_binding_verified=False,engine_inputs_verified=False,
        color_space='Minecraft LDR framebuffer; Destiny HDR and tonemap ordering are not reproduced',
        sampler='Native min/mag linear, mip point, clamp; source mip bias -0.5 has no effect on the single-level host target',
        pipelines=records)
    write(OUT / 'native_screen_port.json',manifest)
    target = _project_path(ROOT / 'src/main/resources/assets/destiny2mod/native_vfx/radial_blur_86657.json')
    target.parent.mkdir(parents=True,exist_ok=True)
    write(target,manifest)
    print(json.dumps(dict(translated_shaders=len(records),automatic_grenade_binding=False)))


if __name__ == '__main__':
    export()
