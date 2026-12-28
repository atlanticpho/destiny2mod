"""Unmodified latest D3D11 DXBC against the production GL material response.

This deliberately excludes Minecraft lighting, exposure and tone mapping. The
fragment probe extracts the actual production response block, so it cannot pass
while a separately copied GLSL implementation drifts from the shipped shader.
"""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import ctypes as c
import hashlib
import json
import math
from pathlib import Path
import struct
import sys

import numpy as np

ROOT = _project_path(Path(__file__)).resolve().parents[2]
sys.path.insert(0, str(_project_path(ROOT / 'tools/tests')))
sys.path.insert(0, str(_project_path(ROOT / 'build/native-screen-python')))
from native_d3d_oracle import Oracle, Initial, P, U, L, call, check
from check_native_dye import compile_vs
from check_native_iridescence import sample
import moderngl


class HalfOracle(Oracle):
    """Preserve the source DXGI format, not just its representable values."""
    def texture(self, values):
        if not isinstance(values, dict) or 'rgba16f' not in values:
            return super().texture(values)
        data = values['rgba16f']
        w, h = values['size']
        assert len(data) == w * h * 8
        raw = c.create_string_buffer(data)
        desc = (U * 11)(w, h, 1, 1, 10, 1, 0, 0, 8, 0, 0)  # R16G16B16A16_FLOAT
        initial = Initial(c.cast(raw, P), w * 8, len(data))
        texture = P()
        check(call(self.device, 5, L, P, c.POINTER(Initial), c.POINTER(P))(desc, c.byref(initial), c.byref(texture)))
        self.objects.append(texture)
        view = P()
        check(call(self.device, 7, L, P, P, c.POINTER(P))(texture, None, c.byref(view)))
        self.objects.append(view)
        return view


def main():
    source = _project_path(Path('E:/A1/weapons/render_globals_latest_20261006'))
    raw = (source / 'global_textures/80C0CF5B.pixels.bin').read_bytes()
    lut = np.frombuffer(raw, '<f2').astype(np.float32).reshape(128, 64, 4)
    pixel = (source / 'materials/80C0D058_Pixel.bin').read_bytes()
    production_path = _project_path(ROOT / 'src/main/resources/assets/minecraft/shaders/core/d2_gear_surface.fsh')
    production = production_path.read_text()
    start = production.index('    vec4 material=texture(Sampler6,uv);')
    end = production.index('\n    float emissionCode=', start)
    material_input = production[start:end]
    lighting_path = _project_path(ROOT / 'src/main/resources/assets/minecraft/shaders/include/destiny2_native_lighting.glsl')
    lighting = lighting_path.read_text()
    response = material_input + '\n' + lighting[lighting.index('    vec3 tint='):lighting.index('    vec3 ambient=')]
    assert '#moj_import <destiny2_native_lighting.glsl>' in production
    assert 'nativeGearLighting(Sampler7,base,N,V,rough,metal,ao,code,' in production
    assert 'vec3 specularColor=' in response and 'diffuseColor=' in response
    ctx = moderngl.create_standalone_context(require=430)
    program = ctx.program(vertex_shader='''#version 430
void main(){vec2 p=vec2(float(gl_VertexID&1)*2.-1.,float(gl_VertexID>>1)*2.-1.);gl_Position=vec4(p,0,1);}
''', fragment_shader='''#version 430
uniform sampler2D Sampler6, Sampler7;
uniform int NativeMaterial;
uniform vec3 InputNormal, InputView, InputBase;
#define lookupTexture Sampler7
layout(location=0) out vec4 Specular;
layout(location=1) out vec4 Diffuse;
void main(){vec2 uv=vec2(.5);vec3 N=normalize(InputNormal),V=normalize(InputView),base=InputBase;float metal=0.;
''' + response + '''
Specular=vec4(specularColor,1);Diffuse=vec4(diffuseColor,1);}
''')
    vao = ctx.vertex_array(program, [])
    half = ctx.texture((64, 128), 4, raw, dtype='f2')
    half.repeat_x = half.repeat_y = False
    half.filter = (moderngl.LINEAR, moderngl.LINEAR)
    material = ctx.texture((1, 1), 4, dtype='f4')
    targets = [ctx.texture((4, 4), 4, dtype='f4') for _ in range(2)]
    fbo = ctx.framebuffer(targets)
    fbo.use()
    program['Sampler6'].value = 6
    program['Sampler7'].value = 7
    program['NativeMaterial'].value = 1
    program['InputNormal'].value = (0, 0, 1)
    base = np.array([.13, .28, .46], dtype=np.float32)
    program['InputBase'].value = tuple(base)
    vertex = compile_vs('''struct Out {float4 a:TEXCOORD0;float4 b:TEXCOORD1;float4 uv:TEXCOORD2;float4 p:SV_POSITION;};
Out main(float4 input:TEXCOORD0,uint id:SV_VertexID){Out o;float2 p=float2((float)(id&1)*2-1,(float)(id>>1)*2-1);o.p=float4(p,0,1);o.a=0;o.b=input;o.uv=float4(.5,.5,0,0);return o;}''')
    sampler = struct.pack('<4IfII6f', 20, 3, 3, 3, 0, 1, 1, 0, 0, 0, 0, 0, 0)
    oracle = HalfOracle()
    cases = []
    try:
        for index in [-1, 0, 54, 127]:
            fragment_alpha = (index + 128.5) / 256
            for mode, alpha in [('fragment_float', fragment_alpha), ('unorm8', round(fragment_alpha * 255) / 255)]:
                for nv in [-1, -.3, 0, .3, .7, 1]:
                    for metal in [0, .4, 1]:
                        view = np.array([math.sqrt(max(0, 1 - nv * nv)), 0, nv, 0], dtype=np.float32)
                        expected = oracle.draw(vertex, pixel, view.reshape(1, 1, 4), {},
                            {12: np.zeros((13, 4), np.float32)}, {}, size=(4, 4),
                            scene_textures={0: [.5, .5, 1, 1], 1: [*base, alpha], 2: [metal, 0, 0, 0], 3: {'rgba16f': raw, 'size': (64, 128)}},
                            scene_samplers={0: sampler, 1: sampler})[2, 2, :3]
                        material.write(np.array([alpha, metal, 0, 1], dtype='f4').tobytes())
                        program['InputView'].value = tuple(view[:3])
                        material.use(6)
                        half.use(7)
                        vao.render(moderngl.TRIANGLE_STRIP, vertices=4)
                        actual = np.frombuffer(fbo.read(components=4, attachment=0, dtype='f4'), np.float32).reshape(4, 4, 4)[2, 2, :3]
                        diffuse = np.frombuffer(fbo.read(components=4, attachment=1, dtype='f4'), np.float32).reshape(4, 4, 4)[2, 2, :3]
                        lookup = sample(lut, nv * nv, (alpha * 255 - 127.5) / 128)
                        tint = base * lookup[3] ** 2 if alpha > .5 else base
                        cpu_diffuse = (1 - metal) * tint
                        assert np.isfinite(actual).all() and np.isfinite(diffuse).all()
                        cases.append(dict(index=index, alpha_storage=mode, stored_alpha=alpha,
                            normal_view_dot=nv, metalness=metal, native_d3d_rgb=expected.tolist(),
                            production_gl_rgb=actual.tolist(), production_gl_diffuse=diffuse.tolist(),
                            d3d_gl_max_error=float(abs(actual - expected).max()),
                            diffuse_equation_max_error=float(abs(diffuse - cpu_diffuse).max())))
    finally:
        oracle.close()
    maximum = max(c['d3d_gl_max_error'] for c in cases)
    diffuse_error = max(c['diffuse_equation_max_error'] for c in cases)
    report = dict(status='passed' if maximum < 2e-5 and diffuse_error < 2e-5 else 'failed',
        gpu=ctx.info['GL_RENDERER'], gl_version=ctx.info['GL_VERSION'], cases=cases,
        d3d_gl_max_error=maximum, diffuse_equation_max_error=diffuse_error,
        source_pixel_sha256=hashlib.sha256(pixel).hexdigest(), lut_pixels_sha256=hashlib.sha256(raw).hexdigest(),
        production_shader_path=str(production_path), production_shader_sha256=hashlib.sha256(production.encode()).hexdigest(),
        production_lighting_path=str(lighting_path), production_lighting_sha256=hashlib.sha256(lighting.encode()).hexdigest(),
        tested_production_block=response, source='Latest unmodified debug_specular_color 80C0D058 DXBC; response also present in deferred_shading 80C0D035',
        texture='Both GL_RGBA16F and D3D DXGI_FORMAT_R16G16B16A16_FLOAT use original bytes without sRGB conversion or float32 texture substitution',
        diffuse_reference='Independent CPU evaluation of original main deferred tint/diffuse formula; not a separate D3D diffuse output',
        alpha_format='Both raw float and UNORM8 cases checked. The actual original GBuffer target format remains unproven.',
        scope='Native LUT address, filtering and view-dependent material response. Not original scene lighting, exposure, bloom or full visual parity.')
    out = _project_path(ROOT / 'build/requested-weapons-20261006/iridescence')
    out.mkdir(parents=True, exist_ok=True)
    (out / 'native-consumer-gpu-report.json').write_text(json.dumps(report, indent=2), encoding='utf-8')
    print(json.dumps({k: report[k] for k in ['status', 'gpu', 'd3d_gl_max_error', 'diffuse_equation_max_error']}))
    print('cases', len(cases))
    ctx.release()
    if report['status'] != 'passed':
        raise SystemExit(1)


if __name__ == '__main__':
    main()
