"""Add work8's original signed-data output beside the frozen color study."""

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path
import json
import re
import sqlite3
import struct
from pathlib import Path

import build_pulse_remaining_preview as previous
import build_pulse_layer_preview as base
import package_pulse_html as package

ROOT, SOURCE = base.ROOT, base.SOURCE
BASE = SOURCE / 'analysis/html_remaining'
DEST = SOURCE / 'analysis/html_distortion'
LAYER = dict(id='work8', label='二维偏移正负分量 · 原缓冲', sequence='80F2F014', workIndex=8,
             particle='80FEA2E9', program='80C23B4A', material='80FEA2EA',
             vs='80FEA2EC', ps='80FEA292', attributes=4, vertexId=4, positionOutput=4,
             textures=['80C23B4F', '80C23B4D'], textureSlots=[1, 2], textureSamplerSlots=[1, 1],
             mesh=False, outputKind='raw-data')


def raw(tag):
    for path in [SOURCE / 'raw' / (tag + '.bin'), base.OUT / 'raw' / (tag + '.bin'),
                 base.DEFAULT_OUT / 'raw' / (tag + '.bin'),
                 *sorted((SOURCE / 'analysis').glob('*/raw/' + tag + '.bin'))]:
        if path.is_file():
            return base.read(path)
    raise FileNotFoundError(tag)


def build_ps(samplers):
    layer = LAYER
    path = SOURCE / 'shaders' / (layer['ps'] + '.dxbc')
    dxbc = base.read(path)
    asm = base.disassemble(dxbc)
    (DEST / 'assets' / (layer['ps'] + '.dxbc')).write_bytes(dxbc)
    (DEST / 'assets' / (layer['ps'] + '.asm')).write_text(asm, encoding='ascii')
    assert re.findall(r'dcl_resource_texture2d.* t(\d+)', asm) == ['0', '1', '2']
    assert re.findall(r'dcl_output o(\d+)', asm) == ['0']
    header = [f'in vec4 NativeV{i};' for i in range(4)]
    header += ['uniform sampler2D t1;', 'uniform sampler2D t2;', 'uniform sampler2D SceneDepth;',
               'uniform vec2 HostDepthDecode;', 'uniform vec2 HostViewport;', 'out vec4 fragColor;',
               'vec4 loadScene0(ivec2 p) { ivec2 s=textureSize(SceneDepth,0);'
               'p=clamp(ivec2(p.x,s.y-1-p.y),ivec2(0),s-1);'
               'float d=1.0-texelFetch(SceneDepth,p,0).r;'
               'return vec4(0.0,1.0/(HostDepthDecode.x+d*HostDepthDecode.y),0.0,0.0); }']
    inputs = [f'uvec4 v{i}=floatBitsToUint(NativeV{i});' for i in range(4)]
    inputs += ['uvec4 v4=floatBitsToUint(vec4(gl_FragCoord.x,HostViewport.y-gl_FragCoord.y,gl_FragCoord.zw));']
    glsl, ops = base.translate(asm, graphics=dict(header=header, inputs=inputs,
        outputs=['fragColor=uintBitsToFloat(o0);'], samplers={'t1': ('texture2d', 's1'), 't2': ('texture2d', 's1')}))
    glsl = glsl.replace('#version 430 core', '#version 300 es\nprecision highp float;\nprecision highp int;')
    glsl = glsl.replace('layout(std430,binding=0) readonly buffer InputParticles { vec4 particleIn[]; };', '')
    glsl = glsl.replace('precise vec4', 'vec4')
    glsl = glsl.replace('int e=findMSB(v);', 'int e=-1; for(int k=0;k<32;++k) { if((v>>uint(k))!=0u)e=k; }')
    glsl = re.sub(r'\bcb(\d+)\b', lambda m: 'ps_' + m.group(), glsl)
    changes = []
    for match in re.finditer(r'\btexture\((t\d+),', glsl):
        i, depth = match.end(), 1
        while depth:
            depth += (glsl[i] == '(') - (glsl[i] == ')')
            i += 1
        changes.append((i - 1, ',' + str(float(samplers[0]['desc']['mip_lod_bias']))))
    for at, value in reversed(changes):
        glsl = glsl[:at] + value + glsl[at:]
    name = 'assets/work8.fragment.glsl'
    (DEST / name).write_text(glsl, encoding='ascii', newline='\n')
    return dict(tag=layer['ps'], dxbc_sha256=base.sha(dxbc), glsl_sha256=base.sha(glsl.encode()),
                instructions=ops, path=name, source=glsl,
                source_constant_buffers={'12': 13},
                adaptations=['GLSL ES300 and no precise qualifier', 'D3D SV_Position y flip',
                             'Source t0.Y is supplied a diagnostic linear-distance image, not captured original t0',
                             'Original t1/t2 sampler bias and mip data'])


def build_signed_branch():
    folder = SOURCE / 'analysis/composite_distortion'
    chain = json.loads(base.read(folder / 'distortion_chain.json'))
    assert chain['nativeChecked'] and not chain['requiresNeutralHalfEncoder']
    bridge = json.loads(base.read(SOURCE / 'analysis/composite_bindings/signed_consumer_ps_bindings.json'))
    assert bridge['passed'] and bridge['material'] == '80B359B7'
    material = raw('80B359B7')
    assert base.u32(material, 0x2C8) == 0x80B359B5
    assignments = bridge['assignments']
    assert next(a for a in assignments if a['destination'] == dict(kind='cb0', register=18))['source'] == dict(kind='extern_vec4', extern=29, index=7)
    assert next(a for a in assignments if a['destination'].get('kind') == 'texture' and a['destination'].get('slot') == 5)['source'] == dict(kind='extern_resource', extern=29, index=4)
    consumer = next(m for m in chain['materials'] if m['material'] == '80B359B7')
    for record in consumer['samplers']:
        base.read(folder / 'raw' / (record['header'] + '.bin'))
        desc = struct.unpack('<4IfII4f2f', raw(record['payload']))
        assert desc[:4] == (20, *record['addressUVW']) and desc[4] == -.5
    assert consumer['samplers'][1]['addressUVW'] == [2, 2, 2]
    assert consumer['samplers'][2]['addressUVW'] == [3, 3, 3]
    dxbc = base.read(folder / 'raw/80B359B5.bin')
    # This tag is the shader header. Resolve its actual bytecode through the
    # extraction metadata, rather than interpreting header bytes as DXBC.
    with sqlite3.connect(f'file:{(base.DEFAULT_OUT / "package_index.sqlite3").as_posix()}?mode=ro', uri=True) as db:
        payload = db.execute('select class from entries where hash=?', (0x80B359B5,)).fetchone()[0]
    dxbc = raw(f'{payload:08X}')
    asm = base.disassemble(dxbc)
    lines = [s.strip() for s in asm.splitlines()]
    start = next(i for i, s in enumerate(lines) if s.startswith('sample_indexable') and 't5.xyzw' in s)
    prefix = lines[start:start + 3]
    assert prefix == [
        'sample_indexable(texture2d)(float,float,float,float) r0.xyzw, v1.xyxx, t5.xyzw, s3',
        'add r0.xy, -r0.zwzz, r0.xyxx',
        'mad r0.xy, r0.xyxx, cb0[18].xyxx, v1.xyxx']
    scene_sample = next(s for s in lines if s.startswith('sample_indexable') and 'r2.xzw, r0.xyxx, t0.xwyz, s2' in s)
    subset = '\n'.join(['ps_5_0', 'dcl_constantbuffer CB0[19], immediateIndexed', 'dcl_temps 3', *prefix, scene_sample])
    glsl, ops = base.translate(subset, graphics=dict(
        header=['uniform sampler2D t0;', 'uniform sampler2D t5;', 'uniform vec2 HostViewport;',
                'uniform int BranchOutput;', 'out vec4 fragColor;',
                'vec4 sourceSample(sampler2D t,vec2 uv,float bias) { return texture(t,vec2(uv.x,1.0-uv.y),bias); }'],
        inputs=['uvec4 v1=floatBitsToUint(vec4(gl_FragCoord.x/HostViewport.x,1.0-gl_FragCoord.y/HostViewport.y,0,0));'],
        outputs=['fragColor=BranchOutput==1?vec4(uintBitsToFloat(r0).xy,0,1):vec4(uintBitsToFloat(r2).xzw,1);'],
        samplers={'t0': ('texture2d', 's2'), 't5': ('texture2d', 's3')}))
    glsl = glsl.replace('#version 430 core', '#version 300 es\nprecision highp float;\nprecision highp int;')
    glsl = glsl.replace('layout(std430,binding=0) readonly buffer InputParticles { vec4 particleIn[]; };', '').replace('precise vec4', 'vec4')
    glsl = glsl.replace('int e=findMSB(v);', 'int e=-1; for(int k=0;k<32;++k) { if((v>>uint(k))!=0u)e=k; }')
    glsl = glsl.replace('texture(t5,(uintBitsToFloat(v1.xyxx)).xy)', 'sourceSample(t5,(uintBitsToFloat(v1.xyxx)).xy,-0.5)')
    glsl = glsl.replace('texture(t0,(uintBitsToFloat(r0.xyxx)).xy)', 'sourceSample(t0,(uintBitsToFloat(r0.xyxx)).xy,-0.5)')
    assert 'texture(t5,' not in glsl and 'texture(t0,' not in glsl
    (DEST / 'assets/signed-uv.fragment.glsl').write_text(glsl, encoding='ascii', newline='\n')
    (DEST / 'assets/80B359B5.asm').write_text(asm, encoding='ascii')
    (DEST / 'assets/80B359B5.dxbc').write_bytes(dxbc)
    return dict(material='80B359B7', ps='80B359B5', payload=f'{payload:08X}',
                material_sha256=base.sha(material), native_binding_proof_sha256=base.sha((SOURCE / 'analysis/composite_bindings/signed_consumer_ps_bindings.json').read_bytes()),
                native_scale_producer_cases=len(chain['scaleCases']), native_registry_copy_verified=chain['registry']['nativeCopyBitEqual'],
                source_samplers=consumer['samplers'],
                dxbc_sha256=base.sha(dxbc), source_instructions=prefix + [scene_sample],
                source=glsl, glsl_sha256=base.sha(glsl.encode()), instructions=ops,
                scale=[0.1328125, 'composite_output_width/composite_output_height*0.1328125', 0, 0],
                boundary='Original signed UV prefix and scene sample only. Other integrated shader operations are intentionally not included in this isolated branch study.')


def main():
    DEST.mkdir(parents=True, exist_ok=True)
    (DEST / 'assets').mkdir(exist_ok=True)
    assert base.sha((_project_path(BASE / 'pulse-preview.html')).read_bytes()) == 'f2e97d23d805e48f3e141b3104813f3e2befebbbb184fb3d1e42f8a91fdb322a'
    base.DEST = previous.DEST = DEST
    base.raw = previous.raw = raw
    assets = base.js_json(_project_path(BASE / 'assets.js'), 'D2_PULSE_ASSETS')
    for path in sorted((_project_path(BASE / 'assets')).iterdir()):
        if path.is_file():
            (DEST / 'assets' / path.name).write_bytes(base.read(path))
    for name in ['data.js', 'data-extra.js', 'data-gpu.js', 'data-remaining.js', 'data-work20.js']:
        (DEST / name).write_bytes(base.read(_project_path(BASE / name)))
    layer = dict(LAYER)
    particle, particle_program, material = [raw(layer[k]) for k in ['particle', 'program', 'material']]
    assert f'{base.u32(particle, 0):08X}' == layer['program']
    assert f'{base.u32(particle, 20):08X}' == layer['material']
    assert particle_program[0x48] == layer['attributes']
    assert f'{base.u32(material, 0x48):08X}' == layer['vs']
    assert f'{base.u32(material, 0x2C8):08X}' == layer['ps']
    refs = {base.u32(material, o): f'{base.u32(material, o + 4):08X}' for o in base.array(material, 0x2D0, 8, 0x80807211)}
    assert refs == {1: layer['textures'][0], 2: layer['textures'][1]}
    binding = json.loads(base.read(SOURCE / 'analysis/remaining_materials/materials_audit.json'))
    record = next(m for m in binding['materials'] if m['tag'] == layer['material'])
    assert record['material_sha256'] == base.sha(material)
    assert record['stages']['vs']['native_execution']['passed']
    ps_proof = json.loads(base.read(SOURCE / 'analysis/composite_bindings/native_ps_bindings.json'))
    assert ps_proof['passed']
    assert next(m for m in ps_proof['materials'] if m['id'] == 'work8')['material'] == layer['material']
    assets['materials'][layer['id']] = {
        **{stage: record['stages'][stage]['shader_cb0_defaults'] for stage in ['vs', 'ps']},
        'bindings': {stage: record['stages'][stage]['assignments'] for stage in ['vs', 'ps']},
        'originalMaterialVmVerified': True}
    samplers = record['stages']['ps']['samplers']
    layer['textureSamplerHeaders'] = [samplers[0]['header']] * 2
    assets['sourceSamplerDescs'][samplers[0]['header']] = samplers[0]
    with sqlite3.connect(f'file:{(base.DEFAULT_OUT / "package_index.sqlite3").as_posix()}?mode=ro', uri=True) as db:
        for tag in layer['textures']:
            if tag not in assets['textures']:
                assets['textures'][tag] = previous.texture(db, tag)
    assets['shaders']['work8_vertex'] = previous.build_shader(layer, 'vertex', samplers)
    assets['shaders']['work8_fragment'] = build_ps(samplers)
    assets['signedBranch'] = build_signed_branch()
    target_path = SOURCE / 'analysis/distortion_target/native_target_checks.json'
    target = json.loads(base.read(target_path))
    assert target['passed'] and target['confirmed']['renderViewFormat28'] and target['confirmed']['shaderViewFormat28']
    assert target['terminalD3DDescriptors'][0]['values'][4] == 27
    assets['distortionTarget'] = dict(storageFormat=27, renderViewFormat=28, shaderViewFormat=28,
        webglFormat='RGBA8', clear=target['clearStateRGBA'], sourceProofSha256=base.sha(target_path.read_bytes()),
        dimensions='Diagnostic viewport dimensions; original size producer is not established')
    category_path = SOURCE / 'analysis/distortion_category/native_category_bridge.json'
    category = json.loads(base.read(category_path))
    assert category['sourceProgramCategoryRegistrationVerified'] and category['controlledOriginalCategory8BatchMembershipVerified']
    assert not category['originalWork8LiveCategory8BatchMembershipVerified'] and not category['originalCodeModified']
    assert category['actualSourceProgramCategory'] == particle_program[0x144] == 8
    assert category['actualSourceProgramCopySize'] == particle_program[0x147] == 16
    assets['categoryBridge'] = dict(sourceProgram=layer['program'], sourceCategory=8, handlerKind=14,
        controlledCases=len(category['nativeCases']), sourceProofSha256=base.sha(category_path.read_bytes()),
        sourceRegistrationVerified=True, originalLiveSkillVerified=False)
    assets['layers'].append(layer)
    (DEST / 'assets.js').write_text('window.D2_PULSE_ASSETS=' + json.dumps(assets, ensure_ascii=False, separators=(',', ':')) + ';\n', encoding='utf-8')
    for source, target in [('pulse_distortion_renderer.js', 'renderer.js'), ('pulse_distortion_index.html', 'index.html')]:
        (DEST / target).write_bytes(base.read(_project_path(Path(__file__)).with_name(source)))
    # Input generation, source VM and blend evidence are read-only dependencies.
    for path in [SOURCE / 'analysis/remaining_inputs/inputs_manifest.json',
                 SOURCE / 'analysis/remaining_inputs/work8_samples.json',
                 SOURCE / 'analysis/composite_bindings/source_manifest.json',
                 SOURCE / 'analysis/composite_bindings/signed_consumer_manifest.json',
                 SOURCE / 'analysis/composite_distortion/source_manifest.json',
                 SOURCE / 'analysis/composite_pipeline/native_checks.json',
                 SOURCE / 'analysis/composite_pipeline/source_manifest.json',
                 SOURCE / 'analysis/distortion_target/source_manifest.json',
                 SOURCE / 'analysis/distortion_category/source_manifest.json']:
        base.read(path)
    manifest = dict(schema_version=1, baseline_html_sha256=base.sha(base.read(_project_path(BASE / 'pulse-preview.html'))),
                    layers=assets['layers'], admitted_layer=layer,
                    source_files=[dict(path=p, **r) for p, r in base.FILES.items()],
                    tool=dict(path=_project_path(Path(__file__)).relative_to(ROOT).as_posix(), sha256=base.sha(_project_path(Path(__file__)).read_bytes())),
                    source_particle_to_category8_verified=True, original_work8_live_category8_membership_verified=False,
                    original_scene_distance_publisher_verified=False,
                    original_named_distortion_target_format_verified=True,
                    distortion_encoder_reconstructed=False, compositor_reconstructed=False,
                    original_skill_dispatch_verified=False, ready_to_port=False, minecraft_runtime_modified=False)
    manifest['output_files'] = [dict(path=p.relative_to(DEST).as_posix(), bytes=p.stat().st_size, sha256=base.sha(p.read_bytes()))
                                for p in sorted(DEST.rglob('*')) if p.is_file() and p.name not in ['asset_manifest.json', 'pulse-preview.html', 'package_manifest.json', 'browser_verification.json', 'browser-report.json', 'bundle_check.json', 'README.md'] and 'screenshots' not in p.parts]
    (DEST / 'asset_manifest.json').write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + '\n', encoding='utf-8')
    package.DEST = DEST
    package.main()
    print(json.dumps(dict(admitted='work8', textures=len(assets['textures']), layers=len(assets['layers']), destination=str(DEST))))


if __name__ == '__main__':
    main()
