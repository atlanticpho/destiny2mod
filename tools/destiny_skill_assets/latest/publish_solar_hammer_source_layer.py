"""Stage the pinned Hammer of Sol source layer for Minecraft GLSL150.

Requires the completed same-particle GPU stream and its explicitly supplied SHA.
Staging is the default. --install backs up/replaces only the 23 declared resources.
No Java, model, animation, native admission gate, Minecraft or Gradle operations.
"""
from __future__ import annotations

# Resolve external workspace paths while preserving temporary test roots.
import sys as _workspace_sys
_workspace_sys.path.insert(0, 'E:/destiny2mod-template-1.21.10/tools')
from workspace_paths import resolve_project_path as _project_path

import argparse
import copy
import hashlib
import json
import math
import os
from pathlib import Path
import re
import shutil
import struct
import uuid

ROOT = _project_path(Path(__file__)).resolve().parents[3]
VFX = _project_path(ROOT / 'art/abilities/d2_skills_245048_20261010/skill_effects_20261012/native_vfx_port_20261012')
VERSION = '245048.26.10.05.2202.v500_live.main'
IDENTITY = [1 if i % 5 == 0 else 0 for i in range(16)]
PINS = dict(schema=1, source_version=VERSION, inventory_hash=2747500761,
            particle='80C34244', program='80C34240', material='80C3420B',
            program_sha256='b2fb521656c7352f3b41c6738416f6ceb0614639fbff83934b3f56fdde03a553',
            vertex_sha256='d56fef80da107490f932e6e886154b7c51b599073a21bb922f8e3ce035110897',
            pixel_sha256='1c3cdd789172691e1425d4085e88af2dd73dbc0a0278e2266d77940ee8ff9adf')
MATERIAL_PIN = '060289e7ba8d67a50217f1d277dfc548576e9a0d00ebefd4e8c774d139734169'
INCLUDE_PINS = {
    'solar_hammer_geometry.glsl': '751159f75d48f3320b99764a681348267e85a9c316998d45ecfc677e2e3bf85f',
    'solar_hammer_material.glsl': '74631f8353ed1b5ac8bb443616270a10939e84c2a727cda179abb1b8b697154c'}
SHADER = 'd2_skill_solar_hammer'
GEOMETRY_INCLUDE = 'd2_skill_solar_hammer_geometry.glsl'
MATERIAL_INCLUDE = 'd2_skill_solar_hammer_material.glsl'
PROFILE_RESOURCE = 'assets/destiny2mod/native_skills/vfx/solar_hammer_source_layer.json'

VSH = '''#version 150
in vec3 Position;
in vec2 UV0;
uniform mat4 ModelViewMat,ProjMat,SourceFrame;
uniform vec4 P0,P1,P2,P3,P4,P5,P6,P7;
// Plain source scratch arrays, not GPU uniform arrays. Only source-read rows
// below are initialized; no unbound source host banks are presented as native.
vec4 SourceVsCb0[133];
mat4 SourceProjectionView;
vec3 SourceEye;
mat4 SourceFrameWithPosition;
// Java supplies source basis in SourceFrame and camera-relative origin in
// Position. This lexical alias changes no operation in the source function.
#define SourceFrame SourceFrameWithPosition
#moj_import <d2_skill_solar_hammer_geometry.glsl>
#undef SourceFrame
out vec4 sourceUvAlphaClip,sourceWarpTransform,sourceColorTransform,sourceV5;
out float sourceOpacity;
void main(){
    SourceFrameWithPosition=SourceFrame;
    SourceFrameWithPosition[3]=vec4(Position,1.0);
    SourceProjectionView=ProjMat*ModelViewMat;
    SourceEye=vec3(0.0);
    SourceVsCb0[2]=vec4(1.0); // Explicit MC Generic visibility adapter.
    SourceVsCb0[117]=vec4(1.0,0.0,0.0,0.0); // MC Particle77=1.
    SourceVsCb0[103]=vec4(0.3,0.0,0.0,0.0); // .3-1.301*MC Particle71(0).
    SourceVsCb0[97]=vec4(0.25,0.0,0.0,0.0); // Pinned original static constant.
    SourceVsCb0[132]=vec4(1.0,0.0,0.0,0.0); // Pinned original static constant.
    vec4 p[8]=vec4[8](P0,P1,P2,P3,P4,P5,P6,P7);
    // MC QUADS UVs(00,01,11,10) select native vertex IDs(0,1,3,2).
    int corner=(UV0.x>0.5?2:0)+(UV0.y>0.5?1:0);
    D2SolarHammerVertex source=d2SolarHammerVertex(corner,p);
    gl_Position=source.clip;
    sourceUvAlphaClip=source.v0;
    sourceWarpTransform=source.v3;
    sourceColorTransform=source.v4;
    sourceV5=source.v5;
    sourceOpacity=source.w1;
}
'''

FSH = '''#version 150
uniform sampler2D NativeSolarColor0,NativeSolarWarp1;
// Plain scratch arrays: avoid uploading original-sized uniform banks.
vec4 SourcePsCb0[133];
vec4 SourcePsCb8[8];
vec4 SourcePsCb13[2];
#moj_import <d2_skill_solar_hammer_material.glsl>
in vec4 sourceUvAlphaClip,sourceWarpTransform,sourceColorTransform,sourceV5;
in float sourceOpacity;
out vec4 fragColor;
void main(){
    SourcePsCb0[132]=vec4(1.0,0.0,0.0,0.0); // Pinned original static constant.
    SourcePsCb8[7]=vec4(1.0); // Explicit MC neutral scene color adapter.
    SourcePsCb13[1]=vec4(1.0,0.0,0.0,1.0); // MC scene exposure x/w=1.
    fragColor=d2SolarHammerMaterial(sourceUvAlphaClip,sourceWarpTransform,
        sourceColorTransform.xyz,sourceOpacity,sourceV5.z);
}
'''


def need(condition, message):
    if not condition:
        raise ValueError(message)


def extended(path):
    value = str(_project_path(Path(path)).resolve())
    return _project_path(Path('\\\\?\\' + value)) if os.name == 'nt' and not value.startswith('\\\\?\\') else _project_path(Path(value))


def digest(data):
    return hashlib.sha256(data).hexdigest()


def sha(path):
    return digest(extended(path).read_bytes())


def read(path):
    return json.loads(extended(path).read_text('utf-8-sig'))


def ref(path):
    p = _project_path(Path(path)).resolve()
    return dict(path=str(p), bytes=extended(p).stat().st_size, sha256=sha(p))


def write(path, value):
    p = extended(path)
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(json.dumps(value, ensure_ascii=False, indent=2, allow_nan=False) + '\n', 'utf-8')


def text(path, value):
    p = extended(path)
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(value, 'utf-8')


def valid_ref(value):
    p = _project_path(Path(value['path']))
    need(extended(p).stat().st_size == value['bytes'] and sha(p) == value['sha256'], 'Changed source reference: ' + str(p))
    return p


def finite_number(value):
    return isinstance(value, (int, float)) and not isinstance(value, bool) and math.isfinite(value)


def source_stream(path, expected_sha):
    need(re.fullmatch('[0-9a-f]{64}', expected_sha) is not None, 'Supply exact lowercase stream SHA256')
    need(sha(path) == expected_sha, 'Completed GPU stream SHA differs')
    p = read(path)
    for k, v in PINS.items():
        need(p.get(k) == v, 'GPU stream source pin differs: ' + k)
    variants = p.get('variants')
    need(isinstance(variants, list) and len(variants) == 8, 'Require eight actual GPU seed variants')
    seeds = set()
    for v in variants:
        seed = v.get('mc_birth_seed')
        lifetime = v.get('lifetime_seconds')
        need(isinstance(seed, int) and not isinstance(seed, bool) and seed not in seeds, 'GPU seeds must be unique integers')
        seeds.add(seed)
        need(finite_number(lifetime) and 0 < lifetime <= 10, 'GPU source lifetime outside renderer admission')
        samples = v.get('samples')
        need(isinstance(samples, list) and len(samples) == 64, 'Require sixty-four actual GPU samples')
        previous = -1
        for s in samples:
            age = s.get('normalized_age')
            seconds = s.get('age_seconds')
            need(finite_number(age) and 0 <= age <= 1 and age > previous, 'Invalid source normalized age')
            need(finite_number(seconds) and abs(seconds - lifetime * age) <= 1e-5 * max(1, lifetime), 'Source sample age/lifetime mismatch')
            vectors = s.get('render_vectors')
            need(isinstance(vectors, list) and len(vectors) == 8, 'Prepare ABI is eight vec4, not a fallback bank')
            for vector in vectors:
                need(isinstance(vector, list) and len(vector) == 4 and all(finite_number(n) for n in vector), 'Invalid GPU prepare float4')
            previous = age
        need(abs(samples[0]['normalized_age']) <= 1e-7 and abs(samples[-1]['normalized_age'] - 1) <= 1e-7, 'Require complete source normalized age endpoints')
        # Runtime interpolates these exact uniformly spaced samples.
        need(all(abs(s['normalized_age'] - i / 63) <= 1e-6 for i, s in enumerate(samples)), 'Renderer requires uniform source sampling')
    return p


def strip_uniforms(source, expected):
    """Remove entire declaration lines only, preserving every other source byte."""
    raw = extended(source).read_bytes()
    removed = []
    kept = []
    found = set()
    pattern = re.compile(rb'^uniform\s+(\w+)\s+(\w+)(\[\d+\])?\s*;[^\r\n]*(?:\r?\n)?$')
    for line in raw.splitlines(keepends=True):
        m = pattern.fullmatch(line)
        if m:
            name = m[2].decode('ascii')
            declaration = (m[1].decode('ascii'), (m[3] or b'').decode('ascii'))
            need(name in expected and expected[name] == declaration and name not in found, 'Unrecognized source uniform: ' + name)
            found.add(name)
            removed.append(line.decode('utf-8').rstrip('\r\n'))
        else:
            need(not re.match(rb'^\s*uniform\b', line), 'Uniform declaration not mechanically recognized')
            kept.append(line)
    need(found == set(expected), 'Source uniform declarations changed')
    result = b''.join(kept)
    return result, dict(method='Remove exact whole uniform declaration lines; preserve every other source byte and arithmetic.',
        source=ref(source), source_sha256=digest(raw), output_sha256=digest(result), removed_declarations=removed,
        arithmetic_rewritten=False, line_endings_preserved=True)


def shader_json():
    matrices = [dict(name=n, type='matrix4x4', count=16, values=IDENTITY) for n in ['ModelViewMat', 'ProjMat', 'SourceFrame']]
    vectors = [dict(name='P' + str(i), type='float', count=4, values=[0, 0, 0, 0]) for i in range(8)]
    return dict(vertex=SHADER, fragment=SHADER, samplers=[dict(name=n) for n in ['NativeSolarColor0', 'NativeSolarWarp1']], uniforms=matrices + vectors)


def material_inputs(directory):
    path = directory / 'material.json'
    need(sha(path) == MATERIAL_PIN, 'Material freeze changed')
    m = read(path)
    for k in ['schema', 'source_version', 'inventory_hash', 'particle', 'program', 'material']:
        need(m.get(k) == PINS[k], 'Material source pin differs: ' + k)
    need(m['entity'] == '80C2FAAB' and m['sequence'] == '80C33606' and m['work'] == 4, 'Owned source layer differs')
    for key, suffix in [('pixel_sha256', 'Pixel'), ('vertex_sha256', 'Vertex')]:
        r = m['source_shaders']['80C3420B_' + suffix + '.bin']
        need(r['sha256'] == PINS[key], 'Original shader binary pin differs')
        valid_ref(r)
    for r in m['source_shaders'].values():
        valid_ref(r)
    need(m['source_constants'] == dict(vs97=[.25, 0, 0, 0], vs132=[1, 0, 0, 0], ps132=[1, 0, 0, 0]), 'Original static source constants changed')
    tfx = m['source_tfx']['Vertex']['outputs']
    need(tfx['2']['expression'] == dict(op='input', kind='vec4', extern=26, name=None, index=2), 'Generic visibility TFX differs')
    need(tfx['117']['expression'] == dict(op='input', kind='float', extern=27, name=None, index=77), 'Particle77 TFX differs')
    need(tfx['103']['expression'] == dict(op='subtract', args=[dict(op='constant', value=[.3, 0, 0, 0]),
        dict(op='multiply', args=[dict(op='input', kind='float', extern=27, name=None, index=71),
        dict(op='constant', value=[1.301, 0, 0, 0])])]), 'Particle71 source expression differs')
    blend = m['source_render_states']
    need(blend['blend_enabled'], 'Source blend disabled')
    for b in blend['blend']['BlendDesc']:
        need((b['SourceBlend'], b['DestinationBlend'], b['BlendOperation'], b['SourceAlphaBlend'], b['DestinationAlphaBlend'], b['AlphaBlendOperation']) == (2, 6, 1, 2, 6, 1), 'Original ONE/INV_SRC_ALPHA blend differs')
    textures = m['textures']
    need(len(textures) == 2, 'Require two original source textures')
    for t, slot, tag, count, size in zip(textures, [0, 1], ['80D8A448', '80A683A8'], [9, 8], [256, 128]):
        need((t['slot'], t['source_tag'], t['native_mip_count']) == (slot, tag, count), 'Original texture/slot/mip scope differs')
        need(t['srgb'] is False and t['wrap'] == [True, True] and t['lod'] == [-.5, 0, count - 1, 0] and t['mip_generation'] is False, 'Original source sampler differs')
        need(len(t['mips']) == count, 'Original mip extent differs')
        for i, mip in enumerate(t['mips']):
            need((mip['mip'], mip['width'], mip['height']) == (i, max(1, size >> i), max(1, size >> i)), 'Original mip dimensions differ')
            rel = _project_path(Path(mip['file']))
            need(not rel.is_absolute() and '..' not in rel.parts and rel.as_posix().startswith('assets/destiny2mod/textures/native_skills/vfx/') and rel.suffix == '.png', 'Out-of-scope mip resource')
            raw = extended(directory / rel).read_bytes()
            need(digest(raw) == mip['sha256'], 'Original staged mip bytes changed')
            need(raw[:8] == b'\x89PNG\r\n\x1a\n' and struct.unpack('>II', raw[16:24]) == (mip['width'], mip['height']), 'Original PNG dimensions differ')
    return m


def java_contract(path):
    value = extended(path).read_text('utf-8-sig')
    for expected in ['"d2_skill_solar_hammer"', '"native_skills/vfx/solar_hammer_source_layer.json"',
                     '"NativeSolarColor0"', '"NativeSolarWarp1"', '"SourceFrame"', '"P"+i',
                     'DefaultVertexFormat.POSITION_TEX', 'VertexFormat.Mode.QUADS',
                     'GlStateManager.SourceFactor.ONE', 'GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA']:
        need(expected in value, 'Java staging/source ABI differs: ' + expected)
    for key in ['program_sha256', 'pixel_sha256', 'vertex_sha256']:
        need('"' + PINS[key] + '"' in value, 'Java source pin differs: ' + key)


def install(resources, files, out):
    """Check all destinations before mutation; back up exact bytes and roll back."""
    root = _project_path(ROOT / 'src/main/resources')
    for entry in files:
        rel = _project_path(Path(entry['resource']))
        target = extended(_project_path(root / rel))
        need(target.exists() == entry['previous_exists'], 'Destination appeared/disappeared during staging')
        if target.exists():
            need(sha(target) == entry['previous_sha256'], 'Destination changed during staging')
            backup = out / 'previous' / rel
            backup.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(target, backup)
            need(sha(backup) == entry['previous_sha256'], 'Backup bytes differ')
    completed = []
    try:
        for entry in files:
            rel = _project_path(Path(entry['resource']))
            source = resources / rel
            need(sha(source) == entry['sha256'], 'Staged bytes changed before install')
            target = extended(_project_path(root / rel))
            target.parent.mkdir(parents=True, exist_ok=True)
            temporary = target.with_name(target.name + '.solar-hammer-' + uuid.uuid4().hex + '.tmp')
            try:
                shutil.copy2(source, temporary)
                os.replace(temporary, target)
            finally:
                if temporary.exists():
                    temporary.unlink()
            completed.append(entry)
            need(sha(target) == entry['sha256'], 'Installed bytes differ')
    except Exception:
        for entry in reversed(completed):
            rel = _project_path(Path(entry['resource']))
            target = extended(_project_path(root / rel))
            if entry['previous_exists']:
                shutil.copy2(out / 'previous' / rel, target)
            elif target.exists():
                target.unlink()
        write(out / 'installation_failed.json', dict(rolled_back=True, completed_before_failure=len(completed)))
        raise


def main():
    ap = argparse.ArgumentParser(description=__doc__)
    ap.add_argument('--program', type=Path, required=True, help='Completed same-particle native GPU runtime stream JSON')
    ap.add_argument('--program-sha256', required=True, help='Exact externally frozen completed runtime stream SHA256')
    ap.add_argument('--material-dir', type=Path, default=VFX / 'solar_hammer_material_run1')
    ap.add_argument('--java', type=Path, default=VFX / 'solar_hammer_runtime_stage_run1/NativeSolarHammerEffect.java', help='Staged or production Java ABI to pin without changing it')
    ap.add_argument('--out', type=Path, default=VFX / 'solar_hammer_publish_run1')
    ap.add_argument('--install', action='store_true')
    a = ap.parse_args()
    out = extended(a.out)
    need(not out.exists(), 'Use a fresh publication directory; never overwrite evidence')
    p = source_stream(a.program, a.program_sha256)
    m = material_inputs(a.material_dir)
    java_contract(a.java)
    geometry = a.material_dir / 'solar_hammer_geometry.glsl'
    material = a.material_dir / 'solar_hammer_material.glsl'
    for path in [geometry, material]:
        need(sha(path) == INCLUDE_PINS[path.name], 'Frozen converted source include changed')
    gbytes, gtransform = strip_uniforms(geometry, dict(SourceFrame=('mat4', ''), SourceProjectionView=('mat4', ''), SourceEye=('vec3', ''), SourceVsCb0=('vec4', '[133]')))
    pbytes, ptransform = strip_uniforms(material, dict(NativeSolarColor0=('sampler2D', ''), NativeSolarWarp1=('sampler2D', ''), SourcePsCb0=('vec4', '[133]'), SourcePsCb8=('vec4', '[8]'), SourcePsCb13=('vec4', '[2]')))
    need(b'return vec4(color*alpha,0.0);' in pbytes, 'Source alpha0 blend boundary changed')
    expected_reads = {'SourceVsCb0': {2, 97, 103, 117, 132}, 'SourcePsCb0': {132}, 'SourcePsCb8': {7}, 'SourcePsCb13': {1}}
    # Comments do not constitute extra reads. All real source accesses must be
    # statically known and initialized in the wrapper, never default zero banks.
    code = re.sub(rb'//[^\r\n]*', b'', gbytes + pbytes)
    for bank, expected in expected_reads.items():
        found = {int(n) for n in re.findall(bank.encode() + rb'\[(\d+)\]', code)}
        need(found == expected, 'Shader source row accesses changed: ' + bank)
    adapter = dict(
        birth='One source layer birth at actual synchronized MC Hammer of Sol projectile birthGameTime; native live emitter count/rate/distribution unbound.',
        age='Unpaused MC world seconds since actual projectile birth; original GPU lifetime and64 samples retained. All8vec4 interpolated without lane substitution.',
        seed='One of8 actual native GPU seed variants selected by MC entityId; original host seed/distribution policy unbound.',
        frame='Java SourceFrame contains source+X along actual MC projectile velocity and source+Z projected world-up. Position is actual projectile center minus camera. Wrapper replaces copied frame translation once; source metre maps1:1 to MC block.',
        frame_alias='Only the source SourceFrame identifier is lexically aliased to SourceFrameWithPosition around the unmodified include function. Uniform declaration removed; source arithmetic not rewritten.',
        projection='SourceProjectionView=ProjMat*ModelViewMat; SourceEye=vec3(0) in the same camera-relative world basis.',
        quad='POSITION_TEX MC QUADS UV00,01,11,10 -> native corners0,1,3,2; no gl_VertexID assumption.',
        source_buffers='Original-sized cbuffer names are plain shader scratch arrays, not GPU uniforms. Only source-read rows initialized; P0..P7 are the actual same-particle native prepare stream.',
        visibility='Explicit MC host adapters: Generic extern26/index2 visibility1; Particle extern27/index77=1; Particle extern27/index71=0 gives original SourceVsCb0[103].x=.3.',
        static_constants='SourceVsCb0[97].x=.25, SourceVsCb0[132].x=1 and SourcePsCb0[132].x=1 asserted from frozen original material constants.',
        scene='Explicit MC neutral scene adapters: SourcePsCb8[7].xyz=1 and SourcePsCb13[1].x/w=1. No recovered native scene exposure/lighting claim.',
        source_gates='Original distance/phase/stretch/particle-dead gates preserved exactly; degenerate velocity/view skipped by Java rather than inventing geometry.',
        textures='Two source linear textures,17 original mip PNGs copied byte-for-byte; repeat,trilinear,-.5bias applied once by native texture sampler. No generated mip or authored flame.',
        compositing='Original fragment returns alpha0 and premultiplied RGB; ONE/ONE_MINUS_SRC_ALPHA produces additive color. No inferred alpha replacement.',
        cleanup='Draw only actual alive,visible,non-resting same-inventory projectiles within source lifetime. No independently retained substitute FX.',
        limits='Single owned particle/material layer; native host emitter/sequence activation/compositor/fullskill unbound. Iris path skipped; no authored fallback. MC visual acceptance remains false.')
    profile = {k: p[k] for k in PINS}
    profile.update(entity=m['entity'], sequence=m['sequence'], work=m['work'],
        variants=[{k: copy.deepcopy(v[k]) for k in ['mc_birth_seed', 'lifetime_seconds', 'samples']} for v in p['variants']],
        textures=copy.deepcopy(m['textures']),
        source_evidence=dict(program=ref(a.program), material=ref(a.material_dir / 'material.json'), source_shaders=m['source_shaders'], owned_chain=m['owned_chain'], java_abi=ref(a.java)),
        source_runtime_stream_sha256=a.program_sha256,
        includes=dict(geometry=dict(resource='minecraft:shaders/include/' + GEOMETRY_INCLUDE, source_sha256=gtransform['source_sha256'], sha256=gtransform['output_sha256']),
                      material=dict(resource='minecraft:shaders/include/' + MATERIAL_INCLUDE, source_sha256=ptransform['source_sha256'], sha256=ptransform['output_sha256'])),
        shader=SHADER, shader_abi=dict(vertex_format='POSITION_TEX', source_corner_order=[0, 1, 3, 2], vector_count=8, vector_width=4, source_scratch_arrays_are_uniforms=False,
            optimized_unused_uniforms='Source VS does not read P6/P7; ShaderInstance.safeGetUniform must tolerate driver optimization of unused lanes.'),
        mc_adapter=adapter, native_live_dispatch_verified=False, native_emitter_complete=False, production_admitted=False,
        minecraft_verified=False, visual_acceptance=False, full_skill_acceptance=False)
    inputs = [ref(path) for path in [a.program, a.material_dir / 'material.json', geometry, material, a.java]]
    out.mkdir(parents=True)
    resources = out / 'resources'
    evidence = out / 'source_evidence'
    evidence.mkdir()
    snapshots = []
    for i, path in enumerate([a.program, a.material_dir / 'material.json', geometry, material, a.java, _project_path(Path(__file__))]):
        dest = evidence / f'{i:02}_{path.name}'
        shutil.copy2(extended(path), dest)
        snapshots.append(dict(original=ref(path), snapshot=ref(dest)))
    texture_files = set()
    for texture in m['textures']:
        for mip in texture['mips']:
            rel = _project_path(Path(mip['file']))
            need(rel.as_posix() not in texture_files, 'Duplicate original mip destination')
            texture_files.add(rel.as_posix())
            target = resources / rel
            target.parent.mkdir(parents=True, exist_ok=True)
            shutil.copy2(extended(a.material_dir / rel), target)
            need(sha(target) == mip['sha256'], 'Copied original mip differs')
    need(len(texture_files) == 17, 'Require all17 original mips')
    core = resources / 'assets/minecraft/shaders/core'
    includes = resources / 'assets/minecraft/shaders/include'
    includes.mkdir(parents=True, exist_ok=True)
    (includes / GEOMETRY_INCLUDE).write_bytes(gbytes)
    (includes / MATERIAL_INCLUDE).write_bytes(pbytes)
    text(core / (SHADER + '.vsh'), VSH)
    text(core / (SHADER + '.fsh'), FSH)
    write(core / (SHADER + '.json'), shader_json())
    write(resources / PROFILE_RESOURCE, profile)
    transforms = dict(schema=1, geometry=gtransform, pixel=ptransform, wrapper_frame_alias='SourceFrame -> SourceFrameWithPosition, scoped only around geometry import',
        source_arithmetic_rewritten=False, source_function_bytes_preserved_except_uniform_lines=True,
        glsl_version='150', corner_mapping=[0, 1, 3, 2], source_read_rows={k: sorted(v) for k, v in expected_reads.items()})
    write(out / 'include_transformations.json', transforms)
    files = []
    for source in sorted(resources.rglob('*')):
        if not source.is_file():
            continue
        rel = source.relative_to(resources)
        target = extended(_project_path(ROOT / 'src/main/resources' / rel))
        entry = dict(resource=rel.as_posix(), bytes=source.stat().st_size, sha256=sha(source), previous_exists=target.exists())
        if target.exists():
            entry['previous_sha256'] = sha(target)
        files.append(entry)
    need(len(files) == 23, 'Require exact23 resource extent:17mips+2includes+3core+1profile')
    manifest = dict(schema=1, tool=ref(__file__), inputs=inputs, snapshots=snapshots, files=files,
        source_pins=PINS, source_runtime_stream_sha256=a.program_sha256, include_transformations=ref(out / 'include_transformations.json'),
        source_field_contract=adapter, original_texture_count=2, original_mips=17, source_layers=1,
        native_emitter_complete=False, minecraft_verified=False, visual_acceptance=False, full_skill_acceptance=False)
    write(out / 'publication_manifest.json', manifest)
    if a.install:
        install(resources, files, out)
    receipt = dict(schema=1, status='source_resources_installed_structure_checked' if a.install else 'source_resources_staged_structure_checked',
        installed=a.install, manifest=ref(out / 'publication_manifest.json'), files=files, source_inputs=inputs, tool=ref(__file__),
        source_runtime_stream_sha256=a.program_sha256, original_textures=2, original_mips=17, source_layers=1,
        authored_skill_effects_enabled=False, prior_native_previews_enabled=False,
        minecraft_verified=False, visual_acceptance=False, full_skill_acceptance=False)
    write(out / 'publication_receipt.json', receipt)
    text(out / 'README.md', '\n'.join([
        '# Hammer of Sol source-layer publication', '',
        'Status: ' + receipt['status'] + '. No Minecraft, Gradle or GPU revalidation was executed by this publisher.', '',
        'Pinned inventory2747500761 -> entity80C2FAAB -> sequence80C33606/work4 -> particle80C34244 -> program80C34240/material80C3420B.',
        '23 resources: two exact converted source includes (uniform declarations mechanically removed), GLSL150 wrappers/core JSON, original17 mip PNGs and an8vec4 runtime profile.',
        'Original includes and runtime stream are preserved byte-for-byte under source_evidence. include_transformations.json records every removed declaration and both SHAs.',
        'SourceFrame is rotation from Java; Position supplies actual MC camera-relative projectile center. The copied frame translation is set once before original VS operations.',
        'MC visibility/scene/seed/frame/birth adapters are explicit in the runtime profile. Native live dispatch, complete emitter and fullskill fidelity remain unverified.',
        'P6/P7 are unused in the original VS and may be optimized away. Java must use safeGetUniform; zero JSON defaults are not admitted runtime particle data.',
        'Installation, when explicitly requested, checks previous bytes, backs up existing resources and rolls back any failed replacement. No other production file is changed.', ''
    ]))
    print(json.dumps(dict(status=receipt['status'], resources=len(files), original_mips=17, out=str(a.out.resolve())), ensure_ascii=False))


if __name__ == '__main__':
    main()
